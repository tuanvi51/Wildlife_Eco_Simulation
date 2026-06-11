package world;

import java.util.List;
import java.util.Collections;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

import geometry.Vector2;
import geometry.PolygonShape;
import geometry.GeometryUtils;
import entities.Entity;
import entities.animals.Animal;
import entities.animals.Carnivore;
import entities.animals.Herbivore;
import entities.animals.DeadAnimal;
import entities.animals.Fish;
import entities.animals.Hunter;
import entities.plants.Plant;
import entities.plants.Algae;
import environment.Lake;
import environment.Rock;
import environment.TerrainEffectSystem;
import environment.TerrainType;
import environment.TerrainZone;
import environment.Bush;
import simulation.SpatialHashGrid;
import config.GameConfig;

public class World {
    private final int width;
    private final int height;

    // [FIXED] Sử dụng CopyOnWriteArrayList để chống Crash văng game khi UI tương tác (Click chuột)
    private final List<Animal> animals;
    private final List<Plant> plants;
    private final List<Lake> lakes;
    private final List<Rock> rocks;
    private final List<Bush> bushes;
    private final List<TerrainZone> terrainZones;
    private final List<Vector2> treePositions;
    private final List<DeadAnimal> corpses;
    private final List<Animal> animalsView;
    private final List<Plant> plantsView;
    private final List<Lake> lakesView;
    private final List<Rock> rocksView;
    private final List<Bush> bushesView;
    private final List<TerrainZone> terrainZonesView;
    private final List<Vector2> treePositionsView;
    private final List<DeadAnimal> corpsesView;

    private final SpatialHashGrid spatialGrid;
    private static final double MAX_VISION_RADIUS = GameConfig.PREDATOR_VISION_RANGE;
    private double elapsedTimeSeconds;
    private int birthSequence;
    private int familySequence;

    public World(int width, int height) {
        if (width <= 0) throw new IllegalArgumentException("Width must be positive");
        if (height <= 0) throw new IllegalArgumentException("Height must be positive");

        this.width = width;
        this.height = height;

        // Khởi tạo Thread-safe lists
        this.animals = new CopyOnWriteArrayList<>();
        this.plants = new CopyOnWriteArrayList<>();
        this.lakes = new CopyOnWriteArrayList<>();
        this.rocks = new CopyOnWriteArrayList<>();
        this.bushes = new CopyOnWriteArrayList<>();
        this.terrainZones = new CopyOnWriteArrayList<>();
        this.treePositions = new CopyOnWriteArrayList<>();
        this.corpses = new CopyOnWriteArrayList<>();
        this.animalsView = Collections.unmodifiableList(animals);
        this.plantsView = Collections.unmodifiableList(plants);
        this.lakesView = Collections.unmodifiableList(lakes);
        this.rocksView = Collections.unmodifiableList(rocks);
        this.bushesView = Collections.unmodifiableList(bushes);
        this.terrainZonesView = Collections.unmodifiableList(terrainZones);
        this.treePositionsView = Collections.unmodifiableList(treePositions);
        this.corpsesView = Collections.unmodifiableList(corpses);

        this.spatialGrid = new SpatialHashGrid(width, height, GameConfig.SPATIAL_GRID_CELL_SIZE);
        this.currentSeason = Season.NORMAL;
    }

    public enum Season {
        NORMAL,
        ABUNDANT,
        DROUGHT
    }

    private Season currentSeason;
    public Season getCurrentSeason() { return currentSeason; }
    public boolean isAbundant() { return currentSeason == Season.ABUNDANT; }
    public boolean isDrought() { return currentSeason == Season.DROUGHT; }
    public boolean isNight() {
        double timeInCycle = elapsedTimeSeconds % 90.0;
        return timeInCycle >= 60.0;
    }

    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public List<Animal> getAnimals() { return animalsView; }
    public List<Plant> getPlants() { return plantsView; }
    public List<Lake> getLakes() { return lakesView; }
    public List<Rock> getRocks() { return rocksView; }
    public List<Bush> getBushes() { return bushesView; }
    public List<TerrainZone> getTerrainZones() { return terrainZonesView; }
    public List<Vector2> getTreePositions() { return treePositionsView; }
    public List<DeadAnimal> getCorpses() { return corpsesView; }
    public double getElapsedTimeSeconds() { return elapsedTimeSeconds; }

