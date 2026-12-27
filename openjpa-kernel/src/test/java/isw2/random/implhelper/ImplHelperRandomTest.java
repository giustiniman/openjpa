package isw2.random.implhelper;

import isw2.random.inputs.ImplHelperInputs;
import java.util.BitSet;
import java.util.Collection;
import java.util.Objects;
import org.apache.openjpa.conf.OpenJPAConfiguration;
import org.apache.openjpa.enhance.PersistenceCapable;
import org.apache.openjpa.enhance.ReflectingPersistenceCapable;
import org.apache.openjpa.kernel.FetchConfiguration;
import org.apache.openjpa.kernel.OpenJPAStateManager;
import org.apache.openjpa.kernel.PCState;
import org.apache.openjpa.kernel.StoreContext;
import org.apache.openjpa.kernel.StoreManager;
import org.apache.openjpa.meta.ClassMetaData;
import org.apache.openjpa.meta.FieldMetaData;
import org.apache.openjpa.util.ImplHelper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

// Randoop 4.3.4, R3.3 selection. rXsY_testNNN identifies the campaign, seed and original test.
@TestMethodOrder(MethodOrderer.MethodName.class)
public class ImplHelperRandomTest {

    @AfterEach
    public void teardown() {
        ImplHelperInputs.cleanUp();
    }

    // Operazioni ausiliarie | generateFieldValue senza metadati di campo.
    @Test
    public void r1s0_test002() throws Throwable {
        StoreContext storeContext0 = null;
        FieldMetaData fieldMetaData1 = null;
        try {
            Object obj2 = ImplHelper.generateFieldValue(storeContext0, fieldMetaData1);
            fail("Expected exception of type java.lang.NullPointerException; message: Cannot invoke "
                    + "\"org.apache.openjpa.meta.FieldMetaData.getDefiningMetaData()\" because \"fmd\" is null");
        } catch (NullPointerException e) {
        }
    }

    // Operazioni ausiliarie | generateIdentityValue senza metadati di classe.
    @Test
    public void r1s0_test003() throws Throwable {
        StoreContext storeContext0 = null;
        ClassMetaData classMetaData1 = null;
        try {
            Object obj3 = ImplHelper.generateIdentityValue(storeContext0, classMetaData1, 0);
            fail("Expected exception of type java.lang.NullPointerException; message: Cannot invoke "
                    + "\"org.apache.openjpa.meta.ClassMetaData.getIdentityStrategy()\" because \"meta\" is null");
        } catch (NullPointerException e) {
        }
    }

    // Operazioni ausiliarie | registerUnenhancedInstance con riferimenti nulli.
    @Test
    public void r1s0_test006() throws Throwable {
        Object obj0 = null;
        PersistenceCapable persistenceCapable1 = null;
        try {
            ImplHelper.registerUnenhancedInstance(obj0, persistenceCapable1);
            fail("Expected exception of type java.lang.IllegalArgumentException; message: Null references not supported");
        } catch (IllegalArgumentException e) {
        }
    }

    // Operazioni ausiliarie | getUpdateFields senza state manager.
    @Test
    public void r1s0_test007() throws Throwable {
        OpenJPAStateManager openJPAStateManager0 = null;
        try {
            BitSet bitSet1 = ImplHelper.getUpdateFields(openJPAStateManager0);
            fail("Expected exception of type java.lang.NullPointerException; message: Cannot invoke "
                    + "\"org.apache.openjpa.kernel.OpenJPAStateManager.getPCState()\" because \"sm\" is null");
        } catch (NullPointerException e) {
        }
    }

    // Operazioni ausiliarie | loadAll con collezione nulla.
    @Test
    public void r1s0_test011() throws Throwable {
        Collection collection0 = null;
        StoreManager storeManager1 = null;
        PCState pCState2 = null;
        FetchConfiguration fetchConfiguration4 = null;
        try {
            Collection collection6 = ImplHelper.loadAll(collection0, storeManager1, pCState2, (int) '#', fetchConfiguration4, (Object) 100);
            fail("Expected exception of type java.lang.NullPointerException; message: Cannot invoke "
                    + "\"java.util.Collection.iterator()\" because \"sms\" is null");
        } catch (NullPointerException e) {
        }
    }

