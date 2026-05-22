# Environment Package 🌲⛰️💧

Package `environment` chứa các định nghĩa liên quan đến môi trường tĩnh, địa hình và chướng ngại vật cản trở chuyển động trong thế giới mô phỏng.

Mục tiêu thiết kế của package này là kết hợp với package `geometry` để tạo ra một thế giới mô phỏng phong phú, hỗ trợ các vùng địa hình không gian liên tục (thay vì ô lưới ô vuông thông thường) và hỗ trợ hành vi giảm tốc độ hoặc chặn hoàn toàn đường đi của động vật.

## 📂 Thành phần package

```text
environment/
  ├── EnvironmentObject.java  # Lớp cha trừu tượng cho tất cả vật thể môi trường
  ├── Lake.java               # Hồ nước uốn lượn chứa nguồn nước uống cho thú
  ├── Rock.java               # Tảng đá đóng vai trò chướng ngại vật chặn di chuyển
  ├── TerrainType.java        # Enum phân loại các dạng địa hình (GRASSLAND, FOREST, MUD, WATER)
  └── TerrainZone.java        # Vùng địa hình đặc biệt làm thay đổi tốc độ của thú
```

---

## 🏛️ Chi tiết các Lớp thành phần

### 1. EnvironmentObject.java (Lớp cha trừu tượng)
Lớp [`EnvironmentObject`](file:///D:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/environment/EnvironmentObject.java) định nghĩa các thuộc tính nền tảng của vật thể tĩnh trong môi trường:
*   `id`: Mã định danh độc nhất.
*   `position`: Điểm neo trung tâm (`Vector2`).
*   `shape`: Hình đa giác bao quanh (`PolygonShape`), dùng để xác định va chạm và hiển thị.
*   `blocksMovement`: Cờ boolean xác định vật thể này có cản chuyển động của động vật hay không.

---

### 2. Lake.java (Hồ nước)
Lớp [`Lake`](file:///D:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/environment/Lake.java) đại diện cho hồ nước uống:
*   Kế thừa `EnvironmentObject` và được thiết lập cờ chặn chuyển động (`blocksMovement = true`). Thú không được phép đi xuyên qua hồ nước sâu, chỉ được di chuyển sát mép hồ để uống nước.
*   **Hành vi cốt lõi**:
    *   `canDrinkFrom(Vector2 animalPos, double range)`: Kiểm tra xem con thú có đứng đủ gần mép hồ (hoặc bất kỳ đỉnh nào của hồ) trong phạm vi cho phép để uống nước hay không.
    *   `drink(double amount)`: Cho phép thú hút nước từ hồ, hồ sẽ giảm dần lượng dung tích chứa (`waterCapacity`).

---

### 3. Rock.java (Tảng đá chướng ngại vật)
Lớp [`Rock`](file:///D:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/environment/Rock.java) đại diện cho các tảng đá lớn cản lối đi:
*   Thiết lập `blocksMovement = true`.
*   Được tích hợp vào hệ thống tránh chướng ngại vật tự động (`obstacleAvoidance`) của động vật, giúp thú tự động bẻ lái tránh đâm đầu vào đá khi di chuyển.

---

### 4. TerrainZone.java (Vùng địa hình)
Lớp [`TerrainZone`](file:///D:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/environment/TerrainZone.java) đại diện cho các thảm địa hình đa dạng:
*   Thiết lập cờ không chặn chuyển động (`blocksMovement = false`). Động vật tự do đi qua các vùng này.
*   Có hệ số điều chỉnh tốc độ `speedModifier` tương ứng với mỗi loại địa hình tại [`TerrainType`](file:///D:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/environment/TerrainType.java):
    *   `FOREST` (Rừng rậm): Hệ số `0.85` (Làm chậm thú còn 85% tốc độ gốc).
    *   `MUD` (Đầm lầy): Hệ số `0.55` (Làm chậm thú còn 55% tốc độ gốc).
    *   `WATER` (Vùng hồ nông/mép nước): Hệ số `0.45` (Làm chậm thú còn 45% tốc độ gốc).
*   Khi động vật di chuyển, lớp `World` sẽ tính toán xem động vật đó có đang nằm trong `TerrainZone` nào hay không để áp dụng hệ số làm chậm tốc độ di chuyển tương ứng trong hàm `wander` hoặc `seek`.