    public void update(double deltaTime) {
        if (deltaTime <= 0) return;
        elapsedTimeSeconds += deltaTime;

        // Cập nhật chu kỳ mùa (Mỗi mùa 60 giây, tổng chu kỳ 180 giây)
        double cycleTime = elapsedTimeSeconds % 180.0;
        if (cycleTime < 60.0) {
            currentSeason = Season.NORMAL;
        } else if (cycleTime < 120.0) {
            currentSeason = Season.ABUNDANT;
        } else {
            currentSeason = Season.DROUGHT;
        }

        // Cập nhật thực thể (Truyền world vào hàm update chuẩn)
        for (Animal animal : animals) { animal.update(deltaTime, this); }
        for (Plant plant : plants) { plant.update(deltaTime, this); }
        for (DeadAnimal corpse : corpses) { corpse.update(deltaTime, this); }

        // Sinh ra xác chết khi động vật tắt thở
        for (Animal animal : animals) {
            if (!animal.isAlive()) {
                // Kiểm tra xem xác chết đã được tạo chưa để tránh tạo đúp
                if (getCorpseOf(animal) == null) {
                    corpses.add(createCorpseFor(animal));
                }
            }
        }

        // Dọn rác
        animals.removeIf(animal -> !animal.isAlive());
        plants.removeIf(plant -> !plant.isAlive());
        corpses.removeIf(corpse -> !corpse.isAlive());

        // Incremental update spatial grid
        spatialGrid.update(animals);
    }

    public Optional<Animal> findNearestPrey(Animal hunter) {
        if (hunter == null) return Optional.empty();
        return findNearestVisiblePrey(hunter, MAX_VISION_RADIUS);
    }

    public Optional<Animal> findNearestVisiblePrey(Animal hunter, double visionRange) {
        return findNearestVisiblePrey(hunter, visionRange, true);
    }

    public Optional<Animal> findNearestVisiblePrey(Animal hunter, double visionRange, boolean includeFearless) {
        if (hunter == null || hunter.getPosition() == null || visionRange <= 0) return Optional.empty();
        Vector2 position = hunter.getPosition();
        List<Entity> nearby = spatialGrid.queryRadius(position, visionRange);
        Animal bestPrey = null;
        double bestScore = -Double.MAX_VALUE;

        double hungerRatio = hunter.getHunger() / hunter.getMaxHunger();
        double strengthToleranceMultiplier = 1.0 + (hungerRatio * 0.5); // Càng đói càng liều lĩnh, săn con mạnh hơn

        for (Entity entity : nearby) {
            if (entity instanceof Animal && entity.isAlive()) {
                Animal prey = (Animal) entity;
                if (prey == hunter || prey.getName().equals(hunter.getName())) continue;
                if (!includeFearless && prey.isFearless()) continue;

                // Terrestrial hunters cannot target aquatic prey (like Fish)
                if (hunter.getMovementType() == Animal.MovementType.TERRESTRIAL 
                    && prey.getMovementType() == Animal.MovementType.AQUATIC) {
                    continue;
                }

                // Strength check using pack combat strength
                if (hunter.getPackCombatStrength(this) * strengthToleranceMultiplier < prey.getPackCombatStrength(this)) {
                    continue;
                }

                double distance = position.distanceTo(prey.getPosition());
                boolean visible = distance <= visionRange;
                
                // Hỗ trợ chia sẻ tầm nhìn qua đồng loại đang đi săn
                if (!visible) {
                    for (Animal other : animals) {
                        if (other != hunter && other.isAlive() && other.getClass() == hunter.getClass()) {
                            double distToAlly = position.distanceTo(other.getPosition());
                            if (distToAlly <= visionRange) {
                                ai.state.State otherState = other.getCurrentState();
                                if ((otherState instanceof ai.state.ChaseState && ((ai.state.ChaseState) otherState).getTarget() == prey)
                                    || (otherState instanceof ai.state.AttackState && ((ai.state.AttackState) otherState).getTarget() == prey)) {
                                    visible = true;
                                    break;
                                }
                            }
                        }
                    }
                }

                if (visible) {
                    // Prioritize herbivores, lower strength, and closer distance
                    double score = (prey instanceof Herbivore ? 1000.0 : 0.0) - prey.getCombatStrength() - distance;
                    
                    // Điểm thưởng săn cùng bầy đàn đồng loại
                    boolean isChasedByAlly = false;
                    for (Animal other : animals) {
                        if (other != hunter && other.isAlive() && other.getClass() == hunter.getClass()) {
                            ai.state.State otherState = other.getCurrentState();
                            if ((otherState instanceof ai.state.ChaseState && ((ai.state.ChaseState) otherState).getTarget() == prey)
                                || (otherState instanceof ai.state.AttackState && ((ai.state.AttackState) otherState).getTarget() == prey)) {
                                isChasedByAlly = true;
                                break;
                            }
                        }
                    }
                    if (isChasedByAlly) {
                        score += 2000.0;
                    }

                    if (score > bestScore) {
                        bestScore = score;
                        bestPrey = prey;
                    }
                }
            }
        }
        return Optional.ofNullable(bestPrey);
    }

