#!/usr/bin/env zsh
set -euo pipefail

PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"
JAVAFX_LIB="${JAVAFX_LIB:-/Users/hoangson/SDKs/javafx-sdk-25.0.3/lib}"

cd "$PROJECT_DIR"

find src -name '*.java' | sort > sources.txt
javac --module-path "$JAVAFX_LIB" \
  --add-modules javafx.controls,javafx.fxml,javafx.graphics \
  -d bin @sources.txt

exec java --enable-native-access=javafx.graphics \
  --module-path "$JAVAFX_LIB" \
  --add-modules javafx.controls,javafx.fxml,javafx.graphics \
  -cp bin core.FXGameLoop
