package org.apache.openjpa.kernel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ResultShapeBBTest {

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
        assertThrows(Exception.class,
                () -> new ResultShape<>(Object[].class, true));
    }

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
        assertEquals(1, shape.getChildren().size());
        assertEquals(String.class, shape.getChildren().get(0).getType());
        assertTrue(shape.getChildren().get(0).isPrimitive());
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
        assertEquals(2, shape.getChildren().size());
        assertEquals(String.class, shape.getChildren().get(0).getType());
        assertEquals(int.class, shape.getChildren().get(1).getType());
        assertTrue(shape.getChildren().get(0).isPrimitive());
        assertTrue(shape.getChildren().get(1).isPrimitive());
        assertTrue(shape.isCompound());
        assertFalse(shape.isNesting());
    }

    @Test
    void a10_addNoElementsToNonEmptyShape() {
        // Arrange
        var shape = new ResultShape<>(Object[].class);
        shape.add(Long.class);

        // Act
        shape.add();

        // Assert
        assertEquals(1, shape.getChildren().size());
        assertEquals(Long.class, shape.getChildren().get(0).getType());
        assertTrue(shape.getChildren().get(0).isPrimitive());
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
        assertEquals(2, shape.getChildren().size());
        assertEquals(Long.class, shape.getChildren().get(0).getType());
        assertEquals(String.class, shape.getChildren().get(1).getType());
        assertTrue(shape.getChildren().get(0).isPrimitive());
        assertTrue(shape.getChildren().get(1).isPrimitive());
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
        assertEquals(3, shape.getChildren().size());
        assertEquals(Long.class, shape.getChildren().get(0).getType());
        assertEquals(String.class, shape.getChildren().get(1).getType());
        assertEquals(int.class, shape.getChildren().get(2).getType());
        assertTrue(shape.getChildren().get(0).isPrimitive());
        assertTrue(shape.getChildren().get(1).isPrimitive());
        assertTrue(shape.getChildren().get(2).isPrimitive());
        assertTrue(shape.isCompound());
        assertFalse(shape.isNesting());
    }

    @Test
    void a04_addArrayTypeToEmptyShape() {
        // Arrange
        var shape = new ResultShape<>(Object[].class);

        // Act & Assert
        assertThrows(Exception.class,
                () -> shape.add(Object[].class));

        assertTrue(shape.getChildren().isEmpty());
    }

    @Test
    void a20_addElementToPrimitiveShape() {
        // Arrange
        var shape = new ResultShape<>(String.class, true);

        // Act & Assert
        assertThrows(Exception.class,
                () -> shape.add(Integer.class));

        assertTrue(shape.isPrimitive());
        assertFalse(shape.isCompound());
    }

}
