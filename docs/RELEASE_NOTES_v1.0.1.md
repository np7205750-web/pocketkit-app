# PocketKit 1.0.1

1.0.0 的两处遗留问题修补版：界面版本号不再写死，签名口令不再明文进仓库。

## 修了什么

**1. 界面底部版本号不再写死**

`MainActivity` 里原本硬编码 `VERSION = "0.1.0"`，所以哪怕装的是 1.0.0，首页底下还写着 `v0.1.0`。现在改成运行时从 `PackageManager` 读安装包的 `versionName`，包版本变了，界面自然跟着变，不会再对不上。

**2. 签名口令从仓库里彻底移除**

旧版 `scripts/build.sh` 里写着 `--ks-pass pass:android --key-pass pass:android` —— 密钥文件本身没入库，但**口令是明文写在公开仓库里的**，这同样是错。现在：

- 口令只从环境变量 `POCKETKIT_KS_PASS` 读取，用 `apksigner --ks-pass env:POCKETKIT_KS_PASS` 的形式交给它，脚本里、命令行里、进程列表里、CI 日志里都不出现口令字面量；
- 密钥文件固定为 `scripts/pocketkit.jks`，`.gitignore` 排除 `*.jks`，仓库里没有任何密钥文件；
- GitHub Actions 从两个 Secret 临时还原：`POCKETKIT_KS_B64`（PKCS12 的 Base64）和 `POCKETKIT_KS_PASS`（口令），用完随 runner 销毁；
- 缺任一项，构建直接失败退出，不会静默产出一个换钥匙的包。

**3. 密钥轮换**

旧证书连同它的口令一起作废。新证书：3072 位 RSA，口令为 40 位随机串，SHA-256 指纹 `23:A0:D9:86:4C:65:93:3B:…:29:75`，有效期至 2056 年。

**4. 历史核查**

逐提交扫过全部历史（12 个提交），没有 `.jks / .keystore / .p12 / .pem`，没有 PKCS12 的 `MIIK…` Base64 块，没有私钥或证书块。历史无需改写。

## 安装

签名与 1.0.0 不同，**请先卸载已装版本再安装本版**。从 1.0.1 起证书固定，后续版本可正常覆盖升级。

| 项目 | 数值 |
| --- | --- |
| 安装包 | 约 37 KB |
| 权限 | 0 条 |
| 测试 | 40 项断言全过 |
| 支持系统 | Android 5.0（API 21）～ Android 14（targetSdk 34） |
