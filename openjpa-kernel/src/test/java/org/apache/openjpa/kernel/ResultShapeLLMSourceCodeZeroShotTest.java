package org.apache.openjpa.kernel;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// ISW2 L2 (source code). IDs refer to the original LLM generation.
class ResultShapeLLMSourceCodeZeroShotTest {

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
            this.data = data;
            this.types = types;
            this.aliases = aliases;
            return result;
        }

        private void assertSingleCall(Object[] expectedData, Class<?>[] expectedTypes,
                                      String[] expectedAliases) {
            assertEquals(1, calls);
            assertArrayEquals(expectedData, data);
            assertArrayEquals(expectedTypes, types);
            assertArrayEquals(expectedAliases, aliases);
        }
    }

    // L2-R01
    @Test
    void defaultConstructorCreatesAnEmptyCompoundWithAssignmentStrategy() {
        ResultShape<String> shape = new ResultShape<>(String.class);

        assertSame(String.class, shape.getType());
        assertInstanceOf(FillStrategy.Assign.class, shape.getStrategy());
        assertTrue(shape.isCompound());
        assertFalse(shape.isPrimitive());
        assertFalse(shape.isNested());
        assertFalse(shape.isNesting());
        assertTrue(shape.getChildren().isEmpty());
        assertTrue(shape.getParents().isEmpty());
        assertEquals(1, shape.length());
        assertEquals(1, shape.argLength());
        assertEquals(List.of(String.class), shape.getTypes());
        assertEquals(List.of(String.class), shape.getCompositeTypes());
        assertEquals("String", shape.toString());

        String value = new String("first");
        assertSame(value, shape.pack(new Object[] {value, "extra"},
                new Class<?>[] {String.class, String.class}, new String[] {"one", "two"}));
    }

    // L2-R02
    @Test
    void primitiveFlagIsIndependentOfWhetherTheJavaTypeIsPrimitive() {
        ResultShape<Integer> compound = new ResultShape<>(int.class, false);
        ResultShape<Integer> primitive = new ResultShape<>(Integer.class, true);

        assertSame(int.class, compound.getType());
        assertTrue(compound.isCompound());
        assertFalse(compound.isPrimitive());
        assertInstanceOf(FillStrategy.Assign.class, compound.getStrategy());
        assertEquals("int", compound.toString());
        assertSame(compound, compound.add(String.class));

        assertSame(Integer.class, primitive.getType());
        assertTrue(primitive.isPrimitive());
        assertFalse(primitive.isCompound());
        assertFalse(primitive.isNesting());
        assertFalse(primitive.isNested());
        assertInstanceOf(FillStrategy.Assign.class, primitive.getStrategy());
        assertTrue(primitive.getParents().isEmpty());
        assertEquals(1, primitive.length());
        assertEquals(1, primitive.argLength());
        assertEquals(List.of(Integer.class), primitive.getCompositeTypes());
        assertEquals("Integer", primitive.toString());
        assertEquals(Integer.valueOf(42), primitive.pack(new Object[] {42},
                new Class<?>[] {int.class}, new String[] {"number"}));
    }

    // L2-R03
    @Test
    void defaultArrayStrategyBuildsAnArrayInChildOrder() {
        ResultShape<String[]> shape = new ResultShape<>(String[].class);
        assertSame(String[].class, shape.getType());
        assertInstanceOf(FillStrategy.Array.class, shape.getStrategy());
        assertTrue(shape.isCompound());
        assertEquals("String[]", shape.toString());

        shape.add(String.class, String.class);
        String[] result = shape.pack(new Object[] {"a", "b", "ignored"},
                new Class<?>[] {String.class, String.class, String.class},
                new String[] {"first", "second", "extra"});

        assertArrayEquals(new String[] {"a", "b"}, result);
        assertEquals("String[]{String, String}", shape.toString());
    }

    // L2-R04
    @Test
    void automaticStrategyRejectsPrimitiveArrayShapes() {
        assertThrows(IllegalArgumentException.class, () -> new ResultShape<>(Object[].class, true));
        assertThrows(IllegalArgumentException.class, () -> new ResultShape<>(String[][].class, true));
        ResultShape<Object[]> allowed = new ResultShape<>(Object[].class, false);
        assertTrue(allowed.isCompound());
        assertInstanceOf(FillStrategy.Array.class, allowed.getStrategy());
    }

    // L2-R05
    @Test
    void explicitStrategiesAreRetainedByBothOverloads() {
        RecordingStrategy<String> strategy = new RecordingStrategy<>("result");
        ResultShape<String> implicitCompound = new ResultShape<>(String.class, strategy);
        ResultShape<String> explicitCompound = new ResultShape<>(String.class, strategy, false);
        ResultShape<String> primitive = new ResultShape<>(String.class, strategy, true);

        assertSame(strategy, implicitCompound.getStrategy());
        assertSame(strategy, explicitCompound.getStrategy());
        assertSame(strategy, primitive.getStrategy());
        assertTrue(implicitCompound.isCompound());
        assertTrue(explicitCompound.isCompound());
        assertTrue(primitive.isPrimitive());
        assertSame(String.class, primitive.getType());
        assertTrue(implicitCompound.getChildren().isEmpty());
        assertTrue(explicitCompound.getChildren().isEmpty());
    }

    // L2-R06
    @Test
    void explicitStrategyPermitsPrimitiveArrayShape() {
        // Only the automatic strategy overload checks the array restriction.
        String[] expected = {"converted"};
        RecordingStrategy<String[]> strategy = new RecordingStrategy<>(expected);
        ResultShape<String[]> shape = new ResultShape<>(String[].class, strategy, true);

        assertTrue(shape.isPrimitive());
        assertSame(strategy, shape.getStrategy());
        assertEquals(List.of(String[].class), shape.getCompositeTypes());
        assertSame(expected, shape.pack(new Object[] {"input"},
                new Class<?>[] {String.class}, new String[] {"item"}));
        strategy.assertSingleCall(new Object[] {"input"}, new Class<?>[] {String.class},
                new String[] {"item"});
    }

    // L2-R07
    @Test
    void everyConstructorRejectsANullType() {
        FillStrategy<String> strategy = new FillStrategy.Assign<>();
        assertThrows(NullPointerException.class, () -> new ResultShape<String>(null));
        assertThrows(NullPointerException.class, () -> new ResultShape<String>(null, true));
        assertThrows(NullPointerException.class, () -> new ResultShape<String>(null, strategy));
        assertThrows(NullPointerException.class, () -> new ResultShape<String>(null, strategy, false));
    }

    // L2-R08
    @Test
    void nullStrategyFailsOnlyWhenFillIsInvoked() {
        // The explicit constructor stores a null strategy without validation.
        ResultShape<String> shape = new ResultShape<>(String.class, null);
        assertNull(shape.getStrategy());
        assertThrows(NullPointerException.class, () -> shape.pack(new Object[] {"x"},
                new Class<?>[] {String.class}, new String[] {"a"}));
    }

    // L2-R09
    @Test
    void aliasCanBeSetReplacedAndClearedOnTheSameShape() {
        ResultShape<String> shape = new ResultShape<>(String.class, true);
        assertNull(shape.getAlias());
        assertSame(shape, shape.setAlias("first"));
        assertEquals("first", shape.getAlias());
        assertSame(shape, shape.setAlias("second"));
        assertEquals("second", shape.getAlias());
        assertSame(shape, shape.setAlias(null));
        assertNull(shape.getAlias());
        assertTrue(shape.isPrimitive());
    }

    // L2-R10
    @Test
    void primitiveRejectsAllChildMutationsEvenWithNoArguments() {
        ResultShape<String> shape = new ResultShape<>(String.class, true);
        ResultShape<Integer> other = new ResultShape<>(Integer.class);

        assertThrows(UnsupportedOperationException.class, () -> shape.add());
        assertThrows(UnsupportedOperationException.class, () -> shape.add(int.class));
        assertThrows(UnsupportedOperationException.class, () -> shape.nest(other));
        assertThrows(UnsupportedOperationException.class,
                () -> shape.nest(Integer.class, new FillStrategy.Assign<Integer>(), int.class));
        assertFalse(other.isNested());
        assertFalse(shape.isNesting());
        assertEquals(1, shape.argLength());
    }

    // L2-R11
    @Test
    void primitiveAccessorsThatDirectlyUseTheMissingChildListThrow() {
        // Characterize the null children field used for primitives in this implementation.
        ResultShape<Integer> shape = new ResultShape<>(int.class, true);
        assertThrows(NullPointerException.class, shape::getTypes);
        assertThrows(NullPointerException.class, shape::getChildren);
        assertEquals(List.of(int.class), shape.getCompositeTypes());
    }

    // L2-R12
    @Test
    void addAppendsDistinctPrimitiveChildrenAndRetainsDuplicateTypes() {
        ResultShape<Object> shape = new ResultShape<>(Object.class);
        assertSame(shape, shape.add());
        assertTrue(shape.getChildren().isEmpty());
        assertSame(shape, shape.add(String.class, int.class));
        assertSame(shape, shape.add(String.class));

        List<Class<?>> expected = List.of(String.class, int.class, String.class);
        assertEquals(expected, shape.getTypes());
        assertEquals(expected, shape.getCompositeTypes());
        assertEquals(3, shape.length());
        assertEquals(3, shape.argLength());
        assertFalse(shape.isNesting());
        assertEquals("Object{String, int, String}", shape.toString());
        List<ResultShape<?>> children = shape.getChildren();
        assertEquals(3, children.size());
        assertNotSame(children.get(0), children.get(2));
        for (int i = 0; i < children.size(); i++) {
            ResultShape<?> child = children.get(i);
            assertSame(expected.get(i), child.getType());
            assertTrue(child.isPrimitive());
            assertInstanceOf(FillStrategy.Assign.class, child.getStrategy());
            // add creates children directly and does not register parent links.
            assertFalse(child.isNested());
            assertTrue(child.getParents().isEmpty());
            assertFalse(shape.isParent(child));
        }
    }

    // L2-R13
    @Test
    void addRetainsEarlierArgumentsWhenALaterTypeIsInvalid() {
        ResultShape<Object> shape = new ResultShape<>(Object.class);
        assertThrows(IllegalArgumentException.class,
                () -> shape.add(String.class, Object[].class, int.class));
        // Each valid child is appended before the next type is checked.
        assertEquals(List.of(String.class), shape.getTypes());
        assertThrows(NullPointerException.class, () -> shape.add((Class<?>) null));
        assertThrows(NullPointerException.class, () -> shape.add((Class<?>[]) null));
        assertEquals(1, shape.getChildren().size());
    }

    // L2-R16
    @Test
    void nestingNullFailsWithoutChangingTheReceiver() {
        ResultShape<Object> parent = new ResultShape<>(Object.class);
        assertThrows(NullPointerException.class, () -> parent.nest((ResultShape<?>) null));
        assertTrue(parent.getChildren().isEmpty());
        assertFalse(parent.isNesting());
    }

    // L2-R17
    @Test
    void nestedCompoundsRecomputeDirectAndFlattenedViewsAfterMutation() {
        ResultShape<Object> root = new ResultShape<>(Object.class).add(String.class);
        ResultShape<Number> middle = new ResultShape<>(Number.class);
        ResultShape<Object[]> branch = new ResultShape<>(Object[].class);
        root.nest(middle).add(double.class);

        assertTrue(root.isNesting());
        assertTrue(middle.isNested());
        assertFalse(middle.isNesting());
        assertEquals(3, root.length());
        assertEquals(3, root.argLength());
        assertEquals(List.of(String.class, Number.class, double.class), root.getCompositeTypes());
        assertEquals("Object{String, Number, double}", root.toString());

        middle.add(int.class).nest(branch);
        branch.add(long.class, Float.class);
        assertTrue(middle.isNesting());
        assertTrue(branch.isNested());
        assertFalse(branch.isNesting());
        assertEquals(List.of(String.class, Number.class, double.class), root.getTypes());
        assertEquals(List.of(int.class, Object[].class), middle.getTypes());
        assertEquals(List.of(String.class, int.class, long.class, Float.class, double.class),
                root.getCompositeTypes());
        assertEquals(3, root.length());
        assertEquals(5, root.argLength());
        assertEquals(2, middle.length());
        assertEquals(3, middle.argLength());
        assertEquals("Object{String, Number{int, Object[]{long, Float}}, double}", root.toString());
    }

    // L2-R18
    @Test
    void typeListsAreIndependentSnapshots() {
        ResultShape<Object> shape = new ResultShape<>(Object.class).add(int.class);
        List<Class<?>> direct = shape.getTypes();
        List<Class<?>> flattened = shape.getCompositeTypes();
        shape.add(String.class);

        // Both accessors allocate fresh, mutable lists.
        assertEquals(List.of(int.class), direct);
        assertEquals(List.of(int.class), flattened);
        direct.clear();
        flattened.add(long.class);
        assertEquals(List.of(int.class, String.class), shape.getTypes());
        assertEquals(List.of(int.class, String.class), shape.getCompositeTypes());
    }

    // L2-R19
    @Test
    void childAndParentCollectionsExposeReadOnlyViewsOfSharedShapes() {
        ResultShape<Object> first = new ResultShape<>(Object.class);
        ResultShape<Object> second = new ResultShape<>(Object.class);
        ResultShape<String> shared = new ResultShape<>(String.class);
        List<ResultShape<?>> children = first.getChildren();
        assertThrows(UnsupportedOperationException.class, () -> children.add(shared));
        assertThrows(UnsupportedOperationException.class, () -> shared.getParents().add(first));

        first.nest(shared);
        Set<ResultShape<?>> parents = shared.getParents();
        second.nest(shared);
        // Existing views over allocated collections reflect subsequent changes.
        assertEquals(List.of(shared), children);
        assertEquals(Set.of(first, second), parents);
        assertThrows(UnsupportedOperationException.class, children::clear);
        assertThrows(UnsupportedOperationException.class, () -> parents.remove(first));
        assertTrue(first.isNesting());
        assertTrue(second.isNesting());
        assertSame(shared, second.getChildren().get(0));
        assertEquals(2, shared.getParents().size());
    }

    // L2-R20
    @Test
    void repeatedNestingCountsEachOccurrenceButRegistersOneParent() {
        ResultShape<Object> root = new ResultShape<>(Object.class);
        ResultShape<String> child = new ResultShape<>(String.class).add(int.class, long.class);
        // Children are stored in a list and parents in a set.
        root.nest(child).nest(child);
        assertEquals(List.of(child, child), root.getChildren());
        assertEquals(Set.of(root), child.getParents());
        assertEquals(2, root.length());
        assertEquals(4, root.argLength());
        assertEquals(List.of(int.class, long.class, int.class, long.class), root.getCompositeTypes());
    }

    // L2-R23
    @Test
    void emptyCompoundPassesOnlyFirstInputTripleToItsStrategy() {
        RecordingStrategy<String> strategy = new RecordingStrategy<>("filled");
        ResultShape<String> shape = new ResultShape<>(String.class, strategy).setAlias("shape");
        Object[] values = {17, 18};
        Class<?>[] types = {int.class, long.class};
        String[] aliases = {"input", "ignored"};

        assertEquals("filled", shape.pack(values, types, aliases));
        strategy.assertSingleCall(new Object[] {17}, new Class<?>[] {int.class},
                new String[] {"input"});
        assertNotSame(values, strategy.data);
        assertNotSame(types, strategy.types);
        assertNotSame(aliases, strategy.aliases);
    }

    // L2-R24
    @Test
    void primitiveForwardsNullElementsAndAllowsNullStrategyResult() {
        RecordingStrategy<String> strategy = new RecordingStrategy<>(null);
        ResultShape<String> shape = new ResultShape<>(String.class, strategy, true);
        assertNull(shape.pack(new Object[] {null}, new Class<?>[] {null}, new String[] {null}));
        strategy.assertSingleCall(new Object[] {null}, new Class<?>[] {null}, new String[] {null});
    }

    // L2-R26
    @Test
    void repeatedChildReceivesSeparateSlicesOnEveryOccurrence() {
        List<String> received = new ArrayList<>();
        FillStrategy<String> strategy = (values, types, aliases) -> {
            String item = aliases[0] + "=" + values[0];
            received.add(item);
            return item;
        };
        ResultShape<String> child = new ResultShape<>(String.class, strategy, true);
        ResultShape<String[]> root = new ResultShape<>(String[].class);
        root.nest(child).nest(child);
        String[] packed = root.pack(new Object[] {"A", "B"},
                new Class<?>[] {String.class, String.class}, new String[] {"x", "y"});
        assertEquals(List.of("x=A", "y=B"), received);
        assertArrayEquals(new String[] {"x=A", "y=B"}, packed);
    }

    // L2-R27
    @Test
    void tooFewValuesAreRejectedBeforeAnyStrategyCanRun() {
        RecordingStrategy<String> first = new RecordingStrategy<>("unused");
        RecordingStrategy<Object> outer = new RecordingStrategy<>(new Object());
        ResultShape<Object> root = new ResultShape<>(Object.class, outer);
        root.nest(new ResultShape<>(String.class, first, true));
        root.nest(new ResultShape<>(Number.class).add(int.class, long.class));

        assertEquals(2, root.length());
        assertEquals(3, root.argLength());
        assertThrows(IndexOutOfBoundsException.class, () -> root.pack(new Object[] {"a", 1},
                new Class<?>[] {String.class, int.class}, new String[] {"x", "y"}));
        assertEquals(0, outer.calls);
        assertEquals(0, first.calls);
    }

    // L2-R28
    @Test
    void evenAnEmptyCompoundRequiresOneValue() {
        ResultShape<String> shape = new ResultShape<>(String.class);
        assertThrows(IndexOutOfBoundsException.class,
                () -> shape.pack(new Object[0], new Class<?>[0], new String[0]));
    }

    // L2-R29
    @Test
    void missingParallelArraysOrEntriesFailBeforeLeafFill() {
        RecordingStrategy<Object> strategy = new RecordingStrategy<>(new Object());
        ResultShape<Object> leaf = new ResultShape<>(Object.class, strategy, true);
        Object[] values = {"a"};
        Class<?>[] types = {String.class};
        String[] aliases = {"input"};

        // Leaf packing indexes all three arrays directly.
        assertThrows(NullPointerException.class, () -> leaf.pack(null, types, aliases));
        assertThrows(NullPointerException.class, () -> leaf.pack(values, null, aliases));
        assertThrows(NullPointerException.class, () -> leaf.pack(values, types, null));
        assertThrows(IndexOutOfBoundsException.class, () -> leaf.pack(values, new Class<?>[0], aliases));
        assertThrows(IndexOutOfBoundsException.class, () -> leaf.pack(values, types, new String[0]));
        assertEquals(0, strategy.calls);
    }

    // L2-R30
    @Test
    void compoundRejectsIncompleteMetadataWhenSlicingAChild() {
        RecordingStrategy<Object> strategy = new RecordingStrategy<>(new Object());
        ResultShape<Object> root = new ResultShape<>(Object.class, strategy).add(String.class, int.class);
        Object[] values = {"a", 1};
        // The second slice extends beyond the supplied metadata array.
        assertThrows(IndexOutOfBoundsException.class, () -> root.pack(values,
                new Class<?>[] {String.class}, new String[] {"x", "y"}));
        assertThrows(IndexOutOfBoundsException.class, () -> root.pack(values,
                new Class<?>[] {String.class, int.class}, new String[] {"x"}));
        assertEquals(0, strategy.calls);
    }

    // L2-R31
    @Test
    void childStrategyFailurePropagatesWithoutFillingLaterChildrenOrParent() {
        IllegalStateException failure = new IllegalStateException("child failed");
        FillStrategy<String> failing = (values, types, aliases) -> {
            throw failure;
        };
        RecordingStrategy<String> later = new RecordingStrategy<>("unused");
        RecordingStrategy<Object> outer = new RecordingStrategy<>(new Object());
        ResultShape<Object> root = new ResultShape<>(Object.class, outer);
        root.nest(new ResultShape<>(String.class, failing, true));
        root.nest(new ResultShape<>(String.class, later, true));

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> root.pack(new Object[] {"one", "two"},
                        new Class<?>[] {String.class, String.class}, new String[] {"a", "b"}));
        assertSame(failure, thrown);
        assertEquals(0, later.calls);
        assertEquals(0, outer.calls);
    }
}