    public Optional<Animal> findBestVisiblePreyFor(Animal hunter) {
        if (hunter == null || hunter.getPosition() == null) return Optional.empty();

        double hungerRatio = hunter.getHunger() / hunter.getMaxHunger();
        Optional<Animal> saferPrey = findNearestVisiblePrey(
            hunter,
            hunter.getVisionRange(),
            false
        );

        if (saferPrey.isPresent()) {
            return saferPrey;
        }

        // Fearless animals only targeted when predator is extremely hungry or has pack support, and no other prey is visible
        boolean hasPackSupport = hunter.getPackCombatStrength(this) > hunter.getCombatStrength();
        if (hungerRatio >= 0.90 || (hasPackSupport && hungerRatio >= GameConfig.HUNGER_ALERT_LEVEL)) {
            return findNearestVisiblePrey(hunter, hunter.getVisionRange(), true);
        }

        return Optional.empty();
    }

    public Optional<Carnivore> findNearestPredator(Vector2 position) {
        return findNearestVisiblePredator(position, MAX_VISION_RADIUS);
    }

    public Optional<Carnivore> findNearestVisiblePredator(Vector2 position, double visionRange) {
        if (position == null || visionRange <= 0) return Optional.empty();
        List<Entity> nearby = spatialGrid.queryRadius(position, visionRange);
        Carnivore nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (Entity entity : nearby) {
            if (entity instanceof Carnivore && entity.isAlive()) {
                double distance = position.distanceTo(entity.getPosition());
                if (distance <= visionRange && distance < nearestDistance) {
                    nearestDistance = distance;
                    nearest = (Carnivore) entity;
                }
            }
        }
        return Optional.ofNullable(nearest);
    }

    public Optional<Animal> findNearestVisibleThreatFor(Animal animal) {
        if (animal == null || animal.getPosition() == null || animal.isFearless()) return Optional.empty();
        double visionRange = animal.getVisionRange();
        List<Entity> nearby = spatialGrid.queryRadius(animal.getPosition(), visionRange);
        Animal nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        double hungerRatio = animal.getHunger() / animal.getMaxHunger();
        double dangerTolerance = 1.15 + hungerRatio * 0.35;

        for (Entity entity : nearby) {
            if (!(entity instanceof Animal) || entity == animal || !entity.isAlive()) continue;
            Animal other = (Animal) entity;
            if (other.getClass() == animal.getClass()) continue;

            double distance = animal.getPosition().distanceTo(other.getPosition());
            if (distance > visionRange || distance >= nearestDistance) continue;

            boolean canHurtAnimal = other.isPredator()
                || other instanceof Hunter
                || other.isFearless()
                || other.getFamilyAttackDamage() > 0;
            if (!canHurtAnimal) continue;

            if (other.getPackCombatStrength(this) > animal.getPackCombatStrength(this) * dangerTolerance) {
                nearest = other;
                nearestDistance = distance;
            }
        }
        return Optional.ofNullable(nearest);
    }

    public Optional<DeadAnimal> findNearestCorpse(Vector2 position) {
        if (position == null) return Optional.empty();
        DeadAnimal nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (DeadAnimal corpse : corpses) {
            if (!corpse.isEdible()) continue;
            double distance = position.distanceTo(corpse.getPosition());
            if (distance < nearestDistance) { nearestDistance = distance; nearest = corpse; }
        }
        return Optional.ofNullable(nearest);
    }

    public Optional<DeadAnimal> findNearestVisibleCorpse(Vector2 position, double visionRange) {
        if (position == null || visionRange <= 0) return Optional.empty();
        DeadAnimal nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (DeadAnimal corpse : corpses) {
            if (!corpse.isEdible()) continue;
            double distance = position.distanceTo(corpse.getPosition());
            if (distance <= visionRange && distance < nearestDistance) {
                nearestDistance = distance;
                nearest = corpse;
            }
        }
        return Optional.ofNullable(nearest);
    }

