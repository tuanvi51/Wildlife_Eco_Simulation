package core;

import entities.animals.Animal;
import entities.animals.Deer;
import entities.animals.Elephant;
import entities.animals.Hunter;
import entities.animals.Rabbit;
import entities.animals.Tiger;
import entities.animals.Wolf;
import entities.plants.FruitTree;
import entities.plants.Grass;
import environment.Bush;
import environment.Rock;
import geometry.Vector2;
import javafx.animation.AnimationTimer;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;
import simulation.SimulationEngine;
import view.Camera;
import view.FXEnvironment3DRenderer;
import view.FXRenderer;
import world.World;
import util.SoundManager;
import util.SoundManager.SoundType;

public class FXGameLoop extends Application {
    private static final long TARGET_3D_RENDER_INTERVAL_NANOS = 33_333_333L;

    private static final MapPreset[] MAP_PRESETS = {
        new MapPreset("Compact 16:9", 1600, 900),
        new MapPreset("Balanced 16:9", 1920, 1080),
        new MapPreset("Default 16:9", 2400, 1350),
        new MapPreset("Large 16:9", 3200, 1800),
        new MapPreset("Huge 16:9", 3840, 2160)
    };

    private World world;
    private SimulationEngine simulationEngine;
    private FXRenderer renderer;
    private FXEnvironment3DRenderer environment3DRenderer;
    private Camera camera;
    private Canvas canvas;
    private StackPane root;
    private AnimationTimer timer;
    private boolean simulationRunning = false;
    private boolean render3D = false;
    private SpawnConfig spawnConfig = new SpawnConfig();
    private SpawnTool selectedSpawnTool;
    private HBox spawnToolbar;
    private Label spawnToolLabel;
    private Label speedLabel;
    private double simulationSpeed = 1.0;
    private int manualSpawnSequence;

    private double lastMouseX, lastMouseY;
    
    private java.util.List<MenuFirefly> menuFireflies;
    private java.util.List<MenuLeaf> menuLeaves;

    @Override
    public void start(Stage primaryStage) {
        SoundManager.init();
        SoundManager.playBGM();

        canvas = new Canvas(1000, 700);
        renderer = new FXRenderer(canvas);
        environment3DRenderer = new FXEnvironment3DRenderer();
        camera = new Camera(spawnConfig.worldWidth / 2.0, spawnConfig.worldHeight / 2.0, canvas);
        root = new StackPane(canvas);
        root.setFocusTraversable(true);
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #0a140a, #111a22);");

        canvas.widthProperty().bind(root.widthProperty());
        canvas.heightProperty().bind(root.heightProperty());
        environment3DRenderer.bindSize(root.widthProperty(), root.heightProperty());
        canvas.widthProperty().addListener((obs, oldValue, newValue) -> updateCameraConstraints());
        canvas.heightProperty().addListener((obs, oldValue, newValue) -> updateCameraConstraints());

        Scene scene = new Scene(root, 1000, 700);
        setupInput(scene);
        setupTimer();

        primaryStage.setTitle("Wild-Life Eco Simulation Engine (Optimized)");
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        placeStageOnPrimaryScreen(primaryStage);
        primaryStage.setAlwaysOnTop(true);
        primaryStage.show();
        Platform.runLater(() -> {
            primaryStage.requestFocus();
            primaryStage.toFront();
            root.requestFocus();
        });
        PauseTransition releaseAlwaysOnTop = new PauseTransition(Duration.seconds(1.2));
        releaseAlwaysOnTop.setOnFinished(e -> primaryStage.setAlwaysOnTop(false));
        releaseAlwaysOnTop.play();

        showMenu();
    }

    private void placeStageOnPrimaryScreen(Stage primaryStage) {
        Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
        double width = Math.min(1200, bounds.getWidth() - 80);
        double height = Math.min(800, bounds.getHeight() - 80);

        primaryStage.setWidth(width);
        primaryStage.setHeight(height);
        primaryStage.setX(bounds.getMinX() + (bounds.getWidth() - width) * 0.5);
        primaryStage.setY(bounds.getMinY() + (bounds.getHeight() - height) * 0.5);
    }

