#!/usr/bin/env bash
# 不依赖 Gradle 与 Android Studio，直接出 APK。
# 用法：scripts/build.sh
# 产物：dist/pocketkit-<version>.apk

set -euo pipefail

source "$(dirname "${BASH_SOURCE[0]}")/env.sh"
cd "$PROJECT_ROOT"

VERSION="$(grep -o 'android:versionName="[^"]*"' AndroidManifest.xml | head -1 | cut -d'"' -f2)"
VERSION="${VERSION:-0.0.0}"

echo "JDK        : $JDK_HOME"
echo "SDK        : $SDK_HOME"
echo "platform   : $ANDROID_PLATFORM"
echo "build-tools: $BUILDTOOLS_VERSION"
echo "version    : $VERSION"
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
  --version-code 1 \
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

# 6) 签名（本地调试用；正式发布请换成你自己的密钥）
echo "[6/6] 签名"
KS="$OUT/debug.jks"
if [ ! -f "$KS" ]; then
  "$KEYTOOL" -genkeypair -v \
    -keystore "$KS" -storepass android -keypass android \
    -alias pocketkit -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=PocketKit Debug, OU=Dev, O=PocketKit, L=-, S=-, C=CN" >/dev/null 2>&1
fi

APK="$PROJECT_ROOT/dist/pocketkit-$VERSION.apk"
"$APKSIGNER" sign \
  --ks "$KS" --ks-pass pass:android --key-pass pass:android --ks-key-alias pocketkit \
  --min-sdk-version 21 \
  --out "$APK" "$OUT/aligned.apk"

"$APKSIGNER" verify --min-sdk-version 21 "$APK" >/dev/null
echo
echo "完成：$APK"
ls -lh "$APK" | awk '{print "大小：" $5}'
