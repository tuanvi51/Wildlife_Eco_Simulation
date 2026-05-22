# Entities Package 🐺🌿🐘

Package `entities` là xương sống dữ liệu của thế giới mô phỏng. Nó chứa cây kế thừa phân cấp thực thể và các interface định nghĩa khả năng tương tác của động vật, thực vật, và các nguồn tài nguyên phân hủy sinh học.

## 📂 Sơ đồ Kế thừa Thực thể (Inheritance Hierarchy)

Mô hình kế thừa được thiết kế chặt chẽ theo nguyên lý Hướng đối tượng (OOP):

```text
Entity (Abstract)
  ├── Plant (Abstract - implements Eatable)
  │     ├── Grass (Cỏ)
  │     └── FruitTree (Cây ăn quả)
  │
  ├── DeadAnimal (Xác thú chết - implements Eatable)
  │
  └── Animal (Abstract)
        ├── Herbivore (Thú ăn cỏ - Abstract)
        │     ├── Rabbit (Thỏ)
        │     ├── Deer (Nai)
        │     └── Elephant (Voi - Fearless)
        │
        └── Carnivore (Thú ăn thịt - Abstract)
              └── Wolf (Sói)
```

---

## 🛠️ Chi tiết các Lớp và Interface

### 1. Entity.java (Lớp cha trừu tượng)
Lớp trừu tượng [`Entity`](file:///D:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/entities/Entity.java) định nghĩa các thuộc tính và hành vi cơ bản nhất của bất kỳ vật thể động/tĩnh nào có vị trí trong không gian thế giới:
*   **Thuộc tính chính**: `id`, `name`, `position` (tọa độ `Vector2`), `velocity` (vận tốc `Vector2`), `size`, `health`, `maxHealth`, `alive`.
*   **Hành vi cốt lõi**:
    *   `move(double deltaTime)`: Di chuyển thực thể dựa trên vận tốc hiện tại.
    *   `takeDamage(double amount)`: Nhận sát thương, nếu lượng máu giảm về 0 sẽ tự gọi hàm `die()`.
    *   `abstract void update(double deltaTime, World world)`: Phương thức bắt buộc mọi thực thể con phải triển khai để cập nhật logic riêng mỗi khung hình.

---

### 2. Interface Eatable.java
Interface [`Eatable`](file:///D:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/entities/interfaces/Eatable.java) định nghĩa hợp đồng tương tác ăn uống cho các thực thể đóng vai trò là tài nguyên tiêu thụ được:
```java
public interface Eatable {
    boolean hasResource();             // Kiểm tra xem còn tài nguyên để tiêu thụ không
    double consume(double amount);     // Thu hoạch một lượng dinh dưỡng
}
```
*   `Plant` và `DeadAnimal` đều triển khai interface này, cho phép động vật ăn cỏ và động vật ăn thịt sử dụng chung cơ chế tương tác ăn uống trong `InteractionSystem`.

---

### 3. Plant & các loại Thực vật
Lớp trừu tượng [`Plant`](file:///D:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/entities/plants/Plant.java) mô tả thực vật có khả năng tăng trưởng:
*   Có chỉ số `growth` (độ tăng trưởng hiện tại) và `maxGrowth`.
*   Khi bị động vật ăn cỏ tiêu thụ, `growth` giảm đi tương ứng.
*   **Khả năng tự tái sinh**: Trong hàm `update()`, thực vật tự tăng dần chỉ số `growth` theo thời gian nếu chưa đạt mức tối đa.
*   **Thành phần con**:
    *   `Grass`: Nguồn thức ăn phổ biến của thỏ và nai.
    *   `FruitTree`: Cây ăn quả có kích thước lớn, chứa lượng dinh dưỡng lớn hơn.

---

### 4. Animal & Phân loại Động vật
Lớp trừu tượng [`Animal`](file:///D:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/entities/animals/Animal.java) đại diện cho các loài động vật hoang dã di động có trí khôn AI:
*   **Nhu cầu sinh học**: `hunger` (đói), `thirst` (khát), `energy` (năng lượng), và `stamina` (thể lực). Các chỉ số đói khát liên tục tăng theo thời gian, năng lượng liên tục giảm. Nếu đói khát vượt quá 95%, thú sẽ bị mất máu dần.
*   **Hệ thống di chuyển Steering Forces**:
    *   `seek(target)`: Tạo lực hướng về phía mục tiêu.
    *   `obstacleAvoidance(world)`: Tự động tránh đụng độ với đá (`Rock`) hoặc hồ nước cản trở đường đi.
*   **Trí tuệ nhân tạo (AI)**:
    *   Giữ tham chiếu tới `SurvivalStrategy` và `State` hiện tại của máy trạng thái (FSM).
    *   Hàm `update()` sẽ tiêu thụ tài nguyên nhu cầu sinh học, chạy chiến thuật và thực thi trạng thái AI tương thích.
*   **Các loài con**:
    *   `Herbivore`: Có khả năng ăn thực vật (`Plant`).
    *   `Carnivore`: Có khả năng phát hiện thú ăn cỏ gần đó, truy đuổi và tấn công mục tiêu. Khi giết chết con mồi, thú ăn cỏ sẽ biến mất và thế giới sinh ra một `DeadAnimal` tại vị trí đó để sói ăn dần.
    *   `Elephant`: Động vật ăn cỏ cỡ lớn, máu trâu, và có đặc tính `isFearless = true`. Do đó, voi không sợ sói và sói cũng sẽ tránh xa không tấn công voi.
