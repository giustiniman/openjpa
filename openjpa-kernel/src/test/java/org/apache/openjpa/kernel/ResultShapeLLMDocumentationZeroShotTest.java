package org.apache.openjpa.kernel;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// ISW2 L1 (documentation). IDs refer to the original LLM generation.
// Tests tagged llm-diagnostic reproduce known issues on OpenJPA 4.2.0.
public class ResultShapeLLMDocumentationZeroShotTest {

    public static final class Entry {
        private final String label;
        private final int count;

        public Entry(String label, int count) {
            this.label = label;
            this.count = count;
        }
    }

    private static final class RecordingStrategy implements FillStrategy<Entry> {
        private Object[] data;
        private Class<?>[] types;
        private String[] aliases;
        private final Entry result = new Entry("recorded", 42);

        @Override
        public Entry fill(Object[] data, Class<?>[] types, String[] aliases) {
            this.data = data.clone();
            this.types = types.clone();
            this.aliases = aliases.clone();
            return result;
        }
    }

    // L1-R01
    @Test
    void defaultConstructorCreatesCompoundShapeWithAssignmentForScalarType() {
        ResultShape<String> shape = new ResultShape<>(String.class);

        assertSame(String.class, shape.getType());
        assertInstanceOf(FillStrategy.Assign.class, shape.getStrategy());
        assertTrue(shape.isCompound());
        assertFalse(shape.isPrimitive());
        assertFalse(shape.isNesting());
        assertFalse(shape.isNested());
    }

    // L1-R02
    @Test
    void bothDefaultStrategyConstructorsChooseArrayForArrayTypes() {
        ResultShape<String[]> implicit = new ResultShape<>(String[].class);
        ResultShape<Object[]> explicit = new ResultShape<>(Object[].class, false);

        assertSame(String[].class, implicit.getType());
        assertInstanceOf(FillStrategy.Array.class, implicit.getStrategy());
        assertTrue(implicit.isCompound());
        assertSame(Object[].class, explicit.getType());
        assertInstanceOf(FillStrategy.Array.class, explicit.getStrategy());
        assertTrue(explicit.isCompound());
        assertFalse(explicit.isPrimitive());
    }

    // L1-R03
    @Test
    void primitiveShapeCanDescribeAReferenceTypeAndAssignItsInput() {
        ResultShape<Object> shape = new ResultShape<>(Object.class, true);
        Object value = new Object();

        assertTrue(shape.isPrimitive());
        assertFalse(shape.isCompound());
        assertFalse(shape.isNesting());
        assertInstanceOf(FillStrategy.Assign.class, shape.getStrategy());
        assertEquals(1, shape.argLength());
        assertSame(value, shape.pack(new Object[] { value },
                new Class<?>[] { Object.class }, new String[] { "value" }));
    }

    // L1-R04
    @Test
    void explicitPrimitiveStrategyPreservesDeclaredJavaPrimitiveType() {
        FillStrategy<Integer> assign = new FillStrategy.Assign<>();
        ResultShape<Integer> shape = new ResultShape<>(int.class, assign, true);

        assertSame(int.class, shape.getType());
        assertSame(assign, shape.getStrategy());
        assertTrue(shape.isPrimitive());
        assertFalse(shape.isCompound());
        assertEquals(Integer.valueOf(17), shape.pack(new Object[] { 17 },
                new Class<?>[] { int.class }, new String[] { "count" }));
    }

    // L1-R05
    @Test
    void arrayCannotBeDeclaredPrimitive() {
        // The API prohibits this declaration but does not specify the runtime exception type.
        assertThrows(RuntimeException.class, () -> new ResultShape<>(String[].class, true));
    }

