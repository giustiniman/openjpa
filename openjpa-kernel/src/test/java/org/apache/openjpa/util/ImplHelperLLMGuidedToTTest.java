package org.apache.openjpa.util;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.BitSet;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.apache.openjpa.conf.OpenJPAConfiguration;
import org.apache.openjpa.enhance.ManagedInstanceProvider;
import org.apache.openjpa.enhance.PCEnhancer;
import org.apache.openjpa.enhance.PCRegistry;
import org.apache.openjpa.enhance.PersistenceCapable;
import org.apache.openjpa.enhance.ReflectingPersistenceCapable;
import org.apache.openjpa.enhance.RuntimeUnenhancedClassesModes;
import org.apache.openjpa.enhance.StateManager;
import org.apache.openjpa.kernel.FetchConfiguration;
import org.apache.openjpa.kernel.LockManager;
import org.apache.openjpa.kernel.OpenJPAStateManager;
import org.apache.openjpa.kernel.PCState;
import org.apache.openjpa.kernel.Seq;
import org.apache.openjpa.kernel.StoreContext;
import org.apache.openjpa.kernel.StoreManager;
import org.apache.openjpa.lib.util.Closeable;
import org.apache.openjpa.meta.ClassMetaData;
import org.apache.openjpa.meta.FieldMetaData;
import org.apache.openjpa.meta.JavaTypes;
import org.apache.openjpa.meta.SequenceMetaData;
import org.apache.openjpa.meta.ValueStrategies;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

/*
 * ImplHelper has no explicitly declared constructor. Its public static API is
 * Collection loadAll(Collection, StoreManager, PCState, int, FetchConfiguration, Object)
 * Object generateIdentityValue(StoreContext, ClassMetaData, int)
 * Object generateFieldValue(StoreContext, FieldMetaData)
 * BitSet getUpdateFields(OpenJPAStateManager)
 * void close(Object)
 * boolean isManagedType(OpenJPAConfiguration, Class)
 * boolean isManageable(Object)
 * boolean isAssignable(Class, Class)
 * PersistenceCapable toPersistenceCapable(Object, Object)
 * void registerUnenhancedInstance(Object, PersistenceCapable)
 * void registerPersistenceCapable(ReflectingPersistenceCapable)
 * Object getManagedInstance(Object)
 * Class<?> getEntityClass(Object)
 */
// ISW2 L4 (guided prompting). IDs refer to the original LLM generation.
// Tests tagged llm-diagnostic reproduce known issues on OpenJPA 4.2.0.
public class ImplHelperLLMGuidedToTTest {

    private static BitSet bits(int... indices) {
        BitSet mask = new BitSet();
        for (int index : indices) {
            mask.set(index);
        }
        return mask;
    }

    private static OpenJPAStateManager manager(PCState state, Object id) {
        OpenJPAStateManager sm = mock(OpenJPAStateManager.class);
        when(sm.getId()).thenReturn(id);
        when(sm.getPCState()).thenReturn(state);
        if (state != null) {
            when(sm.getManagedInstance()).thenReturn(new Object());
        }
        return sm;
    }

    private static void configureLoad(OpenJPAStateManager sm, FetchConfiguration fetch,
                                      BitSet selected, BitSet all, int lockLevel) {
        StoreContext context = mock(StoreContext.class);
        LockManager locks = mock(LockManager.class);
        when(sm.getContext()).thenReturn(context);
        when(context.getLockManager()).thenReturn(locks);
        when(locks.getLockLevel(sm)).thenReturn(lockLevel);
        when(sm.getUnloaded(fetch)).thenReturn(selected);
        when(sm.getUnloaded(null)).thenReturn(all);
    }

    @Nested
    @Tag("specification")
    class BulkLoading {
        private final StoreManager store = mock(StoreManager.class);
        private final FetchConfiguration fetch = mock(FetchConfiguration.class);
        private final Object data = new Object();

        // L4-H01
        @Test
        void emptyBatchHasNoFailuresOrStoreCalls() {
            Collection<?> failed = ImplHelper.loadAll(List.of(), store, null,
                StoreManager.FORCE_LOAD_NONE, fetch, null);
            assertTrue(failed.isEmpty());
            verifyNoInteractions(store);
        }

