# PocketKit 0.1.0 · 首个版本

一个完全离线、零权限的 Android 小工具箱。装完就不再碰网络，输入的内容物理上不可能离开手机。

## 这次带了什么

三个工具，都是「临时要算一下、但不想把内容发给在线网站」的场景：

- **口令生成** — 长度 6–64，小写/大写/数字/符号任意组合；实时显示熵值与强度；可排除易混字符 `0 O 1 l I`；可要求每类字符至少一个；随机源是系统 `SecureRandom`
- **摘要计算** — 一次给出 MD5 / SHA-1 / SHA-256 / SHA-512，点结果即复制；界面上直接标注哪些算法已不适合安全场景
- **编码转换** — Base64 / URL / 十六进制，两个方向都支持；解码容错：忽略换行空格、接受 `base64url`、自动跳过 `0x` 前缀

## 几个值得看的数据

| 项目 | 数值 |
| --- | --- |
| 安装包 | 29 KB |
| 权限 | 0 条 `<uses-permission>` |
| 第三方依赖 | 0 个（无 AndroidX、无网络库、无统计 SDK） |
| 源码 | 29 个纯文本文件，约 2200 行 |
| 测试 | 36 项断言，本机秒级完成，不需要模拟器 |
| 支持系统 | Android 5.0（API 21）～ Android 14（targetSdk 34） |

## 为什么能这么小

- 界面全部用代码构建，仓库里没有一行布局 XML
- 图标是矢量 XML（`res/mipmap-anydpi*/ic_launcher.xml`），仓库内没有任何位图
- 不用 Gradle：`aapt2 → javac → d8 → zipalign → apksigner` 六步直接出包，只要 JDK 17 + Android SDK 就能构建

## 安装

下载附件里的 `pocketkit-0.1.0.apk`，允许一次「未知来源」即可安装。

> 当前使用调试密钥签名。若你要长期发布，请换成自己的 keystore —— 包名相同但签名变了，老版本无法覆盖安装。

## 从源码构建

```bash
bash scripts/test.sh    # 36 项断言
bash scripts/build.sh   # → dist/pocketkit-0.1.0.apk
```

环境要求只有两样：JDK 17、Android SDK（`platforms/android-34` + `build-tools/34.0.0`）。

## 已知局限

1. 界面文案仍是中文硬编码，未抽到 `strings.xml`，暂时不能直接多语言
2. 命令行构建 + 静态核对通过，但尚未在真机做完整点按回归；遇到崩溃请带 `adb logcat` 片段开 issue
3. 测试是自写的轻量断言，未引入 JUnit/Robolectric

## 协议

MIT。可以商用、可以改、可以闭源分发，保留版权声明即可。
