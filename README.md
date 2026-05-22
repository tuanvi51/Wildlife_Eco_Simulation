# Wildlife Eco Simulation (Optimized) 🌿🦁🐰

Dự án **Wildlife Eco Simulation** là một ứng dụng mô phỏng hệ sinh thái hoang dã thời gian thực được xây dựng bằng ngôn ngữ **Java** và thư viện đồ họa **JavaFX**. Mục tiêu cốt lõi của dự án là thể hiện việc áp dụng các nguyên lý lập trình hướng đối tượng (OOP) nâng cao và các mẫu thiết kế (Design Patterns) để giải quyết bài toán mô phỏng chuyển động, vật lý, va chạm, và trí tuệ nhân tạo (AI) của động vật hoang dã.

---

## 📸 Tổng quan Hệ sinh thái Mô phỏng
- **Động vật Ăn cỏ (Herbivores)**: Thỏ (`Rabbit`), Nai (`Deer`), Voi (`Elephant`). Chúng di chuyển tìm cỏ (`Grass`), uống nước từ hồ, nghỉ ngơi khi kiệt sức và chạy trốn thú săn mồi.
- **Động vật Ăn thịt (Carnivores)**: Sói (`Wolf`). Chúng săn lùng thú ăn cỏ khi đói và ăn xác động vật chết (`DeadAnimal`).
- **Thực vật (Plants)**: Cỏ (`Grass`) và Cây ăn quả (`FruitTree`). Cỏ có khả năng tự tái tạo sau khi bị ăn mất.
- **Môi trường & Chướng ngại vật**: Hồ nước (`Lake`) dạng hình học tự do (Organic shapes) để uống nước, Đá (`Rock`) cản chuyển động, và các vùng địa hình đặc biệt như Rừng (`Forest`) hoặc Bùn lầy (`Mud`) làm chậm tốc độ di chuyển của động vật.

---

## 🏛️ Kiến trúc Hệ thống & OOP Design Patterns

Dự án được cấu trúc theo mô hình phân lớp rõ ràng nhằm giảm thiểu sự phụ thuộc lẫn nhau giữa phần xử lý logic mô phỏng (Simulation Logic) và phần hiển thị đồ họa (Rendering Logic):

```mermaid
graph TD
    A[FXGameLoop] -->|Kích hoạt vòng lặp thời gian| B[SimulationEngine]
    A -->|Vẽ thế giới| C[FXRenderer]
    B -->|Cập nhật logic từng bước thời gian cố định| D[World]
    D -->|Quản lý & truy vấn| E[SpatialHashGrid]
    D -->|Cập nhật trạng thái| F[Entities & Animals]
    F -->|Đưa ra quyết định AI| G[UtilityAI & Strategy]
```

### 1. State Pattern (Mẫu trạng thái)
- Quản lý trạng thái hành vi của động vật (`ai.state.State`). Động vật có thể chuyển đổi mượt mà giữa các trạng thái khác nhau:
  - `WanderState` (Đi dạo)
  - `SearchFoodState` / `EatingState` (Tìm thức ăn / Đang ăn)
  - `SearchWaterState` / `DrinkingState` (Tìm nước / Đang uống)
  - `RestState` (Nghỉ ngơi/Ngủ để hồi phục năng lượng)
  - `ChaseState` / `AttackState` (Đuổi bắt / Tấn công mục tiêu - Thú ăn thịt)
  - `FleeState` (Chạy trốn kẻ săn mồi - Thú ăn cỏ)
  - `DeadState` (Chết khi cạn kiệt máu)

### 2. Strategy Pattern (Mẫu chiến thuật)
- Định nghĩa chiến thuật sinh tồn cho từng loài động vật thông qua `ai.strategy.SurvivalStrategy`.
  - `HunterStrategy`: Chiến thuật của thú ăn thịt (chủ động tìm kiếm và săn mồi).
  - `ScaredStrategy` / `PassiveStrategy`: Chiến thuật của thú ăn cỏ (ưu tiên trốn chạy nguy hiểm và tìm thức ăn thực vật).

### 3. Utility-Based AI (Trí tuệ nhân tạo dựa trên độ hữu dụng)
- Thay vì sử dụng FSM tĩnh cứng nhắc dễ dẫn đến xung đột hành vi, dự án áp dụng hệ thống chấm điểm độ hữu dụng (`ai.behavior.UtilityAI`). 
- Dựa trên các chỉ số động (đói, khát, mệt mỏi) và khoảng cách thực tế đến các tài nguyên gần nhất, hệ thống tự động tính toán điểm số tối ưu để chọn ra hành vi khẩn thiết nhất tại mỗi thời điểm.

