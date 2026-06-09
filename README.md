# OOP Wildlife Eco Simulation 🌿🐺🐇🐯🏹🐠

Dự án mô phỏng hệ sinh thái hoang dã thời gian thực được xây dựng bằng **Java + JavaFX**. Đây là một sản phẩm học thuật nhằm thể hiện sâu sắc các nguyên lý lập trình hướng đối tượng (OOP) cùng các mẫu thiết kế (Design Patterns) phổ biến trong phát triển trò chơi và mô phỏng AI.

---

## I. KIẾN TRÚC OOP & DESIGN PATTERNS

Dự án áp dụng chặt chẽ các nguyên lý thiết kế phần mềm để tạo ra một hệ thống AI mô phỏng linh hoạt, dễ mở rộng:

### 1. Kế thừa & Đa hình (Inheritance & Polymorphism)
*   **Cây kế thừa thực thể (`Entity`)**: 
    *   Lớp cha trừu tượng `Entity` quản lý vị trí (`position`), kích thước (`size`), và máu (`health`).
    *   `Plant` (Thực vật) kế thừa `Entity`, chia nhánh thành `Grass` (Cỏ trên cạn), `FruitTree` (Cây quả rừng), và `Algae` (Tảo dưới nước).
    *   `Animal` (Động vật) kế thừa `Entity`, quản lý đói (`hunger`), khát (`thirst`), năng lượng (`energy`), thể lực (`stamina`), và tốc độ (`speed`).
    *   `Animal` chia nhánh thành `Herbivore` (Ăn cỏ) và `Carnivore` (Ăn thịt).
    *   Các loài cụ thể kế thừa từ `Herbivore` (`Rabbit`, `Deer`, `Elephant`, `Fish`) hoặc `Carnivore` (`Wolf`, `Tiger`, `Hunter`) và cài đặt các phương thức đặc trưng như sinh sản (`createOffspring`).
*   **Đa hình trong tương tác**: Mọi thực thể được quản lý chung qua danh sách `Entity` hoặc `Animal` trong `World`. Việc di chuyển, va chạm và vẽ đồ họa được thực hiện đa hình thông qua các phương thức ghi đè (`update`, `draw`), giúp hệ thống tự động gọi đúng logic của từng loài cụ thể mà không cần kiểm tra kiểu dữ liệu thủ công.

### 2. State Pattern (Máy trạng thái hành vi)
Hành vi tức thời của động vật được đóng gói hoàn toàn trong các lớp trạng thái kế thừa từ interface `State` (nằm trong thư mục `src/ai/state/`):
*   Các trạng thái chính: `WanderState` (Đi dạo), `SearchFoodState` (Tìm thức ăn), `SearchWaterState` (Tìm nước), `EatingState` (Ăn), `DrinkingState` (Uống), `RestState` (Ngủ), `FleeState` (Chạy trốn), `ChaseState` (Đuổi bắt), `AttackState` (Tấn công), `MateSearchState` (Tìm bạn đời).
*   Động vật chuyển đổi trạng thái năng động thông qua phương thức `animal.changeState(State newState)`. Trạng thái hiện tại sẽ tự quản lý logic di chuyển và tương tác vật lý trong phương thức `execute()`.

### 3. Strategy Pattern (Chiến thuật sinh tồn)
Chiến thuật di chuyển và phản ứng dài hạn của động vật được đóng gói trong các lớp kế thừa từ `SurvivalStrategy` (nằm trong thư mục `src/ai/strategy/`):
*   `ScaredStrategy`: Ưu tiên chạy trốn (`FleeState`) ngay khi phát hiện kẻ địch trong tầm nhìn (Thỏ, Nai, Cá).
*   `PassiveStrategy`: Chỉ phản công hoặc đuổi bắt khi bản thân hoặc thành viên gia đình bị tấn công trực tiếp trước (Voi).
*   `HunterStrategy`: Chủ động đi săn khi đói đạt ngưỡng cảnh báo (Sói).
*   `AmbushStrategy`: Phục kích ẩn nấp, chỉ lao vào đuổi bắt khi con mồi đi vào phạm vi cực gần (Hổ).
*   `AggressiveStrategy`: Chiến thuật liều lĩnh kích hoạt động khi động vật ăn cỏ quá đói (phớt lờ kẻ địch ở xa để cố ăn cỏ).
*   `HumanHunterStrategy`: Chiến thuật tuần tra và xả súng từ xa của Thợ săn.

