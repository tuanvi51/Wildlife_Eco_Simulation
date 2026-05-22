# Simulation Package ⚙️⚡

Package `simulation` chịu trách nhiệm vận hành toàn bộ logic động của hệ sinh thái: cập nhật thời gian vật lý, quản lý tương tác ăn uống giữa các loài và tối ưu hóa hiệu năng truy vấn không gian.

## 📂 Thành phần package

```text
simulation/
  ├── SimulationEngine.java     # Bộ máy cập nhật mô phỏng chính sử dụng Fixed Timestep
  ├── InteractionSystem.java    # Xử lý các tương tác ăn, uống trực tiếp giữa các thực thể
  └── SpatialHashGrid.java      # Bảng băm không gian tối ưu hóa truy vấn lân cận từ O(N^2) về O(N)
```

---

## 🏛️ Chi tiết các Thành phần Hệ thống

### 1. SimulationEngine.java (Động cơ Mô phỏng)
Lớp [`SimulationEngine`](file:///D:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/simulation/SimulationEngine.java) là trái tim vận hành dòng thời gian của mô phỏng:
*   **Fixed Timestep (Bước thời gian cố định)**: Quy định bước cập nhật logic cố định `TIME_STEP = 1.0 / 60.0` giây (60 Hz). Dù tốc độ khung hình đồ họa (Render FPS) có trồi sụt từ 30 FPS lên 120 FPS, logic AI và chuyển động vật lý của thú vẫn di chuyển ổn định và deterministic (nhất quán).
*   **Chống trễ lũy tiến (Anti-Spiral of Death)**: Giới hạn Delta time tối đa thông qua `GameConfig.MAX_DELTATIME = 0.25`. Nếu trò chơi bị lag nặng đột ngột, công thức tích lũy thời gian sẽ tự động loại bỏ thời gian trễ dư thừa thay vì cố gắng bắt kịp (catch up) bằng cách lặp hàng trăm lần gây sập game.

---

### 2. InteractionSystem.java (Hệ thống Tương tác)
Lớp [`InteractionSystem`](file:///D:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/simulation/InteractionSystem.java) xử lý tương tác trực tiếp khi động vật đi vào trạng thái hành động ăn/uống:
*   **Hành vi Uống nước**: Khi thú ở trạng thái `AnimalState.DRINKING`, hệ thống truy vấn hồ nước gần nhất trong `World`. Nếu thú nằm trong tầm uống, hệ thống sẽ rút bớt dung tích nước của hồ và cấp nước hồi phục chỉ số `thirst` cho thú.
*   **Hành vi Ăn cỏ (Thú ăn cỏ)**: Khi thú ăn cỏ ở trạng thái `AnimalState.EATING`, hệ thống tìm cỏ gần nhất. Nếu khoảng cách đủ gần, thú ăn cỏ sẽ rút bớt độ tăng trưởng `growth` của cỏ và hồi phục chỉ số `hunger`.
*   **Hành vi Ăn xác (Thú ăn thịt)**: Khi sói ở trạng thái `AnimalState.EATING`, hệ thống tìm xác động vật chết (`DeadAnimal`) gần nhất để ăn thịt, đồng thời được hồi phục một phần chỉ số năng lượng `energy` tương ứng.

---

### 3. SpatialHashGrid.java (Bảng băm Không gian)
Khi số lượng thực thể tăng lên (ví dụ $N = 100$ động vật + $N = 500$ cụm cỏ), việc duyệt vòng lặp lồng nhau $O(N^2)$ để tìm kiếm thực thể lân cận hoặc kiểm tra va chạm sẽ làm sụt giảm FPS nghiêm trọng. Lớp [`SpatialHashGrid`](file:///D:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/simulation/SpatialHashGrid.java) giải quyết triệt để bài toán này:
*   **Ý tưởng hoạt động**: Chia bản đồ $1200 \times 800$ thành một lưới các ô kích thước $100 \times 100$. Mỗi thực thể được băm (hashing) dựa vào tọa độ $X, Y$ để đưa vào ô lưới tương ứng:
    $$\text{CellX} = \lfloor X / \text{cellSize} \rfloor, \quad \text{CellY} = \lfloor Y / \text{cellSize} \rfloor$$
    Khóa của ô lưới được mã hóa bit hiệu quả: `((long) x << 32) | (y & 0xffffffffL)`.
*   **Cập nhật gia tăng (Incremental Update)**: Tránh dọn sạch và nạp lại bảng lưới mỗi khung hình. Hệ thống lưu lại ô lưới cũ của thực thể và chỉ di chuyển thực thể sang ô lưới mới khi và chỉ khi nó thực sự di chuyển vượt qua ranh giới ô hiện tại.
*   **Truy vấn nhanh theo Bán kính (`queryRadius`)**:
    Khi thú săn mồi tìm kiếm con mồi xung quanh bán kính $R$, nó chỉ cần tính toán phạm vi các ô lưới bao quanh hình tròn bán kính $R$ và duyệt qua các thực thể trong các ô đó thay vì quét toàn bộ bản đồ.
