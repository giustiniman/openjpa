package org.apache.openjpa.util;

import java.lang.reflect.Modifier;
import java.util.List;

import jakarta.persistence.Embeddable;

import org.apache.openjpa.enhance.PCRegistry;
import org.apache.openjpa.enhance.PersistenceCapable;
import org.apache.openjpa.util.ImplHelperTestFixtures.AdvancedStudentInterface;
import org.apache.openjpa.util.ImplHelperTestFixtures.EmbeddableStudentRecord;
import org.apache.openjpa.util.ImplHelperTestFixtures.OrdinaryStudent;
import org.apache.openjpa.util.ImplHelperTestFixtures.PersistenceCapableStudent;
import org.apache.openjpa.util.ImplHelperTestFixtures.RegistrationStudent;
import org.apache.openjpa.util.ImplHelperTestFixtures.StudentRecord;
import org.junit.jupiter.api.Test;

import static org.apache.openjpa.enhance.RuntimeUnenhancedClassesModes.SUPPORTED;
import static org.apache.openjpa.enhance.RuntimeUnenhancedClassesModes.UNSUPPORTED;
import static org.apache.openjpa.enhance.RuntimeUnenhancedClassesModes.WARN;
import static org.apache.openjpa.util.ImplHelperTestFixtures.assertUnregisteredEmbeddableRecord;
import static org.apache.openjpa.util.ImplHelperTestFixtures.assertUnregisteredNonPcType;
import static org.apache.openjpa.util.ImplHelperTestFixtures.assertUnregisteredWithoutPersistenceCapable;
import static org.apache.openjpa.util.ImplHelperTestFixtures.configurationWithMode;
import static org.apache.openjpa.util.ImplHelperTestFixtures.newDirectStudent;
import static org.apache.openjpa.util.ImplHelperTestFixtures.newIndirectStudent;
import static org.apache.openjpa.util.ImplHelperTestFixtures.registrationStudentLoader;
import static org.apache.openjpa.util.ImplHelperTestFixtures.withRegisteredStudent;
import static org.apache.openjpa.util.ImplHelperTestFixtures.withRegistration;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.withSettings;

class ImplHelperCharacterizationTest {

    // F1 - G6: isAssignable() leaves null handling unspecified.
    // These tests record the results observed in OpenJPA 4.2.0.

    @Test
    void i65_returnsFalseForNullTarget() {
        assertFalse(ImplHelper.isAssignable(null, String.class));
    }

    @Test
    void i69_returnsFalseForNullSource() {
        assertFalse(ImplHelper.isAssignable(String.class, null));
    }

    @Test
    void i73_returnsFalseWhenBothTypesAreNull() {
        assertFalse(ImplHelper.isAssignable(null, null));
    }

    // F2.1 - isManageable(): null input

    @Test
    void m01_returnsFalseForNullInstance() {
        assertFalse(ImplHelper.isManageable(null));
    }

    // F2.1 - isManageable(): direct implementation before, during and after registration

    @Test
    void m02_acceptsDirectImplementationRegardlessOfRegistration() throws ClassNotFoundException {
        var student = newDirectStudent();
        var type = student.getClass();
        assertTrue(ImplHelper.isManageable(student));

        // Register the mock's actual class. Its ordinary superclass stays unregistered.
        withRegistration(type, student, () -> {
            assertFalse(PCRegistry.isRegistered(type.getSuperclass()));
            assertTrue(ImplHelper.isManageable(student));
        });

        assertTrue(ImplHelper.isManageable(student));
    }

    // F2.1 - isManageable(): direct and inherited implementations without registration

    @Test
    void m03_acceptsUnregisteredDirectImplementation() {
        var student = mock(PersistenceCapable.class);
        var type = student.getClass();
        assertTrue(List.of(type.getInterfaces()).contains(PersistenceCapable.class));
        assertFalse(PersistenceCapable.class.isAssignableFrom(type.getSuperclass()));
        assertFalse(PCRegistry.isRegistered(type));

        assertTrue(ImplHelper.isManageable(student));
    }

