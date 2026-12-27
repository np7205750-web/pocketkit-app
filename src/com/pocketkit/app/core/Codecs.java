package com.pocketkit.app.core;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;

/** 编码转换。自行实现 Base64，避免依赖 java.util.Base64（Android 需 API 26）。 */
public final class Codecs {

    private static final char[] B64 =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/".toCharArray();

    private static final int[] B64_INDEX = new int[128];

    static {
        for (int i = 0; i < B64_INDEX.length; i++) B64_INDEX[i] = -1;
        for (int i = 0; i < B64.length; i++) B64_INDEX[B64[i]] = i;
        B64_INDEX['-'] = 62; // base64url 也接受
        B64_INDEX['_'] = 63;
    }

    private Codecs() {
    }

    // ---------- Base64 ----------

    public static String base64Encode(String text) {
        return base64Encode(text.getBytes(Digests.UTF8));
    }

    public static String base64Encode(byte[] in) {
        StringBuilder sb = new StringBuilder((in.length + 2) / 3 * 4);
        int i = 0;
        while (i + 3 <= in.length) {
            int n = ((in[i] & 0xFF) << 16) | ((in[i + 1] & 0xFF) << 8) | (in[i + 2] & 0xFF);
            sb.append(B64[(n >>> 18) & 63]).append(B64[(n >>> 12) & 63])
                    .append(B64[(n >>> 6) & 63]).append(B64[n & 63]);
            i += 3;
        }
        int rem = in.length - i;
        if (rem == 1) {
            int n = (in[i] & 0xFF) << 16;
            sb.append(B64[(n >>> 18) & 63]).append(B64[(n >>> 12) & 63]).append("==");
        } else if (rem == 2) {
            int n = ((in[i] & 0xFF) << 16) | ((in[i + 1] & 0xFF) << 8);
            sb.append(B64[(n >>> 18) & 63]).append(B64[(n >>> 12) & 63])
                    .append(B64[(n >>> 6) & 63]).append('=');
        }
        return sb.toString();
    }

    public static String base64Decode(String text) {
        StringBuilder clean = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == ' ' || c == '\n' || c == '\r' || c == '\t') continue;
            if (c == '=') break;
            if (c > 127 || B64_INDEX[c] < 0) {
                throw new IllegalArgumentException("第 " + (i + 1) + " 个字符不是合法 Base64：" + c);
            }
            clean.append(c);
        }
        int len = clean.length();
        if (len % 4 == 1) {
            throw new IllegalArgumentException("Base64 长度非法（" + len + "）");
        }
        byte[] out = new byte[len * 3 / 4];
        int oi = 0;
        int i = 0;
        while (i + 4 <= len) {
            int n = (B64_INDEX[clean.charAt(i)] << 18)
                    | (B64_INDEX[clean.charAt(i + 1)] << 12)
                    | (B64_INDEX[clean.charAt(i + 2)] << 6)
                    | B64_INDEX[clean.charAt(i + 3)];
            out[oi++] = (byte) ((n >>> 16) & 0xFF);
            out[oi++] = (byte) ((n >>> 8) & 0xFF);
            out[oi++] = (byte) (n & 0xFF);
            i += 4;
        }
        int rem = len - i;
        if (rem == 2) {
            int n = (B64_INDEX[clean.charAt(i)] << 18) | (B64_INDEX[clean.charAt(i + 1)] << 12);
            out[oi++] = (byte) ((n >>> 16) & 0xFF);
        } else if (rem == 3) {
            int n = (B64_INDEX[clean.charAt(i)] << 18)
                    | (B64_INDEX[clean.charAt(i + 1)] << 12)
                    | (B64_INDEX[clean.charAt(i + 2)] << 6);
            out[oi++] = (byte) ((n >>> 16) & 0xFF);
            out[oi++] = (byte) ((n >>> 8) & 0xFF);
        }
        byte[] trimmed = new byte[oi];
        System.arraycopy(out, 0, trimmed, 0, oi);
        return new String(trimmed, Digests.UTF8);
    }

    // ---------- URL ----------

    public static String urlEncode(String text) {
        try {
            return URLEncoder.encode(text, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            throw new IllegalStateException(e);
        }
    }

    public static String urlDecode(String text) {
        try {
            return URLDecoder.decode(text, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            throw new IllegalStateException(e);
        }
    }

    // ---------- Hex ----------

    public static String hexEncode(String text) {
        return hexEncode(text.getBytes(Digests.UTF8));
    }

    public static String hexEncode(byte[] in) {
        return Digests.hex(in);
    }

    public static String hexDecode(String text) {
        StringBuilder clean = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (Character.isWhitespace(c)) continue;
            clean.append(c);
        }
        String s = clean.toString();
        if (s.startsWith("0x") || s.startsWith("0X")) s = s.substring(2);
        if (s.length() % 2 != 0) {
            throw new IllegalArgumentException("十六进制位数应为偶数（当前 " + s.length() + "）");
        }
        byte[] out = new byte[s.length() / 2];
        for (int i = 0; i < out.length; i++) {
            int hi = digit(s.charAt(i * 2));
            int lo = digit(s.charAt(i * 2 + 1));
            if (hi < 0 || lo < 0) {
                throw new IllegalArgumentException("非法十六进制字符：位置 " + (i * 2 + 1));
            }
            out[i] = (byte) ((hi << 4) | lo);
        }
        return new String(out, Digests.UTF8);
    }

    private static int digit(char c) {
        if (c >= '0' && c <= '9') return c - '0';
        if (c >= 'a' && c <= 'f') return c - 'a' + 10;
        if (c >= 'A' && c <= 'F') return c - 'A' + 10;
        return -1;
    }
}
