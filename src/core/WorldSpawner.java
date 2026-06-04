package core;

import entities.Entity;
import entities.animals.*;
import entities.plants.*;
import environment.*;
import geometry.*;
import world.World;
import java.util.ArrayList;
import java.util.List;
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

        PolygonShape lakeShape = OrganicShapeFactory.createBlob(new Vector2(520, 330), 165, 54, 0.22, random);
        world.addLake(new Lake("lake-1", lakeShape.getCenter(), lakeShape, true, 2400));
        world.addTerrainZone(new TerrainZone("zone-lake", lakeShape.getCenter(), lakeShape, false, TerrainType.WATER, 0.45));

        TerrainZone forestZone = createTerrainZone("zone-forest", TerrainType.FOREST, new Vector2(180, 170), 260, 180);
        world.addTerrainZone(forestZone);

        for (int i = 0; i < config.grass; i++) {
            Vector2 pos = random.nextDouble() < 0.72
                ? getValidLandPosition(Animal.MovementType.TERRESTRIAL, 60, 1080, 60, 680, 18, 24)
                : getValidPositionInTerrain(Animal.MovementType.TERRESTRIAL, TerrainType.FOREST, 18, 22, 60, 1080, 60, 680);
            world.addPlant(new Grass("grass-" + i, pos));
        }

        for (int i = 0; i < config.trees; i++) {
            Vector2 pos = random.nextDouble() < 0.78
                ? getValidPositionInTerrain(Animal.MovementType.TERRESTRIAL, TerrainType.FOREST, 62, 82, 70, 1060, 70, 650)
                : getValidLandPosition(Animal.MovementType.TERRESTRIAL, 100, 1000, 80, 620, 62, 86);
            world.addPlant(new FruitTree("tree-" + i, pos));
        }

        for (int i = 0; i < config.rocks; i++) {
            Vector2 pos = getValidLandPosition(Animal.MovementType.TERRESTRIAL, 80, 1040, 80, 600, 34, 62);
            world.addObstacle(new Rock("rock-" + i, pos, null, true));
        }

        for (int i = 0; i < config.bushes; i++) {
            Vector2 pos = random.nextDouble() < 0.65
                ? getValidPositionInTerrain(Animal.MovementType.TERRESTRIAL, TerrainType.FOREST, 20, 35, 80, 1040, 80, 600)
                : getValidLandPosition(Animal.MovementType.TERRESTRIAL, 80, 1040, 80, 600, 20, 35);
            world.addBush(new Bush("bush-" + i, pos, null));
        }

        for (int i = 0; i < config.rabbits; i++)
            world.addAnimal(new Rabbit("rabbit-" + i, getValidLandPosition(Animal.MovementType.TERRESTRIAL, 80, 1040, 70, 650, 28, 44)));

        for (int i = 0; i < config.deer; i++)
            world.addAnimal(new Deer("deer-" + i, getValidLandPosition(Animal.MovementType.TERRESTRIAL, 100, 1000, 70, 650, 38, 56)));

        for (int i = 0; i < config.wolves; i++)
            world.addAnimal(new Wolf("wolf-" + i, getValidLandPosition(Animal.MovementType.TERRESTRIAL, 100, 1000, 70, 650, 42, 66)));

        for (int i = 0; i < config.elephants; i++)
            world.addAnimal(new Elephant("elephant-" + i, getValidLandPosition(Animal.MovementType.TERRESTRIAL, 120, 960, 80, 620, 62, 90)));

        for (int i = 0; i < config.tigers; i++)
            world.addAnimal(new Tiger("tiger-" + i, getValidLandPosition(Animal.MovementType.TERRESTRIAL, 100, 1000, 70, 650, 36, 55)));

        for (int i = 0; i < config.hunters; i++)
            world.addAnimal(new Hunter("hunter-" + i, getValidLandPosition(Animal.MovementType.TERRESTRIAL, 100, 1000, 70, 650, 30, 50)));

        for (int i = 0; i < config.fish; i++) {
            Vector2 pos = getValidPositionInTerrain(Animal.MovementType.AQUATIC, TerrainType.WATER, 10.0, 15.0, 480, 80, 300, 60);
            world.addAnimal(new Fish("fish-" + i, pos));
        }

        for (int i = 0; i < 20; i++) {
            Vector2 pos = getValidPositionInTerrain(Animal.MovementType.AQUATIC, TerrainType.WATER, 8.0, 10.0, 480, 80, 300, 60);
            world.addPlant(new Algae("algae-" + i, pos));
        }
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
            dummy = new Rabbit("dummy", pos);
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

    private TerrainZone createTerrainZone(String id, TerrainType terrainType, Vector2 center, double width, double height) {
        List<Vector2> points = new ArrayList<>();
        points.add(new Vector2(center.getX() - width * 0.5, center.getY() - height * 0.5));
        points.add(new Vector2(center.getX() + width * 0.5, center.getY() - height * 0.4));
        points.add(new Vector2(center.getX() + width * 0.5, center.getY() + height * 0.5));
        points.add(new Vector2(center.getX() - width * 0.5, center.getY() + height * 0.25));
        PolygonShape shape = new PolygonShape(points);
        double speedModifier = terrainType == TerrainType.FOREST ? 0.85 : 0.55;
        return new TerrainZone(id, center, shape, false, terrainType, speedModifier);
    }
}
