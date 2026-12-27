#!/usr/bin/env bash
# 纯逻辑自测（不需要 Android SDK / 模拟器）：
#   CoreTest 覆盖 Base64、Hex、URL、摘要、口令生成的边界与已知向量。
# 用法：scripts/test.sh

set -euo pipefail

export POCKETKIT_NO_SDK=1
source "$(dirname "${BASH_SOURCE[0]}")/env.sh"
cd "$PROJECT_ROOT"

OUT="$PROJECT_ROOT/build/test"
rm -rf "$OUT"
mkdir -p "$OUT"

"$JAVAC" -encoding UTF-8 -d "$OUT" \
  src/com/pocketkit/app/core/*.java \
  tests/CoreTest.java

"$JAVA" -Dfile.encoding=UTF-8 -cp "$OUT" com.pocketkit.app.core.CoreTest
