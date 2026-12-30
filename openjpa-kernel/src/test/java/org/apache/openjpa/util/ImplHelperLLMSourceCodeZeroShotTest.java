package org.apache.openjpa.util;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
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
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

// ISW2 L2 (source code). IDs refer to the original LLM generation.
public class ImplHelperLLMSourceCodeZeroShotTest {

    private record Address(String city) {
    }

    private static class Plain {
    }

    private static class OrdinaryChild extends Plain {
    }

    private static class Marker$pcsubclassExtra extends Plain {
    }

    // L2-H01
    @Test
    void publicDefaultConstructorCreatesSeparateHelpers() {
        assertNotSame(new ImplHelper(), new ImplHelper());
    }

    private static BitSet bits(int... indices) {
        BitSet result = new BitSet();
        for (int index : indices) {
            result.set(index);
        }
        return result;
    }

    private static OpenJPAStateManager managed(PCState state, Object id) {
        OpenJPAStateManager sm = mock(OpenJPAStateManager.class);
        when(sm.getManagedInstance()).thenReturn(new Object());
        when(sm.getPCState()).thenReturn(state);
        when(sm.getId()).thenReturn(id);
        return sm;
    }

    private static void prepareLoad(OpenJPAStateManager sm, FetchConfiguration fetch,
                                    BitSet fields, int level) {
        StoreContext context = mock(StoreContext.class);
        LockManager locks = mock(LockManager.class);
        when(sm.getContext()).thenReturn(context);
        when(context.getLockManager()).thenReturn(locks);
        when(locks.getLockLevel(sm)).thenReturn(level);
        when(sm.getUnloaded(fetch)).thenReturn(fields);
    }

    // L2-H02
    @Test
    void emptyBatchDoesNotConsultStore() {
        StoreManager store = mock(StoreManager.class);
        Collection<?> failed = ImplHelper.loadAll(List.of(), store, null,
            StoreManager.FORCE_LOAD_NONE, null, null);
        assertTrue(failed.isEmpty());
        verifyNoInteractions(store);
    }

    // L2-H03
    @Test
    void mixedBatchDelegatesInOrderAndReportsOnlyMissingIds() {
        StoreManager store = mock(StoreManager.class);
        FetchConfiguration fetch = mock(FetchConfiguration.class);
        Object data = new Object();
        OpenJPAStateManager uninitialized = mock(OpenJPAStateManager.class);
        when(uninitialized.getId()).thenReturn("initialization");
        OpenJPAStateManager found = managed(PCState.PCLEAN, "present");
        OpenJPAStateManager hollow = managed(PCState.HOLLOW, "load");
        OpenJPAStateManager absent = managed(PCState.PDIRTY, "existence");
        BitSet fields = bits(1, 15, 70);
        prepareLoad(hollow, fetch, fields, 12);
        when(store.initialize(uninitialized, PCState.PCLEAN, fetch, data)).thenReturn(false);
        when(store.exists(found, data)).thenReturn(true);
        when(store.load(hollow, fields, fetch, 12, data)).thenReturn(false);
        when(store.exists(absent, data)).thenReturn(false);

        Collection<?> failed = ImplHelper.loadAll(
            List.of(uninitialized, found, hollow, absent), store, PCState.PCLEAN,
            StoreManager.FORCE_LOAD_NONE, fetch, data);

        // The implementation accumulates failures in input order.
        assertEquals(List.of("initialization", "load", "existence"), new ArrayList<>(failed));
        InOrder calls = inOrder(store);
        calls.verify(store).initialize(uninitialized, PCState.PCLEAN, fetch, data);
        calls.verify(store).exists(found, data);
        calls.verify(store).load(hollow, fields, fetch, 12, data);
        calls.verify(store).exists(absent, data);
        verifyNoMoreInteractions(store);
        verify(found, never()).getId();
        verify(found, never()).getContext();
    }

    // L2-H04
    @Test
    void successfulInitializationTakesPrecedenceOverForcedLoading() {
        StoreManager store = mock(StoreManager.class);
        OpenJPAStateManager sm = mock(OpenJPAStateManager.class);
        when(store.initialize(sm, PCState.PNEW, null, null)).thenReturn(true);

        assertTrue(ImplHelper.loadAll(List.of(sm), store, PCState.PNEW,
            StoreManager.FORCE_LOAD_REFRESH, null, null).isEmpty());

        verify(store).initialize(sm, PCState.PNEW, null, null);
        verifyNoMoreInteractions(store);
        verify(sm, never()).getContext();
        verify(sm, never()).getId();
    }

