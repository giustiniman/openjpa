package org.apache.openjpa.util;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.lang.reflect.Proxy;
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
import org.mockito.Answers;

import static org.apache.openjpa.enhance.RuntimeUnenhancedClassesModes.SUPPORTED;
import static org.apache.openjpa.enhance.RuntimeUnenhancedClassesModes.UNSUPPORTED;
import static org.apache.openjpa.enhance.RuntimeUnenhancedClassesModes.WARN;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

// ISW2 L3 (few-shot examples). IDs refer to the original LLM generation.
class ImplHelperLLMFewShotTest {

    // L3-H01
    @Test
    void publicDefaultConstructorCreatesDistinctInstances() {
        assertNotSame(new ImplHelper(), new ImplHelper());
    }

    // L3-H02
    @Test
    void emptyBatchDoesNotConsultStore() {
        var store = mock(StoreManager.class);

        Collection<?> failed = ImplHelper.loadAll(List.of(), store, null,
            StoreManager.FORCE_LOAD_NONE, null, null);

        assertTrue(failed.isEmpty());
        verifyNoInteractions(store);
    }

    // L3-H03
    @Test
    void uninitializedManagerTakesPrecedenceOverForcedLoading() {
        var store = mock(StoreManager.class);
        var sm = mock(OpenJPAStateManager.class);
        var fetch = mock(FetchConfiguration.class);
        var data = new Object();
        when(sm.getManagedInstance()).thenReturn(null);
        when(store.initialize(sm, PCState.PCLEAN, fetch, data)).thenReturn(true);

        Collection<?> failed = ImplHelper.loadAll(List.of(sm), store, PCState.PCLEAN,
            StoreManager.FORCE_LOAD_REFRESH, fetch, data);

        assertTrue(failed.isEmpty());
        verify(store).initialize(sm, PCState.PCLEAN, fetch, data);
        verifyNoMoreInteractions(store);
        verify(sm, never()).getContext();
        verify(sm, never()).getId();
    }

    // L3-H04
    @Test
    void nonHollowInstanceWithoutForceOnlyChecksExistence() {
        var sm = managed(PCState.PDIRTY);
        var store = mock(StoreManager.class);
        when(store.exists(sm, null)).thenReturn(true);

        Collection<?> failed = ImplHelper.loadAll(List.of(sm), store, null,
            StoreManager.FORCE_LOAD_NONE, null, null);

        assertTrue(failed.isEmpty());
        verify(store).exists(sm, null);
        verifyNoMoreInteractions(store);
        verify(sm, never()).getContext();
        verify(sm, never()).getId();
    }

    // L3-H06
    @Test
    void hollowInstanceLoadsEvenWithNoForceAndAnEmptyFieldMask() {
        var sm = managed(PCState.HOLLOW);
        var store = mock(StoreManager.class);
        BitSet fields = bits();
        configureLoad(sm, null, fields, 4);
        when(store.load(sm, fields, null, 4, null)).thenReturn(true);

        Collection<?> failed = ImplHelper.loadAll(List.of(sm), store, null,
            StoreManager.FORCE_LOAD_NONE, null, null);

        assertTrue(failed.isEmpty());
        verify(store).load(sm, fields, null, 4, null);
        verifyNoMoreInteractions(store);
    }

    // L3-H07
    @Test
    void mixedBatchCollectsOnlyFailedIdsAndContinuesAfterFailures() {
        var store = mock(StoreManager.class);
        var fetch = mock(FetchConfiguration.class);
        var data = new Object();
        var uninitialized = mock(OpenJPAStateManager.class);
        var present = managed(PCState.PCLEAN);
        var hollow = managed(PCState.HOLLOW);
        var absent = managed(PCState.PDIRTY);
        BitSet fields = bits(3, 5);
        configureLoad(hollow, fetch, fields, 8);
        when(uninitialized.getId()).thenReturn("first");
        when(hollow.getId()).thenReturn("second");
        when(absent.getId()).thenReturn("first");
        when(store.initialize(uninitialized, PCState.PCLEAN, fetch, data)).thenReturn(false);
        when(store.exists(present, data)).thenReturn(true);
        when(store.load(hollow, fields, fetch, 8, data)).thenReturn(false);
        when(store.exists(absent, data)).thenReturn(false);

        Collection<?> failed = ImplHelper.loadAll(
            List.of(uninitialized, present, hollow, absent), store, PCState.PCLEAN,
            StoreManager.FORCE_LOAD_NONE, fetch, data);

        // The implementation preserves traversal order and duplicate failure IDs.
        assertEquals(List.of("first", "second", "first"), new ArrayList<>(failed));
        var order = inOrder(store);
        order.verify(store).initialize(uninitialized, PCState.PCLEAN, fetch, data);
        order.verify(store).exists(present, data);
        order.verify(store).load(hollow, fields, fetch, 8, data);
        order.verify(store).exists(absent, data);
        verifyNoMoreInteractions(store);
        verify(present, never()).getId();
    }

