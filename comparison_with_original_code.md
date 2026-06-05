# So sánh cập nhật mới nhất ở mức code

Tài liệu này thay thế bản so sánh cũ, tập trung vào các thay đổi hiện tại của codebase sau các cập nhật gần đây. Nội dung dưới đây so sánh ý tưởng cũ trong tài liệu trước với trạng thái mới đang có trong mã nguồn.

---

## I. Menu, cấu hình map và spawn

### 1. `FXGameLoop.java`

**Trước đây**: Menu cấu hình là một lớp duy nhất, mọi slider/spinner entity xuất hiện ngay trên màn hình đầu.

**Hiện tại**:

```java
private VBox createSettingsMenu()
private VBox createAdvancedMenu()
```

*   `createSettingsMenu()` hiển thị map width, map height và hai mode.
*   `Default Mode` dùng entity hardcode trong `SpawnConfig`.
*   `Advanced Mode` mới mở màn hình chọn số lượng entity.
*   `createAdvancedMenu()` chỉ chứa entity sliders và nút `Back`.
*   `startSimulation(...)` tạo `World` theo `config.worldWidth`, `config.worldHeight`.

### 2. `SpawnConfig.java`

**Trước đây**: Chỉ chứa số lượng entity.

**Hiện tại**:

```java
public int worldWidth = 2400;
public int worldHeight = 1600;
```
*   Map size trở thành một phần của spawn config.

### 3. `GameConfig.java`

**Trước đây**: Map mặc định lớn hơn.

**Hiện tại**:

```java
public static final int WORLD_WIDTH = 2400;
public static final int WORLD_HEIGHT = 1600;
```

Map mặc định nhỏ hơn, dễ quan sát hơn khi bắt đầu mô phỏng.

### 4. Toolbar Spawn Tool

**Mới bổ sung**: Cho phép người dùng trực tiếp can thiệp vào mô phỏng bằng cách thả thêm thực thể.

```java
private enum SpawnTool { RABBIT, DEER, WOLF, ..., ROCK, BUSH }
private void spawnSelectedEntity(double screenX, double screenY)
private HBox createSpawnToolbar()
```

*   Bổ sung thanh công cụ `spawnToolbar` phía trên màn hình khi bắt đầu mô phỏng.
*   Cập nhật `canvas.setOnMouseClicked` để ưu tiên xử lý spawn khi có tool được chọn.
*   Dùng `manualSpawnSequence` để quản lý định danh thực thể tạo thủ công (tiền tố `manual-`).

---

## II. Camera và render viewport

### 5. `Camera.java`

**Trước đây**: Zoom chủ yếu được set trực tiếp bằng `setZoom(...)`.

**Hiện tại**:

```java
public void zoomAt(double screenX, double screenY, double zoomFactor)
```

*   Zoom theo vị trí con trỏ.
*   Không ép zoom vào tâm map.
*   Camera vẫn cho pan bằng phím, chuột phải kéo và touchpad scroll.

### 6. `FXRenderer.java`

**Hiện tại giữ render nền map liền mạch**:

*   Không dùng nền tối ngoài world làm viền đen hai bên.
*   Debug HUD vẫn hiển thị entity count, corpse count, zoom và world time.

---

## III. Procedural terrain và kích thước map

### 7. `WorldSpawner.java`

**Trước đây**: Lake/forest spawn random độc lập, dễ sát nhau hoặc nhìn quá dày khi map bị thu nhỏ.

**Hiện tại**:

```java
private static final double LAKE_COVERAGE = 0.10;
private static final double FOREST_COVERAGE = 0.28;
private static final double TERRAIN_MIN_GAP = 120.0;
private static final int TERRAIN_PLACEMENT_ATTEMPTS = 80;
```

*   Lake/forest coverage giảm để map thoáng hơn.
*   Terrain placement dùng `TerrainFootprint`.
*   Nếu không tìm được vị trí đạt gap lý tưởng, chọn vị trí có clearance tốt nhất.
*   Lake/forest dùng placement radius lớn hơn render radius để blob organic không dễ tràn khỏi map.

---

## IV. Terrain effect theo loài

### 8. `TerrainEffectSystem.java`

**Trước đây**: Terrain speed modifier là giá trị chung của `TerrainZone`, không phân biệt thỏ, herbivore, predator hay hunter.

**Hiện tại**:

```java
public static double getSpeedModifier(Animal animal, TerrainType terrainType, double zoneModifier)
```

Luật chính:

```java
// Forest
Rabbit:   1.35
Herbivore khác: 1.10
Hunter:   0.85
Carnivore:0.78

// Grassland
Rabbit:   0.95
Herbivore khác: 1.00
Hunter:   1.05
Carnivore:1.18
```

*   Chỉ còn khác biệt giữa `GRASS` và `FOREST`.
*   `WATER` không còn speed rule riêng vì fish là loài duy nhất được di chuyển hợp lệ trong lake.

### 9. `World.java`

**Trước đây**:

```java
public double getTerrainModifierAt(Vector2 position)
```

Chỉ tính modifier theo vị trí.

**Hiện tại**:

```java
public double getTerrainModifierFor(Animal animal)
```

*   Tính modifier theo cả animal và terrain hiện tại.
*   Nếu animal không ở terrain zone nào, mặc định xem là `GRASS`.
*   Nếu animal ở forest/water zone, modifier lấy theo zone đó.

### 10. `Animal.java`, `Carnivore.java`, `Herbivore.java`

Terrain modifier hiện được áp dụng vào:

