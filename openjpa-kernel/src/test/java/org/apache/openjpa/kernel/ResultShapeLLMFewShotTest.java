package org.apache.openjpa.kernel;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// ISW2 L3 (few-shot examples). IDs refer to the original LLM generation.
class ResultShapeLLMFewShotTest {

    private static final class RecordingStrategy<T> implements FillStrategy<T> {
        private final T result;
        private int calls;
        private Object[] data;
        private Class<?>[] types;
        private String[] aliases;

        private RecordingStrategy(T result) {
            this.result = result;
        }

        @Override
        public T fill(Object[] data, Class<?>[] types, String[] aliases) {
            calls++;
            this.data = data.clone();
            this.types = types.clone();
            this.aliases = aliases.clone();
            return result;
        }
    }

    // L3-R01
    @Test
    void defaultScalarShapeStartsAsAnEmptyCompoundWithAssignmentStrategy() {
        var shape = new ResultShape<>(String.class);

        assertSame(String.class, shape.getType());
        assertInstanceOf(FillStrategy.Assign.class, shape.getStrategy());
        assertTrue(shape.isCompound());
        assertFalse(shape.isPrimitive());
        assertFalse(shape.isNesting());
        assertFalse(shape.isNested());
        assertTrue(shape.getChildren().isEmpty());
        assertTrue(shape.getParents().isEmpty());
        assertEquals(List.of(String.class), shape.getTypes());
        assertEquals(List.of(String.class), shape.getCompositeTypes());
        assertEquals(1, shape.length());
        assertEquals(1, shape.argLength());
        assertEquals("String", shape.toString());
        assertEquals("first", shape.pack(new Object[]{"first", "extra"},
                new Class<?>[]{String.class, String.class}, new String[]{"a", "b"}));
    }

    // L3-R02
    @Test
    void defaultArrayShapeUsesArrayStrategyAndPacksOneElementWhenEmpty() {
        var shape = new ResultShape<>(String[].class, false);

        assertSame(String[].class, shape.getType());
        assertInstanceOf(FillStrategy.Array.class, shape.getStrategy());
        assertTrue(shape.isCompound());
        assertFalse(shape.isPrimitive());
        assertFalse(shape.isNesting());
        assertEquals(List.of(String[].class), shape.getTypes());
        assertEquals(List.of(String[].class), shape.getCompositeTypes());
        assertEquals("String[]", shape.toString());
        assertEquals(1, shape.length());
        assertEquals(1, shape.argLength());
        String[] result = shape.pack(new Object[]{"one"}, new Class<?>[]{String.class},
                new String[]{"item"});
        assertEquals(String[].class, result.getClass());
        assertArrayEquals(new String[]{"one"}, result);
    }

    // L3-R03
    @Test
    void primitiveShapeHasOneArgumentAndAssignsItsFirstValue() {
        var shape = new ResultShape<>(int.class, true);

        assertSame(int.class, shape.getType());
        assertInstanceOf(FillStrategy.Assign.class, shape.getStrategy());
        assertTrue(shape.isPrimitive());
        assertFalse(shape.isCompound());
        assertFalse(shape.isNesting());
        assertFalse(shape.isNested());
        assertTrue(shape.getParents().isEmpty());
        assertEquals(1, shape.argLength());
        assertEquals(1, shape.length());
        assertEquals(List.of(int.class), shape.getCompositeTypes());
        assertEquals("int", shape.toString());
        assertEquals(Integer.valueOf(42), shape.pack(new Object[]{42, 99},
                new Class<?>[]{int.class, int.class}, new String[]{"answer", "ignored"}));
    }

    // L3-R04
    @Test
    void primitiveChildAccessorsCurrentlyDereferenceANullChildList() {
        var shape = new ResultShape<>(String.class, true);

        // These two accessors currently assume that the shape has a child list.
        assertThrows(NullPointerException.class, shape::getTypes);
        assertThrows(NullPointerException.class, shape::getChildren);
    }

    // L3-R05
    @Test
    void allConstructorsRejectANullResultType() {
        FillStrategy<String> strategy = new FillStrategy.Assign<>();

        assertThrows(NullPointerException.class, () -> new ResultShape<String>(null));
        assertThrows(NullPointerException.class, () -> new ResultShape<String>(null, true));
        assertThrows(NullPointerException.class, () -> new ResultShape<String>(null, strategy));
        assertThrows(NullPointerException.class, () -> new ResultShape<String>(null, strategy, false));
    }

