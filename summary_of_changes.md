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

## 11. Các bản vá lỗi AI hành vi và chống lặp trạng thái (AI Behavior Fixes & Hysteresis)

Để nâng cấp độ ổn định của hệ sinh thái hoang dã, chúng ta đã sửa đổi các lỗi logic và bổ sung các cơ chế chống dao động hành vi sau:

*   **Sửa lỗi hồi đói giả tạo của con non (Family group stats synchronization fix)**:
    *   Sửa lỗi hàm `synchronizeFamilyStatsFrom()` trong `Animal.java` ghi đè chỉ số thể chất của con non thành chỉ số của con đầu đàn, gây chết đói giả lập.
    *   Hiện tại, con non chỉ đồng bộ hoạt cảnh hoạt họa (`state`), còn đói khát được chia sẻ thực tế qua `FamilyGroup.shareFood()` khi con đầu đàn tìm được thức ăn.
*   **Chống chập chờn Chạy trốn và Kiếm ăn/uống (Flee hysteresis 1.25x)**:
    *   Tích hợp hệ số trễ hysteresis `1.25x` cho khoảng cách trốn thoát an toàn ở cả `FleeState` và bộ chấm điểm của `UtilityAI.java`.
    *   Động vật chạy trốn sẽ chỉ dừng chạy khi đã bỏ xa kẻ săn mồi hoàn toàn, ngăn chặn lặp trạng thái chạy - đứng liên tục mỗi frame.
*   **Chống dao động Đói - Khát (Utility AI Behavior Lock)**:
    *   Khi thú đi tìm cỏ hoặc đi tìm nước, bộ não sẽ gán khóa trạng thái `FOOD_CHAIN` hoặc `WATER_CHAIN`, cộng thêm **`+2000`** điểm thưởng khóa hành vi.
    *   Hành vi chỉ dừng lại khi nhu cầu được giải quyết xong dưới `5%` hoặc nhu cầu còn lại chạm ngưỡng nguy kịch `90%`, tránh tình trạng đứng im quay đầu đổi hướng liên tục do điểm số tương đương nhau.
*   **Ưu tiên xác chết có sẵn (Carcass eating priority)**:
    *   Thú săn đang rượt đuổi mồi sống (`ChaseState`) nếu đi ngang qua xác chết ăn được trong phạm vi gần (dưới 50% tầm nhìn hoặc trong tầm ăn) sẽ hủy đuổi mồi sống để quay lại ăn xác chết nhằm tối ưu hóa thể lực.
*   **Bộ đếm mất dấu mồi mềm (Chase soft lost target timer 1.5s)**:
    *   Khi con mồi chạy khuất tầm nhìn nhẹ, thú săn trong `ChaseState` sẽ duy trì đuổi theo hướng cũ trong **`1.5 giây`** thay vì dừng lại ngay lập tức, ngăn ngừa lặp trạng thái đuổi - mất dấu liên tục.
*   **Tránh kẹt ngủ khi đó đói khẩn cấp (RestState minimum stamina wake threshold 30%)**:
    *   Động vật ngủ lả do cạn năng lượng/thể lực khi bị đói khẩn cấp chạm ngưỡng nguy kịch (`>= 90%`) sẽ chỉ thức dậy đi kiếm ăn khi thể lực tích lũy tối thiểu đạt **`30%`** (mất khoảng 0.6 giây mô phỏng), đảm bảo nó có đủ sức di chuyển mà không bị Utility AI bắt đi ngủ lại ngay lập tức.
