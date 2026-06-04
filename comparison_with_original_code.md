# So sánh Toàn diện và Chi tiết Từng File (Code-Level Comparison) 🔍📜💻

Tài liệu này đi sâu so sánh sự khác biệt mã nguồn ở mức độ hàm và dòng code (code-level) đối với **toàn bộ 20 tệp tin bị chỉnh sửa** và các tệp tin mới được thêm vào.

---

## I. CẤU HÌNH & CHỈ SỐ HỆ THỐNG (CONFIG & SPECIES)

### 1. [AnimalSpecies.java](file:///d:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/config/AnimalSpecies.java)
*   **Mục đích thay đổi**: Thêm thuộc tính sức mạnh (`strength`), tích hợp 3 loài mới, và thu hẹp tầm nhìn cơ bản để tối ưu hiệu năng mô phỏng.
*   ❌ **Mã nguồn ban đầu**:
    ```java
    public static final AnimalSpecies WOLF = new AnimalSpecies("Wolf", 22, 120, 100, 100, 100, 8, 75.0, 400, 0.9, 22, 70, 8, 14, 1, 1, 0.55, 28);
    // Thiếu trường strength trong constructor và khai báo trường
    ```
*   ✅ **Mã nguồn hiện tại**:
    ```java
    public static final AnimalSpecies WOLF = new AnimalSpecies("Wolf", 22, 120, 100, 100, 100, 8, 75.0, 87, 0.9, 22, 70, 8, 14, 1, 1, 0.55, 28, 80);
    // Thêm trường strength ở cuối (Wolf: 80, Rabbit: 10, Deer: 20, Elephant: 250)
    // Thêm các loài mới: TIGER, HUNTER, FISH
    public final double strength;
    ```

### 2. [GameConfig.java](file:///d:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/config/GameConfig.java)
*   **Mục đích thay đổi**: Cấu hình các hằng số hỗ trợ cơ chế bầy đàn và hành vi mới.
*   ❌ **Mã nguồn ban đầu**: Chỉ chứa các cấu hình cơ bản.
*   ✅ **Mã nguồn hiện tại**: Thêm các hằng số điều chỉnh:
    ```java
    public static final double HUNGER_ALERT_LEVEL = 0.7; // Ngưỡng bắt đầu tìm đồ ăn (70%)
    public static final double THIRST_ALERT_LEVEL = 0.7; // Ngưỡng bắt đầu tìm nước (70%)
    ```

---

## II. ĐỘNG VẬT & GIA ĐÌNH (ANIMALS & FAMILY)

### 3. [Animal.java](file:///d:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/entities/animals/Animal.java)
*   **Mục đích thay đổi**: Tích hợp gỡ kẹt đi lang thang, nhường đường phân cấp, tầm nhìn co giãn động, và sát thương phản hồi đôi bên.

#### A. Hàm kiểm tra khẩn cấp sinh tồn:
*   ❌ **Mã nguồn ban đầu**:
    ```java
    public boolean isSurvivalEmergency() {
        return hunger >= maxHunger * 0.90 || thirst >= maxThirst * 0.90;
    }
    ```
*   ✅ **Mã nguồn hiện tại**:
    ```java
    public boolean isSurvivalEmergency() {
        return getHunger() >= maxHunger * 0.90 || getThirst() >= maxThirst * 0.90;
    }
    ```

#### B. Logic di chuyển lang thang và gỡ kẹt:
*   ❌ **Mã nguồn ban đầu**:
    ```java
    Vector2 virtualTarget = position.add(wanderDirection.scale(emergency ? 90.0 : 50.0));
    Vector2 steer = ai.behavior.SteeringBehaviors.seek(this.position, virtualTarget, targetSpeed, this.velocity);
    applySteeringForce(steer, world, targetSpeed, deltaTime);
    ```