    // L3-H08
    @Test
    void storeExceptionEscapesWithoutProcessingLaterManagers() {
        var first = managed(PCState.PCLEAN);
        var later = mock(OpenJPAStateManager.class);
        var store = mock(StoreManager.class);
        var problem = new IllegalStateException("store unavailable");
        when(store.exists(first, null)).thenThrow(problem);

        assertSame(problem, assertThrows(IllegalStateException.class,
            () -> ImplHelper.loadAll(List.of(first, later), store, null,
                StoreManager.FORCE_LOAD_NONE, null, null)));
        verifyNoInteractions(later);
    }

    private static OpenJPAStateManager managed(PCState state) {
        var sm = mock(OpenJPAStateManager.class);
        when(sm.getManagedInstance()).thenReturn(new Object());
        when(sm.getPCState()).thenReturn(state);
        return sm;
    }

    private static void configureLoad(OpenJPAStateManager sm, FetchConfiguration fetch,
            BitSet fields, int level) {
        var ctx = mock(StoreContext.class);
        var locks = mock(LockManager.class);
        when(sm.getContext()).thenReturn(ctx);
        when(ctx.getLockManager()).thenReturn(locks);
        when(locks.getLockLevel(sm)).thenReturn(level);
        when(sm.getUnloaded(fetch)).thenReturn(fields);
    }

    // L3-H09
    @Test
    void identitySequenceUsesContextLoaderAndConvertsNextValueToRequestedType() {
        var ctx = mock(StoreContext.class);
        var meta = mock(ClassMetaData.class);
        var sequenceMeta = mock(SequenceMetaData.class);
        var sequence = mock(Seq.class);
        var loader = new ClassLoader(getClass().getClassLoader()) { };
        when(meta.getIdentityStrategy()).thenReturn(ValueStrategies.SEQUENCE);
        when(meta.getIdentitySequenceMetaData()).thenReturn(sequenceMeta);
        when(ctx.getClassLoader()).thenReturn(loader);
        when(sequenceMeta.getInstance(loader)).thenReturn(sequence);
        when(sequence.next(ctx, meta)).thenReturn(73L);

        Object value = ImplHelper.generateIdentityValue(ctx, meta, JavaTypes.INT_OBJ);

        assertEquals(Integer.valueOf(73), value);
        verify(sequenceMeta).getInstance(loader);
        verify(sequence).next(ctx, meta);
    }

    // L3-H11
    @Test
    void nullSequenceValueRemainsNull() {
        var ctx = mock(StoreContext.class);
        var meta = mock(ClassMetaData.class);
        var sequenceMeta = mock(SequenceMetaData.class);
        var sequence = mock(Seq.class);
        when(meta.getIdentityStrategy()).thenReturn(ValueStrategies.SEQUENCE);
        when(meta.getIdentitySequenceMetaData()).thenReturn(sequenceMeta);
        when(ctx.getClassLoader()).thenReturn(null);
        when(sequenceMeta.getInstance(null)).thenReturn(sequence);
        when(sequence.next(ctx, meta)).thenReturn(null);

        assertNull(ImplHelper.generateIdentityValue(ctx, meta, JavaTypes.LONG));
        verify(sequence).next(ctx, meta);
    }

    // L3-H12
    @Test
    void strategiesWithoutLocalGeneratorsReturnNullForIdentitiesAndFields() {
        for (int strategy : new int[] {ValueStrategies.NONE, ValueStrategies.NATIVE,
                ValueStrategies.AUTOASSIGN, ValueStrategies.INCREMENT, -1}) {
            var meta = mock(ClassMetaData.class);
            when(meta.getIdentityStrategy()).thenReturn(strategy);
            var field = field(meta, strategy, JavaTypes.INT);

            assertNull(ImplHelper.generateIdentityValue(null, meta, JavaTypes.INT));
            assertNull(ImplHelper.generateFieldValue(null, field));
            verify(meta, never()).getIdentitySequenceMetaData();
            verify(field, never()).getValueSequenceMetaData();
        }
    }

