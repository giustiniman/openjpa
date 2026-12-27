package isw2.random.resultshape;

import isw2.random.inputs.ResultShapeInputs;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import org.apache.openjpa.kernel.FillStrategy;
import org.apache.openjpa.kernel.ResultShape;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

// Randoop 4.3.4, R3.3 selection. rXsY_testNNN identifies the campaign, seed and original test.
@TestMethodOrder(MethodOrderer.MethodName.class)
public class ResultShapeRandomTest {

    // Costruzione | Tipo nullo nel costruttore a un argomento.
    @Test
    public void r1s1_test002() throws Throwable {
        Class<Object> objClass0 = null;
        try {
            ResultShape<Object> objResultShape1 = new ResultShape<Object>(objClass0);
            fail("Expected exception of type java.lang.NullPointerException; message: Cannot invoke \"java.lang.Class.isArray()\" "
                    + "because \"cls\" is null");
        } catch (NullPointerException e) {
        }
    }

    // Packing con eccezione | Tipi composti e pack con strategia nulla.
    @Test
    public void r1s1_test040() throws Throwable {
        Object obj0 = new Object();
        Class<?> wildcardClass1 = obj0.getClass();
        FillStrategy<Object> objFillStrategy2 = null;
        ResultShape<Object> objResultShape3 = new ResultShape<Object>((Class<Object>) wildcardClass1, objFillStrategy2);
        List<Class<?>> wildcardClassList4 = objResultShape3.getTypes();
        List<ResultShape<?>> wildcardResultShapeList5 = objResultShape3.getChildren();
        Object obj6 = new Object();
        Class<?> wildcardClass7 = obj6.getClass();
        FillStrategy<Object> objFillStrategy8 = null;
        ResultShape<Object> objResultShape9 = new ResultShape<Object>((Class<Object>) wildcardClass7, objFillStrategy8);
        List<Class<?>> wildcardClassList10 = objResultShape9.getTypes();
        int int11 = objResultShape9.argLength();
        Set<ResultShape<?>> wildcardResultShapeSet12 = objResultShape9.getParents();
        boolean boolean13 = objResultShape3.isParent(objResultShape9);
        Object obj14 = new Object();
        Class<?> wildcardClass15 = obj14.getClass();
        FillStrategy<Object> objFillStrategy16 = null;
        ResultShape<Object> objResultShape17 = new ResultShape<Object>((Class<Object>) wildcardClass15, objFillStrategy16);
        List<Class<?>> wildcardClassList18 = objResultShape17.getTypes();
        int int19 = objResultShape17.argLength();
        Set<ResultShape<?>> wildcardResultShapeSet20 = objResultShape17.getParents();
        boolean boolean21 = objResultShape9.isParent(objResultShape17);
        List<ResultShape<?>> wildcardResultShapeList22 = objResultShape9.getChildren();
        Object obj23 = new Object();
        Class<?> wildcardClass24 = obj23.getClass();
        FillStrategy<Object> objFillStrategy25 = null;
        ResultShape<Object> objResultShape26 = new ResultShape<Object>((Class<Object>) wildcardClass24, objFillStrategy25);
        ResultShape<Object> objResultShape27 = objResultShape9.nest(objResultShape26);
        List<ResultShape<?>> wildcardResultShapeList28 = objResultShape26.getChildren();
        Object obj29 = new Object();
        Class<?> wildcardClass30 = obj29.getClass();
        FillStrategy<Object> objFillStrategy31 = null;
        ResultShape<Object> objResultShape32 = new ResultShape<Object>((Class<Object>) wildcardClass30, objFillStrategy31);
        Object obj34 = new Object();
        Class<?> wildcardClass35 = obj34.getClass();
        FillStrategy<Object> objFillStrategy36 = null;
        ResultShape<Object> objResultShape37 = new ResultShape<Object>((Class<Object>) wildcardClass35, objFillStrategy36);
        List<Class<?>> wildcardClassList38 = objResultShape37.getTypes();
        int int39 = objResultShape37.argLength();
        List<ResultShape<?>> wildcardResultShapeList40 = objResultShape37.getChildren();
        String str41 = objResultShape37.getAlias();
        List<Class<?>> wildcardClassList42 = objResultShape37.getCompositeTypes();
        Object[] objArray44 = new Object[] { objFillStrategy31, 100, wildcardClassList42, 10.0f };
        Object obj45 = new Object();
        Class<?> wildcardClass46 = obj45.getClass();
        FillStrategy<Object> objFillStrategy47 = null;
        ResultShape<Object> objResultShape48 = new ResultShape<Object>((Class<Object>) wildcardClass46, objFillStrategy47);
        List<Class<?>> wildcardClassList49 = objResultShape48.getTypes();
        Object obj50 = new Object();
        Class<?> wildcardClass51 = obj50.getClass();
        FillStrategy<Object> objFillStrategy52 = null;
        ResultShape<Object> objResultShape53 = new ResultShape<Object>((Class<Object>) wildcardClass51, objFillStrategy52);
        Class[] classArray55 = new Class[1];
        @SuppressWarnings("unchecked")
        Class<?>[] wildcardClassArray56 = (Class<?>[]) classArray55;
        wildcardClassArray56[0] = wildcardClass51;
        ResultShape<Object> objResultShape59 = objResultShape48.add(wildcardClassArray56);
        String[] strArray62 = new String[] { "hi!", "Object{Object}" };
        try {
            Object obj63 = objResultShape26.pack(objArray44, wildcardClassArray56, strArray62);
            fail("Expected exception of type java.lang.NullPointerException; message: Cannot invoke "
                    + "\"org.apache.openjpa.kernel.FillStrategy.fill(Object[], java.lang.Class[], String[])\" because "
                    + "\"this.strategy\" is null");
        } catch (NullPointerException e) {
        }
        assertNotNull(wildcardClass1);
        assertNotNull(wildcardClassList4);
        assertNotNull(wildcardResultShapeList5);
        assertNotNull(wildcardClass7);
        assertNotNull(wildcardClassList10);
        assertTrue(int11 == 1, "'" + int11 + "' != '" + 1 + "'");
        assertNotNull(wildcardResultShapeSet12);
        assertTrue(boolean13 == false, "'" + boolean13 + "' != '" + false + "'");
        assertNotNull(wildcardClass15);
        assertNotNull(wildcardClassList18);
        assertTrue(int19 == 1, "'" + int19 + "' != '" + 1 + "'");
        assertNotNull(wildcardResultShapeSet20);
        assertTrue(boolean21 == false, "'" + boolean21 + "' != '" + false + "'");
        assertNotNull(wildcardResultShapeList22);
        assertNotNull(wildcardClass24);
        assertNotNull(objResultShape27);
        assertNotNull(wildcardResultShapeList28);
        assertNotNull(wildcardClass30);
        assertNotNull(wildcardClass35);
        assertNotNull(wildcardClassList38);
        assertTrue(int39 == 1, "'" + int39 + "' != '" + 1 + "'");
        assertNotNull(wildcardResultShapeList40);
        assertNull(str41);
        assertNotNull(wildcardClassList42);
        assertNotNull(objArray44);
        assertEquals(Arrays.deepToString(objArray44), "[null, 100, [class java.lang.Object], 10.0]");
        assertEquals(Arrays.toString(objArray44), "[null, 100, [class java.lang.Object], 10.0]");
        assertNotNull(wildcardClass46);
        assertNotNull(wildcardClassList49);
        assertNotNull(wildcardClass51);
        assertNotNull(classArray55);
        assertArrayEquals(classArray55, new Class[] { Object.class });
        assertNotNull(wildcardClassArray56);
        assertArrayEquals(wildcardClassArray56, new Class[] { Object.class });
        assertNotNull(objResultShape59);
        assertNotNull(strArray62);
        assertArrayEquals(strArray62, new String[] { "hi!", "Object{Object}" });
    }

    // Costruzione | length pari a uno in assenza di figli e con strategia nulla.
    @Test
    public void r1s1_test232() throws Throwable {
        Object obj0 = new Object();
        Class<?> wildcardClass1 = obj0.getClass();
        FillStrategy<Object> objFillStrategy2 = null;
        ResultShape<Object> objResultShape3 = new ResultShape<Object>((Class<Object>) wildcardClass1, objFillStrategy2);
        int int4 = objResultShape3.length();
        assertNotNull(wildcardClass1);
        assertTrue(int4 == 1, "'" + int4 + "' != '" + 1 + "'");
    }

    // Costruzione | Tipo e strategia nulli nel costruttore a tre argomenti.
    @Test
    public void r1s1_test304() throws Throwable {
        Class<Class<?>[]> wildcardClassArrayClass0 = null;
        FillStrategy<Class<?>[]> wildcardClassArrayFillStrategy1 = null;
        try {
            ResultShape<Class<?>[]> wildcardClassArrayResultShape3 = new ResultShape<Class<?>[]>(wildcardClassArrayClass0,
                    wildcardClassArrayFillStrategy1, false);
            fail("Expected exception of type java.lang.NullPointerException; message: null");
        } catch (NullPointerException e) {
        }
    }

    // Costruzione | getCompositeTypes e isCompound su una primitiva.
    @Test
    public void r1s1_test412() throws Throwable {
        Object obj0 = new Object();
        Class<?> wildcardClass1 = obj0.getClass();
        FillStrategy<Object> objFillStrategy2 = null;
        ResultShape<Object> objResultShape3 = new ResultShape<Object>((Class<Object>) wildcardClass1, objFillStrategy2);
        List<Class<?>> wildcardClassList4 = objResultShape3.getTypes();
        Class<Object> objClass5 = objResultShape3.getType();
        FillStrategy<Object> objFillStrategy6 = null;
        ResultShape<Object> objResultShape7 = new ResultShape<Object>(objClass5, objFillStrategy6);
        FillStrategy<Object> objFillStrategy8 = null;
        ResultShape<Object> objResultShape10 = new ResultShape<Object>(objClass5, objFillStrategy8, true);
        FillStrategy<Object> objFillStrategy11 = null;
        ResultShape<Object> objResultShape13 = new ResultShape<Object>(objClass5, objFillStrategy11, true);
        List<Class<?>> wildcardClassList14 = objResultShape13.getCompositeTypes();
        boolean boolean15 = objResultShape13.isCompound();
        assertNotNull(wildcardClass1);
        assertNotNull(wildcardClassList4);
        assertNotNull(objClass5);
        assertNotNull(wildcardClassList14);
        assertTrue(boolean15 == false, "'" + boolean15 + "' != '" + false + "'");
    }

    // Packing con eccezione | pack con array di alias vuoto.
    @Test
    public void r1s1_test414() throws Throwable {
        Object obj0 = new Object();
        Class<?> wildcardClass1 = obj0.getClass();
        FillStrategy<Object> objFillStrategy2 = null;
        ResultShape<Object> objResultShape3 = new ResultShape<Object>((Class<Object>) wildcardClass1, objFillStrategy2);
        List<Class<?>> wildcardClassList4 = objResultShape3.getTypes();
        int int5 = objResultShape3.argLength();
        boolean boolean6 = objResultShape3.isCompound();
        int int7 = objResultShape3.argLength();
        boolean boolean8 = objResultShape3.isPrimitive();
        boolean boolean9 = objResultShape3.isPrimitive();
        Object obj10 = new Object();
        Class<?> wildcardClass11 = obj10.getClass();
        FillStrategy<Object> objFillStrategy12 = null;
        ResultShape<Object> objResultShape13 = new ResultShape<Object>((Class<Object>) wildcardClass11, objFillStrategy12);
        List<Class<?>> wildcardClassList14 = objResultShape13.getTypes();
        boolean boolean15 = objResultShape13.isCompound();
        Object obj16 = new Object();
        Class<?> wildcardClass17 = obj16.getClass();
        Object obj18 = new Object();
        Class<?> wildcardClass19 = obj18.getClass();
        FillStrategy<Object> objFillStrategy20 = null;
        ResultShape<Object> objResultShape21 = new ResultShape<Object>((Class<Object>) wildcardClass19, objFillStrategy20);
        FillStrategy<Object> objFillStrategy22 = null;
        ResultShape<Object> objResultShape23 = new ResultShape<Object>((Class<Object>) wildcardClass19, objFillStrategy22);
        Object obj24 = new Object();
        Class<?> wildcardClass25 = obj24.getClass();
        FillStrategy<Object> objFillStrategy26 = null;
        ResultShape<Object> objResultShape27 = new ResultShape<Object>((Class<Object>) wildcardClass25, objFillStrategy26);
        Object obj28 = new Object();
        Class<?> wildcardClass29 = obj28.getClass();
        FillStrategy<Object> objFillStrategy30 = null;
        ResultShape<Object> objResultShape31 = new ResultShape<Object>((Class<Object>) wildcardClass29, objFillStrategy30);
        List<Class<?>> wildcardClassList32 = objResultShape31.getTypes();
        Class<Object> objClass33 = objResultShape31.getType();
        boolean boolean34 = objResultShape31.isPrimitive();
        Class<?> wildcardClass35 = objResultShape31.getClass();
        Class[] classArray37 = new Class[4];
        @SuppressWarnings("unchecked")
        Class<?>[] wildcardClassArray38 = (Class<?>[]) classArray37;
        wildcardClassArray38[0] = wildcardClass17;
        wildcardClassArray38[1] = wildcardClass19;
        wildcardClassArray38[2] = wildcardClass25;
        wildcardClassArray38[3] = wildcardClass35;
        ResultShape<Object> objResultShape47 = objResultShape13.add(wildcardClassArray38);
        Object obj48 = new Object();
        Class<?> wildcardClass49 = obj48.getClass();
        FillStrategy<Object> objFillStrategy50 = null;
        ResultShape<Object> objResultShape51 = new ResultShape<Object>((Class<Object>) wildcardClass49, objFillStrategy50);
        List<Class<?>> wildcardClassList52 = objResultShape51.getTypes();
        Class<Object> objClass53 = objResultShape51.getType();
        FillStrategy<Object> objFillStrategy54 = null;
        ResultShape<Object> objResultShape55 = new ResultShape<Object>(objClass53, objFillStrategy54);
        int int56 = objResultShape55.length();
        Object obj57 = new Object();
        Class<?> wildcardClass58 = obj57.getClass();
        FillStrategy<Object> objFillStrategy59 = null;
        ResultShape<Object> objResultShape60 = new ResultShape<Object>((Class<Object>) wildcardClass58, objFillStrategy59);
        List<Class<?>> wildcardClassList61 = objResultShape60.getTypes();
        Object obj62 = new Object();
        Class<?> wildcardClass63 = obj62.getClass();
        FillStrategy<Object> objFillStrategy64 = null;
        ResultShape<Object> objResultShape65 = new ResultShape<Object>((Class<Object>) wildcardClass63, objFillStrategy64);
        Class[] classArray67 = new Class[1];
        @SuppressWarnings("unchecked")
        Class<?>[] wildcardClassArray68 = (Class<?>[]) classArray67;
        wildcardClassArray68[0] = wildcardClass63;
        ResultShape<Object> objResultShape71 = objResultShape60.add(wildcardClassArray68);
        ResultShape<Object> objResultShape72 = objResultShape55.add(wildcardClassArray68);
        String[] strArray73 = new String[] {};
        try {
            Object obj74 = objResultShape3.pack((Object[]) wildcardClassArray38, wildcardClassArray68, strArray73);
            fail("Expected exception of type java.lang.ArrayIndexOutOfBoundsException; message: Index 0 out of bounds for length 0");
        } catch (ArrayIndexOutOfBoundsException e) {
        }
        assertNotNull(wildcardClass1);
        assertNotNull(wildcardClassList4);
        assertTrue(int5 == 1, "'" + int5 + "' != '" + 1 + "'");
        assertTrue(boolean6 == true, "'" + boolean6 + "' != '" + true + "'");
        assertTrue(int7 == 1, "'" + int7 + "' != '" + 1 + "'");
        assertTrue(boolean8 == false, "'" + boolean8 + "' != '" + false + "'");
        assertTrue(boolean9 == false, "'" + boolean9 + "' != '" + false + "'");
        assertNotNull(wildcardClass11);
        assertNotNull(wildcardClassList14);
        assertTrue(boolean15 == true, "'" + boolean15 + "' != '" + true + "'");
        assertNotNull(wildcardClass17);
        assertNotNull(wildcardClass19);
        assertNotNull(wildcardClass25);
        assertNotNull(wildcardClass29);
        assertNotNull(wildcardClassList32);
        assertNotNull(objClass33);
        assertTrue(boolean34 == false, "'" + boolean34 + "' != '" + false + "'");
        assertNotNull(wildcardClass35);
        assertNotNull(classArray37);
        assertArrayEquals(classArray37, new Class[] { Object.class, Object.class, Object.class, ResultShape.class });
        assertNotNull(wildcardClassArray38);
        assertArrayEquals(wildcardClassArray38, new Class[] { Object.class, Object.class, Object.class, ResultShape.class });
        assertNotNull(objResultShape47);
        assertNotNull(wildcardClass49);
        assertNotNull(wildcardClassList52);
        assertNotNull(objClass53);
        assertTrue(int56 == 1, "'" + int56 + "' != '" + 1 + "'");
        assertNotNull(wildcardClass58);
        assertNotNull(wildcardClassList61);
        assertNotNull(wildcardClass63);
        assertNotNull(classArray67);
        assertArrayEquals(classArray67, new Class[] { Object.class });
        assertNotNull(wildcardClassArray68);
        assertArrayEquals(wildcardClassArray68, new Class[] { Object.class });
        assertNotNull(objResultShape71);
        assertNotNull(objResultShape72);
        assertNotNull(strArray73);
        assertArrayEquals(strArray73, new String[] {});
    }