    // Operazioni ausiliarie | registerPersistenceCapable con un ReflectingPersistenceCapable nullo.
    @Test
    public void r1s0_test014() throws Throwable {
        ReflectingPersistenceCapable reflectingPersistenceCapable0 = null;
        try {
            ImplHelper.registerPersistenceCapable(reflectingPersistenceCapable0);
            fail("Expected exception of type java.lang.NullPointerException; message: Cannot invoke "
                    + "\"org.apache.openjpa.enhance.ReflectingPersistenceCapable.getManagedInstance()\" because \"pc\" is null");
        } catch (NullPointerException e) {
        }
    }

    // Assegnabilità | Primo tipo nullo e successivamente entrambi nulli.
    @Test
    public void r1s0_test101() throws Throwable {
        Class class0 = null;
        Class class1 = null;
        Class<?> wildcardClass3 = ImplHelper.getEntityClass((Object) true);
        boolean boolean4 = ImplHelper.isAssignable(class1, (Class) wildcardClass3);
        boolean boolean5 = ImplHelper.isAssignable(class0, class1);
        assertNotNull(wildcardClass3);
        assertTrue(boolean4 == false, "'" + boolean4 + "' != '" + false + "'");
        assertTrue(boolean5 == false, "'" + boolean5 + "' != '" + false + "'");
    }

    // Gestibilità | isManagedType su tipo ordinario con configurazione nulla.
    @Test
    public void r1s0_test222() throws Throwable {
        OpenJPAConfiguration openJPAConfiguration0 = null;
        ImplHelper implHelper1 = new ImplHelper();
        Class<?> wildcardClass2 = implHelper1.getClass();
        boolean boolean3 = ImplHelper.isManagedType(openJPAConfiguration0, (Class) wildcardClass2);
        Object obj4 = ImplHelper.getManagedInstance((Object) wildcardClass2);
        Object obj5 = ImplHelper.getManagedInstance(obj4);
        Class<?> wildcardClass6 = obj4.getClass();
        assertNotNull(wildcardClass2);
        assertTrue(boolean3 == false, "'" + boolean3 + "' != '" + false + "'");
        assertNotNull(obj4);
        assertEquals(obj4.toString(), "class org.apache.openjpa.util.ImplHelper");
        assertEquals(String.valueOf(obj4), "class org.apache.openjpa.util.ImplHelper");
        assertEquals(Objects.toString(obj4), "class org.apache.openjpa.util.ImplHelper");
        assertNotNull(obj5);
        assertEquals(obj5.toString(), "class org.apache.openjpa.util.ImplHelper");
        assertEquals(String.valueOf(obj5), "class org.apache.openjpa.util.ImplHelper");
        assertEquals(Objects.toString(obj5), "class org.apache.openjpa.util.ImplHelper");
        assertNotNull(wildcardClass6);
    }

    // Assegnabilità | Confronto tra tipi diversi ottenuti tramite getEntityClass e getManagedInstance.
    @Test
    public void r1s0_test238() throws Throwable {
        Class<?> wildcardClass1 = ImplHelper.getEntityClass((Object) 100);
        OpenJPAConfiguration openJPAConfiguration2 = null;
        ImplHelper implHelper3 = new ImplHelper();
        Class<?> wildcardClass4 = implHelper3.getClass();
        boolean boolean5 = ImplHelper.isManagedType(openJPAConfiguration2, (Class) wildcardClass4);
        Object obj6 = ImplHelper.getManagedInstance((Object) wildcardClass4);
        Object obj7 = ImplHelper.getManagedInstance(obj6);
        Class<?> wildcardClass8 = ImplHelper.getEntityClass(obj7);
        boolean boolean9 = ImplHelper.isAssignable((Class) wildcardClass1, (Class) wildcardClass8);
        assertNotNull(wildcardClass1);
        assertNotNull(wildcardClass4);
        assertTrue(boolean5 == false, "'" + boolean5 + "' != '" + false + "'");
        assertNotNull(obj6);
        assertEquals(obj6.toString(), "class org.apache.openjpa.util.ImplHelper");
        assertEquals(String.valueOf(obj6), "class org.apache.openjpa.util.ImplHelper");
        assertEquals(Objects.toString(obj6), "class org.apache.openjpa.util.ImplHelper");
        assertNotNull(obj7);
        assertEquals(obj7.toString(), "class org.apache.openjpa.util.ImplHelper");
        assertEquals(String.valueOf(obj7), "class org.apache.openjpa.util.ImplHelper");
        assertEquals(Objects.toString(obj7), "class org.apache.openjpa.util.ImplHelper");
        assertNotNull(wildcardClass8);
        assertTrue(boolean9 == false, "'" + boolean9 + "' != '" + false + "'");
    }

