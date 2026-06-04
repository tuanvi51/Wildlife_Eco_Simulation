package core;

import entities.animals.Animal;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import simulation.SimulationEngine;
import view.Camera;
import view.FXRenderer;
import world.World;
import config.GameConfig;

public class FXGameLoop extends Application {
    private World world;
    private SimulationEngine simulationEngine;
    private FXRenderer renderer;
    private Camera camera;
    private Canvas canvas;
    private StackPane root;
    private AnimationTimer timer;
    private boolean simulationRunning = false;
    private SpawnConfig spawnConfig = new SpawnConfig();

    private double lastMouseX, lastMouseY;

    @Override
    public void start(Stage primaryStage) {
        canvas = new Canvas(1000, 700);
        renderer = new FXRenderer(canvas);
        camera = new Camera(GameConfig.WORLD_WIDTH / 2.0, GameConfig.WORLD_HEIGHT / 2.0, canvas);
        root = new StackPane(canvas);
        root.setStyle("-fx-background-color: #1f2a1f;");

        canvas.widthProperty().bind(root.widthProperty());
        canvas.heightProperty().bind(root.heightProperty());

        Scene scene = new Scene(root, 1000, 700);
        setupInput(scene);
        setupTimer();

        primaryStage.setTitle("Wild-Life Eco Simulation Engine (Optimized)");
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.setMaximized(true);
        primaryStage.show();

        showMenu();
    }

    private void setupInput(Scene scene) {
        scene.setOnKeyPressed(e -> {
            double moveSpeed = 30.0 / camera.getZoom();
            switch (e.getCode()) {
                case D:
                    renderer.toggleDebug();
                    break;
                case R:
                    showMenu();
                    break;
                case UP:
                    camera.move(0, -moveSpeed);
                    break;
                case DOWN:
                    camera.move(0, moveSpeed);
                    break;
                case LEFT:
                    camera.move(-moveSpeed, 0);
                    break;
                case RIGHT:
                    camera.move(moveSpeed, 0);
                    break;
                default:
                    break;
            }
        });

        canvas.setOnMousePressed(e -> {
            lastMouseX = e.getX();
            lastMouseY = e.getY();
        });

        canvas.setOnMouseDragged(e -> {
            if (e.getButton() == MouseButton.SECONDARY) {
                double dx = e.getX() - lastMouseX;
                double dy = e.getY() - lastMouseY;
                camera.move(-dx, -dy);
                lastMouseX = e.getX();
                lastMouseY = e.getY();
            }
        });

        canvas.setOnScroll(e -> {
            if (e.isControlDown()) {
                // Zoom with Ctrl + Scroll (Mouse wheel or touchpad)
                double zoomFactor = (e.getDeltaY() > 0) ? 1.1 : 0.9;
                camera.setZoom(camera.getZoom() * zoomFactor);
            } else {
                // Pan with touchpad scroll (two fingers)
                camera.move(-e.getDeltaX(), -e.getDeltaY());
            }
        });

        canvas.setOnZoom(e -> {
            // Native pinch-to-zoom on touchpad
            camera.setZoom(camera.getZoom() * e.getZoomFactor());
        });

        canvas.setOnMouseClicked(e -> {
            if (!simulationRunning || world == null || e.getButton() != MouseButton.PRIMARY)
                return;
            Animal selected = renderer.findAnimalAt(world, e.getX(), e.getY(), camera);
            renderer.setSelectedAnimal(selected);
        });
    }

    private void setupTimer() {
        timer = new AnimationTimer() {
            private long lastFrameTime = 0;

            @Override
            public void handle(long now) {
                if (!simulationRunning || world == null || simulationEngine == null)
                    return;

                if (lastFrameTime == 0) {
                    lastFrameTime = now;
                    return;
                }

                double deltaTime = (now - lastFrameTime) / 1_000_000_000.0;
                lastFrameTime = now;
                if (deltaTime > 0.05)
                    deltaTime = 0.05;

                simulationEngine.update(deltaTime);
                renderer.renderWorld(world, camera);
            }

            @Override
            public void stop() {
                super.stop();
                lastFrameTime = 0;
            }
        };
    }

    private void showMenu() {
        simulationRunning = false;
        if (timer != null)
            timer.stop();
        renderer.setSelectedAnimal(null);

        VBox menu = createMenu();
        root.getChildren().setAll(canvas, menu);
    }

