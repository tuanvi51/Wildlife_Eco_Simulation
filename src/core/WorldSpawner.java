package core;

import entities.animals.*;
import entities.plants.*;
import environment.*;
import geometry.*;
import world.World;
import java.util.ArrayList;
import java.util.Random;

public class WorldSpawner {
    private World world;
    private Random random;

    public WorldSpawner(World world) {
        this.world = world;
        this.random = new Random();
    }

    public void populateWorld() {
        populateWorld(new SpawnConfig());
    }

    public void populateWorld(SpawnConfig config) {
        if (config == null) config = new SpawnConfig();

        // 1. Procedural Lakes based on user config
        int numLakes = config.lakes;
        if (numLakes > 0) {
            double targetCoverage = 0.15; // Lakes cover ~15% of world
            double totalLakeArea = (world.getWidth() * world.getHeight()) * targetCoverage;
            double areaPerLake = totalLakeArea / numLakes;
            double baseRadius = Math.sqrt(areaPerLake / Math.PI);

            for (int i = 0; i < numLakes; i++) {
                double radius = baseRadius * (0.8 + random.nextDouble() * 0.4); // Add some variety
                // Cap radius to prevent world-swallowing lakes
                radius = Math.min(radius, Math.min(world.getWidth(), world.getHeight()) * 0.25);
                
                Vector2 lakePos = new Vector2(
                    radius + random.nextDouble() * (world.getWidth() - radius * 2),
                    radius + random.nextDouble() * (world.getHeight() - radius * 2)
                );
                PolygonShape lakeShape = OrganicShapeFactory.createBlob(lakePos, radius, 54, 0.22, random);
                world.addLake(new Lake("lake-" + i, lakeShape.getCenter(), lakeShape, true, 2400 + random.nextInt(2000)));
                world.addTerrainZone(new TerrainZone("zone-lake-" + i, lakeShape.getCenter(), lakeShape, false, TerrainType.WATER, 0.45));
            }
        }

        // 2. Procedural Forest Zones based on user config
        int numForests = config.forests;
        if (numForests > 0) {
            double targetCoverage = 0.40; // Forests cover ~40% of world
            double totalForestArea = (world.getWidth() * world.getHeight()) * targetCoverage;
            double areaPerForest = totalForestArea / numForests;
            double baseRadius = Math.sqrt(areaPerForest / Math.PI);

            for (int i = 0; i < numForests; i++) {
                double radius = baseRadius * (0.8 + random.nextDouble() * 0.4);
                radius = Math.min(radius, Math.min(world.getWidth(), world.getHeight()) * 0.3);

                Vector2 forestPos = new Vector2(
                    radius + random.nextDouble() * (world.getWidth() - radius * 2),
                    radius + random.nextDouble() * (world.getHeight() - radius * 2)
                );
                addForestZone("zone-forest-" + i, forestPos, radius);
            }
        }

        // 3. Populate entities using world dimensions
        double w = world.getWidth();
        double h = world.getHeight();

        for (int i = 0; i < config.grass; i++) {
            Vector2 pos = random.nextDouble() < 0.6
                ? getValidLandPosition(Animal.MovementType.TERRESTRIAL, 50, (int)w-100, 50, (int)h-100, 15, 20)
                : getValidPositionInTerrain(Animal.MovementType.TERRESTRIAL, TerrainType.FOREST, 15, 20, 50, (int)w-100, 50, (int)h-100);
            world.addPlant(new Grass("grass-" + i, pos));
        }

        for (int i = 0; i < config.trees; i++) {
            Vector2 pos = random.nextDouble() < 0.75
                ? getValidPositionInTerrain(Animal.MovementType.TERRESTRIAL, TerrainType.FOREST, 50, 70, 50, (int)w-100, 50, (int)h-100)
                : getValidLandPosition(Animal.MovementType.TERRESTRIAL, 50, (int)w-100, 50, (int)h-100, 50, 70);
            world.addPlant(new FruitTree("tree-" + i, pos));
        }

        for (int i = 0; i < config.rocks; i++) {
            Vector2 pos = getValidLandPosition(Animal.MovementType.TERRESTRIAL, 50, (int)w-100, 50, (int)h-100, 30, 50);
            world.addObstacle(new Rock("rock-" + i, pos, null, true));
        }

        for (int i = 0; i < config.bushes; i++) {
            Vector2 pos = random.nextDouble() < 0.65
                ? getValidPositionInTerrain(Animal.MovementType.TERRESTRIAL, TerrainType.FOREST, 20, 35, 50, (int)w-100, 50, (int)h-100)
                : getValidLandPosition(Animal.MovementType.TERRESTRIAL, 50, (int)w-100, 50, (int)h-100, 20, 35);
            world.addBush(new Bush("bush-" + i, pos, null));
        }

        // Animals
        spawnAnimals(config, w, h);

        // Aquatic life
        for (int i = 0; i < config.fish; i++) {
            Vector2 pos = getValidPositionInTerrain(Animal.MovementType.AQUATIC, TerrainType.WATER, 10.0, 15.0, w/2, 100, h/2, 100);
            world.addAnimal(new Fish("fish-" + i, pos));
        }

        int numAlgae = 20 + (int)((w * h) / 50000);
        for (int i = 0; i < numAlgae; i++) {
            Vector2 pos = getValidPositionInTerrain(Animal.MovementType.AQUATIC, TerrainType.WATER, 8.0, 10.0, w/2, 100, h/2, 100);
            world.addPlant(new Algae("algae-" + i, pos));
        }
    }