### 4. Utility AI (Trí tuệ nhân tạo theo điểm số)
Hệ thống AI không sử dụng các câu lệnh `if-else` cứng nhắc để chọn hành vi, mà sử dụng thuật toán chấm điểm Utility AI (`UtilityAI.java`):
*   Từng nhu cầu (Đói, Khát, Năng lượng, Sợ hãi, Bạn đời) được tính toán ra một điểm số (`Utility Score`) từ 0 đến hàng ngàn điểm dựa trên tỷ lệ phần trăm hao hụt sinh học.
*   Hệ thống sẽ so sánh các điểm số này theo từng frame để chọn ra hành động có điểm cao nhất để thực thi (`bestAction`).
*   **Cơ chế Behavior Lock**: Khi một hành động được chọn (ví dụ đi tìm nước), con vật sẽ khóa mục tiêu (`lockedChain = "WATER_CHAIN"`) và được cộng thêm `2000` điểm thưởng vào hành động đó để kiên trì thực hiện cho đến khi nhu cầu được thỏa mãn, tránh hiện tượng chập chờn hành vi giữa các frame.

---

## II. CÁC CƠ CHẾ SINH THÁI & HÀNH VI NÂNG CAO

Dự án đã tích hợp nhiều cơ chế mô phỏng sinh thái phức tạp và thông minh:

### 1. Săn mồi theo bầy đàn (Pack Hunting)
*   **Sức mạnh bầy đàn (`Pack Strength`)**: Thú ăn thịt khi đi gần nhau sẽ tự động phát hiện và cộng dồn sức mạnh chiến đấu của tất cả đồng loại cùng loài trong bán kính mở rộng `1.5 * visionRange`.
*   **Hỗ trợ đi săn chung**: Khi một cá thể cùng loài phát hiện và rượt đuổi một con mồi lớn, nó có thể chia sẻ tầm nhìn và mục tiêu cho đồng loại gần đó. Toàn bộ bầy thú ăn thịt có thể cùng chuyển sang trạng thái `CHASING`.
*   **Sát thương theo tương quan lực lượng**: Combat strength của bầy ảnh hưởng cả sát thương gây ra và sát thương phản hồi.

### 2. Terrain theo loài và chiến thuật trú rừng
*   **Forest là lợi thế của herbivore**: Thỏ được tăng tốc mạnh trong forest, các herbivore khác cũng được lợi nhẹ. Predator và hunter bị giảm tốc do cây/bụi rậm cản trở.
*   **Grassland là lợi thế của predator**: Ở đồng cỏ, predator và hunter di chuyển hiệu quả hơn, còn thỏ không có lợi thế như trong forest.
*   **Herbivore chủ động chạy vào rừng**: Khi bị predator đuổi, herbivore trên cạn sẽ tìm forest phù hợp gần đó và chạy về vùng có lợi thế nếu có.
*   **Water không dùng speed rule riêng**: Cá là loài chính di chuyển hợp lệ trong hồ, còn động vật trên cạn đã bị chặn khỏi nước, nên terrain effect tập trung vào khác biệt giữa đồng cỏ và forest.

### 3. Nguồn nước, tảo và cá
*   **Hồ nước unlimited**: `Lake` không còn cạn vĩnh viễn. `isDry()` luôn trả `false`, còn `drink(amount)` không trừ nước trong hồ.
*   **Không còn bốc hơi trong mùa hạn**: `World.update(...)` không trừ nước hồ ở mùa `DROUGHT`.
*   **Tảo tái tạo đúng loại**: `Algae` sinh ra `Algae`, không còn rơi vào nhánh mặc định tạo `Grass`.
*   **Ràng buộc nước**: Cá (`Fish`) và Tảo (`Algae`) bị ràng buộc trong phạm vi hồ nước. Động vật trên cạn bình thường không thể đi xuống nước.
*   **Giảm bùng nổ cá**: Cá có số lượng spawn mặc định thấp hơn, slider bị giới hạn thấp hơn, và chu kỳ sinh sản được kéo dài mạnh để giảm nguy cơ lag.

