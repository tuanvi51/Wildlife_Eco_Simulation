# World Package 🌍🗺️

Package `world` quản lý toàn bộ cơ sở dữ liệu của thế giới ảo, đóng vai trò là cầu nối trung gian kết nối thực thể (`entities`), môi trường tĩnh (`environment`) và hệ thống tối ưu hóa không gian (`simulation`).

## 📂 Thành phần package

```text
world/
  └── World.java            # Lớp trung tâm quản lý bản đồ và thực thể thế giới
```

---

## 🏛️ Chức năng cốt lõi của World.java

Lớp [`World.java`](file:///D:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/world/World.java) hoạt động như một Container chứa toàn bộ trạng thái của hệ sinh thái mô phỏng:

### 1. Giải pháp An toàn Đa luồng (Thread-safety)
Trong JavaFX, luồng đồ họa (UI Thread) và luồng mô phỏng logic (Simulation Thread) chạy song song. Khi người dùng click chuột để thêm cỏ hoặc đặt đá khi vòng lặp đang duyệt danh sách thực thể để cập nhật logic sẽ xảy ra lỗi xung đột bộ nhớ `ConcurrentModificationException` gây crash sập game.
Để khắc phục triệt để, lớp `World` sử dụng bộ sưu tập **`CopyOnWriteArrayList`** cho tất cả danh sách thực thể động:

```java
private final List<Animal> animals;
private final List<Plant> plants;
private final List<DeadAnimal> corpses;

public World(int width, int height) {
    // Khởi tạo Thread-safe lists
    this.animals = new CopyOnWriteArrayList<>();
    this.plants = new CopyOnWriteArrayList<>();
    this.corpses = new CopyOnWriteArrayList<>();
    // ...
}
```
*Giải pháp này đảm bảo việc ghi dữ liệu mới (click chuột thêm cỏ) không làm gián đoạn tiến trình đọc dữ liệu của luồng cập nhật AI.*

---

### 2. Vòng đời Thực thể & Thu gom Rác (Garbage Collection)
Trong mỗi chu kỳ `update(double deltaTime)`, lớp `World` thực hiện quy trình dọn dẹp và quản lý vòng đời thực thể:
1.  **Cập nhật trạng thái**: Duyệt qua toàn bộ danh sách Động vật, Thực vật, và Xác chết để cập nhật logic nội tại của chúng.
2.  **Sinh xác động vật chết**: Quét danh sách động vật sống. Nếu phát hiện con thú nào đã tắt thở (`!animal.isAlive()`), hệ thống sẽ sinh ra một xác động vật phân hủy sinh học (`DeadAnimal`) ngay tại tọa độ của nó.
3.  **Dọn dẹp thực thể**: Tiến hành xóa bỏ các thực thể đã chết khỏi bộ nhớ thông qua phương thức `removeIf`:
    *   Động vật ăn thịt săn bắt và giết chết thú ăn cỏ $\rightarrow$ Thú ăn cỏ bị xóa khỏi `animals`.
    *   Cỏ bị ăn cạn dinh dưỡng $\rightarrow$ Cỏ bị xóa khỏi `plants`.
    *   Xác chết bị sói ăn hết sạch hoặc phân hủy hoàn toàn $\rightarrow$ Xác chết bị xóa khỏi `corpses`.
4.  **Cập nhật bảng băm không gian**: Kích hoạt `spatialGrid.update(animals)` để đồng bộ hóa vị trí mới của động vật vào các ô lưới tương ứng.

---

### 3. Hệ thống Cảm biến Thực thể (Sensor & Radar Helpers)
Lớp `World` cung cấp các API tìm kiếm tài nguyên và hiểm họa tối ưu bao quanh một vị trí bằng cách kết hợp với `SpatialHashGrid`:
*   `findNearestPrey(Vector2 pos)`: Tìm thú ăn cỏ sống gần nhất (cho sói săn mồi).
*   `findNearestPredator(Vector2 pos)`: Tìm sói gần nhất trong tầm nhìn (cho thỏ, nai chạy trốn).
*   `findNearestCorpse(Vector2 pos)`: Tìm xác động vật phân hủy gần nhất (cho thú ăn thịt ăn khi đói).
*   `findNearestPlant(Vector2 pos)`: Tìm cụm thực vật gần nhất (cho thú ăn cỏ).
*   `findNearestLake(Vector2 pos)`: Tìm hồ nước gần nhất (cho thú giải tỏa cơn khát).
*   `getTerrainModifierAt(Vector2 pos)`: Xác định xem tọa độ con thú có nằm trong đầm lầy hay rừng rậm hay không để trả về hệ số làm chậm chuyển động.
