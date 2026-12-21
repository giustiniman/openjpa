package org.apache.openjpa.kernel;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.openjpa.kernel.ResultShapeTestFixtures.Student;
import org.junit.jupiter.api.Test;

import static org.apache.openjpa.kernel.ResultShapeAssertions.assertPrimitiveChildren;
import static org.junit.jupiter.api.Assertions.*;

class ResultShapePackCharacterizationTest {

    // F3 - pack(): an empty compound array shape requires one value

    @Test
    void p03a_packEmptyShapeWithoutValues() {
        // Arrange
        var root = new ResultShape<>(Object[].class);
        Object[] values = {};
        Class<?>[] types = {};
        String[] aliases = {};

        // Act & Assert
        assertThrowsExactly(IndexOutOfBoundsException.class,
                () -> root.pack(values, types, aliases));

        // Assert - No child was added
        assertTrue(root.getChildren().isEmpty());
    }

    @Test
    void p03b_packEmptyShapeWithOneValue() {
        // Arrange
        var root = new ResultShape<>(Object[].class);
        Object[] values = {"Matteo"};
        Class<?>[] types = {String.class};
        String[] aliases = {"name"};

        // Precondition - No children, one required argument
        assertTrue(root.getChildren().isEmpty());
        assertEquals(1, root.length());
        assertEquals(1, root.argLength());

        // Act
        Object[] result = root.pack(values, types, aliases);

        // Assert
        assertNotNull(result);
        assertEquals(Object[].class, result.getClass());
        assertArrayEquals(new Object[]{"Matteo"}, result);
        assertTrue(root.getChildren().isEmpty());
    }

    // F3 - pack(): Assign preserves the first value's identity with multiple children

    @Test
    void p07_packCompoundShapeUsingAssignReturnsFirstInstance() {
        // Arrange - Keep the original reference even if pack changes the input array
        String first = new String("Matteo");
        var root = new ResultShape<>(String.class, false);
        root.add(String.class, Integer.class, String.class);

        Object[] values = {first, 25, "Giustini"};
        Class<?>[] types = {String.class, Integer.class, String.class};
        String[] aliases = {"name", "age", "surname"};

        // Precondition - A compound shape with three arguments uses Assign
        assertTrue(root.isCompound());
        assertInstanceOf(FillStrategy.Assign.class, root.getStrategy());
        assertEquals(3, root.length());
        assertEquals(3, root.argLength());

        // Act
        String result = root.pack(values, types, aliases);

        // Assert
        assertSame(first, result);
    }

    // F3 - P13 to P16: vary the number of values for a shape requiring three arguments

    @Test
    void p13_packWithNullValuesPreservesChildrenAndLengths() {
        Object[] values = null;
        Class<?>[] types = {String.class, Integer.class, String.class};
        String[] aliases = {"name", "age", "surname"};

        assertRejectedValues(NullPointerException.class, values, types, aliases);
    }

    @Test
    void p14_packWithEmptyArraysRejectsZeroValues() {
        Object[] values = {};
        Class<?>[] types = {};
        String[] aliases = {};

        assertRejectedValues(IndexOutOfBoundsException.class, values, types, aliases);
    }

    @Test
    void p15_packWithOneMissingValueRejectsPartialInput() {
        Object[] values = {"Matteo", 25};
        Class<?>[] types = {String.class, Integer.class};
        String[] aliases = {"name", "age"};

        assertRejectedValues(IndexOutOfBoundsException.class, values, types, aliases);
    }

    @Test
    void p16_packWithOneExtraValueReturnsFirstThreeValues() {
        Object[] values = {"Matteo", 25, "Giustini", true};
        Class<?>[] types = {String.class, Integer.class, String.class, Boolean.class};
        String[] aliases = {"name", "age", "surname", "active"};

        assertPackedValues(new Object[]{"Matteo", 25, "Giustini"}, values, types, aliases);
    }

    // F3 - P17 to P19: vary the values while keeping the types aligned with the input

    @Test
    void p17_packPreservesNullInIntegerPosition() {
        Object[] values = {"Matteo", null, "Giustini"};
        Class<?>[] types = {String.class, Integer.class, String.class};
        String[] aliases = {"name", "age", "surname"};

        assertPackedValues(new Object[]{"Matteo", null, "Giustini"}, values, types, aliases);
    }

    @Test
    void p18_packPreservesStringInIntegerPosition() {
        Object[] values = {"Matteo", "venticinque", "Giustini"};
        Class<?>[] types = {String.class, String.class, String.class};
        String[] aliases = {"name", "age", "surname"};

        assertPackedValues(new Object[]{"Matteo", "venticinque", "Giustini"}, values, types, aliases);
    }

    @Test
    void p19_packPreservesNullNameAndStringInIntegerPosition() {
        Object[] values = {null, "venticinque", "Giustini"};
        Class<?>[] types = {String.class, String.class, String.class};
        String[] aliases = {"name", "age", "surname"};

        assertPackedValues(new Object[]{null, "venticinque", "Giustini"}, values, types, aliases);
    }

    // F3 - P20 to P23: vary the presence and length of types[] with the P09 inputs

    @Test
    void p20_packStudentWithNullTypesArray() {
        assertRejectedTypes(NullPointerException.class, null);
    }

    @Test
    void p21_packStudentWithEmptyTypesArray() {
        Class<?>[] types = {};
        assertRejectedTypes(ArrayIndexOutOfBoundsException.class, types);
    }

    @Test
    void p22_packStudentWithOneMissingType() {
        Class<?>[] types = {String.class, Integer.class};
        assertRejectedTypes(ArrayIndexOutOfBoundsException.class, types);
    }

