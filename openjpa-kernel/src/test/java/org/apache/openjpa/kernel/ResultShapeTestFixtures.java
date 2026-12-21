package org.apache.openjpa.kernel;

import java.util.HashMap;
import java.util.Map;

final class ResultShapeTestFixtures {

    private ResultShapeTestFixtures() {
    }

    // P05 - A compound child between two primitive children
    static ResultShape<Object[]> arrayWithMiddleSubtree() {
        var root = new ResultShape<>(Object[].class);
        var child = new ResultShape<>(Object[].class);

        root.add(String.class);
        child.add(Integer.class, Double.class);
        root.nest(child);
        root.add(String.class);
        return root;
    }

    // P06 - Two levels of compound children
    static ResultShape<Object[]> arrayWithTwoNestedLevels() {
        var root = new ResultShape<>(Object[].class);
        var x = new ResultShape<>(Object[].class);
        var y = new ResultShape<>(Object[].class);

        root.add(String.class);
        x.add(Integer.class);
        y.add(Double.class, Boolean.class);
        x.nest(y);
        root.nest(x);
        return root;
    }

    // P08 and P09 - A single public constructor with an exact type match
    public static final class Student {
        private final String name;
        private final Integer age;
        private final String surname;

        public Student(String name, Integer age, String surname) {
            this.name = name;
            this.age = age;
            this.surname = surname;
        }

        public String getName() {
            return name;
        }

        public Integer getAge() {
            return age;
        }

        public String getSurname() {
            return surname;
        }
    }

    // P10 - Writable properties for alias-based binding
    public static final class StudentBean {
        private String name;
        private Integer age;
        private String surname;

        public StudentBean() {
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Integer getAge() {
            return age;
        }

        public void setAge(Integer age) {
            this.age = age;
        }

        public String getSurname() {
            return surname;
        }

        public void setSurname(String surname) {
            this.surname = surname;
        }
    }

    // P12a and P12b - Keep the effects of the two put overloads separate
    public static final class StudentContainer {
        private final Map<Integer, Object> byIndex = new HashMap<>();
        private final Map<String, Object> byAlias = new HashMap<>();

        public void put(int index, Object value) {
            byIndex.put(index, value);
        }

        public void put(String alias, Object value) {
            byAlias.put(alias, value);
        }

        public Map<Integer, Object> getByIndex() {
            return byIndex;
        }

        public Map<String, Object> getByAlias() {
            return byAlias;
        }
    }

    // P24 - The boxed age alone cannot identify which constructor was invoked
    public static final class OverloadedStudent {
        private final String name;
        private final Integer age;
        private final String surname;
        private final Class<?> ageParameterType;

        public OverloadedStudent(String name, int age, String surname) {
            this(name, age, surname, int.class);
        }

        public OverloadedStudent(String name, Integer age, String surname) {
            this(name, age, surname, Integer.class);
        }

        private OverloadedStudent(String name, Integer age, String surname, Class<?> ageParameterType) {
            this.name = name;
            this.age = age;
            this.surname = surname;
            this.ageParameterType = ageParameterType;
        }

        public String getName() {
            return name;
        }

        public Integer getAge() {
            return age;
        }

        public String getSurname() {
            return surname;
        }

        public Class<?> getAgeParameterType() {
            return ageParameterType;
        }
    }
}
