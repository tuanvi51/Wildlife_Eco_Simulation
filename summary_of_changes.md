# Tổng hợp các thay đổi hiện tại

Tài liệu này tổng hợp trạng thái mới nhất của dự án sau các chỉnh sửa gần đây, tập trung vào các thay đổi so với bản mô tả cũ trong tài liệu trước đó.

---

## 1. Menu khởi tạo mô phỏng 2 lớp

*   **Settings menu**:
    *   Tách màn hình menu đầu tiên thành lớp cấu hình tổng quát.
    *   Người dùng chọn `Map Width` và `Map Height` bằng dropdown.
    *   Có hai chế độ:
        *   `Default Mode`: dùng số lượng entity hardcode trong `SpawnConfig`.
        *   `Advanced Mode`: chuyển sang lớp cấu hình nâng cao.
*   **Advanced menu**:
    *   Chỉ hiện khi người dùng chọn `Advanced Mode`.
    *   Cho phép chỉnh số lượng từng entity bằng slider: thỏ, nai, sói, voi, hổ, thợ săn, cá, cỏ, cây, đá, bụi, hồ, forest.
    *   Có nút `Back` để quay lại lớp settings.
*   **Tác động code**:
    *   `FXGameLoop.java` chuyển từ menu một lớp sang `createSettingsMenu()` và `createAdvancedMenu()`.
    *   `SpawnConfig.java` có thêm `worldWidth`, `worldHeight`.
    *   `World` được tạo theo kích thước map người dùng chọn thay vì chỉ dùng hằng số cố định.

---

## 2. Cân bằng map và terrain procedural

*   **Map mặc định nhỏ hơn**:
    *   `GameConfig.WORLD_WIDTH` giảm còn `2400`.
    *   `GameConfig.WORLD_HEIGHT` giảm còn `1600`.
*   **Terrain bớt sát nhau**:
    *   `WorldSpawner.java` thêm cơ chế đặt terrain theo footprint.
    *   Lake và forest không còn spawn hoàn toàn độc lập kiểu random dễ sát nhau.
    *   Nếu map quá chật để đạt khoảng hở lý tưởng, thuật toán chọn vị trí có khoảng trống tốt nhất.
*   **Coverage terrain được giảm lại**:
    *   Lake coverage giảm còn khoảng `10%`.
    *   Forest coverage giảm còn khoảng `28%`.
*   **Chống terrain tràn biên**:
    *   Lake/forest dùng placement radius lớn hơn radius render của blob organic.
    *   Shape organic có khoảng an toàn để ít bị văng khỏi rìa map khi người dùng chọn map nhỏ.

---

## 3. Camera và tương tác viewport

*   **Giữ camera pan/zoom**:
    *   Phím mũi tên vẫn pan camera.
    *   Chuột phải kéo vẫn pan camera.
    *   Touchpad scroll thường pan camera.
    *   `Ctrl + scroll` zoom.
    *   Pinch zoom vẫn hoạt động.
*   **Zoom theo vị trí con trỏ**:
    *   `Camera.zoomAt(...)` giúp zoom vào điểm người dùng đang trỏ, không ép zoom vào tâm map.
*   **Map size động**:
    *   Khi map size thay đổi từ menu, camera constraint cập nhật theo kích thước world hiện tại.

---

## 4. Terrain ảnh hưởng tốc độ theo loài

*   **Thêm `TerrainEffectSystem.java`**:
    *   Tách luật terrain thành class riêng trong package `environment`.
    *   Không rải logic `if rabbit/predator` vào từng state hoặc từng animal.
*   **Forest**:
    *   Thỏ nhanh hơn rõ rệt trong forest.
    *   Herbivore khác được lợi nhẹ.
    *   Predator và hunter bị giảm tốc do bụi rậm/cây cối.
*   **Grassland**:
    *   Predator và hunter có lợi thế tốc độ.
    *   Thỏ hơi bất lợi hơn so với khi ở forest.
*   **Water không còn rule tốc độ riêng**:
    *   Cá là loài duy nhất di chuyển hợp lệ trong hồ.
    *   Động vật trên cạn vốn đã bị chặn khỏi nước, nên water speed modifier đã được bỏ khỏi `TerrainEffectSystem`.
*   **Áp dụng vào nhiều kiểu di chuyển**:
    *   Wander.
    *   Move/search chung.
    *   Predator chase.
    *   Herbivore flee.
    *   Herbivore move toward plant.

---

## 5. Herbivore biết chạy vào rừng khi bị săn

*   **Thêm tìm nơi trú rừng**:
    *   `World.findBestForestRefuge(...)` chọn forest phù hợp theo hai yếu tố:
        *   Gần herbivore.
        *   Xa predator.
*   **FleeState được nâng cấp**:
    *   Herbivore trên cạn ưu tiên chạy về forest gần đó nếu đang bị predator đuổi.
    *   Nếu không có forest gần, hoặc đã ở trong forest, nó dùng flee logic cũ.
    *   Fish/aquatic bị loại khỏi cơ chế này.