### 4. Bảng Băm Không Gian (Spatial Hash Grid)
- Để tránh việc kiểm tra va chạm / tìm kiếm thực thể lân cận có độ phức tạp $O(N^2)$ (mỗi động vật duyệt qua tất cả thực thể khác), dự án sử dụng `simulation.SpatialHashGrid`.
- Bản đồ được chia thành các lưới ô vuông có kích thước cố định. Các thực thể chỉ cần kiểm tra va chạm hoặc tìm kiếm xung quanh trong các ô lưới lân cận, giảm độ phức tạp xuống xấp xỉ $O(N)$.

### 5. Vòng Lặp Vật Lý Cố Định (Fixed Timestep Game Loop)
- Bộ máy mô phỏng dùng vòng lặp bước thời gian cố định `TIME_STEP = 1/60s` tại `simulation.SimulationEngine`.
- Điều này đảm bảo AI và chuyển động vật lý hoạt động nhất quán, chính xác và không phụ thuộc vào tốc độ khung hình (FPS) hiển thị của JavaFX.

---

## 📂 Cấu trúc Thư mục Mã nguồn

Dưới đây là sơ đồ thư mục của dự án và các tài liệu hướng dẫn tương ứng:

- [`/README.md`](file:///D:/OOP/Prj/OOP_Wildlife_Eco_Simulation/README.md) - Tài liệu tổng quan dự án (file này).
- 📁 **`src/`**
  - 📁 [`core/`](file:///D:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/core/README.md): Quản lý vòng lặp mô phỏng (`FXGameLoop.java`).
  - 📁 [`config/`](file:///D:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/config/README.md): Định nghĩa các hằng số cấu hình hệ thống và chỉ số loài vật.
  - 📁 [`entities/`](file:///D:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/entities/README.md): Cây kế thừa thực thể (`Entity`, `Animal`, `Herbivore`, `Carnivore`, `Plant`).
  - 📁 [`environment/`](file:///D:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/environment/README.md): Địa hình thế giới (`Lake`, `Rock`, `TerrainZone`).
  - 📁 [`geometry/`](file:///D:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/geometry/README.md): Thư viện toán hình học đa giác 2D liên tục (`Vector2`, `PolygonShape`, `Bounds`).
  - 📁 [`ai/`](file:///D:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/ai/README.md): Hệ thống ra quyết định AI (Steering Behaviors, States, Strategies).
  - 📁 [`simulation/`](file:///D:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/simulation/README.md): Động cơ mô phỏng, Bảng băm không gian và Hệ thống tương tác.
  - 📁 [`world/`](file:///D:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/world/README.md): Quản lý dữ liệu thế giới ảo.
  - 📁 [`view/`](file:///D:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/view/README.md): Đồ họa hiển thị JavaFX (`FXRenderer.java`).
  - 📁 [`util/`](file:///D:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/util/README.md): Tiện ích mở rộng (Ghi log hệ thống `GameLogger`).

---

## 🚀 Hướng dẫn Build và Chạy Chương trình

### Yêu cầu hệ thống
- **Java JDK 17** trở lên.
- **JavaFX SDK** tương thích (nếu JDK không tích hợp sẵn JavaFX).
- Một IDE hỗ trợ Java như IntelliJ IDEA, Eclipse, hoặc VS Code.

### Biên dịch và chạy bằng Dòng lệnh (CLI)
Nếu bạn có cấu hình biến môi trường JavaFX, bạn có thể biên dịch và khởi chạy từ thư mục gốc của dự án:

```powershell
# Biên dịch tất cả mã nguồn Java
javac --module-path $PATH_TO_FX --add-modules javafx.controls,javafx.fxml -d bin src/**/*.java

# Chạy ứng dụng mô phỏng
java --module-path $PATH_TO_FX --add-modules javafx.controls,javafx.fxml -cp bin core.FXGameLoop
```

### ⌨️ Điều khiển trong quá trình mô phỏng
- **Phím `[Z]`**: Phóng to / Thu nhỏ camera mô phỏng.
- **Phím `[D]`**: Bật / Tắt hiển thị Debug thông tin trạng thái động vật.
- **Chuột trái (`Primary Click`)**: Tạo thêm **Cỏ** (`Grass`) tại tọa độ con trỏ chuột.
- **Chuột phải (`Secondary Click`)**: Đặt thêm **Đá** (`Rock`) cản đường di chuyển.
