#!/usr/bin/env zsh
set -euo pipefail

PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$PROJECT_DIR"

: "${JAVAFX_LIB:?Please set JAVAFX_LIB to your JavaFX SDK lib folder}"

mkdir -p bin

find src -name '*.java' | sort > sources.txt

javac \
  --module-path "$JAVAFX_LIB" \
  --add-modules javafx.controls,javafx.fxml,javafx.graphics,javafx.media \
  -cp "lib/*" \
  -d bin \
  @sources.txt

exec java \
  --enable-native-access=javafx.graphics,javafx.media \
  --module-path "$JAVAFX_LIB" \
  --add-modules javafx.controls,javafx.fxml,javafx.graphics,javafx.media \
  -cp "bin:lib/*" \
  core.FXGameLoop