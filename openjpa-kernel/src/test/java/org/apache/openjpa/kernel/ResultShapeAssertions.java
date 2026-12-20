package org.apache.openjpa.kernel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class ResultShapeAssertions {

    private ResultShapeAssertions() {
    }

    static void assertPrimitiveChildren(ResultShape<?> shape, Class<?>... expectedTypes) {
        var children = shape.getChildren();
        assertEquals(expectedTypes.length, children.size(), "Number of direct children");

        for (int i = 0; i < expectedTypes.length; i++) {
            var child = children.get(i);
            assertEquals(expectedTypes[i], child.getType(), "Type of child at index " + i);
            assertTrue(child.isPrimitive(), "Child at index " + i + " must be primitive");
        }
    }
}
