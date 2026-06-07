# So sanh cap nhat moi nhat o muc code

Tai lieu nay thay the ban so sanh cu, tap trung vao trang thai code moi nhat sau cac cap nhat gan day.

---

## I. Menu, map preset va spawn runtime

### 1. `FXGameLoop.java`

**Truoc day**: Menu cau hinh la mot lop duy nhat, map width/height co the bi chinh tuy y hoac theo slider/spinner.

**Hien tai**:

```java
private static final MapPreset[] MAP_PRESETS = {
    new MapPreset("Compact 16:9", 1600, 900),
    new MapPreset("Balanced 16:9", 1920, 1080),
    new MapPreset("Default 16:9", 2400, 1350),
    new MapPreset("Large 16:9", 3200, 1800),
    new MapPreset("Huge 16:9", 3840, 2160)
};

private VBox createSettingsMenu()
private VBox createAdvancedMenu()
```

*   `createSettingsMenu()` hien map preset va hai mode.
*   `Default Mode` dung entity hardcode trong `SpawnConfig`.
*   `Advanced Mode` moi mo man hinh sliders.
*   `startSimulation(...)` tao `World` theo `config.worldWidth`, `config.worldHeight`.
*   `camera.setConstraints(...)` cap nhat theo kich thuoc world moi.

### 2. `SpawnConfig.java` va `GameConfig.java`

**Hien tai**:

```java
public int worldWidth = 2400;
public int worldHeight = 1350;

public static final int WORLD_WIDTH = 2400;
public static final int WORLD_HEIGHT = 1350;
```

Map default la `2400 x 1350`, khop preset 16:9.

### 3. Toolbar spawn tool

**Moi bo sung**:

```java
private enum SpawnTool { RABBIT, DEER, WOLF, ELEPHANT, TIGER, HUNTER, GRASS, TREE, ROCK, BUSH }
private HBox createSpawnToolbar()
private void spawnSelectedEntity(double screenX, double screenY)
private void setSimulationSpeed(double speed)
```

*   Toolbar xuat hien o top center khi simulation chay.
*   Click tool roi click map de spawn entity.
*   `manualSpawnSequence` tao ID dang `manual-[type]-[sequence]`.
*   Fish/lake/terrain khong nam trong spawn tool hien tai.
*   Toolbar co nut `1x`, `2x`, `4x` de tang toc simulation runtime.
*   Phim `1`, `2`, `4` cung doi speed tuong ung.
*   `FXGameLoop` goi `simulationEngine.update(deltaTime * simulationSpeed)`.

---

## II. Camera va render viewport

### 4. `Camera.java`

**Hien tai**:

```java
public void zoomAt(double screenX, double screenY, double zoomFactor)
```

*   Zoom theo vi tri con tro.
*   Camera van pan bang phim mui ten, chuot phai keo va scroll thuong.
*   `Ctrl + scroll` va pinch zoom deu goi zoom theo diem thao tac.

### 5. `FXRenderer.java`

*   Debug HUD cap nhat text thanh `Click entity = Inspect`.
*   Selection khong con chi la `selectedAnimal`; da doi sang `selectedEntity`.
*   Animal, plant, rock, bush va corpse co highlight vang khi duoc chon.
*   Lake va terrain zone khong nam trong selection/delete path.
*   `drawNightOverlay(...)` phu lop toi xanh len world khi `World.isNight()`.
*   Overlay co fade `6s` quanh moc vao/ra dem trong chu ky `90s`.
*   HUD va info panel duoc ve sau overlay nen khong bi toi theo.

---

## III. Procedural terrain va terrain effect

### 6. `WorldSpawner.java`

**Hien tai**:

```java
private static final double LAKE_COVERAGE = 0.10;
private static final double FOREST_COVERAGE = 0.28;
private static final double TERRAIN_MIN_GAP = 120.0;
private static final int TERRAIN_PLACEMENT_ATTEMPTS = 80;
```

*   Lake/forest coverage giam.
*   Terrain placement dung footprint va clearance score.
*   Blob organic co margin de han che tran khoi map.

### 7. `TerrainEffectSystem.java`

**Moi bo sung**:

```java
public static double getSpeedModifier(Animal animal, TerrainType terrainType, double zoneModifier)
```

Rule chinh:

