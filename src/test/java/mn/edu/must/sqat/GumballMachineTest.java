package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import mn.edu.must.sqat.GumballMachine.State;
import org.junit.jupiter.api.Test;

/**
 * Хэсэг B: шилжилтийн 100% хамралт — шилжилт бүрд НЭГ тест.
 * Тест бүр: төлөвт хүргэх богино бэлтгэл -> event -> assert
 * (очих төлөв, буцаах утга, үлдэгдэл, dispensed).
 * Дугаарлалт README-ийн шилжилтийн хүснэгттэй таарна.
 */
class GumballMachineTest {

    // ---------- Бэлтгэл ----------

    /** IDLE төлөвт, n бохьтой машин. */
    private static GumballMachine idle(int n) {
        GumballMachine m = new GumballMachine(n);
        assertEquals(State.IDLE, m.getState());
        return m;
    }

    /** READY төлөвт (зоос орсон), n бохьтой машин. */
    private static GumballMachine ready(int n) {
        GumballMachine m = idle(n);
        assertTrue(m.insertCoin());
        assertEquals(State.READY, m.getState());
        return m;
    }

    /** SOLD_OUT төлөвт машин. */
    private static GumballMachine soldOut() {
        GumballMachine m = new GumballMachine(0);
        assertEquals(State.SOLD_OUT, m.getState());
        return m;
    }

    private static void assertMachine(GumballMachine m, State state, int gumballs, int dispensed) {
        assertEquals(state, m.getState(), "state");
        assertEquals(gumballs, m.getGumballs(), "gumballs");
        assertEquals(dispensed, m.getDispensed(), "dispensed");
    }

    // ---------- Эхлэлийн шилжилтүүд ----------

    @Test
    void s1_init_positiveCount_toIdle() {
        GumballMachine m = new GumballMachine(3);
        assertMachine(m, State.IDLE, 3, 0);
    }

    @Test
    void s2_init_zeroCount_toSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertMachine(m, State.SOLD_OUT, 0, 0);
    }

    // ---------- IDLE ----------

    @Test
    void t01_idle_insertCoin_toReady() {
        GumballMachine m = idle(3);
        assertTrue(m.insertCoin());
        assertMachine(m, State.READY, 3, 0);
    }

    @Test
    void t02_idle_ejectCoin_ignored() {
        GumballMachine m = idle(3);
        assertFalse(m.ejectCoin());
        assertMachine(m, State.IDLE, 3, 0);
    }

    @Test
    void t03_idle_turnCrank_ignored() {
        GumballMachine m = idle(3);
        assertFalse(m.turnCrank());
        assertMachine(m, State.IDLE, 3, 0);
    }

    @Test
    void t04_idle_refillPositive_staysIdle() {
        GumballMachine m = idle(3);
        assertTrue(m.refill(2));
        assertMachine(m, State.IDLE, 5, 0);
    }

    // ---------- READY ----------

    @Test
    void t05_ready_insertCoin_ignored() {
        GumballMachine m = ready(3);
        assertFalse(m.insertCoin());
        assertMachine(m, State.READY, 3, 0);
    }

    @Test
    void t06_ready_ejectCoin_toIdle() {
        GumballMachine m = ready(3);
        assertTrue(m.ejectCoin());
        assertMachine(m, State.IDLE, 3, 0);
    }

    @Test
    void t07_ready_turnCrank_moreThanOne_toIdle() {
        GumballMachine m = ready(3);
        assertTrue(m.turnCrank());
        assertMachine(m, State.IDLE, 2, 1);
    }

    @Test
    void t08_ready_turnCrank_lastOne_toSoldOut() {
        GumballMachine m = ready(1);
        assertTrue(m.turnCrank());
        assertMachine(m, State.SOLD_OUT, 0, 1);
    }

    @Test
    void t09_ready_refillPositive_staysReady() {
        GumballMachine m = ready(3);
        assertTrue(m.refill(2));
        assertMachine(m, State.READY, 5, 0);
    }

    // ---------- SOLD_OUT ----------

    @Test
    void t10_soldOut_insertCoin_rejected() {
        GumballMachine m = soldOut();
        assertFalse(m.insertCoin());
        assertMachine(m, State.SOLD_OUT, 0, 0);
    }

    @Test
    void t11_soldOut_ejectCoin_ignored() {
        GumballMachine m = soldOut();
        assertFalse(m.ejectCoin());
        assertMachine(m, State.SOLD_OUT, 0, 0);
    }

    @Test
    void t12_soldOut_turnCrank_ignored() {
        GumballMachine m = soldOut();
        assertFalse(m.turnCrank());
        assertMachine(m, State.SOLD_OUT, 0, 0);
    }

    @Test
    void t13_soldOut_refillPositive_toIdle() {
        GumballMachine m = soldOut();
        assertTrue(m.refill(3));
        assertMachine(m, State.IDLE, 3, 0);
    }

    // ---------- refill(n <= 0): өөрчлөлтгүй ----------

    @Test
    void t14_any_refillNonPositive_noChange() {
        GumballMachine m = idle(3);
        assertFalse(m.refill(0));
        assertFalse(m.refill(-2));
        assertMachine(m, State.IDLE, 3, 0);
    }

    // ---------- Регресс (Хэсэг D): checker-ийн хамгийн богино сөрөг жишээ ----------

    /** Эхний бохь=1, [insertCoin, turnCrank] -> I3 зөрчигдөж байсан (SOLD_OUT, hasCoin=true). */
    @Test
    void regression_start1_insertCoin_turnCrank_soldOutHasNoCoin() {
        GumballMachine m = new GumballMachine(1);
        assertTrue(m.insertCoin());
        assertTrue(m.turnCrank());
        assertMachine(m, State.SOLD_OUT, 0, 1);
        assertFalse(m.hasCoin(), "I3: SOLD_OUT төлөвт hasCoin false байх ёстой");
    }
}
