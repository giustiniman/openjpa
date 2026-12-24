package org.apache.openjpa.util;

import java.io.FileNotFoundException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;

import org.apache.openjpa.enhance.PersistenceCapable;
import org.apache.openjpa.util.ImplHelperTestFixtures.EmbeddableStudentRecord;
import org.apache.openjpa.util.ImplHelperTestFixtures.OrdinaryStudent;
import org.junit.jupiter.api.Test;

import static org.apache.openjpa.enhance.RuntimeUnenhancedClassesModes.SUPPORTED;
import static org.apache.openjpa.enhance.RuntimeUnenhancedClassesModes.UNSUPPORTED;
import static org.apache.openjpa.util.ImplHelperTestFixtures.assertUnregisteredEmbeddableRecord;
import static org.apache.openjpa.util.ImplHelperTestFixtures.assertUnregisteredNonPcType;
import static org.apache.openjpa.util.ImplHelperTestFixtures.assertUnregisteredWithoutPersistenceCapable;
import static org.apache.openjpa.util.ImplHelperTestFixtures.configurationWithMode;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ImplHelperBBTest {

    // F1 - isAssignable(from, to): from is the target and to is the source.

    // G1 - Identity

    @Test
    void i02_acceptsSameClassOnRepeatedCalls() {
        assertTrue(ImplHelper.isAssignable(String.class, String.class));
        assertTrue(ImplHelper.isAssignable(String.class, String.class));
    }

    @Test
    void i05_acceptsSamePrimitiveType() {
        assertTrue(ImplHelper.isAssignable(int.class, int.class));
    }

    // G2 - Class hierarchy and unrelated classes

    @Test
    void i09b_acceptsIndirectSubclass() {
        // FileNotFoundException extends IOException, which extends Exception.
        assertTrue(ImplHelper.isAssignable(Exception.class, FileNotFoundException.class));
    }

    @Test
    void i11_acceptsSubclassOnlyInTheCorrectDirection() {
        assertOneWayAssignability(Number.class, Integer.class);
    }

    @Test
    void i16_rejectsUnrelatedClassesOnRepeatedCalls() {
        assertFalse(ImplHelper.isAssignable(String.class, Integer.class));
        assertFalse(ImplHelper.isAssignable(String.class, Integer.class));
    }

    // G3 - Interfaces and their implementations

    @Test
    void i20_acceptsInterfaceAsObject() {
        assertOneWayAssignability(Object.class, List.class);
    }

    @Test
    void i27b_acceptsIndirectlyImplementedInterface() {
        // ArrayList implements List, which extends Collection.
        assertTrue(ImplHelper.isAssignable(Collection.class, ArrayList.class));
    }

    @Test
    void i29_acceptsDirectImplementation() {
        assertOneWayAssignability(List.class, ArrayList.class);
    }

    @Test
    void i38_acceptsSubinterface() {
        assertOneWayAssignability(Collection.class, List.class);
    }

    @Test
    void i42_rejectsSiblingInterfaces() {
        assertFalse(ImplHelper.isAssignable(List.class, Set.class));
    }

    // G4 - Primitive conversions

    @Test
    void i46_rejectsPrimitiveWidening() {
        assertFalse(ImplHelper.isAssignable(long.class, int.class));
    }

    @Test
    void i48_rejectsBoxingAndUnboxing() {
        // I48 and I49: both directions must remain false.
        assertFalse(ImplHelper.isAssignable(Integer.class, int.class));
        assertFalse(ImplHelper.isAssignable(int.class, Integer.class));
        assertFalse(ImplHelper.isAssignable(Integer.class, int.class));
    }

    @Test
    void i50_rejectsPrimitiveAsObject() {
        assertFalse(ImplHelper.isAssignable(Object.class, int.class));
    }

    // G5 - Arrays, covariance and dimensionality

    @Test
    void i55_acceptsPrimitiveArrayAsObject() {
        assertTrue(ImplHelper.isAssignable(Object.class, int[].class));
    }

    @Test
    void i56_acceptsCovariantReferenceArrays() {
        // I56 and I57: String[] is assignable to Object[] in one direction only.
        assertOneWayAssignability(Object[].class, String[].class);
    }

    @Test
    void i58_rejectsPrimitiveArrayAsObjectArray() {
        assertFalse(ImplHelper.isAssignable(Object[].class, int[].class));
    }

    @Test
    void i61_acceptsPrimitiveArrayAsSerializable() {
        assertTrue(ImplHelper.isAssignable(Serializable.class, int[].class));
    }

    @Test
    void i62_rejectsArrayAsList() {
        assertFalse(ImplHelper.isAssignable(List.class, String[].class));
    }

    @Test
    void i63_acceptsPrimitiveMatrixAsObjectArray() {
        // Each element of int[][] is an int[], which is an Object.
        assertTrue(ImplHelper.isAssignable(Object[].class, int[][].class));
    }

    private static void assertOneWayAssignability(Class<?> target, Class<?> source) {
        assertTrue(ImplHelper.isAssignable(target, source), "Initial assignment");
        assertFalse(ImplHelper.isAssignable(source, target), "Reverse assignment");
        assertTrue(ImplHelper.isAssignable(target, source), "Original assignment after reversal");
    }

    // F2.1 - isManageable(): ordinary class with no persistence mapping

    @Test
    void m07_rejectsOrdinaryNonPersistentInstance() {
        var student = new OrdinaryStudent();
        assertUnregisteredWithoutPersistenceCapable(student);

        assertFalse(ImplHelper.isManageable(student));
    }

    // F2.2 - isManagedType(): enabling runtime support does not make an unmapped class persistent.

    @Test
    void t07_rejectsUnmappedTypeWithRuntimeSupport() {
        var conf = configurationWithMode(SUPPORTED);
        assertUnregisteredNonPcType(OrdinaryStudent.class);

        assertFalse(ImplHelper.isManagedType(conf, OrdinaryStudent.class));
    }

    // F2.2 - G5: an unmapped interface unrelated to PersistenceCapable

    @Test
    void t21_rejectsListInterfaceWithRuntimeSupport() {
        var conf = configurationWithMode(SUPPORTED);
        assertUnregisteredNonPcType(List.class);

        assertFalse(ImplHelper.isManagedType(conf, List.class));
    }

    // F2.2 - G6: OpenJPA 4.2.0 documents embeddable records as managed in either mode.

    @Test
    void t37b_acceptsEmbeddableRecordInSupportedMode() {
        var conf = configurationWithMode(SUPPORTED);
        var type = EmbeddableStudentRecord.class;
        assertUnregisteredEmbeddableRecord(type);

        assertTrue(ImplHelper.isManagedType(conf, type));
    }

    @Test
    void t38b_acceptsEmbeddableRecordInUnsupportedMode() {
        var conf = configurationWithMode(UNSUPPORTED);
        var type = EmbeddableStudentRecord.class;
        assertUnregisteredEmbeddableRecord(type);

        assertTrue(ImplHelper.isManagedType(conf, type));
    }

    // F2.2 - G7: primitive and array types

    @Test
    void t41_rejectsPrimitiveTypeWithRuntimeSupport() {
        var conf = configurationWithMode(SUPPORTED);
        assertUnregisteredNonPcType(int.class);

        assertFalse(ImplHelper.isManagedType(conf, int.class));
    }

    @Test
    void t43_rejectsArrayOfPersistenceCapableWithRuntimeSupport() {
        var conf = configurationWithMode(SUPPORTED);
        var type = PersistenceCapable[].class;
        assertUnregisteredNonPcType(type);

        assertFalse(ImplHelper.isManagedType(conf, type));
    }
}