    public DeadAnimal getCorpseOf(Entity entity) {
        if (entity == null) return null;
        String targetId = entity.getId() + "_corpse";
        for (DeadAnimal corpse : corpses) {
            if (corpse.getId().equals(targetId)) return corpse;
        }
        return null;
    }

    public DeadAnimal ensureCorpseOf(Entity entity) {
        if (entity == null) return null;
        DeadAnimal existing = getCorpseOf(entity);
        if (existing != null) return existing;

        DeadAnimal corpse = createCorpseFor(entity);
        corpses.add(corpse);
        return corpse;
    }

    private DeadAnimal createCorpseFor(Entity entity) {
        String sourceName = entity == null ? "" : entity.getName();
        boolean fishSource = entity instanceof Fish || "Fish".equals(sourceName);
        return new DeadAnimal(
            entity.getId() + "_corpse",
            entity.getPosition(),
            entity.getSize(),
            entity.getMaxHealth(),
            sourceName,
            fishSource
        );
    }

    public Optional<Lake> findNearestLake(Vector2 position) {
        if (position == null) return Optional.empty();
        Lake nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (Lake lake : lakes) {
            if (lake.isDry()) continue;
            double distance = position.distanceTo(lake.getPosition());
            if (distance < nearestDistance) { nearestDistance = distance; nearest = lake; }
        }
        return Optional.ofNullable(nearest);
    }

    public Optional<Lake> findNearestVisibleLake(Vector2 position, double visionRange) {
        if (position == null || visionRange <= 0) return Optional.empty();
        Lake nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (Lake lake : lakes) {
            if (lake.isDry()) continue;
            double distance = lake.distanceToShore(position);
            if (distance <= visionRange && distance < nearestDistance) {
                nearestDistance = distance;
                nearest = lake;
            }
        }
        return Optional.ofNullable(nearest);
    }

    public Optional<Plant> findNearestPlant(Vector2 position) {
        if (position == null) return Optional.empty();
        Plant nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (Plant plant : plants) {
            if (!plant.isAlive() || !plant.hasResource()) continue;
            double distance = position.distanceTo(plant.getPosition());
            if (distance < nearestDistance) { nearestDistance = distance; nearest = plant; }
        }
        return Optional.ofNullable(nearest);
    }

    public Optional<Plant> findNearestVisiblePlant(Animal seeker, double visionRange) {
        if (seeker == null || seeker.getPosition() == null || visionRange <= 0) return Optional.empty();
        Vector2 position = seeker.getPosition();
        Plant nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        boolean seekerIsAquatic = (seeker.getMovementType() == Animal.MovementType.AQUATIC);

        for (Plant plant : plants) {
            if (!plant.isAlive() || !plant.hasResource()) continue;

            // Aquatic seeker (Fish) can only eat Algae. Terrestrial seeker cannot eat Algae.
            boolean plantIsAlgae = "Algae".equals(plant.getName());
            if (seekerIsAquatic != plantIsAlgae) continue;

            double distance = position.distanceTo(plant.getPosition());
            if (distance <= visionRange && distance < nearestDistance) {
                nearestDistance = distance;
                nearest = plant;
            }
        }
        return Optional.ofNullable(nearest);
    }

    public Optional<Animal> findNearestMate(Animal seeker, double visionRange) {
        if (seeker == null || seeker.getPosition() == null || visionRange <= 0) return Optional.empty();
        Animal nearest = null;
        double nearestDistance = Double.MAX_VALUE;

        for (Animal animal : animals) {
            if (animal == seeker || !seeker.isCompatibleMate(animal) || !animal.canBreed(this)) continue;
            boolean isWilling = animal.getCurrentState() == null
                || animal.getCurrentState() instanceof ai.state.WanderState
                || (animal.getCurrentState() instanceof ai.state.MateSearchState
                    && (animal.getMatePartner() == null || animal.getMatePartner() == seeker));
            if (!isWilling) continue;
            double distance = seeker.getPosition().distanceTo(animal.getPosition());
            if (distance <= visionRange && distance < nearestDistance) {
                nearestDistance = distance;
                nearest = animal;
            }
        }

        return Optional.ofNullable(nearest);
    }

    public String nextAnimalId(String prefix) {
        String safePrefix = prefix == null || prefix.isEmpty() ? "animal" : prefix;
        return safePrefix + "-" + (++birthSequence);
    }