    // Gestibilità | isManageable su un intero ordinario.
    @Test
    public void r1s0_test272() throws Throwable {
        boolean boolean1 = ImplHelper.isManageable((Object) (-1));
        assertTrue(boolean1 == false, "'" + boolean1 + "' != '" + false + "'");
    }

    // Conversioni | getEntityClass su riferimento nullo.
    @Test
    public void r2s1_test032() throws Throwable {
        Object obj0 = null;
        Class<?> wildcardClass1 = ImplHelper.getEntityClass(obj0);
        assertNull(wildcardClass1);
    }

    // Gestibilità | isManageable su un mock PersistenceCapable.
    @Test
    public void r2s1_test067() throws Throwable {
        PersistenceCapable persistenceCapable0 = ImplHelperInputs.capable();
        boolean boolean1 = ImplHelper.isManageable((Object) persistenceCapable0);
        Class<?> wildcardClass2 = persistenceCapable0.getClass();
        ImplHelper.close((Object) persistenceCapable0);
        assertNotNull(persistenceCapable0);
        assertTrue(boolean1 == true, "'" + boolean1 + "' != '" + true + "'");
        assertNotNull(wildcardClass2);
    }

    // Conversioni | getEntityClass su booleano con verifica di risultato non nullo.
    @Test
    public void r2s1_test087() throws Throwable {
        Class<?> wildcardClass1 = ImplHelper.getEntityClass((Object) true);
        assertNotNull(wildcardClass1);
    }

    // Conversioni | Valore long conservato da getManagedInstance.
    @Test
    public void r2s1_test093() throws Throwable {
        Object obj1 = ImplHelper.getManagedInstance((Object) (-1L));
        assertEquals(obj1, (-1L), "'" + obj1 + "' != '" + (-1L) + "'");
    }

    // Gestibilità | Tipo registrato con configurazione nulla e confronto con la gestibilità del relativo oggetto Class.
    @Test
    public void r2s1_test121() throws Throwable {
        OpenJPAConfiguration openJPAConfiguration0 = null;
        Class<?> wildcardClass1 = ImplHelperInputs.registeredType();
        Class<?> wildcardClass2 = ImplHelperInputs.registeredType();
        boolean boolean3 = ImplHelper.isAssignable((Class) wildcardClass1, (Class) wildcardClass2);
        boolean boolean4 = ImplHelper.isManagedType(openJPAConfiguration0, (Class) wildcardClass1);
        Object obj5 = ImplHelper.getManagedInstance((Object) wildcardClass1);
        boolean boolean6 = ImplHelper.isManageable(obj5);
        assertNotNull(wildcardClass1);
        assertNotNull(wildcardClass2);
        assertTrue(boolean3 == true, "'" + boolean3 + "' != '" + true + "'");
        assertTrue(boolean4 == true, "'" + boolean4 + "' != '" + true + "'");
        assertNotNull(obj5);
        assertEquals(obj5.toString(), "class isw2.random.inputs.ImplHelperInputs$Student");
        assertEquals(String.valueOf(obj5), "class isw2.random.inputs.ImplHelperInputs$Student");
        assertEquals(Objects.toString(obj5), "class isw2.random.inputs.ImplHelperInputs$Student");
        assertTrue(boolean6 == false, "'" + boolean6 + "' != '" + false + "'");
    }