        // L4-H02
        @Test
        void mixedBatchIncludesOnlyMissingIdentitiesAcrossAllThreeOperations() {
            OpenJPAStateManager initial = manager(null, "uninitialized");
            OpenJPAStateManager hollow = manager(PCState.HOLLOW, "hollow");
            OpenJPAStateManager clean = manager(PCState.PCLEAN, "clean");
            OpenJPAStateManager present = manager(PCState.PDIRTY, "present");
            configureLoad(hollow, fetch, bits(0, 3), bits(0, 3, 5), 10);
            when(store.initialize(initial, PCState.PCLEAN, fetch, data)).thenReturn(false);
            when(store.load(hollow, bits(0, 3), fetch, 10, data)).thenReturn(false);
            when(store.exists(clean, data)).thenReturn(false);
            when(store.exists(present, data)).thenReturn(true);

            Collection<?> failed = ImplHelper.loadAll(List.of(initial, present, hollow, clean),
                store, PCState.PCLEAN, StoreManager.FORCE_LOAD_NONE, fetch, data);

            assertEquals(3, failed.size());
            assertTrue(failed.containsAll(List.of("uninitialized", "hollow", "clean")));
            verify(store).initialize(initial, PCState.PCLEAN, fetch, data);
            verify(store).load(hollow, bits(0, 3), fetch, 10, data);
            verify(store).exists(clean, data);
            verify(store).exists(present, data);
            verifyNoMoreInteractions(store);
        }

        // L4-H03
        @Test
        void refreshInitializesMissingInstancesAndLoadsExistingOnesWithTheirOwnLocks() {
            OpenJPAStateManager first = manager(null, 1);
            OpenJPAStateManager second = manager(PCState.PCLEAN, 2);
            OpenJPAStateManager third = manager(PCState.HOLLOW, 3);
            configureLoad(second, fetch, bits(1), bits(1, 7), 10);
            configureLoad(third, fetch, bits(8), bits(8, 9), 20);
            when(store.initialize(first, PCState.PNONTRANS, fetch, null)).thenReturn(true);
            when(store.load(any(), any(), any(), anyInt(), any())).thenReturn(true);

            Collection<?> failed = ImplHelper.loadAll(List.of(first, second, third),
                store, PCState.PNONTRANS, StoreManager.FORCE_LOAD_REFRESH, fetch, null);

            assertTrue(failed.isEmpty());
            verify(store).initialize(first, PCState.PNONTRANS, fetch, null);
            verify(store).load(second, bits(1), fetch, 10, null);
            verify(store).load(third, bits(8), fetch, 20, null);
            verifyNoMoreInteractions(store);
        }

        // L4-H04
        @Test
        void forceDefaultFetchGroupLoadsNonHollowInstanceEvenWithAnEmptySelection() {
            OpenJPAStateManager sm = manager(PCState.PCLEAN, 7);
            configureLoad(sm, fetch, bits(), bits(7), 0);
            when(store.load(any(), any(), any(), anyInt(), any())).thenReturn(true);
            Collection<?> failed = ImplHelper.loadAll(List.of(sm), store, null,
                StoreManager.FORCE_LOAD_DFG, fetch, data);
            assertTrue(failed.isEmpty());
            verify(store).load(sm, bits(), fetch, 0, data);
            verifyNoMoreInteractions(store);
        }

        // L4-H05
        @Tag("llm-diagnostic")
        @Test
        void forceAllIncludesFieldsExcludedByTheCurrentFetchConfiguration() {
            OpenJPAStateManager sm = manager(PCState.PCLEAN, 9);
            configureLoad(sm, fetch, bits(1), bits(1, 4, 70), 20);
            when(store.load(any(), any(), any(), anyInt(), any())).thenReturn(true);

            Collection<?> failed = ImplHelper.loadAll(List.of(sm), store, null,
                StoreManager.FORCE_LOAD_ALL, fetch, null);

            assertTrue(failed.isEmpty());
            // StoreManager.loadAll requires all fields in this mode.
            verify(store).load(eq(sm), eq(bits(1, 4, 70)), any(), eq(20), isNull());
        }
    }

    private static FieldMetaData field(ClassMetaData owner, int strategy, int type) {
        FieldMetaData field = mock(FieldMetaData.class);
        when(field.getDefiningMetaData()).thenReturn(owner);
        when(field.getValueStrategy()).thenReturn(strategy);
        when(field.getDeclaredTypeCode()).thenReturn(type);
        return field;
    }

    private static final class SequenceFixture {
        final StoreContext context = mock(StoreContext.class);
        final ClassMetaData owner = mock(ClassMetaData.class);
        final SequenceMetaData metadata = mock(SequenceMetaData.class);
        final Seq sequence = mock(Seq.class);
        final ClassLoader loader = new ClassLoader(ImplHelperLLMGuidedToTTest.class.getClassLoader()) { };

