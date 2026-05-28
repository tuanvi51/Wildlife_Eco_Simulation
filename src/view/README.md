# Package `view`

Chứa phần render JavaFX.

## Class chính

- `FXRenderer`: vẽ terrain, lake, plants, rocks, animals, HUD và debug overlay.

## Ghi chú

Renderer chỉ đọc dữ liệu từ `World`; không nên tự thay đổi logic simulation hoặc spawn entity.