### 4. Bộ nhớ nguồn nước và drinking range
*   **Ghi nhớ nơi từng uống nước**: Khi vào trạng thái uống hoặc đang uống, động vật lưu lại điểm bờ hồ gần nhất bằng `knownWaterPosition`.
*   **Tìm lại nguồn nước cũ**: Khi khát lần sau mà không thấy hồ trong tầm nhìn, động vật sẽ đi về nguồn nước đã ghi nhớ thay vì đi lang thang ngẫu nhiên.
*   **Tự dọn memory lỗi**: Nếu điểm nước đã nhớ bị blocked hoặc không còn hợp lệ, memory sẽ được xóa để tránh kẹt hành vi.
*   **Đồng bộ khoảng cách uống**: Utility AI, `SearchWaterState` và `DrinkingState` cùng dùng range dạng `animal.getSize() + 5.0`, tránh lỗi thú lớn đứng gần hồ nhưng bị chập chờn state.

### 5. Mating ổn định hơn
*   **Breeding cooldown**: Animal có `breedingCooldown` để tránh lặp giao phối liên tục khi spawn con non thất bại.
*   **Reproduction có kết quả rõ ràng**: `reproduceWith(...)` trả về `boolean`, cho phép state biết sinh sản thành công hay thất bại.
*   **Không khóa mate đang bận**: `World.findNearestMate(...)` chỉ chọn bạn đời đang rảnh hoặc cũng đang `MATE_SEARCHING`, tránh cảnh một con đang đi ăn/uống bị con khác đuổi theo vô hạn.

### 6. Flee, family danger và predator awareness
*   **Flee distance đồng bộ**: Utility AI giữ điểm flee cho tới cùng safe distance với `FleeState`, tránh chuyển về wander quá sớm.
*   **Flee dùng steering an toàn hơn**: Non-herbivore khi chạy trốn dùng steering + obstacle avoidance, không còn chỉ gán thẳng velocity.
*   **Gia đình phản ứng khi follower bị cắn**: Nếu follower/con non bị tấn công, nó chuyển sang flee và leader cũng được cảnh báo để chạy trốn.
*   **Predator không còn mù khi chase/attack**: `ChaseState` và `AttackState` có quét threat mạnh hơn trong tầm nhìn. Nếu gặp hunter/predator/fearless animal nguy hiểm hơn, animal có thể bỏ mục tiêu hiện tại để chạy.

### 7. Hồi phục máu và sinh tồn dài hạn
*   **Health recovery thụ động**: Animal hồi máu chậm khi không đói/khát nặng và còn đủ energy.
*   **Sát thương không còn vĩnh viễn tuyệt đối**: Những cá thể sống sót sau combat có thể phục hồi dần nếu ecosystem ổn định.

### 8. Tránh né đồng loại phân cấp (Hierarchy Yielding)
Để tránh tình trạng các thực thể chồng lấn hoặc đẩy nhau hỗn loạn khi di chuyển, thuật toán local separation được phân cấp:
*   Độ ưu tiên nhường đường: Voi/Thú không sợ hãi > Thú ăn thịt > Động vật ăn cỏ nhỏ.
*   Thực thể có độ ưu tiên thấp hơn sẽ chịu lực đẩy tránh né mạnh hơn để chủ động dạt ra nhường đường cho thực thể mạnh hơn.
*   Nếu cùng cấp độ ưu tiên, thực thể có kích thước cơ thể nhỏ hơn sẽ chủ động tránh né thực thể lớn hơn.

### 9. Map procedural và preset kích thước
*   **Map mặc định 16:9**: Default hiện là `2400x1350`.
*   **Map preset đẹp để fit màn hình**: Menu chỉ cho chọn các preset 16:9 (`1600x900`, `1920x1080`, `2400x1350`, `3200x1800`, `3840x2160`), không nhập kích thước tùy ý.
*   **Terrain không còn sát nhau quá mức**: Lake/forest dùng thuật toán placement có khoảng hở và radius an toàn để hạn chế tràn khỏi map.
*   **Xóa bỏ bùn (Mud)**: Địa hình bùn (`MUD`) đã được loại bỏ để đơn giản hóa bản đồ địa hình.

### 10. Toolbar Spawn Entity và Delete Entity
*   **Spawn runtime**: Khi mô phỏng đang chạy, toolbar phía trên cho phép chọn `Rabbit`, `Deer`, `Wolf`, `Elephant`, `Tiger`, `Hunter`, `Grass`, `Tree`, `Rock`, `Bush`, sau đó click map để spawn.
*   **ID thủ công**: Các thực thể được tạo từ toolbar có tiền tố `manual-`.
*   **Inspect mọi entity chính**: Click vào animal, plant, rock, bush hoặc corpse để hiện info panel. Lake và terrain zone không được select/delete.
*   **Delete trong info panel**: Panel có nút `Delete Entity` để xóa entity đang chọn. Tree hit-test đã được chỉnh để click vào tán hoặc thân cây đều nhận diện được.