    private void spawnAnimals(SpawnConfig config, double w, double h) {
        for (int i = 0; i < config.rabbits; i++)
            world.addAnimal(new Rabbit("rabbit-" + i, getValidLandPosition(Animal.MovementType.TERRESTRIAL, 50, (int)w-100, 50, (int)h-100, 25, 40)));

        for (int i = 0; i < config.deer; i++)
            world.addAnimal(new Deer("deer-" + i, getValidLandPosition(Animal.MovementType.TERRESTRIAL, 50, (int)w-100, 50, (int)h-100, 35, 50)));

        for (int i = 0; i < config.wolves; i++)
            world.addAnimal(new Wolf("wolf-" + i, getValidLandPosition(Animal.MovementType.TERRESTRIAL, 50, (int)w-100, 50, (int)h-100, 40, 60)));

        for (int i = 0; i < config.elephants; i++)
            world.addAnimal(new Elephant("elephant-" + i, getValidLandPosition(Animal.MovementType.TERRESTRIAL, 50, (int)w-100, 50, (int)h-100, 60, 80)));

        for (int i = 0; i < config.tigers; i++)
            world.addAnimal(new Tiger("tiger-" + i, getValidLandPosition(Animal.MovementType.TERRESTRIAL, 50, (int)w-100, 50, (int)h-100, 35, 50)));

        for (int i = 0; i < config.hunters; i++)
            world.addAnimal(new Hunter("hunter-" + i, getValidLandPosition(Animal.MovementType.TERRESTRIAL, 50, (int)w-100, 50, (int)h-100, 30, 50)));
    }

    private Vector2 getValidLandPosition(Animal.MovementType movementType, double startX, int rangeX, double startY, int rangeY, double clearance) {
        return getValidLandPosition(movementType, startX, rangeX, startY, rangeY, clearance, clearance * 1.4);
    }

    private Vector2 getValidLandPosition(Animal.MovementType movementType, double startX, int rangeX, double startY, int rangeY, double clearance, double minEntityDistance) {
        int maxAttempts = 1000;

        for (int attempts = 0; attempts < maxAttempts; attempts++) {
            double x = startX + random.nextDouble() * rangeX;
            double y = startY + random.nextDouble() * rangeY;
            Vector2 pos = new Vector2(x, y);

            if (isValidSpawnPosition(movementType, pos, clearance, minEntityDistance)) {
                return pos;
            }
        }

        for (int attempts = 0; attempts < 1800; attempts++) {
            double x = clearance + random.nextDouble() * (world.getWidth() - clearance * 2);
            double y = clearance + random.nextDouble() * (world.getHeight() - clearance * 2);
            Vector2 pos = new Vector2(x, y);

            if (isValidSpawnPosition(movementType, pos, clearance, Math.max(clearance, minEntityDistance * 0.75))) {
                return pos;
            }
        }

        for (int attempts = 0; attempts < 1200; attempts++) {
            double x = clearance + random.nextDouble() * (world.getWidth() - clearance * 2);
            double y = clearance + random.nextDouble() * (world.getHeight() - clearance * 2);
            Vector2 pos = new Vector2(x, y);

            if (isValidSpawnPosition(movementType, pos, clearance, 0)) {
                return pos;
            }
        }

        throw new IllegalStateException("Cannot find valid spawn position for clearance = " + clearance);
    }

