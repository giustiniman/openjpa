package org.apache.openjpa.kernel;

import org.junit.jupiter.api.Test;

import static org.apache.openjpa.kernel.ResultShapeAssertions.assertPrimitiveChildren;
import static org.junit.jupiter.api.Assertions.*;

class ResultShapeBBTest {

    // F1 - Construction, classification and fill strategy

    @Test
    void tf1_createsPrimitiveStringShape() {
        var shape = new ResultShape<>(String.class, true);

        assertEquals(String.class, shape.getType());
        assertTrue(shape.isPrimitive());
        assertFalse(shape.isCompound());
        assertFalse(shape.isNesting());
        assertFalse(shape.isNested());
        assertInstanceOf(FillStrategy.Assign.class, shape.getStrategy());
    }

    @Test
    void tf2_createsCompoundStringShape() {
        var shape = new ResultShape<>(String.class, false);

        assertEquals(String.class, shape.getType());
        assertFalse(shape.isPrimitive());
        assertTrue(shape.isCompound());
        assertFalse(shape.isNesting());
        assertFalse(shape.isNested());
        assertInstanceOf(FillStrategy.Assign.class, shape.getStrategy());
    }

    @Test
    void tf3_createsCompoundArrayShape() {
        var shape = new ResultShape<>(Object[].class, false);

        assertEquals(Object[].class, shape.getType());
        assertFalse(shape.isPrimitive());
        assertTrue(shape.isCompound());
        assertFalse(shape.isNesting());
        assertFalse(shape.isNested());
        assertInstanceOf(FillStrategy.Array.class, shape.getStrategy());
    }

    @Test
    void tf4_rejectsPrimitiveArrayShape() {
        // An array type and the primitive flag are incompatible arguments.
        assertThrows(IllegalArgumentException.class,
                () -> new ResultShape<>(Object[].class, true));
    }

    // F1 - add(): zero, one or several types on an empty shape

    @Test
    void a01_addNoElementsToEmptyShape() {
        // Arrange
        var shape = new ResultShape<>(Object[].class);

        // Act
        shape.add();

        // Assert
        assertTrue(shape.getChildren().isEmpty());
        assertTrue(shape.isCompound());
        assertFalse(shape.isNesting());
    }

    @Test
    void a02_addOneElementToEmptyShape() {
        // Arrange
        var shape = new ResultShape<>(Object[].class);

        // Act
        shape.add(String.class);

        // Assert
        assertPrimitiveChildren(shape, String.class);
        assertTrue(shape.isCompound());
        assertFalse(shape.isNesting());
    }

    @Test
    void a03_addMultipleElementsToEmptyShape() {
        // Arrange
        var shape = new ResultShape<>(Object[].class);

        // Act
        shape.add(String.class, int.class);

        // Assert
        assertPrimitiveChildren(shape, String.class, int.class);
        assertTrue(shape.isCompound());
        assertFalse(shape.isNesting());
    }

    // F1 - add(): preserve existing children and insertion order

    @Test
    void a10_addNoElementsToNonEmptyShape() {
        // Arrange
        var shape = new ResultShape<>(Object[].class);
        shape.add(Long.class);

        // Act
        shape.add();

        // Assert
        assertPrimitiveChildren(shape, Long.class);
        assertTrue(shape.isCompound());
        assertFalse(shape.isNesting());
    }

    @Test
    void a11_addOneElementToNonEmptyShape() {
        // Arrange
        var shape = new ResultShape<>(Object[].class);
        shape.add(Long.class);

        // Act
        shape.add(String.class);

        // Assert
        assertPrimitiveChildren(shape, Long.class, String.class);
        assertTrue(shape.isCompound());
        assertFalse(shape.isNesting());
    }

    @Test
    void a12_addMultipleElementsToNonEmptyShape() {
        // Arrange
        var shape = new ResultShape<>(Object[].class);
        shape.add(Long.class);

        // Act
        shape.add(String.class, int.class);

        // Assert
        assertPrimitiveChildren(shape, Long.class, String.class, int.class);
        assertTrue(shape.isCompound());
        assertFalse(shape.isNesting());
    }

    // F1 - add(): reject array children and additions to primitive shapes

    @Test
    void a04_addArrayTypeToEmptyShape() {
        // Arrange
        var shape = new ResultShape<>(Object[].class);

        // Act
        try {
            shape.add(Object[].class);
        } catch (IllegalArgumentException rejected) {
            // An array cannot be added as a primitive child.
        }

        // Assert - The compound shape remains empty
        assertTrue(shape.getChildren().isEmpty());
        assertTrue(shape.isCompound());
        assertFalse(shape.isNesting());
    }