### 11. Day/Night render và tốc độ mô phỏng
*   **Trời tối có overlay riêng**: Khi `World.isNight()` bước vào pha đêm, renderer phủ lớp tối xanh nhẹ lên world, có fade vào/ra để không bật tắt đột ngột.
*   **HUD vẫn rõ**: Night overlay chỉ phủ phần world, sau đó HUD và info panel mới được vẽ nên không bị tối theo.
*   **Tăng tốc mô phỏng**: Toolbar có các mức `1x`, `2x`, `4x`; tốc độ được áp dụng bằng cách nhân `deltaTime` trước khi đưa vào `SimulationEngine`.
*   **Hunter combat ổn định hơn**: Hunter đang chase sẽ retarget đúng con gần nhất hợp lệ và chuyển thẳng sang `AttackState` khi mục tiêu đã vào range.

---

## III. CẤU TRÚC THƯ MỤC DỰ ÁN

```text
src/
├── ai/                      # Trí tuệ nhân tạo điều khiển động vật
│   ├── behavior/            # Thuật toán Steering (seek, tránh vật cản) và Utility AI scoring
│   ├── state/               # State Pattern: máy trạng thái hành vi tức thời
│   └── strategy/            # Strategy Pattern: chiến thuật sinh tồn theo loài
├── config/                  # Quản lý hằng số GameConfig và chỉ số loài AnimalSpecies
├── core/                    # JavaFX Entry Point (FXGameLoop), spawner khởi tạo thế giới
├── entities/                # Thực thể trong thế giới
│   ├── animals/             # Lớp Animal và các loài cụ thể (Wolf, Tiger, Fish, Hunter...)
│   ├── interfaces/          # Các interface ăn được (Edible, PlantEdible)
│   └── plants/              # Thực vật (Grass, FruitTree, Algae)
├── environment/             # Môi trường chướng ngại vật (Lake, Rock, Bush, TerrainZone)
├── geometry/                # Lớp toán học Vector2, PolygonShape, va chạm hình học
├── simulation/              # Động cơ mô phỏng thế giới, lưới SpatialHashGrid tối ưu va chạm
├── util/                    # Tiện ích ghi log hệ thống (GameLogger)
├── view/                    # Bộ kết xuất canvas đồ họa JavaFX (FXRenderer)
└── world/                   # Quản lý danh sách thực thể và các API truy vấn không gian thế giới
```

---

## IV. HƯỚNG DẪN CÀI ĐẶT & CHẠY ỨNG DỤNG

### 1. Yêu cầu hệ thống
*   **Java Development Kit (JDK) 17 hoặc 21** trở lên.
*   **JavaFX SDK** tương thích với hệ điều hành của bạn.