    // Packing con risultato | Array di tre elementi controllato con toString e deepToString.
    @Test
    public void r2s0_test026() throws Throwable {
        ResultShape<Object[]> objArrayResultShape0 = ResultShapeInputs.flat();
        ResultShape<Object[]> objArrayResultShape1 = ResultShapeInputs.flat();
        boolean boolean2 = objArrayResultShape0.isParent(objArrayResultShape1);
        ResultShape<Object[]> objArrayResultShape3 = ResultShapeInputs.flat();
        boolean boolean4 = objArrayResultShape3.isNesting();
        Class<Object[]> objArrayClass5 = objArrayResultShape3.getType();
        ResultShape<Object[]> objArrayResultShape6 = new ResultShape<Object[]>(objArrayClass5);
        ResultShape<Object[]> objArrayResultShape7 = objArrayResultShape0.nest(objArrayResultShape6);
        Class<Object[]> objArrayClass8 = objArrayResultShape0.getType();
        ResultShape<Object[]> objArrayResultShape9 = ResultShapeInputs.flat();
        boolean boolean10 = objArrayResultShape9.isNesting();
        ResultShape<Object[]> objArrayResultShape12 = objArrayResultShape9.setAlias("Object[]{String, Integer, String}");
        ResultShape<Object[]> objArrayResultShape14 = objArrayResultShape9.setAlias("Object[]{String, Integer, String}");
        ResultShape<Object[]> objArrayResultShape15 = objArrayResultShape0.nest(objArrayResultShape9);
        ResultShape<Object[]> objArrayResultShape16 = ResultShapeInputs.flat();
        ResultShape<Object[]> objArrayResultShape17 = ResultShapeInputs.flat();
        boolean boolean18 = objArrayResultShape16.isParent(objArrayResultShape17);
        ResultShape<Object[]> objArrayResultShape19 = ResultShapeInputs.flat();
        boolean boolean20 = objArrayResultShape19.isNesting();
        Class<Object[]> objArrayClass21 = objArrayResultShape19.getType();
        ResultShape<Object[]> objArrayResultShape22 = new ResultShape<Object[]>(objArrayClass21);
        ResultShape<Object[]> objArrayResultShape23 = objArrayResultShape16.nest(objArrayResultShape22);
        boolean boolean24 = objArrayResultShape16.isCompound();
        ResultShape<Object[]> objArrayResultShape25 = ResultShapeInputs.flat();
        Class[] classArray27 = new Class[0];
        @SuppressWarnings("unchecked")
        Class<?>[] wildcardClassArray28 = (Class<?>[]) classArray27;
        ResultShape<Object[]> objArrayResultShape29 = objArrayResultShape25.add((Class<?>[]) classArray27);
        ResultShape<Object[]> objArrayResultShape33 = ResultShapeInputs.flat();
        ResultShape<Object[]> objArrayResultShape34 = ResultShapeInputs.flat();
        boolean boolean35 = objArrayResultShape33.isParent(objArrayResultShape34);
        ResultShape<Object[]> objArrayResultShape36 = ResultShapeInputs.flat();
        boolean boolean37 = objArrayResultShape36.isNesting();
        Class<Object[]> objArrayClass38 = objArrayResultShape36.getType();
        ResultShape<Object[]> objArrayResultShape39 = new ResultShape<Object[]>(objArrayClass38);
        ResultShape<Object[]> objArrayResultShape40 = objArrayResultShape33.nest(objArrayResultShape39);
        ResultShape<Object[]> objArrayResultShape42 = ResultShapeInputs.flat();
        Class[] classArray44 = new Class[0];
        @SuppressWarnings("unchecked")
        Class<?>[] wildcardClassArray45 = (Class<?>[]) classArray44;
        ResultShape<Object[]> objArrayResultShape46 = objArrayResultShape42.add((Class<?>[]) classArray44);
        String str47 = objArrayResultShape46.toString();
        ResultShape<Object[]> objArrayResultShape48 = ResultShapeInputs.flat();
        Class[] classArray50 = new Class[0];
        @SuppressWarnings("unchecked")
        Class<?>[] wildcardClassArray51 = (Class<?>[]) classArray50;
        ResultShape<Object[]> objArrayResultShape52 = objArrayResultShape48.add((Class<?>[]) classArray50);
        boolean boolean53 = objArrayResultShape46.isParent(objArrayResultShape48);
        int int54 = objArrayResultShape48.argLength();
        Object[] objArray55 = new Object[] { (short) -1, 100L, (byte) 0, objArrayResultShape39, (-1.0f), int54 };
        ResultShape<ResultShapeInputs.Fields> fieldsResultShape56 = ResultShapeInputs.byMap();
        Class<?> wildcardClass57 = fieldsResultShape56.getClass();
        ResultShape<ResultShapeInputs.Fields> fieldsResultShape58 = ResultShapeInputs.byMap();
        Class<?> wildcardClass59 = fieldsResultShape58.getClass();
        ResultShape<Object[]> objArrayResultShape60 = ResultShapeInputs.flat();
        Class[] classArray62 = new Class[0];
        @SuppressWarnings("unchecked")
        Class<?>[] wildcardClassArray63 = (Class<?>[]) classArray62;
        ResultShape<Object[]> objArrayResultShape64 = objArrayResultShape60.add((Class<?>[]) classArray62);
        String str65 = objArrayResultShape64.toString();
        ResultShape<Object[]> objArrayResultShape66 = ResultShapeInputs.flat();
        Class[] classArray68 = new Class[0];
        @SuppressWarnings("unchecked")
        Class<?>[] wildcardClassArray69 = (Class<?>[]) classArray68;
        ResultShape<Object[]> objArrayResultShape70 = objArrayResultShape66.add((Class<?>[]) classArray68);
        boolean boolean71 = objArrayResultShape64.isParent(objArrayResultShape66);
        FillStrategy<Object[]> objArrayFillStrategy72 = objArrayResultShape66.getStrategy();
        boolean boolean73 = objArrayResultShape66.isPrimitive();
        Class<?> wildcardClass74 = objArrayResultShape66.getClass();
        Class[] classArray76 = new Class[3];
        @SuppressWarnings("unchecked")
        Class<?>[] wildcardClassArray77 = (Class<?>[]) classArray76;
        wildcardClassArray77[0] = wildcardClass57;
        wildcardClassArray77[1] = wildcardClass59;
        wildcardClassArray77[2] = wildcardClass74;
        String[] strArray88 = new String[] { "", "hi!", "Object[]{String, Integer, String}", "Object[]{String, Integer, String}" };
        Object[] objArray89 = objArrayResultShape29.pack(objArray55, wildcardClassArray77, strArray88);
        ResultShape<Object[]> objArrayResultShape90 = objArrayResultShape16.add(wildcardClassArray77);
        ResultShape<Object[]> objArrayResultShape91 = objArrayResultShape0.add(wildcardClassArray77);
        Class<?> wildcardClass92 = wildcardClassArray77.getClass();
        assertNotNull(objArrayResultShape0);
        assertNotNull(objArrayResultShape1);
        assertTrue(boolean2 == false, "'" + boolean2 + "' != '" + false + "'");
        assertNotNull(objArrayResultShape3);
        assertTrue(boolean4 == false, "'" + boolean4 + "' != '" + false + "'");
        assertNotNull(objArrayClass5);
        assertNotNull(objArrayResultShape7);
        assertNotNull(objArrayClass8);
        assertNotNull(objArrayResultShape9);
        assertTrue(boolean10 == false, "'" + boolean10 + "' != '" + false + "'");
        assertNotNull(objArrayResultShape12);
        assertNotNull(objArrayResultShape14);
        assertNotNull(objArrayResultShape15);
        assertNotNull(objArrayResultShape16);
        assertNotNull(objArrayResultShape17);
        assertTrue(boolean18 == false, "'" + boolean18 + "' != '" + false + "'");
        assertNotNull(objArrayResultShape19);
        assertTrue(boolean20 == false, "'" + boolean20 + "' != '" + false + "'");
        assertNotNull(objArrayClass21);
        assertNotNull(objArrayResultShape23);
        assertTrue(boolean24 == true, "'" + boolean24 + "' != '" + true + "'");
        assertNotNull(objArrayResultShape25);
        assertNotNull(classArray27);
        assertArrayEquals(classArray27, new Class[] {});
        assertNotNull(wildcardClassArray28);
        assertArrayEquals(wildcardClassArray28, new Class[] {});
        assertNotNull(objArrayResultShape29);
        assertNotNull(objArrayResultShape33);
        assertNotNull(objArrayResultShape34);
        assertTrue(boolean35 == false, "'" + boolean35 + "' != '" + false + "'");
        assertNotNull(objArrayResultShape36);
        assertTrue(boolean37 == false, "'" + boolean37 + "' != '" + false + "'");
        assertNotNull(objArrayClass38);
        assertNotNull(objArrayResultShape40);
        assertNotNull(objArrayResultShape42);
        assertNotNull(classArray44);
        assertArrayEquals(classArray44, new Class[] {});
        assertNotNull(wildcardClassArray45);
        assertArrayEquals(wildcardClassArray45, new Class[] {});
        assertNotNull(objArrayResultShape46);
        assertEquals(str47, "Object[]{String, Integer, String}", "'" + str47 + "' != '" + "Object[]{String, Integer, String}" + "'");
        assertNotNull(objArrayResultShape48);
        assertNotNull(classArray50);
        assertArrayEquals(classArray50, new Class[] {});
        assertNotNull(wildcardClassArray51);
        assertArrayEquals(wildcardClassArray51, new Class[] {});
        assertNotNull(objArrayResultShape52);
        assertTrue(boolean53 == false, "'" + boolean53 + "' != '" + false + "'");
        assertTrue(int54 == 3, "'" + int54 + "' != '" + 3 + "'");
        assertNotNull(objArray55);
        assertEquals(Arrays.deepToString(objArray55), "[-1, 100, 0, Object[], -1.0, 3]");
        assertEquals(Arrays.toString(objArray55), "[-1, 100, 0, Object[], -1.0, 3]");
        assertNotNull(fieldsResultShape56);
        assertNotNull(wildcardClass57);
        assertNotNull(fieldsResultShape58);
        assertNotNull(wildcardClass59);
        assertNotNull(objArrayResultShape60);
        assertNotNull(classArray62);
        assertArrayEquals(classArray62, new Class[] {});
        assertNotNull(wildcardClassArray63);
        assertArrayEquals(wildcardClassArray63, new Class[] {});
        assertNotNull(objArrayResultShape64);
        assertEquals(str65, "Object[]{String, Integer, String}", "'" + str65 + "' != '" + "Object[]{String, Integer, String}" + "'");
        assertNotNull(objArrayResultShape66);
        assertNotNull(classArray68);
        assertArrayEquals(classArray68, new Class[] {});
        assertNotNull(wildcardClassArray69);
        assertArrayEquals(wildcardClassArray69, new Class[] {});
        assertNotNull(objArrayResultShape70);
        assertTrue(boolean71 == false, "'" + boolean71 + "' != '" + false + "'");
        assertNotNull(objArrayFillStrategy72);
        assertTrue(boolean73 == false, "'" + boolean73 + "' != '" + false + "'");
        assertNotNull(wildcardClass74);
        assertNotNull(classArray76);
        assertArrayEquals(classArray76, new Class[] { ResultShape.class, ResultShape.class, ResultShape.class });
        assertNotNull(wildcardClassArray77);
        assertArrayEquals(wildcardClassArray77, new Class[] { ResultShape.class, ResultShape.class, ResultShape.class });
        assertNotNull(strArray88);
        assertArrayEquals(strArray88, new String[] { "", "hi!", "Object[]{String, Integer, String}", "Object[]{String, Integer, String}" });
        assertNotNull(objArray89);
        assertEquals(Arrays.deepToString(objArray89), "[-1, 100, 0]");
        assertEquals(Arrays.toString(objArray89), "[-1, 100, 0]");
        assertNotNull(objArrayResultShape90);
        assertNotNull(objArrayResultShape91);
        assertNotNull(wildcardClass92);
    }

    // Costruzione | Tentativo di costruire una shape primitiva per un array.
    @Test
    public void r2s0_test108() throws Throwable {
        ResultShape<Object[]> objArrayResultShape0 = ResultShapeInputs.flat();
        boolean boolean1 = objArrayResultShape0.isNesting();
        Class<Object[]> objArrayClass2 = objArrayResultShape0.getType();
        ResultShape<Object[]> objArrayResultShape3 = new ResultShape<Object[]>(objArrayClass2);
        try {
            ResultShape<Object[]> objArrayResultShape5 = new ResultShape<Object[]>(objArrayClass2, true);
            fail("Expected exception of type java.lang.IllegalArgumentException; message: Object[] can not be primitive shape");
        } catch (IllegalArgumentException e) {
        }
        assertNotNull(objArrayResultShape0);
        assertTrue(boolean1 == false, "'" + boolean1 + "' != '" + false + "'");
        assertNotNull(objArrayClass2);
    }

    // Proprietà | Due scritture e due letture dello stesso alias con verifica del testo.
    @Test
    public void r2s0_test176() throws Throwable {
        ResultShape<Object[]> objArrayResultShape0 = ResultShapeInputs.flat();
        boolean boolean1 = objArrayResultShape0.isNesting();
        ResultShape<Object[]> objArrayResultShape3 = objArrayResultShape0.setAlias("Object[]{String, Integer, String}");
        ResultShape<Object[]> objArrayResultShape5 = objArrayResultShape0.setAlias("Object[]{String, Integer, String}");
        String str6 = objArrayResultShape5.getAlias();
        String str7 = objArrayResultShape5.getAlias();
        assertNotNull(objArrayResultShape0);
        assertTrue(boolean1 == false, "'" + boolean1 + "' != '" + false + "'");
        assertNotNull(objArrayResultShape3);
        assertNotNull(objArrayResultShape5);
        assertEquals(str6, "Object[]{String, Integer, String}", "'" + str6 + "' != '" + "Object[]{String, Integer, String}" + "'");
        assertEquals(str7, "Object[]{String, Integer, String}", "'" + str7 + "' != '" + "Object[]{String, Integer, String}" + "'");
    }

    // Struttura | add vuoto su struttura piatta con controllo di lunghezza e stato.
    @Test
    public void r2s0_test322() throws Throwable {
        ResultShape<Object[]> objArrayResultShape0 = ResultShapeInputs.flat();
        Class[] classArray2 = new Class[0];
        @SuppressWarnings("unchecked")
        Class<?>[] wildcardClassArray3 = (Class<?>[]) classArray2;
        ResultShape<Object[]> objArrayResultShape4 = objArrayResultShape0.add((Class<?>[]) classArray2);
        boolean boolean5 = objArrayResultShape4.isNesting();
        String str6 = objArrayResultShape4.getAlias();
        int int7 = objArrayResultShape4.length();
        boolean boolean8 = objArrayResultShape4.isPrimitive();
        assertNotNull(objArrayResultShape0);
        assertNotNull(classArray2);
        assertArrayEquals(classArray2, new Class[] {});
        assertNotNull(wildcardClassArray3);
        assertArrayEquals(wildcardClassArray3, new Class[] {});
        assertNotNull(objArrayResultShape4);
        assertTrue(boolean5 == false, "'" + boolean5 + "' != '" + false + "'");
        assertNull(str6);
        assertTrue(int7 == 3, "'" + int7 + "' != '" + 3 + "'");
        assertTrue(boolean8 == false, "'" + boolean8 + "' != '" + false + "'");
    }

