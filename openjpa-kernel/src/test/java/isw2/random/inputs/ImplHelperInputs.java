package isw2.random.inputs;

import org.apache.openjpa.conf.OpenJPAConfiguration;
import org.apache.openjpa.enhance.PCRegistry;
import org.apache.openjpa.enhance.PersistenceCapable;
import org.apache.openjpa.enhance.RuntimeUnenhancedClassesModes;
import org.apache.openjpa.lib.util.TemporaryClassLoader;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

/** Inputs only. Randoop chooses the sequences and records the observations. */
public final class ImplHelperInputs {
    private ImplHelperInputs() { }

    public static OpenJPAConfiguration supported() {
        return configuration(RuntimeUnenhancedClassesModes.SUPPORTED);
    }

    public static OpenJPAConfiguration warn() {
        return configuration(RuntimeUnenhancedClassesModes.WARN);
    }

    public static OpenJPAConfiguration unsupported() {
        return configuration(RuntimeUnenhancedClassesModes.UNSUPPORTED);
    }

    private static OpenJPAConfiguration configuration(int mode) {
        // The default mock description embeds an identity hash, unstable between JVMs.
        OpenJPAConfiguration conf = mock(OpenJPAConfiguration.class,
                withSettings().name("configuration-" + mode).stubOnly());
        when(conf.getRuntimeUnenhancedClassesConstant()).thenReturn(mode);
        return conf;
    }

    public static PersistenceCapable capable() {
        return mock(PersistenceCapable.class, withSettings().name("capable-student").stubOnly());
    }

    public static class Student { }

    // Only the isolated copy of Student is registered. PCRegistry removes entries by loader.
    private static final ClassLoader LOADER = new TemporaryClassLoader(ImplHelperInputs.class.getClassLoader()) {
        @Override
        protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            if (name.equals(Student.class.getName()) || name.equals(ImplHelperInputs.class.getName())) {
                return super.loadClass(name, resolve);
            }
            return getParent().loadClass(name);
        }
    };

    private static Class<?> registered;

    public static synchronized Class<?> registeredType() throws ClassNotFoundException {
        if (registered == null) {
            Class<?> type = LOADER.loadClass(Student.class.getName());
            if (type.getClassLoader() != LOADER || PCRegistry.isRegistered(type)) {
                throw new IllegalStateException("Student must be isolated and initially unregistered");
            }
            PersistenceCapable prototype = (PersistenceCapable) mock(type,
                    withSettings().extraInterfaces(PersistenceCapable.class));
            registered = type;
            PCRegistry.register(type, new String[0], new Class<?>[0], new byte[0],
                    null, "RandomStudent", prototype);
        }
        return registered;
    }

    public static Object registeredStudent() throws ReflectiveOperationException {
        return registeredType().getConstructor().newInstance();
    }

    // Called by JUnit after each test, never offered as an operation to Randoop.
    public static synchronized void cleanUp() {
        if (registered != null) {
            PCRegistry.deRegister(LOADER);
            if (PCRegistry.isRegistered(registered)) {
                throw new IllegalStateException("Student still registered");
            }
            registered = null;
        }
    }
}