    // L2-H05
    @Test
    void hollowInstanceLoadsEvenWithoutForceOrFetchConfiguration() {
        StoreManager store = mock(StoreManager.class);
        OpenJPAStateManager sm = managed(PCState.HOLLOW, "hollow");
        BitSet fields = bits(0, 7);
        prepareLoad(sm, null, fields, 5);
        when(store.load(sm, fields, null, 5, null)).thenReturn(true);

        assertTrue(ImplHelper.loadAll(List.of(sm), store, null,
            StoreManager.FORCE_LOAD_NONE, null, null).isEmpty());

        verify(store).load(sm, fields, null, 5, null);
        verifyNoMoreInteractions(store);
        verify(sm, never()).getId();
    }

    // L2-H07
    @Test
    void existenceFailuresPreserveDuplicateIds() {
        StoreManager store = mock(StoreManager.class);
        OpenJPAStateManager first = managed(PCState.PCLEAN, 17);
        OpenJPAStateManager second = managed(PCState.PCLEAN, 17);
        when(store.exists(first, null)).thenReturn(false);
        when(store.exists(second, null)).thenReturn(false);

        Collection<?> failed = ImplHelper.loadAll(List.of(first, second), store,
            null, StoreManager.FORCE_LOAD_NONE, null, null);

        // Each failed operation contributes an entry, even for equal IDs.
        assertEquals(List.of(17, 17), new ArrayList<>(failed));
        verify(store).exists(first, null);
        verify(store).exists(second, null);
        verifyNoMoreInteractions(store);
    }

    // L2-H08
    @Test
    void storeExceptionEscapesAndStopsProcessing() {
        StoreManager store = mock(StoreManager.class);
        OpenJPAStateManager first = managed(PCState.PCLEAN, 1);
        OpenJPAStateManager later = mock(OpenJPAStateManager.class);
        IllegalStateException failure = new IllegalStateException("store unavailable");
        when(store.exists(first, null)).thenThrow(failure);

        // The loop does not catch exceptions from individual store operations.
        assertSame(failure, assertThrows(IllegalStateException.class,
            () -> ImplHelper.loadAll(List.of(first, later), store, null,
                StoreManager.FORCE_LOAD_NONE, null, null)));
        verifyNoInteractions(later);
    }

    private static final class SequenceFixture {
        final StoreContext context = mock(StoreContext.class);
        final ClassMetaData owner = mock(ClassMetaData.class);
        final SequenceMetaData metadata = mock(SequenceMetaData.class);
        final Seq sequence = mock(Seq.class);
        final ClassLoader loader = ImplHelperLLMSourceCodeZeroShotTest.class.getClassLoader();

        SequenceFixture() {
            when(context.getClassLoader()).thenReturn(loader);
            when(metadata.getInstance(loader)).thenReturn(sequence);
        }
    }

    // L2-H09
    @Test
    void sequenceIdentityUsesContextLoaderAndRequestedType() {
        SequenceFixture f = new SequenceFixture();
        when(f.owner.getIdentityStrategy()).thenReturn(ValueStrategies.SEQUENCE);
        when(f.owner.getIdentitySequenceMetaData()).thenReturn(f.metadata);
        when(f.sequence.next(f.context, f.owner)).thenReturn(123L);

        Object generated = ImplHelper.generateIdentityValue(f.context, f.owner, JavaTypes.STRING);

        assertEquals(JavaTypes.convert(123L, JavaTypes.STRING), generated);
        verify(f.metadata).getInstance(f.loader);
        verify(f.sequence).next(f.context, f.owner);
    }

    // L2-H11
    @Test
    void sequenceNullResultRemainsNull() {
        SequenceFixture f = new SequenceFixture();
        when(f.owner.getIdentityStrategy()).thenReturn(ValueStrategies.SEQUENCE);
        when(f.owner.getIdentitySequenceMetaData()).thenReturn(f.metadata);
        when(f.sequence.next(f.context, f.owner)).thenReturn(null);
        assertNull(ImplHelper.generateIdentityValue(f.context, f.owner, JavaTypes.INT));
        verify(f.sequence).next(f.context, f.owner);
    }