    // Packing con risultato | Array esterno con un solo risultato annidato verificato con deepToString.
    @Test
    public void r2s0_test412() throws Throwable {
        ResultShape<Object[]> objArrayResultShape0 = ResultShapeInputs.flat();
        boolean boolean1 = objArrayResultShape0.isNesting();
        Class<Object[]> objArrayClass2 = objArrayResultShape0.getType();
        ResultShape<Object[]> objArrayResultShape3 = new ResultShape<Object[]>(objArrayClass2);
        ResultShape<Object[]> objArrayResultShape4 = ResultShapeInputs.flat();
        Class[] classArray6 = new Class[0];
        @SuppressWarnings("unchecked")
        Class<?>[] wildcardClassArray7 = (Class<?>[]) classArray6;
        ResultShape<Object[]> objArrayResultShape8 = objArrayResultShape4.add((Class<?>[]) classArray6);
        boolean boolean9 = objArrayResultShape8.isNesting();
        String str10 = objArrayResultShape8.getAlias();
        ResultShape<Object[]> objArrayResultShape11 = objArrayResultShape3.nest(objArrayResultShape8);
        int int12 = objArrayResultShape11.length();
        ResultShape<Object[]> objArrayResultShape13 = ResultShapeInputs.flat();
        Class[] classArray15 = new Class[0];
        @SuppressWarnings("unchecked")
        Class<?>[] wildcardClassArray16 = (Class<?>[]) classArray15;
        ResultShape<Object[]> objArrayResultShape17 = objArrayResultShape13.add((Class<?>[]) classArray15);
        Set<ResultShape<?>> wildcardResultShapeSet18 = objArrayResultShape13.getParents();
        ResultShape<Object[]> objArrayResultShape20 = ResultShapeInputs.flat();
        boolean boolean21 = objArrayResultShape20.isNesting();
        ResultShape<Object[]> objArrayResultShape23 = objArrayResultShape20.setAlias("Object[]{String, Integer, String}");
        List<ResultShape<?>> wildcardResultShapeList24 = objArrayResultShape20.getChildren();
        Object[] objArray26 = new Object[] { objArrayResultShape13, (short) 10, wildcardResultShapeList24, (short) -1 };
        Class<?>[] wildcardClassArray27 = ResultShapeInputs.types();
        String[] strArray28 = ResultShapeInputs.aliases();
        Object[] objArray29 = objArrayResultShape11.pack(objArray26, wildcardClassArray27, strArray28);
        Class<?> wildcardClass30 = wildcardClassArray27.getClass();
        assertNotNull(objArrayResultShape0);
        assertTrue(boolean1 == false, "'" + boolean1 + "' != '" + false + "'");
        assertNotNull(objArrayClass2);
        assertNotNull(objArrayResultShape4);
        assertNotNull(classArray6);
        assertArrayEquals(classArray6, new Class[] {});
        assertNotNull(wildcardClassArray7);
        assertArrayEquals(wildcardClassArray7, new Class[] {});
        assertNotNull(objArrayResultShape8);
        assertTrue(boolean9 == false, "'" + boolean9 + "' != '" + false + "'");
        assertNull(str10);
        assertNotNull(objArrayResultShape11);
        assertTrue(int12 == 1, "'" + int12 + "' != '" + 1 + "'");
        assertNotNull(objArrayResultShape13);
        assertNotNull(classArray15);
        assertArrayEquals(classArray15, new Class[] {});
        assertNotNull(wildcardClassArray16);
        assertArrayEquals(wildcardClassArray16, new Class[] {});
        assertNotNull(objArrayResultShape17);
        assertNotNull(wildcardResultShapeSet18);
        assertNotNull(objArrayResultShape20);
        assertTrue(boolean21 == false, "'" + boolean21 + "' != '" + false + "'");
        assertNotNull(objArrayResultShape23);
        assertNotNull(wildcardResultShapeList24);
        assertNotNull(objArray26);
        assertEquals(Arrays.deepToString(objArray26), "[Object[]{String, Integer, String}, 10, [String, Integer, String], -1]");
        assertEquals(Arrays.toString(objArray26), "[Object[]{String, Integer, String}, 10, [String, Integer, String], -1]");
        assertNotNull(wildcardClassArray27);
        assertArrayEquals(wildcardClassArray27, new Class[] { String.class, Integer.class, String.class });
        assertNotNull(strArray28);
        assertArrayEquals(strArray28, new String[] { "name", "age", "surname" });
        assertNotNull(objArray29);
        assertEquals(Arrays.deepToString(objArray29), "[[Object[]{String, Integer, String}, 10, [String, Integer, String]]]");
        assertNotNull(wildcardClass30);
    }

    // Packing con eccezione | RuntimeException nella strategia Bean con input generati.
    @Test
    public void r2s1_test005() throws Throwable {
        ResultShape<ResultShapeInputs.Student> studentResultShape0 = ResultShapeInputs.bean();
        ResultShape<ResultShapeInputs.Student> studentResultShape1 = ResultShapeInputs.bean();
        boolean boolean2 = studentResultShape0.isParent(studentResultShape1);
        int int3 = studentResultShape0.argLength();
        Object[] objArray10 = new Object[] { 100.0f, 'a', 3, (-1), 0.0d, "" };
        ResultShape<ResultShapeInputs.Student> studentResultShape11 = ResultShapeInputs.bean();
        ResultShape<ResultShapeInputs.Student> studentResultShape12 = ResultShapeInputs.bean();
        boolean boolean13 = studentResultShape11.isParent(studentResultShape12);
        int int14 = studentResultShape11.argLength();
        Class<?> wildcardClass15 = studentResultShape11.getClass();
        ResultShape<ResultShapeInputs.Student> studentResultShape16 = ResultShapeInputs.bean();
        ResultShape<ResultShapeInputs.Student> studentResultShape17 = ResultShapeInputs.bean();
        boolean boolean18 = studentResultShape16.isParent(studentResultShape17);
        int int19 = studentResultShape16.argLength();
        Class<?> wildcardClass20 = studentResultShape16.getClass();
        ResultShape<ResultShapeInputs.Student> studentResultShape21 = ResultShapeInputs.bean();
        ResultShape<ResultShapeInputs.Student> studentResultShape22 = ResultShapeInputs.bean();
        boolean boolean23 = studentResultShape21.isParent(studentResultShape22);
        int int24 = studentResultShape21.argLength();
        Class<?> wildcardClass25 = studentResultShape21.getClass();
        ResultShape<ResultShapeInputs.Student> studentResultShape26 = ResultShapeInputs.bean();
        ResultShape<ResultShapeInputs.Student> studentResultShape27 = ResultShapeInputs.bean();
        boolean boolean28 = studentResultShape26.isParent(studentResultShape27);
        int int29 = studentResultShape26.argLength();
        Class<?> wildcardClass30 = studentResultShape26.getClass();
        ResultShape<ResultShapeInputs.Student> studentResultShape31 = ResultShapeInputs.bean();
        ResultShape<ResultShapeInputs.Student> studentResultShape32 = ResultShapeInputs.bean();
        boolean boolean33 = studentResultShape31.isParent(studentResultShape32);
        int int34 = studentResultShape31.argLength();
        Class<?> wildcardClass35 = studentResultShape31.getClass();
        Class[] classArray37 = new Class[5];
        @SuppressWarnings("unchecked")
        Class<?>[] wildcardClassArray38 = (Class<?>[]) classArray37;
        wildcardClassArray38[0] = wildcardClass15;
        wildcardClassArray38[1] = wildcardClass20;
        wildcardClassArray38[2] = wildcardClass25;
        wildcardClassArray38[3] = wildcardClass30;
        wildcardClassArray38[4] = wildcardClass35;
        String[] strArray52 = new String[] { "hi!", "", "" };
        try {
            ResultShapeInputs.Student student53 = studentResultShape0.pack(objArray10, wildcardClassArray38, strArray52);
            fail("Expected exception of type java.lang.RuntimeException; message: Error while filling data with JavaBean "
                    + "strategy. The error occurred while invoking bean method \"null\" with input argument \"100\" of types "
                    + "\"class java.lang.String\". See nested exception for details.");
        } catch (RuntimeException e) {
        }
        assertNotNull(studentResultShape0);
        assertNotNull(studentResultShape1);
        assertTrue(boolean2 == false, "'" + boolean2 + "' != '" + false + "'");
        assertTrue(int3 == 3, "'" + int3 + "' != '" + 3 + "'");
        assertNotNull(objArray10);
        assertEquals(Arrays.deepToString(objArray10), "[100.0, a, 3, -1, 0.0, ]");
        assertEquals(Arrays.toString(objArray10), "[100.0, a, 3, -1, 0.0, ]");
        assertNotNull(studentResultShape11);
        assertNotNull(studentResultShape12);
        assertTrue(boolean13 == false, "'" + boolean13 + "' != '" + false + "'");
        assertTrue(int14 == 3, "'" + int14 + "' != '" + 3 + "'");
        assertNotNull(wildcardClass15);
        assertNotNull(studentResultShape16);
        assertNotNull(studentResultShape17);
        assertTrue(boolean18 == false, "'" + boolean18 + "' != '" + false + "'");
        assertTrue(int19 == 3, "'" + int19 + "' != '" + 3 + "'");
        assertNotNull(wildcardClass20);
        assertNotNull(studentResultShape21);
        assertNotNull(studentResultShape22);
        assertTrue(boolean23 == false, "'" + boolean23 + "' != '" + false + "'");
        assertTrue(int24 == 3, "'" + int24 + "' != '" + 3 + "'");
        assertNotNull(wildcardClass25);
        assertNotNull(studentResultShape26);
        assertNotNull(studentResultShape27);
        assertTrue(boolean28 == false, "'" + boolean28 + "' != '" + false + "'");
        assertTrue(int29 == 3, "'" + int29 + "' != '" + 3 + "'");
        assertNotNull(wildcardClass30);
        assertNotNull(studentResultShape31);
        assertNotNull(studentResultShape32);
        assertTrue(boolean33 == false, "'" + boolean33 + "' != '" + false + "'");
        assertTrue(int34 == 3, "'" + int34 + "' != '" + 3 + "'");
        assertNotNull(wildcardClass35);
        assertNotNull(classArray37);
        assertArrayEquals(classArray37, new Class[] { ResultShape.class, ResultShape.class, ResultShape.class, ResultShape.class,
                ResultShape.class });
        assertNotNull(wildcardClassArray38);
        assertArrayEquals(wildcardClassArray38, new Class[] { ResultShape.class, ResultShape.class, ResultShape.class, ResultShape.class,
                ResultShape.class });
        assertNotNull(strArray52);
        assertArrayEquals(strArray52, new String[] { "hi!", "", "" });
    }

    // Struttura | add con array di classi nullo.
    @Test
    public void r2s1_test034() throws Throwable {
        ResultShape<ResultShapeInputs.Student> studentResultShape0 = ResultShapeInputs.bean();
        ResultShape<ResultShapeInputs.Student> studentResultShape1 = ResultShapeInputs.bean();
        boolean boolean2 = studentResultShape0.isParent(studentResultShape1);
        boolean boolean3 = studentResultShape1.isCompound();
        String str4 = studentResultShape1.getAlias();
        Class<?>[] wildcardClassArray5 = null;
        try {
            ResultShape<ResultShapeInputs.Student> studentResultShape6 = studentResultShape1.add(wildcardClassArray5);
            fail("Expected exception of type java.lang.NullPointerException; message: Cannot read the array length because "
                    + "\"<local2>\" is null");
        } catch (NullPointerException e) {
        }
        assertNotNull(studentResultShape0);
        assertNotNull(studentResultShape1);
        assertTrue(boolean2 == false, "'" + boolean2 + "' != '" + false + "'");
        assertTrue(boolean3 == true, "'" + boolean3 + "' != '" + true + "'");
        assertNull(str4);
    }

    // Struttura | nest seguito da add sul figlio e verifica di isNested.
    @Test
    public void r2s1_test041() throws Throwable {
        ResultShape<ResultShapeInputs.Student> studentResultShape0 = ResultShapeInputs.byConstructor();
        Set<ResultShape<?>> wildcardResultShapeSet1 = studentResultShape0.getParents();
        ResultShape<ResultShapeInputs.Student> studentResultShape2 = ResultShapeInputs.bean();
        ResultShape<ResultShapeInputs.Student> studentResultShape3 = ResultShapeInputs.bean();
        boolean boolean4 = studentResultShape2.isParent(studentResultShape3);
        ResultShape<ResultShapeInputs.Student> studentResultShape5 = studentResultShape0.nest(studentResultShape3);
        Class<?>[] wildcardClassArray6 = ResultShapeInputs.types();
        ResultShape<ResultShapeInputs.Student> studentResultShape7 = studentResultShape3.add(wildcardClassArray6);
        boolean boolean8 = studentResultShape3.isNested();
        assertNotNull(studentResultShape0);
        assertNotNull(wildcardResultShapeSet1);
        assertNotNull(studentResultShape2);
        assertNotNull(studentResultShape3);
        assertTrue(boolean4 == false, "'" + boolean4 + "' != '" + false + "'");
        assertNotNull(studentResultShape5);
        assertNotNull(wildcardClassArray6);
        assertArrayEquals(wildcardClassArray6, new Class[] { String.class, Integer.class, String.class });
        assertNotNull(studentResultShape7);
        assertTrue(boolean8 == true, "'" + boolean8 + "' != '" + true + "'");
    }

    // Packing con eccezione | Dopo nest il Bean richiede sei valori e ne riceve quattro.
    @Test
    public void r2s1_test043() throws Throwable {
        ResultShape<ResultShapeInputs.Student> studentResultShape0 = ResultShapeInputs.bean();
        ResultShape<ResultShapeInputs.Student> studentResultShape1 = ResultShapeInputs.bean();
        boolean boolean2 = studentResultShape0.isParent(studentResultShape1);
        boolean boolean3 = studentResultShape1.isNesting();
        ResultShape<ResultShapeInputs.Student> studentResultShape5 = studentResultShape1.setAlias("");
        ResultShape<ResultShapeInputs.Student> studentResultShape6 = ResultShapeInputs.bean();
        ResultShape<ResultShapeInputs.Student> studentResultShape7 = ResultShapeInputs.bean();
        boolean boolean8 = studentResultShape6.isParent(studentResultShape7);
        FillStrategy<ResultShapeInputs.Student> studentFillStrategy9 = studentResultShape6.getStrategy();
        int int10 = studentResultShape6.length();
        Set<ResultShape<?>> wildcardResultShapeSet11 = studentResultShape6.getParents();
        ResultShape<ResultShapeInputs.Student> studentResultShape12 = studentResultShape5.nest(studentResultShape6);
        ResultShape<ResultShapeInputs.Student> studentResultShape13 = ResultShapeInputs.bean();
        ResultShape<ResultShapeInputs.Student> studentResultShape14 = ResultShapeInputs.bean();
        boolean boolean15 = studentResultShape13.isParent(studentResultShape14);
        FillStrategy<ResultShapeInputs.Student> studentFillStrategy16 = studentResultShape13.getStrategy();
        ResultShape<ResultShapeInputs.Student> studentResultShape17 = ResultShapeInputs.bean();
        List<Class<?>> wildcardClassList18 = studentResultShape17.getCompositeTypes();
        ResultShape<ResultShapeInputs.Student> studentResultShape19 = ResultShapeInputs.bean();
        ResultShape<ResultShapeInputs.Student> studentResultShape20 = ResultShapeInputs.bean();
        boolean boolean21 = studentResultShape19.isParent(studentResultShape20);
        boolean boolean22 = studentResultShape20.isCompound();
        List<Class<?>> wildcardClassList23 = studentResultShape20.getCompositeTypes();
        ResultShape<ResultShapeInputs.Student> studentResultShape24 = studentResultShape17.nest(studentResultShape20);
        ResultShape<ResultShapeInputs.Student> studentResultShape25 = ResultShapeInputs.bean();
        ResultShape<ResultShapeInputs.Student> studentResultShape26 = ResultShapeInputs.bean();
        boolean boolean27 = studentResultShape25.isParent(studentResultShape26);
        FillStrategy<ResultShapeInputs.Student> studentFillStrategy28 = studentResultShape25.getStrategy();
        int int29 = studentResultShape25.length();
        Set<ResultShape<?>> wildcardResultShapeSet30 = studentResultShape25.getParents();
        String str31 = studentResultShape25.toString();
        ResultShape<ResultShapeInputs.Student> studentResultShape32 = ResultShapeInputs.bean();
        List<Class<?>> wildcardClassList33 = studentResultShape32.getCompositeTypes();
        Object[] objArray34 = new Object[] { studentResultShape13, studentResultShape24, str31, wildcardClassList33 };
        ResultShape<ResultShapeInputs.Student> studentResultShape35 = ResultShapeInputs.bean();
        List<Class<?>> wildcardClassList36 = studentResultShape35.getCompositeTypes();
        FillStrategy<ResultShapeInputs.Student> studentFillStrategy37 = studentResultShape35.getStrategy();
        ResultShape<ResultShapeInputs.Student> studentResultShape38 = ResultShapeInputs.byConstructor();
        Class<?> wildcardClass39 = studentResultShape38.getClass();
        ResultShape<ResultShapeInputs.Student> studentResultShape40 = ResultShapeInputs.bean();
        ResultShape<ResultShapeInputs.Student> studentResultShape41 = ResultShapeInputs.bean();
        boolean boolean42 = studentResultShape40.isParent(studentResultShape41);
        int int43 = studentResultShape40.argLength();
        ResultShape<ResultShapeInputs.Student> studentResultShape45 = studentResultShape40.setAlias("");
        Class<?> wildcardClass46 = studentResultShape40.getClass();
        ResultShape<ResultShapeInputs.Student> studentResultShape47 = ResultShapeInputs.byConstructor();
        Set<ResultShape<?>> wildcardResultShapeSet48 = studentResultShape47.getParents();
        ResultShape<ResultShapeInputs.Student> studentResultShape49 = ResultShapeInputs.bean();
        ResultShape<ResultShapeInputs.Student> studentResultShape50 = ResultShapeInputs.bean();
        boolean boolean51 = studentResultShape49.isParent(studentResultShape50);
        ResultShape<ResultShapeInputs.Student> studentResultShape52 = studentResultShape47.nest(studentResultShape50);
        FillStrategy<ResultShapeInputs.Student> studentFillStrategy53 = studentResultShape50.getStrategy();
        Class<?> wildcardClass54 = studentFillStrategy53.getClass();
        ResultShape<ResultShapeInputs.Student> studentResultShape55 = ResultShapeInputs.bean();
        ResultShape<ResultShapeInputs.Student> studentResultShape56 = ResultShapeInputs.bean();
        boolean boolean57 = studentResultShape55.isParent(studentResultShape56);
        int int58 = studentResultShape55.argLength();
        ResultShape<ResultShapeInputs.Student> studentResultShape60 = studentResultShape55.setAlias("");
        Class<?> wildcardClass61 = studentResultShape55.getClass();
        ResultShape<ResultShapeInputs.Student> studentResultShape62 = ResultShapeInputs.byConstructor();
        Class<?> wildcardClass63 = studentResultShape62.getClass();
        Class[] classArray65 = new Class[5];
        @SuppressWarnings("unchecked")
        Class<?>[] wildcardClassArray66 = (Class<?>[]) classArray65;
        wildcardClassArray66[0] = wildcardClass39;
        wildcardClassArray66[1] = wildcardClass46;
        wildcardClassArray66[2] = wildcardClass54;
        wildcardClassArray66[3] = wildcardClass61;
        wildcardClassArray66[4] = wildcardClass63;
        ResultShape<ResultShapeInputs.Student> studentResultShape77 = studentResultShape35.add(wildcardClassArray66);
        String[] strArray78 = ResultShapeInputs.aliases();
        try {
            ResultShapeInputs.Student student79 = studentResultShape12.pack(objArray34, wildcardClassArray66, strArray78);
            fail("Expected exception of type java.lang.IndexOutOfBoundsException; message: 4 values are less than 6 argumenets "
                    + "required to pack Student{String, Integer, String, Student{String, Integer, String}}");
        } catch (IndexOutOfBoundsException e) {
        }
        assertNotNull(studentResultShape0);
        assertNotNull(studentResultShape1);
        assertTrue(boolean2 == false, "'" + boolean2 + "' != '" + false + "'");
        assertTrue(boolean3 == false, "'" + boolean3 + "' != '" + false + "'");
        assertNotNull(studentResultShape5);
        assertNotNull(studentResultShape6);
        assertNotNull(studentResultShape7);
        assertTrue(boolean8 == false, "'" + boolean8 + "' != '" + false + "'");
        assertNotNull(studentFillStrategy9);
        assertTrue(int10 == 3, "'" + int10 + "' != '" + 3 + "'");
        assertNotNull(wildcardResultShapeSet11);
        assertNotNull(studentResultShape12);
        assertNotNull(studentResultShape13);
        assertNotNull(studentResultShape14);
        assertTrue(boolean15 == false, "'" + boolean15 + "' != '" + false + "'");
        assertNotNull(studentFillStrategy16);
        assertNotNull(studentResultShape17);
        assertNotNull(wildcardClassList18);
        assertNotNull(studentResultShape19);
        assertNotNull(studentResultShape20);
        assertTrue(boolean21 == false, "'" + boolean21 + "' != '" + false + "'");
        assertTrue(boolean22 == true, "'" + boolean22 + "' != '" + true + "'");
        assertNotNull(wildcardClassList23);
        assertNotNull(studentResultShape24);
        assertNotNull(studentResultShape25);
        assertNotNull(studentResultShape26);
        assertTrue(boolean27 == false, "'" + boolean27 + "' != '" + false + "'");
        assertNotNull(studentFillStrategy28);
        assertTrue(int29 == 3, "'" + int29 + "' != '" + 3 + "'");
        assertNotNull(wildcardResultShapeSet30);
        assertEquals(str31, "Student{String, Integer, String}", "'" + str31 + "' != '" + "Student{String, Integer, String}" + "'");
        assertNotNull(studentResultShape32);
        assertNotNull(wildcardClassList33);
        assertNotNull(objArray34);
        assertEquals(Arrays.deepToString(objArray34), "[Student{String, Integer, String}, Student{String, Integer, String, "
                + "Student{String, Integer, String}}, Student{String, Integer, String}, [class java.lang.String, class "
                + "java.lang.Integer, class java.lang.String]]");
        assertEquals(Arrays.toString(objArray34), "[Student{String, Integer, String}, Student{String, Integer, String, "
                + "Student{String, Integer, String}}, Student{String, Integer, String}, [class java.lang.String, class "
                + "java.lang.Integer, class java.lang.String]]");
        assertNotNull(studentResultShape35);
        assertNotNull(wildcardClassList36);
        assertNotNull(studentFillStrategy37);
        assertNotNull(studentResultShape38);
        assertNotNull(wildcardClass39);
        assertNotNull(studentResultShape40);
        assertNotNull(studentResultShape41);
        assertTrue(boolean42 == false, "'" + boolean42 + "' != '" + false + "'");
        assertTrue(int43 == 3, "'" + int43 + "' != '" + 3 + "'");
        assertNotNull(studentResultShape45);
        assertNotNull(wildcardClass46);
        assertNotNull(studentResultShape47);
        assertNotNull(wildcardResultShapeSet48);
        assertNotNull(studentResultShape49);
        assertNotNull(studentResultShape50);
        assertTrue(boolean51 == false, "'" + boolean51 + "' != '" + false + "'");
        assertNotNull(studentResultShape52);
        assertNotNull(studentFillStrategy53);
        assertNotNull(wildcardClass54);
        assertNotNull(studentResultShape55);
        assertNotNull(studentResultShape56);
        assertTrue(boolean57 == false, "'" + boolean57 + "' != '" + false + "'");
        assertTrue(int58 == 3, "'" + int58 + "' != '" + 3 + "'");
        assertNotNull(studentResultShape60);
        assertNotNull(wildcardClass61);
        assertNotNull(studentResultShape62);
        assertNotNull(wildcardClass63);
        assertNotNull(classArray65);
        assertArrayEquals(classArray65, new Class[] { ResultShape.class, ResultShape.class, FillStrategy.Bean.class, ResultShape.class,
                ResultShape.class });
        assertNotNull(wildcardClassArray66);
        assertArrayEquals(wildcardClassArray66, new Class[] { ResultShape.class, ResultShape.class, FillStrategy.Bean.class,
                ResultShape.class, ResultShape.class });
        assertNotNull(studentResultShape77);
        assertNotNull(strArray78);
        assertArrayEquals(strArray78, new String[] { "name", "age", "surname" });
    }

