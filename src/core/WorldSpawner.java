package core;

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
        // 1. Tạo địa hình và Hồ nước
        PolygonShape lakeShape = OrganicShapeFactory.createBlob(new Vector2(520, 330), 165, 54, 0.22, random);
        world.addLake(new Lake("lake-1", lakeShape.getCenter(), lakeShape, true, 2400));
        world.addTerrainZone(new TerrainZone("zone-lake", lakeShape.getCenter(), lakeShape, false, TerrainType.WATER, 0.45));

        world.addTerrainZone(createTerrainZone("zone-forest", TerrainType.FOREST, new Vector2(180, 170), 260, 180));
        world.addTerrainZone(createTerrainZone("zone-mud", TerrainType.MUD, new Vector2(720, 420), 220, 140));

        for (int i = 0; i < config.grass; i++)
            world.addPlant(new Grass("grass-" + i, getValidLandPosition(60, 880, 60, 580, 18)));

        for (int i = 0; i < config.trees; i++)
            world.addPlant(new FruitTree("tree-" + i, getValidLandPosition(100, 780, 120, 460, 62)));

        for (int i = 0; i < config.rocks; i++)
            world.addObstacle(new Rock("rock-" + i, getValidLandPosition(80, 820, 90, 520, 34), null, true));

        for (int i = 0; i < config.rabbits; i++)
            world.addAnimal(new Rabbit("rabbit-" + i, getValidLandPosition(120, 200, 450, 150, 28)));

        for (int i = 0; i < config.deer; i++)
            world.addAnimal(new Deer("deer-" + i, getValidLandPosition(200, 150, 250, 150, 38)));

        for (int i = 0; i < config.wolves; i++)
            world.addAnimal(new Wolf("wolf-" + i, getValidLandPosition(450, 150, 100, 100, 42)));

        for (int i = 0; i < config.elephants; i++)
            world.addAnimal(new Elephant("elephant-" + i, getValidLandPosition(700, 150, 200, 150, 62)));
    }

    // Hàm check bound nội bộ
    private Vector2 getValidLandPosition(double startX, int rangeX, double startY, int rangeY, double clearance) {
        int maxAttempts = 500;

        for (int attempts = 0; attempts < maxAttempts; attempts++) {
            double x = startX + random.nextInt(rangeX);
            double y = startY + random.nextInt(rangeY);
            Vector2 pos = new Vector2(x, y);

            if (!world.isPositionBlocked(pos, clearance)) {
                return pos;
            }
        }

        for (int attempts = 0; attempts < 1000; attempts++) {
            double x = clearance + random.nextDouble() * (world.getWidth() - clearance * 2);
            double y = clearance + random.nextDouble() * (world.getHeight() - clearance * 2);
            Vector2 pos = new Vector2(x, y);

            if (!world.isPositionBlocked(pos, clearance)) {
                return pos;
            }
        }

        Vector2 fallback = new Vector2(clearance, clearance);
        if (!world.isPositionBlocked(fallback, clearance)) {
            return fallback;
        }

        throw new IllegalStateException("Cannot find valid spawn position for clearance = " + clearance);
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