    @Test
    void a20_addElementToPrimitiveShape() {
        // Arrange
        var shape = new ResultShape<>(String.class, true);

        // Act
        try {
            shape.add(Integer.class);
        } catch (UnsupportedOperationException rejected) {
            // A primitive shape cannot accept children.
        }

        // Assert - Primitive shape invariants
        assertTrue(shape.isPrimitive());
        assertFalse(shape.isCompound());
        assertFalse(shape.isNesting());
    }

    // F2 - nest(): attach a compound shape and preserve its relationships

    @Test
    void n13_nestEmptyCompoundShape() {
        // Arrange
        var root = new ResultShape<>(Object[].class);
        var child = new ResultShape<>(Object[].class);

        // Act
        var result = root.nest(child);

        // Assert - Return value
        assertSame(root, result);

        // Assert - Root
        assertEquals(1, root.getChildren().size());
        assertSame(child, root.getChildren().get(0));
        assertTrue(root.isCompound());
        assertTrue(root.isNesting());
        assertFalse(root.isNested());

        // Assert - Child
        assertTrue(child.isCompound());
        assertFalse(child.isNesting());
        assertTrue(child.isNested());
        assertEquals(1, child.getParents().size());
        assertTrue(child.getParents().contains(root));
    }

    @Test
    void n14_nestCompoundShapeWithExistingParent() {
        // Arrange
        var root = new ResultShape<>(Object[].class);
        var parent = new ResultShape<>(Object[].class);
        var child = new ResultShape<>(Object[].class);

        parent.nest(child);

        // Act
        root.nest(child);

        // Assert - New parent
        assertEquals(1, root.getChildren().size());
        assertSame(child, root.getChildren().get(0));
        assertTrue(root.isNesting());

        // Assert - Child
        assertTrue(child.isNested());
        assertEquals(2, child.getParents().size());
        assertTrue(child.getParents().contains(root));
        assertTrue(child.getParents().contains(parent));

        // Assert - Existing parent
        assertEquals(1, parent.getChildren().size());
        assertSame(child, parent.getChildren().get(0));
    }

    @Test
    void n16_nestCompoundShapeWithExistingParentAndChildren() {
        // Arrange
        var root = new ResultShape<>(Object[].class);
        var parent = new ResultShape<>(Object[].class);
        var child = new ResultShape<>(Object[].class);

        child.add(String.class, Integer.class);
        parent.nest(child);

        // Act
        root.nest(child);

        // Assert - New parent
        assertEquals(1, root.getChildren().size());
        assertSame(child, root.getChildren().get(0));
        assertTrue(root.isNesting());

        // Assert - Child
        assertTrue(child.isNested());
        assertFalse(child.isNesting());
        assertEquals(2, child.getParents().size());
        assertTrue(child.getParents().contains(root));
        assertTrue(child.getParents().contains(parent));

        // Assert - Existing parent
        assertEquals(1, parent.getChildren().size());
        assertSame(child, parent.getChildren().get(0));

        // Assert - Existing children
        assertPrimitiveChildren(child, String.class, Integer.class);
    }

    // F2 - nest(): preserve existing children and subtrees

    @Test
    void n19_nestCompoundShapeWithExistingPrimitiveChild() {
        // Arrange
        var root = new ResultShape<>(Object[].class);
        var child = new ResultShape<>(Object[].class);

        root.add(Long.class);

        // Precondition
        assertFalse(root.isNesting());

        // Act
        root.nest(child);

        // Assert - Root
        assertEquals(2, root.getChildren().size());
        assertTrue(root.isNesting());

        // Assert - Existing primitive child
        assertEquals(Long.class, root.getChildren().get(0).getType());
        assertTrue(root.getChildren().get(0).isPrimitive());

        // Assert - Nested compound child
        assertSame(child, root.getChildren().get(1));
        assertTrue(child.isNested());
        assertFalse(child.isNesting());
        assertEquals(1, child.getParents().size());
        assertTrue(child.getParents().contains(root));
    }

    @Test
    void n21_nestCompoundShapePreservingExistingChildren() {
        // Arrange
        var root = new ResultShape<>(Object[].class);
        var child = new ResultShape<>(Object[].class);

        root.add(Long.class);
        child.add(String.class, Integer.class);

        // Precondition
        assertFalse(root.isNesting());

        // Act
        root.nest(child);

        // Assert - Root
        assertEquals(2, root.getChildren().size());
        assertTrue(root.isNesting());

        // Assert - Existing primitive child
        assertEquals(Long.class, root.getChildren().get(0).getType());
        assertTrue(root.getChildren().get(0).isPrimitive());

        // Assert - Nested compound child
        assertSame(child, root.getChildren().get(1));
        assertTrue(child.isNested());
        assertFalse(child.isNesting());
        assertEquals(1, child.getParents().size());
        assertTrue(child.getParents().contains(root));

        // Assert - Existing children of the nested shape
        assertPrimitiveChildren(child, String.class, Integer.class);
    }