        SequenceFixture() {
            when(context.getClassLoader()).thenReturn(loader);
            when(metadata.getInstance(any())).thenReturn(sequence);
            when(owner.getIdentityStrategy()).thenReturn(ValueStrategies.SEQUENCE);
            when(owner.getIdentitySequenceMetaData()).thenReturn(metadata);
        }
    }

    @Nested
    @Tag("specification")
    class ValueGeneration {
        // L4-H06
        @Test
        void identitySequenceReceivesPersistentClassAndConvertsTheNextValue() {
            SequenceFixture f = new SequenceFixture();
            when(f.sequence.next(any(), any())).thenReturn(41, 42);
            assertEquals(Long.valueOf(41), ImplHelper.generateIdentityValue(
                f.context, f.owner, JavaTypes.LONG_OBJ));
            verify(f.metadata).getInstance(f.loader);
            verify(f.sequence).next(f.context, f.owner);
            assertEquals(Long.valueOf(42), ImplHelper.generateIdentityValue(
                f.context, f.owner, JavaTypes.LONG_OBJ));
        }

        // L4-H07
        @Test
        void fieldSequenceConvertsUsingTheDeclaredFieldType() {
            SequenceFixture f = new SequenceFixture();
            when(f.owner.getIdentityStrategy()).thenReturn(ValueStrategies.NONE);
            FieldMetaData value = field(f.owner, ValueStrategies.SEQUENCE, JavaTypes.INT_OBJ);
            when(value.getValueSequenceMetaData()).thenReturn(f.metadata);
            when(f.sequence.next(any(), any())).thenReturn(123L);
            assertEquals(Integer.valueOf(123), ImplHelper.generateFieldValue(f.context, value));
            verify(f.metadata).getInstance(f.loader);
        }

        // L4-H08
        @Tag("llm-diagnostic")
        @Test
        void fieldSequenceReceivesNullClassBecauseItIsNotADatastoreIdentitySequence() {
            SequenceFixture f = new SequenceFixture();
            FieldMetaData value = field(f.owner, ValueStrategies.SEQUENCE, JavaTypes.LONG);
            SequenceMetaData fieldSequence = mock(SequenceMetaData.class);
            when(value.getValueSequenceMetaData()).thenReturn(fieldSequence);
            when(fieldSequence.getInstance(any())).thenReturn(f.sequence);
            when(f.sequence.next(any(), any())).thenReturn(5L);

            Object generated = ImplHelper.generateFieldValue(f.context, value);

            assertEquals(5L, assertInstanceOf(Number.class, generated).longValue());
            verify(fieldSequence).getInstance(f.loader);
            // Seq.next reserves its class argument for datastore identity sequences.
            verify(f.sequence).next(f.context, null);
        }

        // L4-H09
        @Test
        void nullSequenceValueSurvivesConversion() {
            SequenceFixture f = new SequenceFixture();
            when(f.sequence.next(any(), any())).thenReturn(null);
            assertNull(ImplHelper.generateIdentityValue(f.context, f.owner, JavaTypes.INT_OBJ));
            verify(f.sequence).next(f.context, f.owner);
        }

        // L4-H10
        @Test
        void noStrategyGeneratesNoValueEvenWhenTheOwnerHasAnIdentityStrategy() {
            ClassMetaData owner = mock(ClassMetaData.class);
            StoreContext context = mock(StoreContext.class);
            when(owner.getIdentityStrategy()).thenReturn(ValueStrategies.NONE);
            assertNull(ImplHelper.generateIdentityValue(context, owner, JavaTypes.LONG));
            when(owner.getIdentityStrategy()).thenReturn(ValueStrategies.UUID_HEX);
            assertNull(ImplHelper.generateFieldValue(context,
                field(owner, ValueStrategies.NONE, JavaTypes.STRING)));
        }

        // L4-H11
        @Test
        void uuidStringAndHexAreGeneratedForIdentityAndFieldMetadata() {
            StoreContext context = mock(StoreContext.class);
            ClassMetaData owner = mock(ClassMetaData.class);
            when(owner.getIdentityStrategy()).thenReturn(ValueStrategies.UUID_STRING);
            String text = assertInstanceOf(String.class,
                ImplHelper.generateIdentityValue(context, owner, JavaTypes.STRING));
            assertFalse(text.isEmpty());
            String hex = assertInstanceOf(String.class, ImplHelper.generateFieldValue(context,
                field(owner, ValueStrategies.UUID_HEX, JavaTypes.STRING)));
            assertTrue(hex.matches("[0-9A-Fa-f]{32}"));

            when(owner.getIdentityStrategy()).thenReturn(ValueStrategies.UUID_HEX);
            String identityHex = assertInstanceOf(String.class,
                ImplHelper.generateIdentityValue(context, owner, JavaTypes.STRING));
            assertTrue(identityHex.matches("[0-9A-Fa-f]{32}"));
            String fieldText = assertInstanceOf(String.class, ImplHelper.generateFieldValue(context,
                field(owner, ValueStrategies.UUID_STRING, JavaTypes.STRING)));
            assertFalse(fieldText.isEmpty());
        }
    }

