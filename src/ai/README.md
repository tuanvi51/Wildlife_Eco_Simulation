# AI Package 🧠🦁🐰

Package `ai` chứa toàn bộ trí tuệ nhân tạo (AI) quyết định hành vi và mô phỏng chuyển động sinh học mượt mà của động vật hoang dã.

Hệ thống AI được xây dựng dựa trên sự phối hợp chặt chẽ của 3 mô hình lớn:
1.  **Steering Behaviors** (Hành vi dẫn hướng vật lý - Craig Reynolds).
2.  **Utility-Based AI** (Trí tuệ nhân tạo dựa trên độ hữu dụng để chọn mục tiêu khẩn thiết).
3.  **Finite State Machine (FSM)** (Máy trạng thái hữu hạn để thực thi hành vi từng bước).

---

## 📂 Cấu trúc thư mục

```text
ai/
  ├── behavior/             # Logic dẫn hướng và chấm điểm độ hữu dụng
  │     ├── SteeringBehaviors.java
  │     ├── SteeringOutput.java
  │     └── UtilityAI.java
  │
  ├── state/                # Các trạng thái cụ thể của máy trạng thái (FSM)
  │     ├── State.java
  │     ├── StateTransitionValidator.java
  │     ├── WanderState.java
  │     ├── SearchFoodState.java
  │     ├── SearchWaterState.java
  │     ├── EatingState.java
  │     ├── DrinkingState.java
  │     ├── ChaseState.java
  │     ├── AttackState.java
  │     ├── FleeState.java
  │     ├── RestState.java
  │     └── DeadState.java
  │
  └── strategy/             # Các chiến thuật sinh tồn quy định theo từng loài
        ├── SurvivalStrategy.java
        ├── BaseStrategy.java
        ├── HunterStrategy.java
        ├── ScaredStrategy.java
        ├── PassiveStrategy.java
        └── AmbushStrategy.java
```

---

## 🏛️ Ba trụ cột chính của Hệ thống AI

### Trụ cột 1: Steering Behaviors (Dẫn hướng chuyển động)
Tất cả lực chuyển động của thú không phải là việc nhảy cóc tọa độ hay di chuyển đường thẳng thô cứng, mà sử dụng cơ chế cộng lực dẫn hướng vật lý tại [`SteeringBehaviors.java`](file:///D:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/ai/behavior/SteeringBehaviors.java):
*   **Seek & Arrive**: Tiến tới mục tiêu và giảm tốc độ mượt mà khi đứng sát đích (tránh bị giật lắc qua lại).
*   **Flee & Evade**: Chạy trốn ngược hướng hiểm họa và chạy trốn đón đầu đường đi tương lai của kẻ săn mồi.
*   **Pursuit**: Đuổi bắt đón đầu con mồi dựa trên vận tốc hiện tại của nó.
*   **Obstacle Avoidance (Radar tránh vật cản)**: Bắn ra 3 tia quét (thẳng, trái 30 độ, phải 30 độ) làm radar. Nếu tia chạm vào đá (`Rock`) hoặc hồ nước sâu (`Lake`), hệ thống sẽ tạo một lực đẩy vuông góc kéo con thú tránh xa chướng ngại vật trước khi va chạm xảy ra.
*   **Separation / Alignment / Cohesion**: Hệ thống hành vi bầy đàn (Flocking) giúp động vật đi cùng loài duy trì khoảng cách an toàn, định hướng góc di chuyển chung và bám tụ lại với tâm của bầy.

---

### Trụ cột 2: Utility-Based AI (Chấm điểm độ hữu dụng)
Quyết định xem một con thú sẽ làm gì tiếp theo được tính toán động tại [`UtilityAI.java`](file:///D:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/ai/behavior/UtilityAI.java). 
Mỗi frame, hệ thống chấm điểm cho từng hành vi khả thi dựa vào chỉ số sinh học hiện tại của con thú:
*   **Sleep Score**: Phụ thuộc vào tỉ lệ cạn kiệt của chỉ số năng lượng `energy` hoặc thể lực `stamina`. Nếu năng lượng về 0, điểm số giấc ngủ đạt mức tối đa ($1000.0$).
*   **Drink Score**: Tỷ lệ thuận với độ khát `thirst` và chỉ được kích hoạt khi độ khát vượt ngưỡng cảnh báo (`GameConfig.THIRST_ALERT_LEVEL = 0.7`). Điểm số sẽ tăng cực đại nếu thú đang đứng gần mép nước.
*   **Eat Score**: Tương tự như nước uống, phụ thuộc vào độ đói `hunger` và khoảng cách đến thực vật (đối với thú ăn cỏ) hoặc xác động vật (đối với thú ăn thịt).
*   **Flee Score**: Luôn có độ ưu tiên cao nhất ($5000.0$) nếu thú ăn cỏ phát hiện thú săn mồi lọt vào tầm phát hiện hiểm họa.

#### Bộ não chống dao động (Hysteresis & Action Locking)
Để tránh tình trạng thú bị dao động hành vi liên tục (ví dụ: vừa đi được 1 bước tìm nước lại đổi ý đi tìm thức ăn vì điểm số ngang ngửa nhau), lớp `BaseStrategy` áp dụng cờ khóa chuỗi hành động `lockedChain`. Khi thú đã quyết định đi tìm thức ăn (`FOOD_CHAIN`), hệ thống sẽ cộng điểm thưởng lớn (`lockBonus = 2000.0`) để ép thú hoàn thành chuỗi hành động (tìm thức ăn $\rightarrow$ đi tới $\rightarrow$ ăn no tới 95%) trước khi cho phép bộ não đánh giá lại các nhu cầu khác.

---

### Trụ cột 3: Finite State Machine (FSM)
Sau khi `UtilityAI` chọn ra hành động có điểm số cao nhất, máy trạng thái sẽ chuyển đổi trạng thái của thú tương ứng thông qua [`State.java`](file:///D:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/ai/state/State.java).

Mỗi trạng thái chứa 3 phương thức vòng đời:
```java
public interface State {
    void enter(Animal animal);                         // Kích hoạt một lần khi chuyển vào trạng thái
    void execute(Animal animal, World world, dt);      // Chạy liên tục mỗi frame
    void exit(Animal animal);                          // Dọn dẹp một lần trước khi thoát trạng thái
}
```

#### Quy trình Chuyển đổi trạng thái mẫu (Chuỗi Thức ăn):
```mermaid
stateDiagram-v2
    WanderState --> SearchFoodState : Đói (Hunger > 70%)
    SearchFoodState --> ChaseState : Phát hiện thức ăn (trong tầm nhìn)
    ChaseState --> AttackState : Tiến sát mục tiêu (trong tầm cắn)
    AttackState --> EatingState : Mục tiêu chết/Có sẵn thức ăn ăn được
    EatingState --> WanderState : Ăn no (Đói < 5%)
```

#### Bộ kiểm soát chuyển đổi trạng thái (`StateTransitionValidator`)
Nhằm tránh tình trạng chuyển đổi sang các trạng thái không hợp lệ hoặc ngắt quãng các chuỗi hành động quan trọng, [`StateTransitionValidator.java`](file:///D:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/ai/state/StateTransitionValidator.java) sẽ kiểm tra:
*   Ngăn không cho chuyển đổi nếu thú đang trong trạng thái chí tử `DeadState`.
*   Tránh việc cắt ngang trạng thái chạy trốn (`FleeState`) hoặc ăn uống bằng các hành động lang thang vô nghĩa (`WanderState`).
