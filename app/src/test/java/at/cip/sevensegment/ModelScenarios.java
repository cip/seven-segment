package at.cip.sevensegment;

import java.util.HashSet;
import java.util.Set;

public final class ModelScenarios {
    private static final String[] EXPECTED = {"ABCDEF", "BC", "ABDEG", "ABCDG", "BCFG",
        "ACDFG", "ACDEFG", "ABC", "ABCDEFG", "ABCDFG"};

    static void check(boolean ok, String trace) {
        if (!ok) throw new AssertionError(trace);
    }
    static Set<Character> observed(int mask) {
        Set<Character> result = new HashSet<>();
        for (int i=0; i<7; i++) if (SegmentModel.lit(mask, i)) result.add((char)('A'+i));
        return result;
    }
    static Set<Character> expected(String letters) {
        Set<Character> set = new HashSet<>();
        for (char c : letters.toCharArray()) set.add(c);
        return set;
    }
    public static void verify() {
        for (int d=0; d<10; d++) {
            check(observed(SegmentModel.digit(d)).equals(expected(EXPECTED[d])), "Digit "+d);
            check(SegmentModel.matchingDigit(SegmentModel.digit(d)) == d, "Recognition "+d);
        }
        // Every state, every segment transition, inverse, restore and preset.
        for(int start=0; start<128; start++) {
            Set<Character> before = observed(start);
            check(SegmentModel.restore(start) == start, "Restore "+start);
            for (int i=0; i<7; i++) {
                Set<Character> model = new HashSet<>(before);
                char s = (char)('A'+i);
                if (!model.add(s)) model.remove(s);
                int next = SegmentModel.toggle(start, i);
                String trace = "start="+start+" toggle="+s;
                check(observed(next).equals(model), trace);
                check(next>=0 && next<=127, trace+" range");
                check(SegmentModel.toggle(next,i)==start, trace+" repeated");
                for(int d=0;d<10;d++) check(observed(SegmentModel.digit(d)).equals(expected(EXPECTED[d])), trace+" preset="+d);
            }
            int expectedDigit = -1;
            for (int d=0; d<10; d++) if(before.equals(expected(EXPECTED[d]))) expectedDigit=d;
            check(SegmentModel.matchingDigit(start)==expectedDigit, "Recognition mask "+start);
        }
        // Reproducible long sequences with independent set model.
        for (int seed=0;seed<64;seed++) {
            java.util.Random random = new java.util.Random(seed);
            int state=0;
            Set<Character> model = new HashSet<>();
            for (int step=0;step<256;step++) {
                int event=random.nextInt(20);
                if(event<7) {
                    state=SegmentModel.toggle(state,event);
                    char segment=(char)('A'+event);
                    if(!model.add(segment)) model.remove(segment);
                } else if(event<17) {
                    state=SegmentModel.digit(event-7);
                    model=expected(EXPECTED[event-7]);
                } else if(event==17) {
                    state=SegmentModel.restore(state);
                } else if(event==18) {
                    state=0; model.clear();
                } else {
                    state=SegmentModel.ALL; model=expected("ABCDEFG");
                }
                check(observed(state).equals(model), "seed="+seed+" step="+step+" event="+event);
            }
        }
    }
    public static void main(String[] args) {
        verify();
        System.out.println("PASS: digit truth table, 128 masks, 896 toggle transitions and 16384 seeded events.");
    }
}
