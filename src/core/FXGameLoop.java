package core;

import entities.plants.Grass;
import environment.Rock;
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

public class FXGameLoop extends Application {
    private World world;
    private SimulationEngine simulationEngine;
    private FXRenderer renderer;
    private double viewScale = 0.9;

    @Override
    public void start(Stage primaryStage) {
        world = new World(1000, 700);
        simulationEngine = new SimulationEngine(world);

        WorldSpawner spawner = new WorldSpawner(world);
        spawner.populateWorld();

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
                double grassClearance = 8;

                if (!world.isPositionBlocked(clickPos, grassClearance)) {
                    world.addPlant(new Grass("grass-click-" + System.nanoTime(), clickPos));
                }

            } else if (e.getButton() == MouseButton.SECONDARY) {
                double rockClearance = 16;

                if (!world.isPositionBlocked(clickPos, rockClearance)) {
                    world.addObstacle(new Rock("rock-click-" + System.nanoTime(), clickPos, null, true));
                }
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


    public static void main(String[] args) {
        launch(args);
    }
}