    private static OpenJPAStateManager updates(PCState state, boolean flushed,
                                              boolean changedAgain, BitSet dirty, BitSet sent) {
        OpenJPAStateManager sm = manager(state, "update");
        when(sm.isFlushed()).thenReturn(flushed);
        when(sm.isFlushedDirty()).thenReturn(changedAgain);
        when(sm.getDirty()).thenReturn(dirty);
        when(sm.getFlushed()).thenReturn(sent);
        return sm;
    }

    @Nested
    @Tag("specification")
    class UpdateFields {
        // L4-H12
        @Test
        void dirtyBeforeFirstFlushIncludesEveryDirtyIndex() {
            OpenJPAStateManager sm = updates(PCState.PDIRTY, false, false,
                bits(0, 63, 64, 130), bits());
            assertEquals(bits(0, 63, 64, 130), ImplHelper.getUpdateFields(sm));
        }

        // L4-H13
        @Test
        void newAndDirtyInstancesExcludeAlreadyFlushedFieldsWithoutChangingReadOnlyMasks() {
            for (PCState state : List.of(PCState.PNEW, PCState.PDIRTY)) {
                BitSet dirty = bits(0, 2, 75);
                BitSet sent = bits(2, 63);
                OpenJPAStateManager sm = updates(state, true, true, dirty, sent);
                assertEquals(bits(0, 75), ImplHelper.getUpdateFields(sm));
                assertEquals(bits(0, 2, 75), dirty);
                assertEquals(bits(2, 63), sent);
            }
        }

        // L4-H14
        @Test
        void emptyOrFullyFlushedMasksReturnNull() {
            assertNull(ImplHelper.getUpdateFields(
                updates(PCState.PDIRTY, false, false, bits(), bits())));
            assertNull(ImplHelper.getUpdateFields(
                updates(PCState.PDIRTY, true, true, bits(2), bits(2, 4))));
        }

        // L4-H15
        @Test
        void newInstancesAwaitingInsertAndUnchangedFlushedInstancesRequireNoUpdate() {
            assertNull(ImplHelper.getUpdateFields(
                updates(PCState.PNEW, false, false, bits(0), bits())));
            assertNull(ImplHelper.getUpdateFields(
                updates(PCState.PNEW, true, false, bits(1), bits(1))));
            assertNull(ImplHelper.getUpdateFields(
                updates(PCState.PDIRTY, true, false, bits(2), bits(2))));
        }

        // L4-H16
        @Test
        void cleanHollowAndDeletedInstancesRequireNoUpdate() {
            for (PCState state : List.of(PCState.PCLEAN, PCState.HOLLOW, PCState.PDELETED)) {
                assertNull(ImplHelper.getUpdateFields(updates(state, false, false, bits(), bits())));
            }
        }
    }

    private record Address(String city) { }

    public static class Entity {
        @Override
        public boolean equals(Object other) {
            return other != null && other.getClass() == getClass();
        }

        @Override
        public int hashCode() {
            return 31;
        }
    }

    private static OpenJPAConfiguration mode(int mode) {
        OpenJPAConfiguration conf = mock(OpenJPAConfiguration.class);
        when(conf.getRuntimeUnenhancedClassesConstant()).thenReturn(mode);
        return conf;
    }

    /*
     * A private loader confines PCRegistry.deRegister to this test's classes.
     * Each generated public subclass has only a constructor calling super().
     * The enhancer's own package and suffix model its generated names.
     */
    private static final class FixtureLoader extends ClassLoader implements AutoCloseable {
        FixtureLoader() {
            super(ImplHelperLLMGuidedToTTest.class.getClassLoader());
        }

