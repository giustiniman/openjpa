package isw2.random.inputs;

import java.util.LinkedHashMap;
import org.apache.openjpa.kernel.FillStrategy;
import org.apache.openjpa.kernel.ResultShape;

/** Fresh inputs for Randoop. No packing, expected results or assertions here. */
public final class ResultShapeInputs {
    private ResultShapeInputs() { }

    public static Object[] values() {
        return new Object[]{"Matteo", 25, "Giustini"};
    }

    public static Class<?>[] types() {
        return new Class<?>[]{String.class, Integer.class, String.class};
    }

    public static String[] aliases() {
        return new String[]{"name", "age", "surname"};
    }

    public static ResultShape<String> primitive() {
        return new ResultShape<>(String.class, true);
    }

    public static ResultShape<Object[]> flat() {
        return new ResultShape<>(Object[].class).add(types());
    }

    public static ResultShape<Object[]> nested() {
        ResultShape<Object[]> tail = new ResultShape<>(Object[].class).add(Integer.class, String.class);
        return new ResultShape<>(Object[].class).add(String.class).nest(tail);
    }

    public static ResultShape<Student> bean() {
        return new ResultShape<>(Student.class, new FillStrategy.Bean<>(Student.class)).add(types());
    }

    public static ResultShape<Student> byConstructor() {
        return new ResultShape<>(Student.class, new FillStrategy.NewInstance<>(Student.class)).add(types());
    }

    public static ResultShape<Fields> byMap() throws NoSuchMethodException {
        var insert = Fields.class.getMethod("insert", String.class, Object.class);
        return new ResultShape<>(Fields.class, new FillStrategy.Map<>(insert)).add(types());
    }

    public static ResultShape<Fields> byFactory() throws NoSuchMethodException {
        var insert = Fields.class.getMethod("insert", String.class, Object.class);
        return new ResultShape<>(Fields.class, new FillStrategy.Factory<>(Fields::new, insert)).add(types());
    }

    // Also make a strategy available separately for constructors and the overloaded nest method.
    public static FillStrategy<Object[]> arrayStrategy() {
        return new FillStrategy.Array<>(Object[].class);
    }

    public static final class Fields extends LinkedHashMap<String, Object> {
        public void insert(String alias, Object value) {
            put(alias, value);
        }
    }

    public static final class Student {
        public String name;
        public Integer age;
        public String surname;

        public Student() { }
        public Student(String name, Integer age, String surname) {
            this.name = name;
            this.age = age;
            this.surname = surname;
        }

        public void setName(String name) { this.name = name; }
        public void setAge(Integer age) { this.age = age; }
        public void setSurname(String surname) { this.surname = surname; }

        @Override
        public String toString() {
            return "Student(" + name + ", " + age + ", " + surname + ")";
        }
    }
}
