#!/usr/bin/env zsh
set -euo pipefail

if [[ -z "${JAVAFX_LIB:-}" ]]; then
  echo "Lỗi: Chưa cung cấp đường dẫn đến thư viện JavaFX."
  echo "Cách sử dụng hợp lệ: JAVAFX_LIB=\"path/to/javafx-sdk-25.0.3/lib\" ./run_macos.sh"
  exit 1
fi

PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$PROJECT_DIR"

mkdir -p bin

find src -name '*.java' | sort > sources.txt
javac --module-path "$JAVAFX_LIB" \
  --add-modules javafx.controls,javafx.fxml,javafx.graphics,javafx.media \
  -d bin @sources.txt

exec java --enable-native-access=javafx.graphics \
  --module-path "$JAVAFX_LIB" \
  --add-modules javafx.controls,javafx.fxml,javafx.graphics,javafx.media \
  -cp bin core.FXGameLoop
