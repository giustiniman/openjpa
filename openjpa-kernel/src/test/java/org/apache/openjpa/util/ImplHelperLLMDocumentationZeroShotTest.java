package org.apache.openjpa.util;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.BitSet;
import java.util.Collection;
import java.util.List;

import org.apache.openjpa.conf.OpenJPAConfiguration;
import org.apache.openjpa.enhance.ManagedInstanceProvider;
import org.apache.openjpa.enhance.PCEnhancer;
import org.apache.openjpa.enhance.PersistenceCapable;
import org.apache.openjpa.enhance.RuntimeUnenhancedClassesModes;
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
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

// ISW2 L1 (documentation). IDs refer to the original LLM generation.
// Tests tagged llm-diagnostic reproduce known issues on OpenJPA 4.2.0.
public class ImplHelperLLMDocumentationZeroShotTest {

    private static BitSet bits(int... indices) {
        BitSet mask = new BitSet();
        for (int index : indices) {
            mask.set(index);
        }
        return mask;
    }

    private static OpenJPAStateManager manager(Object id, PCState state) {
        OpenJPAStateManager sm = mock(OpenJPAStateManager.class);
        when(sm.getId()).thenReturn(id);
        when(sm.getPCState()).thenReturn(state);
        if (state != null) {
            when(sm.getManagedInstance()).thenReturn(new Entity());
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

    // L1-H01
    @Test
    void emptyBatchDoesNotCallStore() {
        StoreManager store = mock(StoreManager.class);
        Collection<?> missing = ImplHelper.loadAll(List.of(), store, null,
                StoreManager.FORCE_LOAD_NONE, mock(FetchConfiguration.class), null);

        assertTrue(missing.isEmpty());
        verifyNoInteractions(store);
    }

    // L1-H02
    @Test
    void batchDispatchesEachManagerAndCollectsOnlyMissingIdentities() {
        StoreManager store = mock(StoreManager.class);
        FetchConfiguration fetch = mock(FetchConfiguration.class);
        Object data = new Object();
        OpenJPAStateManager uninitialized = manager("new", null);
        OpenJPAStateManager hollow = manager("hollow", PCState.HOLLOW);
        OpenJPAStateManager present = manager("present", PCState.PCLEAN);
        OpenJPAStateManager absent = manager("absent", PCState.PCLEAN);
        configureLoad(hollow, fetch, bits(2, 8), bits(2, 8, 11), 0);
        when(store.initialize(uninitialized, PCState.PCLEAN, fetch, data)).thenReturn(false);
        when(store.load(hollow, bits(2, 8), fetch, 0, data)).thenReturn(false);
        when(store.exists(present, data)).thenReturn(true);
        when(store.exists(absent, data)).thenReturn(false);

        Collection<?> missing = ImplHelper.loadAll(
                List.of(uninitialized, present, hollow, absent), store, PCState.PCLEAN,
                StoreManager.FORCE_LOAD_NONE, fetch, data);

        assertEquals(3, missing.size());
        assertTrue(missing.containsAll(List.of("new", "hollow", "absent")));
        verify(store).initialize(uninitialized, PCState.PCLEAN, fetch, data);
        verify(store).load(hollow, bits(2, 8), fetch, 0, data);
        verify(store).exists(present, data);
        verify(store).exists(absent, data);
        verifyNoMoreInteractions(store);
    }

    // L1-H03
    @Test
    void uninitializedManagerIsInitializedEvenWhenLoadingAllFields() {
        StoreManager store = mock(StoreManager.class);
        FetchConfiguration fetch = mock(FetchConfiguration.class);
        OpenJPAStateManager sm = manager(17, null);
        when(store.initialize(sm, PCState.PNONTRANS, fetch, null)).thenReturn(true);

        Collection<?> missing = ImplHelper.loadAll(List.of(sm), store, PCState.PNONTRANS,
                StoreManager.FORCE_LOAD_ALL, fetch, null);

        assertTrue(missing.isEmpty());
        verify(store).initialize(sm, PCState.PNONTRANS, fetch, null);
        verifyNoMoreInteractions(store);
    }

    // L1-H04
    @Tag("llm-diagnostic")
    @Test
    void forceLoadAllIncludesFieldsOutsideTheFetchGroup() {
        StoreManager store = mock(StoreManager.class);
        FetchConfiguration fetch = mock(FetchConfiguration.class);
        OpenJPAStateManager sm = manager(21, PCState.PCLEAN);
        Object data = new Object();
        configureLoad(sm, fetch, bits(1), bits(1, 5, 65), 10);
        // Assume the helper forwards the manager's current lock level.
        when(store.load(sm, bits(1, 5, 65), fetch, 10, data)).thenReturn(true);

        Collection<?> missing = ImplHelper.loadAll(List.of(sm), store, null,
                StoreManager.FORCE_LOAD_ALL, fetch, data);

        assertTrue(missing.isEmpty());
        verify(store).load(sm, bits(1, 5, 65), fetch, 10, data);
        verifyNoMoreInteractions(store);
    }

    // L1-H05
    @Test
    void forceLoadDefaultFetchGroupLoadsNonHollowInstance() {
        checkFetchGroupLoad(StoreManager.FORCE_LOAD_DFG);
    }

    // L1-H06
    @Test
    void refreshLoadsNonHollowInstanceUsingFetchConfiguration() {
        checkFetchGroupLoad(StoreManager.FORCE_LOAD_REFRESH);
    }

    private static void checkFetchGroupLoad(int mode) {
        StoreManager store = mock(StoreManager.class);
        FetchConfiguration fetch = mock(FetchConfiguration.class);
        OpenJPAStateManager sm = manager(31, PCState.PCLEAN);
        Object data = new Object();
        configureLoad(sm, fetch, bits(4, 6), bits(0, 4, 6), 0);
        when(store.load(same(sm), eq(bits(4, 6)), same(fetch), anyInt(), same(data)))
                .thenReturn(true);

        Collection<?> missing = ImplHelper.loadAll(List.of(sm), store, null, mode, fetch, data);

        assertTrue(missing.isEmpty());
        verify(store).load(same(sm), eq(bits(4, 6)), same(fetch), anyInt(), same(data));
        verifyNoMoreInteractions(store);
    }

    private static final class Generation {
        final StoreContext context = mock(StoreContext.class);
        final ClassMetaData type = mock(ClassMetaData.class);
        final FieldMetaData field = mock(FieldMetaData.class);
        final SequenceMetaData metadata = mock(SequenceMetaData.class);
        final Seq sequence = mock(Seq.class);

        Generation(int strategy, int fieldType) {
            ClassLoader loader = ImplHelperLLMDocumentationZeroShotTest.class.getClassLoader();
            when(context.getClassLoader()).thenReturn(loader);
            when(type.getIdentityStrategy()).thenReturn(strategy);
            when(field.getValueStrategy()).thenReturn(strategy);
            when(field.getDeclaredTypeCode()).thenReturn(fieldType);
            when(field.getDefiningMetaData()).thenReturn(type);
            if (strategy == ValueStrategies.SEQUENCE) {
                when(type.getIdentitySequenceMetaData()).thenReturn(metadata);
                when(field.getValueSequenceMetaData()).thenReturn(metadata);
                when(metadata.getInstance(loader)).thenReturn(sequence);
            }
        }
    }

    // L1-H07
    @Test
    void noStrategyGeneratesNeitherIdentityNorFieldValue() {
        Generation g = new Generation(ValueStrategies.NONE, JavaTypes.LONG);
        assertNull(ImplHelper.generateIdentityValue(g.context, g.type, JavaTypes.LONG));
        assertNull(ImplHelper.generateFieldValue(g.context, g.field));
        verifyNoInteractions(g.sequence);
    }

    // L1-H08
    @Test
    void storeAssignedValuesAreLeftToTheStore() {
        Generation g = new Generation(ValueStrategies.AUTOASSIGN, JavaTypes.INT);
        assertNull(ImplHelper.generateIdentityValue(g.context, g.type, JavaTypes.INT));
        assertNull(ImplHelper.generateFieldValue(g.context, g.field));
        verifyNoInteractions(g.sequence);
    }

    // L1-H09
    @Test
    void identityUsesNextSequenceValueForThePersistentClassOnEachCall() {
        Generation g = new Generation(ValueStrategies.SEQUENCE, JavaTypes.LONG);
        when(g.sequence.next(g.context, g.type)).thenReturn(41L, 42L);

        assertEquals(41L, ImplHelper.generateIdentityValue(g.context, g.type, JavaTypes.LONG));
        assertEquals(42L, ImplHelper.generateIdentityValue(g.context, g.type, JavaTypes.LONG));
    }

    // L1-H10
    @Test
    void fieldUsesItsOwnSequenceAndDeclaredType() {
        Generation g = new Generation(ValueStrategies.SEQUENCE, JavaTypes.INT_OBJ);
        when(g.type.getIdentitySequenceMetaData()).thenReturn(null);
        when(g.sequence.next(same(g.context), nullable(ClassMetaData.class))).thenReturn(79L);

        Object generated = ImplHelper.generateFieldValue(g.context, g.field);

        // Assume sequence values are converted according to the field's declared type.
        assertEquals(JavaTypes.convert(79L, JavaTypes.INT_OBJ), generated);
        verify(g.sequence).next(same(g.context), nullable(ClassMetaData.class));
    }

    // L1-H11
    @Test
    void identitySequenceHonorsRequestedNumericWrapperType() {
        Generation g = new Generation(ValueStrategies.SEQUENCE, JavaTypes.LONG);
        when(g.sequence.next(g.context, g.type)).thenReturn(123L);

        // Assume identity conversion follows JavaTypes.convert for wrapper types.
        assertEquals(JavaTypes.convert(123L, JavaTypes.INT_OBJ),
                ImplHelper.generateIdentityValue(g.context, g.type, JavaTypes.INT_OBJ));
    }

    // L1-H12
    @Test
    void uuidStringGeneratesNonemptyStringsForBothKindsOfMetadata() {
        Generation g = new Generation(ValueStrategies.UUID_STRING, JavaTypes.STRING);
        String identity = assertInstanceOf(String.class,
                ImplHelper.generateIdentityValue(g.context, g.type, JavaTypes.STRING));
        String value = assertInstanceOf(String.class, ImplHelper.generateFieldValue(g.context, g.field));

        assertFalse(identity.isEmpty());
        assertFalse(value.isEmpty());
        verifyNoInteractions(g.sequence);
    }

    // L1-H13
    @Test
    void uuidHexProducesHexadecimalIdentifiersAndFieldValues() {
        Generation g = new Generation(ValueStrategies.UUID_HEX, JavaTypes.STRING);
        String identity = assertInstanceOf(String.class,
                ImplHelper.generateIdentityValue(g.context, g.type, JavaTypes.STRING));
        String value = assertInstanceOf(String.class, ImplHelper.generateFieldValue(g.context, g.field));

        // Assume each 128-bit UUID is encoded without separators.
        assertTrue(identity.matches("[0-9a-fA-F]{32}"));
        assertTrue(value.matches("[0-9a-fA-F]{32}"));
        verifyNoInteractions(g.sequence);
    }

    private static OpenJPAStateManager dirtyManager(BitSet dirty, BitSet flushed) {
        OpenJPAStateManager sm = manager(1, PCState.PDIRTY);
        when(sm.isDirty()).thenReturn(true);
        when(sm.getDirty()).thenReturn(dirty);
        when(sm.getFlushed()).thenReturn(flushed);
        when(sm.isFlushed()).thenReturn(!flushed.isEmpty());
        when(sm.isFlushedDirty()).thenReturn(!flushed.isEmpty() && !flushed.equals(dirty));
        return sm;
    }

    // L1-H14
    @Test
    void cleanManagerHasNoUpdateFields() {
        OpenJPAStateManager sm = manager(1, PCState.PCLEAN);
        when(sm.getDirty()).thenReturn(bits());
        when(sm.getFlushed()).thenReturn(bits());
        assertNull(ImplHelper.getUpdateFields(sm));
    }

    // L1-H15
    @Test
    void dirtyExistingInstanceNeedsEveryUnflushedDirtyField() {
        OpenJPAStateManager sm = dirtyManager(bits(0, 5, 72), bits());
        assertEquals(bits(0, 5, 72), ImplHelper.getUpdateFields(sm));
    }

    // L1-H16
    @Test
    void flushedFieldsAreExcludedWithoutModifyingReadOnlyMasks() {
        BitSet dirty = bits(1, 2, 65, 130);
        BitSet flushed = bits(2, 65);
        OpenJPAStateManager sm = dirtyManager(dirty, flushed);

        assertEquals(bits(1, 130), ImplHelper.getUpdateFields(sm));
        assertEquals(bits(1, 2, 65, 130), dirty);
        assertEquals(bits(2, 65), flushed);
    }

    // L1-H17
    @Test
    void completelyFlushedInstanceRequiresNoUpdate() {
        OpenJPAStateManager sm = dirtyManager(bits(1, 20), bits(1, 20));
        assertNull(ImplHelper.getUpdateFields(sm));
    }

    // L1-H18
    @Test
    void closesOpenJpaComponentExactlyOnce() throws Exception {
        Closeable component = mock(Closeable.class);
        ImplHelper.close(component);
        verify(component).close();
        verifyNoMoreInteractions(component);
    }

    // L1-H19
    @Test
    void checkedCloseFailureIsReported() throws Exception {
        Closeable component = mock(Closeable.class);
        doThrow(new IOException("close failed")).when(component).close();

        // Assume checked close failures are surfaced as unchecked exceptions.
        assertThrows(RuntimeException.class, () -> ImplHelper.close(component));
        verify(component).close();
    }

    // L1-H20
    @Test
    void closingNullOrAnOrdinaryObjectIsHarmless() {
        // Assume objects without a supported close operation are ignored.
        assertDoesNotThrow(() -> ImplHelper.close(null));
        assertDoesNotThrow(() -> ImplHelper.close(new Object()));
    }

    private static OpenJPAConfiguration configuration(int mode) {
        OpenJPAConfiguration conf = mock(OpenJPAConfiguration.class);
        when(conf.getRuntimeUnenhancedClassesConstant()).thenReturn(mode);
        return conf;
    }

    // L1-H21
    @Test
    void enhancedTypeIsManagedEvenWhenUnenhancedClassesAreUnsupported() {
        PersistenceCapable enhanced = mock(PersistenceCapable.class);
        OpenJPAConfiguration conf = configuration(RuntimeUnenhancedClassesModes.UNSUPPORTED);
        assertTrue(ImplHelper.isManagedType(conf, enhanced.getClass()));
        assertTrue(ImplHelper.isManageable(enhanced));
        assertSame(enhanced, ImplHelper.toPersistenceCapable(enhanced, conf));
    }

    // L1-H22
    @Test
    void unregisteredOrdinaryTypeIsNotManagedInAnyMode() {
        for (int mode : new int[] { RuntimeUnenhancedClassesModes.SUPPORTED,
                RuntimeUnenhancedClassesModes.UNSUPPORTED, RuntimeUnenhancedClassesModes.WARN }) {
            assertFalse(ImplHelper.isManagedType(configuration(mode), Entity.class));
        }
    }

    // L1-H23
    @Test
    void ordinaryInstanceHasNoPersistenceCapableRepresentation() {
        Entity entity = new Entity();
        assertFalse(ImplHelper.isManageable(entity));
        assertNull(ImplHelper.toPersistenceCapable(entity,
                configuration(RuntimeUnenhancedClassesModes.SUPPORTED)));
        assertSame(entity, ImplHelper.getManagedInstance(entity));
    }

    // L1-H24
    @Test
    void nullInstanceHasNoManagedRepresentation() {
        // Assume null is handled as an absent instance.
        assertFalse(ImplHelper.isManageable(null));
        assertNull(ImplHelper.toPersistenceCapable(null, null));
        assertNull(ImplHelper.getManagedInstance(null));
    }

    // L1-H25
    @Test
    void assignabilityAgreesWithClassAcrossRepeatedAndReversedLookups() {
        Class<?>[] classes = { Object.class, Number.class, Integer.class, String.class,
                CharSequence.class, int.class, long.class, int[].class, Object[].class,
                String[].class, Entity.class, Child.class };
        for (int pass = 0; pass < 2; pass++) {
            for (Class<?> from : classes) {
                for (Class<?> to : classes) {
                    assertEquals(from.isAssignableFrom(to), ImplHelper.isAssignable(from, to),
                            () -> from.getName() + " <- " + to.getName());
                }
            }
        }
    }

    // L1-H29
    @Test
    void managedInstanceProviderExposesItsUnderlyingObject() {
        Entity entity = new Entity();
        ManagedInstanceProvider provider = mock(ManagedInstanceProvider.class);
        when(provider.getManagedInstance()).thenReturn(entity);
        assertSame(entity, ImplHelper.getManagedInstance(provider));
    }

    // L1-H30
    @Test
    void directlyEnhancedObjectWithoutProviderIsItsOwnManagedInstance() {
        PersistenceCapable enhanced = mock(PersistenceCapable.class);
        assertSame(enhanced, ImplHelper.getManagedInstance(enhanced));
    }

    public static class Entity {
    }

    public static class Child extends Entity {
    }

    private static class Order$pcsubclassExtra extends Child {
    }

    // L1-H31
    @Test
    void ordinaryClassesAndSubclassNamesContainingOnlyAPartialMatchArePreserved() {
        assertSame(Entity.class, ImplHelper.getEntityClass(new Entity()));
        assertSame(Child.class, ImplHelper.getEntityClass(new Child()));
        assertSame(Order$pcsubclassExtra.class,
                ImplHelper.getEntityClass(new Order$pcsubclassExtra()));
    }

    // L1-H32
    @Test
    void stripsOneOrMoreGeneratedSubclassesAndStopsAtFirstOrdinaryClass() throws Exception {
        SubclassLoader loader = new SubclassLoader();
        Class<?> first = loader.subclass("Order", Child.class);
        Class<?> second = loader.subclass("NestedOrder", first);
        assertTrue(PCEnhancer.isPCSubclassName(first.getName()));
        assertTrue(PCEnhancer.isPCSubclassName(second.getName()));

        assertSame(Child.class, ImplHelper.getEntityClass(first.getConstructor().newInstance()));
        assertSame(Child.class, ImplHelper.getEntityClass(second.getConstructor().newInstance()));
    }

    // Define tiny subclasses in the enhancer's package without modifying the application loader.
    private static final class SubclassLoader extends ClassLoader {
        SubclassLoader() {
            super(ImplHelperLLMDocumentationZeroShotTest.class.getClassLoader());
        }

        Class<?> subclass(String name, Class<?> parent) throws IOException {
            String binaryName = PCEnhancer.class.getPackageName() + "." + name
                    + PCEnhancer.PCSUBCLASS_SUFFIX;
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (DataOutputStream out = new DataOutputStream(bytes)) {
                out.writeInt(0xCAFEBABE);
                out.writeShort(0);
                out.writeShort(61);
                out.writeShort(10); // Nine constant pool entries.
                utf8(out, binaryName.replace('.', '/')); // 1
                out.writeByte(7);
                out.writeShort(1); // 2: this class
                utf8(out, parent.getName().replace('.', '/')); // 3
                out.writeByte(7);
                out.writeShort(3); // 4: superclass
                utf8(out, "<init>"); // 5
                utf8(out, "()V"); // 6
                utf8(out, "Code"); // 7
                out.writeByte(12);
                out.writeShort(5);
                out.writeShort(6); // 8: constructor name and type
                out.writeByte(10);
                out.writeShort(4);
                out.writeShort(8); // 9: superclass constructor
                out.writeShort(0x0021); // ACC_PUBLIC | ACC_SUPER
                out.writeShort(2);
                out.writeShort(4);
                out.writeShort(0); // interfaces
                out.writeShort(0); // fields
                out.writeShort(1); // methods
                out.writeShort(1); // public constructor
                out.writeShort(5);
                out.writeShort(6);
                out.writeShort(1); // one Code attribute
                out.writeShort(7);
                out.writeInt(17);
                out.writeShort(1); // max stack
                out.writeShort(1); // max locals
                out.writeInt(5);
                out.writeByte(0x2a); // aload_0
                out.writeByte(0xb7); // invokespecial
                out.writeShort(9);
                out.writeByte(0xb1); // return
                out.writeShort(0); // exception table
                out.writeShort(0); // code attributes
                out.writeShort(0); // class attributes
            }
            byte[] data = bytes.toByteArray();
            return defineClass(binaryName, data, 0, data.length);
        }

        private static void utf8(DataOutputStream out, String value) throws IOException {
            out.writeByte(1);
            out.writeUTF(value);
        }
    }
}
