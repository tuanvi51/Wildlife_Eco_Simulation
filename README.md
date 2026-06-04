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
*   **Hỗ trợ đi săn chung**: Khi một cá thể cùng loài phát hiện và rượt đuổi một con mồi lớn (Voi), nó sẽ cộng thêm **`+2000`** điểm ưu tiên mục tiêu và chia sẻ tầm nhìn cho các đồng loại gần đó. Toàn bộ bầy thú ăn thịt có thể cùng chuyển sang trạng thái `CHASING` để bao vây con mồi.
*   **Hạ ngưỡng đi săn**: Thú ăn thịt đi theo đàn sẽ tự tin đi săn và rượt đuổi con mồi lớn ngay khi độ đói đạt mức cảnh báo **`70%`** (thay vì bắt buộc đói tới 90% hoặc 85% như khi đi đơn độc).

### 2. Terrain theo loài và chiến thuật trú rừng
*   **Forest là lợi thế của herbivore**: Thỏ được tăng tốc mạnh trong forest, các herbivore khác cũng được lợi nhẹ. Predator và hunter bị giảm tốc do cây/bụi rậm cản trở.
*   **Grassland là lợi thế của predator**: Ở đồng cỏ, predator và hunter di chuyển hiệu quả hơn, còn thỏ không còn lợi thế như trong forest.
*   **Herbivore chủ động chạy vào rừng**: Khi bị predator đuổi, herbivore trên cạn sẽ tìm forest phù hợp gần đó và chạy về vùng có lợi thế nếu có. Nếu không có forest gần, chúng quay lại hành vi flee thông thường.
*   **Water không dùng speed rule riêng**: Cá là loài duy nhất di chuyển hợp lệ trong hồ, còn động vật trên cạn đã bị chặn khỏi nước, nên terrain effect chỉ tập trung vào khác biệt giữa đồng cỏ và forest.

### 3. Bộ nhớ nguồn nước
*   **Ghi nhớ nơi từng uống nước**: Khi vào trạng thái uống hoặc đang uống, động vật lưu lại điểm bờ hồ gần nhất bằng `knownWaterPosition`.
*   **Tìm lại nguồn nước cũ**: Khi khát lần sau mà không thấy hồ trong tầm nhìn, động vật sẽ đi về nguồn nước đã ghi nhớ thay vì đi lang thang ngẫu nhiên.
*   **Tự dọn memory lỗi**: Nếu điểm nước đã nhớ bị blocked hoặc không còn hợp lệ, memory sẽ được xóa để tránh kẹt hành vi.

### 4. Tránh né đồng loại phân cấp (Hierarchy Yielding)
Để tránh tình trạng các thực thể chồng lấn hoặc đẩy nhau hỗn loạn khi di chuyển, thuật toán local separation được phân cấp:
*   Độ ưu tiên nhường đường: Voi/Thú không sợ hãi (Độ ưu tiên 2) > Thú ăn thịt (Độ ưu tiên 1) > Động vật ăn cỏ nhỏ (Độ ưu tiên 0).
*   Thực thể có độ ưu tiên thấp hơn (yếu hơn) sẽ chịu lực đẩy tránh né rất mạnh (`3.5x`) để chủ động dạt ra nhường đường cho thực thể mạnh hơn. Thực thể mạnh hơn hầu như phớt lờ lực đẩy từ con yếu.
*   Nếu cùng cấp độ ưu tiên, thực thể có kích thước cơ thể nhỏ hơn sẽ chủ động tránh né thực thể lớn hơn.

### 5. Sát thương phản hồi đôi bên (Retaliatory Damage)
*   Sát thương gây ra khi chiến đấu không còn là một chiều. Sát thương lên mục tiêu và sát thương phản hồi ngược lại kẻ tấn công được tính toán dựa trên tỷ lệ sức mạnh bầy đàn của đôi bên.
*   Bên có tổng sức mạnh vượt trội hơn sẽ gây nhiều sát thương hơn và nhận ít sát thương phản hồi hơn. Điều này giúp Voi có khả năng giẫm chết Sói đơn lẻ khi bị tấn công, nhưng sẽ bị khuất phục nếu bị cả bầy Sói/Hổ hợp sức bao vây.