    @Test
    void n27_nestCompoundShapePreservingExistingSubtrees() {
        // Arrange
        var root = new ResultShape<>(Object[].class);
        var x = new ResultShape<>(Object[].class);
        var child = new ResultShape<>(Object[].class);

        x.add(Long.class);
        root.nest(x);

        child.add(String.class, Integer.class);

        // Precondition
        assertTrue(root.isNesting());

        // Act
        root.nest(child);

        // Assert - Root
        assertTrue(root.isNesting());
        assertFalse(root.isNested());
        assertTrue(root.getParents().isEmpty());
        assertEquals(2, root.getChildren().size());
        assertSame(x, root.getChildren().get(0));
        assertSame(child, root.getChildren().get(1));

        // Assert - Existing compound child
        assertTrue(x.isNested());
        assertFalse(x.isNesting());
        assertEquals(1, x.getParents().size());
        assertTrue(x.getParents().contains(root));

        // Assert - Existing subtree
        assertPrimitiveChildren(x, Long.class);

        // Assert - Newly nested compound child
        assertTrue(child.isNested());
        assertFalse(child.isNesting());
        assertEquals(1, child.getParents().size());
        assertTrue(child.getParents().contains(root));

        // Assert - Newly nested subtree
        assertPrimitiveChildren(child, String.class, Integer.class);
    }

    // F2 - nest(): reject nesting on a primitive shape

    @Test
    void n07_rejectNestingOnPrimitiveShape() {
        // Arrange
        var root = new ResultShape<>(String.class, true);
        var child = new ResultShape<>(Object[].class);

        // Act
        try {
            root.nest(child);
        } catch (UnsupportedOperationException rejected) {
            // A primitive shape cannot accept children.
        }

        // Assert - Primitive shape invariants
        assertTrue(root.isPrimitive());
        assertFalse(root.isCompound());
        assertFalse(root.isNesting());

        // Assert - Absence of unintended side effects
        assertFalse(child.isNested());
        assertTrue(child.getParents().isEmpty());
    }

    // F2 - nest(): reject direct and indirect cycles

    @Test
    void n31_rejectDirectRecursiveNesting() {
        // Arrange
        var root = new ResultShape<>(Object[].class);
        var child = new ResultShape<>(Object[].class);

        child.nest(root);

        // Act & Assert - No link back to the ancestor
        assertRecursiveNestingRejected(root, child);

        // Assert - Root
        assertTrue(root.getChildren().isEmpty());
        assertTrue(root.isNested());
        assertFalse(root.isNesting());
        assertEquals(1, root.getParents().size());
        assertTrue(root.getParents().contains(child));

        // Assert - Child
        assertEquals(1, child.getChildren().size());
        assertSame(root, child.getChildren().get(0));
        assertFalse(child.isNested());
        assertTrue(child.isNesting());
        assertTrue(child.getParents().isEmpty());
    }

    @Test
    void n35_rejectDirectRecursiveNestingWithExistingChild() {
        // Arrange
        var root = new ResultShape<>(Object[].class);
        var child = new ResultShape<>(Object[].class);
        var y = new ResultShape<>(Object[].class);

        child.nest(root);
        root.nest(y);

        // Act & Assert - No link back to the ancestor
        assertRecursiveNestingRejected(root, child);

        // Assert - Root
        assertEquals(1, root.getChildren().size());
        assertSame(y, root.getChildren().get(0));
        assertEquals(1, root.getParents().size());
        assertTrue(root.getParents().contains(child));
        assertTrue(root.isNesting());
        assertTrue(root.isNested());

        // Assert - Child
        assertEquals(1, child.getChildren().size());
        assertSame(root, child.getChildren().get(0));
        assertTrue(child.getParents().isEmpty());
        assertTrue(child.isNesting());
        assertFalse(child.isNested());

        // Assert - Existing child of root
        assertTrue(y.getChildren().isEmpty());
        assertEquals(1, y.getParents().size());
        assertTrue(y.getParents().contains(root));
        assertFalse(y.isNesting());
        assertTrue(y.isNested());
    }

    @Test
    void n39_rejectIndirectRecursiveNesting() {
        // Arrange
        var root = new ResultShape<>(Object[].class);
        var child = new ResultShape<>(Object[].class);
        var x = new ResultShape<>(Object[].class);

        child.nest(x);
        x.nest(root);

        // Act & Assert - No link back to the ancestor
        assertRecursiveNestingRejected(root, child);

        // Assert - Root
        assertTrue(root.getChildren().isEmpty());
        assertEquals(1, root.getParents().size());
        assertTrue(root.getParents().contains(x));
        assertFalse(root.getParents().contains(child));
        assertFalse(root.isNesting());
        assertTrue(root.isNested());

        // Assert - Intermediate shape
        assertEquals(1, x.getChildren().size());
        assertSame(root, x.getChildren().get(0));
        assertEquals(1, x.getParents().size());
        assertTrue(x.getParents().contains(child));
        assertTrue(x.isNesting());
        assertTrue(x.isNested());

        // Assert - Ancestor
        assertEquals(1, child.getChildren().size());
        assertSame(x, child.getChildren().get(0));
        assertTrue(child.getParents().isEmpty());
        assertTrue(child.isNesting());
        assertFalse(child.isNested());
    }

