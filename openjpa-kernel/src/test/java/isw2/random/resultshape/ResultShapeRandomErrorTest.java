package isw2.random.resultshape;

import java.util.List;
import org.apache.openjpa.kernel.FillStrategy;
import org.apache.openjpa.kernel.ResultShape;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

// Randoop 4.3.4, R3.3 selection. rXsY_testNNN identifies the campaign, seed and original test.
@TestMethodOrder(MethodOrderer.MethodName.class)
public class ResultShapeRandomErrorTest {

    // RT01 | getChildren su una primitiva.
    @Test
    public void r1s2_test01() throws Throwable {
        Object obj0 = new Object();
        Class<?> wildcardClass1 = obj0.getClass();
        ResultShape<Object> objResultShape3 = new ResultShape<Object>((Class<Object>) wildcardClass1, true);
        int int4 = objResultShape3.length();
        List<ResultShape<?>> wildcardResultShapeList5 = objResultShape3.getChildren();
    }

    // RT02 | getTypes su una primitiva.
    @Test
    public void r1s2_test02() throws Throwable {
        Object obj0 = new Object();
        Class<?> wildcardClass1 = obj0.getClass();
        ResultShape<Object> objResultShape3 = new ResultShape<Object>((Class<Object>) wildcardClass1, true);
        FillStrategy<Object> objFillStrategy4 = objResultShape3.getStrategy();
        List<Class<?>> wildcardClassList5 = objResultShape3.getTypes();
    }
}