    // L3-H13
    @Test
    void fieldWithoutStrategyDoesNotInheritIdentityGenerator() {
        var meta = mock(ClassMetaData.class);
        when(meta.getIdentityStrategy()).thenReturn(ValueStrategies.UUID_JPA);
        var field = field(meta, ValueStrategies.NONE, JavaTypes.UUID_OBJ);

        assertNull(ImplHelper.generateFieldValue(null, field));
    }

    // L3-H14
    @Test
    void uuidStringStrategiesProduceCompactStringsForBothMetadataSources() {
        for (int strategy : new int[] {ValueStrategies.UUID_STRING,
                ValueStrategies.UUID_TYPE4_STRING}) {
            for (Object value : generatedValues(strategy, JavaTypes.STRING)) {
                // Assume UUIDGenerator's compact string encodes one character per UUID byte.
                assertEquals(16, assertInstanceOf(String.class, value).length());
            }
        }
    }

    // L3-H15
    @Test
    void uuidHexStrategiesProduceHexDigitsForBothMetadataSources() {
        for (int strategy : new int[] {ValueStrategies.UUID_HEX,
                ValueStrategies.UUID_TYPE4_HEX}) {
            for (Object value : generatedValues(strategy, JavaTypes.STRING)) {
                // Assume UUIDGenerator encodes all 16 bytes without separators.
                assertTrue(assertInstanceOf(String.class, value).matches("[0-9a-fA-F]{32}"));
            }
        }
    }

    // L3-H16
    @Test
    void canonicalStrategyProducesCanonicalVersionFourStrings() {
        for (Object value : generatedValues(ValueStrategies.UUID_TYPE4_CANON, JavaTypes.STRING)) {
            String text = assertInstanceOf(String.class, value);
            UUID uuid = UUID.fromString(text);
            assertEquals(uuid.toString(), text);
            assertEquals(4, uuid.version());
            assertEquals(2, uuid.variant());
        }
    }

    // L3-H17
    @Test
    void jpaStrategyProducesVersionFourUuidObjects() {
        for (Object value : generatedValues(ValueStrategies.UUID_JPA, JavaTypes.UUID_OBJ)) {
            UUID uuid = assertInstanceOf(UUID.class, value);
            assertEquals(4, uuid.version());
            assertEquals(2, uuid.variant());
        }
    }

    private static Object[] generatedValues(int strategy, int type) {
        var identityMeta = mock(ClassMetaData.class);
        when(identityMeta.getIdentityStrategy()).thenReturn(strategy);
        var field = field(mock(ClassMetaData.class), strategy, type);
        return new Object[] {
            ImplHelper.generateIdentityValue(null, identityMeta, type),
            ImplHelper.generateFieldValue(null, field)
        };
    }

    private static FieldMetaData field(ClassMetaData owner, int strategy, int type) {
        var field = mock(FieldMetaData.class);
        when(field.getDefiningMetaData()).thenReturn(owner);
        when(field.getValueStrategy()).thenReturn(strategy);
        when(field.getDeclaredTypeCode()).thenReturn(type);
        return field;
    }

    // L3-H18
    @Test
    void unflushedDirtyInstanceIncludesAllDirtyFields() {
        var dirty = bits(0, 3, 126);
        var sm = updateManager(PCState.PDIRTY, false, false, dirty, bits(0, 3));

        BitSet update = ImplHelper.getUpdateFields(sm);

        assertEquals(bits(0, 3, 126), update);
        // Before the first flush the implementation returns the original mask.
        assertSame(dirty, update);
        verify(sm, never()).getFlushed();
    }

    // L3-H19
    @Test
    void emptyDirtyMaskProducesNoUpdate() {
        var sm = updateManager(PCState.PDIRTY, false, false, bits(), bits());

        assertNull(ImplHelper.getUpdateFields(sm));
    }

    // L3-H20
    @Test
    void alreadyFlushedWithoutNewChangesDoesNotReadDirtyMask() {
        var sm = updateManager(PCState.PDIRTY, true, false, bits(1), bits());

        assertNull(ImplHelper.getUpdateFields(sm));
        verify(sm, never()).getDirty();
    }