    // L2-H12
    @Test
    void unsupportedStrategiesReturnNullWithoutUsingSequences() {
        StoreContext context = mock(StoreContext.class);
        ClassMetaData owner = mock(ClassMetaData.class);
        FieldMetaData field = mock(FieldMetaData.class);
        when(field.getDefiningMetaData()).thenReturn(owner);
        when(field.getDeclaredTypeCode()).thenReturn(JavaTypes.STRING);
        for (int strategy : new int[] {ValueStrategies.NONE, ValueStrategies.NATIVE,
                ValueStrategies.AUTOASSIGN, ValueStrategies.INCREMENT, -1}) {
            when(owner.getIdentityStrategy()).thenReturn(strategy);
            when(field.getValueStrategy()).thenReturn(strategy);
            assertNull(ImplHelper.generateIdentityValue(context, owner, JavaTypes.LONG),
                "identity strategy " + strategy);
            assertNull(ImplHelper.generateFieldValue(context, field), "field strategy " + strategy);
        }
        verifyNoInteractions(context);
        verify(owner, never()).getIdentitySequenceMetaData();
        verify(field, never()).getValueSequenceMetaData();
    }

    private static void checkBothGenerators(int strategy, int typeCode,
                                            java.util.function.Consumer<Object> check) {
        StoreContext context = mock(StoreContext.class);
        ClassMetaData owner = mock(ClassMetaData.class);
        FieldMetaData field = mock(FieldMetaData.class);
        when(owner.getIdentityStrategy()).thenReturn(strategy);
        when(field.getDefiningMetaData()).thenReturn(owner);
        when(field.getValueStrategy()).thenReturn(strategy);
        when(field.getDeclaredTypeCode()).thenReturn(typeCode);
        check.accept(ImplHelper.generateIdentityValue(context, owner, typeCode));
        check.accept(ImplHelper.generateFieldValue(context, field));
        verifyNoInteractions(context);
    }

    // L2-H13
    @Test
    void stringUuidStrategiesProduceCompactNonemptyStrings() {
        for (int strategy : new int[] {ValueStrategies.UUID_STRING,
                ValueStrategies.UUID_TYPE4_STRING}) {
            checkBothGenerators(strategy, JavaTypes.STRING, value -> {
                String text = assertInstanceOf(String.class, value);
                assertFalse(text.isEmpty());
                // Assumes the compact string encoding is shorter than 32 hex digits.
                assertTrue(text.length() < 32);
            });
        }
    }

    // L2-H14
    @Test
    void hexadecimalUuidStrategiesProduceUnhyphenatedHexDigits() {
        for (int strategy : new int[] {ValueStrategies.UUID_HEX,
                ValueStrategies.UUID_TYPE4_HEX}) {
            checkBothGenerators(strategy, JavaTypes.STRING, value -> {
                String text = assertInstanceOf(String.class, value);
                // Assumes two hexadecimal digits for each of the 16 UUID bytes.
                assertTrue(text.matches("[0-9a-fA-F]{32}"));
            });
        }
    }

    // L2-H15
    @Test
    void canonicalUuidStrategyReturnsVersionFourText() {
        checkBothGenerators(ValueStrategies.UUID_TYPE4_CANON, JavaTypes.STRING, value -> {
            String text = assertInstanceOf(String.class, value);
            UUID uuid = UUID.fromString(text);
            assertEquals(uuid.toString(), text);
            assertEquals(4, uuid.version());
            assertEquals(2, uuid.variant());
        });
    }

    // L2-H16
    @Test
    void jpaUuidStrategyReturnsUuidObjects() {
        checkBothGenerators(ValueStrategies.UUID_JPA, JavaTypes.UUID_OBJ, value -> {
            UUID uuid = assertInstanceOf(UUID.class, value);
            assertEquals(4, uuid.version());
            assertEquals(2, uuid.variant());
        });
    }

    private static OpenJPAStateManager dirtyState(PCState state, boolean flushed,
                                                  boolean flushedDirty, BitSet dirty,
                                                  BitSet alreadyFlushed) {
        OpenJPAStateManager sm = mock(OpenJPAStateManager.class);
        when(sm.getPCState()).thenReturn(state);
        when(sm.isFlushed()).thenReturn(flushed);
        when(sm.isFlushedDirty()).thenReturn(flushedDirty);
        when(sm.getDirty()).thenReturn(dirty);
        when(sm.getFlushed()).thenReturn(alreadyFlushed);
        return sm;
    }