```text
Forest:
Rabbit = 1.35
Herbivore khac = 1.10
Hunter = 0.85
Carnivore = 0.78

Grass:
Rabbit = 0.95
Herbivore khac = 1.00
Hunter = 1.05
Carnivore = 1.18
```

`WATER` khong con speed rule rieng.

### 8. `World.java`, `Animal.java`, `Carnivore.java`, `Herbivore.java`

**Hien tai**:

```java
public double getTerrainModifierFor(Animal animal)
public Optional<Vector2> findBestForestRefuge(...)
```

Terrain modifier duoc dung trong:

*   `Animal.wander(...)`
*   `Animal.moveToward(...)`
*   `Carnivore.chase(...)`
*   `Herbivore.fleeFrom(...)`
*   `Herbivore.moveTowardPlant(...)`

`FleeState` cho herbivore tren can uu tien `findBestForestRefuge(...)` khi bi predator duoi.

---

## IV. Nuoc, algae va fish

### 9. `Lake.java`

**Truoc day**: `drink(amount)` tru `waterAmount`, va `isDry()` co the true.

**Hien tai**:

```java
public boolean isDry() {
    return false;
}

public double drink(double amount) {
    if (amount <= 0) return 0;
    return amount;
}
```

Lake la nguon nuoc unlimited. `World.update(...)` cung khong con bay hoi lake trong `DROUGHT`.

### 10. `Plant.java`

**Truoc day**: Moi plant khong phai `FruitTree` deu tao `Grass`.

**Hien tai**:

```java
if ("FruitTree".equals(this.name)) {
    offspring = new FruitTree(...);
} else if ("Algae".equals(this.name)) {
    offspring = new Algae(...);
} else {
    offspring = new Grass(...);
}
```

*   `Algae` sinh `Algae`.
*   `World.addPlant(...)` validate algae bang aquatic placement, nen algae chi hop le trong lake.

### 11. `AnimalSpecies.java` va `FXGameLoop.java`

Fish duoc nerf de tranh population spike:

```text
breedingCycleSeconds = 360
breedingSeasonStartSeconds = 300
breedingSeasonDurationSeconds = 4
minOffspring = 1
maxOffspring = 1
```

Advanced fish slider:

```java
Slider fish = slider(spawnConfig.fish, 0, 40, 1);
```

---

## V. Bo nho nuoc va drinking range

### 12. `DrinkingState.java`

Animal luu shore point khi bat dau uong va trong luc uong:

```java
animal.rememberWaterPosition(lake.getNearestShorePoint(animal.getPosition()));
```

### 13. `SearchWaterState.java`

Neu khong thay lake trong vision, animal dung `knownWaterPosition`:

```java
Vector2 knownWaterPosition = animal.getKnownWaterPosition();
if (knownWaterPosition != null) {
    animal.moveToward(knownWaterPosition, world, deltaTime);
    return;
}
```

### 14. `UtilityAI.java`

Drink score khong con hardcode range `5.0`:

```java
double drinkRange = animal.getSize() + 5.0;
```

Gia tri nay khop `SearchWaterState` va `DrinkingState`, giam jitter cho animal lon nhu elephant.

---

## VI. Selection va delete entity

### 15. `FXRenderer.java`

**Truoc day**: Chi co `selectedAnimal`.

**Hien tai**:

```java
private Object selectedEntity;
public Object findEntityAt(World world, double screenX, double screenY, Camera camera)
public boolean isDeleteButtonAt(double screenX, double screenY)
```

Selection ho tro:

*   Animal.
*   Plant.
*   Rock.
*   Bush.
*   DeadAnimal/corpse.

Khong ho tro:

*   Lake.
*   TerrainZone.

Panel info ve nut:

```text
Delete Entity
```

Tree hit-test duoc chinh rieng de click vao tan cay hoac than cay deu select duoc.

### 16. `World.java`

**Moi bo sung**:

```java
public boolean removeEntity(Object target)
public boolean containsEntity(Object target)
```

*   Xoa animal, plant, rock, bush, corpse.
*   Animal bi remove khoi `SpatialHashGrid`.
*   Khong co nhanh remove lake.

### 17. `FXGameLoop.java`

Click chuot trai uu tien:

1. Neu click vao `Delete Entity`, xoa selected entity.
2. Neu dang chon spawn tool, spawn entity.
3. Neu khong, select entity tren map.

---

## VII. Mating va state-loop fixes

