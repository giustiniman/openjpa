package org.apache.openjpa.kernel;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ResultShapeExploratoryTest {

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

    @Test
    void a06a_addValidThenArrayType() {
        // Arrange
        var shape = new ResultShape<>(Object[].class);

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> shape.add(String.class, Object[].class));

        // Characterization of partial insertion
        assertEquals(1, shape.getChildren().size());
        assertEquals(String.class, shape.getChildren().get(0).getType());
        assertTrue(shape.getChildren().get(0).isPrimitive());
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
        assertEquals(2, shape.getChildren().size());
        assertEquals(Long.class, shape.getChildren().get(0).getType());
        assertEquals(String.class, shape.getChildren().get(1).getType());
        assertTrue(shape.getChildren().get(0).isPrimitive());
        assertTrue(shape.getChildren().get(1).isPrimitive());
    }

    @Test
    void a07_addValidThenNullElement() {
        // Arrange
        var shape = new ResultShape<>(Object[].class);

        // Act & Assert
        assertThrows(NullPointerException.class,
                () -> shape.add(String.class, (Class<?>) null));

        // Characterization of partial insertion
        assertEquals(1, shape.getChildren().size());
        assertEquals(String.class, shape.getChildren().get(0).getType());
        assertTrue(shape.getChildren().get(0).isPrimitive());
    }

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
}