    // L2-H17
    @Test
    void unflushedDirtyInstanceIncludesAllDirtyFields() {
        BitSet dirty = bits(0, 63, 64, 130);
        OpenJPAStateManager sm = dirtyState(PCState.PDIRTY, false, false, dirty, bits(0));
        BitSet result = ImplHelper.getUpdateFields(sm);
        assertEquals(bits(0, 63, 64, 130), result);
        // The unflushed branch returns the original read-only mask.
        assertSame(dirty, result);
        verify(sm, never()).getFlushed();
    }

    // L2-H18
    @Test
    void emptyDirtyMaskProducesNoUpdate() {
        OpenJPAStateManager sm = dirtyState(PCState.PDIRTY, false, false, bits(), bits());
        assertNull(ImplHelper.getUpdateFields(sm));
    }

    // L2-H19
    @Test
    void redirtiedInstancesExcludeFlushedBitsWithoutModifyingEitherMask() {
        for (PCState state : new PCState[] {PCState.PDIRTY, PCState.PNEW}) {
            BitSet dirty = bits(0, 2, 65, 132);
            BitSet flushed = bits(0, 3, 65);
            OpenJPAStateManager sm = dirtyState(state, true, true, dirty, flushed);

            BitSet update = ImplHelper.getUpdateFields(sm);

            assertEquals(bits(2, 132), update);
            assertNotSame(dirty, update);
            assertEquals(bits(0, 2, 65, 132), dirty);
            assertEquals(bits(0, 3, 65), flushed);
        }
    }

    // L2-H20
    @Test
    void fullyFlushedMaskProducesNoUpdateEvenWhenMarkedDirtyAgain() {
        for (PCState state : new PCState[] {PCState.PDIRTY, PCState.PNEW}) {
            BitSet dirty = bits(1, 80);
            OpenJPAStateManager sm = dirtyState(state, true, true, dirty, bits(1, 2, 80));
            assertNull(ImplHelper.getUpdateFields(sm));
            assertEquals(bits(1, 80), dirty);
        }
    }

    // L2-H21
    @Test
    void flushedInstancesWithoutSubsequentChangesAreSkipped() {
        for (PCState state : new PCState[] {PCState.PDIRTY, PCState.PNEW}) {
            OpenJPAStateManager sm = dirtyState(state, true, false, bits(4), bits());
            assertNull(ImplHelper.getUpdateFields(sm));
            verify(sm, never()).getDirty();
        }
    }

    // L2-H22
    @Test
    void newInstanceAwaitingFirstFlushDoesNotNeedAnUpdate() {
        OpenJPAStateManager sm = dirtyState(PCState.PNEW, false, false, bits(4), bits());
        assertNull(ImplHelper.getUpdateFields(sm));
        verify(sm, never()).getDirty();
    }

    // L2-H23
    @Test
    void otherStatesDoNotProduceUpdatesEvenWithDirtyFields() {
        for (PCState state : new PCState[] {PCState.PCLEAN, PCState.HOLLOW,
                PCState.PDELETED, PCState.TDIRTY, PCState.PNONTRANSDIRTY, PCState.EDIRTY}) {
            OpenJPAStateManager sm = dirtyState(state, true, true, bits(2), bits());
            assertNull(ImplHelper.getUpdateFields(sm));
            verify(sm, never()).getDirty();
        }
    }

    // L2-H24
    @Test
    void closeDelegatesOnceToOpenJpaCloseable() throws Exception {
        Closeable resource = mock(Closeable.class);
        ImplHelper.close(resource);
        verify(resource).close();
        verifyNoMoreInteractions(resource);
    }

    // L2-H25
    @Test
    void closeIgnoresNullAndResourcesOutsideTheOpenJpaContract() {
        AutoCloseable other = mock(AutoCloseable.class);
        assertDoesNotThrow(() -> ImplHelper.close(null));
        assertDoesNotThrow(() -> ImplHelper.close(new Object()));
        ImplHelper.close(other);
        verifyNoInteractions(other);
    }

    // L2-H26
    @Test
    void closePropagatesTheOriginalRuntimeException() {
        IllegalArgumentException problem = new IllegalArgumentException("bad resource");
        Closeable resource = () -> { throw problem; };
        assertSame(problem, assertThrows(IllegalArgumentException.class,
            () -> ImplHelper.close(resource)));
    }