    // L3-H21
    @Test
    void newInstanceNeedsChangesAfterFlushBeforeItCanBeUpdated() {
        for (boolean flushed : new boolean[] {false, true}) {
            var sm = updateManager(PCState.PNEW, flushed, false, bits(7), bits());

            assertNull(ImplHelper.getUpdateFields(sm));
            verify(sm, never()).getDirty();
        }
    }

    // L3-H22
    @Test
    void dirtyAndNewInstancesExcludeFlushedBitsWithoutModifyingEitherMask() {
        for (PCState state : List.of(PCState.PDIRTY, PCState.PNEW)) {
            BitSet dirty = bits(0, 2, 65, 99);
            BitSet flushed = bits(2, 4, 65);
            var sm = updateManager(state, true, true, dirty, flushed);

            BitSet update = ImplHelper.getUpdateFields(sm);

            assertEquals(bits(0, 99), update);
            assertNotSame(dirty, update);
            update.clear();
            assertEquals(bits(0, 2, 65, 99), dirty);
            assertEquals(bits(2, 4, 65), flushed);
        }
    }

    // L3-H23
    @Test
    void allDirtyFieldsAlreadyFlushedProducesNoUpdate() {
        for (PCState state : List.of(PCState.PDIRTY, PCState.PNEW)) {
            BitSet dirty = bits(1, 70);
            var sm = updateManager(state, true, true, dirty, bits(1, 42, 70));

            assertNull(ImplHelper.getUpdateFields(sm));
            assertEquals(bits(1, 70), dirty);
        }
    }

    // L3-H24
    @Test
    void otherStatesDoNotUpdateEvenWithFlushedDirtyFlag() {
        for (PCState state : List.of(PCState.PCLEAN, PCState.HOLLOW, PCState.PDELETED,
                PCState.PNEWDELETED, PCState.TDIRTY, PCState.EDIRTY, PCState.PNONTRANSDIRTY)) {
            var sm = updateManager(state, true, true, bits(0), bits());

            assertNull(ImplHelper.getUpdateFields(sm));
            verify(sm, never()).getDirty();
        }
    }

    private static OpenJPAStateManager updateManager(PCState state, boolean flushed,
            boolean changed, BitSet dirty, BitSet flushedFields) {
        var sm = mock(OpenJPAStateManager.class);
        when(sm.getPCState()).thenReturn(state);
        when(sm.isFlushed()).thenReturn(flushed);
        when(sm.isFlushedDirty()).thenReturn(changed);
        when(sm.getDirty()).thenReturn(dirty);
        when(sm.getFlushed()).thenReturn(flushedFields);
        return sm;
    }

    private static BitSet bits(int... indexes) {
        BitSet result = new BitSet();
        for (int index : indexes) {
            result.set(index);
        }
        return result;
    }

    // L3-H25
    @Test
    void closeInvokesOpenJpaCloseableExactlyOnce() throws Exception {
        var resource = mock(Closeable.class);

        ImplHelper.close(resource);

        verify(resource).close();
        verifyNoMoreInteractions(resource);
    }

    // L3-H26
    @Test
    void closeIgnoresNullOrdinaryObjectsAndJdkOnlyCloseables() {
        var resource = mock(java.io.Closeable.class);

        assertDoesNotThrow(() -> ImplHelper.close(null));
        assertDoesNotThrow(() -> ImplHelper.close(new Object()));
        ImplHelper.close(resource);

        verifyNoInteractions(resource);
    }

    // L3-H27
    @Test
    void closeRethrowsOriginalRuntimeException() throws Exception {
        var resource = mock(Closeable.class);
        var problem = new IllegalArgumentException("close");
        doThrow(problem).when(resource).close();

        assertSame(problem, assertThrows(IllegalArgumentException.class,
            () -> ImplHelper.close(resource)));
    }

    // L3-H28
    @Test
    void closeWrapsCheckedFailureInGeneralException() throws Exception {
        var resource = mock(Closeable.class);
        var problem = new IOException("close");
        doThrow(problem).when(resource).close();

        GeneralException failure = assertThrows(GeneralException.class,
            () -> ImplHelper.close(resource));

        // Assume GeneralException exposes the wrapped exception as its cause.
        assertSame(problem, failure.getCause());
    }

    // L3-H29
    @Test
    void closeDoesNotInterceptErrors() {
        var problem = new AssertionError("close");
        Closeable resource = () -> { throw problem; };

        assertSame(problem, assertThrows(AssertionError.class,
            () -> ImplHelper.close(resource)));
    }

