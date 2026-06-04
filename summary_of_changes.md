# Tổng hợp chi tiết tất cả các nội dung đã chỉnh sửa (Thêm mới & Xóa bỏ) 🛠️🐾💻

Dưới đây là bảng tổng hợp chi tiết phân loại rõ ràng những gì **ĐÃ THÊM MỚI / THAY THẾ** và những gì **ĐÃ XÓA BỎ / KHẮC PHỤC** từ đầu đến giờ trong dự án giả lập hệ sinh thái.

---

## 1. Cơ chế Săn mồi theo bầy đàn (Pack Hunting)

*   ➕ **ĐÃ THÊM MỚI / THAY THẾ**:
    *   **Thêm mới hàm tính sức mạnh bầy đàn (`Animal.java`)**: Tạo phương thức `getPackCombatStrength(World world)` để cộng dồn sức mạnh của tất cả đồng loại cùng loài trong bán kính mở rộng `1.5 * visionRange`.
    *   **Thêm cơ chế cộng điểm ưu tiên săn chung (`World.java`)**: Cộng thêm **`+2000.0`** điểm ưu tiên vào điểm chọn mục tiêu của các con đồng loại gần đó khi có một cá thể cùng loài đang rượt đuổi/tấn công con mồi đó.
    *   **Thêm chia sẻ tầm nhìn (`World.java`)**: Cho phép thú ăn thịt nhắm mục tiêu vào con mồi ngoài tầm nhìn của nó nếu có đồng loại đang rượt đuổi/tấn công con mồi đó ở gần.
    *   **Thay thế kiểm tra sức mạnh**: Chuyển đổi toàn bộ các hàm so sánh lực lượng trong `UtilityAI.java`, `HunterStrategy.java`, `AmbushStrategy.java`, `ChaseState.java` và `AttackState.java` sang sử dụng `getPackCombatStrength(world)`.
*   ➖ **ĐÃ XÓA BỎ / KHẮC PHỤC**:
    *   **Xóa bỏ kiểm tra sức mạnh cá thể đơn lẻ**: Loại bỏ việc sử dụng `getCombatStrength()` (chỉ tính sức mạnh cá nhân con vật) khi quyết định đi săn hoặc bỏ chạy. Sói/Hổ đi lẻ không dám tấn công voi, nhưng đi theo bầy sẽ không còn bỏ chạy mà cùng hợp sức tấn công.

---

## 2. Loại bỏ Địa hình Bùn (Mud Terrain Removal)

*   ➕ **ĐÃ THÊM MỚI / THAY THẾ**:
    *   **Thay thế cơ chế spawn đá (`WorldSpawner.java`)**: Đá (`Rock`) trước đây spawn trong vùng bùn nay được spawn ngẫu nhiên trên mặt đất khô ráo thông qua `getValidLandPosition()`.
*   ➖ **ĐÃ XÓA BỎ / KHẮC PHỤC**:
    *   **Xóa bỏ loại địa hình MUD (`TerrainType.java`)**: Loại bỏ hoàn toàn hằng số `MUD` khỏi enum `TerrainType`.
    *   **Xóa bỏ sinh vùng bùn (`WorldSpawner.java`)**: Loại bỏ logic sinh vùng bùn `TerrainType.MUD` trên bản đồ.
    *   **Xóa bỏ vẽ bùn (`FXRenderer.java`)**: Loại bỏ logic vẽ vùng địa hình bùn trong giao diện JavaFX.

---

## 3. Điều chỉnh Tầm nhìn Động vật (Vision Range Modifications)

*   ➕ **Thành phần vision động (`Animal.java`)**:
    *   **Thêm tầm nhìn động theo nhu cầu**: Cập nhật hàm `updateDynamicVisionAndReproduction()` để mở rộng tầm nhìn của động vật lên tối đa **`1.45` lần** tầm nhìn gốc khi chúng đói và khát (tỉ lệ thuận với mức độ đói khát).
*   ➖ **Cắt giảm tầm nhìn cơ bản (`AnimalSpecies.java`)**:
    *   **Xóa bỏ và giảm tầm nhìn cơ bản của tất cả các loài xuống còn 2/3**:
        *   Sói (Wolf): Giảm từ 130 xuống **87**.
        *   Thỏ (Rabbit): Giảm từ 65 xuống **43**.
        *   Nai (Deer): Giảm từ 100 xuống **67**.
        *   Voi (Elephant): Giảm từ 115 xuống **77**.
        *   Hổ (Tiger): Giảm từ 115 xuống **77**.
        *   Thợ săn (Hunter): Giảm từ 130 xuống **87**.
        *   Cá (Fish): Giảm từ 35 xuống **23**.

---

## 4. Sửa lỗi động vật đi lang thang (Wandering) bị kẹt