    // L2-H27
    @Test
    void closeWrapsCheckedExceptions() {
        IOException problem = new IOException("close failed");
        Closeable resource = () -> { throw problem; };
        GeneralException wrapper = assertThrows(GeneralException.class,
            () -> ImplHelper.close(resource));
        // Assumes GeneralException exposes the supplied exception as its cause.
        assertSame(problem, wrapper.getCause());
    }

    // L2-H28
    @Test
    void closeDoesNotInterceptErrors() {
        AssertionError problem = new AssertionError("fatal");
        Closeable resource = () -> { throw problem; };
        assertSame(problem, assertThrows(AssertionError.class, () -> ImplHelper.close(resource)));
    }

    // L2-H29
    @Test
    void enhancedTypesAndRecordsBypassTheRuntimeEnhancementSetting() {
        OpenJPAConfiguration conf = mock(OpenJPAConfiguration.class);
        when(conf.getRuntimeUnenhancedClassesConstant())
            .thenReturn(RuntimeUnenhancedClassesModes.UNSUPPORTED);
        assertTrue(ImplHelper.isManagedType(conf, PersistenceCapable.class));
        assertTrue(ImplHelper.isManagedType(conf, ReflectingPersistenceCapable.class));
        assertTrue(ImplHelper.isManagedType(conf, Address.class));
        assertTrue(ImplHelper.isManagedType(null, Address.class));
        verify(conf, never()).getRuntimeUnenhancedClassesConstant();
    }

    // L2-H30
    @Test
    void unregisteredObjectsAndRecordsRequireRegistrationForInstanceManagement() {
        OpenJPAConfiguration conf = mock(OpenJPAConfiguration.class);
        when(conf.getRuntimeUnenhancedClassesConstant())
            .thenReturn(RuntimeUnenhancedClassesModes.SUPPORTED);
        Plain ordinary = new Plain();
        Address record = new Address("Rome");
        assertFalse(ImplHelper.isManagedType(null, Plain.class));
        assertFalse(ImplHelper.isManagedType(conf, Plain.class));
        assertFalse(ImplHelper.isManageable(ordinary));
        assertFalse(ImplHelper.isManageable(record));
        assertFalse(ImplHelper.isManageable(null));
        assertNull(ImplHelper.toPersistenceCapable(ordinary, conf));
        assertNull(ImplHelper.toPersistenceCapable(record, conf));
        assertNull(ImplHelper.toPersistenceCapable(null, null));
    }

    // L2-H31
    @Test
    void nullManagedTypeFailsAtTheFirstAssignabilityCheck() {
        // Null type behavior is unspecified; Class.isAssignableFrom is called first.
        assertThrows(NullPointerException.class, () -> ImplHelper.isManagedType(null, null));
    }

    // L2-H32
    @Test
    void persistenceCapableInstanceIsReturnedWithoutConsultingContext() {
        PersistenceCapable pc = mock(PersistenceCapable.class);
        StateManager context = mock(StateManager.class);
        assertTrue(ImplHelper.isManageable(pc));
        assertSame(pc, ImplHelper.toPersistenceCapable(pc, context));
        assertSame(pc, ImplHelper.toPersistenceCapable(pc, null));
        verifyNoInteractions(context);
    }

    // L2-H33
    @Test
    void assignabilityHandlesNullOnEitherSide() {
        assertFalse(ImplHelper.isAssignable(null, null));
        assertFalse(ImplHelper.isAssignable(Object.class, null));
        assertFalse(ImplHelper.isAssignable(null, String.class));
    }

    // L2-H34
    @Test
    void assignabilityCachesPositiveAndNegativePairsInTheCorrectDirection() {
        for (int pass = 0; pass < 3; pass++) {
            assertTrue(ImplHelper.isAssignable(Plain.class, OrdinaryChild.class));
            assertFalse(ImplHelper.isAssignable(Plain.class, Address.class));
            assertTrue(ImplHelper.isAssignable(Plain.class, Plain.class));
            assertFalse(ImplHelper.isAssignable(OrdinaryChild.class, Plain.class));
            assertTrue(ImplHelper.isAssignable(List.class, ArrayList.class));
            assertFalse(ImplHelper.isAssignable(ArrayList.class, List.class));
        }
    }

