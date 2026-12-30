package org.apache.openjpa.kernel;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// ISW2 L4 (guided prompting). IDs refer to the original LLM generation.
// Tests tagged llm-diagnostic reproduce known issues on OpenJPA 4.2.0.
class ResultShapeLLMGuidedToTTest {

    private record Row(Object[] values, Class<?>[] types, String[] aliases) {
    }

    private static ResultShape<Row> rowShape() {
        return new ResultShape<>(Row.class, Row::new);
    }

    @Nested
    class Specification {
        // L4-R01
        @Test
        void defaultConstructorCreatesAnEmptyCompoundWithAssignmentStrategy() {
            ResultShape<String> shape = new ResultShape<>(String.class);

            assertSame(String.class, shape.getType());
            assertInstanceOf(FillStrategy.Assign.class, shape.getStrategy());
            assertTrue(shape.isCompound());
            assertFalse(shape.isPrimitive());
            assertFalse(shape.isNesting());
            assertFalse(shape.isNested());
            assertTrue(shape.getParents().isEmpty());
            assertTrue(shape.getChildren().isEmpty());
            assertEquals(List.of(String.class), shape.getTypes());
            assertEquals(List.of(String.class), shape.getCompositeTypes());
            assertEquals(1, shape.length());
            assertEquals(1, shape.argLength());
        }

        // L4-R02
        @Test
        void primitiveCategoryIsIndependentOfWhetherTheJavaClassIsPrimitive() {
            ResultShape<String> leaf = new ResultShape<>(String.class, true);
            ResultShape<Integer> compound = new ResultShape<>(int.class, false);

            assertTrue(leaf.isPrimitive());
            assertFalse(leaf.isCompound());
            assertFalse(leaf.isNesting());
            assertFalse(leaf.isNested());
            assertInstanceOf(FillStrategy.Assign.class, leaf.getStrategy());
            assertEquals(1, leaf.argLength());
            assertEquals(1, leaf.length());
            assertEquals(List.of(String.class), leaf.getCompositeTypes());
            assertTrue(compound.isCompound());
            assertFalse(compound.isPrimitive());
            assertSame(int.class, compound.getType());
        }

        // L4-R05
        @Test
        void arrayDefaultsToArrayStrategyAndPacksValuesInOrder() {
            ResultShape<String[]> shape = new ResultShape<>(String[].class);
            assertTrue(shape.isCompound());
            assertInstanceOf(FillStrategy.Array.class, shape.getStrategy());
            shape.add(String.class, String.class);

            String[] result = shape.pack(new Object[]{"east", "west"},
                    new Class<?>[]{String.class, String.class}, new String[]{"a", "b"});

            assertArrayEquals(new String[]{"east", "west"}, result);
        }

        // L4-R06
        @Test
        void primitiveArrayShapeIsRejectedByDefaultStrategyConstructor() {
            assertThrows(IllegalArgumentException.class, () -> new ResultShape<>(String[].class, true));
            assertThrows(IllegalArgumentException.class, () -> new ResultShape<>(int[].class, true));
        }

        // L4-R07
        @Test
        void explicitStrategyConstructorDefaultsToCompound() {
            FillStrategy<Row> strategy = Row::new;
            ResultShape<Row> shape = new ResultShape<>(Row.class, strategy);
            assertSame(Row.class, shape.getType());
            assertSame(strategy, shape.getStrategy());
            assertTrue(shape.isCompound());
            assertFalse(shape.isNesting());
            assertTrue(shape.getChildren().isEmpty());
        }

        // L4-R08
        @Test
        void fullConstructorRetainsStrategyAndCategory() {
            FillStrategy<String> strategy = new FillStrategy.Assign<>();
            ResultShape<String> leaf = new ResultShape<>(String.class, strategy, true);
            ResultShape<String> compound = new ResultShape<>(String.class, strategy, false);
            assertSame(strategy, leaf.getStrategy());
            assertSame(strategy, compound.getStrategy());
            assertTrue(leaf.isPrimitive());
            assertTrue(compound.isCompound());
        }

        // L4-R09
        @Test
        void primitiveCannotBeExtendedByAnyCompositionOperation() {
            ResultShape<String> leaf = new ResultShape<>(String.class, true);
            ResultShape<Row> child = rowShape();
            assertThrows(UnsupportedOperationException.class, () -> leaf.add(int.class));
            assertThrows(UnsupportedOperationException.class, () -> leaf.nest(child));
            assertThrows(UnsupportedOperationException.class,
                    () -> leaf.nest(Row.class, new FillStrategy.Assign<Row>(), int.class));
            assertFalse(child.isNested());
            assertTrue(leaf.isPrimitive());
            assertEquals(1, leaf.argLength());
        }

