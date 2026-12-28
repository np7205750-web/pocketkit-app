package com.pocketkit.app.core;

import java.security.SecureRandom;
import java.util.Base64;

/**
 * 纯逻辑自测，不依赖 JUnit，也不需要 Android。
 * 运行：scripts/test.sh
 */
public final class CoreTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        testBase64();
        testHex();
        testUrl();
        testDigests();
        testPasswords();

        System.out.println();
        System.out.println("通过 " + passed + " 项，失败 " + failed + " 项");
        if (failed > 0) {
            System.exit(1);
        }
    }

    // ---------- Base64 ----------

    private static void testBase64() {
        check("base64 已知值 hello", "aGVsbG8=", Codecs.base64Encode("hello"));
        check("base64 中文解码", "中文", Codecs.base64Decode("5Lit5paH"));
        check("base64 中文编码", "5Lit5paH", Codecs.base64Encode("中文"));

        StringBuilder big = new StringBuilder();
        for (int i = 0; i < 1000; i++) big.append((char) ('a' + (i % 26)));
        String s = big.toString();
        check("base64 长文本往返", s, Codecs.base64Decode(Codecs.base64Encode(s)));

        // 与 JDK 实现逐个字节长度交叉校验
        byte[] all = new byte[512];
        for (int i = 0; i < all.length; i++) all[i] = (byte) (i * 7 + 3);
        boolean same = true;
        for (int n = 0; n <= 40; n++) {
            byte[] part = new byte[n];
            System.arraycopy(all, 0, part, 0, n);
            String mine = Codecs.base64Encode(part);
            String jdk = Base64.getEncoder().encodeToString(part);
            if (!mine.equals(jdk)) {
                same = false;
                System.out.println("  差异：长度 " + n + " -> " + mine + " vs " + jdk);
            }
        }
        check("base64 与 JDK 结果一致（0~40 字节）", true, same);

        StringBuilder ascii = new StringBuilder();
        for (int i = 0; i < 512; i++) ascii.append((char) ('A' + (i % 26)));
        check("base64 512 字节解码长度", ascii.toString(),
                Codecs.base64Decode(Codecs.base64Encode(ascii.toString())));

        boolean threw = false;
        try {
            Codecs.base64Decode("!!!!");
        } catch (IllegalArgumentException e) {
            threw = true;
        }
        check("base64 非法字符抛异常", true, threw);

        // 带换行的 Base64 也应能解
        check("base64 忽略空白", "hello", Codecs.base64Decode("aGVs\nbG8="));
    }

    // ---------- Hex ----------

    private static void testHex() {
        check("hex 编码 Hello", "48656c6c6f", Codecs.hexEncode("Hello"));
        check("hex 解码 Hello", "Hello", Codecs.hexDecode("48656c6c6f"));
        check("hex 解码 0x 前缀", "Hello", Codecs.hexDecode("0x48656C6C6F"));
        check("hex 解码含空格", "AB", Codecs.hexDecode("41 42"));
        check("hex 中文往返", "你好", Codecs.hexDecode(Codecs.hexEncode("你好")));

        boolean threw = false;
        try {
            Codecs.hexDecode("abc");
        } catch (IllegalArgumentException e) {
            threw = true;
        }
        check("hex 奇数长度抛异常", true, threw);

        threw = false;
        try {
            Codecs.hexDecode("zz");
        } catch (IllegalArgumentException e) {
            threw = true;
        }
        check("hex 非法字符抛异常", true, threw);
    }

    // ---------- URL ----------

    private static void testUrl() {
        check("url 编码空格", "a+b", Codecs.urlEncode("a b"));
        check("url 编码中文", "%E4%B8%AD", Codecs.urlEncode("中"));
        check("url 往返", "key=值&x=1 2", Codecs.urlDecode(Codecs.urlEncode("key=值&x=1 2")));
    }

    // ---------- 摘要 ----------

    private static void testDigests() {
        check("md5 abc", "900150983cd24fb0d6963f7d28e17f72", Digests.of(Digests.MD5, "abc"));
        check("sha1 abc", "a9993e364706816aba3e25717850c26c9cd0d89d", Digests.of(Digests.SHA1, "abc"));
        check("sha256 abc",
                "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
                Digests.of(Digests.SHA256, "abc"));
        check("sha512 abc 长度", 128, Digests.of(Digests.SHA512, "abc").length());
        check("sha256 空串",
                "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
                Digests.of(Digests.SHA256, ""));
        // 界面标注的位数必须与真实输出长度一致（曾经按算法名字长度 ×8 推算，全标错）
        check("位数标注 md5", 32, Digests.of(Digests.MD5, "").length());
        check("位数标注 sha1", 40, Digests.of(Digests.SHA1, "").length());
        check("位数标注 sha256", 64, Digests.of(Digests.SHA256, "").length());
        check("位数标注 sha512", 128, Digests.of(Digests.SHA512, "").length());
    }

    // ---------- 口令 ----------

    private static void testPasswords() {
        SecureRandom rnd = new SecureRandom();
        Passwords.Options o = new Passwords.Options();

        String p = Passwords.generate(o, rnd);
        check("口令长度", 16, p.length());
        check("口令不含易混字符", true, !containsAny(p, Passwords.AMBIGUOUS));

        // 每个字符集至少一个
        boolean allSets = true;
        for (int i = 0; i < 200; i++) {
            String s = Passwords.generate(o, rnd);
            boolean hasLower = false, hasUpper = false, hasDigit = false, hasSymbol = false;
            for (int k = 0; k < s.length(); k++) {
                char c = s.charAt(k);
                if (Passwords.LOWER.indexOf(c) >= 0) hasLower = true;
                if (Passwords.UPPER.indexOf(c) >= 0) hasUpper = true;
                if (Passwords.DIGITS.indexOf(c) >= 0) hasDigit = true;
                if (Passwords.SYMBOLS.indexOf(c) >= 0) hasSymbol = true;
            }
            if (!(hasLower && hasUpper && hasDigit && hasSymbol)) {
                allSets = false;
                System.out.println("  漏字符集：" + s);
            }
        }
        check("200 次生成均覆盖四类字符", true, allSets);

        // 关闭「至少一个」时不保证覆盖，但长度要正确
        Passwords.Options o2 = new Passwords.Options();
        o2.requireEach = false;
        o2.length = 8;
        check("关闭必含后长度正确", 8, Passwords.generate(o2, rnd).length());

        // 长度小于字符集数量时至少要能出结果
        Passwords.Options o3 = new Passwords.Options();
        o3.length = 2;
        check("长度不足时提升到字符集数", 4, Passwords.generate(o3, rnd).length());

        // 只留数字
        Passwords.Options o4 = new Passwords.Options();
        o4.lower = o4.upper = o4.symbols = false;
        o4.length = 12;
        String digits = Passwords.generate(o4, rnd);
        check("仅数字长度", 12, digits.length());
        check("仅数字内容", true, digits.matches("[0-9]+"));

        // 不排除易混字符时字符集应包含全部
        Passwords.Options o5 = new Passwords.Options();
        o5.avoidAmbiguous = false;
        check("不排除易混字符时字符集大小", 26 + 26 + 10 + Passwords.SYMBOLS.length(),
                o5.alphabet().length());

        boolean threw = false;
        try {
            Passwords.Options none = new Passwords.Options();
            none.lower = none.upper = none.digits = none.symbols = false;
            Passwords.generate(none, rnd);
        } catch (IllegalArgumentException e) {
            threw = true;
        }
        check("未选字符集抛异常", true, threw);

        // 熵值
        check("熵值 16 位 72 字符集约 98.72bit", "98.72",
                String.format("%.2f", Passwords.entropyBits(16, 72)));
        check("强度分级 很强", 3, Passwords.strengthLevel(98.7));
        check("强度分级 弱", 0, Passwords.strengthLevel(30));

        // 随机性粗检：1000 次生成不应重复
        java.util.HashSet<String> set = new java.util.HashSet<>();
        for (int i = 0; i < 1000; i++) set.add(Passwords.generate(o, rnd));
        check("1000 次生成无重复", 1000, set.size());
    }

    // ---------- 工具 ----------

    private static boolean containsAny(String s, String chars) {
        for (int i = 0; i < s.length(); i++) {
            if (chars.indexOf(s.charAt(i)) >= 0) return true;
        }
        return false;
    }

    private static void check(String name, Object expected, Object actual) {
        boolean ok = (expected == null) ? actual == null : expected.equals(actual);
        if (ok) {
            passed++;
            System.out.println("[OK]   " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name + "  期望=" + expected + "  实际=" + actual);
        }
    }
}