    // L2-H35
    @Test
    void assignabilityPreservesPrimitiveAndArrayRules() {
        assertTrue(ImplHelper.isAssignable(int.class, int.class));
        assertFalse(ImplHelper.isAssignable(int.class, Integer.class));
        assertFalse(ImplHelper.isAssignable(long.class, int.class));
        assertTrue(ImplHelper.isAssignable(Object[].class, String[].class));
        assertFalse(ImplHelper.isAssignable(Object[].class, int[].class));
        assertTrue(ImplHelper.isAssignable(Object.class, int[].class));
    }

    // L2-H36
    @Test
    void registeredRawTypeRespectsRuntimeModeButInstanceCheckOnlyNeedsRegistration()
            throws Exception {
        try (RegisteredType fixture = new RegisteredType()) {
            OpenJPAConfiguration conf = mock(OpenJPAConfiguration.class);
            Object raw = fixture.newInstance();
            assertTrue(ImplHelper.isManageable(raw));
            assertTrue(ImplHelper.isManagedType(null, fixture.type));
            when(conf.getRuntimeUnenhancedClassesConstant())
                .thenReturn(RuntimeUnenhancedClassesModes.SUPPORTED);
            assertTrue(ImplHelper.isManagedType(conf, fixture.type));
            when(conf.getRuntimeUnenhancedClassesConstant())
                .thenReturn(RuntimeUnenhancedClassesModes.WARN);
            assertFalse(ImplHelper.isManagedType(conf, fixture.type));
            when(conf.getRuntimeUnenhancedClassesConstant())
                .thenReturn(RuntimeUnenhancedClassesModes.UNSUPPORTED);
            assertFalse(ImplHelper.isManagedType(conf, fixture.type));
        }
    }

    // L2-H37
    @Test
    void rawInstanceWithoutConfigurationOrCachedWrapperCannotBeConverted()
            throws Exception {
        try (RegisteredType fixture = new RegisteredType()) {
            Object raw = fixture.newInstance();
            StateManager manager = mock(StateManager.class);
            when(manager.getGenericContext()).thenReturn(new Object());
            assertNull(ImplHelper.toPersistenceCapable(raw, null));
            assertNull(ImplHelper.toPersistenceCapable(raw, new Object()));
            assertNull(ImplHelper.toPersistenceCapable(raw, manager));
            verify(manager).getGenericContext();
        }
    }

    // L2-H38
    @Test
    void stateManagerSuppliesConfigurationFromStoreContext() throws Exception {
        try (RegisteredType fixture = new RegisteredType()) {
            Object raw = fixture.newInstance();
            StateManager manager = mock(StateManager.class);
            StoreContext store = mock(StoreContext.class);
            when(manager.getGenericContext()).thenReturn(store);
            when(store.getConfiguration()).thenReturn(null);
            assertNull(ImplHelper.toPersistenceCapable(raw, manager));
            verify(store).getConfiguration();
        }
    }

    // L2-H39
    @Test
    void configurationCreatesAReflectingWrapperAndCachesItForLaterLookups()
            throws Exception {
        try (RegisteredType fixture = new RegisteredType()) {
            Object raw = fixture.newInstance();
            // Assumes the reflecting constructor can use mocked metadata for a fieldless type.
            OpenJPAConfiguration conf = mock(OpenJPAConfiguration.class, RETURNS_DEEP_STUBS);
            PersistenceCapable pc = ImplHelper.toPersistenceCapable(raw, conf);
            assertInstanceOf(ReflectingPersistenceCapable.class, pc);
            assertSame(raw, ImplHelper.getManagedInstance(pc));
            assertSame(pc, ImplHelper.toPersistenceCapable(raw, null));
            assertSame(pc, ImplHelper.toPersistenceCapable(raw, conf));
        }
    }

    // L2-H40
    @Test
    void registrationUsesIdentityAndReplacementAffectsOnlyTheSameObject()
            throws Exception {
        try (RegisteredType fixture = new RegisteredType()) {
            Object first = fixture.newInstance();
            Object second = fixture.newInstance();
            assertNotSame(first, second);
            assertEquals(first, second);
            assertEquals(first.hashCode(), second.hashCode());
            PersistenceCapable firstPc = mock(PersistenceCapable.class);
            PersistenceCapable secondPc = mock(PersistenceCapable.class);
            PersistenceCapable replacement = mock(PersistenceCapable.class);

            ImplHelper.registerUnenhancedInstance(first, firstPc);
            assertSame(firstPc, ImplHelper.toPersistenceCapable(first, null));
            assertNull(ImplHelper.toPersistenceCapable(second, null));
            ImplHelper.registerUnenhancedInstance(second, secondPc);
            assertSame(firstPc, ImplHelper.toPersistenceCapable(first, null));
            assertSame(secondPc, ImplHelper.toPersistenceCapable(second, null));

            ImplHelper.registerUnenhancedInstance(first, replacement);
            assertSame(replacement, ImplHelper.toPersistenceCapable(first, null));
            assertSame(secondPc, ImplHelper.toPersistenceCapable(second, null));
        }
    }