    // Operazioni ausiliarie | close su configurazione WARN senza eccezione con controllo del mock.
    @Test
    public void r2s1_test130() throws Throwable {
        OpenJPAConfiguration openJPAConfiguration0 = ImplHelperInputs.warn();
        ImplHelper.close((Object) openJPAConfiguration0);
        assertNotNull(openJPAConfiguration0);
    }

    // Conversioni | Conversione di un oggetto già PersistenceCapable e verifica del risultato non nullo.
    @Test
    public void r2s1_test213() throws Throwable {
        PersistenceCapable persistenceCapable0 = ImplHelperInputs.capable();
        Class<?> wildcardClass1 = persistenceCapable0.getClass();
        Class<?> wildcardClass3 = ImplHelper.getEntityClass((Object) 1);
        Class<?> wildcardClass4 = ImplHelper.getEntityClass((Object) wildcardClass3);
        Object obj5 = ImplHelper.getManagedInstance((Object) wildcardClass4);
        PersistenceCapable persistenceCapable6 = ImplHelper.toPersistenceCapable((Object) persistenceCapable0, obj5);
        ImplHelper.close((Object) persistenceCapable6);
        Class<?> wildcardClass8 = persistenceCapable6.getClass();
        assertNotNull(persistenceCapable0);
        assertNotNull(wildcardClass1);
        assertNotNull(wildcardClass3);
        assertNotNull(wildcardClass4);
        assertNotNull(obj5);
        assertEquals(obj5.toString(), "class java.lang.Class");
        assertEquals(String.valueOf(obj5), "class java.lang.Class");
        assertEquals(Objects.toString(obj5), "class java.lang.Class");
        assertNotNull(persistenceCapable6);
        assertNotNull(wildcardClass8);
    }

    // Conversioni | Oggetto Student registrato con contesto nullo e conversione con esito nullo.
    @Test
    public void r2s1_test231() throws Throwable {
        Object obj0 = ImplHelperInputs.registeredStudent();
        Class<?> wildcardClass1 = obj0.getClass();
        Object obj2 = null;
        PersistenceCapable persistenceCapable3 = ImplHelper.toPersistenceCapable(obj0, obj2);
        assertNotNull(obj0);
        assertNotNull(wildcardClass1);
        assertNull(persistenceCapable3);
    }

    // Conversioni | Conversione in PersistenceCapable di un riferimento nullo.
    @Test
    public void r2s1_test233() throws Throwable {
        Object obj0 = null;
        PersistenceCapable persistenceCapable2 = ImplHelper.toPersistenceCapable(obj0, (Object) (-1));
        assertNull(persistenceCapable2);
    }

    // Gestibilità | WARN applicato al tipo del mock e al tipo registrato.
    @Test
    public void r2s1_test261() throws Throwable {
        OpenJPAConfiguration openJPAConfiguration1 = ImplHelperInputs.warn();
        PersistenceCapable persistenceCapable2 = ImplHelper.toPersistenceCapable((Object) (short) -1, (Object) openJPAConfiguration1);
        PersistenceCapable persistenceCapable5 = ImplHelperInputs.capable();
        ImplHelper.registerUnenhancedInstance((Object) 100.0f, persistenceCapable5);
        ImplHelper.registerUnenhancedInstance((Object) (-1.0f), persistenceCapable5);
        Class<?> wildcardClass8 = persistenceCapable5.getClass();
        boolean boolean9 = ImplHelper.isManagedType(openJPAConfiguration1, (Class) wildcardClass8);
        Class<?> wildcardClass10 = ImplHelperInputs.registeredType();
        Class<?> wildcardClass11 = ImplHelperInputs.registeredType();
        PersistenceCapable persistenceCapable12 = ImplHelperInputs.capable();
        Class<?> wildcardClass13 = persistenceCapable12.getClass();
        boolean boolean14 = ImplHelper.isAssignable((Class) wildcardClass11, (Class) wildcardClass13);
        boolean boolean15 = ImplHelper.isAssignable((Class) wildcardClass10, (Class) wildcardClass11);
        boolean boolean16 = ImplHelper.isManagedType(openJPAConfiguration1, (Class) wildcardClass11);
        assertNotNull(openJPAConfiguration1);
        assertNull(persistenceCapable2);
        assertNotNull(persistenceCapable5);
        assertNotNull(wildcardClass8);
        assertTrue(boolean9 == true, "'" + boolean9 + "' != '" + true + "'");
        assertNotNull(wildcardClass10);
        assertNotNull(wildcardClass11);
        assertNotNull(persistenceCapable12);
        assertNotNull(wildcardClass13);
        assertTrue(boolean14 == false, "'" + boolean14 + "' != '" + false + "'");
        assertTrue(boolean15 == true, "'" + boolean15 + "' != '" + true + "'");
        assertTrue(boolean16 == false, "'" + boolean16 + "' != '" + false + "'");
    }