        Class<?> subclass(String name, Class<?> parent) throws IOException {
            String binaryName = PCEnhancer.class.getPackageName() + "." + name;
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (DataOutputStream out = new DataOutputStream(bytes)) {
                out.writeInt(0xCAFEBABE);
                out.writeShort(0);
                out.writeShort(52);
                out.writeShort(10);
                utf(out, binaryName.replace('.', '/'));           // #1
                out.writeByte(7);
                out.writeShort(1);                                 // #2 this class
                utf(out, parent.getName().replace('.', '/'));      // #3
                out.writeByte(7);
                out.writeShort(3);                                 // #4 superclass
                utf(out, "<init>");                                // #5
                utf(out, "()V");                                   // #6
                utf(out, "Code");                                  // #7
                out.writeByte(12);
                out.writeShort(5);
                out.writeShort(6);                                 // #8 name and type
                out.writeByte(10);
                out.writeShort(4);
                out.writeShort(8);                                 // #9 super constructor
                out.writeShort(0x0021);
                out.writeShort(2);
                out.writeShort(4);
                out.writeShort(0);                                 // interfaces
                out.writeShort(0);                                 // fields
                out.writeShort(1);                                 // methods
                out.writeShort(1);                                 // public
                out.writeShort(5);
                out.writeShort(6);
                out.writeShort(1);                                 // method attributes
                out.writeShort(7);
                out.writeInt(17);
                out.writeShort(1);                                 // max stack
                out.writeShort(1);                                 // max locals
                out.writeInt(5);
                out.write(new byte[] { 0x2a, (byte) 0xb7, 0, 9, (byte) 0xb1 });
                out.writeShort(0);                                 // exception handlers
                out.writeShort(0);                                 // code attributes
                out.writeShort(0);                                 // class attributes
            }
            byte[] code = bytes.toByteArray();
            return defineClass(binaryName, code, 0, code.length);
        }

        private static void utf(DataOutputStream out, String text) throws IOException {
            out.writeByte(1);
            out.writeUTF(text);
        }

        Class<?> registeredType() throws IOException {
            Class<?> type = subclass("ImplHelperRawEntity", Entity.class);
            PCRegistry.register(type, new String[0], new Class<?>[0], new byte[0],
                null, type.getName(), mock(PersistenceCapable.class));
            return type;
        }

        @Override
        public void close() {
            PCRegistry.deRegister(this);
        }
    }

    @Nested
    @Tag("specification")
    class ManagedObjects {
        // L4-H17
        @Test
        void enhancedInstancesAreManageableAndResolveToThemselves() {
            PersistenceCapable pc = mock(PersistenceCapable.class);
            assertTrue(ImplHelper.isManagedType(mode(RuntimeUnenhancedClassesModes.UNSUPPORTED),
                pc.getClass()));
            assertTrue(ImplHelper.isManageable(pc));
            assertSame(pc, ImplHelper.toPersistenceCapable(pc, null));
        }

        // L4-H18
        @Test
        void recordsAreManagedTypesEvenWithRuntimeEnhancementDisabled() {
            assertTrue(ImplHelper.isManagedType(null, Address.class));
            assertTrue(ImplHelper.isManagedType(mode(RuntimeUnenhancedClassesModes.UNSUPPORTED),
                Address.class));
        }

        // L4-H19
        @Test
        void plainUnregisteredInstancesAndNullAreNotManageable() {
            Entity plain = new Entity();
            OpenJPAConfiguration conf = mode(RuntimeUnenhancedClassesModes.SUPPORTED);
            assertFalse(ImplHelper.isManagedType(conf, Entity.class));
            assertFalse(ImplHelper.isManagedType(null, Entity.class));
            assertFalse(ImplHelper.isManageable(plain));
            assertFalse(ImplHelper.isManageable(null));
            assertNull(ImplHelper.toPersistenceCapable(plain, conf));
            assertNull(ImplHelper.toPersistenceCapable(null, null));
        }

        // L4-H20
        @Test
        void registeredUnenhancedTypesRespectRuntimeMode() throws Exception {
            try (FixtureLoader loader = new FixtureLoader()) {
                Class<?> type = loader.registeredType();
                Object raw = type.getConstructor().newInstance();
                assertTrue(ImplHelper.isManagedType(null, type));
                assertTrue(ImplHelper.isManagedType(mode(RuntimeUnenhancedClassesModes.SUPPORTED), type));
                assertFalse(ImplHelper.isManagedType(mode(RuntimeUnenhancedClassesModes.WARN), type));
                assertFalse(ImplHelper.isManagedType(mode(RuntimeUnenhancedClassesModes.UNSUPPORTED), type));
                assertTrue(ImplHelper.isManageable(raw));
            }
        }

