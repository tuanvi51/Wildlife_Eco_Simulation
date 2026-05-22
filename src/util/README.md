# Util Package 🛠️📝

Package `util` cung cấp các công cụ và tiện ích hỗ trợ phụ trợ cho dự án, tiêu biểu là hệ thống ghi nhận sự kiện và nhật ký hoạt động của thế giới mô phỏng.

## 📂 Thành phần package

```text
util/
  └── GameLogger.java       # Hệ thống ghi log tập trung cấu hình theo thời gian thực
```

---

## 🔍 Chi tiết lớp GameLogger.java

Lớp [`GameLogger.java`](file:///D:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/util/GameLogger.java) được xây dựng dựa trên nền tảng `java.util.logging` mặc định của Java để theo dõi hành vi ẩn của các thực thể và dòng chảy sự kiện trong thế giới ảo.

### ⚙️ Điều khiển bằng Cấu hình (Config-driven Logging)
Các thông tin log được kiểm soát trực tiếp bởi các cờ boolean tương ứng trong [`GameConfig.java`](file:///D:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/config/GameConfig.java). Điều này giúp nhà phát triển dễ dàng bật/tắt các luồng log khi cần debug sâu một tính năng cụ thể mà không làm tràn ngập màn hình bảng điều khiển (Console output):

*   **Log trạng thái AI (`GameConfig.DEBUG_AI`)**:
    *   `logStateTransition`: In log khi động vật thay đổi trạng thái AI (Ví dụ: `[AI] rabbit-1: WanderState → SearchFoodState`).
    *   `logDeath`: Ghi lại sự kiện động vật tắt thở kèm lý do tử vong (Ví dụ: `[DEATH] wolf-0 died: Starvation`).
*   **Log chấm điểm độ hữu dụng (`GameConfig.DEBUG_UTILITY`)**:
    *   `logUtilityScore`: Ghi nhận điểm số của từng hành động của thú trong bộ não UtilityAI.
    *   `logActionSelected`: Ghi nhận hành động tối ưu được chọn.
*   **Log dẫn hướng lực vật lý (`GameConfig.DEBUG_STEERING`)**:
    *   `logSteeringForce` & `logMovement`: In tọa độ vector lực bẻ lái và vector vận tốc của động vật sau mỗi frame xử lý vật lý.
*   **Log tương tác (`GameConfig.DEBUG_INTERACTIONS`)**:
    *   `logEating` & `logDrinking`: Báo cáo chi tiết lượng tài nguyên được con thú tiêu thụ thành công từ cỏ, xác thú hay hồ nước.
    *   `logAttack`: In thông tin chiến đấu khi thú ăn thịt cắn thú ăn cỏ kèm lượng sát thương gây ra.
*   **Log đồ họa hiển thị (`GameConfig.DEBUG_RENDERING`)**:
    *   `logRenderingIssue`: Cảnh báo các sự cố mất đồng bộ đồ họa hoặc lỗi vẽ thực thể.

### 💻 Ví dụ đầu ra của GameLogger trong Console:
```text
May 22, 2026 5:43:57 PM util.GameLogger logStateTransition
INFO: [AI] wolf-0: WanderState → SearchFoodState
May 22, 2026 5:43:59 PM util.GameLogger logStateTransition
INFO: [AI] wolf-0: SearchFoodState → ChaseState
May 22, 2026 5:44:00 PM util.GameLogger logAttack
INFO: [ATTACK] wolf-0 attacks rabbit-3 for 18.00 damage
May 22, 2026 5:44:02 PM util.GameLogger logDeath
WARNING: [DEATH] rabbit-3 died: Attacked by predator
May 22, 2026 5:44:02 PM util.GameLogger logStateTransition
INFO: [AI] wolf-0: ChaseState → EatingState
May 22, 2026 5:44:02 PM util.GameLogger logEating
INFO: [EAT] wolf-0 consumed 10.00 nutrition
```
 Ghi log tập trung giúp tách biệt hoàn toàn phần xử lý in ấn/debug ra khỏi mã nguồn nghiệp vụ chính của Động vật và Môi trường, duy trì tính sạch sẽ (Clean Code) của dự án.