    // L3-H30
    @Test
    void persistenceCapableTypesAndInstancesBypassRuntimePolicy() {
        var conf = configuration(UNSUPPORTED);
        var pc = mock(PersistenceCapable.class);

        assertTrue(ImplHelper.isManagedType(conf, PersistenceCapable.class));
        assertTrue(ImplHelper.isManagedType(conf, pc.getClass()));
        assertTrue(ImplHelper.isManageable(pc));
        verify(conf, never()).getRuntimeUnenhancedClassesConstant();
    }

    // L3-H31
    @Test
    void unregisteredRecordIsAManagedTypeButItsInstanceIsNotManageable() {
        var conf = configuration(UNSUPPORTED);
        assertFalse(PCRegistry.isRegistered(Address.class));

        assertTrue(ImplHelper.isManagedType(null, Address.class));
        assertTrue(ImplHelper.isManagedType(conf, Address.class));
        assertFalse(ImplHelper.isManageable(new Address("Main")));
        verify(conf, never()).getRuntimeUnenhancedClassesConstant();
    }

    // L3-H32
    @Test
    void unregisteredOrdinaryTypeAndInstanceAreRejected() {
        assertFalse(PersistenceCapable.class.isAssignableFrom(Ordinary.class));
        assertFalse(PCRegistry.isRegistered(Ordinary.class));

        assertFalse(ImplHelper.isManagedType(null, Ordinary.class));
        assertFalse(ImplHelper.isManagedType(configuration(SUPPORTED), Ordinary.class));
        assertFalse(ImplHelper.isManagedType(configuration(UNSUPPORTED), Ordinary.class));
        assertFalse(ImplHelper.isManagedType(configuration(WARN), Ordinary.class));
        assertFalse(ImplHelper.isManageable(new Ordinary()));
        assertFalse(ImplHelper.isManageable(null));
    }

    // L3-H33
    @Test
    void nullTypeFailsAtInitialAssignableFromCheck() {
        // The implementation calls Class.isAssignableFrom before its null guards.
        assertThrows(NullPointerException.class, () -> ImplHelper.isManagedType(null, null));
    }

    // L3-H34
    @Test
    void registeredUnenhancedTypeRequiresSupportedPolicyOrNoConfiguration() {
        try (var fixture = new RegisteredType()) {
            Class<?> type = fixture.instance.getClass();

            assertTrue(ImplHelper.isManagedType(null, type));
            assertTrue(ImplHelper.isManagedType(configuration(SUPPORTED), type));
            assertFalse(ImplHelper.isManagedType(configuration(UNSUPPORTED), type));
            assertFalse(ImplHelper.isManagedType(configuration(WARN), type));
            assertTrue(ImplHelper.isManageable(fixture.instance));
        }
    }

    // L3-H35
    @Test
    void assignabilityRejectsEitherMissingClass() {
        assertFalse(ImplHelper.isAssignable(null, Ordinary.class));
        assertFalse(ImplHelper.isAssignable(Ordinary.class, null));
        assertFalse(ImplHelper.isAssignable(null, null));
    }

    // L3-H36
    @Test
    void repeatedLookupsKeepPositiveAndNegativePairsSeparateAndDirectional() {
        for (int pass = 0; pass < 3; pass++) {
            assertTrue(ImplHelper.isAssignable(Ordinary.class, Child.class));
            assertFalse(ImplHelper.isAssignable(Ordinary.class, Address.class));
            assertFalse(ImplHelper.isAssignable(Child.class, Ordinary.class));
            assertTrue(ImplHelper.isAssignable(Ordinary.class, Ordinary.class));
            assertTrue(ImplHelper.isAssignable(Collection.class, ArrayList.class));
            assertFalse(ImplHelper.isAssignable(Collection.class, String.class));
            assertTrue(ImplHelper.isAssignable(Object.class, Address.class));
        }
    }

    // L3-H37
    @Test
    void assignabilityRespectsArrayCovarianceAndPrimitiveBoundaries() {
        assertTrue(ImplHelper.isAssignable(Number[].class, Integer[].class));
        assertFalse(ImplHelper.isAssignable(Integer[].class, Number[].class));
        assertTrue(ImplHelper.isAssignable(Object.class, int[].class));
        assertFalse(ImplHelper.isAssignable(Object[].class, int[].class));
        assertTrue(ImplHelper.isAssignable(int.class, int.class));
        assertFalse(ImplHelper.isAssignable(long.class, int.class));
        assertFalse(ImplHelper.isAssignable(Integer.class, int.class));
        assertFalse(ImplHelper.isAssignable(int.class, Integer.class));
    }