    private Vector2 getValidPositionInTerrain(Animal.MovementType movementType, TerrainType type, double clearance, double minEntityDistance,
                                               double fallbackStartX, int fallbackRangeX,
                                               double fallbackStartY, int fallbackRangeY) {
        int maxAttempts = 1600;
        for (int attempts = 0; attempts < maxAttempts; attempts++) {
            double x = clearance + random.nextDouble() * (world.getWidth() - clearance * 2);
            double y = clearance + random.nextDouble() * (world.getHeight() - clearance * 2);
            Vector2 pos = new Vector2(x, y);

            if (isInsideTerrain(pos, type) && isValidSpawnPosition(movementType, pos, clearance, minEntityDistance)) {
                return pos;
            }
        }

        return getValidLandPosition(movementType, fallbackStartX, fallbackRangeX, fallbackStartY, fallbackRangeY, clearance, minEntityDistance);
    }

    private boolean isInsideTerrain(Vector2 pos, TerrainType type) {
        if (pos == null || type == null) return false;
        for (TerrainZone zone : world.getTerrainZones()) {
            if (zone.getTerrainType() == type && zone.contains(pos)) {
                return true;
            }
        }
        return false;
    }

    private boolean isValidSpawnPosition(Animal.MovementType movementType, Vector2 pos, double clearance, double minEntityDistance) {
        Animal dummy = null;
        if (movementType == Animal.MovementType.AQUATIC) {
            dummy = new Fish("dummy", pos);
        } else {
            dummy = new Deer("dummy", pos);
        }
        return !world.isPositionBlocked(dummy, pos, clearance) && isAwayFromExistingEntities(pos, minEntityDistance);
    }

    private boolean isAwayFromExistingEntities(Vector2 pos, double minDistance) {
        if (pos == null || minDistance <= 0) return true;

        for (Animal animal : world.getAnimals()) {
            if (animal.getPosition().distanceTo(pos) < minDistance + animal.getSize() * 0.5) return false;
        }
        for (Plant plant : world.getPlants()) {
            double plantRadius = "FruitTree".equals(plant.getName()) ? 36.0 : Math.max(8.0, plant.getSize());
            if (plant.getPosition().distanceTo(pos) < minDistance + plantRadius) return false;
        }
        for (Rock rock : world.getRocks()) {
            if (rock.getPosition().distanceTo(pos) < minDistance + rock.getSize()) return false;
        }
        return true;
    }

    private void addForestZone(String id, Vector2 center, double radius) {
        PolygonShape shape = OrganicShapeFactory.createBlob(center, radius, 42, 0.24, random);
        world.addTerrainZone(new TerrainZone(id, shape.getCenter(), shape, false, TerrainType.FOREST, 0.85));
        addForestCanopyPoints(shape, radius);
    }

    private void addForestCanopyPoints(PolygonShape shape, double radius) {
        Bounds bounds = shape.getBounds();
        ArrayList<Vector2> placed = new ArrayList<>();
        int targetCount = Math.max(36, (int) ((radius * radius) / 950.0));
        int attempts = 0;
        int maxAttempts = targetCount * 24;

        while (placed.size() < targetCount && attempts < maxAttempts) {
            double x = bounds.getMinX() + random.nextDouble() * bounds.getWidth();
            double y = bounds.getMinY() + random.nextDouble() * bounds.getHeight();
            Vector2 pos = new Vector2(x, y);
            if (shape.contains(pos) && isFarEnoughFromForestCanopy(pos, placed, 20.0)) {
                placed.add(pos);
                world.addTreePosition(pos);
            }
            attempts++;
        }
    }

    private boolean isFarEnoughFromForestCanopy(Vector2 pos, ArrayList<Vector2> placed, double minDistance) {
        for (Vector2 existing : placed) {
            if (existing.distanceTo(pos) < minDistance) return false;
        }
        return true;
    }
}