*   ✅ **Mã nguồn hiện tại**:
    ```java
    Vector2 virtualTarget;
    if (unstuckTimer > 0 && unstuckDirection != null && unstuckDirection.length() > 0) {
        virtualTarget = this.position.add(unstuckDirection.scale(85.0));
        targetSpeed = targetSpeed * 0.75;
        unstuckTimer -= deltaTime;
    } else {
        virtualTarget = position.add(wanderDirection.scale(emergency ? 90.0 : 50.0));
    }
    Vector2 steer = ai.behavior.SteeringBehaviors.seek(this.position, virtualTarget, targetSpeed, this.velocity);
    applySteeringForce(steer, world, targetSpeed, deltaTime);
    ```

#### C. Lực đẩy local tránh né đồng loại:
*   ❌ **Mã nguồn ban đầu**:
    ```java
    Vector2 away = this.position.subtract(other.getPosition()).normalize();
    force = force.add(away.scale(Math.max(0, strength)));
    ```
*   ✅ **Mã nguồn hiện tại (Nhường đường phân cấp)**:
    ```java
    int thisPriority = (this.isFearless() ? 2 : 0) + (this.isPredator() ? 1 : 0);
    int otherPriority = (other.isFearless() ? 2 : 0) + (other.isPredator() ? 1 : 0);
    if (thisPriority < otherPriority) {
        force = force.add(away.scale(Math.max(0, strength) * 3.5)); // Con yếu nhường con mạnh
    } else if (thisPriority > otherPriority) {
        force = force.add(away.scale(Math.max(0, strength) * 0.1)); // Con mạnh phớt lờ con yếu
    } else {
        // Cùng cấp: So sánh kích thước cơ thể để tránh nhau
        if (this.getSize() < other.getSize() * 0.9) force = force.add(away.scale(Math.max(0, strength) * 2.5));
        else if (this.getSize() > other.getSize() * 1.1) force = force.add(away.scale(Math.max(0, strength) * 0.2));
        else force = force.add(away.scale(Math.max(0, strength)));
    }
    ```

#### D. Sát thương phản hồi đôi bên:
*   ❌ **Mã nguồn ban đầu**:
    ```java
    target.takeDamage(attackDamage);
    ```
*   ✅ **Mã nguồn hiện tại**:
    ```java
    double strengthSelf = this.getFamilyCombatStrength();
    double strengthTarget = targetAnimal.getFamilyCombatStrength();
    double totalStrength = strengthSelf + strengthTarget;
    if (totalStrength > 0) {
        dmgToTarget = baseDmgToTarget * (strengthSelf / totalStrength / 0.5);
        dmgToSelf = baseDmgToSelf * (strengthTarget / totalStrength / 0.5);
    }
    if (dmgToTarget > 0) targetAnimal.takeDamage(dmgToTarget);
    if (dmgToSelf > 0) this.takeDamage(dmgToSelf); // Phản sát thương lên kẻ tấn công
    ```

### 4. [FamilyGroup.java](file:///d:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/entities/animals/FamilyGroup.java)
*   **Mục đích thay đổi**: Hỗ trợ đồng bộ hóa mục tiêu chiến đấu của Leader cho toàn bộ Follower.
*   ❌ **Mã nguồn ban đầu**: Chỉ đồng bộ hóa đói/khát và trạng thái di chuyển lang thang.
*   ✅ **Mã nguồn hiện tại**: Đồng bộ hóa mục tiêu rượt đuổi/tấn công để các Follower hỗ trợ tấn công mục tiêu chung:
    ```java
    // Trong hàm synchronizeMembersFromLeader()
    if (leader.getState() == AnimalState.HUNTING || leader.getState() == AnimalState.CHASING) {
        Entity target = leader.getCombatTarget();
        // Các Follower di chuyển hỗ trợ bao vây mục tiêu target
    }
    ```

---

## III. VẬT LÝ THẾ GIỚI & BẢN ĐỒ (WORLD & TERRAIN)