    // Gestibilità | UNSUPPORTED applicato al tipo registrato e al tipo del mock.
    @Test
    public void r2s1_test268() throws Throwable {
        OpenJPAConfiguration openJPAConfiguration0 = ImplHelperInputs.unsupported();
        Class<?> wildcardClass1 = ImplHelperInputs.registeredType();
        Class<?> wildcardClass2 = ImplHelperInputs.registeredType();
        boolean boolean3 = ImplHelper.isAssignable((Class) wildcardClass1, (Class) wildcardClass2);
        Class<?> wildcardClass4 = ImplHelperInputs.registeredType();
        PersistenceCapable persistenceCapable5 = ImplHelperInputs.capable();
        Class<?> wildcardClass6 = persistenceCapable5.getClass();
        boolean boolean7 = ImplHelper.isAssignable((Class) wildcardClass4, (Class) wildcardClass6);
        boolean boolean8 = ImplHelper.isAssignable((Class) wildcardClass1, (Class) wildcardClass6);
        boolean boolean9 = ImplHelper.isManagedType(openJPAConfiguration0, (Class) wildcardClass1);
        Class<?> wildcardClass10 = ImplHelperInputs.registeredType();
        Class<?> wildcardClass11 = ImplHelperInputs.registeredType();
        PersistenceCapable persistenceCapable12 = ImplHelperInputs.capable();
        Class<?> wildcardClass13 = persistenceCapable12.getClass();
        boolean boolean14 = ImplHelper.isAssignable((Class) wildcardClass11, (Class) wildcardClass13);
        boolean boolean15 = ImplHelper.isAssignable((Class) wildcardClass10, (Class) wildcardClass13);
        boolean boolean16 = ImplHelper.isManagedType(openJPAConfiguration0, (Class) wildcardClass10);
        PersistenceCapable persistenceCapable17 = ImplHelperInputs.capable();
        boolean boolean18 = ImplHelper.isManageable((Object) persistenceCapable17);
        Class<?> wildcardClass19 = persistenceCapable17.getClass();
        boolean boolean20 = ImplHelper.isManagedType(openJPAConfiguration0, (Class) wildcardClass19);
        Class<?> wildcardClass21 = openJPAConfiguration0.getClass();
        assertNotNull(openJPAConfiguration0);
        assertNotNull(wildcardClass1);
        assertNotNull(wildcardClass2);
        assertTrue(boolean3 == true, "'" + boolean3 + "' != '" + true + "'");
        assertNotNull(wildcardClass4);
        assertNotNull(persistenceCapable5);
        assertNotNull(wildcardClass6);
        assertTrue(boolean7 == false, "'" + boolean7 + "' != '" + false + "'");
        assertTrue(boolean8 == false, "'" + boolean8 + "' != '" + false + "'");
        assertTrue(boolean9 == false, "'" + boolean9 + "' != '" + false + "'");
        assertNotNull(wildcardClass10);
        assertNotNull(wildcardClass11);
        assertNotNull(persistenceCapable12);
        assertNotNull(wildcardClass13);
        assertTrue(boolean14 == false, "'" + boolean14 + "' != '" + false + "'");
        assertTrue(boolean15 == false, "'" + boolean15 + "' != '" + false + "'");
        assertTrue(boolean16 == false, "'" + boolean16 + "' != '" + false + "'");
        assertNotNull(persistenceCapable17);
        assertTrue(boolean18 == true, "'" + boolean18 + "' != '" + true + "'");
        assertNotNull(wildcardClass19);
        assertTrue(boolean20 == true, "'" + boolean20 + "' != '" + true + "'");
        assertNotNull(wildcardClass21);
    }