### 6. Tầm nhìn co giãn động (Dynamic Vision Scaling)
*   Tầm nhìn cơ bản của tất cả các loài động vật được thu hẹp về mức **`2/3`** để tối ưu hóa hiệu năng tính toán Grid của mô phỏng.
*   Khi động vật đói hoặc khát tăng dần, tầm nhìn của chúng sẽ tự động giãn rộng ra (tối đa **`1.45` lần** tầm nhìn cơ bản) để hỗ trợ quét tìm kiếm thức ăn/nguồn nước ở cự ly xa hơn. Vòng tròn tầm nhìn nét đứt màu vàng xung quanh con vật sẽ tự động co giãn trực quan trên màn hình.

### 7. Ràng buộc môi trường, map procedural và cân bằng cá
*   **Địa hình nước**: Cá (`Fish`) và Tảo (`Algae`) bị bắt buộc chỉ được sinh tồn và di chuyển trong phạm vi hồ nước (`Lake`). Động vật trên cạn bình thường không thể đi xuống nước.
*   **Bụi rậm cản đường chọn lọc**: Bụi rậm (`Bush`) là chướng ngại vật thông minh. Nó cản đường di chuyển của các loài lớn (Voi, Hổ, Nai, Sói, Thợ săn) nhưng cho phép các loài nhỏ (Thỏ, Cá) chạy xuyên qua để trốn thoát hoặc di chuyển dễ dàng.
*   **Xóa bỏ bùn (Mud)**: Địa hình bùn (`MUD`) trước đây đã được loại bỏ hoàn toàn khỏi hệ thống để đơn giản hóa bản đồ địa hình, đá (`Rock`) được phân bổ tự nhiên trên đất liền.
*   **Map nhỏ và tùy chỉnh được**: Map mặc định được giảm xuống `2400x1600`; người dùng có thể chỉnh chiều rộng/cao bằng slider ở menu.
*   **Terrain không còn sát nhau quá mức**: Lake/forest dùng thuật toán placement có khoảng hở và radius an toàn để hạn chế tràn khỏi map.
*   **Giảm bùng nổ cá**: Cá có số lượng spawn mặc định thấp hơn, slider bị giới hạn thấp hơn, và chu kỳ sinh sản được kéo dài mạnh để giảm nguy cơ lag.

### 8. Toolbar Spawn Entity (Chế độ sáng tạo)
*   **Thanh công cụ linh hoạt**: Khi mô phỏng đang chạy, một thanh công cụ (Toolbar) xuất hiện ở phía trên cùng màn hình, cho phép người dùng chọn nhanh các loại thực thể.
*   **Can thiệp thời gian thực**: Người dùng có thể chọn các loài động vật (`Rabbit`, `Wolf`, `Tiger`, `Elephant`...), thực vật (`Grass`, `Tree`) hoặc vật cản (`Rock`, `Bush`) và click trực tiếp vào bản đồ để "thả" chúng vào hệ sinh thái ngay lập tức.
*   **Quản lý ID thủ công**: Các thực thể được tạo ra từ Toolbar sẽ có tiền tố ID là `manual-`, giúp phân biệt với các thực thể được sinh ra tự động từ hệ thống spawner ban đầu hoặc qua sinh sản tự nhiên.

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

*   **Bước 1: Quét danh sách file nguồn Java**:
    ```powershell
    Get-ChildItem -Path .\src -Recurse -Filter *.java | ForEach-Object { $_.FullName } | Set-Content sources.txt
    ```

*   **Bước 2: Biên dịch dự án**:
    ```powershell
    javac --% --module-path D:/Apps/javafx-sdk-21/lib --add-modules javafx.controls,javafx.fxml,javafx.graphics -d bin @sources.txt
    ```

*   **Bước 3: Khởi chạy mô phỏng**:
    ```powershell
    java --enable-native-access=javafx.graphics --module-path "D:/Apps/javafx-sdk-21/lib" --add-modules javafx.controls,javafx.fxml,javafx.graphics -cp bin core.FXGameLoop
    ```

---

## V. ĐIỀU KHIỂN & PHÍM TẮT TRONG GAME

### 1. Menu khởi tạo
*   **Settings menu**: Chọn `Map Width`, `Map Height`, sau đó chọn `Default Mode` hoặc `Advanced Mode`.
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
*   **Chuột trái vào Động vật**: Chọn con vật đó để hiển thị panel sinh học (Health, Hunger, Thirst, Energy, Strength, State).
*   **Chuột trái ra vùng trống**: Bỏ chọn động vật hiện tại.
*   **Toolbar (Top Center)**: Click chọn biểu tượng thực thể trên thanh công cụ, sau đó click chuột trái vào bản đồ để spawn thực thể đó. Click lại vào biểu tượng trên toolbar để hủy chọn tool.