    // L3-H38
    @Test
    void existingPersistenceCapableIsReturnedWithoutConsultingContext() {
        var pc = mock(PersistenceCapable.class);
        var state = mock(StateManager.class);

        assertSame(pc, ImplHelper.toPersistenceCapable(pc, null));
        assertSame(pc, ImplHelper.toPersistenceCapable(pc, state));
        verifyNoInteractions(state);
    }

    // L3-H39
    @Test
    void conversionRejectsNullAndUnmanageableObjectsEvenWithConfiguration() {
        var conf = configuration(SUPPORTED);

        assertNull(ImplHelper.toPersistenceCapable(null, conf));
        assertNull(ImplHelper.toPersistenceCapable(new Ordinary(), conf));
        assertNull(ImplHelper.toPersistenceCapable(new Address("Main"), conf));
    }

    // L3-H40
    @Test
    void registeringAnInstanceDoesNotRegisterItsType() {
        var raw = new Ordinary();
        ImplHelper.registerUnenhancedInstance(raw, mock(PersistenceCapable.class));

        assertFalse(ImplHelper.isManageable(raw));
        assertNull(ImplHelper.toPersistenceCapable(raw, null));
    }

    // L3-H41
    @Test
    void conversionWithoutMappingRequiresAUsableConfiguration() {
        try (var fixture = new RegisteredType()) {
            var state = mock(StateManager.class);
            when(state.getGenericContext()).thenReturn(new Object());

            assertNull(ImplHelper.toPersistenceCapable(fixture.instance, null));
            assertNull(ImplHelper.toPersistenceCapable(fixture.instance, new Object()));
            assertNull(ImplHelper.toPersistenceCapable(fixture.instance, state));

            var store = mock(StoreContext.class);
            when(state.getGenericContext()).thenReturn(store);
            when(store.getConfiguration()).thenReturn(null);
            assertNull(ImplHelper.toPersistenceCapable(fixture.instance, state));
            verify(store).getConfiguration();
        }
    }

    // L3-H42
    @Test
    void registrationsAreIdentityBasedAndReplacementIsLocalToOneInstance() {
        try (var fixture = new RegisteredType()) {
            Object first = fixture.instance;
            Object second = fixture.newInstance();
            assertNotSame(first, second);
            assertEquals(first, second);
            assertEquals(first.hashCode(), second.hashCode());
            var firstPc = mock(PersistenceCapable.class);
            var secondPc = mock(PersistenceCapable.class);
            var replacement = mock(PersistenceCapable.class);

            ImplHelper.registerUnenhancedInstance(first, firstPc);
            assertSame(firstPc, ImplHelper.toPersistenceCapable(first, null));
            assertNull(ImplHelper.toPersistenceCapable(second, null));

            ImplHelper.registerUnenhancedInstance(second, secondPc);
            assertSame(firstPc, ImplHelper.toPersistenceCapable(first, configuration(SUPPORTED)));
            assertSame(secondPc, ImplHelper.toPersistenceCapable(second, null));

            ImplHelper.registerUnenhancedInstance(first, replacement);
            assertSame(replacement, ImplHelper.toPersistenceCapable(first, null));
            assertSame(secondPc, ImplHelper.toPersistenceCapable(second, null));
        }
    }

    // L3-H43
    @Test
    void reflectingRegistrationUsesTheManagedInstanceAndReplacesEarlierMapping() {
        try (var fixture = new RegisteredType()) {
            var pc = mock(ReflectingPersistenceCapable.class);
            when(pc.getManagedInstance()).thenReturn(fixture.instance);
            ImplHelper.registerUnenhancedInstance(fixture.instance, mock(PersistenceCapable.class));

            ImplHelper.registerPersistenceCapable(pc);

            assertSame(pc, ImplHelper.toPersistenceCapable(fixture.instance, null));
            verify(pc).getManagedInstance();
        }
    }