    // Proprietà | Tre argomenti senza annidamento nel Bean.
    @Test
    public void r2s1_test058() throws Throwable {
        ResultShape<ResultShapeInputs.Student> studentResultShape0 = ResultShapeInputs.bean();
        int int1 = studentResultShape0.argLength();
        boolean boolean2 = studentResultShape0.isNesting();
        assertNotNull(studentResultShape0);
        assertTrue(int1 == 3, "'" + int1 + "' != '" + 3 + "'");
        assertTrue(boolean2 == false, "'" + boolean2 + "' != '" + false + "'");
    }

    // Packing con eccezione | Bean con un solo alias per tre valori.
    @Test
    public void r2s1_test063() throws Throwable {
        ResultShape<ResultShapeInputs.Student> studentResultShape0 = ResultShapeInputs.bean();
        ResultShape<ResultShapeInputs.Student> studentResultShape1 = ResultShapeInputs.bean();
        boolean boolean2 = studentResultShape0.isParent(studentResultShape1);
        ResultShape<ResultShapeInputs.Student> studentResultShape4 = studentResultShape1.setAlias("");
        ResultShape<ResultShapeInputs.Student> studentResultShape5 = ResultShapeInputs.bean();
        List<Class<?>> wildcardClassList6 = studentResultShape5.getCompositeTypes();
        ResultShape<ResultShapeInputs.Student> studentResultShape7 = studentResultShape1.nest(studentResultShape5);
        ResultShape<ResultShapeInputs.Student> studentResultShape8 = ResultShapeInputs.bean();
        ResultShape<ResultShapeInputs.Student> studentResultShape9 = ResultShapeInputs.bean();
        boolean boolean10 = studentResultShape8.isParent(studentResultShape9);
        Class<?>[] wildcardClassArray11 = ResultShapeInputs.types();
        ResultShape<ResultShapeInputs.Student> studentResultShape12 = studentResultShape8.add(wildcardClassArray11);
        Class<?>[] wildcardClassArray13 = ResultShapeInputs.types();
        String[] strArray15 = new String[] { "hi!" };
        try {
            ResultShapeInputs.Student student16 = studentResultShape5.pack((Object[]) wildcardClassArray11, wildcardClassArray13, strArray15);
            fail("Expected exception of type java.lang.ArrayIndexOutOfBoundsException; message: arraycopy: last source index 2 "
                    + "out of bounds for object array[1]");
        } catch (ArrayIndexOutOfBoundsException e) {
        }
        assertNotNull(studentResultShape0);
        assertNotNull(studentResultShape1);
        assertTrue(boolean2 == false, "'" + boolean2 + "' != '" + false + "'");
        assertNotNull(studentResultShape4);
        assertNotNull(studentResultShape5);
        assertNotNull(wildcardClassList6);
        assertNotNull(studentResultShape7);
        assertNotNull(studentResultShape8);
        assertNotNull(studentResultShape9);
        assertTrue(boolean10 == false, "'" + boolean10 + "' != '" + false + "'");
        assertNotNull(wildcardClassArray11);
        assertArrayEquals(wildcardClassArray11, new Class[] { String.class, Integer.class, String.class });
        assertNotNull(studentResultShape12);
        assertNotNull(wildcardClassArray13);
        assertArrayEquals(wildcardClassArray13, new Class[] { String.class, Integer.class, String.class });
        assertNotNull(strArray15);
        assertArrayEquals(strArray15, new String[] { "hi!" });
    }

    // Packing con eccezione | Dopo add il Bean richiede sei valori e ne riceve tre.
    @Test
    public void r2s1_test111() throws Throwable {
        ResultShape<ResultShapeInputs.Student> studentResultShape0 = ResultShapeInputs.bean();
        ResultShape<ResultShapeInputs.Student> studentResultShape1 = ResultShapeInputs.bean();
        boolean boolean2 = studentResultShape0.isParent(studentResultShape1);
        Class<?>[] wildcardClassArray3 = ResultShapeInputs.types();
        ResultShape<ResultShapeInputs.Student> studentResultShape4 = studentResultShape0.add(wildcardClassArray3);
        ResultShape<ResultShapeInputs.Student> studentResultShape5 = ResultShapeInputs.bean();
        ResultShape<ResultShapeInputs.Student> studentResultShape6 = ResultShapeInputs.bean();
        boolean boolean7 = studentResultShape5.isParent(studentResultShape6);
        boolean boolean8 = studentResultShape6.isCompound();
        boolean boolean9 = studentResultShape4.isParent(studentResultShape6);
        Class<ResultShapeInputs.Student> studentClass10 = studentResultShape4.getType();
        Object[] objArray11 = ResultShapeInputs.values();
        ResultShape<ResultShapeInputs.Student> studentResultShape12 = ResultShapeInputs.bean();
        ResultShape<ResultShapeInputs.Student> studentResultShape13 = ResultShapeInputs.bean();
        boolean boolean14 = studentResultShape12.isParent(studentResultShape13);
        FillStrategy<ResultShapeInputs.Student> studentFillStrategy15 = studentResultShape12.getStrategy();
        int int16 = studentResultShape12.length();
        Class<?>[] wildcardClassArray17 = ResultShapeInputs.types();
        ResultShape<ResultShapeInputs.Student> studentResultShape18 = studentResultShape12.add(wildcardClassArray17);
        String[] strArray19 = ResultShapeInputs.aliases();
        try {
            ResultShapeInputs.Student student20 = studentResultShape4.pack(objArray11, wildcardClassArray17, strArray19);
            fail("Expected exception of type java.lang.IndexOutOfBoundsException; message: 3 values are less than 6 argumenets "
                    + "required to pack Student{String, Integer, String, String, Integer, String}");
        } catch (IndexOutOfBoundsException e) {
        }
        assertNotNull(studentResultShape0);
        assertNotNull(studentResultShape1);
        assertTrue(boolean2 == false, "'" + boolean2 + "' != '" + false + "'");
        assertNotNull(wildcardClassArray3);
        assertArrayEquals(wildcardClassArray3, new Class[] { String.class, Integer.class, String.class });
        assertNotNull(studentResultShape4);
        assertNotNull(studentResultShape5);
        assertNotNull(studentResultShape6);
        assertTrue(boolean7 == false, "'" + boolean7 + "' != '" + false + "'");
        assertTrue(boolean8 == true, "'" + boolean8 + "' != '" + true + "'");
        assertTrue(boolean9 == false, "'" + boolean9 + "' != '" + false + "'");
        assertNotNull(studentClass10);
        assertNotNull(objArray11);
        assertEquals(Arrays.deepToString(objArray11), "[Matteo, 25, Giustini]");
        assertEquals(Arrays.toString(objArray11), "[Matteo, 25, Giustini]");
        assertNotNull(studentResultShape12);
        assertNotNull(studentResultShape13);
        assertTrue(boolean14 == false, "'" + boolean14 + "' != '" + false + "'");
        assertNotNull(studentFillStrategy15);
        assertTrue(int16 == 3, "'" + int16 + "' != '" + 3 + "'");
        assertNotNull(wildcardClassArray17);
        assertArrayEquals(wildcardClassArray17, new Class[] { String.class, Integer.class, String.class });
        assertNotNull(studentResultShape18);
        assertNotNull(strArray19);
        assertArrayEquals(strArray19, new String[] { "name", "age", "surname" });
    }

