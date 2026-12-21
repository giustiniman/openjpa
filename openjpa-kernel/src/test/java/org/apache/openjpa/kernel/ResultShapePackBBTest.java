package org.apache.openjpa.kernel;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.openjpa.kernel.ResultShapeTestFixtures.OverloadedStudent;
import org.apache.openjpa.kernel.ResultShapeTestFixtures.Student;
import org.apache.openjpa.kernel.ResultShapeTestFixtures.StudentBean;
import org.apache.openjpa.kernel.ResultShapeTestFixtures.StudentContainer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ResultShapePackBBTest {

    // F3 - pack(): base choice with a flat array

    @Test
    void p01_packMultiplePrimitiveChildrenIntoArray() {
        // Arrange
        var root = new ResultShape<>(Object[].class);

        root.add(String.class, Integer.class, String.class);

        Object[] values = {"Matteo", 25, "Giustini"};
        Class<?>[] types = {String.class, Integer.class, String.class};
        String[] aliases = {"name", "age", "surname"};

        // Act
        Object[] result = root.pack(values, types, aliases);

        // Assert
        assertNotNull(result);
        assertEquals(Object[].class, result.getClass());
        assertArrayEquals(new Object[]{"Matteo", 25, "Giustini"}, result);
    }

    // F3 - pack(): direct assignment on a primitive shape

    @Test
    void p02_packPrimitiveShapeUsingAssign() {
        // Arrange - Use a distinct instance to check identity
        String expected = new String("Matteo");

        var root = new ResultShape<>(String.class, true);

        Object[] values = {expected};
        Class<?>[] types = {String.class};
        String[] aliases = {"name"};

        // Act
        String result = root.pack(values, types, aliases);

        // Assert
        assertSame(expected, result);
    }

    // F3 - pack(): a single primitive child in an array

    @Test
    void p04_packSinglePrimitiveChildIntoArray() {
        // Arrange
        var root = new ResultShape<>(Object[].class);
        root.add(String.class);

        Object[] values = {"Matteo"};
        Class<?>[] types = {String.class};
        String[] aliases = {"name"};

        // Act
        Object[] result = root.pack(values, types, aliases);

        // Assert
        assertNotNull(result);
        assertEquals(Object[].class, result.getClass());
        assertArrayEquals(new Object[]{"Matteo"}, result);
    }

    // F3 - P05: preserve values before and after a nested array

    @Test
    void p05_packNestedShapeWithSurroundingPrimitiveChildren() {
        // Arrange
        var root = ResultShapeTestFixtures.arrayWithMiddleSubtree();
        Object[] values = {"Matteo", 25, 28.5, "Giustini"};
        Class<?>[] types = {String.class, Integer.class, Double.class, String.class};
        String[] aliases = {"name", "age", "average", "surname"};

        // Act
        Object[] result = root.pack(values, types, aliases);

        // Assert
        assertArrayEquals(new Object[]{"Matteo", new Object[]{25, 28.5}, "Giustini"}, result);
        assertEquals(Object[].class, result.getClass());
        assertEquals(Object[].class, result[1].getClass());
    }

    @Test
    void p05_describeNestedShapeWithSurroundingPrimitiveChildren() {
        var root = ResultShapeTestFixtures.arrayWithMiddleSubtree();
        var child = root.getChildren().get(1);

        assertStructure("root", root,
            List.of(String.class, Object[].class, String.class),
            List.of(String.class, Integer.class, Double.class, String.class));
        assertStructure("child", child,
            List.of(Integer.class, Double.class),
            List.of(Integer.class, Double.class));
    }

    // F3 - P06: expand two nested levels

    @Test
    void p06_packMultipleLevelsOfNesting() {
        // Arrange
        var root = ResultShapeTestFixtures.arrayWithTwoNestedLevels();
        Object[] values = {"Matteo", 25, 28.5, true};
        Class<?>[] types = {String.class, Integer.class, Double.class, Boolean.class};
        String[] aliases = {"name", "age", "average", "active"};

        // Act
        Object[] result = root.pack(values, types, aliases);

        // Assert
        Object[] expected = {"Matteo", new Object[]{25, new Object[]{28.5, true}}};
        assertArrayEquals(expected, result);
        assertEquals(Object[].class, result.getClass());
        assertEquals(Object[].class, result[1].getClass());
        Object[] middle = (Object[]) result[1];
        assertEquals(Object[].class, middle[1].getClass());
    }

    @Test
    void p06_describeMultipleLevelsOfNesting() {
        var root = ResultShapeTestFixtures.arrayWithTwoNestedLevels();
        var x = root.getChildren().get(1);
        var y = x.getChildren().get(1);

        assertStructure("root", root,
            List.of(String.class, Object[].class),
            List.of(String.class, Integer.class, Double.class, Boolean.class));
        assertStructure("x", x,
            List.of(Integer.class, Object[].class),
            List.of(Integer.class, Double.class, Boolean.class));
        assertStructure("y", y,
            List.of(Double.class, Boolean.class),
            List.of(Double.class, Boolean.class));
    }

    // F3 - P08 and P09: supply the constructor or let NewInstance find it

    @Test
    void p08_packStudentWithExplicitConstructor() throws NoSuchMethodException {
        var constructor = Student.class.getConstructor(String.class, Integer.class, String.class);
        assertPacksStudent(new FillStrategy.NewInstance<>(constructor));
    }

    @Test
    void p09_packStudentWithConstructorLookup() {
        assertPacksStudent(new FillStrategy.NewInstance<>(Student.class));
    }

    // F3 - P10: Bean selects setters by alias

    @Test
    void p10_packStudentBeanWithSwappedNameAndSurnameAliases() {
        // Arrange - Swap only the aliases of the two String values
        var strategy = new FillStrategy.Bean<>(StudentBean.class);
        var root = new ResultShape<>(StudentBean.class, strategy);
        root.add(String.class, Integer.class, String.class);

        Object[] values = {"Matteo", 25, "Giustini"};
        Class<?>[] types = {String.class, Integer.class, String.class};
        String[] aliases = {"surname", "age", "name"};

        // Act - Each alias identifies a public setter with a matching parameter type
        StudentBean result = assertDoesNotThrow(
            () -> root.pack(values, types, aliases),
            "Bean packing should accept the valid aliases surname, age and name");

        // Assert
        assertNotNull(result);
        assertAll("StudentBean",
            () -> assertEquals("Giustini", result.getName(), "name"),
            () -> assertEquals(Integer.valueOf(25), result.getAge(), "age"),
            () -> assertEquals("Matteo", result.getSurname(), "surname")
        );
    }

    // F3 - P11: each alias identifies a distinct map key

    @Test
    void p11_packMapUsingAliasesAsKeys() throws NoSuchMethodException {
        Map<?, ?> result = packWithMap(new String[]{"name", "age", "surname"});

        // Assert - Compare the complete mapping independently of iteration order
        assertEquals(Map.of("name", "Matteo", "age", 25, "surname", "Giustini"), result);
    }

    // F3 - P12a and P12b: the first parameter of put selects the key type

    @Test
    void p12a_packFactoryContainerByIndex() throws NoSuchMethodException {
        var expected = new StudentContainer();

        StudentContainer result = packWithFactory(expected, int.class);

        assertSame(expected, result);
        assertAll("Factory by index",
            () -> assertEquals(Map.of(0, "Matteo", 1, 25, 2, "Giustini"), result.getByIndex()),
            () -> assertTrue(result.getByAlias().isEmpty(), "Unexpected alias entries")
        );
    }

    @Test
    void p12b_packFactoryContainerByAlias() throws NoSuchMethodException {
        var expected = new StudentContainer();

        StudentContainer result = packWithFactory(expected, String.class);

        assertSame(expected, result);
        assertAll("Factory by alias",
            () -> assertTrue(result.getByIndex().isEmpty(), "Unexpected index entries"),
            () -> assertEquals(Map.of("name", "Matteo", "age", 25, "surname", "Giustini"), result.getByAlias())
        );
    }

    // F3 - P24: pack documents types[] as the source of constructor argument types

    @Test
    void p24_packSelectsPrimitiveConstructorFromExplicitTypes() {
        // Arrange - The age is boxed in values and declared as Integer in the child shape
        var strategy = new FillStrategy.NewInstance<>(OverloadedStudent.class);
        var root = new ResultShape<>(OverloadedStudent.class, strategy);
        root.add(String.class, Integer.class, String.class);

        Object[] values = {"Matteo", 25, "Giustini"};
        Class<?>[] types = {String.class, int.class, String.class};
        String[] aliases = {"name", "age", "surname"};

        // Act
        OverloadedStudent result = root.pack(values, types, aliases);

        // Assert - Both constructors preserve the values, so check the selected overload too
        assertNotNull(result);
        assertAll("OverloadedStudent",
            () -> assertEquals("Matteo", result.getName()),
            () -> assertEquals(Integer.valueOf(25), result.getAge()),
            () -> assertEquals("Giustini", result.getSurname()),
            () -> assertEquals(int.class, result.getAgeParameterType(), "Age parameter selected from types[1]")
        );
    }

    // F3 - P35: duplicate aliases share one key, with no specified insertion order

    @Test
    void p35_packMapWithDuplicateNameAlias() throws NoSuchMethodException {
        Map<?, ?> result = packWithMap(new String[]{"name", "age", "name"});

        assertNotNull(result);
        Object name = result.get("name");
        assertAll("Duplicate aliases",
            () -> assertEquals(2, result.size(), "Distinct keys"),
            () -> assertEquals(25, result.get("age"), "Value for age"),
            () -> assertTrue("Matteo".equals(name) || "Giustini".equals(name),
                () -> "Unexpected value for name in " + result)
        );
    }

    private static Map<?, ?> packWithMap(String[] aliases) throws NoSuchMethodException {
        var put = HashMap.class.getMethod("put", Object.class, Object.class);
        var root = new ResultShape<>(HashMap.class, new FillStrategy.Map<>(put));
        root.add(String.class, Integer.class, String.class);
        Object[] values = {"Matteo", 25, "Giustini"};
        Class<?>[] types = {String.class, Integer.class, String.class};
        return root.pack(values, types, aliases);
    }

    private static StudentContainer packWithFactory(StudentContainer container, Class<?> keyType)
            throws NoSuchMethodException {
        ObjectFactory<StudentContainer> factory = () -> container;
        var put = StudentContainer.class.getMethod("put", keyType, Object.class);
        var strategy = new FillStrategy.Factory<>(factory, put);
        var root = new ResultShape<>(StudentContainer.class, strategy);
        root.add(String.class, Integer.class, String.class);

        Object[] values = {"Matteo", 25, "Giustini"};
        Class<?>[] types = {String.class, Integer.class, String.class};
        String[] aliases = {"name", "age", "surname"};
        return root.pack(values, types, aliases);
    }

    private static void assertPacksStudent(FillStrategy.NewInstance<Student> strategy) {
        // Arrange
        var root = new ResultShape<>(Student.class, strategy);
        root.add(String.class, Integer.class, String.class);

        Object[] values = {"Matteo", 25, "Giustini"};
        Class<?>[] types = {String.class, Integer.class, String.class};
        String[] aliases = {"name", "age", "surname"};

        // Act
        Student result = root.pack(values, types, aliases);

        // Assert
        assertNotNull(result);
        assertAll("Student",
            () -> assertEquals("Matteo", result.getName()),
            () -> assertEquals(Integer.valueOf(25), result.getAge()),
            () -> assertEquals("Giustini", result.getSurname())
        );
    }

    private static void assertStructure(String node, ResultShape<?> shape,
                                        List<Class<?>> direct, List<Class<?>> expanded) {
        assertAll(node,
            () -> assertEquals(direct.size(), shape.length(), "length()"),
            () -> assertEquals(expanded.size(), shape.argLength(), "argLength()"),
            () -> assertEquals(direct, shape.getTypes(), "getTypes()"),
            () -> assertEquals(expanded, shape.getCompositeTypes(), "getCompositeTypes()")
        );
    }
}