    @Test
    void m05_acceptsUnregisteredInheritedImplementation() {
        var student = newIndirectStudent();

        assertTrue(ImplHelper.isManageable(student));
    }

    // F2.1 - isManageable(): change only the registration of the student's class

    @Test
    void m06_recognizesOrdinaryInstanceOnlyWhileItsClassIsRegistered() throws ReflectiveOperationException {
        var loader = registrationStudentLoader();
        Class<?> type = loader.loadClass(RegistrationStudent.class.getName());
        assertSame(loader, type.getClassLoader());
        Object student = type.getConstructor().newInstance();
        assertUnregisteredWithoutPersistenceCapable(student);
        assertFalse(ImplHelper.isManageable(student));

        // The registry needs a PersistenceCapable prototype. Keep the original student as input.
        var prototype = (PersistenceCapable) mock(type, withSettings().extraInterfaces(PersistenceCapable.class));
        withRegistration(type, prototype, () -> {
            assertFalse(student instanceof PersistenceCapable);
            assertTrue(ImplHelper.isManageable(student));
        });

        assertFalse(ImplHelper.isManageable(student));
    }

    // F2.1 - isManageable(): unregistered records in OpenJPA 4.2.0

    @Test
    void m11a_returnsFalseForUnregisteredRecord() {
        var student = new StudentRecord("Matteo", 25);
        assertUnregisteredWithoutPersistenceCapable(student);
        assertFalse(StudentRecord.class.isAnnotationPresent(Embeddable.class));

        assertFalse(ImplHelper.isManageable(student));
    }

    @Test
    void m11b_returnsFalseForUnregisteredEmbeddableRecord() {
        var student = new EmbeddableStudentRecord("Matteo", 25);
        assertUnregisteredWithoutPersistenceCapable(student);
        assertTrue(EmbeddableStudentRecord.class.isAnnotationPresent(Embeddable.class));

        assertFalse(ImplHelper.isManageable(student));
    }

    // F2.2 - G1: null type, with and without a configuration

    @Test
    void t01_throwsForNullTypeWithRuntimeSupport() {
        var conf = configurationWithMode(SUPPORTED);

        assertThrows(NullPointerException.class, () -> ImplHelper.isManagedType(conf, null));
    }

    @Test
    void t02_throwsForNullConfigurationAndNullType() {
        assertThrows(NullPointerException.class, () -> ImplHelper.isManagedType(null, null));
    }

    // F2.2 - G2: registered type without PersistenceCapable

    @Test
    void t03_acceptsRegisteredTypeInSupportedMode() throws ClassNotFoundException {
        var conf = configurationWithMode(SUPPORTED);

        withRegisteredStudent(type -> assertTrue(ImplHelper.isManagedType(conf, type)));
    }

    @Test
    void t04_rejectsRegisteredTypeInUnsupportedMode() throws ClassNotFoundException {
        var conf = configurationWithMode(UNSUPPORTED);

        withRegisteredStudent(type -> assertFalse(ImplHelper.isManagedType(conf, type)));
    }

    @Test
    void t05_rejectsRegisteredTypeInWarnMode() throws ClassNotFoundException {
        var conf = configurationWithMode(WARN);

        withRegisteredStudent(type -> assertFalse(ImplHelper.isManagedType(conf, type)));
    }

    @Test
    void t06_acceptsRegisteredTypeWithoutConfiguration() throws ClassNotFoundException {
        withRegisteredStudent(type -> assertTrue(ImplHelper.isManagedType(null, type)));
    }

    // F2.2 - G3: unregistered type without a configuration

    @Test
    void t10_rejectsUnregisteredTypeWithoutConfiguration() {
        assertUnregisteredNonPcType(OrdinaryStudent.class);

        assertFalse(ImplHelper.isManagedType(null, OrdinaryStudent.class));
    }