    // Packing con eccezione | Assign restituisce Class e il cast a Student nel chiamante fallisce.
    @Test
    public void r2s1_test220() throws Throwable {
        ResultShape<ResultShapeInputs.Student> studentResultShape0 = ResultShapeInputs.bean();
        List<Class<?>> wildcardClassList1 = studentResultShape0.getCompositeTypes();
        FillStrategy<ResultShapeInputs.Student> studentFillStrategy2 = studentResultShape0.getStrategy();
        String str3 = studentResultShape0.toString();
        Class<ResultShapeInputs.Student> studentClass4 = studentResultShape0.getType();
        ResultShape<ResultShapeInputs.Student> studentResultShape6 = new ResultShape<ResultShapeInputs.Student>(studentClass4, false);
        ResultShape<ResultShapeInputs.Student> studentResultShape7 = ResultShapeInputs.bean();
        ResultShape<ResultShapeInputs.Student> studentResultShape8 = ResultShapeInputs.bean();
        boolean boolean9 = studentResultShape7.isParent(studentResultShape8);
        int int10 = studentResultShape7.argLength();
        ResultShape<ResultShapeInputs.Student> studentResultShape11 = ResultShapeInputs.bean();
        ResultShape<ResultShapeInputs.Student> studentResultShape12 = ResultShapeInputs.bean();
        boolean boolean13 = studentResultShape11.isParent(studentResultShape12);
        int int14 = studentResultShape11.argLength();
        Class<?> wildcardClass15 = studentResultShape11.getClass();
        ResultShape<ResultShapeInputs.Student> studentResultShape16 = ResultShapeInputs.bean();
        ResultShape<ResultShapeInputs.Student> studentResultShape17 = ResultShapeInputs.bean();
        boolean boolean18 = studentResultShape16.isParent(studentResultShape17);
        int int19 = studentResultShape16.argLength();
        Class<?> wildcardClass20 = studentResultShape16.getClass();
        Class[] classArray22 = new Class[2];
        @SuppressWarnings("unchecked")
        Class<?>[] wildcardClassArray23 = (Class<?>[]) classArray22;
        wildcardClassArray23[0] = wildcardClass15;
        wildcardClassArray23[1] = wildcardClass20;
        ResultShape<ResultShapeInputs.Student> studentResultShape28 = studentResultShape7.add(wildcardClassArray23);
        ResultShape<ResultShapeInputs.Student> studentResultShape29 = ResultShapeInputs.byConstructor();
        Set<ResultShape<?>> wildcardResultShapeSet30 = studentResultShape29.getParents();
        ResultShape<ResultShapeInputs.Student> studentResultShape31 = ResultShapeInputs.bean();
        ResultShape<ResultShapeInputs.Student> studentResultShape32 = ResultShapeInputs.bean();
        boolean boolean33 = studentResultShape31.isParent(studentResultShape32);
        ResultShape<ResultShapeInputs.Student> studentResultShape34 = studentResultShape29.nest(studentResultShape32);
        boolean boolean35 = studentResultShape29.isNested();
        ResultShape<ResultShapeInputs.Student> studentResultShape36 = ResultShapeInputs.bean();
        List<Class<?>> wildcardClassList37 = studentResultShape36.getCompositeTypes();
        FillStrategy<ResultShapeInputs.Student> studentFillStrategy38 = studentResultShape36.getStrategy();
        ResultShape<ResultShapeInputs.Student> studentResultShape39 = ResultShapeInputs.bean();
        List<Class<?>> wildcardClassList40 = studentResultShape39.getCompositeTypes();
        ResultShape<ResultShapeInputs.Student> studentResultShape41 = ResultShapeInputs.bean();
        ResultShape<ResultShapeInputs.Student> studentResultShape42 = ResultShapeInputs.bean();
        boolean boolean43 = studentResultShape41.isParent(studentResultShape42);
        boolean boolean44 = studentResultShape42.isCompound();
        List<Class<?>> wildcardClassList45 = studentResultShape42.getCompositeTypes();
        ResultShape<ResultShapeInputs.Student> studentResultShape46 = studentResultShape39.nest(studentResultShape42);
        ResultShape<ResultShapeInputs.Student> studentResultShape47 = ResultShapeInputs.bean();
        ResultShape<ResultShapeInputs.Student> studentResultShape48 = ResultShapeInputs.bean();
        boolean boolean49 = studentResultShape47.isParent(studentResultShape48);
        ResultShape<ResultShapeInputs.Student> studentResultShape51 = studentResultShape48.setAlias("");
        ResultShape<ResultShapeInputs.Student> studentResultShape52 = ResultShapeInputs.bean();
        List<Class<?>> wildcardClassList53 = studentResultShape52.getCompositeTypes();
        ResultShape<ResultShapeInputs.Student> studentResultShape54 = studentResultShape48.nest(studentResultShape52);
        ResultShape<ResultShapeInputs.Student> studentResultShape55 = ResultShapeInputs.byConstructor();
        Class<?> wildcardClass56 = studentResultShape55.getClass();
        ResultShape<ResultShapeInputs.Student> studentResultShape57 = ResultShapeInputs.bean();
        ResultShape<ResultShapeInputs.Student> studentResultShape58 = ResultShapeInputs.bean();
        boolean boolean59 = studentResultShape57.isParent(studentResultShape58);
        int int60 = studentResultShape57.argLength();
        Class<?> wildcardClass61 = studentResultShape57.getClass();
        ResultShape<ResultShapeInputs.Student> studentResultShape62 = ResultShapeInputs.byConstructor();
        Class<?> wildcardClass63 = studentResultShape62.getClass();
        ResultShape<ResultShapeInputs.Student> studentResultShape64 = ResultShapeInputs.bean();
        ResultShape<ResultShapeInputs.Student> studentResultShape65 = ResultShapeInputs.bean();
        boolean boolean66 = studentResultShape64.isParent(studentResultShape65);
        int int67 = studentResultShape64.argLength();
        Class<?> wildcardClass68 = studentResultShape64.getClass();
        ResultShape<ResultShapeInputs.Student> studentResultShape69 = ResultShapeInputs.byConstructor();
        Class<?> wildcardClass70 = studentResultShape69.getClass();
        Class[] classArray72 = new Class[5];
        @SuppressWarnings("unchecked")
        Class<?>[] wildcardClassArray73 = (Class<?>[]) classArray72;
        wildcardClassArray73[0] = wildcardClass56;
        wildcardClassArray73[1] = wildcardClass61;
        wildcardClassArray73[2] = wildcardClass63;
        wildcardClassArray73[3] = wildcardClass68;
        wildcardClassArray73[4] = wildcardClass70;
        ResultShape<ResultShapeInputs.Student> studentResultShape84 = studentResultShape52.add(wildcardClassArray73);
        ResultShape<ResultShapeInputs.Student> studentResultShape85 = studentResultShape42.add(wildcardClassArray73);
        ResultShape<ResultShapeInputs.Student> studentResultShape86 = studentResultShape36.add(wildcardClassArray73);
        ResultShape<ResultShapeInputs.Student> studentResultShape87 = studentResultShape29.add(wildcardClassArray73);
        String[] strArray89 = new String[] { "hi!" };
        try {
            ResultShapeInputs.Student student90 = studentResultShape6.pack((Object[]) wildcardClassArray23, wildcardClassArray73, strArray89);
            fail("Expected exception of type java.lang.ClassCastException; message: Cannot cast java.lang.Class to "
                    + "isw2.random.inputs.ResultShapeInputs$Student");
        } catch (ClassCastException e) {
        }
        assertNotNull(studentResultShape0);
        assertNotNull(wildcardClassList1);
        assertNotNull(studentFillStrategy2);
        assertEquals(str3, "Student{String, Integer, String}", "'" + str3 + "' != '" + "Student{String, Integer, String}" + "'");
        assertNotNull(studentClass4);
        assertNotNull(studentResultShape7);
        assertNotNull(studentResultShape8);
        assertTrue(boolean9 == false, "'" + boolean9 + "' != '" + false + "'");
        assertTrue(int10 == 3, "'" + int10 + "' != '" + 3 + "'");
        assertNotNull(studentResultShape11);
        assertNotNull(studentResultShape12);
        assertTrue(boolean13 == false, "'" + boolean13 + "' != '" + false + "'");
        assertTrue(int14 == 3, "'" + int14 + "' != '" + 3 + "'");
        assertNotNull(wildcardClass15);
        assertNotNull(studentResultShape16);
        assertNotNull(studentResultShape17);
        assertTrue(boolean18 == false, "'" + boolean18 + "' != '" + false + "'");
        assertTrue(int19 == 3, "'" + int19 + "' != '" + 3 + "'");
        assertNotNull(wildcardClass20);
        assertNotNull(classArray22);
        assertArrayEquals(classArray22, new Class[] { ResultShape.class, ResultShape.class });
        assertNotNull(wildcardClassArray23);
        assertArrayEquals(wildcardClassArray23, new Class[] { ResultShape.class, ResultShape.class });
        assertNotNull(studentResultShape28);
        assertNotNull(studentResultShape29);
        assertNotNull(wildcardResultShapeSet30);
        assertNotNull(studentResultShape31);
        assertNotNull(studentResultShape32);
        assertTrue(boolean33 == false, "'" + boolean33 + "' != '" + false + "'");
        assertNotNull(studentResultShape34);
        assertTrue(boolean35 == false, "'" + boolean35 + "' != '" + false + "'");
        assertNotNull(studentResultShape36);
        assertNotNull(wildcardClassList37);
        assertNotNull(studentFillStrategy38);
        assertNotNull(studentResultShape39);
        assertNotNull(wildcardClassList40);
        assertNotNull(studentResultShape41);
        assertNotNull(studentResultShape42);
        assertTrue(boolean43 == false, "'" + boolean43 + "' != '" + false + "'");
        assertTrue(boolean44 == true, "'" + boolean44 + "' != '" + true + "'");
        assertNotNull(wildcardClassList45);
        assertNotNull(studentResultShape46);
        assertNotNull(studentResultShape47);
        assertNotNull(studentResultShape48);
        assertTrue(boolean49 == false, "'" + boolean49 + "' != '" + false + "'");
        assertNotNull(studentResultShape51);
        assertNotNull(studentResultShape52);
        assertNotNull(wildcardClassList53);
        assertNotNull(studentResultShape54);
        assertNotNull(studentResultShape55);
        assertNotNull(wildcardClass56);
        assertNotNull(studentResultShape57);
        assertNotNull(studentResultShape58);
        assertTrue(boolean59 == false, "'" + boolean59 + "' != '" + false + "'");
        assertTrue(int60 == 3, "'" + int60 + "' != '" + 3 + "'");
        assertNotNull(wildcardClass61);
        assertNotNull(studentResultShape62);
        assertNotNull(wildcardClass63);
        assertNotNull(studentResultShape64);
        assertNotNull(studentResultShape65);
        assertTrue(boolean66 == false, "'" + boolean66 + "' != '" + false + "'");
        assertTrue(int67 == 3, "'" + int67 + "' != '" + 3 + "'");
        assertNotNull(wildcardClass68);
        assertNotNull(studentResultShape69);
        assertNotNull(wildcardClass70);
        assertNotNull(classArray72);
        assertArrayEquals(classArray72, new Class[] { ResultShape.class, ResultShape.class, ResultShape.class, ResultShape.class,
                ResultShape.class });
        assertNotNull(wildcardClassArray73);
        assertArrayEquals(wildcardClassArray73, new Class[] { ResultShape.class, ResultShape.class, ResultShape.class, ResultShape.class,
                ResultShape.class });
        assertNotNull(studentResultShape84);
        assertNotNull(studentResultShape85);
        assertNotNull(studentResultShape86);
        assertNotNull(studentResultShape87);
        assertNotNull(strArray89);
        assertArrayEquals(strArray89, new String[] { "hi!" });
    }

    // Struttura | Figlio condiviso da due genitori e lunghezza finale pari a cinque dopo un altro nest.
    @Test
    public void r2s1_test286() throws Throwable {
        ResultShape<ResultShapeInputs.Student> studentResultShape0 = ResultShapeInputs.bean();
        List<Class<?>> wildcardClassList1 = studentResultShape0.getCompositeTypes();
        String str2 = studentResultShape0.toString();
        ResultShape<ResultShapeInputs.Student> studentResultShape3 = ResultShapeInputs.byConstructor();
        Set<ResultShape<?>> wildcardResultShapeSet4 = studentResultShape3.getParents();
        ResultShape<ResultShapeInputs.Student> studentResultShape5 = ResultShapeInputs.bean();
        ResultShape<ResultShapeInputs.Student> studentResultShape6 = ResultShapeInputs.bean();
        boolean boolean7 = studentResultShape5.isParent(studentResultShape6);
        ResultShape<ResultShapeInputs.Student> studentResultShape8 = studentResultShape3.nest(studentResultShape6);
        FillStrategy<ResultShapeInputs.Student> studentFillStrategy9 = studentResultShape6.getStrategy();
        String str10 = studentResultShape6.toString();
        boolean boolean11 = studentResultShape6.isPrimitive();
        String str12 = studentResultShape6.getAlias();
        ResultShape<ResultShapeInputs.Student> studentResultShape13 = studentResultShape0.nest(studentResultShape6);
        ResultShape<ResultShapeInputs.Student> studentResultShape14 = ResultShapeInputs.bean();
        List<Class<?>> wildcardClassList15 = studentResultShape14.getCompositeTypes();
        String str16 = studentResultShape14.toString();
        ResultShape<ResultShapeInputs.Student> studentResultShape17 = studentResultShape13.nest(studentResultShape14);
        int int18 = studentResultShape17.length();
        assertNotNull(studentResultShape0);
        assertNotNull(wildcardClassList1);
        assertEquals(str2, "Student{String, Integer, String}", "'" + str2 + "' != '" + "Student{String, Integer, String}" + "'");
        assertNotNull(studentResultShape3);
        assertNotNull(wildcardResultShapeSet4);
        assertNotNull(studentResultShape5);
        assertNotNull(studentResultShape6);
        assertTrue(boolean7 == false, "'" + boolean7 + "' != '" + false + "'");
        assertNotNull(studentResultShape8);
        assertNotNull(studentFillStrategy9);
        assertEquals(str10, "Student{String, Integer, String}", "'" + str10 + "' != '" + "Student{String, Integer, String}" + "'");
        assertTrue(boolean11 == false, "'" + boolean11 + "' != '" + false + "'");
        assertNull(str12);
        assertNotNull(studentResultShape13);
        assertNotNull(studentResultShape14);
        assertNotNull(wildcardClassList15);
        assertEquals(str16, "Student{String, Integer, String}", "'" + str16 + "' != '" + "Student{String, Integer, String}" + "'");
        assertNotNull(studentResultShape17);
        assertTrue(int18 == 5, "'" + int18 + "' != '" + 5 + "'");
    }

    // Proprietà | Rappresentazione testuale del Bean con i tre tipi ordinati.
    @Test
    public void r2s1_test315() throws Throwable {
        ResultShape<ResultShapeInputs.Student> studentResultShape0 = ResultShapeInputs.bean();
        List<Class<?>> wildcardClassList1 = studentResultShape0.getCompositeTypes();
        FillStrategy<ResultShapeInputs.Student> studentFillStrategy2 = studentResultShape0.getStrategy();
        String str3 = studentResultShape0.toString();
        Class<ResultShapeInputs.Student> studentClass4 = studentResultShape0.getType();
        boolean boolean5 = studentResultShape0.isPrimitive();
        assertNotNull(studentResultShape0);
        assertNotNull(wildcardClassList1);
        assertNotNull(studentFillStrategy2);
        assertEquals(str3, "Student{String, Integer, String}", "'" + str3 + "' != '" + "Student{String, Integer, String}" + "'");
        assertNotNull(studentClass4);
        assertTrue(boolean5 == false, "'" + boolean5 + "' != '" + false + "'");
    }

    // Proprietà | Alias iniziale nullo con la strategia per costruttore.
    @Test
    public void r2s1_test365() throws Throwable {
        ResultShape<ResultShapeInputs.Student> studentResultShape0 = ResultShapeInputs.byConstructor();
        String str1 = studentResultShape0.getAlias();
        assertNotNull(studentResultShape0);
        assertNull(str1);
    }

    // Struttura | Annidamento di uno Student primitivo in un Bean dopo averne osservato lo stato iniziale.
    @Test
    public void r2s1_test413() throws Throwable {
        ResultShape<ResultShapeInputs.Student> studentResultShape0 = ResultShapeInputs.bean();
        ResultShape<ResultShapeInputs.Student> studentResultShape1 = ResultShapeInputs.bean();
        boolean boolean2 = studentResultShape0.isParent(studentResultShape1);
        boolean boolean3 = studentResultShape1.isNesting();
        ResultShape<ResultShapeInputs.Student> studentResultShape5 = studentResultShape1.setAlias("");
        boolean boolean6 = studentResultShape1.isPrimitive();
        ResultShape<ResultShapeInputs.Student> studentResultShape8 = studentResultShape1.setAlias("Student{ResultShape, ResultShape}");
        String str9 = studentResultShape1.getAlias();
        List<ResultShape<?>> wildcardResultShapeList10 = studentResultShape1.getChildren();
        ResultShape<ResultShapeInputs.Student> studentResultShape11 = ResultShapeInputs.bean();
        ResultShape<ResultShapeInputs.Student> studentResultShape12 = ResultShapeInputs.bean();
        boolean boolean13 = studentResultShape11.isParent(studentResultShape12);
        boolean boolean14 = studentResultShape12.isCompound();
        List<Class<?>> wildcardClassList15 = studentResultShape12.getCompositeTypes();
        ResultShape<ResultShapeInputs.Student> studentResultShape16 = ResultShapeInputs.bean();
        ResultShape<ResultShapeInputs.Student> studentResultShape17 = ResultShapeInputs.bean();
        boolean boolean18 = studentResultShape16.isParent(studentResultShape17);
        int int19 = studentResultShape16.argLength();
        ResultShape<ResultShapeInputs.Student> studentResultShape20 = ResultShapeInputs.bean();
        ResultShape<ResultShapeInputs.Student> studentResultShape21 = ResultShapeInputs.bean();
        boolean boolean22 = studentResultShape20.isParent(studentResultShape21);
        int int23 = studentResultShape20.argLength();
        Class<?> wildcardClass24 = studentResultShape20.getClass();
        ResultShape<ResultShapeInputs.Student> studentResultShape25 = ResultShapeInputs.bean();
        ResultShape<ResultShapeInputs.Student> studentResultShape26 = ResultShapeInputs.bean();
        boolean boolean27 = studentResultShape25.isParent(studentResultShape26);
        int int28 = studentResultShape25.argLength();
        Class<?> wildcardClass29 = studentResultShape25.getClass();
        Class[] classArray31 = new Class[2];
        @SuppressWarnings("unchecked")
        Class<?>[] wildcardClassArray32 = (Class<?>[]) classArray31;
        wildcardClassArray32[0] = wildcardClass24;
        wildcardClassArray32[1] = wildcardClass29;
        ResultShape<ResultShapeInputs.Student> studentResultShape37 = studentResultShape16.add(wildcardClassArray32);
        int int38 = studentResultShape37.length();
        ResultShape<ResultShapeInputs.Student> studentResultShape39 = studentResultShape12.nest(studentResultShape37);
        ResultShape<ResultShapeInputs.Student> studentResultShape40 = ResultShapeInputs.bean();
        ResultShape<ResultShapeInputs.Student> studentResultShape41 = ResultShapeInputs.bean();
        boolean boolean42 = studentResultShape40.isParent(studentResultShape41);
        FillStrategy<ResultShapeInputs.Student> studentFillStrategy43 = studentResultShape40.getStrategy();
        int int44 = studentResultShape40.length();
        Set<ResultShape<?>> wildcardResultShapeSet45 = studentResultShape40.getParents();
        Class<ResultShapeInputs.Student> studentClass46 = studentResultShape40.getType();
        ResultShape<ResultShapeInputs.Student> studentResultShape47 = ResultShapeInputs.bean();
        List<Class<?>> wildcardClassList48 = studentResultShape47.getCompositeTypes();
        FillStrategy<ResultShapeInputs.Student> studentFillStrategy49 = studentResultShape47.getStrategy();
        ResultShape<ResultShapeInputs.Student> studentResultShape51 = new ResultShape<ResultShapeInputs.Student>(studentClass46,
                studentFillStrategy49, false);
        ResultShape<ResultShapeInputs.Student> studentResultShape52 = ResultShapeInputs.bean();
        ResultShape<ResultShapeInputs.Student> studentResultShape53 = ResultShapeInputs.bean();
        boolean boolean54 = studentResultShape52.isParent(studentResultShape53);
        FillStrategy<ResultShapeInputs.Student> studentFillStrategy55 = studentResultShape52.getStrategy();
        int int56 = studentResultShape52.length();
        Set<ResultShape<?>> wildcardResultShapeSet57 = studentResultShape52.getParents();
        Class<ResultShapeInputs.Student> studentClass58 = studentResultShape52.getType();
        ResultShape<ResultShapeInputs.Student> studentResultShape59 = ResultShapeInputs.bean();
        List<Class<?>> wildcardClassList60 = studentResultShape59.getCompositeTypes();
        FillStrategy<ResultShapeInputs.Student> studentFillStrategy61 = studentResultShape59.getStrategy();
        ResultShape<ResultShapeInputs.Student> studentResultShape63 = new ResultShape<ResultShapeInputs.Student>(studentClass58,
                studentFillStrategy61, false);
        ResultShape<ResultShapeInputs.Student> studentResultShape64 = new ResultShape<ResultShapeInputs.Student>(studentClass46,
                studentFillStrategy61);
        ResultShape<ResultShapeInputs.Student> studentResultShape66 = new ResultShape<ResultShapeInputs.Student>(studentClass46, true);
        boolean boolean67 = studentResultShape39.isParent(studentResultShape66);
        ResultShape<ResultShapeInputs.Student> studentResultShape68 = ResultShapeInputs.bean();
        List<Class<?>> wildcardClassList69 = studentResultShape68.getCompositeTypes();
        String str70 = studentResultShape68.toString();
        boolean boolean71 = studentResultShape68.isCompound();
        boolean boolean72 = studentResultShape68.isNested();
        boolean boolean73 = studentResultShape66.isParent(studentResultShape68);
        boolean boolean74 = studentResultShape66.isNested();
        ResultShape<ResultShapeInputs.Student> studentResultShape75 = studentResultShape1.nest(studentResultShape66);
        assertNotNull(studentResultShape0);
        assertNotNull(studentResultShape1);
        assertTrue(boolean2 == false, "'" + boolean2 + "' != '" + false + "'");
        assertTrue(boolean3 == false, "'" + boolean3 + "' != '" + false + "'");
        assertNotNull(studentResultShape5);
        assertTrue(boolean6 == false, "'" + boolean6 + "' != '" + false + "'");
        assertNotNull(studentResultShape8);
        assertEquals(str9, "Student{ResultShape, ResultShape}", "'" + str9 + "' != '" + "Student{ResultShape, ResultShape}" + "'");
        assertNotNull(wildcardResultShapeList10);
        assertNotNull(studentResultShape11);
        assertNotNull(studentResultShape12);
        assertTrue(boolean13 == false, "'" + boolean13 + "' != '" + false + "'");
        assertTrue(boolean14 == true, "'" + boolean14 + "' != '" + true + "'");
        assertNotNull(wildcardClassList15);
        assertNotNull(studentResultShape16);
        assertNotNull(studentResultShape17);
        assertTrue(boolean18 == false, "'" + boolean18 + "' != '" + false + "'");
        assertTrue(int19 == 3, "'" + int19 + "' != '" + 3 + "'");
        assertNotNull(studentResultShape20);
        assertNotNull(studentResultShape21);
        assertTrue(boolean22 == false, "'" + boolean22 + "' != '" + false + "'");
        assertTrue(int23 == 3, "'" + int23 + "' != '" + 3 + "'");
        assertNotNull(wildcardClass24);
        assertNotNull(studentResultShape25);
        assertNotNull(studentResultShape26);
        assertTrue(boolean27 == false, "'" + boolean27 + "' != '" + false + "'");
        assertTrue(int28 == 3, "'" + int28 + "' != '" + 3 + "'");
        assertNotNull(wildcardClass29);
        assertNotNull(classArray31);
        assertArrayEquals(classArray31, new Class[] { ResultShape.class, ResultShape.class });
        assertNotNull(wildcardClassArray32);
        assertArrayEquals(wildcardClassArray32, new Class[] { ResultShape.class, ResultShape.class });
        assertNotNull(studentResultShape37);
        assertTrue(int38 == 5, "'" + int38 + "' != '" + 5 + "'");
        assertNotNull(studentResultShape39);
        assertNotNull(studentResultShape40);
        assertNotNull(studentResultShape41);
        assertTrue(boolean42 == false, "'" + boolean42 + "' != '" + false + "'");
        assertNotNull(studentFillStrategy43);
        assertTrue(int44 == 3, "'" + int44 + "' != '" + 3 + "'");
        assertNotNull(wildcardResultShapeSet45);
        assertNotNull(studentClass46);
        assertNotNull(studentResultShape47);
        assertNotNull(wildcardClassList48);
        assertNotNull(studentFillStrategy49);
        assertNotNull(studentResultShape52);
        assertNotNull(studentResultShape53);
        assertTrue(boolean54 == false, "'" + boolean54 + "' != '" + false + "'");
        assertNotNull(studentFillStrategy55);
        assertTrue(int56 == 3, "'" + int56 + "' != '" + 3 + "'");
        assertNotNull(wildcardResultShapeSet57);
        assertNotNull(studentClass58);
        assertNotNull(studentResultShape59);
        assertNotNull(wildcardClassList60);
        assertNotNull(studentFillStrategy61);
        assertTrue(boolean67 == false, "'" + boolean67 + "' != '" + false + "'");
        assertNotNull(studentResultShape68);
        assertNotNull(wildcardClassList69);
        assertEquals(str70, "Student{String, Integer, String}", "'" + str70 + "' != '" + "Student{String, Integer, String}" + "'");
        assertTrue(boolean71 == true, "'" + boolean71 + "' != '" + true + "'");
        assertTrue(boolean72 == false, "'" + boolean72 + "' != '" + false + "'");
        assertTrue(boolean73 == false, "'" + boolean73 + "' != '" + false + "'");
        assertTrue(boolean74 == false, "'" + boolean74 + "' != '" + false + "'");
        assertNotNull(studentResultShape75);
    }

