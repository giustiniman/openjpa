package org.apache.openjpa.kernel;

import org.junit.jupiter.api.Test;

import static org.apache.openjpa.kernel.ResultShapeAssertions.assertPrimitiveChildren;
import static org.junit.jupiter.api.Assertions.*;

class ResultShapeCharacterizationTest {

    // F1 - add(): a single null element

    @Test
    void a05_addNullElementToEmptyShape() {
        // Arrange
        var shape = new ResultShape<>(Object[].class);

        // Act & Assert
        assertThrows(NullPointerException.class,
                () -> shape.add((Class<?>) null));

        assertTrue(shape.getChildren().isEmpty());
        assertTrue(shape.isCompound());
        assertFalse(shape.isNesting());
    }

    // F1 - add(): insertion order and partial updates on invalid input

    @Test
    void a06a_addValidThenArrayType() {
        // Arrange
        var shape = new ResultShape<>(Object[].class);

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> shape.add(String.class, Object[].class));

        // Characterization of partial insertion
        assertPrimitiveChildren(shape, String.class);
    }

    @Test
    void a06b_addArrayTypeThenValid() {
        // Arrange
        var shape = new ResultShape<>(Object[].class);

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> shape.add(Object[].class, String.class));

        assertTrue(shape.getChildren().isEmpty());
    }

    @Test
    void a15_addValidThenArrayTypeToNonEmptyShape() {
        // Arrange
        var shape = new ResultShape<>(Object[].class);
        shape.add(Long.class);

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> shape.add(String.class, Object[].class));

        // Characterization of partial insertion
        assertPrimitiveChildren(shape, Long.class, String.class);
    }

    @Test
    void a07_addValidThenNullElement() {
        // Arrange
        var shape = new ResultShape<>(Object[].class);

        // Act & Assert
        assertThrows(NullPointerException.class,
                () -> shape.add(String.class, (Class<?>) null));

        // Characterization of partial insertion
        assertPrimitiveChildren(shape, String.class);
    }

    // F1 - add(): exception type when an array type and null occur together

    @Test
    void a08a_addArrayTypeThenNullElement() {
        // Arrange
        var shape = new ResultShape<>(Object[].class);

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> shape.add(Object[].class, (Class<?>) null));

        assertTrue(shape.getChildren().isEmpty());
    }

    @Test
    void a08b_addNullElementThenArrayType() {
        // Arrange
        var shape = new ResultShape<>(Object[].class);

        // Act & Assert
        assertThrows(NullPointerException.class,
                () -> shape.add((Class<?>) null, Object[].class));

        assertTrue(shape.getChildren().isEmpty());
    }

    // F1 - add(): a null varargs array

    @Test
    void a09_addNullVarargsArray() {
        // Arrange
        var shape = new ResultShape<>(Object[].class);

        // Act & Assert
        assertThrows(NullPointerException.class,
                () -> shape.add((Class<?>[]) null));

        assertTrue(shape.getChildren().isEmpty());
        assertTrue(shape.isCompound());
        assertFalse(shape.isNesting());
    }

    // F1 - add(): no arguments on a primitive shape

    @Test
    void a19_addNoElementsToPrimitiveShape() {
        // Arrange
        var shape = new ResultShape<>(String.class, true);

        // Act & Assert
        assertThrows(UnsupportedOperationException.class,
                () -> shape.add());

        assertTrue(shape.isPrimitive());
        assertFalse(shape.isCompound());
        assertFalse(shape.isNesting());
        assertFalse(shape.isNested());
    }

    // F2 - Parent registration with add() and nest(), and direction of isParent()

    @Test
    void e01_addPrimitiveChildWithoutRegisteringParent() {
        // Arrange
        var root = new ResultShape<>(Object[].class);

        // Act
        root.add(String.class);

        // Assert
        assertEquals(1, root.getChildren().size());
        assertFalse(root.isNesting());

        var child = root.getChildren().get(0);

        assertTrue(child.isPrimitive());
        assertFalse(child.isCompound());
        assertFalse(child.isNested());
        assertTrue(child.getParents().isEmpty());
        assertFalse(child.isParent(root));
    }

    @Test
    void e02_nestPrimitiveChildAndRegisterParent() {
        // Arrange
        var root = new ResultShape<>(Object[].class);
        var child = new ResultShape<>(String.class, true);

        // Act
        root.nest(child);

        // Assert
        assertEquals(1, root.getChildren().size());
        assertSame(child, root.getChildren().get(0));
        assertFalse(root.isNesting());

        assertTrue(child.isPrimitive());
        assertFalse(child.isCompound());

        // Characterization of primitive nesting
        assertTrue(child.isNested());

        assertEquals(1, child.getParents().size());
        assertSame(root, child.getParents().iterator().next());

        // Observed direction differs from the Javadoc
        assertFalse(child.isParent(root));
        assertTrue(root.isParent(child));
    }

    @Test
    void e03_characterizeParentDirectionAndAncestry() {
        // Arrange
        var a = new ResultShape<>(Object[].class);
        var b = new ResultShape<>(Object[].class);
        var c = new ResultShape<>(Object[].class);

        // Act
        a.nest(b);
        b.nest(c);

        // Assert - Direct parent relationships
        assertTrue(a.isParent(b));
        assertFalse(b.isParent(a));

        assertTrue(b.isParent(c));
        assertFalse(c.isParent(b));

        // Assert - Indirect parent relationship
        assertTrue(a.isParent(c));
        assertFalse(c.isParent(a));

        // Assert - Only immediate parents are returned
        assertEquals(1, c.getParents().size());
        assertFalse(c.getParents().contains(a));
        assertTrue(c.getParents().contains(b));
    }

    // F2 - nest(): primitive children with existing parents or siblings

    @Test
    void n12_nestPrimitiveShapeWithExistingParent() {
        // Arrange
        var root = new ResultShape<>(Object[].class);
        var parent = new ResultShape<>(Object[].class);
        var child = new ResultShape<>(String.class, true);

        parent.nest(child);

        // Act
        root.nest(child);

        // Assert - New parent
        assertEquals(1, root.getChildren().size());
        assertSame(child, root.getChildren().get(0));
        assertFalse(root.isNesting());

        // Assert - Primitive child
        assertTrue(child.isPrimitive());
        assertFalse(child.isCompound());
        assertTrue(child.isNested());

        // Assert - Multiple parents
        assertEquals(2, child.getParents().size());
        assertTrue(child.getParents().contains(root));
        assertTrue(child.getParents().contains(parent));

        // Assert - Existing parent
        assertEquals(1, parent.getChildren().size());
        assertSame(child, parent.getChildren().get(0));
    }

    @Test
    void n17_nestPrimitiveWithExistingPrimitiveChild() {
        // Arrange
        var root = new ResultShape<>(Object[].class);
        var child = new ResultShape<>(String.class, true);

        root.add(Long.class);

        // Precondition
        assertFalse(root.isNesting());

        // Act
        root.nest(child);

        // Assert - Root
        assertEquals(2, root.getChildren().size());
        assertFalse(root.isNesting());

        // Assert - Existing primitive child created through add
        var existingChild = root.getChildren().get(0);

        assertEquals(Long.class, existingChild.getType());
        assertTrue(existingChild.isPrimitive());
        assertFalse(existingChild.isNested());
        assertTrue(existingChild.getParents().isEmpty());

        // Assert - Primitive child inserted through nest
        assertSame(child, root.getChildren().get(1));
        assertTrue(child.isPrimitive());
        assertTrue(child.isNested());
        assertEquals(1, child.getParents().size());
        assertTrue(child.getParents().contains(root));
    }

    @Test
    void n23_nestPrimitiveWithExistingCompoundChild() {
        // Arrange
        var root = new ResultShape<>(Object[].class);
        var x = new ResultShape<>(Object[].class);
        var child = new ResultShape<>(String.class, true);

        root.nest(x);

        // Precondition
        assertTrue(root.isNesting());

        // Act
        root.nest(child);

        // Assert - Root
        assertEquals(2, root.getChildren().size());
        assertTrue(root.isNesting());

        // Assert - Existing compound child
        assertTrue(root.getChildren().contains(x));
        assertTrue(x.isCompound());
        assertTrue(x.isNested());
        assertEquals(1, x.getParents().size());
        assertTrue(x.getParents().contains(root));

        // Assert - New primitive child
        assertTrue(root.getChildren().contains(child));
        assertTrue(child.isPrimitive());
        assertTrue(child.isNested());
        assertEquals(1, child.getParents().size());
        assertTrue(child.getParents().contains(root));
    }

    // F2 - nest(): duplicate references to primitive and compound children

    @Test
    void n53_duplicatePrimitiveCreatedThroughAdd() {
        // Arrange
        var root = new ResultShape<>(Object[].class);

        root.add(String.class);
        var child = root.getChildren().get(0);

        // Precondition
        assertEquals(1, root.getChildren().size());
        assertTrue(child.getParents().isEmpty());

        // Act
        root.nest(child);

        // Assert
        assertDuplicatePrimitiveNesting(root, child);
    }

    @Test
    void n54_duplicatePrimitiveCreatedThroughNest() {
        // Arrange
        var root = new ResultShape<>(Object[].class);
        var child = new ResultShape<>(String.class, true);

        root.nest(child);

        // Precondition
        assertEquals(1, root.getChildren().size());
        assertEquals(1, child.getParents().size());
        assertTrue(child.getParents().contains(root));

        // Act
        root.nest(child);

        // Assert
        assertDuplicatePrimitiveNesting(root, child);
    }

    @Test
    void n57_duplicateEmptyCompoundShape() {
        // Arrange
        var root = new ResultShape<>(Object[].class);
        var child = new ResultShape<>(Object[].class);

        root.nest(child);

        // Precondition
        assertEquals(1, root.getChildren().size());
        assertEquals(1, child.getParents().size());

        // Act
        root.nest(child);

        // Assert
        assertDuplicateCompoundNesting(root, child);
        assertTrue(child.getChildren().isEmpty());
    }

    @Test
    void n58_duplicateCompoundShapeWithChildren() {
        // Arrange
        var root = new ResultShape<>(Object[].class);
        var child = new ResultShape<>(Object[].class);

        child.add(String.class, Integer.class);
        root.nest(child);

        // Precondition
        assertEquals(1, root.getChildren().size());
        assertEquals(1, child.getParents().size());

        // Act
        root.nest(child);

        // Assert
        assertDuplicateCompoundNesting(root, child);

        // Assert - Internal structure
        assertPrimitiveChildren(child, String.class, Integer.class);
    }

    // F2 - nest(): add a direct link to an indirect descendant

    @Test
    void n59_nestIndirectPrimitiveCreatedThroughAdd() {
        // Arrange
        var root = new ResultShape<>(Object[].class);
        var x = new ResultShape<>(Object[].class);

        root.nest(x);
        x.add(String.class);

        var child = x.getChildren().get(0);

        // Precondition
        assertFalse(child.isNested());
        assertTrue(child.getParents().isEmpty());

        // Act
        root.nest(child);

        // Assert - Common properties
        assertIndirectPrimitiveNesting(root, x, child);

        // Assert - Registered parents
        assertEquals(1, child.getParents().size());
        assertTrue(child.getParents().contains(root));
        assertFalse(child.getParents().contains(x));
    }

    @Test
    void n60_nestIndirectPrimitiveCreatedThroughNest() {
        // Arrange
        var root = new ResultShape<>(Object[].class);
        var x = new ResultShape<>(Object[].class);
        var child = new ResultShape<>(String.class, true);

        root.nest(x);
        x.nest(child);

        // Precondition
        assertTrue(child.isNested());
        assertEquals(1, child.getParents().size());
        assertTrue(child.getParents().contains(x));

        // Act
        root.nest(child);

        // Assert - Common properties
        assertIndirectPrimitiveNesting(root, x, child);

        // Assert - Registered parents
        assertEquals(2, child.getParents().size());
        assertTrue(child.getParents().contains(root));
        assertTrue(child.getParents().contains(x));
    }

    @Test
    void n61_nestIndirectCompoundShape() {
        // Arrange
        var root = new ResultShape<>(Object[].class);
        var x = new ResultShape<>(Object[].class);
        var child = new ResultShape<>(Object[].class);

        root.nest(x);
        x.nest(child);

        // Precondition
        assertEquals(1, root.getChildren().size());
        assertEquals(1, child.getParents().size());
        assertTrue(child.getParents().contains(x));
        assertFalse(child.getParents().contains(root));

        // Act
        root.nest(child);

        // Assert - Root
        assertEquals(2, root.getChildren().size());
        assertTrue(root.getChildren().contains(x));
        assertTrue(root.getChildren().contains(child));
        assertTrue(root.isNesting());
        assertFalse(root.isNested());
        assertTrue(root.getParents().isEmpty());

        // Assert - Intermediate shape
        assertEquals(1, x.getChildren().size());
        assertSame(child, x.getChildren().get(0));
        assertTrue(x.isNesting());
        assertTrue(x.isNested());
        assertEquals(1, x.getParents().size());
        assertTrue(x.getParents().contains(root));

        // Assert - Compound child
        assertTrue(child.getChildren().isEmpty());
        assertFalse(child.isNesting());
        assertTrue(child.isNested());
        assertEquals(2, child.getParents().size());
        assertTrue(child.getParents().contains(root));
        assertTrue(child.getParents().contains(x));
    }

    // F2 - nest(): null arguments on compound and primitive shapes

    @Test
    void n02_nestNullOnEmptyCompoundShape() {
        // Arrange
        var root = new ResultShape<>(Object[].class);

        // Act & Assert
        assertThrows(NullPointerException.class,
                () -> root.nest((ResultShape<?>) null));

        // Assert - Original state
        assertTrue(root.getChildren().isEmpty());
        assertTrue(root.isCompound());
        assertFalse(root.isNesting());
        assertFalse(root.isNested());
        assertTrue(root.getParents().isEmpty());
    }

    @Test
    void n04_nestNullWithExistingCompoundChild() {
        // Arrange
        var root = new ResultShape<>(Object[].class);
        var x = new ResultShape<>(Object[].class);

        root.nest(x);

        // Precondition
        assertTrue(root.isNesting());
        assertEquals(1, root.getChildren().size());

        // Act & Assert
        assertThrows(NullPointerException.class,
                () -> root.nest((ResultShape<?>) null));

        // Assert - Root
        assertEquals(1, root.getChildren().size());
        assertSame(x, root.getChildren().get(0));
        assertTrue(root.isNesting());

        // Assert - Existing child
        assertTrue(x.isNested());
        assertEquals(1, x.getParents().size());
        assertTrue(x.getParents().contains(root));
    }

    @Test
    void n01_nestNullOnPrimitiveRoot() {
        // Arrange
        var root = new ResultShape<>(String.class, true);

        // Act & Assert
        assertThrows(UnsupportedOperationException.class,
                () -> root.nest((ResultShape<?>) null));

        // Assert - Original state
        assertTrue(root.isPrimitive());
        assertFalse(root.isCompound());
        assertFalse(root.isNesting());
        assertFalse(root.isNested());
    }

    // Assertion helpers

    private void assertIndirectPrimitiveNesting(
            ResultShape<?> root, ResultShape<?> x, ResultShape<?> child) {

        // Assert - Root
        assertEquals(2, root.getChildren().size());
        assertTrue(root.isNesting());
        assertTrue(root.getChildren().contains(x));
        assertTrue(root.getChildren().contains(child));

        // Assert - Intermediate shape
        assertEquals(1, x.getChildren().size());
        assertSame(child, x.getChildren().get(0));
        assertFalse(x.isNesting());

        // Assert - Primitive child
        assertTrue(child.isPrimitive());
        assertTrue(child.isNested());
    }

    private void assertDuplicateCompoundNesting(
            ResultShape<?> root, ResultShape<?> child) {

        // Assert - Duplicate references
        assertEquals(2, root.getChildren().size());
        assertSame(child, root.getChildren().get(0));
        assertSame(child, root.getChildren().get(1));

        // Assert - Shape classification
        assertTrue(root.isNesting());
        assertTrue(child.isCompound());
        assertTrue(child.isNested());
        assertFalse(child.isNesting());

        // Assert - Unique parent
        assertEquals(1, child.getParents().size());
        assertTrue(child.getParents().contains(root));
    }

    private void assertDuplicatePrimitiveNesting(
            ResultShape<?> root, ResultShape<?> child) {

        // Assert - Duplicate references
        assertEquals(2, root.getChildren().size());
        assertSame(child, root.getChildren().get(0));
        assertSame(child, root.getChildren().get(1));

        // Assert - Shape classification
        assertFalse(root.isNesting());
        assertTrue(child.isPrimitive());
        assertTrue(child.isNested());

        // Assert - Unique parent
        assertEquals(1, child.getParents().size());
        assertTrue(child.getParents().contains(root));
    }
}
