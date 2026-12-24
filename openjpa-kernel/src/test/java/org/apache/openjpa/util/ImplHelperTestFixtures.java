package org.apache.openjpa.util;

import java.util.List;
import java.util.function.Consumer;

import jakarta.persistence.Embeddable;

import org.apache.openjpa.conf.OpenJPAConfiguration;
import org.apache.openjpa.enhance.PCRegistry;
import org.apache.openjpa.enhance.PersistenceCapable;
import org.apache.openjpa.lib.util.TemporaryClassLoader;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

final class ImplHelperTestFixtures {

    private ImplHelperTestFixtures() {
    }

    static final class OrdinaryStudent {
    }

    // M05 and T18 - Mockito creates a subclass that inherits PersistenceCapable.
    abstract static class PersistenceCapableStudent implements PersistenceCapable {
    }

    // T34 - Two levels of interface inheritance.
    interface StudentInterface extends PersistenceCapable {
    }

    interface AdvancedStudentInterface extends StudentInterface {
    }

    // Public so it can be instantiated from a separate class loader.
    public static class RegistrationStudent {
    }

    // deRegister works by loader. Isolate the student and its enclosing class,
    // sharing OpenJPA and Mockito types with the rest of the test suite.
    static ClassLoader registrationStudentLoader() {
        return new TemporaryClassLoader(RegistrationStudent.class.getClassLoader()) {
            @Override
            protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
                if (name.equals(RegistrationStudent.class.getName())
                        || name.equals(ImplHelperTestFixtures.class.getName())) {
                    return super.loadClass(name, resolve);
                }
                return getParent().loadClass(name);
            }
        };
    }

    // M02 and T11/T13/T14/T16 - A fresh mock class in its own loader for each test.
    static PersistenceCapable newDirectStudent() throws ClassNotFoundException {
        var loader = registrationStudentLoader();
        Class<?> base = loader.loadClass(RegistrationStudent.class.getName());
        var student = (PersistenceCapable) mock(base, withSettings().extraInterfaces(PersistenceCapable.class));
        var type = student.getClass();
        assertSame(loader, type.getClassLoader());
        assertSame(base, type.getSuperclass());
        assertTrue(List.of(type.getInterfaces()).contains(PersistenceCapable.class));
        assertFalse(PersistenceCapable.class.isAssignableFrom(base));
        assertFalse(PCRegistry.isRegistered(base));
        assertFalse(PCRegistry.isRegistered(type));
        return student;
    }

    // M05 and T18 - The mock inherits the interface from its abstract superclass.
    static PersistenceCapableStudent newIndirectStudent() {
        var student = mock(PersistenceCapableStudent.class);
        var type = student.getClass();
        assertFalse(List.of(type.getInterfaces()).contains(PersistenceCapable.class));
        assertTrue(PersistenceCapable.class.isAssignableFrom(type.getSuperclass()));
        assertFalse(PCRegistry.isRegistered(type));
        assertFalse(PCRegistry.isRegistered(type.getSuperclass()));
        return student;
    }

    record StudentRecord(String name, int age) {
    }

    @Embeddable
    record EmbeddableStudentRecord(String name, int age) {
    }

    // M06, M07 and M11 start with the same preconditions for C2 and C3.
    static void assertUnregisteredWithoutPersistenceCapable(Object instance) {
        assertFalse(instance instanceof PersistenceCapable, "Fixture implements PersistenceCapable");
        assertFalse(PCRegistry.isRegistered(instance.getClass()), "Fixture class is already registered");
    }

    // F2.2 - Set the mode explicitly, even for SUPPORTED (Mockito's default int is zero).
    static OpenJPAConfiguration configurationWithMode(int mode) {
        var conf = mock(OpenJPAConfiguration.class);
        when(conf.getRuntimeUnenhancedClassesConstant()).thenReturn(mode);
        return conf;
    }

    static void assertUnregisteredNonPcType(Class<?> type) {
        assertFalse(PersistenceCapable.class.isAssignableFrom(type), "Type implements PersistenceCapable");
        assertFalse(PCRegistry.isRegistered(type), "Type is already registered");
    }

    static void assertUnregisteredEmbeddableRecord(Class<?> type) {
        assertUnregisteredNonPcType(type);
        assertTrue(type.isRecord());
        assertTrue(type.isAnnotationPresent(Embeddable.class));
    }

    // T03-T06 - Only the prototype implements PersistenceCapable. Test the ordinary class.
    static void withRegisteredStudent(Consumer<Class<?>> check) throws ClassNotFoundException {
        var loader = registrationStudentLoader();
        Class<?> type = loader.loadClass(RegistrationStudent.class.getName());
        assertSame(loader, type.getClassLoader());
        assertUnregisteredNonPcType(type);

        var prototype = (PersistenceCapable) mock(type, withSettings().extraInterfaces(PersistenceCapable.class));
        withRegistration(type, prototype, () -> check.accept(type));
    }

    // M02, M06 and T03-T06/T11 - deRegister removes every entry for the loader.
    static void withRegistration(Class<?> type, PersistenceCapable prototype, Runnable check) {
        var loader = type.getClassLoader();
        assertTrue(loader instanceof TemporaryClassLoader, "Registration requires an isolated loader");
        assertFalse(PCRegistry.isRegistered(type));
        String alias = type == prototype.getClass() ? "RegisteredMockStudent" : "RegistrationStudent";
        try {
            PCRegistry.register(type, new String[0], new Class<?>[0], new byte[0], null, alias, prototype);
            assertTrue(PCRegistry.isRegistered(type));
            check.run();
        } finally {
            PCRegistry.deRegister(loader);
        }
        assertFalse(PCRegistry.isRegistered(type));
    }
}
