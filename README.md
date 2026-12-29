# 口袋工具 · PocketKit

[![构建](https://img.shields.io/badge/build-aapt2%20%2B%20d8-4ADE80)](scripts/build.sh)
[![平台](https://img.shields.io/badge/Android-5.0%2B-3DDC84)](#)
[![协议](https://img.shields.io/badge/license-Apache--2.0-blue)](LICENSE)
[![权限](https://img.shields.io/badge/permissions-0-4ADE80)](#为什么值得信任)

一个**完全离线、零权限**的 Android 小工具箱：口令生成、摘要计算、编码转换。单文件可装，装完就不会再碰网络。

> 面向的正是「手机上临时要我算个 SHA-256 / 生成一个强密码 / 把一段中文转成 URL 编码，但我不想把内容发给任何在线网站」这一种场景。

## 功能

| 工具 | 说明 | 亮点 |
| --- | --- | --- |
| 口令生成 | 长度 6–64，小写/大写/数字/符号自由组合 | 实时熵值与强度条；可排除易混字符 `0 O 1 l I`；可要求每类至少出现一次；使用系统 `SecureRandom` |
| 摘要计算 | 一次给出 MD5 / SHA-1 / SHA-256 / SHA-512 | 点击结果即可复制；明确标注哪些算法已不适合安全场景 |
| 编码转换 | Base64、URL、十六进制编解码 | 解码容错：忽略换行与空格、接受 `base64url`、自动跳过 `0x` 前缀 |

## 为什么值得信任

- **零权限**：`AndroidManifest.xml` 里一条 `<uses-permission>` 都没有。没有网络权限，物理上不可能上传你的输入。
- **零第三方依赖**：不用 AndroidX、不用 OkHttp、不用任何分析 SDK。全部代码就是你看到的这些 Java 文件。
- **核心逻辑可独立测试**：`src/.../core/` 下是纯 Java，不 import 任何 `android.*`，所以能在电脑上直接跑测试，不需要模拟器。
- **包体 29 KB**：因为上面两条。

## 快速开始

### 方式一：直接安装

到 [Releases](../../releases) 下载 `pocketkit-x.y.z.apk` 安装即可（Android 5.0 及以上）。

### 方式二：从源码构建（不需要 Android Studio）

只需要两样东西：

1. **JDK 17**（`javac` 可用，或设置 `JAVA_HOME`）
2. **Android SDK**，包含 `platforms/android-34` 与 `build-tools/34.0.0`
   ```bash
   sdkmanager "platforms;android-34" "build-tools;34.0.0"
   ```

图标全部是矢量（`res/mipmap-anydpi/ic_launcher.xml`），仓库里没有任何位图文件，也就不需要额外的图片处理工具。

然后：

```bash
# 跑纯逻辑自测（40 项断言，秒级完成）
bash scripts/test.sh

# 打包 APK → dist/pocketkit-1.0.1.apk
bash scripts/build.sh
```

脚本做的事，就是手动打一个 APK 的标准六步，没有任何魔法：

```text
aapt2 compile  →  aapt2 link  →  javac  →  d8  →  zipalign  →  apksigner
   编译资源         链接清单      编译源码   转 dex    对齐优化      签名
```

> 签名密钥固定放在 `scripts/pocketkit.jks`，**密钥文件和口令都不入库**（`.gitignore` 已忽略 `*.jks`）。口令只从环境变量 `POCKETKIT_KS_PASS` 读，`apksigner` 用 `env:` 形式取，既不在脚本里、也不进命令行和日志。CI 发版时由 Secret `POCKETKIT_KS_B64` / `POCKETKIT_KS_PASS` 还原；缺任一项构建直接失败，不再自动现生成——否则每次发布都换证书，老用户永远无法覆盖升级。

### 参与开发

- `src/com/pocketkit/app/*.java` —— 界面与页面路由，全部用代码构建视图，仓库里没有一行布局 XML。
- `src/com/pocketkit/app/core/*.java` —— 纯逻辑，新功能优先往这里加，并补上 `tests/CoreTest.java` 的断言。
- `src/com/pocketkit/app/tools/*.java` —— 每个工具一个类，继承 `Tool` 即可被首页自动收录。

想加一个新工具，只需要三步：写一个 `Tool` 子类 → 在 `MainActivity` 的 `tools` 数组里注册 → 补测试。

## 主动上交的局限

诚实比漂亮重要，这一版有三个已知短板：

1. **界面文案是中文硬编码**，还没有抽到 `strings.xml`，所以暂时无法直接做多语言。
2. **只在命令行构建 + 静态核对过**，v1.0.0 仍未在真机和模拟器上做完整的点按回归；如果遇到崩溃，请带上 `adb logcat` 片段开 issue。
3. **只有自写的轻量断言测试**，尚未引入 JUnit/Robolectric。

## 路线图

- [ ] 文案抽取到 `strings.xml`，补英文
- [ ] 增加「文件摘要」：选中文件直接算 SHA-256（需要 `READ_EXTERNAL` 或 SAF，届时权限说明会同步更新）
- [ ] Base64 图片互转
- [ ] 深浅色与跟随系统

## 发版流程

仓库里带了一个自动发版工作流 `.github/workflows/release.yml`：**不用本地环境，也不用往网页里拖文件**，构建、创建 Release、上传 APK 全在 GitHub 的机器上完成。

1. 打开仓库的 **Actions** 标签 → 左侧选 **release** → 右侧 **Run workflow**
2. 版本号填 `1.0.0`（不带 `v`），点绿色的 **Run workflow**
3. 一两分钟后进 **Releases**：`v1.0.0` 已建好，附件里是构建出来的 APK；源码压缩包由 GitHub 自动附带

换版本时把 `docs/RELEASE_NOTES_v1.0.0.md` 复制成 `docs/RELEASE_NOTES_v1.0.1.md` 再改写；找不到对应文案就自动用 GitHub 生成的变更说明。

本地手动发版也仍然可用，推标签会触发同一个工作流：

```bash
git tag v0.1.1
git push origin v0.1.1
```

打包必须自带 `scripts/pocketkit.jks` 并 `export POCKETKIT_KS_PASS=<口令>`；包名相同但签名变了，老用户无法覆盖安装。

## 协议

[Apache License 2.0](LICENSE)，版权归 np7205750-web 所有（见 [NOTICE](NOTICE)）。

- 可以商用、可以修改、可以闭源分发，但**必须保留** `LICENSE`、`NOTICE` 与源代码中的版权声明；修改过的文件要注明改动
- 附带专利授权：贡献者不会因为专利问题反过来起诉使用者
- 不提供任何担保，也不对使用后果负责
- 这是宽松许可，不是 copyleft：你的衍生作品不必开源