    // L3-R06
    @Test
    void automaticStrategyConstructorRejectsPrimitiveArrayShapes() {
        assertThrows(IllegalArgumentException.class, () -> new ResultShape<>(Object[].class, true));
        assertThrows(IllegalArgumentException.class, () -> new ResultShape<>(int[].class, true));
    }

    // L3-R07
    @Test
    void explicitStrategyConstructorCanTreatAnArrayAsASinglePrimitiveValue() {
        // The constructor accepting a strategy and a flag skips the array restriction.
        FillStrategy<String[]> strategy = new FillStrategy.Assign<>();
        var shape = new ResultShape<>(String[].class, strategy, true);
        String[] value = {"a", "b"};

        assertSame(strategy, shape.getStrategy());
        assertTrue(shape.isPrimitive());
        assertFalse(shape.isCompound());
        assertEquals(1, shape.argLength());
        assertSame(value, shape.pack(new Object[]{value}, new Class<?>[]{String[].class},
                new String[]{"items"}));
    }

    // L3-R08
    @Test
    void explicitStrategyDefaultsToCompoundAndReceivesOnlyTheFirstInputWhenEmpty() {
        var strategy = new RecordingStrategy<>("converted");
        var shape = new ResultShape<>(String.class, strategy).setAlias("output");

        assertSame(strategy, shape.getStrategy());
        assertTrue(shape.isCompound());
        assertFalse(shape.isPrimitive());
        assertTrue(shape.getChildren().isEmpty());
        assertEquals("converted", shape.pack(new Object[]{7, 8},
                new Class<?>[]{int.class, long.class}, new String[]{"input", "unused"}));
        assertEquals(1, strategy.calls);
        assertArrayEquals(new Object[]{7}, strategy.data);
        assertArrayEquals(new Class<?>[]{int.class}, strategy.types);
        assertArrayEquals(new String[]{"input"}, strategy.aliases);
    }

    // L3-R09
    @Test
    void nullStrategyIsStoredUntilPackingRequiresIt() {
        // The explicit constructor currently accepts a null strategy.
        var shape = new ResultShape<>(String.class, (FillStrategy<String>) null);
        assertNull(shape.getStrategy());
        assertThrows(NullPointerException.class, () -> shape.pack(new Object[]{"v"},
                new Class<?>[]{String.class}, new String[]{"key"}));
    }

    // L3-R10
    @Test
    void aliasCanBeSetReplacedAndClearedFluently() {
        var shape = new ResultShape<>(String.class, true);

        assertNull(shape.getAlias());
        assertSame(shape, shape.setAlias("first"));
        assertEquals("first", shape.getAlias());
        assertSame(shape, shape.setAlias("second"));
        assertEquals("second", shape.getAlias());
        assertSame(shape, shape.setAlias(null));
        assertNull(shape.getAlias());
    }

    // L3-R11
    @Test
    void primitiveRejectsAllWaysOfAddingChildren() {
        var shape = new ResultShape<>(String.class, true);
        var other = new ResultShape<>(Object.class);

        assertThrows(UnsupportedOperationException.class, () -> shape.add());
        assertThrows(UnsupportedOperationException.class, () -> shape.add(Integer.class));
        assertThrows(UnsupportedOperationException.class, () -> shape.nest(other));
        assertThrows(UnsupportedOperationException.class, () ->
                shape.nest(Object.class, new FillStrategy.Assign<Object>(), String.class));
        assertFalse(other.isNested());
        assertFalse(shape.isNesting());
        assertEquals(List.of(String.class), shape.getCompositeTypes());
    }

    // L3-R12
    @Test
    void repeatedAddPreservesOrderAndCreatesDistinctPrimitiveChildren() {
        var root = new ResultShape<>(Object[].class);

        assertSame(root, root.add());
        assertTrue(root.getChildren().isEmpty());
        assertSame(root, root.add(String.class, int.class));
        assertSame(root, root.add(String.class));

        var children = root.getChildren();
        assertEquals(3, children.size());
        assertNotSame(children.get(0), children.get(2));
        for (var child : children) {
            assertTrue(child.isPrimitive());
            assertInstanceOf(FillStrategy.Assign.class, child.getStrategy());
            // add creates primitive children without registering parent links.
            assertFalse(child.isNested());
            assertFalse(root.isParent(child));
        }
        assertTrue(root.isCompound());
        assertFalse(root.isNesting());
        assertEquals(3, root.length());
        assertEquals(3, root.argLength());
        assertEquals(List.of(String.class, int.class, String.class), root.getTypes());
        assertEquals(root.getTypes(), root.getCompositeTypes());
        assertEquals("Object[]{String, int, String}", root.toString());
    }