*   **Phân biệt giữa Ngủ Sinh Học và Ngủ do Kiệt Sức (Biological Sleep vs Exhaustion Nap)**:
    *   *Giấc ngủ sinh học (Biological Sleep)*: Diễn ra vào pha ngủ sinh học của từng loài (ví dụ: ban đêm với thỏ, ban ngày với sói). Tốc độ hồi phục đặt ở mức chậm/vừa phải (`12.0`/giây) để giấc ngủ diễn ra tự nhiên (kéo dài khoảng 4-8 giây). Động vật sẽ ngủ xuyên đêm (hoặc xuyên ngày) và không tự ý thức dậy giữa đêm kể cả khi đầy năng lượng, trừ khi bị tấn công hoặc đói khát khẩn cấp.
    *   *Giấc ngủ phục hồi khi kiệt sức (Exhaustion Nap)*: Diễn ra ngoài giờ ngủ sinh học khi động vật bị kiệt sức (năng lượng hoặc thể lực về 0 do đi săn/chạy trốn). Tốc độ hồi phục được đẩy lên mức rất nhanh (`45.0`/giây) giúp động vật nhanh chóng hồi sức (khoảng 1.5 - 2 giây) rồi thức dậy tiếp tục đi kiếm ăn/săn bắn, tránh nằm ngủ quá lâu làm mất cơ hội sinh tồn.
*   **Bừng tỉnh tự vệ trong trạng thái cam kết / ghép đôi (Threat Abortion Fix)**:
    *   *Lỗi cũ:* Khi sói hay động vật ăn thịt ở chế độ ghép đôi (`MATE_SEARCHING`) hoặc các trạng thái cam kết (`ChaseState`, `AttackState`, `EatingState`, `DrinkingState`, `RestState`), chúng bỏ qua bộ não chiến thuật. Đồng thời hàm `detectsPredator()` trả về `false` đối với mọi loài ăn thịt, khiến sói bị cắn chết từ sau lưng mà vẫn cắm đầu ghép đôi hay cắn xé mồi.
    *   *Giải pháp:* Thêm hàm `getActiveThreat(world)` vào `Animal.java` để phát hiện mọi mối đe dọa (bị cắn trực tiếp, bị con khác săn đuổi, kẻ săn mồi mạnh hơn đi vào tầm nguy hiểm). Tích hợp hàm này để động vật trong mọi trạng thái lập tức hủy hành vi hiện tại để chuyển sang trốn chạy/tự vệ (loại trừ trường hợp con mồi cắn trả nhẹ khi đang cắn xé nó).

---

## 12. Tinh chỉnh logic máy trạng thái nâng cao & An toàn gia đình (Advanced State Machine & Family Safety Fixes)

Để giải quyết triệt để các lỗi logic chập chờn và hành vi phản xạ sinh tồn yếu của một số loài, các thay đổi sau đã được áp dụng:

*   **Tách biệt trạng thái ngủ và tránh lặp chớp nháy (Nap flickering loop fix)**:
    *   *Bổ sung:* Lưu cờ `biologicalSleep` ngay khi vào `RestState`.
    *   *Ngủ sinh học*: Chỉ thức giấc khi hết đêm/ngày (hết pha ngủ) và thể lực đạt `>= 50.0`.
    *   *Ngủ trưa (Nap)*: Chỉ thức dậy khi sạc đầy cả hai chỉ số (`energy >= 95%` và `stamina >= 95%`), không bị bật dậy nửa chừng khi stamina chạm 50.0 dẫn đến lặp thức/ngủ liên tục mỗi frame.
*   **Ghép đôi bừng tỉnh tức thời (Mate Search Threat Bypass)**:
    *   Động vật đang trong trạng thái ghép đôi (`MATE_SEARCHING`) khi bị đe dọa hoặc tấn công sẽ chuyển thẳng sang `FleeState(threat)` thay vì chuyển trung gian qua `WanderState`, giúp phản ứng né tránh mối nguy lập tức.