        // L4-R10
        @Test
        void addCreatesOrderedPrimitiveChildrenAndPreservesDuplicates() {
            ResultShape<Row> shape = rowShape();
            shape.add();
            assertTrue(shape.getChildren().isEmpty());
            shape.add(int.class, String.class);
            shape.add(int.class);

            List<Class<?>> expected = List.of(int.class, String.class, int.class);
            assertEquals(expected, shape.getTypes());
            assertEquals(expected, shape.getCompositeTypes());
            assertEquals(3, shape.length());
            assertEquals(3, shape.argLength());
            assertFalse(shape.isNesting());
            assertEquals(3, shape.getChildren().size());
            for (int i = 0; i < expected.size(); i++) {
                ResultShape<?> child = shape.getChildren().get(i);
                assertTrue(child.isPrimitive());
                assertSame(expected.get(i), child.getType());
            }
        }

        // L4-R12
        @Tag("llm-diagnostic")
        @Test
        void classBasedNestCreatesAndReturnsACompoundChildWithTheSpecifiedArguments() {
            ResultShape<Row> parent = rowShape();
            FillStrategy<Row> strategy = Row::new;
            ResultShape<Row> child = parent.nest(Row.class, strategy, String.class, long.class);

            assertEquals(List.of(child), parent.getChildren());
            assertEquals(Set.of(parent), child.getParents());
            assertSame(Row.class, child.getType());
            assertSame(strategy, child.getStrategy());
            assertTrue(child.isCompound());
            assertEquals(List.of(String.class, long.class), child.getTypes());
            assertTrue(parent.isNesting());
            assertEquals(1, parent.length());
            assertEquals(2, parent.argLength());
        }

        // L4-R13
        @Tag("llm-diagnostic")
        @Test
        void classBasedNestAlsoAcceptsNoArgumentClasses() {
            ResultShape<Row> parent = rowShape();
            ResultShape<String> child = parent.nest(String.class, new FillStrategy.Assign<String>());
            assertTrue(child.isCompound());
            assertTrue(child.getChildren().isEmpty());
            assertEquals(List.of(child), parent.getChildren());
            assertEquals(List.of(String.class), parent.getCompositeTypes());
        }

        // L4-R14
        @Test
        void nestingDependsOnChildCategoryEvenWhenTheCompoundChildIsEmpty() {
            ResultShape<Row> parent = rowShape();
            ResultShape<String> leaf = new ResultShape<>(String.class, true);
            ResultShape<Integer> empty = new ResultShape<>(Integer.class);

            assertSame(parent, parent.nest(leaf));
            assertFalse(parent.isNesting());
            assertTrue(leaf.isNested());
            assertSame(parent, parent.nest(empty));
            assertTrue(parent.isNesting());
            parent.nest(new ResultShape<>(long.class, true));
            assertTrue(parent.isNesting());
            assertFalse(parent.isNested());
            assertFalse(empty.isNesting());
            assertTrue(empty.isNested());
            assertEquals(List.of(String.class, Integer.class, long.class), parent.getCompositeTypes());
            assertEquals(3, parent.argLength());
        }

        // L4-R15
        @Test
        void directAndFlattenedTypesAndLengthsReflectChangesAtArbitraryDepth() {
            ResultShape<Row> root = rowShape().add(String.class);
            ResultShape<Object[]> middle = new ResultShape<>(Object[].class);
            ResultShape<Row> inner = rowShape().add(int.class, double.class);
            root.nest(middle).add(boolean.class);
            middle.add(long.class).nest(inner);

            assertEquals(List.of(String.class, Object[].class, boolean.class), root.getTypes());
            assertEquals(List.of(long.class, Row.class), middle.getTypes());
            assertEquals(List.of(String.class, long.class, int.class, double.class, boolean.class),
                    root.getCompositeTypes());
            assertEquals(3, root.length());
            assertEquals(5, root.argLength());
            assertEquals(2, middle.length());
            assertEquals(3, middle.argLength());
            inner.add(float.class);
            assertEquals(3, root.length());
            assertEquals(6, root.argLength());
            assertEquals(List.of(String.class, long.class, int.class, double.class, float.class, boolean.class),
                    root.getCompositeTypes());
        }

        // L4-R16
        @Test
        void sharedShapeReportsOnlyImmediateParents() {
            ResultShape<Row> root = rowShape();
            ResultShape<Row> left = rowShape();
            ResultShape<Row> right = rowShape();
            ResultShape<Row> shared = rowShape().add(int.class, String.class);
            root.nest(left).nest(right);
            left.nest(shared);
            right.nest(shared);
            assertEquals(Set.of(left, right), shared.getParents());
            assertTrue(shared.isNested());
            assertEquals(Set.of(root), left.getParents());
            assertEquals(4, root.argLength());
        }