    public String nextFamilyId(String prefix) {
        String safePrefix = prefix == null || prefix.isEmpty() ? "family" : prefix.toLowerCase();
        return safePrefix + "-family-" + (++familySequence);
    }

    private int plantSequence;
    public String nextPlantId(String prefix) {
        String safePrefix = prefix == null || prefix.isEmpty() ? "plant" : prefix.toLowerCase();
        return safePrefix + "-" + (++plantSequence);
    }

    public Vector2 findNearbyOpenPosition(Vector2 origin, double preferredDistance) {
        if (origin == null) return new Vector2(width * 0.5, height * 0.5);
        double distance = Math.max(8.0, preferredDistance);

        for (int ring = 0; ring < 5; ring++) {
            double radius = distance + ring * 12.0;
            for (int i = 0; i < 16; i++) {
                double angle = (Math.PI * 2.0 * i) / 16.0;
                Vector2 candidate = origin.add(new Vector2(Math.cos(angle), Math.sin(angle)).scale(radius));
                if (canPlaceOnLand(candidate, 12.0)) {
                    return candidate;
                }
            }
        }

        double x = Math.max(20.0, Math.min(width - 20.0, origin.getX()));
        double y = Math.max(20.0, Math.min(height - 20.0, origin.getY()));
        return new Vector2(x, y);
    }

    public boolean addAnimal(Animal animal) {
        if (animal == null) return false;
        if (isPositionBlocked(animal, animal.getPosition(), getPlacementClearance(animal))) {
            return false;
        }
        animals.add(animal);
        return true;
    }

    public void addPlant(Plant plant) {
        if (plant == null) return;
        if (isPositionBlocked(plant, plant.getPosition(), getPlacementClearance(plant))) {
            return;
        }
        plants.add(plant);
    }

    public void addLake(Lake lake) { if (lake != null) lakes.add(lake); }

    public void addObstacle(Rock rock) {
        if (rock == null) return;
        if (!canPlaceOnLand(rock.getPosition(), getPlacementClearance(rock))) {
            return;
        }
        rocks.add(rock);
    }
    public void addBush(Bush bush) {
        if (bush == null) return;
        if (!canPlaceOnLand(bush.getPosition(), bush.getSize() + 8.0)) {
            return;
        }
        bushes.add(bush);
    }
    public void addTerrainZone(TerrainZone zone) { if (zone != null) terrainZones.add(zone); }
    public void addTreePosition(Vector2 position) { if (position != null) treePositions.add(position); }

    public boolean removeEntity(Object target) {
        if (target == null) return false;

        if (target instanceof Animal) {
            boolean removed = animals.remove(target);
            if (removed) spatialGrid.removeEntity((Animal) target);
            return removed;
        }
        if (target instanceof Plant) {
            return plants.remove(target);
        }
        if (target instanceof Rock) {
            return rocks.remove(target);
        }
        if (target instanceof Bush) {
            return bushes.remove(target);
        }
        if (target instanceof DeadAnimal) {
            return corpses.remove(target);
        }
        return false;
    }

    public boolean containsEntity(Object target) {
        if (target == null) return false;
        if (target instanceof Animal) return animals.contains(target);
        if (target instanceof Plant) return plants.contains(target);
        if (target instanceof Rock) return rocks.contains(target);
        if (target instanceof Bush) return bushes.contains(target);
        if (target instanceof DeadAnimal) return corpses.contains(target);
        return false;
    }

    private double getPlacementClearance(Entity entity) {
        if (entity == null) return 0.0;

        if (entity instanceof Animal) {
            if (entity instanceof Fish) return entity.getSize() * 0.5 + 2.0;
            return entity.getSize() * 0.5 + 4.0;
        }

        if (entity instanceof Plant) {
            if ("FruitTree".equals(entity.getName())) return 28.0;
            return Math.max(8.0, entity.getSize() * 0.8);
        }

        return entity.getSize() + 4.0;
    }

    private double getPlacementClearance(Rock rock) {
        if (rock == null) return 0.0;
        return Math.max(10.0, rock.getSize() + 4.0);
    }

    public double getMovementClearance(Animal animal) {
        if (animal == null) return 0.0;
        if (animal instanceof Fish) return animal.getSize() * 0.5 + 1.0;
        return animal.getSize() * 0.5 + 2.5;
    }

    public double getTerrainModifierAt(Vector2 position) {
        if (position == null) return 1.0;
        double modifier = 1.0;
        for (TerrainZone zone : terrainZones) {
            if (zone.contains(position)) {
                modifier = Math.min(modifier, zone.getSpeedModifier());
            }
        }
        return modifier;
    }

