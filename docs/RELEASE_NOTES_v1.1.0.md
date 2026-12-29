# PocketKit 1.1.0

协议换成 Apache License 2.0，界面加上作者与仓库地址。功能与 1.0.1 完全一致。

## 改了什么

**1. 协议：MIT → Apache License 2.0**

- 仓库新增 `NOTICE`：写明版权人 np7205750-web、许可版本、以及"不使用任何第三方组件"。
- `LICENSE` 换成 Apache 2.0 全文。
- 为什么要换：Apache 2.0 除了同样允许商用和闭源，还**明确带了专利授权**——贡献者不会在事后拿专利反诉使用者；同时它要求保留 `NOTICE`，谁把项目改成自己的再分发，也抹不掉原作者信息。MIT 只有一句免责，遇到纠纷时能说的更少。

**2. 界面底部**

```
v1.1.0 · Apache License 2.0
© 2026 np7205750-web
github.com/np7205750-web/pocketkit-app
```

版本号仍是运行时从 `PackageManager` 读，不写死。

## 安装

- **可以直接覆盖升级**：签名证书没变（仍是 `23A0D986…2975`），1.0.1 的用户不用卸载。
- 从 0.1.0 / 1.0.0 升上来仍需先卸载一次（那两版是临时密钥，私钥已丢失，详见 [SIGNING.md](https://github.com/np7205750-web/pocketkit-app/blob/main/SIGNING.md)）。

| 项目 | 数值 |
| --- | --- |
| 安装包 | 约 37 KB |
| 权限 | 0 条 |
| 测试 | 40 项断言全过 |
| 支持系统 | Android 5.0（API 21）～ Android 14（targetSdk 34） |

## 三个工具没变

口令生成（系统 `SecureRandom`，可排除易混字符）、摘要计算（MD5 / SHA-1 / SHA-256 / SHA-512，位数标注按真实输出算）、编码转换（Base64 / URL / 十六进制，双向）。
