package com.MiniProject.URLShortner.Utility;

public final class Base62 {
    private static final char[] ALPHABET = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789".toCharArray();
    private static final int BASE = ALPHABET.length;


    private Base62() {}

    public static String encode(long value) {
        if (value <= 0) throw new IllegalArgumentException("value must be positive");
        StringBuilder sb = new StringBuilder();
        while (value > 0) {
            int idx = (int)(value % BASE);
            sb.append(ALPHABET[idx]);
            value /= BASE;
        }
        return sb.reverse().toString();
    }

    public static long decode(String str) {
        long result = 0;
        for (int i = 0; i < str.length(); i++) {
            result = result * BASE + indexOf(str.charAt(i));
        }
        return result;
    }

    private static int indexOf(char c) {
        for (int i = 0; i < ALPHABET.length; i++) {
            if (ALPHABET[i] == c) return i;
        }
        throw new IllegalArgumentException("invalid char: " + c);
    }

}