### 5. [World.java](file:///d:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/world/World.java)
*   **Mục đích thay đổi**: Bỏ Mud, chặn động vật trên cạn vào hồ, giữ Cá trong hồ, chặn bụi rậm chọn lọc, và hỗ trợ săn bầy đàn.

#### A. Hàm quét tìm con mồi tốt nhất:
*   ❌ **Mã nguồn ban đầu**:
    ```java
    if (hungerRatio >= 0.90) {
        return findNearestVisiblePrey(hunter.getPosition(), hunter.getVisionRange(), true);
    }
    ```
*   ✅ **Mã nguồn hiện tại**:
    ```java
    boolean hasPackSupport = hunter.getPackCombatStrength(this) > hunter.getCombatStrength();
    if (hungerRatio >= 0.90 || (hasPackSupport && hungerRatio >= GameConfig.HUNGER_ALERT_LEVEL)) {
        return findNearestVisiblePrey(hunter, hunter.getVisionRange(), true);
    }
    ```

#### B. Va chạm và chặn di chuyển:
*   ❌ **Mã nguồn ban đầu**:
    ```java
    for (Lake lake : lakes) {
        if (lake.blocksMovement() && isTooCloseToShape(position, lake.getShape(), clearance)) return true;
    }
    ```
*   ✅ **Mã nguồn hiện tại**:
    ```java
    boolean isAquatic = (entity instanceof Animal && ((Animal)entity).getMovementType() == Animal.MovementType.AQUATIC);
    if (isAquatic) {
        boolean inLake = false;
        for (Lake lake : lakes) {
            if (!lake.isDry() && lake.contains(position)) { inLake = true; break; }
        }
        if (!inLake) return true; // Cá ra ngoài hồ sẽ bị chặn (không di chuyển được)
    } else {
        // Động vật cạn không được xuống hồ
        for (Lake lake : lakes) {
            if (lake.blocksMovement() && isTooCloseToShape(position, lake.getShape(), clearance)) return true;
        }
    }
    // Chặn bụi rậm (Bush) chọn lọc theo kích thước thực thể
    ```

### 6. [TerrainType.java](file:///d:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/environment/TerrainType.java)
*   ❌ **Mã nguồn ban đầu**: `GRASS, FOREST, MUD, WATER`
*   ✅ **Mã nguồn hiện tại**: `GRASS, FOREST, WATER` (Xóa bỏ hoàn toàn địa hình `MUD`).

---

## IV. BỘ NÃO AI & TRẠNG THÁI (AI BEHAVIORS & STATES)

### 7. [UtilityAI.java](file:///d:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/ai/behavior/UtilityAI.java)
*   **Mục đích thay đổi**: Hạ ngưỡng đói để kích hoạt rượt đuổi (`ChaseState`) khi đi theo bầy.
*   ❌ **Mã nguồn ban đầu**:
    ```java
    if (!isEating && hungerRatio < 0.85) return 0;
    ```
*   ✅ **Mã nguồn hiện tại**:
    ```java
    boolean hasPackSupport = animal.getPackCombatStrength(world) > animal.getCombatStrength();
    double startChaseThreshold = hasPackSupport ? GameConfig.HUNGER_ALERT_LEVEL : 0.85;
    if (!isEating && hungerRatio < startChaseThreshold) return 0;
    ```

### 8. [BaseStrategy.java](file:///d:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/ai/strategy/BaseStrategy.java)
*   **Mục đích thay đổi**: Xử lý reset khóa xích hành vi (`lockedChain`) hợp lý.
*   ❌ **Mã nguồn ban đầu**: Reset lockedChain vô điều kiện khi năng lượng hết.
*   ✅ **Mã nguồn hiện tại**: Chỉ reset khi không phải tình trạng khẩn cấp sinh tồn (`!animal.isSurvivalEmergency()`).