    // L2-H41
    @Test
    void explicitRegistrationCanPointAtAWrapperManagingAnotherCopy() throws Exception {
        try (RegisteredType fixture = new RegisteredType()) {
            Object original = fixture.newInstance();
            Object copy = fixture.newInstance();
            ReflectingPersistenceCapable pc = mock(ReflectingPersistenceCapable.class);
            when(pc.getManagedInstance()).thenReturn(copy);

            ImplHelper.registerUnenhancedInstance(original, pc);

            assertSame(pc, ImplHelper.toPersistenceCapable(original, null));
            assertSame(copy, ImplHelper.getManagedInstance(pc));
            assertNull(ImplHelper.toPersistenceCapable(copy, null));
        }
    }

    // L2-H42
    @Test
    void reflectingRegistrationUsesTheManagedInstanceAndReplacesItsMapping()
            throws Exception {
        try (RegisteredType fixture = new RegisteredType()) {
            Object raw = fixture.newInstance();
            ReflectingPersistenceCapable pc = mock(ReflectingPersistenceCapable.class);
            when(pc.getManagedInstance()).thenReturn(raw);
            ImplHelper.registerUnenhancedInstance(raw, mock(PersistenceCapable.class));

            ImplHelper.registerPersistenceCapable(pc);

            verify(pc).getManagedInstance();
            assertSame(pc, ImplHelper.toPersistenceCapable(raw, null));
            assertSame(pc, ImplHelper.toPersistenceCapable(raw, mock(OpenJPAConfiguration.class)));
        }
    }

    // L2-H43
    @Test
    void mappingAloneDoesNotMakeAnUnregisteredClassManageable() {
        Address raw = new Address("Milan");
        ImplHelper.registerUnenhancedInstance(raw, mock(PersistenceCapable.class));
        // The registry check precedes the instance-map lookup.
        assertFalse(ImplHelper.isManageable(raw));
        assertNull(ImplHelper.toPersistenceCapable(raw, null));
    }

    // L2-H44
    @Test
    void getManagedInstanceReturnsNonProvidersUnchangedIncludingNull() {
        Object raw = new Plain();
        assertSame(raw, ImplHelper.getManagedInstance(raw));
        assertNull(ImplHelper.getManagedInstance(null));
    }

    // L2-H45
    @Test
    void getManagedInstanceUnwrapsExactlyOneProviderAndAllowsNull() {
        Object raw = new Plain();
        ManagedInstanceProvider inner = () -> raw;
        ManagedInstanceProvider outer = () -> inner;
        ManagedInstanceProvider empty = () -> null;
        // The source performs one provider call, with no recursive unwrapping.
        assertSame(inner, ImplHelper.getManagedInstance(outer));
        assertSame(raw, ImplHelper.getManagedInstance(inner));
        assertNull(ImplHelper.getManagedInstance(empty));
    }

    // L2-H46
    @Test
    void entityClassPreservesOrdinaryClassesAndHandlesNull() {
        assertNull(ImplHelper.getEntityClass(null));
        assertSame(Plain.class, ImplHelper.getEntityClass(new Plain()));
        assertSame(OrdinaryChild.class, ImplHelper.getEntityClass(new OrdinaryChild()));
        assertSame(Address.class, ImplHelper.getEntityClass(new Address("Pisa")));
        assertSame(Marker$pcsubclassExtra.class,
            ImplHelper.getEntityClass(new Marker$pcsubclassExtra()));
        assertSame(String[].class, ImplHelper.getEntityClass(new String[0]));
    }