    // L3-H44
    @Test
    void directConfigurationCreatesAndCachesReflectingWrapper() {
        try (var fixture = new RegisteredType()) {
            Object raw = fixture.instance;
            var conf = fixture.reflectingConfiguration();

            PersistenceCapable pc = ImplHelper.toPersistenceCapable(raw, conf);

            assertInstanceOf(ReflectingPersistenceCapable.class, pc);
            assertSame(raw, ImplHelper.getManagedInstance(pc));
            assertSame(pc, ImplHelper.toPersistenceCapable(raw, null));
            assertSame(pc, ImplHelper.toPersistenceCapable(raw, conf));
        }
    }

    // L3-H45
    @Test
    void stateManagerSuppliesConfigurationThroughStoreContext() {
        try (var fixture = new RegisteredType()) {
            var state = mock(StateManager.class);
            var store = mock(StoreContext.class);
            var conf = fixture.reflectingConfiguration();
            when(state.getGenericContext()).thenReturn(store);
            when(store.getConfiguration()).thenReturn(conf);

            PersistenceCapable pc = ImplHelper.toPersistenceCapable(fixture.instance, state);

            verify(store).getConfiguration();
            assertInstanceOf(ReflectingPersistenceCapable.class, pc);
            assertSame(fixture.instance, ImplHelper.getManagedInstance(pc));
            assertSame(pc, ImplHelper.toPersistenceCapable(fixture.instance, null));
        }
    }

    // L3-H46
    @Test
    void managedInstanceReturnsInputUnchangedForNonProviders() {
        var ordinary = new Ordinary();
        var pc = mock(PersistenceCapable.class);

        assertNull(ImplHelper.getManagedInstance(null));
        assertSame(ordinary, ImplHelper.getManagedInstance(ordinary));
        assertSame(pc, ImplHelper.getManagedInstance(pc));
    }

    // L3-H47
    @Test
    void managedInstanceUnwrapsExactlyOneProviderIncludingNullResults() {
        var raw = new Ordinary();
        ManagedInstanceProvider inner = () -> raw;
        ManagedInstanceProvider outer = () -> inner;
        ManagedInstanceProvider empty = () -> null;

        assertSame(inner, ImplHelper.getManagedInstance(outer));
        assertSame(raw, ImplHelper.getManagedInstance(inner));
        assertNull(ImplHelper.getManagedInstance(empty));
    }

    // L3-H48
    @Test
    void entityClassPreservesOrdinarySubclassesAndHandlesNull() {
        assertNull(ImplHelper.getEntityClass(null));
        assertSame(Ordinary.class, ImplHelper.getEntityClass(new Ordinary()));
        assertSame(Child.class, ImplHelper.getEntityClass(new Child()));
        assertSame(Address.class, ImplHelper.getEntityClass(new Address("Main")));
        assertSame(String[].class, ImplHelper.getEntityClass(new String[0]));
    }

    // L3-H49
    @Test
    void entityClassWalksAllConsecutiveGeneratedSubclassesAndStopsAtOrdinaryClass()
            throws ReflectiveOperationException, IOException {
        var loader = new EntityLoader();
        Class<?> entity = loader.subclass("TestOrder", ArrayList.class);
        Class<?> first = loader.subclass("TestOrder" + PCEnhancer.PCSUBCLASS_SUFFIX, entity);
        Class<?> second = loader.subclass("NestedOrder" + PCEnhancer.PCSUBCLASS_SUFFIX, first);
        Class<?> ordinaryChild = loader.subclass("SpecialOrder", second);
        assertFalse(PCEnhancer.isPCSubclassName(entity.getName()));
        assertTrue(PCEnhancer.isPCSubclassName(first.getName()));
        assertTrue(PCEnhancer.isPCSubclassName(second.getName()));

        assertSame(entity, ImplHelper.getEntityClass(first.getConstructor().newInstance()));
        assertSame(entity, ImplHelper.getEntityClass(second.getConstructor().newInstance()));
        assertSame(ordinaryChild, ImplHelper.getEntityClass(ordinaryChild.getConstructor().newInstance()));
    }

    private static OpenJPAConfiguration configuration(int mode) {
        var conf = mock(OpenJPAConfiguration.class);
        when(conf.getRuntimeUnenhancedClassesConstant()).thenReturn(mode);
        return conf;
    }

    private static class Ordinary { }

    private static final class Child extends Ordinary { }

    private record Address(String street) { }

