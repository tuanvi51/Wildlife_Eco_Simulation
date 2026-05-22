# Core Package 🎮

Package `core` chứa điểm khởi đầu của ứng dụng và lớp điều phối vòng lặp trò chơi (`FXGameLoop.java`). 

Nhiệm vụ chính của package này là thiết lập môi trường JavaFX, khởi tạo dữ liệu thế giới mô phỏng ban đầu, lắng nghe tương tác chuột/bàn phím từ người dùng và duy trì nhịp hoạt động thời gian thực của ứng dụng.

## 📂 Thành phần package

```text
core/
  └── FXGameLoop.java       # Lớp chính khởi chạy ứng dụng kế thừa javafx.application.Application
```

---

## ⚙️ Cơ chế hoạt động của FXGameLoop

### 1. Vòng lặp AnimationTimer (Variable DeltaTime)
JavaFX cung cấp lớp `AnimationTimer` chạy một luồng xử lý đồng bộ với tốc độ làm tươi màn hình của hệ điều hành (thường là 60Hz). Mỗi khung hình, phương thức `handle(long now)` được kích hoạt:

```java
AnimationTimer timer = new AnimationTimer() {
    private long lastFrameTime = 0;

    @Override
    public void handle(long now) {
        if (lastFrameTime == 0) {
            lastFrameTime = now;
            return;
        }
        // Tính khoảng thời gian trôi qua giữa 2 khung hình (giây)
        double deltaTime = (now - lastFrameTime) / 1_000_000_000.0;
        lastFrameTime = now;

        // Giới hạn để tránh nhảy vọt delta time khi treo máy
        if (deltaTime > 0.05) deltaTime = 0.05;

        // Cập nhật mô phỏng
        simulationEngine.update(deltaTime);
        // Hiển thị thế giới
        renderer.renderWorld(world, viewScale);
    }
};
```

---

### 2. Khởi tạo Thế giới Ban đầu (`setupWorldData`)
Khi ứng dụng khởi chạy, thế giới mô phỏng được tạo với cấu hình mặc định (kích thước $1000 \times 700$):
*   **Hồ nước**: Một hồ nước uốn lượn tự nhiên (`Lake`) được tạo ở tọa độ trung tâm thông qua `OrganicShapeFactory.createBlob()`. Đồng thời, một vùng địa hình nước (`TerrainType.WATER`) được phủ lên hồ để làm chậm thú di chuyển qua.
*   **Các vùng địa hình khác**:
    *   Vùng rừng cây (`TerrainType.FOREST`): Làm giảm tốc độ động vật còn 85%.
    *   Vùng bùn lầy (`TerrainType.MUD`): Làm giảm tốc độ động vật còn 55%.
*   **Thực thể ban đầu**:
    *   40 cụm cỏ (`Grass`) rải rác.
    *   5 cây ăn quả (`FruitTree`).
    *   8 tảng đá (`Rock`).
    *   Động vật ăn cỏ: 6 Thỏ (`Rabbit`), 4 Nai (`Deer`), 2 Voi (`Elephant`).
    *   Động vật săn mồi: 2 Sói (`Wolf`).

---

### 3. Tương tác Người dùng (Input Handling)
Lớp [`FXGameLoop`](file:///D:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/core/FXGameLoop.java) cung cấp các phím điều khiển tương tác trực tiếp lên hệ sinh thái đang chạy:

*   **Bàn phím**:
    *   Phím **`[Z]`**: Phóng to tỷ lệ hiển thị màn hình lên $1.2\times$ để nhìn cận cảnh, hoặc thu nhỏ về $0.85\times$ để có góc nhìn bao quát.
    *   Phím **`[D]`**: Bật/Tắt hiển thị thông tin trạng thái Debug của động vật (như `[WANDERING]`, `[DRINKING]`, v.v.) và thanh HUD phía trên góc trái.
*   **Chuột**:
    *   **Chuột trái**: Trồng thêm một bụi cỏ (`Grass`) mới ngay tại tọa độ click chuột giúp hỗ trợ lượng thức ăn cho thú ăn cỏ.
    *   **Chuột phải**: Đặt thêm một tảng đá (`Rock`) cản lối di chuyển của động vật tại tọa độ click chuột.