    // Assegnabilità | Tipo registrato e classe del mock non assegnabili.
    @Test
    public void r2s1_test295() throws Throwable {
        Class<?> wildcardClass0 = ImplHelperInputs.registeredType();
        PersistenceCapable persistenceCapable1 = ImplHelperInputs.capable();
        Class<?> wildcardClass2 = persistenceCapable1.getClass();
        boolean boolean3 = ImplHelper.isAssignable((Class) wildcardClass0, (Class) wildcardClass2);
        ImplHelper.close((Object) boolean3);
        assertNotNull(wildcardClass0);
        assertNotNull(persistenceCapable1);
        assertNotNull(wildcardClass2);
        assertTrue(boolean3 == false, "'" + boolean3 + "' != '" + false + "'");
    }

    // Operazioni ausiliarie | Due registrazioni con lo stesso mock e controllo di isManageable sul mock.
    @Test
    public void r2s1_test301() throws Throwable {
        PersistenceCapable persistenceCapable2 = ImplHelperInputs.capable();
        ImplHelper.registerUnenhancedInstance((Object) (short) -1, persistenceCapable2);
        boolean boolean4 = ImplHelper.isManageable((Object) persistenceCapable2);
        ImplHelper.registerUnenhancedInstance((Object) 10, persistenceCapable2);
        assertNotNull(persistenceCapable2);
        assertTrue(boolean4 == true, "'" + boolean4 + "' != '" + true + "'");
    }

    // Assegnabilità | Due riferimenti al tipo registrato e verifica del risultato positivo.
    @Test
    public void r2s1_test309() throws Throwable {
        Class<?> wildcardClass0 = ImplHelperInputs.registeredType();
        Class<?> wildcardClass1 = ImplHelperInputs.registeredType();
        boolean boolean2 = ImplHelper.isAssignable((Class) wildcardClass0, (Class) wildcardClass1);
        Object obj3 = ImplHelper.getManagedInstance((Object) boolean2);
        assertNotNull(wildcardClass0);
        assertNotNull(wildcardClass1);
        assertTrue(boolean2 == true, "'" + boolean2 + "' != '" + true + "'");
        assertEquals(obj3, true, "'" + obj3 + "' != '" + true + "'");
    }

    // Assegnabilità | Secondo tipo nullo con classe del primo valore disponibile.
    @Test
    public void r2s1_test346() throws Throwable {
        Class<?> wildcardClass1 = ImplHelper.getEntityClass((Object) (byte) 100);
        Class class2 = null;
        boolean boolean3 = ImplHelper.isAssignable((Class) wildcardClass1, class2);
        assertNotNull(wildcardClass1);
        assertTrue(boolean3 == false, "'" + boolean3 + "' != '" + false + "'");
    }