    // L3-R13
    @Test
    void invalidFirstChildLeavesShapeEmpty() {
        var root = new ResultShape<>(Object[].class);

        assertThrows(IllegalArgumentException.class, () -> root.add(Object[].class));
        assertTrue(root.getChildren().isEmpty());
        assertTrue(root.isCompound());
        assertFalse(root.isNesting());
        assertEquals(1, root.argLength());
    }

    // L3-R14
    @Test
    void addRetainsChildrenInsertedBeforeAnInvalidArgument() {
        var root = new ResultShape<>(Object[].class);

        // add processes arguments in sequence without rolling back earlier additions.
        assertThrows(IllegalArgumentException.class, () ->
                root.add(String.class, int[].class, Double.class));
        assertEquals(List.of(String.class), root.getTypes());
        assertThrows(NullPointerException.class, () -> root.add((Class<?>) null));
        assertThrows(NullPointerException.class, () -> root.add((Class<?>[]) null));
        assertEquals(1, root.getChildren().size());
    }

    // L3-R15
    @Test
    void childrenAreAnUnmodifiableViewAndTypeListsAreSeparateSnapshots() {
        var root = new ResultShape<>(Object[].class).add(String.class);
        var children = root.getChildren();
        var immediate = root.getTypes();
        var expanded = root.getCompositeTypes();

        assertThrows(UnsupportedOperationException.class, children::clear);
        assertThrows(UnsupportedOperationException.class,
                () -> children.add(new ResultShape<>(Double.class)));
        root.add(Integer.class);

        // The child view is live, while both type lists are built on demand.
        assertEquals(2, children.size());
        assertEquals(List.of(String.class), immediate);
        assertEquals(List.of(String.class), expanded);
        assertEquals(List.of(String.class, Integer.class), root.getTypes());
        assertEquals(root.getTypes(), root.getCompositeTypes());
    }

    // L3-R17
    @Test
    void nestingAnEmptyCompoundChangesTheCategoryAndLaterAdditionsAreVisible() {
        var root = new ResultShape<>(Object[].class);
        var child = new ResultShape<>(String[].class);

        assertSame(root, root.nest(child));
        assertTrue(root.isNesting());
        assertFalse(root.isNested());
        assertTrue(child.isNested());
        assertFalse(child.isNesting());
        assertEquals(List.of(String[].class), root.getCompositeTypes());
        assertEquals(1, root.argLength());

        child.add(String.class, String.class);
        root.nest(new ResultShape<>(long.class, true));
        assertTrue(root.isNesting());
        assertEquals(2, root.length());
        assertEquals(3, root.argLength());
        assertEquals(List.of(String[].class, long.class), root.getTypes());
        assertEquals(List.of(String.class, String.class, long.class), root.getCompositeTypes());
        assertEquals("Object[]{String[]{String, String}, long}", root.toString());
    }

    // L3-R18
    @Test
    void sharedChildTracksOnlyItsImmediateParentsInAnUnmodifiableSet() {
        var top = new ResultShape<>(Object[].class);
        var left = new ResultShape<>(Object[].class);
        var right = new ResultShape<>(Object[].class);
        var shared = new ResultShape<>(String.class);

        top.nest(left).nest(right);
        left.nest(shared);
        var parents = shared.getParents();
        right.nest(shared);

        // The nonempty parent set is a live view.
        assertEquals(Set.of(left, right), parents);
        assertFalse(parents.contains(top));
        assertThrows(UnsupportedOperationException.class, () -> parents.remove(left));
        assertThrows(UnsupportedOperationException.class, () -> parents.add(top));
        assertEquals(Set.of(left, right), shared.getParents());
        assertTrue(left.isNested());
        assertTrue(left.isNesting());
        assertFalse(shared.isNesting());
        assertEquals(2, top.argLength());
    }

    // L3-R22
    @Test
    void nullShapeCannotBeNested() {
        var root = new ResultShape<>(Object[].class);

        assertThrows(NullPointerException.class, () -> root.nest((ResultShape<?>) null));
        assertTrue(root.getChildren().isEmpty());
        assertFalse(root.isNesting());
    }

    // L3-R23
    @Test
    void packFlatArrayPreservesOrderAndNullsAndIgnoresSurplusInputs() {
        var root = new ResultShape<>(Object[].class).add(String.class, Integer.class, String.class);

        Object[] result = root.pack(new Object[]{"Ada", 25, null, "extra"},
                new Class<?>[]{String.class, Integer.class, String.class, String.class},
                new String[]{"name", "age", "surname", "unused"});

        assertEquals(Object[].class, result.getClass());
        assertArrayEquals(new Object[]{"Ada", 25, null}, result);
    }