    private void setupInput(Scene scene) {
        scene.addEventFilter(MouseEvent.ANY, e -> {
            if (render3D) {
                canvas.setMouseTransparent(!isPointInsideHUD(e.getX(), e.getY()));
            } else {
                canvas.setMouseTransparent(false);
            }
        });

        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (!simulationRunning || !render3D) return;
            switch (e.getCode()) {
                case UP:
                    environment3DRenderer.panUp();
                    e.consume();
                    break;
                case DOWN:
                    environment3DRenderer.panDown();
                    e.consume();
                    break;
                case LEFT:
                    environment3DRenderer.panLeft();
                    e.consume();
                    break;
                case RIGHT:
                    environment3DRenderer.panRight();
                    e.consume();
                    break;
                default:
                    break;
            }
        });

        scene.setOnKeyPressed(e -> {
            double moveSpeed = 30.0 / camera.getZoom();
            switch (e.getCode()) {
                case D:
                    renderer.toggleDebug();
                    break;
                case V:
                    toggleRenderMode();
                    break;
                case ESCAPE:
                    if (render3D && environment3DRenderer.exitUnderwaterMap()) {
                        e.consume();
                    }
                    break;
                case DIGIT1:
                case NUMPAD1:
                    setSimulationSpeed(1.0);
                    break;
                case DIGIT2:
                case NUMPAD2:
                    setSimulationSpeed(2.0);
                    break;
                case DIGIT4:
                case NUMPAD4:
                    setSimulationSpeed(4.0);
                    break;
                case R:
                    showMenu();
                    break;
                case PLUS:
                case ADD:
                case EQUALS:
                    if (render3D) {
                        environment3DRenderer.zoomIn();
                    }
                    break;
                case MINUS:
                case SUBTRACT:
                    if (render3D) {
                        environment3DRenderer.zoomOut();
                    }
                    break;
                case DIGIT0:
                case NUMPAD0:
                    if (render3D) {
                        environment3DRenderer.resetCamera();
                    }
                    break;
                case UP:
                    if (!render3D) {
                        camera.move(0, -moveSpeed);
                    }
                    break;
                case DOWN:
                    if (!render3D) {
                        camera.move(0, moveSpeed);
                    }
                    break;
                case LEFT:
                    if (!render3D) {
                        camera.move(-moveSpeed, 0);
                    }
                    break;
                case RIGHT:
                    if (!render3D) {
                        camera.move(moveSpeed, 0);
                    }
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
                if (e.getDeltaY() == 0) return;
                double zoomFactor = (e.getDeltaY() > 0) ? 1.1 : 0.9;
                camera.zoomAt(e.getX(), e.getY(), zoomFactor);
            } else {
                camera.move(-e.getDeltaX(), -e.getDeltaY());
            }
        });

        canvas.setOnZoom(e -> {
            // Native pinch-to-zoom on touchpad
            camera.zoomAt(e.getX(), e.getY(), e.getZoomFactor());
        });

        canvas.setOnMouseClicked(e -> {
            if (!simulationRunning || world == null || e.getButton() != MouseButton.PRIMARY)
                return;
            if (renderer.isDeleteButtonAt(e.getX(), e.getY())) {
                Object selected = renderer.getSelectedEntity();
                if (world.removeEntity(selected)) {
                    SoundManager.playSFX(SoundType.UI_CLICK);
                    renderer.setSelectedEntity(null);
                    if (render3D) {
                        renderer.renderOnlyHUD(world);
                    } else {
                        renderer.renderWorld(world, camera);
                    }
                }
                return;
            }
            if (render3D) {
                // Ignore other 2D clicks in 3D mode if they happen to bubble up
                return;
            }
            if (selectedSpawnTool != null) {
                spawnSelectedEntity(e.getX(), e.getY());
                return;
            }
            Object selected = renderer.findEntityAt(world, e.getX(), e.getY(), camera);
            renderer.setSelectedEntity(selected);
            if (selected instanceof Animal) {
                SoundManager.playSFX(SoundType.UI_SELECT);
                Animal selectedAnimal = (Animal) selected;
                if (selectedAnimal.getCurrentState() != null) {
                    selectedAnimal.getCurrentState().triggerSoundOnSelection(selectedAnimal);
                }
            }
        });
    }

    private void setupTimer() {
        timer = new AnimationTimer() {
            private long lastFrameTime = 0;
            private long lastRenderTime = 0;

            @Override
            public void handle(long now) {
                if (!simulationRunning || world == null || simulationEngine == null) {
                    renderMenuBackground(now);
                    return;
                }

                if (lastFrameTime == 0) {
                    lastFrameTime = now;
                    return;
                }

                double deltaTime = (now - lastFrameTime) / 1_000_000_000.0;
                lastFrameTime = now;
                if (deltaTime > 0.05)
                    deltaTime = 0.05;

                simulationEngine.update(deltaTime * simulationSpeed);
                SoundManager.updateAmbientVolume(world.getElapsedTimeSeconds());
                if (!render3D || lastRenderTime == 0 || now - lastRenderTime >= TARGET_3D_RENDER_INTERVAL_NANOS) {
                    renderCurrentView();
                    lastRenderTime = now;
                }
            }

            @Override
            public void stop() {
                super.stop();
                lastFrameTime = 0;
                lastRenderTime = 0;
            }
        };
    }

    private void showMenu() {
        simulationRunning = false;
        if (timer != null) {
            timer.start();
        }
        renderer.setSelectedAnimal(null);
        selectedSpawnTool = null;
        updateSpawnToolLabel();

        VBox menu = createSettingsMenu();
        root.getChildren().setAll(canvas, menu);
        root.requestFocus();
    }

    private javafx.scene.image.ImageView createMenuBanner() {
        try {
            java.io.InputStream stream = FXRenderer.openResourceStream("/images/menu_banner.png");
            if (stream != null) {
                javafx.scene.image.Image bannerImg = new javafx.scene.image.Image(stream);
                stream.close();
                javafx.scene.image.ImageView bannerView = new javafx.scene.image.ImageView(bannerImg);
                bannerView.setViewport(new javafx.geometry.Rectangle2D(0, 262, 1024, 500));
                bannerView.setFitWidth(360);
                bannerView.setFitHeight(176);
                bannerView.setPreserveRatio(true);
                
                javafx.scene.shape.Rectangle clip = new javafx.scene.shape.Rectangle(360, 176);
                clip.setArcWidth(20);
                clip.setArcHeight(20);
                bannerView.setClip(clip);
                return bannerView;
            }
        } catch (Exception e) {
            System.err.println("Error loading menu banner image: " + e.getMessage());
        }
        return null;
    }

    private VBox createSettingsMenu() {
        ComboBox<MapPreset> mapSize = new ComboBox<>();
        mapSize.getItems().addAll(MAP_PRESETS);
        mapSize.setValue(findMapPreset(spawnConfig.worldWidth, spawnConfig.worldHeight));
        mapSize.setPrefWidth(280);
        
        String comboNormal = "-fx-background-color: #162216; -fx-border-color: #3b4e3b; -fx-border-width: 1.5; -fx-border-radius: 8; -fx-background-radius: 8; -fx-text-fill: white; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-padding: 6 12 6 12; -fx-cursor: hand;";
        String comboHover = "-fx-background-color: #223322; -fx-border-color: #d7c65a; -fx-border-width: 1.5; -fx-border-radius: 8; -fx-background-radius: 8; -fx-text-fill: white; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-padding: 6 12 6 12; -fx-cursor: hand;";
        mapSize.setStyle(comboNormal);
        mapSize.setOnMouseEntered(e -> mapSize.setStyle(comboHover));
        mapSize.setOnMouseExited(e -> mapSize.setStyle(comboNormal));

        ComboBox<String> renderModeCombo = new ComboBox<>();
        renderModeCombo.getItems().addAll("Basic Shapes", "Stylized 2D Vector", "Sprite Animation");
        if (renderer.getRenderMode() == view.FXRenderer.RenderMode.BASIC) {
            renderModeCombo.setValue("Basic Shapes");
        } else if (renderer.getRenderMode() == view.FXRenderer.RenderMode.SPRITE) {
            renderModeCombo.setValue("Sprite Animation");
        } else {
            renderModeCombo.setValue("Stylized 2D Vector");
        }
        renderModeCombo.setPrefWidth(280);
        renderModeCombo.setStyle(comboNormal);
        renderModeCombo.setOnMouseEntered(e -> renderModeCombo.setStyle(comboHover));
        renderModeCombo.setOnMouseExited(e -> renderModeCombo.setStyle(comboNormal));
        
        renderModeCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            if ("Basic Shapes".equals(newVal)) {
                renderer.setRenderMode(view.FXRenderer.RenderMode.BASIC);
            } else if ("Sprite Animation".equals(newVal)) {
                renderer.setRenderMode(view.FXRenderer.RenderMode.SPRITE);
            } else {
                renderer.setRenderMode(view.FXRenderer.RenderMode.STYLIZED);
            }
        });

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setAlignment(Pos.CENTER);
        addComboRow(grid, 0, "Map Size", mapSize);
        addComboRow(grid, 1, "Graphics Style", renderModeCombo);

        Button defaultButton = new Button("Default Mode");
        defaultButton.setDefaultButton(true);
        
        String btnDefaultNormal = "-fx-background-color: linear-gradient(to bottom, #d7c65a, #bca138); -fx-text-fill: #1a1505; -fx-background-radius: 10; -fx-cursor: hand; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 10 24 10 24; -fx-effect: dropshadow(three-pass-box, rgba(215, 198, 90, 0.35), 10, 0, 0, 3);";
        String btnDefaultHover = "-fx-background-color: linear-gradient(to bottom, #e3d36d, #ccb146); -fx-text-fill: #1a1505; -fx-background-radius: 10; -fx-cursor: hand; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 10 24 10 24; -fx-effect: dropshadow(three-pass-box, rgba(215, 198, 90, 0.55), 15, 0, 0, 4);";
        
        defaultButton.setStyle(btnDefaultNormal);
        defaultButton.setOnMouseEntered(e -> {
            defaultButton.setStyle(btnDefaultHover);
            defaultButton.setScaleX(1.04);
            defaultButton.setScaleY(1.04);
        });
        defaultButton.setOnMouseExited(e -> {
            defaultButton.setStyle(btnDefaultNormal);
            defaultButton.setScaleX(1.0);
            defaultButton.setScaleY(1.0);
        });
        
        defaultButton.setOnAction(e -> {
            SoundManager.playSFX(SoundType.UI_CLICK);
            applyMapSettings(mapSize);
            applyDefaultEntitySettings();
            startSimulation(spawnConfig);
        });

        Button advancedButton = new Button("Advanced Mode");
        String btnAdvancedNormal = "-fx-background-color: linear-gradient(to bottom, #2b3b2b, #1a241a); -fx-text-fill: #d9e8d2; -fx-background-radius: 10; -fx-cursor: hand; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 10 24 10 24; -fx-border-color: #3b4e3b; -fx-border-radius: 10; -fx-border-width: 1.5; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 6, 0, 0, 2);";
        String btnAdvancedHover = "-fx-background-color: linear-gradient(to bottom, #3b4e3b, #223022); -fx-text-fill: #ffffff; -fx-background-radius: 10; -fx-cursor: hand; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 10 24 10 24; -fx-border-color: #556c55; -fx-border-radius: 10; -fx-border-width: 1.5; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.45), 10, 0, 0, 3);";
        
        advancedButton.setStyle(btnAdvancedNormal);
        advancedButton.setOnMouseEntered(e -> {
            advancedButton.setStyle(btnAdvancedHover);
            advancedButton.setScaleX(1.04);
            advancedButton.setScaleY(1.04);
        });
        advancedButton.setOnMouseExited(e -> {
            advancedButton.setStyle(btnAdvancedNormal);
            advancedButton.setScaleX(1.0);
            advancedButton.setScaleY(1.0);
        });
        
        advancedButton.setOnAction(e -> {
            SoundManager.playSFX(SoundType.UI_CLICK);
            applyMapSettings(mapSize);
            root.getChildren().setAll(canvas, createAdvancedMenu());
        });

        GridPane actions = new GridPane();
        actions.setHgap(16);
        actions.setAlignment(Pos.CENTER);
        actions.add(defaultButton, 0, 0);
        actions.add(advancedButton, 1, 0);

        Label title = new Label("🌿 Wild-Life Eco Simulation");
        title.setStyle("-fx-font-family: 'Outfit', 'Segoe UI', sans-serif; -fx-font-size: 30px; -fx-font-weight: 900; -fx-text-fill: linear-gradient(to bottom, #ffffff 30%, #d7c65a 100%); -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.5), 8, 0, 0, 3);");
        Label subtitle = new Label("Choose map settings and simulation mode.");
        subtitle.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-text-fill: #a5d6a7; -fx-opacity: 0.85;");

        VBox menu = menuBox(title, subtitle, grid, actions);
        javafx.scene.image.ImageView banner = createMenuBanner();
        if (banner != null) {
            menu.getChildren().add(0, banner);
        }
        menu.setMaxWidth(520);
        menu.setMaxHeight(550);
        return menu;
    }

    private VBox createAdvancedMenu() {
        Slider rabbits = slider(spawnConfig.rabbits, 0, 500, 5);
        Slider deer = slider(spawnConfig.deer, 0, 400, 4);
        Slider wolves = slider(spawnConfig.wolves, 0, 100, 1);
        Slider elephants = slider(spawnConfig.elephants, 0, 100, 1);
        Slider tigers = slider(spawnConfig.tigers, 0, 100, 1);
        Slider hunters = slider(spawnConfig.hunters, 0, 1, 1);
        Slider fish = slider(spawnConfig.fish, 0, 40, 1);
        Slider grass = slider(spawnConfig.grass, 0, 1000, 10);
        Slider trees = slider(spawnConfig.trees, 0, 300, 5);
        Slider rocks = slider(spawnConfig.rocks, 0, 300, 5);
        Slider bushes = slider(spawnConfig.bushes, 0, 200, 5);
        Slider lakes = slider(spawnConfig.lakes, 0, 10, 1);
        Slider forests = slider(spawnConfig.forests, 0, 15, 1);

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

        Button backButton = new Button("Back");
        String btnAdvancedNormal = "-fx-background-color: linear-gradient(to bottom, #2b3b2b, #1a241a); -fx-text-fill: #d9e8d2; -fx-background-radius: 10; -fx-cursor: hand; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 10 24 10 24; -fx-border-color: #3b4e3b; -fx-border-radius: 10; -fx-border-width: 1.5; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 6, 0, 0, 2);";
        String btnAdvancedHover = "-fx-background-color: linear-gradient(to bottom, #3b4e3b, #223022); -fx-text-fill: #ffffff; -fx-background-radius: 10; -fx-cursor: hand; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 10 24 10 24; -fx-border-color: #556c55; -fx-border-radius: 10; -fx-border-width: 1.5; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.45), 10, 0, 0, 3);";
        
        backButton.setStyle(btnAdvancedNormal);
        backButton.setOnMouseEntered(e -> {
            backButton.setStyle(btnAdvancedHover);
            backButton.setScaleX(1.04);
            backButton.setScaleY(1.04);
        });
        backButton.setOnMouseExited(e -> {
            backButton.setStyle(btnAdvancedNormal);
            backButton.setScaleX(1.0);
            backButton.setScaleY(1.0);
        });
        backButton.setOnAction(e -> {
            SoundManager.playSFX(SoundType.UI_CLICK);
            root.getChildren().setAll(canvas, createSettingsMenu());
        });

        Button startButton = new Button("Start Simulation");
        startButton.setDefaultButton(true);
        String btnDefaultNormal = "-fx-background-color: linear-gradient(to bottom, #d7c65a, #bca138); -fx-text-fill: #1a1505; -fx-background-radius: 10; -fx-cursor: hand; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 10 24 10 24; -fx-effect: dropshadow(three-pass-box, rgba(215, 198, 90, 0.35), 10, 0, 0, 3);";
        String btnDefaultHover = "-fx-background-color: linear-gradient(to bottom, #e3d36d, #ccb146); -fx-text-fill: #1a1505; -fx-background-radius: 10; -fx-cursor: hand; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 10 24 10 24; -fx-effect: dropshadow(three-pass-box, rgba(215, 198, 90, 0.55), 15, 0, 0, 4);";
        
        startButton.setStyle(btnDefaultNormal);
        startButton.setOnMouseEntered(e -> {
            startButton.setStyle(btnDefaultHover);
            startButton.setScaleX(1.04);
            startButton.setScaleY(1.04);
        });
        startButton.setOnMouseExited(e -> {
            startButton.setStyle(btnDefaultNormal);
            startButton.setScaleX(1.0);
            startButton.setScaleY(1.0);
        });
        startButton.setOnAction(e -> {
            SoundManager.playSFX(SoundType.UI_CLICK);
            spawnConfig.rabbits = sliderValue(rabbits);
            spawnConfig.deer = sliderValue(deer);
            spawnConfig.wolves = sliderValue(wolves);
            spawnConfig.elephants = sliderValue(elephants);
            spawnConfig.tigers = sliderValue(tigers);
            spawnConfig.hunters = sliderValue(hunters);
            spawnConfig.fish = sliderValue(fish);
            spawnConfig.grass = sliderValue(grass);
            spawnConfig.trees = sliderValue(trees);
            spawnConfig.rocks = sliderValue(rocks);
            spawnConfig.bushes = sliderValue(bushes);
            spawnConfig.lakes = sliderValue(lakes);
            spawnConfig.forests = sliderValue(forests);
            startSimulation(spawnConfig);
        });

        GridPane actions = new GridPane();
        actions.setHgap(16);
        actions.setAlignment(Pos.CENTER);
        actions.add(backButton, 0, 0);
        actions.add(startButton, 1, 0);

        Label title = new Label("⚙️ Advanced Setup");
        title.setStyle("-fx-font-family: 'Outfit', 'Segoe UI', sans-serif; -fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: linear-gradient(to bottom, #ffffff 40%, #d7c65a 100%); -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.5), 6, 0, 0, 2);");
        Label subtitle = new Label("Fine-tune entity spawns. Press [R] in game to return here.");
        subtitle.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; -fx-text-fill: #a5d6a7; -fx-opacity: 0.85;");

        VBox menu = menuBox(title, subtitle, grid, actions);
        javafx.scene.image.ImageView banner = createMenuBanner();
        if (banner != null) {
            menu.getChildren().add(0, banner);
        }
        menu.setMaxWidth(620);
        menu.setMaxHeight(950);
        return menu;
    }

    private VBox menuBox(Label title, Label subtitle, GridPane grid, GridPane actions) {
        VBox menu = new VBox(16, title, subtitle, grid, actions);
        menu.setAlignment(Pos.CENTER);
        menu.setPadding(new Insets(28));
        menu.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, rgba(20, 32, 20, 0.93), rgba(10, 16, 10, 0.97)); " +
                "-fx-background-radius: 22; " +
                "-fx-border-color: linear-gradient(to bottom, #d7c65a, rgba(215, 198, 90, 0.15)); " +
                "-fx-border-radius: 22; " +
                "-fx-border-width: 1.8; " +
                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.75), 24, 0, 0, 10);");
        return menu;
    }

    private void applyMapSettings(ComboBox<MapPreset> mapSize) {
        MapPreset preset = mapSize.getValue();
        if (preset == null) preset = MAP_PRESETS[2];
        spawnConfig.worldWidth = preset.width;
        spawnConfig.worldHeight = preset.height;
    }

    private void applyDefaultEntitySettings() {
        SpawnConfig defaults = new SpawnConfig();
        int width = spawnConfig.worldWidth;
        int height = spawnConfig.worldHeight;

        spawnConfig = defaults;
        spawnConfig.worldWidth = width;
        spawnConfig.worldHeight = height;
    }

    private Slider slider(int value, int min, int max, int tickUnit) {
        Slider slider = new Slider(min, max, Math.max(min, Math.min(max, value)));
        slider.setBlockIncrement(tickUnit);
        slider.setMajorTickUnit(tickUnit);
        slider.setMinorTickCount(0);
        slider.setSnapToTicks(true);
        slider.setShowTickMarks(false);
        slider.setShowTickLabels(false);
        slider.setPrefWidth(280);
        return slider;
    }

    private int sliderValue(Slider slider) {
        return (int)Math.round(slider.getValue());
    }

    private String spawnToolButtonStyle(boolean selected) {
        String base = "-fx-font-size: 11px; -fx-font-weight: bold;";
        if (!selected) {
            return base + " -fx-background-color: #e8eadb; -fx-text-fill: #1d2a1d;";
        }
        return base + " -fx-background-color: #d7c65a; -fx-text-fill: #121812;";
    }

    private MapPreset findMapPreset(int width, int height) {
        for (MapPreset preset : MAP_PRESETS) {
            if (preset.width == width && preset.height == height) return preset;
        }
        return MAP_PRESETS[2];
    }

    private void addComboRow(GridPane grid, int row, String labelText, ComboBox<?> comboBox) {
        Label label = new Label(labelText + ":");
        label.setStyle("-fx-text-fill: #e8eade; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-weight: bold; -fx-font-size: 14px;");
        grid.add(label, 0, row);
        grid.add(comboBox, 1, row);
    }

    private void addRow(GridPane grid, int row, String labelText, Slider slider) {
        Label label = new Label(labelText + ":");
        label.setStyle("-fx-text-fill: #e8eade; -fx-font-family: 'Segoe UI', sans-serif; -fx-font-weight: bold; -fx-font-size: 13px;");
        
        Label value = new Label(String.valueOf(sliderValue(slider)));
        value.setMinWidth(48);
        value.setAlignment(Pos.CENTER);
        value.setStyle(
            "-fx-text-fill: #d7c65a; " +
            "-fx-font-family: 'Consolas', monospace; " +
            "-fx-font-weight: bold; " +
            "-fx-font-size: 13px; " +
            "-fx-background-color: #162216; " +
            "-fx-background-radius: 4; " +
            "-fx-padding: 3 8 3 8; " +
            "-fx-border-color: #2b3b2b; " +
            "-fx-border-radius: 4; " +
            "-fx-border-width: 1;");
            
        slider.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");
        slider.valueProperty().addListener((obs, oldValue, newValue) -> value.setText(String.valueOf(sliderValue(slider))));
        
        grid.add(label, 0, row);
        grid.add(slider, 1, row);
        grid.add(value, 2, row);
    }

    private void startSimulation(SpawnConfig config) {
        render3D = false;
        world = new World(config.worldWidth, config.worldHeight);
        simulationEngine = new SimulationEngine(world);
        camera.setZoom(0.01); // Reset zoom to force auto-scale in updateCameraConstraints
        updateCameraConstraints();
        camera.focusOn(new geometry.Vector2(config.worldWidth / 2.0, config.worldHeight / 2.0));

        new WorldSpawner(world).populateWorld(config);
        renderer.setSelectedAnimal(null);
        environment3DRenderer.resetCamera();
        simulationRunning = true;
        setSimulationSpeed(1.0);
        selectedSpawnTool = null;
        spawnToolbar = createSpawnToolbar();
        showSimulationView();
        renderCurrentView();
        root.requestFocus();
        timer.start();
    }

    private void toggleRenderMode() {
        if (!simulationRunning || world == null) return;
        render3D = !render3D;
        showSimulationView();
        renderCurrentView();
        root.requestFocus();
    }

    private void showSimulationView() {
        if (render3D) {
            root.getChildren().setAll(environment3DRenderer.getView(), canvas);
        } else {
            root.getChildren().setAll(canvas, spawnToolbar);
        }
    }

    private void renderCurrentView() {
        if (render3D) {
            environment3DRenderer.renderWorld(world);
            renderer.renderOnlyHUD(world);
        } else {
            renderer.renderWorld(world, camera);
        }
    }

    private HBox createSpawnToolbar() {
        HBox toolbar = new HBox(8);
        toolbar.setAlignment(Pos.TOP_CENTER);
        toolbar.setPadding(new Insets(10));
        toolbar.setMaxHeight(54);
        toolbar.setStyle("-fx-background-color: rgba(0, 0, 0, 0.62);");

        for (SpawnTool tool : SpawnTool.values()) {
            Button button = new Button(tool.label);
            button.setMinSize(44, 34);
            button.setFocusTraversable(false);
            button.setUserData(tool);
            button.setStyle(spawnToolButtonStyle(false));
            button.setOnAction(e -> {
                SoundManager.playSFX(SoundType.UI_CLICK);
                selectedSpawnTool = selectedSpawnTool == tool ? null : tool;
                updateSpawnToolLabel();
            });
            toolbar.getChildren().add(button);
        }

        Label speedTitle = new Label("Speed");
        speedTitle.setStyle("-fx-text-fill: #d9e8d2; -fx-font-size: 12px; -fx-padding: 8 0 0 12;");
        toolbar.getChildren().add(speedTitle);

        double[] speeds = {1.0, 2.0, 4.0};
        for (double speed : speeds) {
            Button button = new Button(formatSpeed(speed));
            button.setMinSize(42, 34);
            button.setFocusTraversable(false);
            button.setUserData(Double.valueOf(speed));
            button.setStyle(speedButtonStyle(speed == simulationSpeed));
            button.setOnAction(e -> {
                SoundManager.playSFX(SoundType.UI_CLICK);
                setSimulationSpeed(speed);
            });
            toolbar.getChildren().add(button);
        }

        speedLabel = new Label();
        speedLabel.setStyle("-fx-text-fill: white; -fx-font-size: 12px; -fx-padding: 8 0 0 0;");
        toolbar.getChildren().add(speedLabel);

        spawnToolLabel = new Label();
        spawnToolLabel.setStyle("-fx-text-fill: white; -fx-font-size: 12px; -fx-padding: 8 0 0 8;");
        toolbar.getChildren().add(spawnToolLabel);
        StackPane.setAlignment(toolbar, Pos.TOP_CENTER);
        updateSpawnToolLabel();
        return toolbar;
    }

    private void setSimulationSpeed(double speed) {
        simulationSpeed = Math.max(1.0, Math.min(4.0, speed));
        updateSpeedControls();
    }

    private String formatSpeed(double speed) {
        return String.format("%.0fx", speed);
    }

    private String speedButtonStyle(boolean selected) {
        String base = "-fx-font-size: 11px; -fx-font-weight: bold;";
        if (!selected) {
            return base + " -fx-background-color: #d4d9e3; -fx-text-fill: #182033;";
        }
        return base + " -fx-background-color: #7fc8ff; -fx-text-fill: #08131f;";
    }

    private void updateSpeedControls() {
        if (speedLabel != null) {
            speedLabel.setText(formatSpeed(simulationSpeed));
        }
        if (spawnToolbar == null) return;
        for (javafx.scene.Node node : spawnToolbar.getChildren()) {
            if (node instanceof Button && node.getUserData() instanceof Double) {
                double speed = ((Double) node.getUserData()).doubleValue();
                node.setStyle(speedButtonStyle(speed == simulationSpeed));
            }
        }
    }

    private void updateSpawnToolLabel() {
        if (spawnToolLabel == null) return;
        String text = selectedSpawnTool == null
            ? "Select a tile, then click the map to spawn"
            : "Selected: " + selectedSpawnTool.label;
        spawnToolLabel.setText(text);
        if (spawnToolbar != null) {
            for (javafx.scene.Node node : spawnToolbar.getChildren()) {
                if (node instanceof Button && node.getUserData() instanceof SpawnTool) {
                    SpawnTool tool = (SpawnTool) node.getUserData();
                    node.setStyle(spawnToolButtonStyle(tool == selectedSpawnTool));
                }
            }
        }
    }

    private void spawnSelectedEntity(double screenX, double screenY) {
        if (selectedSpawnTool == null || world == null) return;
        Vector2 pos = camera.screenToWorld(screenX, screenY);

        switch (selectedSpawnTool) {
            case RABBIT:
                world.addAnimal(new Rabbit(nextManualId("rabbit"), pos));
                break;
            case DEER:
                world.addAnimal(new Deer(nextManualId("deer"), pos));
                break;
            case WOLF:
                world.addAnimal(new Wolf(nextManualId("wolf"), pos));
                break;
            case ELEPHANT:
                world.addAnimal(new Elephant(nextManualId("elephant"), pos));
                break;
            case TIGER:
                world.addAnimal(new Tiger(nextManualId("tiger"), pos));
                break;
            case HUNTER:
                world.addAnimal(new Hunter(nextManualId("hunter"), pos));
                break;
            case GRASS:
                world.addPlant(new Grass(nextManualId("grass"), pos));
                break;
            case TREE:
                world.addPlant(new FruitTree(nextManualId("tree"), pos));
                break;
            case ROCK:
                world.addObstacle(new Rock(nextManualId("rock"), pos, null, true));
                break;
            case BUSH:
                world.addBush(new Bush(nextManualId("bush"), pos, null));
                break;
            default:
                break;
        }
        SoundManager.playSFX(SoundType.REPRODUCE_POP);
    }

    private String nextManualId(String prefix) {
        return "manual-" + prefix + "-" + (++manualSpawnSequence);
    }

    private void updateCameraConstraints() {
        if (camera != null) {
            double width = world != null ? world.getWidth() : spawnConfig.worldWidth;
            double height = world != null ? world.getHeight() : spawnConfig.worldHeight;
            camera.setConstraints(width, height);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }

    private static class MapPreset {
        private final String name;
        private final int width;
        private final int height;

        private MapPreset(String name, int width, int height) {
            this.name = name;
            this.width = width;
            this.height = height;
        }

        @Override
        public String toString() {
            return name + " (" + width + " x " + height + ")";
        }
    }

    private enum SpawnTool {
        RABBIT("Rabbit"),
        DEER("Deer"),
        WOLF("Wolf"),
        ELEPHANT("Elephant"),
        TIGER("Tiger"),
        HUNTER("Hunter"),
        GRASS("Grass"),
        TREE("Tree"),
        ROCK("Rock"),
        BUSH("Bush");

        private final String label;

        SpawnTool(String label) {
            this.label = label;
        }
    }

    private boolean isPointInsideHUD(double x, double y) {
        if (renderer.getSelectedEntity() == null) return false;
        double panelW = 300;
        double panelH = renderer.getSelectedPanelHeight();
        double panelX = canvas.getWidth() - panelW - 16;
        double panelY = 16;
        if (panelX < 380) panelX = Math.max(16, canvas.getWidth() - panelW - 16);
        return x >= panelX && x <= panelX + panelW && y >= panelY && y <= panelY + panelH;
    }

    private void renderMenuBackground(long now) {
        javafx.scene.canvas.GraphicsContext gc = canvas.getGraphicsContext2D();
        double w = canvas.getWidth();
        double h = canvas.getHeight();
        
        // Draw deep forest gradient background
        gc.setFill(new javafx.scene.paint.LinearGradient(
            0, 0, 0, h, false, javafx.scene.paint.CycleMethod.NO_CYCLE,
            new javafx.scene.paint.Stop(0, javafx.scene.paint.Color.rgb(10, 18, 10)),
            new javafx.scene.paint.Stop(1, javafx.scene.paint.Color.rgb(15, 22, 28))
        ));
        gc.fillRect(0, 0, w, h);
        
        // Draw swaying ambient forest trees on the sides
        drawAmbientMenuTree(gc, 80, h, 280, now, 0.0);
        drawAmbientMenuTree(gc, 160, h, 200, now, 1.5);
        drawAmbientMenuTree(gc, w - 80, h, 290, now, 0.7);
        drawAmbientMenuTree(gc, w - 160, h, 210, now, 2.2);
        
        // Draw fireflies
        if (menuFireflies == null) {
            menuFireflies = new java.util.ArrayList<>();
            for (int i = 0; i < 25; i++) {
                menuFireflies.add(new MenuFirefly(Math.random() * w, h * 0.2 + Math.random() * h * 0.8));
            }
        }
        for (MenuFirefly f : menuFireflies) {
            f.update(w, h);
            f.draw(gc, now);
        }
        
        // Draw leaves
        if (menuLeaves == null) {
            menuLeaves = new java.util.ArrayList<>();
            for (int i = 0; i < 12; i++) {
                menuLeaves.add(new MenuLeaf(Math.random() * w, -50 - Math.random() * h));
            }
        }
        for (MenuLeaf l : menuLeaves) {
            l.update(w, h);
            l.draw(gc);
        }
    }

    private void drawAmbientMenuTree(javafx.scene.canvas.GraphicsContext gc, double x, double baseY, double height, long now, double phase) {
        double sway = Math.sin(now * 0.0000000015 + phase) * 8.0;
        
        // Draw trunk
        gc.setStroke(javafx.scene.paint.Color.rgb(12, 20, 12));
        gc.setLineWidth(height * 0.05);
        gc.strokeLine(x, baseY, x + sway * 0.3, baseY - height);
        
        // Draw foliage layers (overlapping ovals with translucent green)
        gc.setFill(javafx.scene.paint.Color.rgb(20, 35, 20, 0.72));
        gc.fillOval(x - height * 0.35 + sway, baseY - height - height * 0.15, height * 0.7, height * 0.7);
        gc.setFill(javafx.scene.paint.Color.rgb(26, 44, 26, 0.62));
        gc.fillOval(x - height * 0.25 + sway * 1.2, baseY - height - height * 0.05, height * 0.5, height * 0.5);
    }

    private static class MenuFirefly {
        double x, y;
        double speedY;
        double driftSpeed;
        double size;
        double phase;

        MenuFirefly(double x, double y) {
            this.x = x;
            this.y = y;
            this.speedY = 15.0 + Math.random() * 25.0; // pixels per second
            this.driftSpeed = 0.5 + Math.random() * 1.5;
            this.size = 2.0 + Math.random() * 3.5;
            this.phase = Math.random() * Math.PI * 2;
        }

        void update(double w, double h) {
            y -= speedY * 0.016; // assuming 60fps
            x += Math.sin(y * 0.01 + phase) * 0.4;
            if (y < -20) {
                y = h + 20;
                x = Math.random() * w;
            }
        }

        void draw(javafx.scene.canvas.GraphicsContext gc, long now) {
            double rawPulse = 0.5 + 0.5 * Math.sin(now * 0.000000003 + phase);
            double pulse = Math.max(0.0, Math.min(1.0, rawPulse));
            gc.setFill(javafx.scene.paint.Color.rgb(215, 198, 90, 0.25 * pulse));
            gc.fillOval(x - size * 2, y - size * 2, size * 4, size * 4);
            gc.setFill(javafx.scene.paint.Color.rgb(255, 235, 120, 0.75 * pulse));
            gc.fillOval(x - size * 0.5, y - size * 0.5, size, size);
        }
    }

    private static class MenuLeaf {
        double x, y;
        double speedY;
        double speedX;
        double rot;
        double rotSpeed;
        double size;

        MenuLeaf(double x, double y) {
            this.x = x;
            this.y = y;
            this.speedY = 30.0 + Math.random() * 40.0;
            this.speedX = -10.0 + Math.random() * 20.0;
            this.rot = Math.random() * 360;
            this.rotSpeed = -90.0 + Math.random() * 180.0;
            this.size = 6.0 + Math.random() * 6.0;
        }

        void update(double w, double h) {
            y += speedY * 0.016;
            x += speedX * 0.016 + Math.sin(y * 0.02) * 0.5;
            rot += rotSpeed * 0.016;
            if (y > h + 20 || x < -20 || x > w + 20) {
                y = -30;
                x = Math.random() * w;
                speedY = 30.0 + Math.random() * 40.0;
                speedX = -10.0 + Math.random() * 20.0;
            }
        }

        void draw(javafx.scene.canvas.GraphicsContext gc) {
            gc.save();
            gc.translate(x, y);
            gc.rotate(rot);
            gc.setFill(javafx.scene.paint.Color.rgb(50, 100, 50, 0.45)); // translucent forest green leaf
            gc.fillOval(-size * 0.7, -size * 0.3, size * 1.4, size * 0.6);
            gc.restore();
        }
    }
}
