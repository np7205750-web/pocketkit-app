package com.pocketkit.app.core;

import java.nio.charset.Charset;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/** 摘要计算。纯 JVM 实现。 */
public final class Digests {

    public static final Charset UTF8 = Charset.forName("UTF-8");

    public static final String MD5 = "MD5";
    public static final String SHA1 = "SHA-1";
    public static final String SHA256 = "SHA-256";
    public static final String SHA512 = "SHA-512";

    private Digests() {
    }

    public static byte[] digest(String algorithm, byte[] data) {
        try {
            return MessageDigest.getInstance(algorithm).digest(data);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("当前运行环境不支持算法 " + algorithm, e);
        }
    }

    public static String hex(String text) {
        return hex(digest(SHA256, text.getBytes(UTF8)));
    }

    public static String of(String algorithm, String text) {
        return hex(digest(algorithm, text.getBytes(UTF8)));
    }

    public static String hex(byte[] bytes) {
        char[] table = "0123456789abcdef".toCharArray();
        char[] out = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            int v = bytes[i] & 0xFF;
            out[i * 2] = table[v >>> 4];
            out[i * 2 + 1] = table[v & 0x0F];
        }
        return new String(out);
    }
}