        // L4-H21
        @Test
        void equalRawInstancesRetainIndependentMappingsAndReplacementAffectsOnlyOne() throws Exception {
            try (FixtureLoader loader = new FixtureLoader()) {
                Class<?> type = loader.registeredType();
                Object first = type.getConstructor().newInstance();
                Object second = type.getConstructor().newInstance();
                assertNotSame(first, second);
                assertEquals(first, second);
                PersistenceCapable a = mock(PersistenceCapable.class);
                PersistenceCapable b = mock(PersistenceCapable.class);
                ReflectingPersistenceCapable copy = mock(ReflectingPersistenceCapable.class);
                when(copy.getManagedInstance()).thenReturn(new Entity());

                ImplHelper.registerUnenhancedInstance(first, a);
                assertSame(a, ImplHelper.toPersistenceCapable(first, null));
                assertNull(ImplHelper.toPersistenceCapable(second, null));
                ImplHelper.registerUnenhancedInstance(second, b);
                assertSame(a, ImplHelper.toPersistenceCapable(first, null));
                assertSame(b, ImplHelper.toPersistenceCapable(second, null));

                ImplHelper.registerUnenhancedInstance(first, copy);
                assertSame(copy, ImplHelper.toPersistenceCapable(first, null));
                assertSame(b, ImplHelper.toPersistenceCapable(second, null));
            }
        }

        // L4-H22
        @Test
        void registeringReflectingWrapperReplacesMappingForItsManagedObject() throws Exception {
            try (FixtureLoader loader = new FixtureLoader()) {
                Object raw = loader.registeredType().getConstructor().newInstance();
                ImplHelper.registerUnenhancedInstance(raw, mock(PersistenceCapable.class));
                ReflectingPersistenceCapable restored = mock(ReflectingPersistenceCapable.class);
                when(restored.getManagedInstance()).thenReturn(raw);
                ImplHelper.registerPersistenceCapable(restored);
                assertSame(restored, ImplHelper.toPersistenceCapable(raw, null));
                assertSame(raw, ImplHelper.getManagedInstance(restored));
            }
        }

        // L4-H23
        @Test
        void userVisibleInstanceComesFromProviderOrIsTheOriginalObject() {
            Entity raw = new Entity();
            ManagedInstanceProvider provider = () -> raw;
            assertSame(raw, ImplHelper.getManagedInstance(provider));
            assertSame(raw, ImplHelper.getManagedInstance(raw));
            assertNull(ImplHelper.getManagedInstance(null));
            assertNull(ImplHelper.getManagedInstance((ManagedInstanceProvider) () -> null));
        }

        // L4-H24
        @Test
        void ordinaryClassesAndSubclassesKeepTheirActualType() {
            class SpecialEntity extends Entity { }
            assertSame(Entity.class, ImplHelper.getEntityClass(new Entity()));
            assertSame(SpecialEntity.class, ImplHelper.getEntityClass(new SpecialEntity()));
            assertSame(Address.class, ImplHelper.getEntityClass(new Address("Rome")));
        }

        // L4-H25
        @Test
        void singleAndNestedGeneratedSubclassesResolveToFirstOrdinarySuperclass() throws Exception {
            try (FixtureLoader loader = new FixtureLoader()) {
                String suffix = PCEnhancer.PCSUBCLASS_SUFFIX;
                Class<?> first = loader.subclass("ImplHelperEntity" + suffix, Entity.class);
                Class<?> second = loader.subclass("ImplHelperEntity" + suffix + suffix, first);
                assertTrue(PCEnhancer.isPCSubclassName(first.getName()));
                assertTrue(PCEnhancer.isPCSubclassName(second.getName()));
                assertSame(Entity.class, ImplHelper.getEntityClass(first.getConstructor().newInstance()));
                assertSame(Entity.class, ImplHelper.getEntityClass(second.getConstructor().newInstance()));
            }
        }
    }

    @Nested
    @Tag("specification")
    class AssignmentAndResources {
        // L4-H26
        @Test
        void repeatedPositiveAndNegativeAssignmentsRemainDirectional() {
            for (int attempt = 0; attempt < 3; attempt++) {
                assertTrue(ImplHelper.isAssignable(Number.class, Integer.class));
                assertFalse(ImplHelper.isAssignable(Number.class, String.class));
                assertFalse(ImplHelper.isAssignable(Integer.class, Number.class));
                assertTrue(ImplHelper.isAssignable(Number.class, Double.class));
                assertTrue(ImplHelper.isAssignable(CharSequence.class, String.class));
                assertTrue(ImplHelper.isAssignable(String.class, String.class));
            }
        }