### 18. `Animal.java`

**Moi bo sung**:

```java
protected double breedingCooldown;
public boolean isAvailableForMating(World world)
public void setBreedingCooldown(double seconds)
public boolean reproduceWith(Animal partner, World world)
```

*   `canBreed(...)` bi chan neu `breedingCooldown > 0`.
*   `reproduceWith(...)` tra `false` neu khong tao duoc offspring.
*   Neu sinh san fail vi khong spawn duoc con non, ca hai bo me bi cooldown.
*   Neu sinh san thanh cong, ca hai bo me cung bi cooldown dai hon.

### 19. `World.findNearestMate(...)`

**Truoc day**: Chon animal can breed, ke ca dang ban state khac.

**Hien tai**:

```java
if (animal == seeker || !seeker.isCompatibleMate(animal) || !animal.isAvailableForMating(this)) continue;
```

Mate dang an/uong/chay/chase/attack khong bi khoa lam target giao phoi.

### 20. `MateSearchState.java`

*   Partner khong available thi tim partner khac.
*   Khi reproduction fail, set cooldown ngan de tranh loop giao phoi vo han sat bien/vat can.

---

## VIII. Flee, family combat va predator awareness

### 21. `UtilityAI.java` va `FleeState.java`

**Truoc day**: UtilityAI co the ngung flee score tu som hon `FleeState`.

**Hien tai**:

```java
double dangerThreshold = isFleeing ? (animal.getVisionRange() * 1.45) : ...
```

Flee score khop safe distance cua `FleeState`.

### 22. `Animal.java` va `FleeState.java`

**Moi bo sung**:

```java
public void fleeFrom(Vector2 dangerPosition, World world, double deltaTime)
```

Non-herbivore flee dung steering + obstacle avoidance, khong con chi gan thang velocity.

### 23. `Animal.update(...)`

Family follower neu bi tan cong:

*   Chuyen follower sang `FleeState`.
*   Bao leader bang `rememberAttacker(...)`.
*   Leader cung chuyen sang `FleeState`.
*   Follower execute flee ngay trong frame do thay vi bi follow logic ghi de.

### 24. `World.findNearestVisibleThreatFor(...)`

**Moi bo sung**:

```java
public Optional<Animal> findNearestVisibleThreatFor(Animal animal)
```

Tim threat manh hon trong tam nhin, gom predator, hunter, fearless animal hoac animal co attack damage.

### 25. `ChaseState.java` va `AttackState.java`

Khi dang chase/attack, animal se quet threat:

```java
java.util.Optional<Animal> threat = world.findNearestVisibleThreatFor(animal);
if (threat.isPresent() && threat.get() != target) {
    animal.changeState(new FleeState(threat.get()));
    return;
}
```

Predator khong con mu quang hoan toan khi dang san moi.

### 26. `HumanHunterStrategy.java`

**Truoc day**: Neu hunter dang `ChaseState`, strategy co the giu target cu va khong ep sang `AttackState` khi con gan nhat da vao tam ban.

**Hien tai**:

```java
if (animal.edgeDistanceTo(targetPrey) <= animal.getAttackRange()) {
    animal.changeState(new AttackState(targetPrey));
} else if (!(currentState instanceof ChaseState) || currentTarget != targetPrey) {
    animal.changeState(new ChaseState(targetPrey));
}
```

Hunter retarget con gan nhat hop le, van giu strength check, va tan cong ngay khi da vao range.

---

## IX. Health recovery

### 27. `Animal.update(...)`

**Truoc day**: `Entity.heal(...)` co san nhung khong duoc goi.

**Hien tai**:

```java
if (health < maxHealth
    && hunger < maxHunger * 0.70
    && thirst < maxThirst * 0.70
    && energy > maxEnergy * 0.20) {
    heal(deltaTime * 0.35);
}
```

Animal hoi mau cham khi o trang thai sinh ton on dinh.

---

## X. Cac co che cu van giu

*   Pack hunting va pack combat strength.
*   Chia se muc tieu/tam nhin giua predator cung loai.
*   Retaliatory damage.
*   Dynamic vision scaling.
*   Xoa mud terrain.
*   Lake chan terrestrial, fish/algae bi rang buoc trong lake.
*   Bush collision chon loc.
*   Corpse lam nguon thuc an cho carnivore.
*   Movement unstuck va hierarchy yielding.

---