        // L4-R17
        @Tag("llm-diagnostic")
        @Test
        void isParentRecognizesTheGivenParentAndGrandparentOfTheReceiver() {
            ResultShape<Row> root = rowShape();
            ResultShape<Row> middle = rowShape();
            ResultShape<Row> child = rowShape();
            root.nest(middle);
            middle.nest(child);
            assertTrue(child.isParent(middle));
            assertTrue(child.isParent(root));
            assertFalse(root.isParent(child));
            assertFalse(child.isParent(rowShape()));
            assertFalse(child.isParent(child));
        }

        // L4-R19
        @Test
        void directAndIndirectCyclesAreRejectedWithoutChangingTheTree() {
            ResultShape<Row> root = rowShape();
            ResultShape<Row> middle = rowShape();
            ResultShape<Row> bottom = rowShape();
            root.nest(middle);
            middle.nest(bottom);
            assertThrows(IllegalArgumentException.class, () -> middle.nest(root));
            assertThrows(IllegalArgumentException.class, () -> bottom.nest(root));
            assertTrue(root.getParents().isEmpty());
            assertEquals(List.of(bottom), middle.getChildren());
            assertTrue(bottom.getChildren().isEmpty());
        }

        // L4-R20
        @Test
        void assignmentPreservesIdentityAndAcceptsNull() {
            ResultShape<Object> shape = new ResultShape<>(Object.class, true);
            Object value = new Object();
            Class<?>[] types = {Object.class};
            String[] aliases = {null};
            assertSame(value, shape.pack(new Object[]{value}, types, aliases));
            assertNull(shape.pack(new Object[]{null}, types, aliases));
        }

        // L4-R21
        @Test
        void emptyCompoundPassesOneValueWithItsSuppliedTypeAndAlias() {
            Row result = rowShape().pack(new Object[]{42, "unused"},
                    new Class<?>[]{int.class, String.class}, new String[]{"count", "unused"});
            assertArrayEquals(new Object[]{42}, result.values());
            assertArrayEquals(new Class<?>[]{int.class}, result.types());
            assertArrayEquals(new String[]{"count"}, result.aliases());
        }

        // L4-R22
        @Test
        void packConsumesEachSubtreeInOrderAndPassesItsResultAsOneArgument() {
            ResultShape<Row> root = rowShape().add(String.class);
            ResultShape<Row> child = rowShape().add(int.class, long.class);
            root.nest(child).add(boolean.class);

            Row result = root.pack(new Object[]{"title", 7, 9L, false, "extra"},
                    new Class<?>[]{String.class, int.class, long.class, boolean.class, String.class},
                    new String[]{"title", "x", "y", "active", "extra"});

            assertEquals(3, result.values().length);
            assertEquals("title", result.values()[0]);
            Row nested = assertInstanceOf(Row.class, result.values()[1]);
            assertArrayEquals(new Object[]{7, 9L}, nested.values());
            assertArrayEquals(new Class<?>[]{int.class, long.class}, nested.types());
            assertEquals(Boolean.FALSE, result.values()[2]);
            assertArrayEquals(new Class<?>[]{String.class, Row.class, boolean.class}, result.types());
        }

        // L4-R23
        @Tag("llm-diagnostic")
        @Test
        void packKeepsEachAliasAlignedWithItsOwnValue() {
            ResultShape<Row> root = rowShape();
            root.nest(new ResultShape<>(String.class, true).setAlias("name"));
            root.nest(new ResultShape<>(int.class, true).setAlias("quantity"));
            Row result = root.pack(new Object[]{"tea", 3}, new Class<?>[]{String.class, int.class},
                    new String[]{"name", "quantity"});
            assertArrayEquals(new Object[]{"tea", 3}, result.values());
            assertArrayEquals(new String[]{"name", "quantity"}, result.aliases());
        }

        // L4-R24
        @Tag("llm-diagnostic")
        @Test
        void packUsesParallelAliasesForChildrenAddedByType() {
            ResultShape<Row> shape = rowShape().add(String.class, int.class);
            Row result = shape.pack(new Object[]{"coffee", 2}, new Class<?>[]{String.class, int.class},
                    new String[]{"product", "units"});
            assertArrayEquals(new String[]{"product", "units"}, result.aliases());
        }
    }

    @Nested
    class Characterization {
        // L4-R25
        @Test
        void allConstructorsRejectANullType() {
            FillStrategy<String> strategy = new FillStrategy.Assign<>();
            assertThrows(NullPointerException.class, () -> new ResultShape<String>(null));
            assertThrows(NullPointerException.class, () -> new ResultShape<String>(null, false));
            assertThrows(NullPointerException.class, () -> new ResultShape<>(null, strategy));
            assertThrows(NullPointerException.class, () -> new ResultShape<>(null, strategy, true));
        }