    public double getTerrainModifierFor(Animal animal) {
        if (animal == null || animal.getPosition() == null) return 1.0;

        double modifier = 1.0;
        boolean insideTerrainZone = false;
        for (TerrainZone zone : terrainZones) {
            if (zone.contains(animal.getPosition())) {
                insideTerrainZone = true;
                double zoneModifier = TerrainEffectSystem.getSpeedModifier(
                    animal,
                    zone.getTerrainType(),
                    zone.getSpeedModifier()
                );
                modifier = Math.min(modifier, zoneModifier);
            }
        }
        return insideTerrainZone
            ? modifier
            : TerrainEffectSystem.getSpeedModifier(animal, TerrainType.GRASS, 1.0);
    }

    public Optional<Vector2> findBestForestRefuge(Animal animal, Vector2 threatPosition, double searchRange) {
        if (animal == null || animal.getPosition() == null || threatPosition == null || searchRange <= 0) {
            return Optional.empty();
        }

        Vector2 animalPosition = animal.getPosition();
        Vector2 bestRefuge = null;
        double bestScore = -Double.MAX_VALUE;

        for (TerrainZone zone : terrainZones) {
            if (zone.getTerrainType() != TerrainType.FOREST) continue;
            if (zone.contains(animalPosition)) return Optional.empty();

            Vector2 refuge = zone.getPosition();
            double distanceToAnimal = animalPosition.distanceTo(refuge);
            if (distanceToAnimal > searchRange) continue;

            double distanceFromThreat = threatPosition.distanceTo(refuge);
            double score = distanceFromThreat - distanceToAnimal * 0.75;
            if (score > bestScore) {
                bestScore = score;
                bestRefuge = refuge;
            }
        }

        return Optional.ofNullable(bestRefuge);
    }

    public boolean isPositionBlocked(Vector2 position, double clearance) {
        return isPositionBlocked(null, position, clearance);
    }

    public boolean isPositionBlocked(Entity entity, Vector2 position, double clearance) {
        if (position == null) return true;

        if (position.getX() < clearance || position.getX() > width - clearance ||
            position.getY() < clearance || position.getY() > height - clearance) {
            return true;
        }

        boolean isAquatic = (entity instanceof Animal && ((Animal) entity).getMovementType() == Animal.MovementType.AQUATIC)
            || (entity instanceof Algae);

        // ĐỘNG VẬT THỦY SINH (Cá) hoặc Tảo (Algae): Chỉ được phép ở trong hồ
        if (isAquatic) {
            boolean inLake = false;
            for (Lake lake : lakes) {
                if (!lake.isDry() && lake.contains(position)) {
                    inLake = true;
                    break;
                }
            }
            if (!inLake) return true; // Bị chặn nếu đi ra ngoài hồ
        } else {
            // Động vật thường không được đi vào hồ (trừ loài lưỡng cư như Vịt)
            boolean isAmphibious = (entity instanceof Animal) &&
                (((Animal) entity).getMovementType() == Animal.MovementType.AMPHIBIOUS);

            if (!isAmphibious) {
                for (Lake lake : lakes) {
                    if (lake.blocksMovement() && isTooCloseToShape(position, lake.getShape(), clearance)) {
                        return true;
                    }
                }
            }
        }

        for (Rock rock : rocks) {
            if (rock.blocksMovement() && isTooCloseToShape(position, rock.getShape(), clearance)) {
                return true;
            }
        }

        // Bụi rậm cản đường chọn lọc
        for (Bush bush : bushes) {
            if (bush.blocksMovement() && bush.blocksEntity(entity) && isTooCloseToShape(position, bush.getShape(), clearance)) {
                return true;
            }
        }

        return false;
    }

    public boolean canPlaceOnLand(Vector2 position, double visualRadius) {
        return !isPositionBlocked(position, visualRadius);
    }

    private boolean isTooCloseToShape(Vector2 position, PolygonShape shape, double clearance) {
        if (shape == null) return false;

        if (shape.contains(position)) {
            return true;
        }

        for (int i = 0; i < shape.getPoints().size(); i++) {
            Vector2 a = shape.getPoints().get(i);
            Vector2 b = shape.getPoints().get((i + 1) % shape.getPoints().size());

            double dist = GeometryUtils.distancePointToSegment(position, a, b);
            if (dist <= clearance) {
                return true;
            }
        }

        return false;
    }
}
