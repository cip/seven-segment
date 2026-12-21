package at.cip.sevensegment;

/** Pure state transitions. Bits 0..6 map to segments A..G clockwise, G in the middle. */
public final class SegmentModel {
    public static final int ALL = 127;
    private static final int[] DIGITS = {63, 6, 91, 79, 102, 109, 125, 7, 127, 111};
    private SegmentModel() {}

    public static int digit(int value) {
        if (value < 0 || value > 9) throw new IllegalArgumentException("Invalid digit");
        return DIGITS[value];
    }
    public static int restore(int mask) {
        return mask & ALL;
    }
    public static int toggle(int mask, int index) {
        if (index < 0 || index > 6) throw new IllegalArgumentException("Invalid segment");
        return restore(mask) ^ (1 << index);
    }
    public static boolean lit(int mask, int index) {
        if (index < 0 || index > 6) throw new IllegalArgumentException("Invalid segment");
        return (mask & (1 << index)) != 0;
    }
    public static int matchingDigit(int mask) {
        for (int i = 0; i < DIGITS.length; i++) if (DIGITS[i] == mask) return i;
        return -1;
    }
}