    // F2.2 - G4: direct and inherited implementations of PersistenceCapable

    @Test
    void t11_acceptsRegisteredDirectImplementationInSupportedMode() throws ClassNotFoundException {
        var conf = configurationWithMode(SUPPORTED);
        var student = newDirectStudent();
        var type = student.getClass();
        withRegistration(type, student, () -> {
            assertFalse(PCRegistry.isRegistered(type.getSuperclass()));
            assertTrue(ImplHelper.isManagedType(conf, type));
        });
    }

    @Test
    void t13_acceptsUnregisteredDirectImplementationInSupportedMode() throws ClassNotFoundException {
        var conf = configurationWithMode(SUPPORTED);
        var type = newDirectStudent().getClass();

        assertTrue(ImplHelper.isManagedType(conf, type));
    }

    @Test
    void t14_acceptsUnregisteredDirectImplementationInUnsupportedMode() throws ClassNotFoundException {
        var conf = configurationWithMode(UNSUPPORTED);
        var type = newDirectStudent().getClass();

        assertTrue(ImplHelper.isManagedType(conf, type));
    }

    @Test
    void t16_acceptsUnregisteredDirectImplementationWithoutConfiguration() throws ClassNotFoundException {
        var type = newDirectStudent().getClass();

        assertTrue(ImplHelper.isManagedType(null, type));
    }

    @Test
    void t18_acceptsUnregisteredInheritedImplementationInUnsupportedMode() {
        var conf = configurationWithMode(UNSUPPORTED);
        var type = newIndirectStudent().getClass();

        assertTrue(ImplHelper.isManagedType(conf, type));
    }

    // F2.2 - G5: PersistenceCapable itself and an indirect subinterface

    @Test
    void t26_acceptsPersistenceCapableInterfaceInUnsupportedMode() {
        var conf = configurationWithMode(UNSUPPORTED);
        assertFalse(PCRegistry.isRegistered(PersistenceCapable.class));

        assertTrue(ImplHelper.isManagedType(conf, PersistenceCapable.class));
    }

    @Test
    void t34_acceptsIndirectSubinterfaceInUnsupportedMode() {
        var conf = configurationWithMode(UNSUPPORTED);
        var type = AdvancedStudentInterface.class;
        assertFalse(PCRegistry.isRegistered(type));
        assertFalse(List.of(type.getInterfaces()).contains(PersistenceCapable.class));
        assertTrue(PersistenceCapable.class.isAssignableFrom(type));

        assertTrue(ImplHelper.isManagedType(conf, type));
    }

    // F2.2 - G6: an unannotated record and an absent configuration

    @Test
    void t38a_acceptsUnannotatedRecordInUnsupportedMode() {
        var conf = configurationWithMode(UNSUPPORTED);
        var type = StudentRecord.class;
        assertUnregisteredNonPcType(type);
        assertTrue(type.isRecord());
        assertFalse(type.isAnnotationPresent(Embeddable.class));

        assertTrue(ImplHelper.isManagedType(conf, type));
    }

    @Test
    void t40b_acceptsEmbeddableRecordWithoutConfiguration() {
        var type = EmbeddableStudentRecord.class;
        assertUnregisteredEmbeddableRecord(type);

        assertTrue(ImplHelper.isManagedType(null, type));
    }

    // F2.2 - G7: the abstract class itself, without a concrete Mockito subclass

    @Test
    void t44_acceptsAbstractDirectImplementationInUnsupportedMode() {
        var conf = configurationWithMode(UNSUPPORTED);
        var type = PersistenceCapableStudent.class;
        assertTrue(Modifier.isAbstract(type.getModifiers()));
        assertFalse(type.isInterface());
        assertTrue(List.of(type.getInterfaces()).contains(PersistenceCapable.class));
        assertFalse(PCRegistry.isRegistered(type));

        assertTrue(ImplHelper.isManagedType(conf, type));
    }
}
