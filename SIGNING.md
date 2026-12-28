# 签名策略（从 1.0.1 起签名固定）

一句话：**1.0.1 之后不再更换签名密钥**。换了老用户就覆盖升级不了，只能卸载重装。

## 固定证书

| 项 | 值 |
| --- | --- |
| Subject | `CN=PocketKit, OU=Release, O=PocketKit, L=-, ST=-, C=CN` |
| SHA-256 | `23a0d9864c65933b624ca1c90e851c535eaa98c0765333585ddbc3f578ad2975` |
| SHA-1 | `334de8f70bdcedf833651c6f471f7be616528452` |
| 算法 / 位数 | RSA 3072，PKCS12，有效期至 2056-12-20 |

## 密钥放在哪

- 密钥文件 `pocketkit.jks` **不入库**，`.gitignore` 已排除 `*.jks`、`*.keystore`、`keystore.properties`。
- GitHub Actions Secret `POCKETKIT_KS_B64`：密钥文件的 Base64。
- GitHub Actions Secret `POCKETKIT_KS_PASS`：密钥口令。
- workflow 在构建前把 `POCKETKIT_KS_B64` 解码成 `scripts/pocketkit.jks`（`chmod 600`），runner 是临时的，用完不保留。
- 口令只通过环境变量传递（`apksigner --ks-pass env:POCKETKIT_KS_PASS`），不写进脚本、不进命令行参数、不进日志。

## 防呆：指纹钉死

`scripts/build.sh` 签名完成后会比对证书 SHA-256，与上表不一致就直接失败并删掉产物；release workflow 用的是同一个脚本，所以 CI 里也拦得住。也就是说换密钥不能“悄悄换”，必须同时改脚本里的期望值和本文件，是一次明确的、需要写进 CHANGELOG 的破坏性变更。

本地手工核对：

```bash
apksigner verify --print-certs dist/pocketkit-<版本>.apk | grep 'SHA-256 digest'
```

## 历史：为什么 0.1.0 / 1.0.0 不能覆盖升级

- **0.1.0**：证书 `4334385b…3402`。旧版 `build.sh` 找不到 keystore 就当场 `keytool -genkeypair` 生成一把，这个包用的是那次临时生成的钥匙，私钥已随构建目录丢失。
- **1.0.0**：证书 `75:45:F6:AD:…:19:89`，同为构建时临时生成。该 Release 已删除，页面留了一条“临时签名、已作废”的说明。

以上两版都**没有可用的私钥**，所以不存在“补签一个能覆盖它们的包”这回事，只能卸载后装 1.0.1。这一刀只切一次：从 1.0.1 开始，往上所有版本都能直接覆盖升级。