    // L3-R24
    @Test
    void packRecursivelyConsumesEachSubtreeBeforeTheNextSibling() {
        var inner = new ResultShape<>(String[].class).add(String.class, String.class);
        var middle = new ResultShape<>(Object[].class).add(int.class).nest(inner).add(Double.class);
        var root = new ResultShape<>(Object[].class).add(Boolean.class).nest(middle).add(Long.class);

        assertEquals(3, root.length());
        assertEquals(6, root.argLength());
        assertEquals(3, middle.length());
        assertEquals(4, middle.argLength());
        assertEquals(List.of(Boolean.class, Object[].class, Long.class), root.getTypes());
        assertEquals(List.of(Boolean.class, int.class, String.class, String.class,
                Double.class, Long.class), root.getCompositeTypes());
        assertEquals("Object[]{Boolean, Object[]{int, String[]{String, String}, Double}, Long}",
                root.toString());

        Object[] result = root.pack(new Object[]{true, 5, "a", "b", 2.5, 9L},
                new Class<?>[]{Boolean.class, int.class, String.class, String.class,
                        Double.class, Long.class},
                new String[]{"flag", "count", "first", "second", "rate", "id"});

        assertEquals(3, result.length);
        assertEquals(Boolean.TRUE, result[0]);
        Object[] packedMiddle = assertInstanceOf(Object[].class, result[1]);
        assertEquals(3, packedMiddle.length);
        assertEquals(5, packedMiddle[0]);
        assertArrayEquals(new String[]{"a", "b"}, assertInstanceOf(String[].class, packedMiddle[1]));
        assertEquals(2.5, packedMiddle[2]);
        assertEquals(9L, result[2]);
    }

    // L3-R26
    @Test
    void tooFewValuesForNestedShapeFailsBeforeAnyStrategyRuns() {
        var innerStrategy = new RecordingStrategy<>("inner");
        var outerStrategy = new RecordingStrategy<>("outer");
        var inner = new ResultShape<>(String.class, innerStrategy).add(String.class, int.class);
        var outer = new ResultShape<>(String.class, outerStrategy).nest(inner).add(Double.class);

        assertEquals(2, outer.length());
        assertEquals(3, outer.argLength());
        assertThrows(IndexOutOfBoundsException.class, () -> outer.pack(
                new Object[]{"a", 3}, new Class<?>[]{String.class, int.class},
                new String[]{"label", "count"}));
        assertEquals(0, innerStrategy.calls);
        assertEquals(0, outerStrategy.calls);
    }

    // L3-R27
    @Test
    void leafRequiresAValueAndCorrespondingTypeAndAliasSlots() {
        var strategy = new RecordingStrategy<>("ok");
        var leaf = new ResultShape<>(String.class, strategy, true);

        assertThrows(IndexOutOfBoundsException.class, () ->
                leaf.pack(new Object[0], new Class<?>[0], new String[0]));
        assertThrows(IndexOutOfBoundsException.class, () ->
                leaf.pack(new Object[]{"v"}, new Class<?>[0], new String[]{"key"}));
        assertThrows(IndexOutOfBoundsException.class, () ->
                leaf.pack(new Object[]{"v"}, new Class<?>[]{String.class}, new String[0]));
        assertEquals(0, strategy.calls);
    }

    // L3-R28
    @Test
    void compoundRejectsIncompleteParallelArrays() {
        var shape = new ResultShape<>(Object[].class).add(String.class, Integer.class);
        Object[] values = {"a", 3};

        assertThrows(IndexOutOfBoundsException.class, () ->
                shape.pack(values, new Class<?>[]{String.class}, new String[]{"a", "b"}));
        assertThrows(IndexOutOfBoundsException.class, () ->
                shape.pack(values, new Class<?>[]{String.class, Integer.class}, new String[]{"a"}));
    }

    // L3-R29
    @Test
    void packingPropagatesChildStrategyFailureWithoutFillingParent() {
        var failure = new IllegalStateException("child fill failed");
        FillStrategy<String> failing = (values, types, aliases) -> {
            throw failure;
        };
        var strategy = new RecordingStrategy<>("unused");
        var root = new ResultShape<>(String.class, strategy)
                .nest(new ResultShape<>(String.class, failing, true));

        IllegalStateException thrown = assertThrows(IllegalStateException.class, () ->
                root.pack(new Object[]{"x"}, new Class<?>[]{String.class}, new String[]{"name"}));

        assertSame(failure, thrown);
        assertEquals(0, strategy.calls);
    }
}