    // Proprietà | setAlias con stringa vuota e controllo del risultato non nullo.
    @Test
    public void r2s1_test434() throws Throwable {
        ResultShape<ResultShapeInputs.Student> studentResultShape0 = ResultShapeInputs.bean();
        boolean boolean1 = studentResultShape0.isPrimitive();
        ResultShape<ResultShapeInputs.Student> studentResultShape3 = studentResultShape0.setAlias("");
        Class<ResultShapeInputs.Student> studentClass4 = studentResultShape0.getType();
        assertNotNull(studentResultShape0);
        assertTrue(boolean1 == false, "'" + boolean1 + "' != '" + false + "'");
        assertNotNull(studentResultShape3);
        assertNotNull(studentClass4);
    }

    // Struttura | Overload di nest con strategia e tre tipi.
    @Test
    public void r2s2_test013() throws Throwable {
        ResultShape<Object[]> objArrayResultShape0 = ResultShapeInputs.nested();
        boolean boolean1 = objArrayResultShape0.isCompound();
        List<Class<?>> wildcardClassList2 = objArrayResultShape0.getCompositeTypes();
        ResultShape<Object[]> objArrayResultShape3 = ResultShapeInputs.nested();
        Class[] classArray5 = new Class[0];
        @SuppressWarnings("unchecked")
        Class<?>[] wildcardClassArray6 = (Class<?>[]) classArray5;
        ResultShape<Object[]> objArrayResultShape7 = objArrayResultShape3.add((Class<?>[]) classArray5);
        Class<Object[]> objArrayClass8 = objArrayResultShape7.getType();
        ResultShape<Object[]> objArrayResultShape9 = ResultShapeInputs.nested();
        int int10 = objArrayResultShape9.length();
        FillStrategy<Object[]> objArrayFillStrategy11 = objArrayResultShape9.getStrategy();
        Class<?>[] wildcardClassArray12 = ResultShapeInputs.types();
        try {
            ResultShape<Object[]> objArrayResultShape13 = objArrayResultShape0.nest(objArrayClass8, (FillStrategy) objArrayFillStrategy11,
                    wildcardClassArray12);
            fail("Expected exception of type java.lang.UnsupportedOperationException; message: Can not add/nest shape to "
                    + "primitive shape Object[]");
        } catch (UnsupportedOperationException e) {
        }
        assertNotNull(objArrayResultShape0);
        assertTrue(boolean1 == true, "'" + boolean1 + "' != '" + true + "'");
        assertNotNull(wildcardClassList2);
        assertNotNull(objArrayResultShape3);
        assertNotNull(classArray5);
        assertArrayEquals(classArray5, new Class[] {});
        assertNotNull(wildcardClassArray6);
        assertArrayEquals(wildcardClassArray6, new Class[] {});
        assertNotNull(objArrayResultShape7);
        assertNotNull(objArrayClass8);
        assertNotNull(objArrayResultShape9);
        assertTrue(int10 == 2, "'" + int10 + "' != '" + 2 + "'");
        assertNotNull(objArrayFillStrategy11);
        assertNotNull(wildcardClassArray12);
        assertArrayEquals(wildcardClassArray12, new Class[] { String.class, Integer.class, String.class });
    }

    // Proprietà | Due figli diretti e tre argomenti nella struttura annidata.
    @Test
    public void r2s2_test019() throws Throwable {
        ResultShape<Object[]> objArrayResultShape0 = ResultShapeInputs.nested();
        int int1 = objArrayResultShape0.length();
        FillStrategy<Object[]> objArrayFillStrategy2 = objArrayResultShape0.getStrategy();
        int int3 = objArrayResultShape0.argLength();
        assertNotNull(objArrayResultShape0);
        assertTrue(int1 == 2, "'" + int1 + "' != '" + 2 + "'");
        assertNotNull(objArrayFillStrategy2);
        assertTrue(int3 == 3, "'" + int3 + "' != '" + 3 + "'");
    }

    // Proprietà | Lunghezza e stato isNested della radice con un figlio composto.
    @Test
    public void r2s2_test078() throws Throwable {
        ResultShape<Object[]> objArrayResultShape0 = ResultShapeInputs.nested();
        int int1 = objArrayResultShape0.length();
        FillStrategy<Object[]> objArrayFillStrategy2 = objArrayResultShape0.getStrategy();
        boolean boolean3 = objArrayResultShape0.isNested();
        assertNotNull(objArrayResultShape0);
        assertTrue(int1 == 2, "'" + int1 + "' != '" + 2 + "'");
        assertNotNull(objArrayFillStrategy2);
        assertTrue(boolean3 == false, "'" + boolean3 + "' != '" + false + "'");
    }

    // Packing con eccezione | Shape array modificata che richiede sei valori e ne riceve due.
    @Test
    public void r2s2_test085() throws Throwable {
        ResultShape<Object[]> objArrayResultShape0 = ResultShapeInputs.flat();
        ResultShape<Object[]> objArrayResultShape1 = ResultShapeInputs.nested();
        int int2 = objArrayResultShape1.length();
        String str3 = objArrayResultShape1.toString();
        boolean boolean4 = objArrayResultShape1.isNested();
        ResultShape<Object[]> objArrayResultShape5 = objArrayResultShape0.nest(objArrayResultShape1);
        boolean boolean6 = objArrayResultShape0.isPrimitive();
        int int7 = objArrayResultShape0.argLength();
        ResultShape<Object[]> objArrayResultShape8 = ResultShapeInputs.nested();
        List<ResultShape<?>> wildcardResultShapeList9 = objArrayResultShape8.getChildren();
        boolean boolean10 = objArrayResultShape8.isCompound();
        String str11 = objArrayResultShape8.toString();
        boolean boolean12 = objArrayResultShape8.isNested();
        boolean boolean13 = objArrayResultShape0.isParent(objArrayResultShape8);
        ResultShape<Object[]> objArrayResultShape14 = ResultShapeInputs.flat();
        Class<Object[]> objArrayClass15 = objArrayResultShape14.getType();
        ResultShape<Object[]> objArrayResultShape16 = ResultShapeInputs.nested();
        int int17 = objArrayResultShape16.length();
        String str18 = objArrayResultShape16.toString();
        List<ResultShape<?>> wildcardResultShapeList19 = objArrayResultShape16.getChildren();
        boolean boolean20 = objArrayResultShape14.isParent(objArrayResultShape16);
        boolean boolean21 = objArrayResultShape16.isNested();
        ResultShape<Object[]> objArrayResultShape22 = ResultShapeInputs.nested();
        int int23 = objArrayResultShape22.length();
        String str24 = objArrayResultShape22.toString();
        Class<?> wildcardClass25 = objArrayResultShape22.getClass();
        ResultShape<Object[]> objArrayResultShape26 = ResultShapeInputs.nested();
        ResultShape<Object[]> objArrayResultShape27 = ResultShapeInputs.nested();
        List<ResultShape<?>> wildcardResultShapeList28 = objArrayResultShape27.getChildren();
        boolean boolean29 = objArrayResultShape26.isParent(objArrayResultShape27);
        ResultShape<Object[]> objArrayResultShape31 = objArrayResultShape26.setAlias("hi!");
        List<Class<?>> wildcardClassList32 = objArrayResultShape31.getCompositeTypes();
        Class<?> wildcardClass33 = objArrayResultShape31.getClass();
        Class[] classArray35 = new Class[2];
        @SuppressWarnings("unchecked")
        Class<?>[] wildcardClassArray36 = (Class<?>[]) classArray35;
        wildcardClassArray36[0] = wildcardClass25;
        wildcardClassArray36[1] = wildcardClass33;
        ResultShape<Object[]> objArrayResultShape41 = objArrayResultShape16.add(wildcardClassArray36);
        ResultShape<Object[]> objArrayResultShape42 = ResultShapeInputs.nested();
        ResultShape<Object[]> objArrayResultShape43 = ResultShapeInputs.nested();
        List<ResultShape<?>> wildcardResultShapeList44 = objArrayResultShape43.getChildren();
        boolean boolean45 = objArrayResultShape42.isParent(objArrayResultShape43);
        ResultShape<Object[]> objArrayResultShape47 = objArrayResultShape42.setAlias("hi!");
        List<Class<?>> wildcardClassList48 = objArrayResultShape47.getCompositeTypes();
        Class<?> wildcardClass49 = objArrayResultShape47.getClass();
        ResultShape<Object[]> objArrayResultShape50 = ResultShapeInputs.nested();
        ResultShape<Object[]> objArrayResultShape51 = ResultShapeInputs.nested();
        List<ResultShape<?>> wildcardResultShapeList52 = objArrayResultShape51.getChildren();
        boolean boolean53 = objArrayResultShape50.isParent(objArrayResultShape51);
        ResultShape<Object[]> objArrayResultShape55 = objArrayResultShape50.setAlias("hi!");
        List<Class<?>> wildcardClassList56 = objArrayResultShape50.getCompositeTypes();
        boolean boolean57 = objArrayResultShape50.isNesting();
        int int58 = objArrayResultShape50.argLength();
        ResultShape<Object[]> objArrayResultShape59 = ResultShapeInputs.nested();
        List<ResultShape<?>> wildcardResultShapeList60 = objArrayResultShape59.getChildren();
        boolean boolean61 = objArrayResultShape59.isCompound();
        String str62 = objArrayResultShape59.toString();
        int int63 = objArrayResultShape59.length();
        ResultShape<Object[]> objArrayResultShape64 = ResultShapeInputs.nested();
        List<ResultShape<?>> wildcardResultShapeList65 = objArrayResultShape64.getChildren();
        boolean boolean66 = objArrayResultShape64.isCompound();
        boolean boolean67 = objArrayResultShape59.isParent(objArrayResultShape64);
        ResultShape<Object[]> objArrayResultShape68 = objArrayResultShape50.nest(objArrayResultShape59);
        Class<?> wildcardClass69 = objArrayResultShape68.getClass();
        ResultShape<Object[]> objArrayResultShape70 = ResultShapeInputs.nested();
        boolean boolean71 = objArrayResultShape70.isCompound();
        FillStrategy<Object[]> objArrayFillStrategy72 = objArrayResultShape70.getStrategy();
        boolean boolean73 = objArrayResultShape70.isNested();
        Class<?> wildcardClass74 = objArrayResultShape70.getClass();
        Class[] classArray76 = new Class[3];
        @SuppressWarnings("unchecked")
        Class<?>[] wildcardClassArray77 = (Class<?>[]) classArray76;
        wildcardClassArray77[0] = wildcardClass49;
        wildcardClassArray77[1] = wildcardClass69;
        wildcardClassArray77[2] = wildcardClass74;
        String[] strArray84 = null;
        try {
            Object[] objArray85 = objArrayResultShape0.pack((Object[]) wildcardClassArray36, wildcardClassArray77, strArray84);
            fail("Expected exception of type java.lang.IndexOutOfBoundsException; message: 2 values are less than 6 argumenets "
                    + "required to pack Object[]{String, Integer, String, Object[]{String, Object[]{Integer, String}}}");
        } catch (IndexOutOfBoundsException e) {
        }
        assertNotNull(objArrayResultShape0);
        assertNotNull(objArrayResultShape1);
        assertTrue(int2 == 2, "'" + int2 + "' != '" + 2 + "'");
        assertEquals(str3, "Object[]{String, Object[]{Integer, String}}", "'" + str3 + "' != '" +
                "Object[]{String, Object[]{Integer, String}}" + "'");
        assertTrue(boolean4 == false, "'" + boolean4 + "' != '" + false + "'");
        assertNotNull(objArrayResultShape5);
        assertTrue(boolean6 == false, "'" + boolean6 + "' != '" + false + "'");
        assertTrue(int7 == 6, "'" + int7 + "' != '" + 6 + "'");
        assertNotNull(objArrayResultShape8);
        assertNotNull(wildcardResultShapeList9);
        assertTrue(boolean10 == true, "'" + boolean10 + "' != '" + true + "'");
        assertEquals(str11, "Object[]{String, Object[]{Integer, String}}", "'" + str11 + "' != '" +
                "Object[]{String, Object[]{Integer, String}}" + "'");
        assertTrue(boolean12 == false, "'" + boolean12 + "' != '" + false + "'");
        assertTrue(boolean13 == false, "'" + boolean13 + "' != '" + false + "'");
        assertNotNull(objArrayResultShape14);
        assertNotNull(objArrayClass15);
        assertNotNull(objArrayResultShape16);
        assertTrue(int17 == 2, "'" + int17 + "' != '" + 2 + "'");
        assertEquals(str18, "Object[]{String, Object[]{Integer, String}}", "'" + str18 + "' != '" +
                "Object[]{String, Object[]{Integer, String}}" + "'");
        assertNotNull(wildcardResultShapeList19);
        assertTrue(boolean20 == false, "'" + boolean20 + "' != '" + false + "'");
        assertTrue(boolean21 == false, "'" + boolean21 + "' != '" + false + "'");
        assertNotNull(objArrayResultShape22);
        assertTrue(int23 == 2, "'" + int23 + "' != '" + 2 + "'");
        assertEquals(str24, "Object[]{String, Object[]{Integer, String}}", "'" + str24 + "' != '" +
                "Object[]{String, Object[]{Integer, String}}" + "'");
        assertNotNull(wildcardClass25);
        assertNotNull(objArrayResultShape26);
        assertNotNull(objArrayResultShape27);
        assertNotNull(wildcardResultShapeList28);
        assertTrue(boolean29 == false, "'" + boolean29 + "' != '" + false + "'");
        assertNotNull(objArrayResultShape31);
        assertNotNull(wildcardClassList32);
        assertNotNull(wildcardClass33);
        assertNotNull(classArray35);
        assertArrayEquals(classArray35, new Class[] { ResultShape.class, ResultShape.class });
        assertNotNull(wildcardClassArray36);
        assertArrayEquals(wildcardClassArray36, new Class[] { ResultShape.class, ResultShape.class });
        assertNotNull(objArrayResultShape41);
        assertNotNull(objArrayResultShape42);
        assertNotNull(objArrayResultShape43);
        assertNotNull(wildcardResultShapeList44);
        assertTrue(boolean45 == false, "'" + boolean45 + "' != '" + false + "'");
        assertNotNull(objArrayResultShape47);
        assertNotNull(wildcardClassList48);
        assertNotNull(wildcardClass49);
        assertNotNull(objArrayResultShape50);
        assertNotNull(objArrayResultShape51);
        assertNotNull(wildcardResultShapeList52);
        assertTrue(boolean53 == false, "'" + boolean53 + "' != '" + false + "'");
        assertNotNull(objArrayResultShape55);
        assertNotNull(wildcardClassList56);
        assertTrue(boolean57 == true, "'" + boolean57 + "' != '" + true + "'");
        assertTrue(int58 == 3, "'" + int58 + "' != '" + 3 + "'");
        assertNotNull(objArrayResultShape59);
        assertNotNull(wildcardResultShapeList60);
        assertTrue(boolean61 == true, "'" + boolean61 + "' != '" + true + "'");
        assertEquals(str62, "Object[]{String, Object[]{Integer, String}}", "'" + str62 + "' != '" +
                "Object[]{String, Object[]{Integer, String}}" + "'");
        assertTrue(int63 == 2, "'" + int63 + "' != '" + 2 + "'");
        assertNotNull(objArrayResultShape64);
        assertNotNull(wildcardResultShapeList65);
        assertTrue(boolean66 == true, "'" + boolean66 + "' != '" + true + "'");
        assertTrue(boolean67 == false, "'" + boolean67 + "' != '" + false + "'");
        assertNotNull(objArrayResultShape68);
        assertNotNull(wildcardClass69);
        assertNotNull(objArrayResultShape70);
        assertTrue(boolean71 == true, "'" + boolean71 + "' != '" + true + "'");
        assertNotNull(objArrayFillStrategy72);
        assertTrue(boolean73 == false, "'" + boolean73 + "' != '" + false + "'");
        assertNotNull(wildcardClass74);
        assertNotNull(classArray76);
        assertArrayEquals(classArray76, new Class[] { ResultShape.class, ResultShape.class, ResultShape.class });
        assertNotNull(wildcardClassArray77);
        assertArrayEquals(wildcardClassArray77, new Class[] { ResultShape.class, ResultShape.class, ResultShape.class });
    }