        // L4-H27
        @Test
        void arraysPrimitivesAndBoxedTypesFollowClassAssignmentRules() {
            assertTrue(ImplHelper.isAssignable(Object[].class, String[].class));
            assertFalse(ImplHelper.isAssignable(Object[].class, int[].class));
            assertTrue(ImplHelper.isAssignable(Object.class, int[].class));
            assertTrue(ImplHelper.isAssignable(int.class, int.class));
            assertFalse(ImplHelper.isAssignable(long.class, int.class));
            assertFalse(ImplHelper.isAssignable(int.class, Integer.class));
            assertFalse(ImplHelper.isAssignable(Integer.class, int.class));
        }

        // L4-H28
        @Test
        void closesAnOpenJpaResourceOnce() throws Exception {
            Closeable resource = mock(Closeable.class);
            ImplHelper.close(resource);
            verify(resource).close();
        }
    }

    @Nested
    @Tag("characterization")
    class ImplementationBehavior {
        // L4-H29
        @Test
        void implicitPublicConstructorCreatesDistinctHelpers() {
            assertNotSame(new ImplHelper(), new ImplHelper());
        }

        // L4-H30
        @Test
        void storeExceptionsPropagateInsteadOfBecomingMissingIdentifiers() {
            StoreManager store = mock(StoreManager.class);
            OpenJPAStateManager sm = manager(PCState.PCLEAN, 1);
            IllegalStateException failure = new IllegalStateException("store unavailable");
            when(store.exists(sm, null)).thenThrow(failure);
            assertSame(failure, assertThrows(IllegalStateException.class,
                () -> ImplHelper.loadAll(List.of(sm), store, null,
                    StoreManager.FORCE_LOAD_NONE, null, null)));
        }

        // L4-H31
        @Test
        void invalidBulkInputsFailBeforeStoreAccess() {
            StoreManager store = mock(StoreManager.class);
            assertThrows(NullPointerException.class, () -> ImplHelper.loadAll(null, store,
                null, StoreManager.FORCE_LOAD_NONE, null, null));
            assertThrows(ClassCastException.class, () -> ImplHelper.loadAll(List.of("invalid"),
                store, null, StoreManager.FORCE_LOAD_NONE, null, null));
            verifyNoInteractions(store);
        }

        // L4-H32
        @Test
        void sequenceFailuresPropagateUnchanged() {
            SequenceFixture f = new SequenceFixture();
            IllegalStateException cause = new IllegalStateException("sequence unavailable");
            when(f.sequence.next(any(), any())).thenThrow(cause);
            assertSame(cause, assertThrows(IllegalStateException.class,
                () -> ImplHelper.generateIdentityValue(f.context, f.owner, JavaTypes.LONG)));
        }

        // L4-H33
        @Test
        void additionalUuidStrategiesReturnCompactCanonicalAndNativeValues() {
            ClassMetaData owner = mock(ClassMetaData.class);
            when(owner.getIdentityStrategy()).thenReturn(ValueStrategies.UUID_TYPE4_STRING);
            String text = assertInstanceOf(String.class,
                ImplHelper.generateIdentityValue(null, owner, JavaTypes.STRING));
            assertFalse(text.isEmpty());
            String hex = assertInstanceOf(String.class, ImplHelper.generateFieldValue(null,
                field(owner, ValueStrategies.UUID_TYPE4_HEX, JavaTypes.STRING)));
            assertTrue(hex.matches("[0-9A-Fa-f]{32}"));

            when(owner.getIdentityStrategy()).thenReturn(ValueStrategies.UUID_TYPE4_CANON);
            String canonical = assertInstanceOf(String.class,
                ImplHelper.generateIdentityValue(null, owner, JavaTypes.STRING));
            UUID parsed = UUID.fromString(canonical);
            assertEquals(canonical, parsed.toString());
            assertEquals(4, parsed.version());
            assertEquals(2, parsed.variant());

            UUID nativeValue = assertInstanceOf(UUID.class, ImplHelper.generateFieldValue(null,
                field(owner, ValueStrategies.UUID_JPA, JavaTypes.UUID_OBJ)));
            assertEquals(4, nativeValue.version());
            assertEquals(2, nativeValue.variant());
        }

        // L4-H34
        @Test
        void strategiesWithoutHelperGenerationReturnNull() {
            ClassMetaData owner = mock(ClassMetaData.class);
            for (int strategy : new int[] { ValueStrategies.NATIVE, ValueStrategies.AUTOASSIGN,
                    ValueStrategies.INCREMENT, -1 }) {
                when(owner.getIdentityStrategy()).thenReturn(strategy);
                assertNull(ImplHelper.generateIdentityValue(null, owner, JavaTypes.LONG));
                assertNull(ImplHelper.generateFieldValue(null, field(owner, strategy, JavaTypes.LONG)));
            }
        }