    // L1-R06
    @Test
    void primitiveCategoryCannotBeChangedByAddingOrNestingChildren() {
        ResultShape<String> primitive = new ResultShape<>(String.class, true);
        ResultShape<Object[]> child = new ResultShape<>(Object[].class);
        child.add(Integer.class);

        // Assume illegal structural changes are reported by unchecked exceptions.
        assertThrows(RuntimeException.class, () -> primitive.add(Integer.class));
        assertThrows(RuntimeException.class, () -> primitive.nest(child));
        assertTrue(primitive.isPrimitive());
        assertFalse(primitive.isCompound());
        assertFalse(primitive.isNesting());
        assertEquals(1, primitive.argLength());
    }

    // L1-R07
    @Tag("llm-diagnostic")
    @Test
    void explicitCompoundStrategyReceivesValuesTypesAndAliasesInOrder() {
        RecordingStrategy strategy = new RecordingStrategy();
        ResultShape<Entry> shape = new ResultShape<>(Entry.class, strategy, false);
        shape.add(String.class, int.class);

        assertTrue(shape.isCompound());
        assertFalse(shape.isPrimitive());
        assertSame(strategy, shape.getStrategy());
        Entry packed = shape.pack(new Object[] { "sample", 9 },
                new Class<?>[] { String.class, int.class },
                new String[] { "label", "count" });

        assertSame(strategy.result, packed);
        assertArrayEquals(new Object[] { "sample", 9 }, strategy.data);
        assertArrayEquals(new Class<?>[] { String.class, int.class }, strategy.types);
        assertArrayEquals(new String[] { "label", "count" }, strategy.aliases);
    }

    // L1-R08
    @Test
    void aliasCanBeAssignedAndReplacedIndependentlyOfAnotherShape() {
        ResultShape<String> first = new ResultShape<>(String.class, true);
        ResultShape<String> second = new ResultShape<>(String.class, true);

        // Assume setAlias is fluent and a later assignment replaces the earlier one.
        assertSame(first, first.setAlias("original"));
        assertEquals("original", first.getAlias());
        second.setAlias("second");
        first.setAlias("updated");
        assertEquals("updated", first.getAlias());
        assertEquals("second", second.getAlias());
    }

    // L1-R09
    @Test
    void successiveAddsAppendPrimitiveChildrenIncludingRepeatedTypes() {
        ResultShape<Object[]> shape = new ResultShape<>(Object[].class);

        // Assume add returns the receiver for chaining.
        assertSame(shape, shape.add(String.class, int.class));
        shape.add(String.class);

        List<Class<?>> expected = List.of(String.class, int.class, String.class);
        assertEquals(expected, shape.getTypes());
        assertEquals(expected, shape.getCompositeTypes());
        assertEquals(3, shape.length());
        assertEquals(3, shape.argLength());
        assertTrue(shape.isCompound());
        assertFalse(shape.isNesting());

        List<ResultShape<?>> children = shape.getChildren();
        assertEquals(3, children.size());
        for (int i = 0; i < children.size(); i++) {
            ResultShape<?> child = children.get(i);
            assertSame(expected.get(i), child.getType());
            assertTrue(child.isPrimitive());
            assertFalse(child.isCompound());
            assertInstanceOf(FillStrategy.Assign.class, child.getStrategy());
        }
    }

    // L1-R10
    @Tag("llm-diagnostic")
    @Test
    void classBasedNestReturnsNewChildAndSeparatesDirectFromFlattenedTypes() {
        ResultShape<Object[]> root = new ResultShape<>(Object[].class);
        root.add(String.class);
        FillStrategy<Object[]> array = new FillStrategy.Array<>(Object[].class);

        ResultShape<Object[]> child = root.nest(Object[].class, array, int.class, Date.class);
        root.add(Double.class);

        assertSame(child, root.getChildren().get(1));
        assertSame(Object[].class, child.getType());
        assertSame(array, child.getStrategy());
        assertEquals(List.of(int.class, Date.class), child.getTypes());
        assertEquals(List.of(String.class, Object[].class, Double.class), root.getTypes());
        assertEquals(List.of(String.class, int.class, Date.class, Double.class),
                root.getCompositeTypes());
        assertEquals(3, root.length());
        assertEquals(4, root.argLength());
        assertEquals(2, child.length());
        assertEquals(2, child.argLength());
        assertTrue(root.isNesting());
        assertFalse(root.isNested());
        assertTrue(child.isNested());
        assertFalse(child.isNesting());
        assertTrue(child.isCompound());
        assertTrue(child.isParent(root));
        assertEquals(Set.of(root), child.getParents());
    }

