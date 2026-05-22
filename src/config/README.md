# Config Package ⚙️

Package `config` chứa toàn bộ các lớp cấu hình tập trung và định nghĩa thông số sinh học của các loài động vật trong hệ sinh thái mô phỏng.

Mục tiêu thiết kế của package này là áp dụng nguyên lý **Single Source of Truth** (Một nguồn sự thật duy nhất), loại bỏ hoàn toàn các hằng số ma thuật (magic numbers) rải rác trong code và ngăn ngừa hiện tượng quá tải tham số constructor (Constructor Parameter Explosion).

## 📂 Thành phần package

```text
config/
  ├── GameConfig.java       # Các tham số mô phỏng vật lý, AI và cấu hình đồ họa
  └── AnimalSpecies.java    # Khai báo chỉ số sinh học tĩnh của từng loài động vật
```

---

## 🛠️ Chi tiết các Lớp cấu hình

### 1. GameConfig.java
Lớp [`GameConfig.java`](file:///D:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/config/GameConfig.java) chứa cấu hình chung của toàn bộ ứng dụng. 

Các tham số chính bao gồm:
*   **World Settings**:
    *   `WORLD_WIDTH` = 1200, `WORLD_HEIGHT` = 800: Kích thước vùng mô phỏng.
    *   `SPATIAL_GRID_CELL_SIZE` = 100: Kích thước mỗi ô trong Bảng băm không gian.
*   **Physics & Timesteps**:
    *   `TIME_STEP` = `1.0 / 60.0` (60 FPS): Khoảng thời gian vật lý cố định.
    *   `MAX_DELTATIME` = 0.25: Giới hạn Delta time tối đa để tránh hiện tượng trễ lũy tiến (Lag cascading / Spiral of Death).
*   **Behavior Thresholds**:
    *   `HUNGER_ALERT_LEVEL` = 0.7: Ngưỡng báo động đói (70% thanh đói đầy).
    *   `THIRST_ALERT_LEVEL` = 0.7: Ngưỡng báo động khát (70% thanh khát đầy).
    *   `ENERGY_SLEEP_THRESHOLD` = 0.3: Đi ngủ khi năng lượng giảm dưới 30%.
    *   `ENERGY_WAKE_THRESHOLD` = 0.95: Tự động thức giấc khi năng lượng đạt trên 95%.
*   **Movement Modifiers**:
    *   `CHASE_SPEED_MULTIPLIER` = 1.8: Nhân tốc độ khi đuổi bắt mục tiêu.
    *   `WANDER_SPEED_MULTIPLIER` = 0.6: Hệ số tốc độ khi đi dạo.
    *   `TERRAIN_WATER_SLOWDOWN` = 0.6: Động vật đi qua vùng nước chỉ còn 60% tốc độ gốc.
*   **Resource Decay Rates** (Tốc độ tiêu hao mỗi giây):
    *   `HUNGER_DECAY_RATE` = 0.25: Tiêu thụ hết thức ăn trong khoảng 400 giây (nếu max=100).
    *   `THIRST_DECAY_RATE` = 0.25: Tiêu thụ hết nước uống.
    *   `ENERGY_DECAY_RATE` = 0.15: Tiêu thụ năng lượng.
*   **Debug Toggles**:
    *   `DEBUG_AI`, `DEBUG_UTILITY`, `DEBUG_STEERING`, `DEBUG_INTERACTIONS`: Bật tắt hiển thị/ghi log chi tiết của hệ thống AI tương ứng.

---

### 2. AnimalSpecies.java
Lớp [`AnimalSpecies.java`](file:///D:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/config/AnimalSpecies.java) đóng vai trò là một lớp định nghĩa cấu hình loài. Thay vì truyền hàng chục tham số khi khởi tạo động vật mới:

```java
// Thiết kế tồi (Parameter Explosion)
Wolf wolf = new Wolf("wolf-1", pos, 15, 120, 100, 100, 100, 4.0, 300, 1.5, 20);
```

Chúng ta sử dụng cấu hình loài tập trung được định nghĩa tĩnh trong `AnimalSpecies`:

```java
// Thiết kế sạch và dễ quản lý hơn
public class Wolf extends Carnivore {
    public Wolf(String id, Vector2 position) {
        super(id, "Wolf", position, AnimalSpecies.WOLF);
    }
}
```

#### Các thông số được định nghĩa cho mỗi loài:
*   `size`: Kích thước cơ thể để tính va chạm và hiển thị.
*   `maxHealth`: Lượng máu tối đa.
*   `maxHunger` / `maxThirst` / `maxEnergy`: Giới hạn chứa nhu cầu sinh học.
*   `speed`: Tốc độ di chuyển cơ bản (pixel/giây).
*   `visionRange`: Khoảng cách phát hiện kẻ địch, con mồi, thức ăn, hoặc nước.
*   `attackRange` / `attackSpeed` / `damage`: Các thông số chiến đấu.

#### Các loài được hỗ trợ:
*   `AnimalSpecies.WOLF`: Thú săn mồi di chuyển nhanh, sát thương cao, tầm nhìn rộng.
*   `AnimalSpecies.RABBIT`: Kích thước nhỏ bé, máu thấp, di chuyển khá nhanh, sát thương rất nhỏ.
*   `AnimalSpecies.DEER`: Loài ăn cỏ cỡ trung, lượng máu và tốc độ trung bình khá.
*   `AnimalSpecies.ELEPHANT`: Thực thể khổng lồ, lượng máu cực lớn, di chuyển chậm, có tính năng dũng cảm (fearless - không sợ sói).
