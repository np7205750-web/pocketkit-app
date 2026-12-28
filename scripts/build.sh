#!/usr/bin/env bash
# 不依赖 Gradle 与 Android Studio，直接出 APK。
# 用法：scripts/build.sh
# 产物：dist/pocketkit-<version>.apk

set -euo pipefail

source "$(dirname "${BASH_SOURCE[0]}")/env.sh"
cd "$PROJECT_ROOT"

VERSION="$(grep -o 'android:versionName="[^"]*"' AndroidManifest.xml | head -1 | cut -d'"' -f2)"
VERSION="${VERSION:-0.0.0}"
VERSION_CODE="$(grep -o 'android:versionCode="[^"]*"' AndroidManifest.xml | head -1 | cut -d'"' -f2)"
VERSION_CODE="${VERSION_CODE:-1}"

echo "JDK        : $JDK_HOME"
echo "SDK        : $SDK_HOME"
echo "platform   : $ANDROID_PLATFORM"
echo "build-tools: $BUILDTOOLS_VERSION"
echo "version    : $VERSION ($VERSION_CODE)"
echo

OUT="$PROJECT_ROOT/build"
rm -rf "$OUT"
mkdir -p "$OUT/classes" "$OUT/dex" "$OUT/res" "$PROJECT_ROOT/dist"

# 1) 编译资源
echo "[1/6] 编译资源"
"$AAPT2" compile --dir res -o "$OUT/res/resources.zip"

echo "[2/6] 链接资源与清单"
"$AAPT2" link \
  -o "$OUT/unsigned.apk" \
  -I "$ANDROID_JAR" \
  --manifest AndroidManifest.xml \
  -R "$OUT/res/resources.zip" \
  --auto-add-overlay \
  --min-sdk-version 21 \
  --target-sdk-version 34 \
  --version-code "$VERSION_CODE" \
  --version-name "$VERSION"

# 3) 编译 Java
echo "[3/6] 编译 Java"
find src -name '*.java' > "$OUT/sources.txt"
if ! "$JAVAC" -encoding UTF-8 -source 11 -target 11 \
  -classpath "$ANDROID_JAR" \
  -d "$OUT/classes" \
  @"$OUT/sources.txt" > "$OUT/javac.log" 2>&1; then
  grep -v 'bootstrap class path' "$OUT/javac.log" >&2 || true
  echo "Java 编译失败，详见 $OUT/javac.log" >&2
  exit 1
fi
grep -v 'bootstrap class path' "$OUT/javac.log" || true

if [ ! -d "$OUT/classes/com/pocketkit/app" ]; then
  echo "Java 编译产物缺失" >&2
  exit 1
fi

# 4) 转 dex
echo "[4/6] 生成 classes.dex"
find "$OUT/classes" -name '*.class' > "$OUT/classes.txt"
"$D8" --release --min-api 21 --lib "$ANDROID_JAR" \
  --output "$OUT/dex" @"$OUT/classes.txt"

# 5) 把 dex 塞进 APK（aapt2 link 之后再追加）
echo "[5/6] 打包并优化对齐"
( cd "$OUT/dex" && zip -q -X "$OUT/unsigned.apk" classes.dex )
"$ZIPALIGN" -f -p 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"

# 6) 签名（密钥与口令都绝不入库）
echo "[6/6] 签名"
# 密钥路径固定，不再放在 build/ 里随构建重建：
# 以前每次构建都现生成一把随机钥匙，等于每次发布都换证书，老用户永远无法覆盖升级。
KS="${POCKETKIT_KEYSTORE:-$PROJECT_ROOT/scripts/pocketkit.jks}"
KS_ALIAS="${POCKETKIT_KS_ALIAS:-pocketkit}"
KS_PASS="${POCKETKIT_KS_PASS:-}"
if [ ! -f "$KS" ]; then
  echo "缺少签名密钥：$KS" >&2
  echo "本地：把 pocketkit.jks 放到 scripts/，并 export POCKETKIT_KS_PASS=<口令>。" >&2
  echo "CI  ：由 GitHub Actions 从 Secret POCKETKIT_KS_B64 / POCKETKIT_KS_PASS 还原。" >&2
  exit 1
fi
if [ -z "$KS_PASS" ]; then
  echo "缺少密钥口令：请设置环境变量 POCKETKIT_KS_PASS。" >&2
  echo "口令只放在环境变量 / CI Secret 里，不写进脚本、不写进命令行参数。" >&2
  exit 1
fi

APK="$PROJECT_ROOT/dist/pocketkit-$VERSION.apk"
# 用 env: 形式让 apksigner 自己读环境变量，口令不会出现在命令行、也不会出现在进程列表和日志里
"$APKSIGNER" sign \
  --ks "$KS" --ks-pass env:POCKETKIT_KS_PASS --key-pass env:POCKETKIT_KS_PASS \
  --ks-key-alias "$KS_ALIAS" \
  --min-sdk-version 21 \
  --out "$APK" "$OUT/aligned.apk"

"$APKSIGNER" verify --min-sdk-version 21 "$APK" >/dev/null

# 7) 证书指纹钉死（从 1.0.1 起签名固定，不再允许更换）
# 密钥文件被换、或 CI 里 Secret 被改成别的钥匙时，这里会直接失败。
EXPECTED_CERT="${POCKETKIT_CERT_SHA256:-23a0d9864c65933b624ca1c90e851c535eaa98c0765333585ddbc3f578ad2975}"
# 不锚定具体行的前缀：不同 build-tools 版本的 apksigner 输出格式与流（stdout/stderr）都不一样
ACTUAL_CERT="$("$APKSIGNER" verify --print-certs "$APK" 2>&1 \
  | grep -i 'certificate SHA-256 digest' | head -1 | awk '{print $NF}' \
  | tr -d ':' | tr 'A-F' 'a-f')"
if [ "$ACTUAL_CERT" != "$EXPECTED_CERT" ]; then
  echo "签名证书与固定指纹不一致，构建中止。" >&2
  echo "  期望：$EXPECTED_CERT" >&2
  echo "  实际：$ACTUAL_CERT" >&2
  echo "从 1.0.1 起签名固定；换证书会让已装用户无法覆盖升级。" >&2
  rm -f "$APK"
  exit 1
fi

echo
echo "证书指纹：$ACTUAL_CERT（固定）"
echo "完成：$APK"
ls -lh "$APK" | awk '{print "大小：" $5}'