### 2. Tải JavaFX SDK
1.  Truy cập trang tải JavaFX: [https://gluonhq.com/products/javafx/](https://gluonhq.com/products/javafx/)
2.  Tải bản **JavaFX SDK** (Ví dụ: `openjfx-21.0.11_windows-x64_bin-sdk`).
3.  Giải nén vào máy, ghi nhớ đường dẫn đến thư mục `lib` của JavaFX SDK (Ví dụ: `D:/Apps/javafx-sdk-21/lib`).

### 3. Thiết lập Visual Studio Code (Local Configuration)
Tạo thư mục `.vscode` ở root project của bạn và tạo 2 file cấu hình sau (nhớ thay đổi đường dẫn JavaFX SDK cho đúng với máy của bạn):

*   **`.vscode/settings.json`**:
    ```json
    {
      "java.project.sourcePaths": ["src"],
      "java.project.outputPath": "bin",
      "java.project.referencedLibraries": [
        "D:/Apps/javafx-sdk-21/lib/*.jar"
      ]
    }
    ```

*   **`.vscode/launch.json`**:
    ```json
    {
      "version": "0.2.0",
      "configurations": [
        {
          "type": "java",
          "name": "Run Wildlife Eco Simulation",
          "request": "launch",
          "mainClass": "core.FXGameLoop",
          "vmArgs": "--enable-native-access=javafx.graphics --module-path D:/Apps/javafx-sdk-21/lib --add-modules javafx.controls,javafx.fxml,javafx.graphics"
        }
      ]
    }
    ```

### 4. Biên dịch và Chạy bằng PowerShell / Terminal
Đứng tại thư mục gốc của dự án, chạy các lệnh sau:

#### macOS

**macOS quick start** nếu JavaFX SDK đang ở `/Users/hoangson/SDKs/javafx-sdk-25.0.3/lib`:

```bash
./run_macos.sh
```

Nếu JavaFX SDK nằm ở đường dẫn khác:

```bash
JAVAFX_LIB="/path/to/javafx-sdk/lib" ./run_macos.sh
```

#### Windows PowerShell

Nếu JavaFX SDK đang ở `D:/Apps/javafx-sdk-21/lib`, chạy:

```powershell
$env:JAVAFX_LIB = "D:/Apps/javafx-sdk-21/lib"
New-Item -ItemType Directory -Force bin | Out-Null
Get-ChildItem -Path .\src -Recurse -Filter *.java | ForEach-Object { '"' + $_.FullName + '"' } | Set-Content -Encoding ASCII sources.txt
javac --module-path "$env:JAVAFX_LIB" --add-modules "javafx.controls,javafx.fxml,javafx.graphics" -d bin '@sources.txt'
java --enable-native-access=javafx.graphics --module-path "$env:JAVAFX_LIB" --add-modules "javafx.controls,javafx.fxml,javafx.graphics" -cp bin core.FXGameLoop
```

Nếu JavaFX SDK nằm ở đường dẫn khác, chỉ cần đổi dòng đầu:

```powershell
$env:JAVAFX_LIB = "D:/duong-dan-khac/javafx-sdk/lib"
```

Lệnh Windows trên thực hiện đủ 3 bước:

*   Tạo thư mục `bin` nếu chưa có.
*   Quét toàn bộ file `.java` trong `src/` và ghi vào `sources.txt`.
*   Biên dịch rồi chạy entry point `core.FXGameLoop`.

---

## V. ĐIỀU KHIỂN & PHÍM TẮT TRONG GAME

### 1. Menu khởi tạo
*   **Settings menu**: Chọn `Map Size` theo preset 16:9, sau đó chọn `Default Mode` hoặc `Advanced Mode`.
*   **Map Size presets**: `Compact 1600x900`, `Balanced 1920x1080`, `Default 2400x1350`, `Large 3200x1800`, `Huge 3840x2160`.
*   **Default Mode**: Chạy mô phỏng bằng số lượng entity mặc định trong `SpawnConfig`, nhưng vẫn dùng kích thước map người dùng đã chọn.
*   **Advanced Mode**: Mở lớp menu thứ hai để chỉnh số lượng từng entity bằng slider.
*   **Back** trong Advanced Mode: Quay lại Settings menu để đổi kích thước map hoặc mode.

### 2. Điều khiển trong mô phỏng
*   `D`: Bật/Tắt hiển thị thông tin gỡ lỗi Overlay (tên thực thể, trạng thái hiện tại, và vòng tròn tầm nhìn động).
*   `R`: Quay trở lại Menu chính để chọn lại map/mode/entity.
*   `↑ ↓ ← →`: Di chuyển camera theo các hướng trên bản đồ.
*   **Chuột phải + kéo**: Kéo camera tự do.
*   **Cuộn touchpad/chuột thường**: Pan camera theo hướng cuộn.
*   **Ctrl + cuộn chuột**: Zoom vào/ra tại vị trí con trỏ.
*   **Pinch zoom**: Zoom native trên touchpad nếu thiết bị hỗ trợ.
*   **Chuột trái vào entity**: Chọn animal, plant, rock, bush hoặc corpse để hiển thị info panel. Lake và terrain zone không được select/delete.
*   **Chuột trái ra vùng trống**: Bỏ chọn entity hiện tại.
*   **Delete Entity**: Khi đã chọn một entity hợp lệ, bấm nút `Delete Entity` trong info panel để xóa entity đó khỏi mô phỏng.
*   **Toolbar (Top Center)**: Click chọn loại thực thể trên thanh công cụ, sau đó click chuột trái vào bản đồ để spawn thực thể đó. Click lại vào tool đang chọn để hủy chọn.
*   **Spawn tools hiện có**: `Rabbit`, `Deer`, `Wolf`, `Elephant`, `Tiger`, `Hunter`, `Grass`, `Tree`, `Rock`, `Bush`.
*   **Speed buttons**: Chọn `1x`, `2x`, hoặc `4x` trên toolbar để đổi tốc độ mô phỏng khi game đang chạy.
*   `1`, `2`, `4`: Phím tắt đổi tốc độ mô phỏng tương ứng `1x`, `2x`, `4x`.