        // L4-R26
        @Test
        void nullStrategyFailsWhenUsedForPacking() {
            ResultShape<String> shape = new ResultShape<>(String.class, null);
            assertNull(shape.getStrategy());
            assertThrows(NullPointerException.class,
                    () -> shape.pack(new Object[]{"x"}, new Class<?>[]{String.class}, new String[]{"x"}));
        }

        // L4-R27
        @Test
        void aliasCanBeSetReplacedAndClearedFluently() {
            ResultShape<Row> shape = rowShape();
            assertNull(shape.getAlias());
            assertSame(shape, shape.setAlias("first"));
            assertEquals("first", shape.getAlias());
            assertSame(shape, shape.setAlias(""));
            assertEquals("", shape.getAlias());
            assertSame(shape, shape.setAlias(null));
            assertNull(shape.getAlias());
        }

        // L4-R28
        @Test
        void addReturnsTheReceiverAndRejectsInvalidChildren() {
            ResultShape<Row> shape = rowShape();
            assertSame(shape, shape.add());
            assertSame(shape, shape.add(long.class));
            assertThrows(IllegalArgumentException.class, () -> shape.add(String[].class));
            assertThrows(NullPointerException.class, () -> shape.add((Class<?>) null));
            assertThrows(NullPointerException.class, () -> shape.add((Class<?>[]) null));
            assertThrows(NullPointerException.class, () -> shape.nest((ResultShape<?>) null));
            assertEquals(List.of(long.class), shape.getTypes());
        }

        // L4-R29
        @Test
        void childAndParentCollectionsRejectExternalModification() {
            ResultShape<Row> parent = rowShape();
            ResultShape<Row> child = rowShape();
            parent.nest(child);
            assertThrows(UnsupportedOperationException.class, () -> parent.getChildren().clear());
            assertThrows(UnsupportedOperationException.class, () -> child.getParents().remove(parent));
            assertEquals(List.of(child), parent.getChildren());
            assertEquals(Set.of(parent), child.getParents());
        }

        // L4-R30
        @Test
        void stringRepresentationUsesSimpleNamesBracesAndOrderedChildren() {
            ResultShape<Row> root = rowShape();
            assertEquals("Row", root.toString());
            assertEquals("int", new ResultShape<>(int.class, true).toString());
            root.add(String.class).nest(rowShape().add(int.class, double.class)).add(boolean.class);
            assertEquals("Row{String, Row{int, double}, boolean}", root.toString());
        }

        // L4-R31
        @Test
        void packRejectsInsufficientValuesEvenWhenDirectArgumentCountIsMet() {
            ResultShape<Row> shape = rowShape().nest(rowShape().add(int.class, int.class));
            assertThrows(IndexOutOfBoundsException.class,
                    () -> shape.pack(new Object[]{1}, new Class<?>[]{int.class, int.class},
                            new String[]{"a", "b"}));
            assertThrows(IndexOutOfBoundsException.class,
                    () -> rowShape().pack(new Object[0], new Class<?>[0], new String[0]));
        }

        // L4-R32
        @Test
        void packRejectsShortParallelArrays() {
            ResultShape<Row> shape = rowShape().add(String.class, int.class);
            Object[] values = {"a", 1};
            assertThrows(IndexOutOfBoundsException.class,
                    () -> shape.pack(values, new Class<?>[]{String.class}, new String[]{"a", "b"}));
            assertThrows(IndexOutOfBoundsException.class,
                    () -> shape.pack(values, new Class<?>[]{String.class, int.class}, new String[]{"a"}));
        }

        // L4-R33
        @Test
        void packRejectsMissingInputArrays() {
            ResultShape<Row> shape = rowShape();
            Object[] values = {1};
            Class<?>[] types = {int.class};
            String[] aliases = {"id"};
            assertThrows(NullPointerException.class, () -> shape.pack(null, types, aliases));
            assertThrows(NullPointerException.class, () -> shape.pack(values, null, aliases));
            assertThrows(NullPointerException.class, () -> shape.pack(values, types, null));
        }

        // L4-R34
        @Test
        void packPropagatesFailureFromNestedStrategy() {
            IllegalStateException failure = new IllegalStateException("Cannot fill child");
            ResultShape<String> child = new ResultShape<>(String.class, (data, types, aliases) -> {
                throw failure;
            });
            ResultShape<Row> parent = rowShape().nest(child);
            IllegalStateException thrown = assertThrows(IllegalStateException.class,
                    () -> parent.pack(new Object[]{"value"}, new Class<?>[]{String.class}, new String[]{"key"}));
            assertSame(failure, thrown);
        }
    }
}