*   `Animal.wander(...)`
*   `Animal.moveToward(...)`
*   `Carnivore.chase(...)`
*   `Herbivore.fleeFrom(...)`
*   `Herbivore.moveTowardPlant(...)`

Điều này làm terrain ảnh hưởng cả đi lang thang, tìm thức ăn/nước, rượt đuổi và chạy trốn.

---

## V. Herbivore dùng forest làm nơi trú

### 11. `World.findBestForestRefuge(...)`

**Trước đây**: Herbivore chỉ flee theo hướng ngược predator, không chủ động tận dụng forest.

**Hiện tại**:

```java
public Optional<Vector2> findBestForestRefuge(Animal animal, Vector2 threatPosition, double searchRange)
```

Hàm chọn forest refuge dựa trên:

*   Khoảng cách từ herbivore tới forest.
*   Khoảng cách từ predator tới forest.
*   Chỉ xét forest trong search range.
*   Nếu herbivore đã ở trong forest thì không ép chạy vào tâm forest.

### 12. `FleeState.java`

**Hiện tại**:

```java
if (animal instanceof Herbivore
    && animal.getMovementType() == Animal.MovementType.TERRESTRIAL) {
    // tìm forest refuge
}
```

*   Herbivore trên cạn ưu tiên chạy vào forest khi bị đuổi.
*   Fish/aquatic không dùng logic này.
*   Không có forest phù hợp thì quay về flee logic cũ.

---

## VI. Bộ nhớ nguồn nước

### 13. `DrinkingState.java`

**Trước đây**: Animal uống nước nhưng không chắc đã lưu lake đã uống.

**Hiện tại**:

```java
animal.rememberWaterPosition(lake.getNearestShorePoint(animal.getPosition()));
```

Animal lưu shore point khi vào drinking state và trong lúc uống.

### 14. `SearchWaterState.java`

**Trước đây**: Nếu không thấy lake trong vision, animal wander random.

**Hiện tại**:

```java
Vector2 knownWaterPosition = animal.getKnownWaterPosition();
if (knownWaterPosition != null) {
    animal.moveToward(knownWaterPosition, world, deltaTime);
    return;
}
```

*   Animal dùng memory nước cũ khi không thấy hồ trong tầm nhìn.
*   Nếu điểm memory bị blocked, memory bị clear.
*   Nếu không có memory thì mới wander tìm nước.

---

## VII. Cân bằng fish

### 15. `AnimalSpecies.java`

**Trước đây**:

```java
breedingCycleSeconds = 40
breedingSeasonDurationSeconds = 10
minOffspring = 2
maxOffspring = 4
```

**Hiện tại**:

```java
breedingCycleSeconds = 360
breedingSeasonStartSeconds = 300
breedingSeasonDurationSeconds = 4
minOffspring = 1
maxOffspring = 1
```

Fish sinh sản cực chậm để tránh population spike vì gần như không có thiên địch tự nhiên.

### 16. `FXGameLoop.java`

Advanced slider fish bị giới hạn:

```java
Slider fish = slider(spawnConfig.fish, 0, 40, 1);
```

---

## VIII. Chu kỳ Ngày & Đêm sinh học (Day/Night Cycle)

**Mới bổ sung**: Thế giới luân chuyển Ngày/Đêm liên tục ảnh hưởng trực tiếp đến tầm nhìn và hành vi ngủ nghỉ sinh học của các loài động vật.

### 17. `World.java`
```java
public boolean isNight() {
    double timeInCycle = elapsedTimeSeconds % 90.0;
    return timeInCycle >= 60.0;
}
```
*   Tự động tính chu kỳ luân phiên 90 giây: 60 giây đầu là ban ngày, 30 giây sau là ban đêm.

### 18. `FXRenderer.java`
```java
if (world.isNight()) {
    gc.setFill(Color.rgb(0, 0, 15, 0.45));
    gc.fillRect(0, 0, world.getWidth(), world.getHeight());
}
```
*   Render lớp phủ màn đêm xanh lam đậm bán trong suốt khi trời tối.

### 19. `Animal.java`
```java
if (world.isNight() && !isNocturnal) {
    visionRange *= 0.5; // Giảm 50% tầm nhìn vào ban đêm cho thú ăn ngày
}
```
*   Động vật ăn ngày (diurnal - Rabbit, Deer, Elephant) bị giảm 50% tầm nhìn lúc trời tối. Động vật ăn đêm (nocturnal - Tiger, Wolf) và Hunter giữ nguyên tầm nhìn.

### 20. `UtilityAI.java`
```java
double baseScore = 0;
if (world.isNight() && !animal.isNocturnal()) {
    baseScore += 3000.0;
} else if (!world.isNight() && animal.isNocturnal()) {
    baseScore += 3000.0;
}
```
*   Cộng `3000` điểm ưu tiên cho hành vi đi ngủ khi động vật ở trong pha ngủ sinh học của mình. Đồng thời điều chỉnh ngưỡng bắt đầu buồn ngủ từ `15%` năng lượng lên `70%` năng lượng để đi ngủ đúng giờ.

---

## IX. Các cơ chế cũ vẫn giữ

Các thay đổi từ bản mô tả trước vẫn còn là nền tảng của hệ thống:

*   Pack hunting và pack combat strength.
*   Chia sẻ mục tiêu/tầm nhìn giữa predator cùng loài.
*   Retaliatory damage.
*   Dynamic vision scaling.
*   Xóa mud terrain.
*   Lake chặn terrestrial, fish bị ràng buộc trong lake.
*   Bush collision chọn lọc.
*   Corpse làm nguồn thức ăn cho carnivore.
*   Movement unstuck và hierarchy yielding.