    private VBox createMenu() {
        Spinner<Integer> rabbits = spinner(spawnConfig.rabbits, 0, 500);
        Spinner<Integer> deer = spinner(spawnConfig.deer, 0, 400);
        Spinner<Integer> wolves = spinner(spawnConfig.wolves, 0, 100);
        Spinner<Integer> elephants = spinner(spawnConfig.elephants, 0, 100);
        Spinner<Integer> tigers = spinner(spawnConfig.tigers, 0, 100);
        Spinner<Integer> hunters = spinner(spawnConfig.hunters, 0, 50);
        Spinner<Integer> fish = spinner(spawnConfig.fish, 0, 200);
        Spinner<Integer> grass = spinner(spawnConfig.grass, 0, 1000);
        Spinner<Integer> trees = spinner(spawnConfig.trees, 0, 300);
        Spinner<Integer> rocks = spinner(spawnConfig.rocks, 0, 300);
        Spinner<Integer> bushes = spinner(spawnConfig.bushes, 0, 200);
        Spinner<Integer> lakes = spinner(spawnConfig.lakes, 0, 10);
        Spinner<Integer> forests = spinner(spawnConfig.forests, 0, 15);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(8);
        grid.setAlignment(Pos.CENTER);
        addRow(grid, 0, "Rabbits", rabbits);
        addRow(grid, 1, "Deer", deer);
        addRow(grid, 2, "Wolves", wolves);
        addRow(grid, 3, "Elephants", elephants);
        addRow(grid, 4, "Tigers", tigers);
        addRow(grid, 5, "Hunters", hunters);
        addRow(grid, 6, "Fish", fish);
        addRow(grid, 7, "Grass", grass);
        addRow(grid, 8, "Trees", trees);
        addRow(grid, 9, "Rocks", rocks);
        addRow(grid, 10, "Bushes", bushes);
        addRow(grid, 11, "Lakes", lakes);
        addRow(grid, 12, "Forest Zones", forests);

        Button startButton = new Button("Start Simulation");
        startButton.setDefaultButton(true);
        startButton.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-padding: 8 24 8 24;");
        startButton.setOnAction(e -> {
            spawnConfig.rabbits = rabbits.getValue();
            spawnConfig.deer = deer.getValue();
            spawnConfig.wolves = wolves.getValue();
            spawnConfig.elephants = elephants.getValue();
            spawnConfig.tigers = tigers.getValue();
            spawnConfig.hunters = hunters.getValue();
            spawnConfig.fish = fish.getValue();
            spawnConfig.grass = grass.getValue();
            spawnConfig.trees = trees.getValue();
            spawnConfig.rocks = rocks.getValue();
            spawnConfig.bushes = bushes.getValue();
            spawnConfig.lakes = lakes.getValue();
            spawnConfig.forests = forests.getValue();
            startSimulation(spawnConfig);
        });

        Label title = new Label("Wild-Life Eco Simulation");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: white;");
        Label subtitle = new Label("Choose initial entities. Press R in game to return here.");
        subtitle.setStyle("-fx-font-size: 13px; -fx-text-fill: #d9e8d2;");

        VBox menu = new VBox(14, title, subtitle, grid, startButton);
        menu.setAlignment(Pos.CENTER);
        menu.setPadding(new Insets(20));
        menu.setMaxWidth(460);
        menu.setMaxHeight(680);
        menu.setStyle(
                "-fx-background-color: rgba(0, 0, 0, 0.82); -fx-background-radius: 16; -fx-border-color: #d7c65a; -fx-border-radius: 16;");
        return menu;
    }

    private Spinner<Integer> spinner(int value, int min, int max) {
        Spinner<Integer> spinner = new Spinner<>(min, max, Math.max(min, Math.min(max, value)));
        spinner.setEditable(true);
        spinner.setPrefWidth(110);
        return spinner;
    }

    private void addRow(GridPane grid, int row, String labelText, Spinner<Integer> spinner) {
        Label label = new Label(labelText + ":");
        label.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");
        grid.add(label, 0, row);
        grid.add(spinner, 1, row);
    }

    private void startSimulation(SpawnConfig config) {
        world = new World(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);
        simulationEngine = new SimulationEngine(world);
        camera.setConstraints(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);
        new WorldSpawner(world).populateWorld(config);
        renderer.setSelectedAnimal(null);
        simulationRunning = true;
        root.getChildren().setAll(canvas);
        renderer.renderWorld(world, camera);
        timer.start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