    /**
     * A private loader gives each test its own unenhanced proxy class. Deregistering
     * that loader cannot remove any other test's registered types.
     */
    private static final class RegisteredType implements AutoCloseable {
        private final ClassLoader loader = new ClassLoader(ImplHelperLLMFewShotTest.class.getClassLoader()) { };
        private final Object instance = newInstance();

        RegisteredType() {
            var prototype = mock(PersistenceCapable.class);
            var delegate = mock(PersistenceCapable.class);
            when(prototype.pcNewInstance(null, false)).thenReturn(delegate);
            when(prototype.pcNewInstance(null, true)).thenReturn(delegate);
            PCRegistry.register(instance.getClass(), new String[0], new Class<?>[0],
                new byte[0], null, null, prototype);
        }

        Object newInstance() {
            return Proxy.newProxyInstance(loader, new Class<?>[] {Runnable.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "equals" -> proxy.getClass().isInstance(args[0]);
                    case "hashCode" -> 17;
                    case "toString" -> "equal unenhanced instance";
                    case "run" -> null;
                    default -> throw new UnsupportedOperationException(method.getName());
                });
        }

        OpenJPAConfiguration reflectingConfiguration() {
            var meta = mock(ClassMetaData.class);
            doReturn(instance.getClass()).when(meta).getDescribedType();
            // Assume the reflecting wrapper obtains class metadata via the configuration's repository.
            return mock(OpenJPAConfiguration.class, invocation -> {
                if (invocation.getMethod().getName().equals("getMetaDataRepositoryInstance")) {
                    return mock(invocation.getMethod().getReturnType(), lookup -> {
                        if (lookup.getMethod().getReturnType() == ClassMetaData.class) {
                            return meta;
                        }
                        return Answers.RETURNS_DEFAULTS.answer(lookup);
                    });
                }
                return Answers.RETURNS_DEFAULTS.answer(invocation);
            });
        }

        @Override
        public void close() {
            PCRegistry.deRegister(loader);
        }
    }

    /**
     * Defines empty public subclasses in the enhancer's package in a private loader.
     * Each class has only a public no-argument constructor calling super().
     */
    private static final class EntityLoader extends ClassLoader {
        EntityLoader() {
            super(ImplHelperLLMFewShotTest.class.getClassLoader());
        }

        Class<?> subclass(String simpleName, Class<?> parent) throws IOException {
            String name = PCEnhancer.class.getPackageName() + "." + simpleName;
            var bytes = new ByteArrayOutputStream();
            try (var out = new DataOutputStream(bytes)) {
                out.writeInt(0xCAFEBABE);
                out.writeShort(0);
                out.writeShort(52);
                out.writeShort(10);
                utf8(out, name.replace('.', '/'));             // 1
                classEntry(out, 1);                            // 2
                utf8(out, parent.getName().replace('.', '/')); // 3
                classEntry(out, 3);                            // 4
                utf8(out, "<init>");                           // 5
                utf8(out, "()V");                              // 6
                utf8(out, "Code");                             // 7
                out.writeByte(12);                             // 8: NameAndType
                out.writeShort(5);
                out.writeShort(6);
                out.writeByte(10);                             // 9: parent constructor
                out.writeShort(4);
                out.writeShort(8);
                out.writeShort(0x0021);                        // public, ACC_SUPER
                out.writeShort(2);
                out.writeShort(4);
                out.writeShort(0);                             // interfaces
                out.writeShort(0);                             // fields
                out.writeShort(1);                             // methods
                out.writeShort(1);                             // public
                out.writeShort(5);
                out.writeShort(6);
                out.writeShort(1);                             // method attributes
                out.writeShort(7);
                out.writeInt(17);
                out.writeShort(1);                             // stack
                out.writeShort(1);                             // locals
                out.writeInt(5);
                out.writeByte(0x2a);                           // aload_0
                out.writeByte(0xb7);                           // invokespecial
                out.writeShort(9);
                out.writeByte(0xb1);                           // return
                out.writeShort(0);                             // exception table
                out.writeShort(0);                             // code attributes
                out.writeShort(0);                             // class attributes
            }
            byte[] binary = bytes.toByteArray();
            return defineClass(name, binary, 0, binary.length);
        }

        private static void utf8(DataOutputStream out, String text) throws IOException {
            out.writeByte(1);
            out.writeUTF(text);
        }

        private static void classEntry(DataOutputStream out, int nameIndex) throws IOException {
            out.writeByte(7);
            out.writeShort(nameIndex);
        }
    }
}