### 9. [HunterStrategy.java](file:///d:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/ai/strategy/HunterStrategy.java) & 10. [AmbushStrategy.java](file:///d:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/ai/strategy/AmbushStrategy.java)
*   **Mục đích thay đổi**: Hổ phục kích nhắm vào Voi thông qua `findBestVisiblePreyFor`, và hạ ngưỡng chase bầy đàn xuống 70%.
*   ❌ **Mã nguồn ban đầu**:
    ```java
    // AmbushStrategy dùng findNearestVisiblePrey mặc định bỏ qua Voi:
    Optional<Animal> preyOpt = world.findNearestVisiblePrey(animal, animal.getVisionRange());
    if (hungerRatio >= 0.85) animal.changeState(new ChaseState(prey));
    ```
*   ✅ **Mã nguồn hiện tại**:
    ```java
    Optional<Animal> preyOpt = world.findBestVisiblePreyFor(animal);
    boolean hasPackSupport = animal.getPackCombatStrength(world) > animal.getCombatStrength();
    double startChaseThreshold = hasPackSupport ? config.GameConfig.HUNGER_ALERT_LEVEL : 0.85;
    if (hungerRatio >= startChaseThreshold) animal.changeState(new ChaseState(prey));
    ```

### 11. [SearchFoodState.java](file:///d:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/ai/state/SearchFoodState.java)
*   **Mục đích thay đổi**: Hỗ trợ động vật ăn thịt tìm xác chết (`DeadAnimal`), cá tìm tảo, và hạ ngưỡng chase bầy đàn.
*   ❌ **Mã nguồn ban đầu**: Chỉ tìm kiếm con mồi sống chung chung.
*   ✅ **Mã nguồn hiện tại**:
    ```java
    // Khách thể là động vật ăn thịt:
    Optional<DeadAnimal> corpseOpt = world.findNearestVisibleCorpse(hunter.getPosition(), hunter.getVisionRange());
    if (corpseOpt.isPresent()) {
        // Đi tới ăn xác chết
    } else {
        Optional<Animal> preyOpt = world.findBestVisiblePreyFor(hunter);
        // Đi săn con mồi sống, hạ ngưỡng chase xuống HUNGER_ALERT_LEVEL khi đi cùng đàn.
    }
    ```

### 12. [SearchWaterState.java](file:///d:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/ai/state/SearchWaterState.java)
*   **Mục đích thay đổi**: Ngăn động vật đứng im khi không tìm thấy hồ nước.
*   ❌ **Mã nguồn ban đầu**: Không xử lý trường hợp `lakeOpt.isEmpty()`.
*   ✅ **Mã nguồn hiện tại**:
    ```java
    if (lakeOpt.isPresent()) {
        // Tiếp cận uống nước
    } else {
        animal.wander(world, deltaTime, AnimalState.SEARCHING_WATER); // Đi lang thang tuần tra tìm hồ
    }
    ```

### 13. [AttackState.java](file:///d:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/ai/state/AttackState.java) & 14. [ChaseState.java](file:///d:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/ai/state/ChaseState.java)
*   **Mục đích thay đổi**: Cập nhật kiểm tra sức mạnh trước khi bỏ chạy dựa trên sức mạnh bầy đàn (`getPackCombatStrength`).
*   ❌ **Mã nguồn ban đầu**: Kiểm tra bằng sức mạnh cá thể đơn lẻ.
*   ✅ **Mã nguồn hiện tại**:
    ```java
    if (animal.getPackCombatStrength(world) * strengthToleranceMultiplier < prey.getPackCombatStrength(world)) {
        animal.changeState(new FleeState(prey)); // Bỏ chạy nếu bầy địch mạnh hơn bầy mình
    }
    ```

### 15. [EatingState.java](file:///d:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/ai/state/EatingState.java)
*   **Mục đích thay đổi**: Đồng bộ hóa điểm ăn với điểm va chạm ở State.
*   ✅ **Mã nguồn hiện tại**: Sửa đổi khoảng cách tương tác ăn phù hợp với kích thước thực thể.

---