    // L2-H47
    @Test
    void entityClassWalksConsecutiveEnhancerSubclassesAndStopsAtOrdinaryClass()
            throws Exception {
        FixtureLoader loader = new FixtureLoader();
        String prefix = PCEnhancer.class.getPackageName() + ".ImplHelperFixture";
        Class<?> base = loader.subclass(prefix + "Entity", Object.class);
        Class<?> first = loader.subclass(prefix + "Entity" + PCEnhancer.PCSUBCLASS_SUFFIX, base);
        Class<?> second = loader.subclass(prefix + "Nested" + PCEnhancer.PCSUBCLASS_SUFFIX, first);
        Class<?> ordinary = loader.subclass(prefix + "Custom", second);
        assertTrue(PCEnhancer.isPCSubclassName(first.getName()));
        assertTrue(PCEnhancer.isPCSubclassName(second.getName()));
        assertSame(base, ImplHelper.getEntityClass(first.getConstructor().newInstance()));
        assertSame(base, ImplHelper.getEntityClass(second.getConstructor().newInstance()));
        assertSame(ordinary, ImplHelper.getEntityClass(ordinary.getConstructor().newInstance()));
    }

    /** All instances of the same concrete fixture type compare equal. */
    public static class EqualValue {
        @Override
        public boolean equals(Object other) {
            return other != null && getClass() == other.getClass();
        }

        @Override
        public int hashCode() {
            return 37;
        }
    }

    /**
     * Give each registration a private loader so cleanup never deregisters
     * unrelated OpenJPA classes loaded by the application or test runner.
     */
    private static final class RegisteredType implements AutoCloseable {
        private final FixtureLoader loader = new FixtureLoader();
        final Class<?> type;

        RegisteredType() throws IOException {
            type = loader.subclass("org.apache.openjpa.util.ImplHelperRawValue", EqualValue.class);
            PersistenceCapable prototype = mock(PersistenceCapable.class);
            PersistenceCapable delegate = mock(PersistenceCapable.class);
            when(prototype.pcNewInstance(null, false)).thenReturn(delegate);
            when(prototype.pcNewInstance(null, true)).thenReturn(delegate);
            PCRegistry.register(type, new String[0], new Class<?>[0], new byte[0],
                null, type.getName(), prototype);
        }

        Object newInstance() throws ReflectiveOperationException {
            return type.getConstructor().newInstance();
        }

        @Override
        public void close() {
            PCRegistry.deRegister(loader);
        }
    }

    /**
     * Defines a public, fieldless subclass with a public constructor calling
     * super(). This permits exact enhancer binary names and isolated registry
     * entries without a compiler, bytecode library or files on disk.
     */
    private static final class FixtureLoader extends ClassLoader {
        FixtureLoader() {
            super(ImplHelperLLMSourceCodeZeroShotTest.class.getClassLoader());
        }

        Class<?> subclass(String name, Class<?> parent) throws IOException {
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            try (DataOutputStream out = new DataOutputStream(buffer)) {
                out.writeInt(0xCAFEBABE);
                out.writeShort(0);
                out.writeShort(61); // Java 17
                out.writeShort(10); // nine constant pool entries
                utf8(out, name.replace('.', '/'));                // #1
                out.writeByte(7);
                out.writeShort(1);                                 // #2 Class
                utf8(out, parent.getName().replace('.', '/'));     // #3
                out.writeByte(7);
                out.writeShort(3);                                 // #4 Class
                utf8(out, "<init>");                               // #5
                utf8(out, "()V");                                  // #6
                utf8(out, "Code");                                 // #7
                out.writeByte(12);
                out.writeShort(5);
                out.writeShort(6);                                 // #8 NameAndType
                out.writeByte(10);
                out.writeShort(4);
                out.writeShort(8);                                 // #9 super.<init>
                out.writeShort(0x0021); // public, ACC_SUPER
                out.writeShort(2);
                out.writeShort(4);
                out.writeShort(0); // interfaces
                out.writeShort(0); // fields
                out.writeShort(1); // methods
                out.writeShort(1); // public
                out.writeShort(5);
                out.writeShort(6);
                out.writeShort(1); // method attributes
                out.writeShort(7); // Code
                out.writeInt(17);
                out.writeShort(1); // max stack
                out.writeShort(1); // max locals
                out.writeInt(5);
                out.writeByte(0x2a); // aload_0
                out.writeByte(0xb7); // invokespecial
                out.writeShort(9);
                out.writeByte(0xb1); // return
                out.writeShort(0); // exception handlers
                out.writeShort(0); // code attributes
                out.writeShort(0); // class attributes
            }
            byte[] bytes = buffer.toByteArray();
            return defineClass(name, bytes, 0, bytes.length);
        }

        private static void utf8(DataOutputStream out, String text) throws IOException {
            out.writeByte(1);
            out.writeUTF(text);
        }
    }
}
