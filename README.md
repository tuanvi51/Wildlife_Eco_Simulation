# OOP Wildlife Eco Simulation 🌿🐺🐇

Dự án mô phỏng hệ sinh thái hoang dã thời gian thực bằng **Java + JavaFX**. Mục tiêu chính là thể hiện OOP qua kế thừa, đa hình, State Pattern, Strategy Pattern, Utility AI, mô phỏng collision, terrain, spawn và rendering.

## Tính năng hiện tại

- Mô phỏng nhiều entity: `Rabbit`, `Deer`, `Elephant`, `Wolf`, `Grass`, `FruitTree`, `Rock`, `Lake`.
- AI động vật theo nhu cầu sinh tồn: đói, khát, năng lượng, stamina, nghỉ ngơi, chạy trốn, săn mồi.
- Sói săn thỏ/nai theo vision, chỉ săn voi khi quá đói và không còn prey nhỏ trong tầm nhìn.
- Herbivore tìm thức ăn/nước theo vision; nước có memory nếu đã từng nhìn thấy hồ.
- Terrain gồm grassland, forest, mud, water; terrain ảnh hưởng spawn và movement.
- Collision với lake/rock/map bounds để entity không spawn hoặc di chuyển xuyên vùng cấm.
- Menu đầu vào để chọn số lượng animal/plant/rock ban đầu.
- Render JavaFX fullscreen/maximized, click animal để xem health/hunger/thirst/energy.

## Cấu trúc package

```text
src/
├── ai/                  # Utility AI, state machine, strategy hành vi
│   ├── behavior/         # Steering + scoring AI
│   ├── state/            # State Pattern: wander, flee, chase, attack, eat...
│   └── strategy/         # Strategy Pattern theo loài/nhóm hành vi
├── config/               # Thông số game và chỉ số từng species
├── core/                 # JavaFX entry point, game loop, spawn config/spawner
├── entities/             # Entity base, animals, plants, interface ăn được
│   ├── animals/
│   ├── interfaces/
│   └── plants/
├── environment/          # Lake, rock, terrain zone/type
├── geometry/             # Vector2, polygon, bounds, geometry utils
├── simulation/           # Simulation engine, interaction, spatial hash grid
├── util/                 # Logger/tiện ích nhỏ
├── view/                 # FXRenderer
└── world/                # World model và query API
```

Chi tiết từng package nằm trong các file `README.md` bên trong `src/...`.

## Yêu cầu môi trường

- **JDK 17+**. Khuyến nghị JDK 21 hoặc mới hơn.
- **JavaFX SDK** cùng kiến trúc với JDK.
- VS Code, IntelliJ hoặc Eclipse đều được. README này ưu tiên VS Code vì project hiện đang chạy bằng command line + `.vscode` local.

## Tải JavaFX SDK

1. Vào trang Gluon JavaFX: https://gluonhq.com/products/javafx/
2. Tải bản **JavaFX SDK** đúng OS.
3. Giải nén vào thư mục dễ nhớ, ví dụ:

```text
D:/sv_it/kiencode/oop/javafx-sdk-25.0.3
```

Trong thư mục đó phải có:

```text
D:/sv_it/kiencode/oop/javafx-sdk-25.0.3/lib
```

## Setup VS Code

Cài extension:

- **Extension Pack for Java** của Microsoft.
- Nếu VS Code hỏi chọn JDK, trỏ đến JDK 17+.

Do repo đang `.gitignore` `.vscode/`, mỗi máy tự tạo file local.

Tạo thư mục `.vscode` ở root project và tạo file `.vscode/settings.json`:

```json
{
  "java.project.sourcePaths": ["src"],
  "java.project.outputPath": "bin",
  "java.project.referencedLibraries": [
    "D:/sv_it/kiencode/oop/javafx-sdk-25.0.3/lib/*.jar"
  ]
}
```

Tạo file `.vscode/launch.json`:

```json
{
  "version": "0.2.0",
  "configurations": [
    {
      "type": "java",
      "name": "Run Wildlife Eco Simulation",
      "request": "launch",
      "mainClass": "core.FXGameLoop",
      "vmArgs": "--enable-native-access=javafx.graphics --module-path D:/sv_it/kiencode/oop/javafx-sdk-25.0.3/lib --add-modules javafx.controls,javafx.fxml,javafx.graphics"
    }
  ]
}
```

Nếu JavaFX nằm ở đường dẫn khác, sửa toàn bộ `D:/sv_it/kiencode/oop/javafx-sdk-25.0.3/lib` thành đường dẫn máy của bạn.

## Build và chạy bằng PowerShell

Đứng tại root project:

```powershell
Get-ChildItem -Path .\src -Recurse -Filter *.java | ForEach-Object { $_.FullName } | Set-Content sources.txt

cmd /c javac --module-path "D:/sv_it/kiencode/oop/javafx-sdk-25.0.3/lib" --add-modules javafx.controls,javafx.fxml,javafx.graphics -d bin @sources.txt

java --enable-native-access=javafx.graphics --module-path "D:/sv_it/kiencode/oop/javafx-sdk-25.0.3/lib" --add-modules javafx.controls,javafx.fxml,javafx.graphics -cp bin core.FXGameLoop
```

Lưu ý: dùng `cmd /c javac ... @sources.txt` vì PowerShell dễ hiểu nhầm `@sources.txt` thành splatting.

## Điều khiển trong game

- `D`: bật/tắt debug overlay.
- `R`: quay lại menu để chỉnh số lượng entity và respawn world.
- Click vào animal: hiện panel health/hunger/thirst/energy.
- Click vùng trống: bỏ chọn animal.

## Git policy cho team

Repo nên chỉ commit source + docs:

- Commit: `src/**`, `README.md`, `.gitignore`.
- Không commit: `bin/`, `out/`, `.class`, `.vscode/`, `.classpath`, `.project`, `sources.txt`, patch/zip local.

Nếu trước đó đã lỡ track file build/IDE, chạy:

```powershell
git rm -r --cached bin out .vscode .classpath .project sources.txt
git rm --cached *.patch
```

Nếu có file không tồn tại thì Git báo lỗi, bỏ qua file đó hoặc xóa từng file đang có trong `git status`.

## Gợi ý luồng commit hiện tại

Nên chia nhỏ thành 4 commit để team dễ review:

1. `chore: restrict repository to source files`  
   Cập nhật `.gitignore`, remove `bin/out/.vscode/sources.txt/*.patch` khỏi index nếu đang bị track.

2. `docs: rewrite project and package documentation`  
   Cập nhật root `README.md` và README cho các package trong `src`.

3. `fix: improve simulation AI and collision behavior`  
   Những thay đổi logic đã patch trước đó: spawn tránh lake, bounds unstuck, wolf hunting, fleeing/resting.

4. `feat: add runtime menu and animal inspection HUD`  
   Menu chọn số entity, render fullscreen/maximized, click animal hiện chỉ số.

Nếu m đang cần push nhanh cho team, có thể gộp 3 + 4 thành một commit: `feat: update simulation gameplay and UI`.