## V. ĐỒ HỌA & SPAWNER (GRAPHICS & SPAWNER)

### 16. [FXRenderer.java](file:///d:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/view/FXRenderer.java)
*   **Mục đích thay đổi**: Vẽ các loài động vật/địa hình mới và hiển thị trực quan tầm nhìn co giãn.
*   ❌ **Mã nguồn ban đầu**: Chỉ vẽ 4 loài cũ và vẽ nền bùn nâu (`MUD`).
*   ✅ **Mã nguồn hiện tại**:
    *   Thêm vẽ Hổ (màu cam sọc đen), Thợ săn (màu xanh rêu có súng), Cá (màu bạc trong hồ), Tảo (màu xanh lá nhạt), Bụi rậm (hình tán lá rậm rạp).
    *   Xóa logic vẽ màu bùn `MUD`.
    *   Thêm vẽ vòng tròn nét đứt màu vàng xung quanh động vật biểu thị tầm nhìn (`visionRange`), tự động phình to khi động vật đói/khát (vision tăng) và co lại khi no.

### 17. [WorldSpawner.java](file:///d:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/core/WorldSpawner.java)
*   **Mục đích thay đổi**: Phân bổ sinh trưởng thế giới mới, bỏ Mud, spawn cá/tảo trong hồ và sinh bụi rậm cản đường.
*   ❌ **Mã nguồn ban đầu**: Spawn đá trong vùng bùn.
*   ✅ **Mã nguồn hiện tại**:
    *   Xóa bỏ spawn vùng bùn `TerrainType.MUD`. Spawn đá ngẫu nhiên trên đất liền.
    *   Thêm spawn Cá và Tảo giới hạn trong hồ nước (`TerrainType.WATER`).
    *   Thêm spawn bụi rậm (`Bush`) xung quanh bản đồ.
    *   Thêm spawn Hổ (`Tiger`) và Thợ săn (`Hunter`) ngẫu nhiên trên đất liền.

### 18. [SpawnConfig.java](file:///d:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/core/SpawnConfig.java) & 19. [FXGameLoop.java](file:///d:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/core/FXGameLoop.java)
*   **Mục đích thay đổi**: Cấu hình và khởi tạo số lượng ban đầu của các loài mới (Hổ, Thợ săn, Cá, Tảo, Bụi rậm).
*   ✅ **Mã nguồn hiện tại**:
    ```java
    // Thêm các trường cấu hình trong SpawnConfig
    public int tigers = 3;
    public int hunters = 1;
    public int fish = 15;
    public int algae = 20;
    public int bushes = 8;
    ```

---

## VI. CÁC TỆP TIN THÊM MỚI (NEW UNTRACKED FILES)

### 20. [AggressiveStrategy.java](file:///d:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/ai/strategy/AggressiveStrategy.java)
*   **Mục đích**: Triển khai hành vi liều lĩnh cho con mồi khi đói (phớt lờ kẻ đi săn ở xa, chỉ chạy khi kẻ địch áp sát cực gần).

### 21. [Fish.java](file:///d:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/entities/animals/Fish.java)
*   **Mục đích**: Thực thể Cá, kế thừa `Herbivore`, lọc ăn tảo trong hồ và tự động uống nước hồ.

### 22. [Hunter.java](file:///d:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/entities/animals/Hunter.java)
*   **Mục đích**: Thực thể Thợ săn (Người), bắn động vật từ xa.

### 23. [Tiger.java](file:///d:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/entities/animals/Tiger.java)
*   **Mục đích**: Thực thể Hổ, ăn thịt phục kích.

### 24. [Algae.java](file:///d:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/entities/plants/Algae.java)
*   **Mục đích**: Thực vật thủy sinh sinh trưởng trong hồ.

### 25. [Bush.java](file:///d:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/environment/Bush.java)
*   **Mục đích**: Bụi rậm cản đường động vật lớn, cho phép động vật nhỏ đi qua.
