package core;

import entities.animals.Deer;
import entities.animals.Elephant;
import entities.animals.Rabbit;
import entities.animals.Wolf;
import entities.plants.FruitTree;
import entities.plants.Grass;
import environment.Lake;
import environment.Rock;
import environment.TerrainType;
import environment.TerrainZone;
import geometry.OrganicShapeFactory;
import geometry.PolygonShape;
import geometry.Vector2;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import simulation.SimulationEngine;
import view.FXRenderer;
import world.World;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class FXGameLoop extends Application {
    private World world;
    private SimulationEngine simulationEngine;
    private FXRenderer renderer;
    private double viewScale = 0.9;

    @Override
    public void start(Stage primaryStage) {
        world = new World(1000, 700);
        simulationEngine = new SimulationEngine(world);
        setupWorldData();

        Canvas canvas = new Canvas(1000, 700);
        renderer = new FXRenderer(canvas);
        StackPane root = new StackPane(canvas);
        Scene scene = new Scene(root);

        scene.setOnKeyPressed(e -> {
            switch (e.getCode()) {
                case Z: viewScale = (viewScale < 1.2) ? 1.2 : 0.85; break;
                case D: renderer.toggleDebug(); break;
                default: break; 
            }
        });

        canvas.setOnMousePressed(e -> {
            double targetX = Math.max(10, Math.min(world.getWidth() - 10, e.getX() / viewScale));
            double targetY = Math.max(10, Math.min(world.getHeight() - 10, e.getY() / viewScale));
            Vector2 clickPos = new Vector2(targetX, targetY);

            if (e.getButton() == MouseButton.PRIMARY) {
                world.addPlant(new Grass("grass-click-" + System.nanoTime(), clickPos));
            } else if (e.getButton() == MouseButton.SECONDARY) {
                world.addObstacle(new Rock("rock-click-" + System.nanoTime(), clickPos, null, true));
            }
        });

        AnimationTimer timer = new AnimationTimer() {
            private long lastFrameTime = 0;

            @Override
            public void handle(long now) {
                if (lastFrameTime == 0) {
                    lastFrameTime = now;
                    return;
                }
                double deltaTime = (now - lastFrameTime) / 1_000_000_000.0;
                lastFrameTime = now;

                if (deltaTime > 0.05) deltaTime = 0.05;

                simulationEngine.update(deltaTime);
                renderer.renderWorld(world, viewScale);
            }
        };

        timer.start();

        primaryStage.setTitle("Wild-Life Eco Simulation Engine (Optimized)");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    private void setupWorldData() {
        Random random = new Random();
        
        PolygonShape lakeShape = OrganicShapeFactory.createBlob(new Vector2(520, 330), 165, 54, 0.22, random);
        world.addLake(new Lake("lake-1", lakeShape.getCenter(), lakeShape, true, 2400));
        world.addTerrainZone(new TerrainZone("zone-lake", lakeShape.getCenter(), lakeShape, false, TerrainType.WATER, 0.45));

        world.addTerrainZone(createTerrainZone("zone-forest", TerrainType.FOREST, new Vector2(180, 170), 260, 180));
        world.addTerrainZone(createTerrainZone("zone-mud", TerrainType.MUD, new Vector2(720, 420), 220, 140));

        for (int i = 0; i < 40; i++) world.addPlant(new Grass("grass-" + i, new Vector2(60 + random.nextInt(880), 60 + random.nextInt(580))));
        for (int i = 0; i < 5; i++) world.addPlant(new FruitTree("tree-" + i, new Vector2(100 + random.nextInt(780), 120 + random.nextInt(460))));
        for (int i = 0; i < 8; i++) world.addObstacle(new Rock("rock-" + i, new Vector2(80 + random.nextInt(820), 90 + random.nextInt(520)), null, true));
        for (int i = 0; i < 16; i++) world.addTreePosition(new Vector2(80 + random.nextInt(860), 80 + random.nextInt(520)));

        for (int i = 0; i < 6; i++) world.addAnimal(new Rabbit("rabbit-" + i, new Vector2(120 + random.nextInt(200), 450 + random.nextInt(150))));
        for (int i = 0; i < 4; i++) world.addAnimal(new Deer("deer-" + i, new Vector2(200 + random.nextInt(150), 250 + random.nextInt(150))));
        for (int i = 0; i < 2; i++) world.addAnimal(new Wolf("wolf-" + i, new Vector2(450 + random.nextInt(150), 100 + random.nextInt(100))));
        for (int i = 0; i < 2; i++) world.addAnimal(new Elephant("elephant-" + i, new Vector2(700 + random.nextInt(150), 200 + random.nextInt(150))));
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

    public static void main(String[] args) {
        launch(args);
    }
}