*   ➕ **ĐÃ THÊM MỚI / THAY THẾ**:
    *   **Thêm logic gỡ kẹt vào đi lang thang (`Animal.java`)**: Tích hợp kiểm tra `unstuckTimer` và bẻ lái theo hướng gỡ kẹt `unstuckDirection` trong phương thức `wanderWithSpeedScale()`.
    *   **Thêm giảm tốc khi gỡ kẹt**: Giảm tốc độ di chuyển đi lang thang xuống `0.75` lần và hướng điểm virtualTarget chệch theo hướng gỡ kẹt khi phát hiện bị kẹt trong lúc đi lang thang.
*   ➖ **ĐÃ XÓA BỎ / KHẮC PHỤC**:
    *   **Xóa bỏ hành vi đứng im vô lý**: Loại bỏ hoàn toàn tình trạng động vật đi lang thang đâm đầu vào bờ hồ, cây cối, đá, biên bản đồ rồi đứng im thụ động cho đến khi đói/khát chạm 70% mới chịu bẻ lái. Bây giờ chúng tự động bẻ lái thoát ra ngay lập tức dưới 1 giây.

---

## 5. Cân bằng sức mạnh Động vật ăn cỏ (Herbivores)

*   ➕ **ĐÃ THÊM MỚI / THAY THẾ**:
    *   **Thêm sức mạnh mới cho Nai**: Đặt sức mạnh của Nai (`DEER`) là **`20`** (dưới ngưỡng 24).
*   ➖ **ĐÃ XÓA BỎ / KHẮC PHỤC**:
    *   **Xóa bỏ sức mạnh cũ của Nai**: Loại bỏ giá trị sức mạnh cũ là **`40`** trong file cấu hình `AnimalSpecies.java`. Giúp giảm lượng sát thương phản hồi của Nai lên thú ăn thịt khi bị săn đuổi.

---

## 6. Cải tiến tìm kiếm và rượt đuổi con mồi lớn (Voi) khi đi theo bầy

*   ➕ **ĐÃ THÊM MỚI / THAY THẾ**:
    *   **Thêm logic bầy đàn vào quét mục tiêu (`World.java`)**: Cho phép thú ăn thịt quét và phát hiện ra fearless prey (Voi) khi đói đạt **`70%`** (`GameConfig.HUNGER_ALERT_LEVEL`) nếu có bầy đàn ở gần.
    *   **Thêm hạ ngưỡng chase động (`UtilityAI.java`, `AmbushStrategy.java`, `HunterStrategy.java`, `SearchFoodState.java`)**: Kích hoạt rượt đuổi nhanh (`ChaseState`) ngay từ mức đói **`70%`** (thay vì 85%) khi phát hiện có đồng bọn đi cùng.
    *   **Thay thế thuật toán tìm mồi của Hổ (`AmbushStrategy.java`)**: Chuyển sang dùng `findBestVisiblePreyFor` thông minh thay vì `findNearestVisiblePrey` thô sơ.
*   ➖ **ĐÃ XÓA BỎ / KHẮC PHỤC**:
    *   **Xóa bỏ rào cản đói 90%**: Loại bỏ điều kiện bắt buộc thú săn mồi phải đói đến **`90%`** mới được phép nhắm vào voi khi có đồng bọn hỗ trợ.
    *   **Xóa bỏ rào cản chase 85%**: Loại bỏ điều kiện bắt buộc thú săn mồi phải đói đến **`85%`** mới được phép rượt đuổi nhanh khi đi theo bầy.
    *   **Xóa bỏ tình trạng phớt lờ Voi**: Khắc phục triệt để việc bầy hổ đứng đầy xung quanh voi nhưng coi voi như không khí và chỉ đi lang thang kiếm ăn.

---

## 7. Sửa lỗi chập chờn trạng thái (Jittering) giữa Tìm thức ăn và Tìm nước

*   ➕ **ĐÃ THÊM MỚI / THAY THẾ**:
    *   **Thay thế kiểm tra khẩn cấp sinh tồn (`Animal.java`)**: Trong phương thức `isSurvivalEmergency()`, thay đổi việc dùng biến thành viên trực tiếp sang gọi các getter `getHunger()` và `getThirst()` (để đồng bộ hoàn toàn với chỉ số gia đình/bầy đàn).
*   ➖ **ĐÃ XÓA BỎ / KHẮC PHỤC**:
    *   **Xóa bỏ sự không nhất quán giữa AI và Strategy**: Loại bỏ việc `BaseStrategy`/`UtilityAI` sử dụng chỉ số gia đình để đánh giá nhu cầu, trong khi `isSurvivalEmergency()` lại sử dụng chỉ số cá thể.
    *   **Xóa bỏ lỗi reset lockedChain liên tục**: Khắc phục tình trạng con vật hết năng lượng bị reset `lockedChain` liên tục từng frame dẫn đến việc nhảy trạng thái chập chờn từng frame giữa `SEARCHING_FOOD` và `SEARCHING_WATER`.