    // L1-R11
    @Tag("llm-diagnostic")
    @Test
    void existingShapeCanBeNestedAndThenExtendedToAnotherLevel() {
        ResultShape<Object[]> root = new ResultShape<>(Object[].class);
        ResultShape<Object[]> middle = new ResultShape<>(Object[].class);
        ResultShape<String[]> inner = new ResultShape<>(String[].class);
        root.add(Long.class);
        middle.add(int.class);
        inner.add(String.class, String.class);

        assertFalse(root.isNesting());
        assertSame(root, root.nest(middle));
        assertSame(middle, root.getChildren().get(1));
        assertTrue(root.isNesting());
        assertTrue(middle.isNested());
        assertFalse(middle.isNesting());
        assertEquals(2, root.argLength());

        middle.nest(inner);
        assertTrue(middle.isNesting());
        assertTrue(inner.isNested());
        assertTrue(inner.isParent(middle));
        assertTrue(inner.isParent(root));
        assertFalse(root.isParent(inner));
        assertFalse(middle.isParent(inner));
        assertEquals(Set.of(middle), inner.getParents());
        assertEquals(Set.of(root), middle.getParents());
        assertEquals(List.of(Long.class, Object[].class), root.getTypes());
        assertEquals(List.of(int.class, String[].class), middle.getTypes());
        assertEquals(List.of(Long.class, int.class, String.class, String.class),
                root.getCompositeTypes());
        assertEquals(2, root.length());
        assertEquals(4, root.argLength());
        assertEquals(3, middle.argLength());
    }

    // L1-R12
    @Tag("llm-diagnostic")
    @Test
    void sharedChildTracksBothImmediateParentsWithoutMakingThemAncestorsOfEachOther() {
        ResultShape<Object[]> left = new ResultShape<>(Object[].class);
        ResultShape<Object[]> right = new ResultShape<>(Object[].class);
        ResultShape<String[]> shared = new ResultShape<>(String[].class);
        shared.add(String.class, String.class);

        left.nest(shared);
        right.nest(shared);

        assertEquals(Set.of(left, right), shared.getParents());
        assertTrue(shared.isParent(left));
        assertTrue(shared.isParent(right));
        assertFalse(left.isParent(right));
        assertFalse(right.isParent(left));
        assertSame(shared, left.getChildren().get(0));
        assertSame(shared, right.getChildren().get(0));
    }

    // L1-R14
    @Test
    void nestingAnImmediateParentOrGrandparentIsRejected() {
        ResultShape<Object[]> root = new ResultShape<>(Object[].class);
        ResultShape<Object[]> middle = new ResultShape<>(Object[].class);
        ResultShape<Object[]> leaf = new ResultShape<>(Object[].class);
        leaf.add(String.class);
        root.nest(middle);
        middle.nest(leaf);

        // The contract bars cycles without specifying the exception subclass.
        assertThrows(RuntimeException.class, () -> leaf.nest(middle));
        assertThrows(RuntimeException.class, () -> leaf.nest(root));
        assertFalse(root.isNested());
        assertFalse(leaf.isNesting());
        assertEquals(List.of(String.class), leaf.getTypes());
        assertEquals(Set.of(root), middle.getParents());
    }

    // L1-R15
    @Test
    void arrayPackingPreservesOrderAndNullElements() {
        ResultShape<String[]> shape = new ResultShape<>(String[].class);
        shape.add(String.class, String.class, String.class);

        String[] result = shape.pack(new Object[] { "first", null, "last" },
                new Class<?>[] { String.class, String.class, String.class },
                new String[] { "one", "two", "three" });

        assertArrayEquals(new String[] { "first", null, "last" }, result);
    }