*   **Cơ chế tự vệ của thành viên đàn (Family Followers Safety)**:
    *   *Tự vệ độc lập:* Followers (con non/thành viên bầy) đang theo leader nếu phát hiện mối đe dọa áp sát sẽ tự động kích hoạt trạng thái chạy trốn `FleeState` thay vì đi theo leader một cách thụ động như trước.
    *   *Chạy trốn đồng tốc:* Khi thủ lĩnh đang hoảng loạn chạy trốn (`FLEEING`), followers di chuyển đuổi theo leader ở tốc độ tối đa (`FLEE_SPEED_MULTIPLIER` * normal speed) để giữ vững liên kết bầy đàn và thoát khỏi vùng nguy hiểm cùng nhau.
*   **Hiện tượng phớt lờ thợ săn khi quá đói trong Chiến thuật Aggressive (AggressiveStrategy Behavior)**:
    *   *Mô tả:* Khi chuyển sang chiến thuật liều lĩnh do đói (`AggressiveStrategy`), động vật ăn cỏ chỉ kiểm tra thú ăn thịt `Carnivore` mà bỏ qua Thợ săn (`Hunter`). Điều này khiến chúng phớt lờ và không chạy trốn khỏi thợ săn (đây là đặc trưng được giữ nguyên theo thiết kế hiện tại).


---

## 13. Khắc phục lỗi AI con non (Follower) và lỗi gián đoạn giấc ngủ sinh học

Chúng ta đã áp dụng các bản vá lỗi hành vi và chu kỳ sinh học để giải quyết triệt để 2 lỗi logic sau:

*   **Hành vi tự vệ và nghỉ ngơi của động vật con/thành viên đàn (Follower Self-Defense & Rest Recovery)**:
    *   *Lỗi cũ:* Khi động vật con/thành viên đàn (`follower`) bị kẻ săn mồi tấn công trực tiếp hoặc đe dọa, hệ thống kích hoạt `FleeState` nhưng do lệnh `return;` sớm trong `Animal.update()`, phương thức `FleeState.execute()` bị bỏ qua hoàn toàn. Con non chỉ đứng im tại chỗ (vận tốc bằng 0) chịu chết. Hơn nữa, nếu con non chạy trốn dẫn đến kiệt stamina và đi ngủ (`RestState`), `RestState.execute()` cũng bị bỏ qua khiến nó kẹt ngủ vĩnh viễn không thể tỉnh dậy.
    *   *Khắc phục:* Cho phép con non/follower thực thi phương thức `execute()` của `currentState` khi trạng thái là `FleeState` hoặc `RestState`. Điều này giúp con non tự vệ chạy trốn linh hoạt và tự thức giấc sau khi hồi phục năng lượng/thể lực đầy đủ.
*   **Tránh gián đoạn đi săn/tìm nước do giấc ngủ sinh học (Biological Sleep Interruption)**:
    *   *Lỗi cũ:* Khi động vật đang hoạt động tìm kiếm thức ăn (`FOOD_CHAIN`) hoặc nước uống (`WATER_CHAIN`), nếu trời chuyển sang pha ngủ sinh học của loài đó, điểm Utility của giấc ngủ (`sleepScore`) tăng vọt lên `3000.0`. Điểm này áp đảo hoàn toàn điểm tìm kiếm (khoảng 2040.0 tính cả lock bonus). Kết quả là động vật lăn ra ngủ giữa chừng khi chưa kịp ăn uống, và chỉ thức dậy khi chỉ số nhu cầu chạm mức khẩn cấp nguy kịch `>= 90%`.
    *   *Khắc phục:* Trong `UtilityAI.calculateSleepScore`, nếu động vật đang trong chuỗi hành vi hoạt động (`lockedChain` là `"FOOD_CHAIN"`, `"WATER_CHAIN"`, hoặc `"FLEE_CHAIN"`) và chưa kiệt sức (energy > 0 và stamina > 0), điểm giấc ngủ sinh học sẽ bị đặt về `0`. Động vật sẽ tiếp tục hoàn thành đợt đi săn/ăn uống/chạy trốn cho đến khi chỉ số giảm về dưới 5% (nhả khóa) rồi mới đi ngủ.

