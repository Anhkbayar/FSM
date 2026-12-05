package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import mn.edu.must.sqat.GumballMachine.State;
import org.junit.jupiter.api.Test;

/**
 * Хэсэг C: мини bounded model checker.
 *
 * Гүн 0..MAX_DEPTH хүртэлх БҮХ event-дарааллыг эхний бохь бүрээс гүйцэтгэж,
 * дараалал бүрийн төгсгөлд I1–I3 инвариантыг шалгана. Гүнийг 0, 1, 2, ...
 * гэж өсгөж хайдаг (iterative deepening) тул олдсон ЭХНИЙ зөрчил нь хамгийн
 * богино сөрөг жишээ болно. Зөрчил олдсон ч хайлт зогсохгүй.
 */
class ExplorerTest {

    static final String[] EVENTS = {"insertCoin", "ejectCoin", "turnCrank", "refill(2)"};
    static final int[] START_GUMBALLS = {0, 1, 3};
    static final int MAX_DEPTH = 5;

    static void apply(GumballMachine m, int event) {
        switch (event) {
            case 0 -> m.insertCoin();
            case 1 -> m.ejectCoin();
            case 2 -> m.turnCrank();
            case 3 -> m.refill(2);
            default -> throw new IllegalArgumentException("event " + event);
        }
    }

    /** Зөрчигдсөн инвариантуудын жагсаалт (хоосон бол бүгд биелсэн). */
    static List<String> violations(GumballMachine m) {
        List<String> v = new ArrayList<>();
        if (!(m.getGumballs() >= 0)) {
            v.add("I1: gumballs >= 0");
        }
        if ((m.getState() == State.SOLD_OUT) != (m.getGumballs() == 0)) {
            v.add("I2: state == SOLD_OUT <=> gumballs == 0");
        }
        if (m.hasCoin() != (m.getState() == State.READY)) {
            v.add("I3: hasCoin == true <=> state == READY");
        }
        return v;
    }

    static String describe(GumballMachine m) {
        return "state=" + m.getState() + ", hasCoin=" + m.hasCoin()
                + ", gumballs=" + m.getGumballs() + ", dispensed=" + m.getDispensed();
    }

    /** Гүн depth-ийн k дугаар дарааллыг (4-тын тоолол) event индексүүд болгоно. */
    static int[] sequence(int depth, int k) {
        int[] seq = new int[depth];
        for (int i = depth - 1; i >= 0; i--) {
            seq[i] = k % EVENTS.length;
            k /= EVENTS.length;
        }
        return seq;
    }

    static String names(int[] seq) {
        List<String> n = new ArrayList<>();
        for (int e : seq) n.add(EVENTS[e]);
        return n.isEmpty() ? "[] (хоосон)" : n.toString();
    }

    @Test
    void allSequencesUpToDepth5_satisfyInvariants() {
        long checked = 0;          // бүх гүйцэтгэл, хоосон дарааллыг оруулаад
        long checkedNonEmpty = 0;  // хоосон дарааллыг тоолохгүй
        long violating = 0;
        String shortest = null;

        for (int depth = 0; depth <= MAX_DEPTH; depth++) {
            int count = (int) Math.pow(EVENTS.length, depth);
            long violatingAtDepth = 0;
            for (int start : START_GUMBALLS) {
                for (int k = 0; k < count; k++) {
                    int[] seq = sequence(depth, k);
                    GumballMachine m = new GumballMachine(start);
                    for (int e : seq) apply(m, e);

                    checked++;
                    if (depth > 0) checkedNonEmpty++;

                    List<String> v = violations(m);
                    if (!v.isEmpty()) {
                        violating++;
                        violatingAtDepth++;
                        if (shortest == null) {
                            shortest = "эхний бохь=" + start
                                    + ", дараалал=" + names(seq)
                                    + " (гүн " + depth + ")"
                                    + ", зөрчил=" + v
                                    + ", эцсийн төлөв: " + describe(m);
                        }
                    }
                }
            }
            System.out.printf("гүн %d: %d дараалал x %d эхлэл = %d, зөрчилтэй %d%n",
                    depth, count, START_GUMBALLS.length,
                    (long) count * START_GUMBALLS.length, violatingAtDepth);
        }

        System.out.println("=== Model checker (гүн 0.." + MAX_DEPTH + ") ===");
        System.out.println("Шалгасан дараалал (хоосныг оруулаад): " + checked);
        System.out.println("Шалгасан дараалал (хоосонгүй): " + checkedNonEmpty);
        System.out.println("Зөрчилтэй дараалал: " + violating);
        System.out.println("Хамгийн богино сөрөг жишээ: "
                + (shortest == null ? "байхгүй" : shortest));

        assertEquals(0, violating,
                "Инвариант зөрчигдсөн: " + violating + " дараалал. Хамгийн богино: " + shortest);
    }
}