    // L1-R16
    @Test
    void constructorStrategyPacksBoxedInputIntoPrimitiveConstructorParameter() {
        FillStrategy<Entry> strategy = new FillStrategy.NewInstance<>(Entry.class);
        ResultShape<Entry> shape = new ResultShape<>(Entry.class, strategy);
        assertTrue(shape.isCompound());
        assertSame(strategy, shape.getStrategy());
        shape.add(String.class, int.class);

        Entry entry = shape.pack(new Object[] { "books", 3 },
                new Class<?>[] { String.class, int.class }, new String[] { "label", "count" });

        assertEquals("books", entry.label);
        assertEquals(3, entry.count);
    }

    // L1-R17
    @Tag("llm-diagnostic")
    @Test
    void mapPackingUsesAliasesAsKeys() throws NoSuchMethodException {
        FillStrategy<HashMap> strategy = new FillStrategy.Map<>(
                HashMap.class.getMethod("put", Object.class, Object.class));
        ResultShape<HashMap> shape = new ResultShape<>(HashMap.class, strategy);
        shape.add(String.class, int.class);

        Map<?, ?> result = shape.pack(new Object[] { "blue", 12 },
                new Class<?>[] { String.class, int.class }, new String[] { "color", "quantity" });

        assertEquals(Map.of("color", "blue", "quantity", 12), result);
    }

    // L1-R18
    @Tag("llm-diagnostic")
    @Test
    void nestedPackingConsumesExactlyTheInputsForEachChildAndResumesAtNextSibling() {
        ResultShape<Object[]> root = new ResultShape<>(Object[].class);
        root.add(String.class);
        root.nest(Entry.class, new FillStrategy.NewInstance<>(Entry.class), String.class, int.class);
        root.add(Double.class);

        Object[] result = root.pack(new Object[] { "start", "item", 7, 2.5 },
                new Class<?>[] { String.class, String.class, int.class, Double.class },
                new String[] { "header", "label", "count", "price" });

        assertEquals(3, result.length);
        assertEquals("start", result[0]);
        Entry entry = assertInstanceOf(Entry.class, result[1]);
        assertEquals("item", entry.label);
        assertEquals(7, entry.count);
        assertEquals(2.5, result[2]);
    }

    // L1-R19
    @Test
    void deepPackingPreservesEachArrayBoundary() {
        ResultShape<Object[]> root = new ResultShape<>(Object[].class);
        ResultShape<Object[]> middle = new ResultShape<>(Object[].class);
        ResultShape<String[]> inner = new ResultShape<>(String[].class);
        inner.add(String.class, String.class);
        middle.add(int.class);
        middle.nest(inner);
        root.nest(middle);
        root.add(Boolean.class);

        Object[] result = root.pack(new Object[] { 5, "a", "b", true },
                new Class<?>[] { int.class, String.class, String.class, Boolean.class },
                new String[] { "count", "first", "second", "enabled" });

        assertEquals(2, result.length);
        Object[] nested = assertInstanceOf(Object[].class, result[0]);
        assertEquals(2, nested.length);
        assertEquals(5, nested[0]);
        assertArrayEquals(new String[] { "a", "b" }, assertInstanceOf(String[].class, nested[1]));
        assertEquals(Boolean.TRUE, result[1]);
    }

    // L1-R20
    @Test
    void readableRepresentationIdentifiesTheShapeAndItsChildren() {
        ResultShape<Entry> shape = new ResultShape<>(Entry.class,
                new FillStrategy.NewInstance<>(Entry.class));
        shape.add(String.class, int.class);

        String description = shape.toString();

        // Assume the readable format includes type names without requiring specific punctuation.
        assertTrue(description.contains("Entry"), description);
        assertTrue(description.contains("String"), description);
        assertTrue(description.contains("int"), description);
    }
}