    @Test
    void n43_rejectIndirectRecursiveNestingWithExistingChild() {
        // Arrange
        var root = new ResultShape<>(Object[].class);
        var child = new ResultShape<>(Object[].class);
        var x = new ResultShape<>(Object[].class);
        var y = new ResultShape<>(Object[].class);

        child.nest(x);
        x.nest(root);
        root.nest(y);

        // Act & Assert - No link back to the ancestor
        assertRecursiveNestingRejected(root, child);

        // Assert - Root
        assertEquals(1, root.getChildren().size());
        assertSame(y, root.getChildren().get(0));
        assertEquals(1, root.getParents().size());
        assertTrue(root.getParents().contains(x));
        assertFalse(root.getParents().contains(child));
        assertTrue(root.isNesting());
        assertTrue(root.isNested());

        // Assert - Intermediate shape
        assertEquals(1, x.getChildren().size());
        assertSame(root, x.getChildren().get(0));
        assertEquals(1, x.getParents().size());
        assertTrue(x.getParents().contains(child));
        assertTrue(x.isNesting());
        assertTrue(x.isNested());

        // Assert - Ancestor
        assertEquals(1, child.getChildren().size());
        assertSame(x, child.getChildren().get(0));
        assertTrue(child.getParents().isEmpty());
        assertTrue(child.isNesting());
        assertFalse(child.isNested());

        // Assert - Existing child of root
        assertTrue(y.getChildren().isEmpty());
        assertEquals(1, y.getParents().size());
        assertTrue(y.getParents().contains(root));
        assertFalse(y.isNesting());
        assertTrue(y.isNested());
    }

    // F2 - nest(): reject self-nesting (known failures in OpenJPA 4.2.0)

    @Test
    void n47_rejectSelfNesting() {
        // Arrange
        var root = new ResultShape<>(Object[].class);

        // Act & Assert - No self-reference
        assertRecursiveNestingRejected(root, root);

        // Assert - Original state
        assertTrue(root.getChildren().isEmpty());
        assertTrue(root.getParents().isEmpty());
        assertFalse(root.isNesting());
        assertFalse(root.isNested());
    }

    @Test
    void n48_rejectSelfNestingWithExistingParent() {
        // Arrange
        var parent = new ResultShape<>(Object[].class);
        var root = new ResultShape<>(Object[].class);

        parent.nest(root);

        // Act & Assert - No self-reference
        assertRecursiveNestingRejected(root, root);

        // Assert - Root
        assertTrue(root.getChildren().isEmpty());
        assertEquals(1, root.getParents().size());
        assertTrue(root.getParents().contains(parent));
        assertFalse(root.isNesting());
        assertTrue(root.isNested());

        // Assert - Existing parent
        assertEquals(1, parent.getChildren().size());
        assertSame(root, parent.getChildren().get(0));
        assertTrue(parent.getParents().isEmpty());
        assertTrue(parent.isNesting());
        assertFalse(parent.isNested());
    }

    @Test
    void n51_rejectSelfNestingWithExistingChild() {
        // Arrange
        var root = new ResultShape<>(Object[].class);
        var x = new ResultShape<>(Object[].class);

        root.nest(x);

        // Act & Assert - No self-reference
        assertRecursiveNestingRejected(root, root);

        // Assert - Root
        assertEquals(1, root.getChildren().size());
        assertSame(x, root.getChildren().get(0));
        assertTrue(root.getParents().isEmpty());
        assertTrue(root.isNesting());
        assertFalse(root.isNested());

        // Assert - Existing child
        assertTrue(x.getChildren().isEmpty());
        assertEquals(1, x.getParents().size());
        assertTrue(x.getParents().contains(root));
        assertFalse(x.isNesting());
        assertTrue(x.isNested());
    }

    // The candidate is either root itself or one of its ancestors.
    private void assertRecursiveNestingRejected(ResultShape<?> root, ResultShape<?> candidate) {
        try {
            root.nest(candidate);
        } catch (IllegalArgumentException rejected) {
            // Accept explicit rejection and still check both sides of the relationship.
        }

        assertAll("Recursive nesting",
            () -> assertFalse(root.getChildren().stream().anyMatch(c -> c == candidate),
                "The candidate must not become a child of root"),
            () -> assertFalse(candidate.getParents().stream().anyMatch(p -> p == root),
                "Root must not become a parent of the candidate")
        );
    }
}
