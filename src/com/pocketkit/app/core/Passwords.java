package com.pocketkit.app.core;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;

/**
 * 明文口令生成与强度评估。纯 JVM 实现，不依赖 Android。
 *
 * 说明：
 * - 随机源统一使用 {@link SecureRandom}，不使用 Math.random() / Random。
 * - 熵值按 length * log2(字符集大小) 估算；开启「每个字符集至少一个」时实际熵略低，
 *   这里给出的是上界近似值，界面上已标注为「约」。
 */
public final class Passwords {

    public static final String LOWER = "abcdefghijklmnopqrstuvwxyz";
    public static final String UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    public static final String DIGITS = "0123456789";
    public static final String SYMBOLS = "!@#$%^&*()-_=+[]{};:,.?/";

    /** 容易被看错的字符，默认排除。 */
    public static final String AMBIGUOUS = "0O1lI|`'\"";

    private Passwords() {
    }

    public static final class Options {
        public int length = 16;
        public boolean lower = true;
        public boolean upper = true;
        public boolean digits = true;
        public boolean symbols = true;
        public boolean avoidAmbiguous = true;
        public boolean requireEach = true;

        public Options copy() {
            Options o = new Options();
            o.length = length;
            o.lower = lower;
            o.upper = upper;
            o.digits = digits;
            o.symbols = symbols;
            o.avoidAmbiguous = avoidAmbiguous;
            o.requireEach = requireEach;
            return o;
        }

        /** 当前被选中的字符集列表（已按排除易混字符过滤）。 */
        public List<String> selectedSets() {
            List<String> list = new ArrayList<>(4);
            if (lower) list.add(filter(LOWER));
            if (upper) list.add(filter(UPPER));
            if (digits) list.add(filter(DIGITS));
            if (symbols) list.add(filter(SYMBOLS));
            return list;
        }

        public String alphabet() {
            StringBuilder sb = new StringBuilder();
            for (String s : selectedSets()) sb.append(s);
            return sb.toString();
        }

        private String filter(String src) {
            if (!avoidAmbiguous) return src;
            StringBuilder sb = new StringBuilder(src.length());
            for (int i = 0; i < src.length(); i++) {
                char c = src.charAt(i);
                if (AMBIGUOUS.indexOf(c) < 0) sb.append(c);
            }
            return sb.toString();
        }
    }

    public static String generate(Options o, SecureRandom rnd) {
        String alphabet = o.alphabet();
        if (alphabet.isEmpty()) {
            throw new IllegalArgumentException("至少需要选择一个字符集");
        }
        List<String> sets = o.selectedSets();
        int len = o.length;
        if (o.requireEach && len < sets.size()) {
            len = sets.size();
        }
        char[] out = new char[len];
        int idx = 0;
        if (o.requireEach) {
            for (String s : sets) {
                out[idx++] = s.charAt(rnd.nextInt(s.length()));
            }
        }
        while (idx < len) {
            out[idx++] = alphabet.charAt(rnd.nextInt(alphabet.length()));
        }
        shuffle(out, rnd);
        return new String(out);
    }

    private static void shuffle(char[] a, SecureRandom rnd) {
        for (int i = a.length - 1; i > 0; i--) {
            int j = rnd.nextInt(i + 1);
            char t = a[i];
            a[i] = a[j];
            a[j] = t;
        }
    }

    /** 估算熵（bit）。 */
    public static double entropyBits(int length, int alphabetSize) {
        if (length <= 0 || alphabetSize <= 1) return 0d;
        return length * (Math.log(alphabetSize) / Math.log(2));
    }

    /** 强度等级：0 弱 / 1 中等 / 2 强 / 3 很强。 */
    public static int strengthLevel(double bits) {
        if (bits < 40) return 0;
        if (bits < 64) return 1;
        if (bits < 90) return 2;
        return 3;
    }

    public static String strengthLabel(int level) {
        switch (level) {
            case 0:
                return "弱";
            case 1:
                return "中等";
            case 2:
                return "强";
            default:
                return "很强";
        }
    }
}