    // Gestibilità | Passaggio da UNSUPPORTED a SUPPORTED sullo stesso tipo registrato.
    @Test
    public void r2s1_test363() throws Throwable {
        OpenJPAConfiguration openJPAConfiguration0 = ImplHelperInputs.supported();
        OpenJPAConfiguration openJPAConfiguration1 = ImplHelperInputs.unsupported();
        OpenJPAConfiguration openJPAConfiguration2 = ImplHelperInputs.unsupported();
        Class<?> wildcardClass3 = ImplHelperInputs.registeredType();
        Class<?> wildcardClass4 = ImplHelperInputs.registeredType();
        boolean boolean5 = ImplHelper.isAssignable((Class) wildcardClass3, (Class) wildcardClass4);
        Class<?> wildcardClass6 = ImplHelperInputs.registeredType();
        PersistenceCapable persistenceCapable7 = ImplHelperInputs.capable();
        Class<?> wildcardClass8 = persistenceCapable7.getClass();
        boolean boolean9 = ImplHelper.isAssignable((Class) wildcardClass6, (Class) wildcardClass8);
        boolean boolean10 = ImplHelper.isAssignable((Class) wildcardClass3, (Class) wildcardClass8);
        boolean boolean11 = ImplHelper.isManagedType(openJPAConfiguration2, (Class) wildcardClass3);
        Class<?> wildcardClass12 = ImplHelperInputs.registeredType();
        Class<?> wildcardClass13 = ImplHelperInputs.registeredType();
        PersistenceCapable persistenceCapable14 = ImplHelperInputs.capable();
        Class<?> wildcardClass15 = persistenceCapable14.getClass();
        boolean boolean16 = ImplHelper.isAssignable((Class) wildcardClass13, (Class) wildcardClass15);
        boolean boolean17 = ImplHelper.isAssignable((Class) wildcardClass12, (Class) wildcardClass15);
        boolean boolean18 = ImplHelper.isManagedType(openJPAConfiguration2, (Class) wildcardClass12);
        boolean boolean19 = ImplHelper.isManagedType(openJPAConfiguration1, (Class) wildcardClass12);
        Class<?> wildcardClass21 = ImplHelperInputs.registeredType();
        PersistenceCapable persistenceCapable22 = ImplHelperInputs.capable();
        Class<?> wildcardClass23 = persistenceCapable22.getClass();
        boolean boolean24 = ImplHelper.isAssignable((Class) wildcardClass21, (Class) wildcardClass23);
        PersistenceCapable persistenceCapable25 = ImplHelper.toPersistenceCapable((Object) (byte) 10, (Object) wildcardClass21);
        boolean boolean26 = ImplHelper.isManagedType(openJPAConfiguration1, (Class) wildcardClass21);
        boolean boolean27 = ImplHelper.isManagedType(openJPAConfiguration0, (Class) wildcardClass21);
        Class<?> wildcardClass28 = ImplHelperInputs.registeredType();
        boolean boolean29 = ImplHelper.isManagedType(openJPAConfiguration0, (Class) wildcardClass28);
        boolean boolean30 = ImplHelper.isManageable((Object) wildcardClass28);
        assertNotNull(openJPAConfiguration0);
        assertNotNull(openJPAConfiguration1);
        assertNotNull(openJPAConfiguration2);
        assertNotNull(wildcardClass3);
        assertNotNull(wildcardClass4);
        assertTrue(boolean5 == true, "'" + boolean5 + "' != '" + true + "'");
        assertNotNull(wildcardClass6);
        assertNotNull(persistenceCapable7);
        assertNotNull(wildcardClass8);
        assertTrue(boolean9 == false, "'" + boolean9 + "' != '" + false + "'");
        assertTrue(boolean10 == false, "'" + boolean10 + "' != '" + false + "'");
        assertTrue(boolean11 == false, "'" + boolean11 + "' != '" + false + "'");
        assertNotNull(wildcardClass12);
        assertNotNull(wildcardClass13);
        assertNotNull(persistenceCapable14);
        assertNotNull(wildcardClass15);
        assertTrue(boolean16 == false, "'" + boolean16 + "' != '" + false + "'");
        assertTrue(boolean17 == false, "'" + boolean17 + "' != '" + false + "'");
        assertTrue(boolean18 == false, "'" + boolean18 + "' != '" + false + "'");
        assertTrue(boolean19 == false, "'" + boolean19 + "' != '" + false + "'");
        assertNotNull(wildcardClass21);
        assertNotNull(persistenceCapable22);
        assertNotNull(wildcardClass23);
        assertTrue(boolean24 == false, "'" + boolean24 + "' != '" + false + "'");
        assertNull(persistenceCapable25);
        assertTrue(boolean26 == false, "'" + boolean26 + "' != '" + false + "'");
        assertTrue(boolean27 == true, "'" + boolean27 + "' != '" + true + "'");
        assertNotNull(wildcardClass28);
        assertTrue(boolean29 == true, "'" + boolean29 + "' != '" + true + "'");
        assertTrue(boolean30 == false, "'" + boolean30 + "' != '" + false + "'");
    }
}