    @Test
    void p23_packStudentWithOneExtraType() {
        Class<?>[] types = {String.class, Integer.class, String.class, Boolean.class};
        assertStudentPackedWithTypes(types);
    }

    // P24 checks the documented constructor choice in ResultShapePackBBTest
    // F3 - P25 to P27: keep three entries but vary their compatibility with values

    @Test
    void p25_packStudentWithNullAgeType() {
        Class<?>[] types = {String.class, null, String.class};
        assertStudentPackedWithTypes(types);
    }

    @Test
    void p26_packStudentWithIncompatibleAgeType() {
        Class<?>[] types = {String.class, Double.class, String.class};
        assertStudentPackedWithTypes(types);
    }

    @Test
    void p27_packStudentWithNullNameTypeAndIncompatibleAgeType() {
        Class<?>[] types = {null, Double.class, String.class};
        assertStudentPackedWithTypes(types);
    }

    // F3 - P28 to P31: vary the presence and length of aliases[] with the P11 inputs

    @Test
    void p28_packMapWithNullAliasesArray() throws NoSuchMethodException {
        assertRejectedAliases(NullPointerException.class, null);
    }

    @Test
    void p29_packMapWithEmptyAliasesArray() throws NoSuchMethodException {
        assertRejectedAliases(ArrayIndexOutOfBoundsException.class, new String[]{});
    }

    @Test
    void p30_packMapWithOneMissingAlias() throws NoSuchMethodException {
        String[] aliases = {"name", "age"};
        assertRejectedAliases(ArrayIndexOutOfBoundsException.class, aliases);
    }

    @Test
    void p31_packMapWithOneExtraAliasPreservesMapping() throws NoSuchMethodException {
        // P11 checks the actual keys. Here only the fourth alias varies.
        Map<?, ?> baseline = packStudentMap(new String[]{"name", "age", "surname"});
        Map<?, ?> result = packStudentMap(new String[]{"name", "age", "surname", "active"});

        assertEquals(baseline, result);
        assertFalse(result.containsKey("active"));
    }

    private static ResultShape<?> studentMapShape() throws NoSuchMethodException {
        var put = HashMap.class.getMethod("put", Object.class, Object.class);
        var root = new ResultShape<>(HashMap.class, new FillStrategy.Map<>(put));
        root.add(String.class, Integer.class, String.class);
        return root;
    }

    private static void assertRejectedAliases(Class<? extends RuntimeException> expectedException, String[] aliases)
            throws NoSuchMethodException {
        var root = studentMapShape();
        Object[] values = {"Matteo", 25, "Giustini"};
        Class<?>[] types = {String.class, Integer.class, String.class};

        assertThrowsExactly(expectedException, () -> root.pack(values, types, aliases));
    }

    private static Map<?, ?> packStudentMap(String[] aliases) throws NoSuchMethodException {
        var root = studentMapShape();
        Object[] values = {"Matteo", 25, "Giustini"};
        Class<?>[] types = {String.class, Integer.class, String.class};
        return assertInstanceOf(Map.class, root.pack(values, types, aliases));
    }

    private static ResultShape<Student> studentShape() {
        var root = new ResultShape<>(Student.class, new FillStrategy.NewInstance<>(Student.class));
        root.add(String.class, Integer.class, String.class);
        return root;
    }

    private static void assertRejectedTypes(Class<? extends RuntimeException> expectedException, Class<?>[] types) {
        var root = studentShape();
        Object[] values = {"Matteo", 25, "Giustini"};
        String[] aliases = {"name", "age", "surname"};

        assertThrowsExactly(expectedException, () -> root.pack(values, types, aliases));
    }

    private static void assertStudentPackedWithTypes(Class<?>[] types) {
        var root = studentShape();
        Object[] values = {"Matteo", 25, "Giustini"};
        String[] aliases = {"name", "age", "surname"};

        Student result = root.pack(values, types, aliases);

        assertNotNull(result);
        assertAll("Student",
            () -> assertEquals("Matteo", result.getName()),
            () -> assertEquals(Integer.valueOf(25), result.getAge()),
            () -> assertEquals("Giustini", result.getSurname())
        );
    }

    private static ResultShape<Object[]> flatStudentShape() {
        var root = new ResultShape<>(Object[].class);
        root.add(String.class, Integer.class, String.class);
        return root;
    }

    private static void assertRejectedValues(Class<? extends RuntimeException> expectedException,
                                             Object[] values, Class<?>[] types, String[] aliases) {
        var root = flatStudentShape();
        var originalChildren = List.copyOf(root.getChildren());

        assertThrowsExactly(expectedException, () -> root.pack(values, types, aliases));
        assertFlatShapeUnchanged(root, originalChildren);
    }

    private static void assertPackedValues(Object[] expected, Object[] values, Class<?>[] types, String[] aliases) {
        var root = flatStudentShape();
        var originalChildren = List.copyOf(root.getChildren());

        Object[] result = root.pack(values, types, aliases);

        assertArrayEquals(expected, result);
        assertEquals(Object[].class, result.getClass());
        assertFlatShapeUnchanged(root, originalChildren);
    }

    private static void assertFlatShapeUnchanged(ResultShape<?> root, List<ResultShape<?>> originalChildren) {
        // The two String children are distinguishable by identity
        assertPrimitiveChildren(root, String.class, Integer.class, String.class);
        for (int i = 0; i < originalChildren.size(); i++) {
            assertSame(originalChildren.get(i), root.getChildren().get(i), "Child at index " + i);
        }
        assertEquals(3, root.length());
        assertEquals(3, root.argLength());
    }
}
