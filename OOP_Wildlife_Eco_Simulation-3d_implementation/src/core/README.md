# Package `core`

Chứa entry point và phần điều phối cấp cao của ứng dụng.

## Class chính

- `FXGameLoop`: JavaFX Application, menu start/reset, input, game loop, render loop.
- `WorldSpawner`: tạo terrain, lake, animal, plant, rock ban đầu.
- `SpawnConfig`: số lượng entity do người dùng chọn ở menu.

## Trách nhiệm

Package này nối UI JavaFX với simulation. Không nên nhét quá nhiều logic AI chi tiết vào đây.