        // L4-H35
        @Test
        void missingMetadataAndStateManagerFailFast() {
            assertThrows(NullPointerException.class,
                () -> ImplHelper.generateIdentityValue(null, null, JavaTypes.INT));
            assertThrows(NullPointerException.class, () -> ImplHelper.generateFieldValue(null, null));
            assertThrows(NullPointerException.class, () -> ImplHelper.getUpdateFields(null));
            assertThrows(NullPointerException.class, () -> ImplHelper.registerPersistenceCapable(null));
        }

        // L4-H36
        @Test
        void nullAndNonOpenJpaResourcesAreIgnored() {
            AutoCloseable other = mock(AutoCloseable.class);
            assertDoesNotThrow(() -> ImplHelper.close(null));
            assertDoesNotThrow(() -> ImplHelper.close(new Object()));
            ImplHelper.close(other);
            verifyNoInteractions(other);
        }

        // L4-H37
        @Test
        void checkedCloseFailureIsWrappedWithItsOriginalCause() {
            IOException cause = new IOException("close failed");
            Closeable resource = () -> { throw cause; };
            GeneralException wrapped = assertThrows(GeneralException.class,
                () -> ImplHelper.close(resource));
            assertSame(cause, wrapped.getCause());
        }

        // L4-H38
        @Test
        void uncheckedCloseFailuresPropagateUnchanged() {
            IllegalArgumentException cause = new IllegalArgumentException("unchecked");
            Closeable resource = () -> { throw cause; };
            assertSame(cause, assertThrows(IllegalArgumentException.class,
                () -> ImplHelper.close(resource)));
            AssertionError error = new AssertionError("fatal");
            Closeable broken = () -> { throw error; };
            assertSame(error, assertThrows(AssertionError.class, () -> ImplHelper.close(broken)));
        }

        // L4-H39
        @Test
        void nullTypeInputsHaveMethodSpecificOutcomes() {
            assertFalse(ImplHelper.isAssignable(null, String.class));
            assertFalse(ImplHelper.isAssignable(String.class, null));
            assertFalse(ImplHelper.isAssignable(null, null));
            assertThrows(NullPointerException.class, () -> ImplHelper.isManagedType(null, null));
            assertNull(ImplHelper.getEntityClass(null));
        }

        // L4-H40
        @Test
        void registeredInstanceWithoutConfigurationRequiresAnExistingMapping() throws Exception {
            try (FixtureLoader loader = new FixtureLoader()) {
                Object raw = loader.registeredType().getConstructor().newInstance();
                StateManager sm = mock(StateManager.class);
                when(sm.getGenericContext()).thenReturn(new Object());
                assertNull(ImplHelper.toPersistenceCapable(raw, null));
                assertNull(ImplHelper.toPersistenceCapable(raw, new Object()));
                assertNull(ImplHelper.toPersistenceCapable(raw, sm));
            }
        }

        // L4-H41
        @Test
        void configurationCreatesAReusableReflectingWrapper() throws Exception {
            try (FixtureLoader loader = new FixtureLoader()) {
                Object raw = loader.registeredType().getConstructor().newInstance();
                OpenJPAConfiguration conf = mock(OpenJPAConfiguration.class, RETURNS_DEEP_STUBS);
                PersistenceCapable wrapper = ImplHelper.toPersistenceCapable(raw, conf);
                assertInstanceOf(ReflectingPersistenceCapable.class, wrapper);
                assertSame(raw, ImplHelper.getManagedInstance(wrapper));
                assertSame(wrapper, ImplHelper.toPersistenceCapable(raw, null));
            }
        }

        // L4-H42
        @Test
        void stateManagerSuppliesConfigurationThroughItsStoreContext() throws Exception {
            try (FixtureLoader loader = new FixtureLoader()) {
                Object raw = loader.registeredType().getConstructor().newInstance();
                StateManager sm = mock(StateManager.class);
                StoreContext context = mock(StoreContext.class);
                OpenJPAConfiguration conf = mock(OpenJPAConfiguration.class, RETURNS_DEEP_STUBS);
                when(sm.getGenericContext()).thenReturn(context);
                when(context.getConfiguration()).thenReturn(conf);
                PersistenceCapable wrapper = ImplHelper.toPersistenceCapable(raw, sm);
                assertInstanceOf(ReflectingPersistenceCapable.class, wrapper);
                assertSame(raw, ImplHelper.getManagedInstance(wrapper));
                assertSame(wrapper, ImplHelper.toPersistenceCapable(raw, conf));
            }
        }
    }
}