*   **Ý nghĩa gameplay**:
    *   Forest không chỉ là vùng bonus tốc độ thụ động.
    *   Herbivore chủ động tìm lợi thế terrain khi nguy hiểm.

---

## 6. Bộ nhớ nguồn nước hoạt động đúng

*   **Lỗi cũ**:
    *   `knownWaterPosition` tồn tại trong `Animal`, nhưng `SearchWaterState` không dùng.
    *   `DrinkingState` không lưu lại vị trí hồ sau khi uống.
*   **Sửa mới**:
    *   Khi vào `DrinkingState` hoặc đang uống, animal lưu shore point của lake bằng `rememberWaterPosition(...)`.
    *   Khi tìm nước mà không thấy hồ trong vision, `SearchWaterState` kiểm tra `knownWaterPosition`.
    *   Nếu memory hợp lệ, animal đi tới nguồn nước cũ thay vì wander random.
    *   Nếu memory point bị blocked, memory bị clear để tránh kẹt.

---

## 7. Giảm bùng nổ số lượng cá

*   **Spawn ban đầu**:
    *   `SpawnConfig.fish` giảm từ số lượng cao trước đó xuống `2`.
    *   Slider fish trong Advanced Mode giới hạn tối đa `40` thay vì mức rất cao.
*   **Sinh sản**:
    *   `AnimalSpecies.FISH` breeding cycle tăng lên `360s`.
    *   Breeding window chỉ còn `4s`.
    *   Mỗi lần sinh sản chỉ sinh `1` cá con.
*   **Mục tiêu**:
    *   Cá không có thiên địch tự nhiên ngoài hunter nên cần hạn chế overpopulation.
    *   Giảm nguy cơ lag do số lượng fish tăng quá nhanh.

---

## 8. Toolbar Spawn Entity - Tiện ích sáng tạo trong game

*   **Thanh công cụ Top Center**:
    *   Khi vào simulation, một HBox toolbar xuất hiện phía trên cùng màn hình.
    *   Chứa các nút biểu tượng cho: Rabbit, Deer, Wolf, Elephant, Tiger, Hunter, Grass, Tree, Rock, Bush.
*   **Cơ chế Click-to-Spawn**:
    *   Người dùng click chọn một loại tool trên thanh công cụ (nút sẽ đổi màu sang vàng `GOLD` để báo hiệu đang chọn).
    *   Sau đó click chuột trái vào bất kỳ vị trí nào trên bản đồ để sinh ra thực thể đó tại tọa độ thế giới tương ứng.
    *   Hỗ trợ spawn liên tục nhiều thực thể cùng loại cực nhanh.
*   **Thiết kế kỹ thuật**:
    *   Sử dụng enum `SpawnTool` để quản lý các loại tool.
    *   Logic click chuột trái trong `FXGameLoop.java` ưu tiên xử lý spawn nếu có tool đang chọn, nếu không mới thực hiện chọn (select) động vật.
    *   ID của thực thể spawn thủ công có dạng `manual-[type]-[sequence]`.

---

## 9. Chu kỳ Ngày & Đêm sinh học (Day/Night Cycle)

*   **Quy luật chu kỳ**:
    *   Bản đồ luân chuyển Ngày/Đêm liên tục theo thời gian thực (chu kỳ 90 giây: 60 giây đầu là ban ngày, 30 giây sau là ban đêm).
*   **Ảnh hưởng lên Tầm nhìn (Vision Range)**:
    *   Vào ban đêm, các loài thú ăn ngày (Diurnal - thỏ, nai, voi...) bị **giảm 50% tầm nhìn** do bóng tối.
    *   Các loài thú ăn đêm (Nocturnal - hổ, sói) và thợ săn được giữ nguyên tầm nhìn đầy đủ, tạo lợi thế săn mồi cực lớn vào ban đêm.
*   **Ảnh hưởng lên Giờ giấc ngủ nghỉ (Biological Sleep Phase)**:
    *   Thú ăn ngày sẽ có xu hướng buồn ngủ và ngủ sâu (`RestState`) vào ban đêm.
    *   Thú ăn đêm sẽ có xu hướng đi ngủ vào ban ngày và hoạt động tích cực săn mồi vào ban đêm.
    *   Điểm ưu tiên hoạt động ngủ (`SLEEP`) được cộng thêm `3000` điểm khi động vật nằm trong pha ngủ sinh học của nó.

---

## 10. Các cơ chế nền vẫn được giữ

*   Pack hunting và chia sẻ mục tiêu/tầm nhìn giữa predator cùng loài.
*   Sát thương phản hồi hai chiều dựa trên tương quan sức mạnh.
*   Dynamic vision scaling theo đói/khát.
*   Xóa mud terrain.
*   Lake chặn động vật trên cạn, fish chỉ sống trong lake.
*   Bush chặn chọn lọc theo loại/kích thước thực thể.
*   Dead animal/corpse là nguồn thức ăn cho carnivore.
*   Gỡ kẹt movement và local separation phân cấp.

---