    // Packing con eccezione | Prima chiamata con risultato e seconda con types nullo.
    @Test
    public void r2s2_test097() throws Throwable {
        ResultShape<Object[]> objArrayResultShape0 = ResultShapeInputs.nested();
        List<ResultShape<?>> wildcardResultShapeList1 = objArrayResultShape0.getChildren();
        List<ResultShape<?>> wildcardResultShapeList2 = objArrayResultShape0.getChildren();
        ResultShape<Object[]> objArrayResultShape3 = ResultShapeInputs.nested();
        Class[] classArray5 = new Class[0];
        @SuppressWarnings("unchecked")
        Class<?>[] wildcardClassArray6 = (Class<?>[]) classArray5;
        ResultShape<Object[]> objArrayResultShape7 = objArrayResultShape3.add((Class<?>[]) classArray5);
        Class<Object[]> objArrayClass8 = objArrayResultShape7.getType();
        ResultShape<Object[]> objArrayResultShape9 = ResultShapeInputs.nested();
        List<ResultShape<?>> wildcardResultShapeList10 = objArrayResultShape9.getChildren();
        ResultShape<ResultShapeInputs.Student> studentResultShape11 = ResultShapeInputs.bean();
        Class<?> wildcardClass12 = studentResultShape11.getClass();
        ResultShape<Object[]> objArrayResultShape13 = ResultShapeInputs.nested();
        boolean boolean14 = objArrayResultShape13.isCompound();
        FillStrategy<Object[]> objArrayFillStrategy15 = objArrayResultShape13.getStrategy();
        Class<?> wildcardClass16 = objArrayFillStrategy15.getClass();
        Object obj17 = new Object();
        Class<?> wildcardClass18 = obj17.getClass();
        ResultShape<Object[]> objArrayResultShape19 = ResultShapeInputs.nested();
        ResultShape<Object[]> objArrayResultShape20 = ResultShapeInputs.nested();
        List<ResultShape<?>> wildcardResultShapeList21 = objArrayResultShape20.getChildren();
        boolean boolean22 = objArrayResultShape19.isParent(objArrayResultShape20);
        ResultShape<Object[]> objArrayResultShape23 = ResultShapeInputs.nested();
        boolean boolean24 = objArrayResultShape19.isParent(objArrayResultShape23);
        Class<?> wildcardClass25 = objArrayResultShape19.getClass();
        Object obj26 = new Object();
        Class<?> wildcardClass27 = obj26.getClass();
        Object obj28 = new Object();
        Class<?> wildcardClass29 = obj28.getClass();
        FillStrategy<Object> objFillStrategy30 = null;
        ResultShape<Object> objResultShape31 = new ResultShape<Object>((Class<Object>) wildcardClass29, objFillStrategy30);
        Class[] classArray33 = new Class[6];
        @SuppressWarnings("unchecked")
        Class<?>[] wildcardClassArray34 = (Class<?>[]) classArray33;
        wildcardClassArray34[0] = wildcardClass12;
        wildcardClassArray34[1] = wildcardClass16;
        wildcardClassArray34[2] = wildcardClass18;
        wildcardClassArray34[3] = wildcardClass25;
        wildcardClassArray34[4] = wildcardClass27;
        wildcardClassArray34[5] = wildcardClass29;
        ResultShape<Object[]> objArrayResultShape47 = objArrayResultShape9.add(wildcardClassArray34);
        ResultShape<Object[]> objArrayResultShape48 = ResultShapeInputs.nested();
        List<ResultShape<?>> wildcardResultShapeList49 = objArrayResultShape48.getChildren();
        ResultShape<ResultShapeInputs.Student> studentResultShape50 = ResultShapeInputs.bean();
        Class<?> wildcardClass51 = studentResultShape50.getClass();
        ResultShape<Object[]> objArrayResultShape52 = ResultShapeInputs.nested();
        boolean boolean53 = objArrayResultShape52.isCompound();
        FillStrategy<Object[]> objArrayFillStrategy54 = objArrayResultShape52.getStrategy();
        Class<?> wildcardClass55 = objArrayFillStrategy54.getClass();
        Object obj56 = new Object();
        Class<?> wildcardClass57 = obj56.getClass();
        ResultShape<Object[]> objArrayResultShape58 = ResultShapeInputs.nested();
        ResultShape<Object[]> objArrayResultShape59 = ResultShapeInputs.nested();
        List<ResultShape<?>> wildcardResultShapeList60 = objArrayResultShape59.getChildren();
        boolean boolean61 = objArrayResultShape58.isParent(objArrayResultShape59);
        ResultShape<Object[]> objArrayResultShape62 = ResultShapeInputs.nested();
        boolean boolean63 = objArrayResultShape58.isParent(objArrayResultShape62);
        Class<?> wildcardClass64 = objArrayResultShape58.getClass();
        Object obj65 = new Object();
        Class<?> wildcardClass66 = obj65.getClass();
        Object obj67 = new Object();
        Class<?> wildcardClass68 = obj67.getClass();
        FillStrategy<Object> objFillStrategy69 = null;
        ResultShape<Object> objResultShape70 = new ResultShape<Object>((Class<Object>) wildcardClass68, objFillStrategy69);
        Class[] classArray72 = new Class[6];
        @SuppressWarnings("unchecked")
        Class<?>[] wildcardClassArray73 = (Class<?>[]) classArray72;
        wildcardClassArray73[0] = wildcardClass51;
        wildcardClassArray73[1] = wildcardClass55;
        wildcardClassArray73[2] = wildcardClass57;
        wildcardClassArray73[3] = wildcardClass64;
        wildcardClassArray73[4] = wildcardClass66;
        wildcardClassArray73[5] = wildcardClass68;
        ResultShape<Object[]> objArrayResultShape86 = objArrayResultShape48.add(wildcardClassArray73);
        String[] strArray87 = ResultShapeInputs.aliases();
        Object[] objArray88 = objArrayResultShape7.pack((Object[]) wildcardClassArray34, wildcardClassArray73, strArray87);
        Class<?>[] wildcardClassArray89 = null;
        String[] strArray90 = ResultShapeInputs.aliases();
        try {
            Object[] objArray91 = objArrayResultShape0.pack((Object[]) wildcardClassArray34, wildcardClassArray89, strArray90);
            fail("Expected exception of type java.lang.NullPointerException; message: Cannot invoke \"Object.getClass()\" because "
                    + "\"values\" is null");
        } catch (NullPointerException e) {
        }
        assertNotNull(objArrayResultShape0);
        assertNotNull(wildcardResultShapeList1);
        assertNotNull(wildcardResultShapeList2);
        assertNotNull(objArrayResultShape3);
        assertNotNull(classArray5);
        assertArrayEquals(classArray5, new Class[] {});
        assertNotNull(wildcardClassArray6);
        assertArrayEquals(wildcardClassArray6, new Class[] {});
        assertNotNull(objArrayResultShape7);
        assertNotNull(objArrayClass8);
        assertNotNull(objArrayResultShape9);
        assertNotNull(wildcardResultShapeList10);
        assertNotNull(studentResultShape11);
        assertNotNull(wildcardClass12);
        assertNotNull(objArrayResultShape13);
        assertTrue(boolean14 == true, "'" + boolean14 + "' != '" + true + "'");
        assertNotNull(objArrayFillStrategy15);
        assertNotNull(wildcardClass16);
        assertNotNull(wildcardClass18);
        assertNotNull(objArrayResultShape19);
        assertNotNull(objArrayResultShape20);
        assertNotNull(wildcardResultShapeList21);
        assertTrue(boolean22 == false, "'" + boolean22 + "' != '" + false + "'");
        assertNotNull(objArrayResultShape23);
        assertTrue(boolean24 == false, "'" + boolean24 + "' != '" + false + "'");
        assertNotNull(wildcardClass25);
        assertNotNull(wildcardClass27);
        assertNotNull(wildcardClass29);
        assertNotNull(classArray33);
        assertArrayEquals(classArray33, new Class[] { ResultShape.class, FillStrategy.Array.class, Object.class, ResultShape.class,
                Object.class, Object.class });
        assertNotNull(wildcardClassArray34);
        assertArrayEquals(wildcardClassArray34, new Class[] { ResultShape.class, FillStrategy.Array.class, Object.class, ResultShape.class,
                Object.class, Object.class });
        assertNotNull(objArrayResultShape47);
        assertNotNull(objArrayResultShape48);
        assertNotNull(wildcardResultShapeList49);
        assertNotNull(studentResultShape50);
        assertNotNull(wildcardClass51);
        assertNotNull(objArrayResultShape52);
        assertTrue(boolean53 == true, "'" + boolean53 + "' != '" + true + "'");
        assertNotNull(objArrayFillStrategy54);
        assertNotNull(wildcardClass55);
        assertNotNull(wildcardClass57);
        assertNotNull(objArrayResultShape58);
        assertNotNull(objArrayResultShape59);
        assertNotNull(wildcardResultShapeList60);
        assertTrue(boolean61 == false, "'" + boolean61 + "' != '" + false + "'");
        assertNotNull(objArrayResultShape62);
        assertTrue(boolean63 == false, "'" + boolean63 + "' != '" + false + "'");
        assertNotNull(wildcardClass64);
        assertNotNull(wildcardClass66);
        assertNotNull(wildcardClass68);
        assertNotNull(classArray72);
        assertArrayEquals(classArray72, new Class[] { ResultShape.class, FillStrategy.Array.class, Object.class, ResultShape.class,
                Object.class, Object.class });
        assertNotNull(wildcardClassArray73);
        assertArrayEquals(wildcardClassArray73, new Class[] { ResultShape.class, FillStrategy.Array.class, Object.class, ResultShape.class,
                Object.class, Object.class });
        assertNotNull(objArrayResultShape86);
        assertNotNull(strArray87);
        assertArrayEquals(strArray87, new String[] { "name", "age", "surname" });
        assertNotNull(objArray88);
        assertEquals(Arrays.deepToString(objArray88), "[class org.apache.openjpa.kernel.ResultShape, [class "
                + "org.apache.openjpa.kernel.FillStrategy$Array, class java.lang.Object]]");
        assertNotNull(strArray90);
        assertArrayEquals(strArray90, new String[] { "name", "age", "surname" });
    }

    // Costruzione | Costruttori per array e argLength della shape vuota.
    @Test
    public void r2s2_test165() throws Throwable {
        ResultShape<Object[]> objArrayResultShape0 = ResultShapeInputs.flat();
        Class<Object[]> objArrayClass1 = objArrayResultShape0.getType();
        FillStrategy<Object[]> objArrayFillStrategy2 = ResultShapeInputs.arrayStrategy();
        ResultShape<Object[]> objArrayResultShape3 = new ResultShape<Object[]>(objArrayClass1, objArrayFillStrategy2);
        ResultShape<Object[]> objArrayResultShape4 = new ResultShape<Object[]>(objArrayClass1);
        int int5 = objArrayResultShape4.argLength();
        Set<ResultShape<?>> wildcardResultShapeSet6 = objArrayResultShape4.getParents();
        assertNotNull(objArrayResultShape0);
        assertNotNull(objArrayClass1);
        assertNotNull(objArrayFillStrategy2);
        assertTrue(int5 == 1, "'" + int5 + "' != '" + 1 + "'");
        assertNotNull(wildcardResultShapeSet6);
    }

    // Struttura | nest con shape nulla.
    @Test
    public void r2s2_test186() throws Throwable {
        ResultShape<Object[]> objArrayResultShape0 = ResultShapeInputs.flat();
        ResultShape<Object[]> objArrayResultShape1 = ResultShapeInputs.nested();
        int int2 = objArrayResultShape1.length();
        String str3 = objArrayResultShape1.toString();
        boolean boolean4 = objArrayResultShape1.isNested();
        ResultShape<Object[]> objArrayResultShape5 = objArrayResultShape0.nest(objArrayResultShape1);
        ResultShape<Object[]> objArrayResultShape6 = null;
        try {
            ResultShape<Object[]> objArrayResultShape7 = objArrayResultShape1.nest(objArrayResultShape6);
            fail("Expected exception of type java.lang.NullPointerException; message: Cannot invoke "
                    + "\"org.apache.openjpa.kernel.ResultShape.isParent(org.apache.openjpa.kernel.ResultShape)\" because \"shape\" is null");
        } catch (NullPointerException e) {
        }
        assertNotNull(objArrayResultShape0);
        assertNotNull(objArrayResultShape1);
        assertTrue(int2 == 2, "'" + int2 + "' != '" + 2 + "'");
        assertEquals(str3, "Object[]{String, Object[]{Integer, String}}", "'" + str3 + "' != '" +
                "Object[]{String, Object[]{Integer, String}}" + "'");
        assertTrue(boolean4 == false, "'" + boolean4 + "' != '" + false + "'");
        assertNotNull(objArrayResultShape5);
    }

    // Struttura | Overload di nest con strategia e array di tipi vuoto.
    @Test
    public void r2s2_test202() throws Throwable {
        ResultShape<Object[]> objArrayResultShape0 = ResultShapeInputs.nested();
        List<ResultShape<?>> wildcardResultShapeList1 = objArrayResultShape0.getChildren();
        boolean boolean2 = objArrayResultShape0.isCompound();
        FillStrategy<Object[]> objArrayFillStrategy3 = objArrayResultShape0.getStrategy();
        boolean boolean4 = objArrayResultShape0.isPrimitive();
        boolean boolean5 = objArrayResultShape0.isPrimitive();
        boolean boolean6 = objArrayResultShape0.isPrimitive();
        ResultShape<Object[]> objArrayResultShape7 = ResultShapeInputs.nested();
        Class[] classArray9 = new Class[0];
        @SuppressWarnings("unchecked")
        Class<?>[] wildcardClassArray10 = (Class<?>[]) classArray9;
        ResultShape<Object[]> objArrayResultShape11 = objArrayResultShape7.add((Class<?>[]) classArray9);
        Class<Object[]> objArrayClass12 = objArrayResultShape11.getType();
        FillStrategy<Object[]> objArrayFillStrategy13 = ResultShapeInputs.arrayStrategy();
        ResultShape<Object[]> objArrayResultShape14 = ResultShapeInputs.nested();
        Class[] classArray16 = new Class[0];
        @SuppressWarnings("unchecked")
        Class<?>[] wildcardClassArray17 = (Class<?>[]) classArray16;
        ResultShape<Object[]> objArrayResultShape18 = objArrayResultShape14.add((Class<?>[]) classArray16);
        try {
            ResultShape<Object[]> objArrayResultShape19 = objArrayResultShape0.nest(objArrayClass12, (FillStrategy) objArrayFillStrategy13,
                    (Class<?>[]) classArray16);
            fail("Expected exception of type java.lang.UnsupportedOperationException; message: Can not add/nest shape to "
                    + "primitive shape Object[]");
        } catch (UnsupportedOperationException e) {
        }
        assertNotNull(objArrayResultShape0);
        assertNotNull(wildcardResultShapeList1);
        assertTrue(boolean2 == true, "'" + boolean2 + "' != '" + true + "'");
        assertNotNull(objArrayFillStrategy3);
        assertTrue(boolean4 == false, "'" + boolean4 + "' != '" + false + "'");
        assertTrue(boolean5 == false, "'" + boolean5 + "' != '" + false + "'");
        assertTrue(boolean6 == false, "'" + boolean6 + "' != '" + false + "'");
        assertNotNull(objArrayResultShape7);
        assertNotNull(classArray9);
        assertArrayEquals(classArray9, new Class[] {});
        assertNotNull(wildcardClassArray10);
        assertArrayEquals(wildcardClassArray10, new Class[] {});
        assertNotNull(objArrayResultShape11);
        assertNotNull(objArrayClass12);
        assertNotNull(objArrayFillStrategy13);
        assertNotNull(objArrayResultShape14);
        assertNotNull(classArray16);
        assertArrayEquals(classArray16, new Class[] {});
        assertNotNull(wildcardClassArray17);
        assertArrayEquals(wildcardClassArray17, new Class[] {});
        assertNotNull(objArrayResultShape18);
    }

    // Struttura | nest con una shape esistente su un ricevente primitivo.
    @Test
    public void r2s2_test209() throws Throwable {
        ResultShape<Object[]> objArrayResultShape0 = ResultShapeInputs.nested();
        Class[] classArray2 = new Class[0];
        @SuppressWarnings("unchecked")
        Class<?>[] wildcardClassArray3 = (Class<?>[]) classArray2;
        ResultShape<Object[]> objArrayResultShape4 = objArrayResultShape0.add((Class<?>[]) classArray2);
        Class<Object[]> objArrayClass5 = objArrayResultShape4.getType();
        ResultShape<Object[]> objArrayResultShape6 = ResultShapeInputs.flat();
        Class<Object[]> objArrayClass7 = objArrayResultShape6.getType();
        FillStrategy<Object[]> objArrayFillStrategy8 = ResultShapeInputs.arrayStrategy();
        ResultShape<Object[]> objArrayResultShape9 = new ResultShape<Object[]>(objArrayClass7, objArrayFillStrategy8);
        ResultShape<Object[]> objArrayResultShape10 = new ResultShape<Object[]>(objArrayClass5, objArrayFillStrategy8);
        ResultShape<Object[]> objArrayResultShape11 = ResultShapeInputs.nested();
        int int12 = objArrayResultShape11.length();
        FillStrategy<Object[]> objArrayFillStrategy13 = objArrayResultShape11.getStrategy();
        ResultShape<Object[]> objArrayResultShape15 = new ResultShape<Object[]>(objArrayClass5, objArrayFillStrategy13, true);
        ResultShape<Object[]> objArrayResultShape16 = ResultShapeInputs.flat();
        Class<Object[]> objArrayClass17 = objArrayResultShape16.getType();
        FillStrategy<Object[]> objArrayFillStrategy18 = ResultShapeInputs.arrayStrategy();
        ResultShape<Object[]> objArrayResultShape19 = new ResultShape<Object[]>(objArrayClass17, objArrayFillStrategy18);
        ResultShape<Object[]> objArrayResultShape20 = new ResultShape<Object[]>(objArrayClass17);
        int int21 = objArrayResultShape20.argLength();
        ResultShape<Object[]> objArrayResultShape22 = ResultShapeInputs.nested();
        ResultShape<Object[]> objArrayResultShape23 = ResultShapeInputs.nested();
        List<ResultShape<?>> wildcardResultShapeList24 = objArrayResultShape23.getChildren();
        boolean boolean25 = objArrayResultShape22.isParent(objArrayResultShape23);
        ResultShape<Object[]> objArrayResultShape27 = objArrayResultShape22.setAlias("hi!");
        List<Class<?>> wildcardClassList28 = objArrayResultShape22.getCompositeTypes();
        boolean boolean29 = objArrayResultShape22.isNesting();
        ResultShape<Object[]> objArrayResultShape30 = objArrayResultShape20.nest(objArrayResultShape22);
        Set<ResultShape<?>> wildcardResultShapeSet31 = objArrayResultShape22.getParents();
        boolean boolean32 = objArrayResultShape22.isNesting();
        try {
            ResultShape<Object[]> objArrayResultShape33 = objArrayResultShape15.nest(objArrayResultShape22);
            fail("Expected exception of type java.lang.UnsupportedOperationException; message: Can not add/nest shape to "
                    + "primitive shape Object[]");
        } catch (UnsupportedOperationException e) {
        }
        assertNotNull(objArrayResultShape0);
        assertNotNull(classArray2);
        assertArrayEquals(classArray2, new Class[] {});
        assertNotNull(wildcardClassArray3);
        assertArrayEquals(wildcardClassArray3, new Class[] {});
        assertNotNull(objArrayResultShape4);
        assertNotNull(objArrayClass5);
        assertNotNull(objArrayResultShape6);
        assertNotNull(objArrayClass7);
        assertNotNull(objArrayFillStrategy8);
        assertNotNull(objArrayResultShape11);
        assertTrue(int12 == 2, "'" + int12 + "' != '" + 2 + "'");
        assertNotNull(objArrayFillStrategy13);
        assertNotNull(objArrayResultShape16);
        assertNotNull(objArrayClass17);
        assertNotNull(objArrayFillStrategy18);
        assertTrue(int21 == 1, "'" + int21 + "' != '" + 1 + "'");
        assertNotNull(objArrayResultShape22);
        assertNotNull(objArrayResultShape23);
        assertNotNull(wildcardResultShapeList24);
        assertTrue(boolean25 == false, "'" + boolean25 + "' != '" + false + "'");
        assertNotNull(objArrayResultShape27);
        assertNotNull(wildcardClassList28);
        assertTrue(boolean29 == true, "'" + boolean29 + "' != '" + true + "'");
        assertNotNull(objArrayResultShape30);
        assertNotNull(wildcardResultShapeSet31);
        assertTrue(boolean32 == true, "'" + boolean32 + "' != '" + true + "'");
    }

    // Struttura | isParent con argomento nullo.
    @Test
    public void r2s2_test265() throws Throwable {
        ResultShape<Object[]> objArrayResultShape0 = ResultShapeInputs.flat();
        ResultShape<Object[]> objArrayResultShape1 = ResultShapeInputs.nested();
        int int2 = objArrayResultShape1.length();
        String str3 = objArrayResultShape1.toString();
        boolean boolean4 = objArrayResultShape1.isNested();
        ResultShape<Object[]> objArrayResultShape5 = objArrayResultShape0.nest(objArrayResultShape1);
        List<Class<?>> wildcardClassList6 = objArrayResultShape5.getCompositeTypes();
        String str7 = objArrayResultShape5.toString();
        ResultShape<Object[]> objArrayResultShape8 = null;
        try {
            boolean boolean9 = objArrayResultShape5.isParent(objArrayResultShape8);
            fail("Expected exception of type java.lang.NullPointerException; message: Cannot invoke "
                    + "\"org.apache.openjpa.kernel.ResultShape.getParents()\" because \"p\" is null");
        } catch (NullPointerException e) {
        }
        assertNotNull(objArrayResultShape0);
        assertNotNull(objArrayResultShape1);
        assertTrue(int2 == 2, "'" + int2 + "' != '" + 2 + "'");
        assertEquals(str3, "Object[]{String, Object[]{Integer, String}}", "'" + str3 + "' != '" +
                "Object[]{String, Object[]{Integer, String}}" + "'");
        assertTrue(boolean4 == false, "'" + boolean4 + "' != '" + false + "'");
        assertNotNull(objArrayResultShape5);
        assertNotNull(wildcardClassList6);
        assertEquals(str7, "Object[]{String, Integer, String, Object[]{String, Object[]{Integer, String}}}", "'" + str7 + "' != '" +
                "Object[]{String, Integer, String, Object[]{String, Object[]{Integer, String}}}" + "'");
    }

    // Proprietà | Lettura di tipi e strategia della shape piatta.
    @Test
    public void r2s2_test316() throws Throwable {
        ResultShape<Object[]> objArrayResultShape0 = ResultShapeInputs.flat();
        List<Class<?>> wildcardClassList1 = objArrayResultShape0.getTypes();
        FillStrategy<Object[]> objArrayFillStrategy2 = objArrayResultShape0.getStrategy();
        assertNotNull(objArrayResultShape0);
        assertNotNull(wildcardClassList1);
        assertNotNull(objArrayFillStrategy2);
    }

    // Packing con risultato | Due risultati diretti con tipi annidati verificati con deepToString.
    @Test
    public void r2s2_test385() throws Throwable {
        ResultShape<Object[]> objArrayResultShape0 = ResultShapeInputs.nested();
        Class[] classArray2 = new Class[0];
        @SuppressWarnings("unchecked")
        Class<?>[] wildcardClassArray3 = (Class<?>[]) classArray2;
        ResultShape<Object[]> objArrayResultShape4 = objArrayResultShape0.add((Class<?>[]) classArray2);
        Class<Object[]> objArrayClass5 = objArrayResultShape4.getType();
        int int6 = objArrayResultShape4.argLength();
        List<Class<?>> wildcardClassList7 = objArrayResultShape4.getCompositeTypes();
        ResultShape<Object[]> objArrayResultShape8 = ResultShapeInputs.nested();
        int int9 = objArrayResultShape8.length();
        String str10 = objArrayResultShape8.toString();
        boolean boolean11 = objArrayResultShape8.isPrimitive();
        String str12 = objArrayResultShape8.toString();
        String str13 = objArrayResultShape8.toString();
        Class<Object[]> objArrayClass14 = objArrayResultShape8.getType();
        Class<?>[] wildcardClassArray15 = ResultShapeInputs.types();
        ResultShape<Object[]> objArrayResultShape16 = ResultShapeInputs.nested();
        boolean boolean17 = objArrayResultShape16.isCompound();
        FillStrategy<Object[]> objArrayFillStrategy18 = objArrayResultShape16.getStrategy();
        ResultShape<Object[]> objArrayResultShape19 = ResultShapeInputs.nested();
        List<ResultShape<?>> wildcardResultShapeList20 = objArrayResultShape19.getChildren();
        ResultShape<ResultShapeInputs.Student> studentResultShape21 = ResultShapeInputs.bean();
        Class<?> wildcardClass22 = studentResultShape21.getClass();
        ResultShape<Object[]> objArrayResultShape23 = ResultShapeInputs.nested();
        boolean boolean24 = objArrayResultShape23.isCompound();
        FillStrategy<Object[]> objArrayFillStrategy25 = objArrayResultShape23.getStrategy();
        Class<?> wildcardClass26 = objArrayFillStrategy25.getClass();
        Object obj27 = new Object();
        Class<?> wildcardClass28 = obj27.getClass();
        ResultShape<Object[]> objArrayResultShape29 = ResultShapeInputs.nested();
        ResultShape<Object[]> objArrayResultShape30 = ResultShapeInputs.nested();
        List<ResultShape<?>> wildcardResultShapeList31 = objArrayResultShape30.getChildren();
        boolean boolean32 = objArrayResultShape29.isParent(objArrayResultShape30);
        ResultShape<Object[]> objArrayResultShape33 = ResultShapeInputs.nested();
        boolean boolean34 = objArrayResultShape29.isParent(objArrayResultShape33);
        Class<?> wildcardClass35 = objArrayResultShape29.getClass();
        Object obj36 = new Object();
        Class<?> wildcardClass37 = obj36.getClass();
        Object obj38 = new Object();
        Class<?> wildcardClass39 = obj38.getClass();
        FillStrategy<Object> objFillStrategy40 = null;
        ResultShape<Object> objResultShape41 = new ResultShape<Object>((Class<Object>) wildcardClass39, objFillStrategy40);
        Class[] classArray43 = new Class[6];
        @SuppressWarnings("unchecked")
        Class<?>[] wildcardClassArray44 = (Class<?>[]) classArray43;
        wildcardClassArray44[0] = wildcardClass22;
        wildcardClassArray44[1] = wildcardClass26;
        wildcardClassArray44[2] = wildcardClass28;
        wildcardClassArray44[3] = wildcardClass35;
        wildcardClassArray44[4] = wildcardClass37;
        wildcardClassArray44[5] = wildcardClass39;
        ResultShape<Object[]> objArrayResultShape57 = objArrayResultShape19.add(wildcardClassArray44);
        ResultShape<Object[]> objArrayResultShape58 = objArrayResultShape16.add(wildcardClassArray44);
        String[] strArray59 = ResultShapeInputs.aliases();
        Object[] objArray60 = objArrayResultShape8.pack((Object[]) wildcardClassArray15, wildcardClassArray44, strArray59);
        ResultShape<Object[]> objArrayResultShape61 = objArrayResultShape4.add(wildcardClassArray44);
        assertNotNull(objArrayResultShape0);
        assertNotNull(classArray2);
        assertArrayEquals(classArray2, new Class[] {});
        assertNotNull(wildcardClassArray3);
        assertArrayEquals(wildcardClassArray3, new Class[] {});
        assertNotNull(objArrayResultShape4);
        assertNotNull(objArrayClass5);
        assertTrue(int6 == 3, "'" + int6 + "' != '" + 3 + "'");
        assertNotNull(wildcardClassList7);
        assertNotNull(objArrayResultShape8);
        assertTrue(int9 == 2, "'" + int9 + "' != '" + 2 + "'");
        assertEquals(str10, "Object[]{String, Object[]{Integer, String}}", "'" + str10 + "' != '" +
                "Object[]{String, Object[]{Integer, String}}" + "'");
        assertTrue(boolean11 == false, "'" + boolean11 + "' != '" + false + "'");
        assertEquals(str12, "Object[]{String, Object[]{Integer, String}}", "'" + str12 + "' != '" +
                "Object[]{String, Object[]{Integer, String}}" + "'");
        assertEquals(str13, "Object[]{String, Object[]{Integer, String}}", "'" + str13 + "' != '" +
                "Object[]{String, Object[]{Integer, String}}" + "'");
        assertNotNull(objArrayClass14);
        assertNotNull(wildcardClassArray15);
        assertArrayEquals(wildcardClassArray15, new Class[] { String.class, Integer.class, String.class });
        assertNotNull(objArrayResultShape16);
        assertTrue(boolean17 == true, "'" + boolean17 + "' != '" + true + "'");
        assertNotNull(objArrayFillStrategy18);
        assertNotNull(objArrayResultShape19);
        assertNotNull(wildcardResultShapeList20);
        assertNotNull(studentResultShape21);
        assertNotNull(wildcardClass22);
        assertNotNull(objArrayResultShape23);
        assertTrue(boolean24 == true, "'" + boolean24 + "' != '" + true + "'");
        assertNotNull(objArrayFillStrategy25);
        assertNotNull(wildcardClass26);
        assertNotNull(wildcardClass28);
        assertNotNull(objArrayResultShape29);
        assertNotNull(objArrayResultShape30);
        assertNotNull(wildcardResultShapeList31);
        assertTrue(boolean32 == false, "'" + boolean32 + "' != '" + false + "'");
        assertNotNull(objArrayResultShape33);
        assertTrue(boolean34 == false, "'" + boolean34 + "' != '" + false + "'");
        assertNotNull(wildcardClass35);
        assertNotNull(wildcardClass37);
        assertNotNull(wildcardClass39);
        assertNotNull(classArray43);
        assertArrayEquals(classArray43, new Class[] { ResultShape.class, FillStrategy.Array.class, Object.class, ResultShape.class,
                Object.class, Object.class });
        assertNotNull(wildcardClassArray44);
        assertArrayEquals(wildcardClassArray44, new Class[] { ResultShape.class, FillStrategy.Array.class, Object.class, ResultShape.class,
                Object.class, Object.class });
        assertNotNull(objArrayResultShape57);
        assertNotNull(objArrayResultShape58);
        assertNotNull(strArray59);
        assertArrayEquals(strArray59, new String[] { "name", "age", "surname" });
        assertNotNull(objArray60);
        assertEquals(Arrays.deepToString(objArray60), "[class java.lang.String, [class java.lang.Integer, class java.lang.String]]");
        assertNotNull(objArrayResultShape61);
    }

    // Struttura | add vuoto su struttura annidata con verifica di isNesting.
    @Test
    public void r2s2_test417() throws Throwable {
        ResultShape<Object[]> objArrayResultShape0 = ResultShapeInputs.nested();
        Class[] classArray2 = new Class[0];
        @SuppressWarnings("unchecked")
        Class<?>[] wildcardClassArray3 = (Class<?>[]) classArray2;
        ResultShape<Object[]> objArrayResultShape4 = objArrayResultShape0.add((Class<?>[]) classArray2);
        boolean boolean5 = objArrayResultShape4.isNesting();
        Set<ResultShape<?>> wildcardResultShapeSet6 = objArrayResultShape4.getParents();
        assertNotNull(objArrayResultShape0);
        assertNotNull(classArray2);
        assertArrayEquals(classArray2, new Class[] {});
        assertNotNull(wildcardClassArray3);
        assertArrayEquals(wildcardClassArray3, new Class[] {});
        assertNotNull(objArrayResultShape4);
        assertTrue(boolean5 == true, "'" + boolean5 + "' != '" + true + "'");
        assertNotNull(wildcardResultShapeSet6);
    }
}
