package view;

import entities.animals.Animal;
import entities.animals.AnimalState;
import entities.animals.Carnivore;
import entities.animals.Deer;
import entities.animals.DeadAnimal;
import entities.animals.Elephant;
import entities.animals.Fish;
import entities.animals.Hunter;
import entities.animals.Rabbit;
import entities.animals.Tiger;
import entities.animals.Wolf;
import entities.Entity;
import entities.plants.Algae;
import entities.plants.Plant;
import environment.Bush;
import environment.Lake;
import environment.Rock;
import environment.TerrainType;
import environment.TerrainZone;
import geometry.Bounds;
import geometry.GeometryUtils;
import geometry.PolygonShape;
import geometry.Vector2;
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.PauseTransition;
import javafx.animation.TranslateTransition;
import javafx.beans.property.ReadOnlyDoubleProperty;
import javafx.scene.AmbientLight;
import javafx.scene.Cursor;
import javafx.scene.DepthTest;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.PerspectiveCamera;
import javafx.scene.PointLight;
import javafx.scene.SceneAntialiasing;
import javafx.scene.SubScene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Box;
import javafx.scene.shape.CullFace;
import javafx.scene.shape.MeshView;
import javafx.scene.shape.Sphere;
import javafx.scene.shape.TriangleMesh;
import javafx.scene.transform.Rotate;
import javafx.util.Duration;
import world.World;

import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class FXEnvironment3DRenderer {
    private static final double GROUND_THICKNESS = 48.0;
    private static final double CLIFF_TOP_Y = -0.18;
    private static final double CLIFF_BOTTOM_Y = 54.0;
    private static final double DEFAULT_MAP_SCALE = 1.12;
    private static final double MIN_ZOOM_PERCENT = 0.0;
    private static final double MAX_ZOOM_PERCENT = 100.0;
    private static final double DEFAULT_ZOOM_PERCENT = 0.0;
    private static final double CAMERA_NEAR_CLIP = 2.0;
    private static final double CAMERA_FAR_CLIP = 12000.0;
    private static final double DEFAULT_CAMERA_DISTANCE = -890.0;
    private static final double MIN_FIELD_OF_VIEW = 4.5;
    private static final double MAX_FIELD_OF_VIEW = 68.0;
    private static final double FIT_CAMERA_PADDING = 1.06;
    private static final double MIN_CLOSE_CAMERA_DISTANCE = 240.0;
    private static final double MAX_CLOSE_CAMERA_DISTANCE = 760.0;
    private static final double CLOSE_CAMERA_DISTANCE_RATIO = 0.18;
    private static final double DEFAULT_CAMERA_PITCH = -58.0;
    private static final double FIT_CAMERA_PITCH = -68.0;
    private static final double FIT_CAMERA_SCREEN_X = 0.0;
    private static final double FIT_CAMERA_SCREEN_Y = -280.0;
    private static final double MIN_CAMERA_PITCH = -88.0;
    private static final double MAX_CAMERA_PITCH = -6.0;
    private static final double MOUSE_YAW_SENSITIVITY = 0.28;
    private static final double MOUSE_PITCH_SENSITIVITY = 0.22;
    private static final double KEY_CAMERA_STEP = 34.0;
    private static final double SURFACE_WORLD_SPACING_SCALE = 1.32;
    private static final double SURFACE_ANIMAL_VISUAL_SCALE = 0.56;
    private static final double SURFACE_ROCK_VISUAL_SCALE = 0.42;
    private static final double SURFACE_BUSH_VISUAL_SCALE = 0.72;
    private static final double SURFACE_GRASS_VISUAL_SCALE = 0.72;
    private static final double UNDERWATER_FISH_VISUAL_SCALE = 3.15;
    private static final double SURFACE_FISH_CORPSE_VISUAL_SCALE = 0.92;
    private static final double UNDERWATER_FISH_CORPSE_BOTTOM_Y = -9.0;
    private static final double FISH_MIN_SWIM_Y = -164.0;
    private static final double FISH_MAX_SWIM_Y = -8.0;
    private static final double ALGAE_BOTTOM_Y = -1.4;
    private static final double ALGAE_VISUAL_SCALE = 2.15;
    private static final double UNDERWATER_MAP_SCALE_RATIO = 0.64;
    private static final double MAX_UNDERWATER_MAP_SCALE = 3.35;
    private static final double UNDERWATER_FIT_CAMERA_PADDING = 1.10;
    private static final double UNDERWATER_CLOSE_CAMERA_DISTANCE_RATIO = 0.24;
    private static final double MIN_UNDERWATER_CLOSE_CAMERA_DISTANCE = 120.0;
    private static final double MAX_UNDERWATER_CLOSE_CAMERA_DISTANCE = 520.0;
    private static final double UNDERWATER_FIT_CAMERA_PITCH = -58.0;
    private static final double UNDERWATER_FIT_CAMERA_SCREEN_X = 0.0;
    private static final double UNDERWATER_FIT_CAMERA_SCREEN_Y = -35.0;
    private static final double UNDERWATER_DOME_CENTER_Y = 120.0;
    private static final double UNDERWATER_DOME_PADDING = 360.0;
    private static final double CHASE_VISUAL_MIN_EDGE_GAP = 22.0;
    private static final double SURFACE_POSITION_SMOOTHING = 8.5;
    private static final double SURFACE_YAW_SMOOTHING = 11.0;
    private static final double GAIT_BLEND_SMOOTHING = 7.0;
    private static final double HEAD_POSE_SMOOTHING = 9.0;
    private static final double CORPSE_ROLL_SECONDS = 0.65;
    private static final double CORPSE_FADE_SECONDS = 1.25;
    private static final String FRONT_LEG_TAG = "leg:front";
    private static final String HIND_LEG_TAG = "leg:hind";
    private static final String BIPED_LEFT_LEG_TAG = "biped:left";
    private static final String BIPED_RIGHT_LEG_TAG = "biped:right";
    private static final String BIPED_BASE_Y_KEY = "biped:baseY";
    private static final String HUNTER_WEAPON_TAG = "hunter:weapon";
    private static final String HEAD_POSE_TAG = "head:pose";
    private static final String NECK_POSE_TAG = "neck:pose";
    private static final String FEEDING_NECK_BRIDGE_TAG = "neck:feedingBridge";
    private static final String HEAD_BASE_TRANSLATE_Y_KEY = "head:baseY";
    private static final String HEAD_BASE_TRANSLATE_Z_KEY = "head:baseZ";
    private static final Color DAY_SKY_COLOR = Color.rgb(168, 208, 227);
    private static final Color NIGHT_SKY_COLOR = Color.rgb(9, 13, 34);
    private static final Color DAY_AMBIENT_LIGHT = Color.rgb(176, 180, 162);
    private static final Color NIGHT_AMBIENT_LIGHT = Color.rgb(44, 48, 62);
    private static final Color DAY_CELESTIAL_LIGHT = Color.rgb(72, 68, 56);
    private static final Color NIGHT_CELESTIAL_LIGHT = Color.rgb(128, 128, 144);
    private static final Color SUN_COLOR = Color.rgb(255, 226, 132);
    private static final Color SUN_SPECULAR_COLOR = Color.rgb(255, 250, 210);
    private static final Color MOON_COLOR = Color.rgb(176, 176, 176);
    private static final Color MOON_SPECULAR_COLOR = Color.rgb(230, 230, 230);
    private static final double DAY_NIGHT_CYCLE_SECONDS = 90.0;
    private static final double NIGHT_START_SECONDS = 60.0;
    private static final double NIGHT_FADE_SECONDS = 6.0;
    private static final int GRASS_TEXTURE_SIZE = 256;
    private static final int STAR_SKY_TEXTURE_WIDTH = 1024;
    private static final int STAR_SKY_TEXTURE_HEIGHT = 768;
    private static final int STAR_SKY_STAR_COUNT = 720;
    private static final double GRASS_TEXTURE_WORLD_SIZE = 170.0;
    private static final double GROUND_GRID_CELL_SIZE = 85.0;
    private static final String MATERIAL_TEXTURE_DIRECTORY = "src/view/material/";
    private static final Image PLAIN_GRASS_TEXTURE = loadMaterialTexture("plaingrasspattern.png", createGrassTexture(false));
    private static final Image FOREST_GRASS_TEXTURE = loadMaterialTexture("forestpattern.png", createGrassTexture(true));
    private static final WritableImage WATER_TEXTURE = createWaterTexture();
    private static final WritableImage ROCK_TEXTURE = createRockTexture();
    private static final WritableImage BARK_TEXTURE = createBarkTexture();
    private static final WritableImage STAR_SKY_TEXTURE = createStarSkyTexture();
    private static final Image SEDIMENT_TEXTURE = loadMaterialTexture("sediment.png", createUnderwaterFloorTexture());
    private static final WritableImage SELECTION_RING_TEXTURE = createSelectionRingTexture();
    private static final double GRASS_CLUMP_BASE_SIZE = 5.8 * SURFACE_GRASS_VISUAL_SCALE;
    private static final double TREE_BASE_SCALE = 40.0;
    private static final double TREE_LIFT = -0.8;

    private final StackPane view;
    private final SubScene subScene;
    private final Group sceneRoot;
    private final Group atmosphereRoot;
    private final Group cameraOrbit;
    private final Group worldRoot;
    private final Group environmentRoot;
    private final Group plantRoot;
    private final Group entityRoot;
    private final PerspectiveCamera camera;
    private final Rotate cameraYaw;
    private AmbientLight ambientLight;
    private PointLight celestialLight;
    private Sphere celestialBody;
    private Sphere starSkyDome;
    private Slider zoomSlider;
    private Label zoomLabel;
    private Button surfaceButton;
    private boolean syncingZoomUi;
    private boolean underwaterMode;
    private Lake activeUnderwaterLake;
    private MeshView highlightedLakeMesh;
    private double lastAtmosphereBlend = -1.0;
    private final List<Animation> bubbleAnimations = new ArrayList<>();
    private final Map<String, RabbitRenderState> rabbitRenderStates = new HashMap<>();
    private final Map<String, DeerRenderState> deerRenderStates = new HashMap<>();
    private final Map<String, ElephantRenderState> elephantRenderStates = new HashMap<>();
    private final Map<String, WolfRenderState> wolfRenderStates = new HashMap<>();
    private final Map<String, TigerRenderState> tigerRenderStates = new HashMap<>();
    private final Map<String, HunterRenderState> hunterRenderStates = new HashMap<>();
    private final Map<String, FishRenderState> fishRenderStates = new HashMap<>();
    private final Map<String, AlgaeRenderState> algaeRenderStates = new HashMap<>();
    private final Map<String, CorpseRenderState> corpseRenderStates = new HashMap<>();
    private final Map<String, Node> surfacePlantNodes = new HashMap<>();
    private final Set<String> activePlantIds = new HashSet<>();
    private final Set<String> activeRabbitIds = new HashSet<>();
    private final Set<String> activeDeerIds = new HashSet<>();
    private final Set<String> activeElephantIds = new HashSet<>();
    private final Set<String> activeWolfIds = new HashSet<>();
    private final Set<String> activeTigerIds = new HashSet<>();
    private final Set<String> activeHunterIds = new HashSet<>();
    private final Set<String> activeFishIds = new HashSet<>();
    private final Set<String> activeAlgaeIds = new HashSet<>();
    private final Set<String> activeCorpseIds = new HashSet<>();
    private final PhongMaterial cachedRockMaterial;
    private final PhongMaterial cachedCliffMaterial;
    private final PhongMaterial cachedBarkMaterial;
    private final PhongMaterial cachedWaterMaterial;
    private final PhongMaterial cachedWaterHighlightMaterial;
    private final PhongMaterial cachedUnderwaterFloorMaterial;
    private final PhongMaterial cachedPlainGrassGroundMaterial;
    private final PhongMaterial cachedForestGrassGroundMaterial;
    private final PhongMaterial starSkyMaterial;
    private final PhongMaterial celestialBodyMaterial;
    private final Box selectionRing;

    private World renderedWorld;
    private int lastTerrainCount = -1;
    private int lastLakeCount = -1;
    private int lastRockCount = -1;
    private int lastBushCount = -1;
    private int lastPlantCount = -1;
    private double lastSurfacePlantSyncSeconds = -1.0;
    private double lastMouseX;
    private double lastMouseY;
    private double pressX;
    private double pressY;
    private boolean isDragAction = false;
    private double cameraDistance = DEFAULT_CAMERA_DISTANCE;
    private double cameraPitch = DEFAULT_CAMERA_PITCH;
    private double mapScale = DEFAULT_MAP_SCALE;
    private double cameraScreenX;
    private double cameraScreenY;
    private double surfaceFitCameraDistance = Math.abs(DEFAULT_CAMERA_DISTANCE);
    private double surfaceCloseCameraDistance = Math.max(
        MIN_CLOSE_CAMERA_DISTANCE,
        Math.abs(DEFAULT_CAMERA_DISTANCE) * CLOSE_CAMERA_DISTANCE_RATIO
    );
    private double underwaterFitCameraDistance = Math.abs(DEFAULT_CAMERA_DISTANCE);
    private double underwaterCloseCameraDistance = Math.max(
        MIN_UNDERWATER_CLOSE_CAMERA_DISTANCE,
        Math.abs(DEFAULT_CAMERA_DISTANCE) * UNDERWATER_CLOSE_CAMERA_DISTANCE_RATIO
    );

    public FXEnvironment3DRenderer() {
        this.cachedRockMaterial = createRockMaterial();
        this.cachedCliffMaterial = createCliffMaterial();
        this.cachedBarkMaterial = createBarkMaterial();
        this.cachedWaterMaterial = createWaterMaterial();
        this.cachedWaterHighlightMaterial = createWaterHighlightMaterial();
        this.cachedUnderwaterFloorMaterial = createUnderwaterFloorMaterial();
        this.cachedPlainGrassGroundMaterial = createGrassGroundMaterial(false);
        this.cachedForestGrassGroundMaterial = createGrassGroundMaterial(true);
        this.starSkyMaterial = createStarSkyMaterial();
        this.celestialBodyMaterial = glossyMaterial(SUN_COLOR, SUN_SPECULAR_COLOR, 80);
        this.sceneRoot = new Group();
        this.atmosphereRoot = new Group();
        this.cameraOrbit = new Group();
        this.worldRoot = new Group();
        this.environmentRoot = new Group();
        this.plantRoot = new Group();
        this.entityRoot = new Group();
        this.cameraYaw = new Rotate(0, Rotate.Y_AXIS);
        this.camera = createCamera();

        cameraOrbit.getTransforms().add(cameraYaw);
        cameraOrbit.getChildren().add(camera);

        this.selectionRing = new Box(1.0, 0.05, 1.0);
        PhongMaterial ringMaterial = new PhongMaterial();
        ringMaterial.setDiffuseMap(SELECTION_RING_TEXTURE);
        ringMaterial.setSelfIlluminationMap(SELECTION_RING_TEXTURE);
        this.selectionRing.setMaterial(ringMaterial);
        this.selectionRing.setVisible(false);

        applyMapScale();
        worldRoot.getChildren().addAll(environmentRoot, entityRoot, selectionRing);
        sceneRoot.getChildren().add(atmosphereRoot);
        sceneRoot.getChildren().add(worldRoot);
        sceneRoot.getChildren().add(cameraOrbit);
        addLights();

        this.subScene = new SubScene(sceneRoot, 1000, 700, true, SceneAntialiasing.BALANCED);
        subScene.setFill(DAY_SKY_COLOR);
        subScene.setCamera(camera);
        subScene.setDepthTest(DepthTest.ENABLE);

        this.view = new StackPane(subScene);
        addZoomOverlay();
        installCameraControls();
        updateZoomUi();
    }

    public Node getView() {
        return view;
    }

    public SubScene getSubScene() {
        return subScene;
    }

    public void bindSize(ReadOnlyDoubleProperty width, ReadOnlyDoubleProperty height) {
        subScene.widthProperty().bind(width);
        subScene.heightProperty().bind(height);
        view.prefWidthProperty().bind(width);
        view.prefHeightProperty().bind(height);
        width.addListener((obs, oldValue, newValue) -> refreshCameraFit());
        height.addListener((obs, oldValue, newValue) -> refreshCameraFit());
    }

    public void renderWorld(World world) {
        if (world == null) return;
        if (renderedWorld != world) {
            configureSurfaceCameraForWorld(world);
        }
        if (renderedWorld != null && renderedWorld != world) {
            underwaterMode = false;
            activeUnderwaterLake = null;
            highlightedLakeMesh = null;
            updateModeUi();
        }
        boolean rebuiltEnvironment = false;
        if (needsRebuild(world)) {
            rebuildEnvironment(world);
            renderedWorld = world;
            lastTerrainCount = world.getTerrainZones().size();
            lastLakeCount = world.getLakes().size();
            lastRockCount = world.getRocks().size();
            lastBushCount = world.getBushes().size();
            lastPlantCount = -1;
            setCameraScreenOffset(cameraScreenX, cameraScreenY);
            rebuiltEnvironment = true;
        }
        if (!underwaterMode) {
            updateSurfacePlantEntities(world, rebuiltEnvironment);
        }
        updateAtmosphere(world);
        updateAnimalEntities(world);
        updateSelectionRing(world);
    }

    public void zoomIn() {
        setZoomPercent(getZoomPercent() + 10.0);
    }

    public void zoomOut() {
        setZoomPercent(getZoomPercent() - 10.0);
    }

    public void resetCamera() {
        cameraYaw.setAngle(0);
        cameraPitch = underwaterMode ? UNDERWATER_FIT_CAMERA_PITCH : FIT_CAMERA_PITCH;
        camera.setRotate(cameraPitch);
        refreshCameraFit();
        setZoomPercent(DEFAULT_ZOOM_PERCENT);
        setCameraScreenOffset(
            underwaterMode ? UNDERWATER_FIT_CAMERA_SCREEN_X : FIT_CAMERA_SCREEN_X,
            underwaterMode ? UNDERWATER_FIT_CAMERA_SCREEN_Y : FIT_CAMERA_SCREEN_Y
        );
    }

    public void panLeft() {
        moveCameraScreen(-KEY_CAMERA_STEP, 0);
    }

    public void panRight() {
        moveCameraScreen(KEY_CAMERA_STEP, 0);
    }

    public void panUp() {
        moveCameraScreen(0, KEY_CAMERA_STEP);
    }

    public void panDown() {
        moveCameraScreen(0, -KEY_CAMERA_STEP);
    }

    private boolean needsRebuild(World world) {
        return renderedWorld != world
            || lastTerrainCount != world.getTerrainZones().size()
            || lastLakeCount != world.getLakes().size()
            || lastRockCount != world.getRocks().size()
            || lastBushCount != world.getBushes().size();
    }

    private PerspectiveCamera createCamera() {
        PerspectiveCamera perspectiveCamera = new PerspectiveCamera(true);
        perspectiveCamera.setNearClip(CAMERA_NEAR_CLIP);
        perspectiveCamera.setFarClip(CAMERA_FAR_CLIP);
        perspectiveCamera.setFieldOfView(zoomPercentToFieldOfView(DEFAULT_ZOOM_PERCENT));
        perspectiveCamera.setRotationAxis(Rotate.X_AXIS);
        perspectiveCamera.setRotate(cameraPitch);
        applyCameraTransform(perspectiveCamera);
        return perspectiveCamera;
    }

    private void addLights() {
        ambientLight = new AmbientLight(DAY_AMBIENT_LIGHT);

        celestialLight = new PointLight(DAY_CELESTIAL_LIGHT);
        celestialLight.setTranslateX(-520);
        celestialLight.setTranslateY(-820);
        celestialLight.setTranslateZ(-620);

        sceneRoot.getChildren().addAll(ambientLight, celestialLight);
    }

    private void addAtmosphereOverlay() {
        Region topVignette = new Region();
        topVignette.setMouseTransparent(true);
        topVignette.setStyle(
            "-fx-background-color: linear-gradient(to bottom, rgba(68,112,143,0.24), rgba(68,112,143,0.0));"
        );
        topVignette.prefWidthProperty().bind(subScene.widthProperty());
        topVignette.prefHeightProperty().bind(subScene.heightProperty().multiply(0.22));
        StackPane.setAlignment(topVignette, javafx.geometry.Pos.TOP_CENTER);

        Region bottomVignette = new Region();
        bottomVignette.setMouseTransparent(true);
        bottomVignette.setStyle(
            "-fx-background-color: linear-gradient(to top, rgba(20,42,22,0.22), rgba(20,42,22,0.0));"
        );
        bottomVignette.prefWidthProperty().bind(subScene.widthProperty());
        bottomVignette.prefHeightProperty().bind(subScene.heightProperty().multiply(0.18));
        StackPane.setAlignment(bottomVignette, javafx.geometry.Pos.BOTTOM_CENTER);

        view.getChildren().addAll(topVignette, bottomVignette);
    }

    private void addZoomOverlay() {
        Button zoomIn = createViewButton("+", "Zoom in");
        Button zoomOut = createViewButton("-", "Zoom out");
        Button fit = createViewButton("Fit", "Reset camera");
        surfaceButton = createViewButton("Surface", "Return to surface map");
        zoomLabel = new Label();
        zoomLabel.setMinWidth(88);
        zoomLabel.setStyle("-fx-text-fill: white; -fx-font-size: 12px; -fx-font-weight: bold;");

        zoomSlider = new Slider(MIN_ZOOM_PERCENT, MAX_ZOOM_PERCENT, DEFAULT_ZOOM_PERCENT);
        zoomSlider.setFocusTraversable(false);
        zoomSlider.setPrefWidth(132);
        zoomSlider.setTooltip(new Tooltip("Camera zoom"));
        zoomSlider.valueProperty().addListener((obs, oldValue, newValue) -> {
            if (syncingZoomUi) return;
            setZoomPercent(newValue.doubleValue());
        });

        zoomIn.setOnAction(event -> zoomIn());
        zoomOut.setOnAction(event -> zoomOut());
        fit.setOnAction(event -> resetCamera());
        surfaceButton.setOnAction(event -> exitUnderwaterMap());
        updateModeUi();

        HBox row = new HBox(8, zoomOut, zoomSlider, zoomIn, fit, surfaceButton);
        row.setAlignment(javafx.geometry.Pos.CENTER);

        VBox panel = new VBox(6, row, zoomLabel);
        panel.setMouseTransparent(false);
        panel.setPickOnBounds(false);
        panel.setMaxSize(360, Region.USE_PREF_SIZE);
        panel.setStyle(
            "-fx-background-color: rgba(12, 26, 18, 0.68);"
                + "-fx-background-radius: 10;"
                + "-fx-padding: 10 12 10 12;"
                + "-fx-border-color: rgba(255,255,255,0.16);"
                + "-fx-border-radius: 10;"
        );
        StackPane.setAlignment(panel, javafx.geometry.Pos.TOP_LEFT);
        StackPane.setMargin(panel, new javafx.geometry.Insets(14, 0, 0, 14));
        view.getChildren().add(panel);
    }

    private Button createViewButton(String text, String tooltip) {
        Button button = new Button(text);
        button.setFocusTraversable(false);
        button.setMinSize(36, 30);
        button.setPrefSize("Surface".equals(text) ? 72 : ("Fit".equals(text) ? 46 : 36), 30);
        button.setTooltip(new Tooltip(tooltip));
        button.setStyle(
            "-fx-background-color: rgba(255,255,255,0.16);"
                + "-fx-text-fill: white;"
                + "-fx-font-weight: bold;"
                + "-fx-background-radius: 7;"
                + "-fx-border-color: rgba(255,255,255,0.18);"
                + "-fx-border-radius: 7;"
        );
        return button;
    }

    private void installCameraControls() {
        subScene.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                lastMouseX = event.getSceneX();
                lastMouseY = event.getSceneY();
                pressX = event.getSceneX();
                pressY = event.getSceneY();
                isDragAction = false;
            }
        });

        subScene.addEventFilter(MouseEvent.MOUSE_DRAGGED, event -> {
            if (event.getButton() != MouseButton.PRIMARY) return;
            double deltaX = event.getSceneX() - lastMouseX;
            double deltaY = event.getSceneY() - lastMouseY;

            if (Math.hypot(event.getSceneX() - pressX, event.getSceneY() - pressY) > 5) {
                isDragAction = true;
            }

            cameraYaw.setAngle(cameraYaw.getAngle() + deltaX * MOUSE_YAW_SENSITIVITY);
            cameraPitch = clamp(
                cameraPitch - deltaY * MOUSE_PITCH_SENSITIVITY,
                MIN_CAMERA_PITCH,
                MAX_CAMERA_PITCH
            );
            camera.setRotate(cameraPitch);
            applyCameraTransform();

            lastMouseX = event.getSceneX();
            lastMouseY = event.getSceneY();
        });

        subScene.setOnMouseClicked(event -> {
            if (isDragAction) return;
            if (event.getButton() != MouseButton.PRIMARY) return;
            // Deselect selected entity if clicked on empty space (bubbles up to subScene)
            FXRenderer.setSelectedEntity(null);
        });

        subScene.setOnScroll(event -> {
            setZoomPercent(getZoomPercent() + event.getDeltaY() * 0.12);
        });
    }

    private void rebuildEnvironment(World world) {
        stopBubbleAnimations();
        atmosphereRoot.getChildren().clear();
        environmentRoot.getChildren().clear();
        clearSurfacePlantEntities();

        if (underwaterMode && activeUnderwaterLake != null) {
            clearAnimalEntities();
            rebuildUnderwaterEnvironment(world, activeUnderwaterLake);
            return;
        }

        rebuildSurfaceEnvironment(world);
    }

    private void rebuildSurfaceEnvironment(World world) {
        highlightedLakeMesh = null;
        subScene.setCursor(Cursor.DEFAULT);
        lastAtmosphereBlend = -1.0;

        atmosphereRoot.getChildren().add(createStarSkyDome(world));
        atmosphereRoot.getChildren().add(createSun());
        updateAtmosphere(world);

        environmentRoot.getChildren().add(createGround(world));

        for (TerrainZone zone : world.getTerrainZones()) {
            MeshView zoneMesh = createTerrainMesh(zone, world);
            if (zoneMesh != null) environmentRoot.getChildren().add(zoneMesh);
        }

        for (Lake lake : world.getLakes()) {
            MeshView lakeMesh = createLakeSurfaceMesh(lake.getShape(), world, -1.25, waterMaterial());
            if (lakeMesh != null) {
                installLakeInteraction(lakeMesh, lake, world);
                environmentRoot.getChildren().add(lakeMesh);
            }
        }

        for (Rock rock : world.getRocks()) {
            environmentRoot.getChildren().add(createRock(rock, world));
        }

        for (Bush bush : world.getBushes()) {
            environmentRoot.getChildren().add(createBush(bush, world));
        }

        environmentRoot.getChildren().add(plantRoot);
    }

    private void rebuildUnderwaterEnvironment(World world, Lake lake) {
        configureUnderwaterCameraForLake(world, lake);
        atmosphereRoot.getChildren().add(createUnderwaterDome(world, lake));
        environmentRoot.getChildren().add(createUnderwaterMap(world, lake));
    }

    private void updateSurfacePlantEntities(World world, boolean force) {
        if (world == null) {
            clearSurfacePlantEntities();
            return;
        }

        int plantCount = world.getPlants().size();
        double elapsedSeconds = world.getElapsedTimeSeconds();
        boolean periodicSync = lastSurfacePlantSyncSeconds < 0.0
            || elapsedSeconds - lastSurfacePlantSyncSeconds >= 0.75;

        if (!force && plantCount == lastPlantCount && !periodicSync) {
            return;
        }

        activePlantIds.clear();
        for (Plant plant : world.getPlants()) {
            if (!isSurfaceVisiblePlant(plant, world)) continue;

            activePlantIds.add(plant.getId());
            if (surfacePlantNodes.containsKey(plant.getId())) continue;

            Node plantNode = createPlant(plant, world);
            surfacePlantNodes.put(plant.getId(), plantNode);
            plantRoot.getChildren().add(plantNode);
        }

        Iterator<Map.Entry<String, Node>> iterator = surfacePlantNodes.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Node> entry = iterator.next();
            if (activePlantIds.contains(entry.getKey())) continue;
            plantRoot.getChildren().remove(entry.getValue());
            iterator.remove();
        }

        lastPlantCount = plantCount;
        lastSurfacePlantSyncSeconds = elapsedSeconds;
    }

    private boolean isSurfaceVisiblePlant(Plant plant, World world) {
        if (plant == null || !plant.isAlive() || plant.getPosition() == null) return false;
        if ("Algae".equals(plant.getName())) return false;
        return "FruitTree".equals(plant.getName()) || !isWaterArea(world, plant.getPosition());
    }

    private void clearSurfacePlantEntities() {
        plantRoot.getChildren().clear();
        surfacePlantNodes.clear();
        lastPlantCount = -1;
        lastSurfacePlantSyncSeconds = -1.0;
    }

    private void updateAnimalEntities(World world) {
        if (underwaterMode) {
            updateUnderwaterAlgaeEntities(world);
            updateUnderwaterFishEntities(world);
            updateUnderwaterCorpseEntities(world);
            return;
        }

        clearFishEntities();
        clearAlgaeEntities();
        updateCorpseEntities(world);
        activeRabbitIds.clear();
        activeDeerIds.clear();
        activeElephantIds.clear();
        activeWolfIds.clear();
        activeTigerIds.clear();
        activeHunterIds.clear();
        double elapsedSeconds = world.getElapsedTimeSeconds();
        for (Animal animal : world.getAnimals()) {
            if (!animal.isAlive()) continue;

            if (animal instanceof Hunter) {
                activeHunterIds.add(animal.getId());
                HunterRenderState renderState = hunterRenderStates.get(animal.getId());
                if (renderState == null) {
                    renderState = new HunterRenderState(createHunterPlaceholder(animal.getSize()));
                    hunterRenderStates.put(animal.getId(), renderState);
                    entityRoot.getChildren().add(renderState.node);
                    registerAnimalInteraction(renderState.node, animal);
                }
                updateHunterPlaceholder(renderState, animal, world, elapsedSeconds);
            } else if (animal instanceof Rabbit) {
                activeRabbitIds.add(animal.getId());
                RabbitRenderState renderState = rabbitRenderStates.get(animal.getId());
                if (renderState == null) {
                    renderState = new RabbitRenderState(createRabbitPlaceholder(animal.getSize()));
                    rabbitRenderStates.put(animal.getId(), renderState);
                    entityRoot.getChildren().add(renderState.node);
                    registerAnimalInteraction(renderState.node, animal);
                }
                updateRabbitPlaceholder(renderState, animal, world, elapsedSeconds);
            } else if (animal instanceof Deer) {
                activeDeerIds.add(animal.getId());
                DeerRenderState renderState = deerRenderStates.get(animal.getId());
                if (renderState == null) {
                    renderState = new DeerRenderState(createDeerPlaceholder(animal.getSize()));
                    deerRenderStates.put(animal.getId(), renderState);
                    entityRoot.getChildren().add(renderState.node);
                    registerAnimalInteraction(renderState.node, animal);
                }
                updateDeerPlaceholder(renderState, animal, world, elapsedSeconds);
            } else if (animal instanceof Elephant) {
                activeElephantIds.add(animal.getId());
                ElephantRenderState renderState = elephantRenderStates.get(animal.getId());
                if (renderState == null) {
                    renderState = new ElephantRenderState(createElephantPlaceholder(animal.getSize()));
                    elephantRenderStates.put(animal.getId(), renderState);
                    entityRoot.getChildren().add(renderState.node);
                    registerAnimalInteraction(renderState.node, animal);
                }
                updateElephantPlaceholder(renderState, animal, world, elapsedSeconds);
            } else if (animal instanceof Tiger) {
                activeTigerIds.add(animal.getId());
                TigerRenderState renderState = tigerRenderStates.get(animal.getId());
                if (renderState == null) {
                    renderState = new TigerRenderState(createTigerPlaceholder(animal.getSize()));
                    tigerRenderStates.put(animal.getId(), renderState);
                    entityRoot.getChildren().add(renderState.node);
                    registerAnimalInteraction(renderState.node, animal);
                }
                updateTigerPlaceholder(renderState, animal, world, elapsedSeconds);
            } else if (animal instanceof Wolf) {
                activeWolfIds.add(animal.getId());
                WolfRenderState renderState = wolfRenderStates.get(animal.getId());
                if (renderState == null) {
                    renderState = new WolfRenderState(createWolfPlaceholder(animal.getSize()));
                    wolfRenderStates.put(animal.getId(), renderState);
                    entityRoot.getChildren().add(renderState.node);
                    registerAnimalInteraction(renderState.node, animal);
                }
                updateWolfPlaceholder(renderState, animal, world, elapsedSeconds);
            }
        }

        Iterator<Map.Entry<String, RabbitRenderState>> rabbitIterator = rabbitRenderStates.entrySet().iterator();
        while (rabbitIterator.hasNext()) {
            Map.Entry<String, RabbitRenderState> entry = rabbitIterator.next();
            if (activeRabbitIds.contains(entry.getKey())) continue;
            entityRoot.getChildren().remove(entry.getValue().node);
            rabbitIterator.remove();
        }

        Iterator<Map.Entry<String, DeerRenderState>> deerIterator = deerRenderStates.entrySet().iterator();
        while (deerIterator.hasNext()) {
            Map.Entry<String, DeerRenderState> entry = deerIterator.next();
            if (activeDeerIds.contains(entry.getKey())) continue;
            entityRoot.getChildren().remove(entry.getValue().node);
            deerIterator.remove();
        }

        Iterator<Map.Entry<String, ElephantRenderState>> elephantIterator = elephantRenderStates.entrySet().iterator();
        while (elephantIterator.hasNext()) {
            Map.Entry<String, ElephantRenderState> entry = elephantIterator.next();
            if (activeElephantIds.contains(entry.getKey())) continue;
            entityRoot.getChildren().remove(entry.getValue().node);
            elephantIterator.remove();
        }

        Iterator<Map.Entry<String, WolfRenderState>> wolfIterator = wolfRenderStates.entrySet().iterator();
        while (wolfIterator.hasNext()) {
            Map.Entry<String, WolfRenderState> entry = wolfIterator.next();
            if (activeWolfIds.contains(entry.getKey())) continue;
            entityRoot.getChildren().remove(entry.getValue().node);
            wolfIterator.remove();
        }

        Iterator<Map.Entry<String, TigerRenderState>> tigerIterator = tigerRenderStates.entrySet().iterator();
        while (tigerIterator.hasNext()) {
            Map.Entry<String, TigerRenderState> entry = tigerIterator.next();
            if (activeTigerIds.contains(entry.getKey())) continue;
            entityRoot.getChildren().remove(entry.getValue().node);
            tigerIterator.remove();
        }

        Iterator<Map.Entry<String, HunterRenderState>> hunterIterator = hunterRenderStates.entrySet().iterator();
        while (hunterIterator.hasNext()) {
            Map.Entry<String, HunterRenderState> entry = hunterIterator.next();
            if (activeHunterIds.contains(entry.getKey())) continue;
            entityRoot.getChildren().remove(entry.getValue().node);
            hunterIterator.remove();
        }
    }

    private void updateUnderwaterAlgaeEntities(World world) {
        if (world == null || activeUnderwaterLake == null) {
            clearAlgaeEntities();
            return;
        }

        Bounds bounds = activeUnderwaterLake.getShape().getBounds();
        Vector2 lakeCenter = toCenteredWorld(activeUnderwaterLake.getShape().getCenter(), world);
        double underwaterScale = underwaterMapScale(world, bounds);
        double elapsedSeconds = world.getElapsedTimeSeconds();
        activeAlgaeIds.clear();

        for (Plant plant : world.getPlants()) {
            if (!(plant instanceof Algae) || !plant.isAlive() || plant.getPosition() == null) continue;
            if (!activeUnderwaterLake.contains(plant.getPosition())) continue;
            Vector2 renderPosition = safeSedimentPoint(
                activeUnderwaterLake,
                plant.getPosition(),
                algaeVisualRadiusScene((Algae) plant),
                underwaterScale
            );
            if (renderPosition == null) continue;

            activeAlgaeIds.add(plant.getId());
            AlgaeRenderState renderState = algaeRenderStates.get(plant.getId());
            if (renderState == null) {
                renderState = createAlgaeRenderState((Algae) plant);
                algaeRenderStates.put(plant.getId(), renderState);
                entityRoot.getChildren().add(renderState.node);
                
                Node algaeNode = renderState.node;
                registerInteractionRecursively(algaeNode, plant);
            }
            updateAlgaePlaceholder(renderState, (Algae) plant, world, lakeCenter, renderPosition, underwaterScale, elapsedSeconds);
        }

        Iterator<Map.Entry<String, AlgaeRenderState>> algaeIterator = algaeRenderStates.entrySet().iterator();
        while (algaeIterator.hasNext()) {
            Map.Entry<String, AlgaeRenderState> entry = algaeIterator.next();
            if (activeAlgaeIds.contains(entry.getKey())) continue;
            entityRoot.getChildren().remove(entry.getValue().node);
            algaeIterator.remove();
        }
    }

    private void updateAlgaePlaceholder(AlgaeRenderState renderState, Algae algae, World world,
                                        Vector2 lakeCenter, Vector2 renderPosition,
                                        double underwaterScale, double elapsedSeconds) {
        Vector2 centered = toCenteredWorld(renderPosition, world);
        double growthRatio = algaeGrowthRatio(algae);
        double resourceScale = algaeVisualGrowthScale(algae);
        double sway = Math.sin(elapsedSeconds * renderState.swayFrequency + renderState.phaseOffset) * renderState.swayAmplitude;

        renderState.node.setTranslateX((centered.getX() - lakeCenter.getX()) * underwaterScale);
        renderState.node.setTranslateY(ALGAE_BOTTOM_Y);
        renderState.node.setTranslateZ((centered.getY() - lakeCenter.getY()) * underwaterScale);
        renderState.node.setRotationAxis(Rotate.Z_AXIS);
        renderState.node.setRotate(sway);
        setUniformScale(renderState.node, resourceScale);
        renderState.node.setVisible(growthRatio > 0.03);
    }

    private void updateUnderwaterFishEntities(World world) {
        if (world == null || activeUnderwaterLake == null) {
            clearFishEntities();
            return;
        }

        Bounds bounds = activeUnderwaterLake.getShape().getBounds();
        Vector2 lakeCenter = toCenteredWorld(activeUnderwaterLake.getShape().getCenter(), world);
        double underwaterScale = underwaterMapScale(world, bounds);
        double elapsedSeconds = world.getElapsedTimeSeconds();
        activeFishIds.clear();

        for (Animal animal : world.getAnimals()) {
            if (!(animal instanceof Fish) || !animal.isAlive() || animal.getPosition() == null) continue;
            if (!activeUnderwaterLake.contains(animal.getPosition())) continue;

            activeFishIds.add(animal.getId());
            FishRenderState renderState = fishRenderStates.get(animal.getId());
            if (renderState == null) {
                renderState = createFishRenderState(animal.getSize(), animal.getId());
                fishRenderStates.put(animal.getId(), renderState);
                entityRoot.getChildren().add(renderState.node);
                registerAnimalInteraction(renderState.node, animal);
            }
            updateFishPlaceholder(renderState, animal, world, lakeCenter, underwaterScale, elapsedSeconds);
        }

        Iterator<Map.Entry<String, FishRenderState>> fishIterator = fishRenderStates.entrySet().iterator();
        while (fishIterator.hasNext()) {
            Map.Entry<String, FishRenderState> entry = fishIterator.next();
            if (activeFishIds.contains(entry.getKey())) continue;
            entityRoot.getChildren().remove(entry.getValue().node);
            fishIterator.remove();
        }
    }

    private void updateUnderwaterCorpseEntities(World world) {
        if (world == null || activeUnderwaterLake == null) {
            clearCorpseEntities();
            return;
        }

        Bounds bounds = activeUnderwaterLake.getShape().getBounds();
        Vector2 lakeCenter = toCenteredWorld(activeUnderwaterLake.getShape().getCenter(), world);
        double underwaterScale = underwaterMapScale(world, bounds);
        double elapsedSeconds = world.getElapsedTimeSeconds();
        activeCorpseIds.clear();

        for (DeadAnimal corpse : world.getCorpses()) {
            if (corpse == null || corpse.getPosition() == null || !corpse.isFishCorpse()) continue;
            if (!activeUnderwaterLake.contains(corpse.getPosition())) continue;

            Vector2 renderPosition = safeSedimentPoint(
                activeUnderwaterLake,
                corpse.getPosition(),
                Math.max(10.0, corpse.getSize() * UNDERWATER_FISH_VISUAL_SCALE * 0.95),
                underwaterScale
            );
            if (renderPosition == null) continue;

            activeCorpseIds.add(corpse.getId());
            CorpseRenderState renderState = corpseRenderStates.get(corpse.getId());
            if (renderState == null || renderState.fishCorpse != corpse.isFishCorpse()) {
                if (renderState != null) entityRoot.getChildren().remove(renderState.node);
                renderState = createCorpseRenderState(corpse, elapsedSeconds);
                corpseRenderStates.put(corpse.getId(), renderState);
                entityRoot.getChildren().add(renderState.node);
                
                Node corpseNode = renderState.node;
                registerInteractionRecursively(corpseNode, corpse);
            }
            renderState.vanishing = false;
            updateUnderwaterFishCorpsePlaceholder(renderState, corpse, renderPosition, world, lakeCenter,
                underwaterScale, elapsedSeconds, false);
        }

        Iterator<Map.Entry<String, CorpseRenderState>> iterator = corpseRenderStates.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, CorpseRenderState> entry = iterator.next();
            CorpseRenderState renderState = entry.getValue();
            if (activeCorpseIds.contains(entry.getKey())) continue;

            if (!renderState.fishCorpse) {
                entityRoot.getChildren().remove(renderState.node);
                iterator.remove();
                continue;
            }

            if (!renderState.vanishing) {
                renderState.vanishing = true;
                renderState.vanishStartSeconds = elapsedSeconds;
            }
            updateUnderwaterFishCorpsePlaceholder(renderState, null, null, world, lakeCenter,
                underwaterScale, elapsedSeconds, true);
            if (elapsedSeconds - renderState.vanishStartSeconds >= CORPSE_FADE_SECONDS) {
                entityRoot.getChildren().remove(renderState.node);
                iterator.remove();
            }
        }
    }

    private void updateFishPlaceholder(FishRenderState renderState, Animal animal, World world,
                                       Vector2 lakeCenter, double underwaterScale, double elapsedSeconds) {
        Vector2 centered = toCenteredWorld(animal.getPosition(), world);
        Vector2 velocity = animal.getVelocity();
        double speed = velocity == null ? 0.0 : velocity.length();
        boolean moving = speed > 0.8;

        if (moving) {
            renderState.facingAngle = Math.toDegrees(Math.atan2(velocity.getX(), velocity.getY()));
        }

        double vertical = renderState.baseSwimY
            + Math.sin(elapsedSeconds * renderState.verticalFrequency + renderState.phaseOffset) * renderState.verticalAmplitude
            + Math.sin(elapsedSeconds * renderState.verticalFrequency * 0.43 + renderState.phaseOffset * 1.7)
                * renderState.verticalAmplitude * 0.35;
        vertical = applyAlgaeFeedingDepth(vertical, animal, world);
        vertical = clamp(vertical, FISH_MIN_SWIM_Y, FISH_MAX_SWIM_Y);

        renderState.node.setTranslateX((centered.getX() - lakeCenter.getX()) * underwaterScale);
        renderState.node.setTranslateY(vertical);
        renderState.node.setTranslateZ((centered.getY() - lakeCenter.getY()) * underwaterScale);
        renderState.node.setRotationAxis(Rotate.Y_AXIS);
        renderState.node.setRotate(renderState.facingAngle);

        double swim = Math.sin(elapsedSeconds * renderState.tailFrequency + renderState.phaseOffset);
        renderState.tail.setRotationAxis(Rotate.Y_AXIS);
        renderState.tail.setRotate(swim * (moving ? 24.0 : 10.0));
        renderState.body.setRotationAxis(Rotate.X_AXIS);
        renderState.body.setRotate(swim * (moving ? 3.2 : 1.2));

        double scale = (animal.isJuvenile() ? 0.70 : 1.0) * UNDERWATER_FISH_VISUAL_SCALE;
        setUniformScale(renderState.node, scale);
    }

    private double applyAlgaeFeedingDepth(double currentY, Animal fish, World world) {
        Algae target = findFishAlgaeTarget(fish, world);
        if (target == null) return currentY;

        double distance = fish.getPosition().distanceTo(target.getPosition());
        double eatThreshold = fish.getInteractDistance() + target.getSize() * 0.5;
        double approachRange = Math.max(fish.getVisionRange(), eatThreshold * 2.4);
        double blend;

        if (fish.getState() == AnimalState.EATING || distance <= eatThreshold * 1.15) {
            blend = 1.0;
        } else if (fish.getState() == AnimalState.SEARCHING_FOOD || fish.needsFood()) {
            blend = clamp01(1.0 - Math.max(0.0, distance - eatThreshold) / Math.max(1.0, approachRange - eatThreshold));
        } else {
            blend = 0.0;
        }

        if (blend <= 0.0) return currentY;
        double feedY = algaeFeedingY(target);
        return currentY * (1.0 - blend) + feedY * blend;
    }

    private double algaeGrowthRatio(Algae algae) {
        if (algae == null || algae.getMaxGrowth() <= 0.0) return 1.0;
        return clamp01(algae.getGrowth() / algae.getMaxGrowth());
    }

    private double algaeVisualGrowthScale(Algae algae) {
        return (0.28 + 0.72 * algaeGrowthRatio(algae)) * ALGAE_VISUAL_SCALE;
    }

    private double algaeVisualRadiusScene(Algae algae) {
        double size = algae == null ? 4.0 : Math.max(4.0, algae.getSize());
        return Math.max(12.0, size * 3.2 * algaeVisualGrowthScale(algae));
    }

    private double algaeFeedingY(Algae algae) {
        double visualHeight = 52.0 * algaeVisualGrowthScale(algae);
        double feedingOffset = clamp(visualHeight * 0.38, 14.0, 42.0);
        return clamp(ALGAE_BOTTOM_Y - feedingOffset, FISH_MIN_SWIM_Y + 12.0, FISH_MAX_SWIM_Y - 4.0);
    }

    private Algae findFishAlgaeTarget(Animal fish, World world) {
        if (fish == null || fish.getPosition() == null || world == null || activeUnderwaterLake == null) return null;

        Algae nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (Plant plant : world.getPlants()) {
            if (!(plant instanceof Algae) || !plant.isAlive() || !plant.hasResource() || plant.getPosition() == null) continue;
            if (!activeUnderwaterLake.contains(plant.getPosition())) continue;
            double distance = fish.getPosition().distanceTo(plant.getPosition());
            if (distance < nearestDistance && distance <= Math.max(fish.getVisionRange(), fish.getInteractDistance() * 2.4)) {
                nearestDistance = distance;
                nearest = (Algae) plant;
            }
        }
        return nearest;
    }

    private void clearAnimalEntities() {
        entityRoot.getChildren().clear();
        rabbitRenderStates.clear();
        deerRenderStates.clear();
        elephantRenderStates.clear();
        wolfRenderStates.clear();
        tigerRenderStates.clear();
        hunterRenderStates.clear();
        fishRenderStates.clear();
        algaeRenderStates.clear();
        corpseRenderStates.clear();
    }

    private void clearFishEntities() {
        if (fishRenderStates.isEmpty()) return;
        for (FishRenderState renderState : fishRenderStates.values()) {
            entityRoot.getChildren().remove(renderState.node);
        }
        fishRenderStates.clear();
    }

    private void clearAlgaeEntities() {
        if (algaeRenderStates.isEmpty()) return;
        for (AlgaeRenderState renderState : algaeRenderStates.values()) {
            entityRoot.getChildren().remove(renderState.node);
        }
        algaeRenderStates.clear();
    }

    private void clearCorpseEntities() {
        if (corpseRenderStates.isEmpty()) return;
        for (CorpseRenderState renderState : corpseRenderStates.values()) {
            entityRoot.getChildren().remove(renderState.node);
        }
        corpseRenderStates.clear();
    }

    private void updateCorpseEntities(World world) {
        if (world == null) {
            clearCorpseEntities();
            return;
        }

        double elapsedSeconds = world.getElapsedTimeSeconds();
        activeCorpseIds.clear();

        for (DeadAnimal corpse : world.getCorpses()) {
            if (corpse == null || corpse.getPosition() == null) continue;

            activeCorpseIds.add(corpse.getId());
            CorpseRenderState renderState = corpseRenderStates.get(corpse.getId());
            if (renderState == null || renderState.fishCorpse != corpse.isFishCorpse()) {
                if (renderState != null) entityRoot.getChildren().remove(renderState.node);
                renderState = createCorpseRenderState(corpse, elapsedSeconds);
                corpseRenderStates.put(corpse.getId(), renderState);
                entityRoot.getChildren().add(renderState.node);
                
                Node corpseNode = renderState.node;
                registerInteractionRecursively(corpseNode, corpse);
            }
            renderState.vanishing = false;
            updateCorpsePlaceholder(renderState, corpse, world, elapsedSeconds, false);
        }

        Iterator<Map.Entry<String, CorpseRenderState>> iterator = corpseRenderStates.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, CorpseRenderState> entry = iterator.next();
            CorpseRenderState renderState = entry.getValue();
            if (!activeCorpseIds.contains(entry.getKey())) {
                if (!renderState.vanishing) {
                    renderState.vanishing = true;
                    renderState.vanishStartSeconds = elapsedSeconds;
                }
                updateCorpsePlaceholder(renderState, null, world, elapsedSeconds, true);
                if (elapsedSeconds - renderState.vanishStartSeconds >= CORPSE_FADE_SECONDS) {
                    entityRoot.getChildren().remove(renderState.node);
                    iterator.remove();
                }
            }
        }
    }

    private CorpseRenderState createCorpseRenderState(DeadAnimal corpse, double elapsedSeconds) {
        boolean fishCorpse = corpse.isFishCorpse();
        Group node = fishCorpse
            ? createFishCorpsePlaceholder(corpse.getSize())
            : createCorpsePlaceholder(corpse.getSize());
        Group body = node.getChildren().isEmpty() || !(node.getChildren().get(0) instanceof Group)
            ? node
            : (Group) node.getChildren().get(0);
        return new CorpseRenderState(
            node,
            body,
            corpse.getPosition(),
            elapsedSeconds,
            deterministicRange(corpse.getId(), 83, 0.0, 360.0),
            deterministicRange(corpse.getId(), 89, 0.0, Math.PI * 2.0),
            fishCorpse
        );
    }

    private void updateCorpsePlaceholder(CorpseRenderState renderState, DeadAnimal corpse, World world,
                                         double elapsedSeconds, boolean vanishing) {
        if (renderState.fishCorpse) {
            updateFishCorpsePlaceholder(renderState, corpse, world, elapsedSeconds, vanishing);
            return;
        }

        Vector2 position = corpse == null ? renderState.lastPosition : corpse.getPosition();
        renderState.lastPosition = position;

        Vector2 centered = toCenteredWorld(position, world);
        double rollProgress = clamp01((elapsedSeconds - renderState.createdAtSeconds) / CORPSE_ROLL_SECONDS);
        double fadeProgress = vanishing
            ? clamp01((elapsedSeconds - renderState.vanishStartSeconds) / CORPSE_FADE_SECONDS)
            : 0.0;
        double settleBob = Math.sin(elapsedSeconds * 5.0 + renderState.phaseOffset) * (1.0 - rollProgress) * 1.2;

        renderState.node.setTranslateX(centered.getX());
        renderState.node.setTranslateY(1.6 + settleBob + fadeProgress * 2.0);
        renderState.node.setTranslateZ(centered.getY());
        renderState.node.setRotationAxis(Rotate.Y_AXIS);
        renderState.node.setRotate(renderState.facingAngle);
        renderState.node.setOpacity(1.0 - fadeProgress);

        renderState.body.setRotationAxis(Rotate.Z_AXIS);
        renderState.body.setRotate(rollProgress * 92.0);

        double scale = SURFACE_ANIMAL_VISUAL_SCALE * (0.82 + Math.min(1.0, renderState.size / 32.0) * 0.18);
        setUniformScale(renderState.node, scale);
    }

    private void updateFishCorpsePlaceholder(CorpseRenderState renderState, DeadAnimal corpse, World world,
                                             double elapsedSeconds, boolean vanishing) {
        Vector2 position = corpse == null ? renderState.lastPosition : corpse.getPosition();
        renderState.lastPosition = position;

        Vector2 centered = toCenteredWorld(position, world);
        double rollProgress = clamp01((elapsedSeconds - renderState.createdAtSeconds) / CORPSE_ROLL_SECONDS);
        double fadeProgress = vanishing
            ? clamp01((elapsedSeconds - renderState.vanishStartSeconds) / CORPSE_FADE_SECONDS)
            : 0.0;
        double settleBob = Math.sin(elapsedSeconds * 4.0 + renderState.phaseOffset) * (1.0 - rollProgress) * 0.35;
        double baseY = isWaterArea(world, position) ? -0.65 : 0.85;

        renderState.node.setTranslateX(centered.getX());
        renderState.node.setTranslateY(baseY + settleBob + fadeProgress * 1.2);
        renderState.node.setTranslateZ(centered.getY());
        renderState.node.setRotationAxis(Rotate.Y_AXIS);
        renderState.node.setRotate(renderState.facingAngle);
        renderState.node.setOpacity(1.0 - fadeProgress);

        renderState.body.setRotationAxis(Rotate.Z_AXIS);
        renderState.body.setRotate(fishCorpseSideRoll(renderState, rollProgress));

        setUniformScale(renderState.node, SURFACE_FISH_CORPSE_VISUAL_SCALE);
    }

    private void updateUnderwaterFishCorpsePlaceholder(CorpseRenderState renderState, DeadAnimal corpse,
                                                       Vector2 renderPosition, World world, Vector2 lakeCenter,
                                                       double underwaterScale, double elapsedSeconds,
                                                       boolean vanishing) {
        Vector2 position = corpse == null
            ? renderState.lastPosition
            : (renderPosition == null ? corpse.getPosition() : renderPosition);
        renderState.lastPosition = position;

        Vector2 centered = toCenteredWorld(position, world);
        double rollProgress = clamp01((elapsedSeconds - renderState.createdAtSeconds) / CORPSE_ROLL_SECONDS);
        double fadeProgress = vanishing
            ? clamp01((elapsedSeconds - renderState.vanishStartSeconds) / CORPSE_FADE_SECONDS)
            : 0.0;
        double settleBob = Math.sin(elapsedSeconds * 3.2 + renderState.phaseOffset) * (1.0 - rollProgress) * 0.45;

        renderState.node.setTranslateX((centered.getX() - lakeCenter.getX()) * underwaterScale);
        renderState.node.setTranslateY(UNDERWATER_FISH_CORPSE_BOTTOM_Y + settleBob + fadeProgress * 2.0);
        renderState.node.setTranslateZ((centered.getY() - lakeCenter.getY()) * underwaterScale);
        renderState.node.setRotationAxis(Rotate.Y_AXIS);
        renderState.node.setRotate(renderState.facingAngle);
        renderState.node.setOpacity(1.0 - fadeProgress);

        renderState.body.setRotationAxis(Rotate.Z_AXIS);
        renderState.body.setRotate(fishCorpseSideRoll(renderState, rollProgress));

        setUniformScale(renderState.node, UNDERWATER_FISH_VISUAL_SCALE);
    }

    private double fishCorpseSideRoll(CorpseRenderState renderState, double rollProgress) {
        double side = Math.sin(renderState.phaseOffset) >= 0.0 ? 1.0 : -1.0;
        return side * (42.0 + rollProgress * 48.0);
    }

    private Group createCorpsePlaceholder(double corpseSize) {
        double size = Math.max(8.0, corpseSize);
        Group corpse = new Group();
        Group body = new Group();

        PhongMaterial hide = glossyMaterial(Color.rgb(111, 92, 72), Color.rgb(160, 134, 106), 5);
        PhongMaterial darkHide = glossyMaterial(Color.rgb(58, 50, 44), Color.rgb(96, 82, 70), 4);
        PhongMaterial pale = glossyMaterial(Color.rgb(207, 194, 172), Color.rgb(236, 226, 202), 8);
        PhongMaterial wound = glossyMaterial(Color.rgb(92, 32, 28), Color.rgb(140, 66, 54), 6);
        PhongMaterial bone = glossyMaterial(Color.rgb(224, 216, 194), Color.WHITE, 10);

        MeshView torso = createLowPolyPrism(size, -1.16, 0.46, -0.72, -0.78, 0.48, 0.40, 0.28, 0.30, hide);
        MeshView belly = createLowPolyPrism(size, -0.92, 0.36, -0.50, -0.56, 0.34, 0.30, 0.09, 0.10, pale);
        MeshView chest = createLowPolyPrism(size, 0.34, 0.88, -0.84, -1.04, 0.38, 0.30, 0.30, 0.36, darkHide);
        MeshView head = createLowPolyPrism(size, 0.78, 1.34, -1.14, -1.10, 0.28, 0.22, 0.22, 0.18, darkHide);
        MeshView muzzle = createLowPolyPrism(size, 1.26, 1.70, -1.05, -1.02, 0.18, 0.10, 0.10, 0.07, pale);

        Box woundPatch = createLowPolyBox(size, 0.30, 0.08, 0.42, -0.12, -0.43, -0.14, wound);
        woundPatch.getTransforms().add(new Rotate(8, Rotate.Z_AXIS));
        Box ribA = createLowPolyBox(size, 0.045, 0.08, 0.50, -0.22, -0.47, -0.18, bone);
        ribA.getTransforms().add(new Rotate(-18, Rotate.Z_AXIS));
        Box ribB = createLowPolyBox(size, 0.045, 0.08, 0.42, -0.05, -0.46, -0.04, bone);
        ribB.getTransforms().add(new Rotate(12, Rotate.Z_AXIS));
        Box nose = createLowPolyBox(size, 0.12, 0.06, 0.07, 0.0, -1.03, 1.72, darkHide);

        body.getChildren().addAll(
            torso,
            belly,
            chest,
            createCorpseLimb(size, -0.34, 0.50, true, hide, pale),
            createCorpseLimb(size, 0.34, 0.44, true, hide, pale),
            createCorpseLimb(size, -0.36, -0.76, false, hide, darkHide),
            createCorpseLimb(size, 0.36, -0.70, false, hide, darkHide),
            head,
            muzzle,
            nose,
            createCorpseTail(size, darkHide),
            woundPatch,
            ribA,
            ribB
        );

        corpse.getChildren().add(body);
        return corpse;
    }

    private Group createCorpseLimb(double size, double xScale, double zScale, boolean frontLeg,
                                   PhongMaterial upperMaterial, PhongMaterial pawMaterial) {
        Group limb = new Group();
        double foldSign = xScale < 0.0 ? -1.0 : 1.0;

        Box upper = createLowPolyBox(size, frontLeg ? 0.15 : 0.18, frontLeg ? 0.42 : 0.50,
            frontLeg ? 0.14 : 0.18, 0.0, -0.40, 0.0, upperMaterial);
        upper.getTransforms().addAll(new Rotate(frontLeg ? -18 : 24, Rotate.X_AXIS), new Rotate(foldSign * 18, Rotate.Z_AXIS));

        Box lower = createLowPolyBox(size, frontLeg ? 0.11 : 0.13, 0.36,
            frontLeg ? 0.12 : 0.14, foldSign * 0.06, -0.14, 0.14, upperMaterial);
        lower.getTransforms().addAll(new Rotate(frontLeg ? 30 : -24, Rotate.X_AXIS), new Rotate(foldSign * -12, Rotate.Z_AXIS));

        Box paw = createLowPolyBox(size, frontLeg ? 0.22 : 0.26, 0.08,
            frontLeg ? 0.24 : 0.30, foldSign * 0.12, 0.01, 0.24, pawMaterial);
        paw.getTransforms().add(new Rotate(14, Rotate.X_AXIS));

        limb.getChildren().addAll(upper, lower, paw);
        limb.setTranslateX(size * xScale);
        limb.setTranslateZ(size * zScale);
        return limb;
    }

    private Box createCorpseTail(double size, PhongMaterial material) {
        Box tail = createLowPolyBox(size, 0.10, 0.11, 0.66, 0.0, -0.72, -1.48, material);
        tail.getTransforms().addAll(new Rotate(-48, Rotate.X_AXIS), new Rotate(12, Rotate.Y_AXIS));
        return tail;
    }

    private Group createFishCorpsePlaceholder(double corpseSize) {
        double size = Math.max(5.0, corpseSize);
        Group corpse = new Group();
        Group body = new Group();
        Group tail = new Group();

        PhongMaterial dullOrange = glossyMaterial(Color.rgb(142, 94, 58), Color.rgb(190, 136, 82), 8);
        PhongMaterial paleOrange = glossyMaterial(Color.rgb(168, 126, 82), Color.rgb(214, 174, 120), 9);
        PhongMaterial fadedWhite = glossyMaterial(Color.rgb(190, 196, 198), Color.rgb(226, 230, 232), 12);
        PhongMaterial dark = glossyMaterial(Color.rgb(34, 38, 42), Color.rgb(72, 78, 84), 7);
        PhongMaterial cloudyEye = glossyMaterial(Color.rgb(172, 192, 198), Color.rgb(235, 244, 246), 8);
        PhongMaterial wound = glossyMaterial(Color.rgb(94, 30, 32), Color.rgb(150, 62, 64), 5);

        MeshView belly = createLowPolyPrism(size, -0.78, 0.84, 0.13, 0.11, 0.36, 0.32, 0.22, 0.18, paleOrange);
        MeshView back = createLowPolyPrism(size, -0.96, 0.72, -0.13, -0.10, 0.42, 0.36, 0.25, 0.21, dullOrange);
        MeshView nose = createLowPolyPrism(size, 0.68, 1.28, -0.04, -0.03, 0.34, 0.14, 0.23, 0.13, dullOrange);
        Box woundPatch = createLowPolyBox(size, 0.13, 0.08, 0.42, -0.34, 0.03, 0.18, wound);
        woundPatch.getTransforms().add(new Rotate(-12, Rotate.Z_AXIS));

        body.getChildren().addAll(
            back,
            belly,
            nose,
            createFishStripe(size, 0.72, fadedWhite, dark),
            createFishStripe(size, 0.04, fadedWhite, dark),
            createFishStripe(size, -0.62, fadedWhite, dark),
            createFishDorsalFin(size, -0.12, dullOrange, dark),
            createFishPelvicFin(size, -0.08, dullOrange, dark),
            createFishSideFin(size, -1, 0.36, dullOrange, dark),
            createFishSideFin(size, 1, 0.36, dullOrange, dark),
            createFishEye(size, -1, cloudyEye),
            createFishEye(size, 1, cloudyEye),
            woundPatch
        );

        tail.getChildren().addAll(
            createFishTail(size, 1, dullOrange, dark),
            createFishTail(size, -1, dullOrange, dark),
            createLowPolyBox(size, 0.18, 0.18, 0.20, 0.0, -0.02, 0.0, dullOrange)
        );
        tail.setTranslateZ(-size * 1.10);
        tail.getTransforms().add(new Rotate(-12, Rotate.Y_AXIS));

        body.getChildren().add(tail);
        corpse.getChildren().add(body);
        return corpse;
    }

    private static void tagLegGroup(Group leg, boolean frontLeg) {
        if (leg != null) {
            leg.setUserData(frontLeg ? FRONT_LEG_TAG : HIND_LEG_TAG);
        }
    }

    private static List<Group> collectTaggedLegs(Group root) {
        List<Group> legs = new ArrayList<>();
        collectTaggedLegs(root, legs);
        return legs;
    }

    private static void collectTaggedLegs(Node node, List<Group> legs) {
        if (!(node instanceof Group)) return;

        Group group = (Group) node;
        if (isLegGroup(group)) {
            legs.add(group);
            return;
        }

        for (Node child : group.getChildren()) {
            collectTaggedLegs(child, legs);
        }
    }

    private static boolean isLegGroup(Group group) {
        Object userData = group.getUserData();
        return userData instanceof String && ((String) userData).startsWith("leg:");
    }

    private static void tagHeadNodes(Node... nodes) {
        if (nodes == null) return;
        for (Node node : nodes) {
            if (node != null) {
                node.setUserData(HEAD_POSE_TAG);
            }
        }
    }

    private static void tagNeckNodes(Node... nodes) {
        if (nodes == null) return;
        for (Node node : nodes) {
            if (node != null) {
                node.setUserData(NECK_POSE_TAG);
            }
        }
    }

    private static List<Node> collectTaggedHeadNodes(Group root) {
        List<Node> headNodes = new ArrayList<>();
        collectTaggedHeadNodes(root, headNodes);
        return headNodes;
    }

    private static void collectTaggedHeadNodes(Node node, List<Node> headNodes) {
        if (node == null) return;
        if (isHeadPoseNode(node)) {
            headNodes.add(node);
            return;
        }

        if (node instanceof Group) {
            for (Node child : ((Group) node).getChildren()) {
                collectTaggedHeadNodes(child, headNodes);
            }
        }
    }

    private static boolean isHeadPoseNode(Node node) {
        return HEAD_POSE_TAG.equals(node.getUserData());
    }

    private static List<Node> collectTaggedNeckNodes(Group root) {
        List<Node> neckNodes = new ArrayList<>();
        collectTaggedNeckNodes(root, neckNodes);
        return neckNodes;
    }

    private static void collectTaggedNeckNodes(Node node, List<Node> neckNodes) {
        if (node == null) return;
        if (isNeckPoseNode(node)) {
            neckNodes.add(node);
            return;
        }

        if (node instanceof Group) {
            for (Node child : ((Group) node).getChildren()) {
                collectTaggedNeckNodes(child, neckNodes);
            }
        }
    }

    private static boolean isNeckPoseNode(Node node) {
        return NECK_POSE_TAG.equals(node.getUserData());
    }

    private static void tagBipedLegGroup(Group leg, boolean leftLeg) {
        if (leg != null) {
            leg.setUserData(leftLeg ? BIPED_LEFT_LEG_TAG : BIPED_RIGHT_LEG_TAG);
        }
    }

    private static void tagHunterWeaponGroup(Group weaponGroup) {
        if (weaponGroup != null) {
            weaponGroup.setUserData(HUNTER_WEAPON_TAG);
        }
    }

    private static void tagFeedingNeckBridge(Node bridge) {
        if (bridge != null) {
            bridge.setUserData(FEEDING_NECK_BRIDGE_TAG);
        }
    }

    private static List<Group> collectTaggedBipedLegs(Group root) {
        List<Group> legs = new ArrayList<>();
        collectTaggedBipedLegs(root, legs);
        return legs;
    }

    private static void collectTaggedBipedLegs(Node node, List<Group> legs) {
        if (!(node instanceof Group)) return;

        Group group = (Group) node;
        if (isBipedLegGroup(group)) {
            legs.add(group);
            return;
        }

        for (Node child : group.getChildren()) {
            collectTaggedBipedLegs(child, legs);
        }
    }

    private static boolean isBipedLegGroup(Group group) {
        Object userData = group.getUserData();
        return BIPED_LEFT_LEG_TAG.equals(userData) || BIPED_RIGHT_LEG_TAG.equals(userData);
    }

    private static Group findTaggedGroup(Group root, String tag) {
        if (root == null || tag == null) return null;
        if (tag.equals(root.getUserData())) return root;
        for (Node child : root.getChildren()) {
            if (child instanceof Group) {
                Group found = findTaggedGroup((Group) child, tag);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static Node findTaggedNode(Group root, String tag) {
        if (root == null || tag == null) return null;
        if (tag.equals(root.getUserData())) return root;
        for (Node child : root.getChildren()) {
            if (tag.equals(child.getUserData())) return child;
            if (child instanceof Group) {
                Node found = findTaggedNode((Group) child, tag);
                if (found != null) return found;
            }
        }
        return null;
    }

    private double updateGaitBlend(SurfaceMotionState motion, double rawSpeed,
                                   boolean moving, double elapsedSeconds,
                                   double fullStrideSpeed) {
        if (motion == null) return moving ? 1.0 : 0.0;

        double targetBlend = moving
            ? clamp01(rawSpeed / Math.max(1.0, fullStrideSpeed))
            : 0.0;
        if (moving) {
            targetBlend = Math.max(0.18, targetBlend);
        }

        if (!motion.gaitInitialized) {
            motion.gaitBlend = targetBlend;
            motion.lastGaitUpdateSeconds = elapsedSeconds;
            motion.gaitInitialized = true;
            return motion.gaitBlend;
        }

        double dt = clamp(elapsedSeconds - motion.lastGaitUpdateSeconds, 0.0, 0.10);
        motion.lastGaitUpdateSeconds = elapsedSeconds;
        double alpha = 1.0 - Math.exp(-GAIT_BLEND_SMOOTHING * dt);
        motion.gaitBlend += (targetBlend - motion.gaitBlend) * alpha;
        return motion.gaitBlend;
    }

    private void animateQuadrupedLegs(List<Group> legs, Animal animal, boolean moving,
                                      double elapsedSeconds, double phaseOffset,
                                      double strideFrequency, double swingAmplitude,
                                      double jointAmplitude, double movementBlend) {
        if (legs == null || legs.isEmpty() || animal == null) return;

        double cycle = elapsedSeconds * strideFrequency + phaseOffset;
        double liftAmount = clamp(animal.getSize() * 0.11, 0.8, 4.2);
        double idleShift = Math.sin(elapsedSeconds * 1.35 + phaseOffset) * 0.7;
        double activeBlend = moving ? clamp01(movementBlend) : 0.0;

        for (Group leg : legs) {
            boolean frontLeg = FRONT_LEG_TAG.equals(leg.getUserData());
            int sideSign = leg.getTranslateX() >= 0.0 ? 1 : -1;
            int diagonalSign = frontLeg ? sideSign : -sideSign;
            double phase = diagonalSign > 0 ? 0.0 : Math.PI;
            double stride = Math.sin(cycle + phase);
            double stepLift = Math.max(0.0, Math.cos(cycle + phase));
            double swing = activeBlend > 0.02 ? stride * swingAmplitude * activeBlend : idleShift;
            double lift = activeBlend > 0.02 ? stepLift * liftAmount * activeBlend : 0.0;

            leg.setRotationAxis(Rotate.X_AXIS);
            leg.setRotate(swing);
            leg.setTranslateY(-lift);

            animateLegJoints(leg, activeBlend > 0.02, stride, stepLift, swing, jointAmplitude * activeBlend, frontLeg);
        }
    }

    private void animateLegJoints(Group leg, boolean moving, double stride, double stepLift,
                                  double swing, double jointAmplitude, boolean frontLeg) {
        if (leg.getChildren().isEmpty()) return;

        Node upper = leg.getChildren().get(0);
        upper.setRotationAxis(Rotate.X_AXIS);
        upper.setRotate(moving ? -swing * 0.18 : 0.0);

        if (leg.getChildren().size() > 1) {
            Node lower = leg.getChildren().get(1);
            double kneeBend = moving
                ? Math.max(0.0, stepLift) * jointAmplitude + Math.max(0.0, -stride) * jointAmplitude * 0.35
                : 0.0;
            lower.setRotationAxis(Rotate.X_AXIS);
            lower.setRotate(frontLeg ? kneeBend - swing * 0.18 : -kneeBend - swing * 0.12);
        }

        if (leg.getChildren().size() > 2) {
            Node foot = leg.getChildren().get(2);
            double footRoll = moving ? -swing * 0.25 + stepLift * jointAmplitude * 0.16 : 0.0;
            foot.setRotationAxis(Rotate.X_AXIS);
            foot.setRotate(footRoll);
        }
    }

    private void animateBipedLegs(List<Group> legs, boolean moving,
                                  double elapsedSeconds, double phaseOffset,
                                  double strideFrequency, double swingAmplitude,
                                  double kneeAmplitude, double movementBlend) {
        if (legs == null || legs.isEmpty()) return;

        double activeBlend = moving ? clamp01(movementBlend) : 0.0;
        double cycle = elapsedSeconds * strideFrequency + phaseOffset;
        double idleShift = Math.sin(elapsedSeconds * 1.2 + phaseOffset) * 0.8;

        for (Group leg : legs) {
            boolean leftLeg = BIPED_LEFT_LEG_TAG.equals(leg.getUserData());
            double phase = leftLeg ? 0.0 : Math.PI;
            double stride = Math.sin(cycle + phase);
            double stepLift = Math.max(0.0, Math.cos(cycle + phase));
            double swing = activeBlend > 0.02 ? stride * swingAmplitude * activeBlend : idleShift;
            double lift = activeBlend > 0.02 ? stepLift * 1.6 * activeBlend : 0.0;
            Object baseYValue = leg.getProperties().get(BIPED_BASE_Y_KEY);
            double baseY;
            if (baseYValue instanceof Number) {
                baseY = ((Number) baseYValue).doubleValue();
            } else {
                baseY = leg.getTranslateY();
                leg.getProperties().put(BIPED_BASE_Y_KEY, baseY);
            }

            leg.setRotationAxis(Rotate.X_AXIS);
            leg.setRotate(swing);
            leg.setTranslateY(baseY - lift);

            animateBipedLegJoints(leg, activeBlend > 0.02, stride, stepLift, swing, kneeAmplitude * activeBlend);
        }
    }

    private void animateBipedLegJoints(Group leg, boolean moving, double stride,
                                       double stepLift, double swing, double kneeAmplitude) {
        if (leg.getChildren().isEmpty()) return;

        Node upper = leg.getChildren().get(0);
        upper.setRotationAxis(Rotate.X_AXIS);
        upper.setRotate(moving ? -swing * 0.16 : 0.0);

        if (leg.getChildren().size() > 1) {
            Node lower = leg.getChildren().get(1);
            double kneeBend = moving
                ? Math.max(0.0, stepLift) * kneeAmplitude + Math.max(0.0, -stride) * kneeAmplitude * 0.26
                : 0.0;
            lower.setRotationAxis(Rotate.X_AXIS);
            lower.setRotate(kneeBend);
        }

        if (leg.getChildren().size() > 2) {
            Node boot = leg.getChildren().get(2);
            double footRoll = moving ? -swing * 0.28 + stepLift * kneeAmplitude * 0.10 : 0.0;
            boot.setRotationAxis(Rotate.X_AXIS);
            boot.setRotate(footRoll);
        }
    }

    private void animateHunterWeapon(HunterRenderState renderState, Animal hunter, double elapsedSeconds) {
        if (renderState == null || renderState.weaponGroup == null || hunter == null) return;

        AnimalState state = hunter.getState();
        double target = 0.0;
        if (state == AnimalState.ATTACKING) {
            target = -2.5 + Math.sin(elapsedSeconds * 18.0 + renderState.phaseOffset) * 2.8;
        } else if (state == AnimalState.CHASING || state == AnimalState.HUNTING) {
            target = -3.0;
        }

        renderState.weaponGroup.setRotationAxis(Rotate.X_AXIS);
        renderState.weaponGroup.setRotate(target);
    }

    private void animateHeadPose(List<Node> headNodes, List<Node> neckNodes, Node feedingNeckBridge,
                                 Animal animal, SurfaceMotionState motion, double elapsedSeconds, double phaseOffset) {
        if ((headNodes == null || headNodes.isEmpty())
            && (neckNodes == null || neckNodes.isEmpty())
            && feedingNeckBridge == null) return;
        if (animal == null || motion == null) return;

        AnimalState state = animal.getState();
        double targetDip = targetHeadDip(animal);
        double chewing = state == AnimalState.EATING
            ? Math.sin(elapsedSeconds * 8.2 + phaseOffset) * 3.0
            : 0.0;
        double drinkingNod = state == AnimalState.DRINKING
            ? Math.sin(elapsedSeconds * 3.2 + phaseOffset) * 1.3
            : 0.0;
        double gaitBob = (state == AnimalState.EATING || state == AnimalState.DRINKING)
            ? 0.0
            : Math.sin(elapsedSeconds * 4.0 + phaseOffset) * 1.2 * motion.gaitBlend;

        if (!motion.headInitialized) {
            motion.headDip = targetDip;
            motion.lastHeadUpdateSeconds = elapsedSeconds;
            motion.headInitialized = true;
        } else {
            double dt = clamp(elapsedSeconds - motion.lastHeadUpdateSeconds, 0.0, 0.10);
            motion.lastHeadUpdateSeconds = elapsedSeconds;
            double alpha = 1.0 - Math.exp(-HEAD_POSE_SMOOTHING * dt);
            motion.headDip += (targetDip - motion.headDip) * alpha;
        }

        double pose = motion.headDip + chewing + drinkingNod + gaitBob;
        double loweredBlend = clamp01(Math.abs(motion.headDip) / 52.0);
        double dropY = animal.getSize() * headDropRatio(animal) * loweredBlend;
        double reachZ = animal.getSize() * headReachRatio(animal) * loweredBlend;
        updateFeedingNeckBridge(feedingNeckBridge, animal, dropY, reachZ, loweredBlend);
        for (Node node : headNodes) {
            node.setRotationAxis(Rotate.X_AXIS);
            node.setRotate(pose);
            node.setTranslateY(baseHeadTranslate(node, HEAD_BASE_TRANSLATE_Y_KEY, node.getTranslateY()) + dropY);
            node.setTranslateZ(baseHeadTranslate(node, HEAD_BASE_TRANSLATE_Z_KEY, node.getTranslateZ()) + reachZ);
        }

        if (neckNodes == null || neckNodes.isEmpty()) return;
        double neckBlend = neckPoseBlend(animal);
        double neckPose = motion.headDip * neckBlend + gaitBob * 0.55;
        double neckDropY = dropY * neckDropBlend(animal);
        double neckReachZ = reachZ * neckReachBlend(animal);
        for (Node node : neckNodes) {
            node.setRotationAxis(Rotate.X_AXIS);
            node.setRotate(neckPose);
            node.setTranslateY(baseHeadTranslate(node, HEAD_BASE_TRANSLATE_Y_KEY, node.getTranslateY()) + neckDropY);
            node.setTranslateZ(baseHeadTranslate(node, HEAD_BASE_TRANSLATE_Z_KEY, node.getTranslateZ()) + neckReachZ);
        }
    }

    private void updateFeedingNeckBridge(Node bridge, Animal animal, double dropY, double reachZ, double loweredBlend) {
        if (bridge == null || animal == null) return;

        AnimalState state = animal.getState();
        boolean active = (state == AnimalState.EATING || state == AnimalState.DRINKING) && loweredBlend > 0.12;
        bridge.setVisible(active);
        if (!active) return;

        double size = animal.getSize();
        double startY = -size * 1.08;
        double startZ = size * 0.98;
        double endY = -size * 1.26 + dropY * 0.86;
        double endZ = size * 1.42 + reachZ * 0.82;

        if (animal instanceof Rabbit) {
            startY = -size * 0.70;
            startZ = size * 0.62;
            endY = -size * 0.92 + dropY * 0.84;
            endZ = size * 1.04 + reachZ * 0.82;
        } else if (animal instanceof Elephant) {
            startY = -size * 1.18;
            startZ = size * 1.02;
            endY = -size * 1.25 + dropY * 0.62;
            endZ = size * 1.34 + reachZ * 0.58;
        } else if (animal instanceof Carnivore) {
            startY = -size * 1.14;
            startZ = size * 1.03;
            endY = -size * 1.28 + dropY * 0.84;
            endZ = size * 1.48 + reachZ * 0.84;
        }

        double dy = endY - startY;
        double dz = endZ - startZ;
        double length = Math.max(1.0, Math.sqrt(dy * dy + dz * dz));
        bridge.setTranslateY((startY + endY) * 0.5);
        bridge.setTranslateZ((startZ + endZ) * 0.5);
        bridge.setRotationAxis(Rotate.X_AXIS);
        bridge.setRotate(Math.toDegrees(-Math.atan2(dy, dz)));
        bridge.setScaleZ(length);
    }

    private double targetHeadDip(Animal animal) {
        AnimalState state = animal.getState();
        if (state == AnimalState.DRINKING) return -86.0;
        if (state == AnimalState.EATING) return animal instanceof Carnivore ? -82.0 : -74.0;
        if (state == AnimalState.ATTACKING) return -32.0;
        if (state == AnimalState.SEARCHING_FOOD && !(animal instanceof Carnivore)) return -16.0;
        return 0.0;
    }

    private double headDropRatio(Animal animal) {
        AnimalState state = animal.getState();
        if (state == AnimalState.DRINKING) {
            if (animal instanceof Rabbit) return 0.98;
            if (animal instanceof Elephant) return 1.18;
            return 1.46;
        }
        if (state == AnimalState.EATING) {
            if (animal instanceof Rabbit) return 0.92;
            if (animal instanceof Elephant) return 1.12;
            return animal instanceof Carnivore ? 1.48 : 1.38;
        }
        if (state == AnimalState.ATTACKING) return 0.35;
        if (state == AnimalState.SEARCHING_FOOD && !(animal instanceof Carnivore)) return 0.12;
        return 0.0;
    }

    private double headReachRatio(Animal animal) {
        AnimalState state = animal.getState();
        if (state == AnimalState.DRINKING) return animal instanceof Rabbit ? 0.24 : 0.42;
        if (state == AnimalState.EATING) return animal instanceof Carnivore ? 0.36 : 0.28;
        if (state == AnimalState.ATTACKING) return 0.14;
        if (state == AnimalState.SEARCHING_FOOD && !(animal instanceof Carnivore)) return 0.08;
        return 0.0;
    }

    private double neckPoseBlend(Animal animal) {
        AnimalState state = animal.getState();
        if (state == AnimalState.DRINKING) return 0.52;
        if (state == AnimalState.EATING) return animal instanceof Carnivore ? 0.50 : 0.44;
        if (state == AnimalState.ATTACKING) return 0.38;
        if (state == AnimalState.SEARCHING_FOOD && !(animal instanceof Carnivore)) return 0.35;
        return 0.0;
    }

    private double neckDropBlend(Animal animal) {
        AnimalState state = animal.getState();
        if (state == AnimalState.DRINKING) return 0.16;
        if (state == AnimalState.EATING) return animal instanceof Carnivore ? 0.18 : 0.15;
        if (state == AnimalState.ATTACKING) return 0.10;
        if (state == AnimalState.SEARCHING_FOOD && !(animal instanceof Carnivore)) return 0.06;
        return 0.0;
    }

    private double neckReachBlend(Animal animal) {
        AnimalState state = animal.getState();
        if (state == AnimalState.DRINKING) return 0.56;
        if (state == AnimalState.EATING) return animal instanceof Carnivore ? 0.58 : 0.50;
        if (state == AnimalState.ATTACKING) return 0.34;
        if (state == AnimalState.SEARCHING_FOOD && !(animal instanceof Carnivore)) return 0.20;
        return 0.0;
    }

    private double baseHeadTranslate(Node node, String key, double fallback) {
        Object value = node.getProperties().get(key);
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        node.getProperties().put(key, fallback);
        return fallback;
    }

    private double preferredFacingAngle(double fallbackAngle, Animal animal, World world, boolean moving) {
        if (animal == null || animal.getPosition() == null) return fallbackAngle;

        Vector2 focus = null;
        AnimalState state = animal.getState();
        if (state == AnimalState.DRINKING) {
            focus = waterFocusPoint(animal, world);
        } else if (state == AnimalState.CHASING || state == AnimalState.HUNTING) {
            Entity target = animal.getCombatTarget();
            if (target != null && target.isAlive() && target.getPosition() != null) {
                focus = target.getPosition();
            }
        } else if (state == AnimalState.EATING || state == AnimalState.ATTACKING) {
            focus = feedingFocusPoint(animal, world);
        }

        if (focus != null && animal.getPosition().distanceTo(focus) > 0.001) {
            return angleTo(animal.getPosition(), focus);
        }

        Vector2 velocity = animal.getVelocity();
        if (moving && velocity != null && velocity.length() > 0.001) {
            return Math.toDegrees(Math.atan2(velocity.getX(), velocity.getY()));
        }

        return fallbackAngle;
    }

    private Vector2 feedingFocusPoint(Animal animal, World world) {
        Entity target = animal.getCombatTarget();
        if (target != null && target.getPosition() != null) {
            return target.getPosition();
        }

        if (animal instanceof Carnivore) {
            DeadAnimal corpse = nearestVisibleCorpse(animal, world);
            return corpse == null ? null : corpse.getPosition();
        }

        Plant plant = nearestVisiblePlant(animal, world);
        return plant == null ? null : plant.getPosition();
    }

    private DeadAnimal nearestVisibleCorpse(Animal animal, World world) {
        if (animal == null || animal.getPosition() == null || world == null) return null;
        return world.findNearestVisibleCorpse(animal.getPosition(), Math.max(animal.getVisionRange(), animal.getInteractDistance() * 3.0))
            .orElse(null);
    }

    private Plant nearestVisiblePlant(Animal animal, World world) {
        if (animal == null || world == null) return null;
        return world.findNearestVisiblePlant(animal, Math.max(animal.getVisionRange(), animal.getInteractDistance() * 3.0))
            .orElse(null);
    }

    private Vector2 waterFocusPoint(Animal animal, World world) {
        if (animal == null || animal.getPosition() == null || world == null) return null;

        Vector2 knownWater = animal.getKnownWaterPosition();
        if (knownWater != null && animal.getPosition().distanceTo(knownWater) > 0.5) {
            return knownWater;
        }

        Lake lake = world.findNearestVisibleLake(
            animal.getPosition(),
            Math.max(animal.getVisionRange(), animal.getInteractDistance() * 4.0)
        ).orElse(null);
        if (lake == null) {
            lake = world.findNearestLake(animal.getPosition()).orElse(null);
        }
        if (lake == null) return null;

        Vector2 shorePoint = lake.getNearestShorePoint(animal.getPosition());
        if (shorePoint != null && animal.getPosition().distanceTo(shorePoint) > 0.5) {
            return shorePoint;
        }
        return lake.getShape() == null ? lake.getPosition() : lake.getShape().getCenter();
    }

    private double angleTo(Vector2 from, Vector2 to) {
        return Math.toDegrees(Math.atan2(to.getX() - from.getX(), to.getY() - from.getY()));
    }

    private void applySurfaceMotion(SurfaceMotionState motion, Group node, Vector2 centered,
                                    double targetY, double targetYaw, double elapsedSeconds) {
        if (motion == null || node == null || centered == null) return;

        if (!motion.initialized) {
            motion.x = centered.getX();
            motion.y = targetY;
            motion.z = centered.getY();
            motion.yaw = targetYaw;
            motion.lastTransformUpdateSeconds = elapsedSeconds;
            motion.initialized = true;
        } else {
            double dt = clamp(elapsedSeconds - motion.lastTransformUpdateSeconds, 0.0, 0.10);
            motion.lastTransformUpdateSeconds = elapsedSeconds;
            double positionAlpha = 1.0 - Math.exp(-SURFACE_POSITION_SMOOTHING * dt);
            double yawAlpha = 1.0 - Math.exp(-SURFACE_YAW_SMOOTHING * dt);

            motion.x += (centered.getX() - motion.x) * positionAlpha;
            motion.y += (targetY - motion.y) * positionAlpha;
            motion.z += (centered.getY() - motion.z) * positionAlpha;
            motion.yaw = smoothAngleDegrees(motion.yaw, targetYaw, yawAlpha);
        }

        node.setTranslateX(motion.x);
        node.setTranslateY(motion.y);
        node.setTranslateZ(motion.z);
        node.setRotationAxis(Rotate.Y_AXIS);
        node.setRotate(motion.yaw);
    }

    private double smoothAngleDegrees(double current, double target, double alpha) {
        double diff = ((target - current + 540.0) % 360.0) - 180.0;
        return current + diff * clamp01(alpha);
    }

    private Vector2 visualLandPosition(Animal animal, World world) {
        if (animal == null || animal.getPosition() == null) return null;
        if (world == null || animal.getState() != AnimalState.CHASING) {
            return animal.getPosition();
        }

        Entity target = animal.getCombatTarget();
        if (target == null || !target.isAlive() || target.getPosition() == null) {
            return animal.getPosition();
        }

        Vector2 away = animal.getPosition().subtract(target.getPosition());
        if (away.length() < 0.001) {
            Vector2 velocity = animal.getVelocity();
            away = velocity != null && velocity.length() > 0.001
                ? velocity.normalize().scale(-1.0)
                : new Vector2(1.0, 0.0);
        } else {
            away = away.normalize();
        }

        double desiredCenterDistance = animal.getBodyRadius()
            + target.getSize() * 0.5
            + animal.getAttackRange()
            + Math.max(CHASE_VISUAL_MIN_EDGE_GAP, animal.getSize() * 0.75);
        double currentCenterDistance = animal.getPosition().distanceTo(target.getPosition());
        if (currentCenterDistance >= desiredCenterDistance) {
            return animal.getPosition();
        }

        return target.getPosition().add(away.scale(desiredCenterDistance));
    }

    private Group createRabbitPlaceholder(double animalSize) {
        double size = Math.max(7.0, animalSize);
        Group rabbit = new Group();

        PhongMaterial fur = glossyMaterial(Color.rgb(100, 104, 106), Color.rgb(158, 162, 164), 6);
        PhongMaterial lightFur = glossyMaterial(Color.rgb(132, 136, 138), Color.rgb(184, 188, 190), 8);
        PhongMaterial darkFur = glossyMaterial(Color.rgb(68, 70, 72), Color.rgb(118, 120, 122), 5);
        PhongMaterial earInner = glossyMaterial(Color.rgb(172, 106, 118), Color.rgb(224, 154, 166), 8);
        PhongMaterial eye = glossyMaterial(Color.rgb(14, 14, 15), Color.rgb(80, 80, 82), 12);
        PhongMaterial noseMaterial = glossyMaterial(Color.rgb(48, 42, 43), Color.rgb(112, 92, 94), 10);

        MeshView rump = createLowPolyPrism(size, -1.12, -0.42, -0.50, -0.52, 0.38, 0.48, 0.30, 0.34, fur);
        MeshView body = createLowPolyPrism(size, -0.52, 0.46, -0.50, -0.64, 0.50, 0.40, 0.32, 0.36, fur);
        MeshView chest = createLowPolyPrism(size, 0.34, 0.82, -0.64, -0.86, 0.36, 0.28, 0.34, 0.36, lightFur);
        MeshView belly = createLowPolyPrism(size, -0.44, 0.50, -0.24, -0.34, 0.34, 0.28, 0.09, 0.10, darkFur);
        MeshView head = createLowPolyPrism(size, 0.70, 1.28, -1.02, -1.00, 0.34, 0.25, 0.30, 0.22, lightFur);
        MeshView muzzle = createLowPolyPrism(size, 1.18, 1.62, -0.94, -0.90, 0.22, 0.12, 0.15, 0.09, lightFur);
        MeshView lowerJaw = createLowPolyPrism(size, 1.18, 1.54, -0.80, -0.76, 0.20, 0.12, 0.06, 0.04, darkFur);

        Box nose = createLowPolyBox(size, 0.13, 0.07, 0.07, 0.0, -0.92, 1.66, noseMaterial);

        Box leftEye = createLowPolyBox(size, 0.075, 0.055, 0.045, -0.24, -1.12, 1.24, eye);
        leftEye.getTransforms().add(new Rotate(-12, Rotate.Y_AXIS));
        Box rightEye = createLowPolyBox(size, 0.075, 0.055, 0.045, 0.24, -1.12, 1.24, eye);
        rightEye.getTransforms().add(new Rotate(12, Rotate.Y_AXIS));

        Group leftEar = createRabbitEar(size, -1, fur, earInner);
        Group rightEar = createRabbitEar(size, 1, fur, earInner);

        MeshView tail = createLowPolyPrism(size, -1.32, -1.04, -0.54, -0.62, 0.13, 0.20, 0.12, 0.16, lightFur);
        Box feedingNeckBridge = createFeedingNeckBridge(size, 0.24, 0.16, lightFur);

        tagHeadNodes(head, muzzle, lowerJaw, nose, leftEye, rightEye, leftEar, rightEar);

        rabbit.getChildren().addAll(
            rump,
            body,
            chest,
            belly,
            createRabbitLeg(size, -0.28, 0.42, true, lightFur, darkFur),
            createRabbitLeg(size, 0.28, 0.42, true, lightFur, darkFur),
            createRabbitLeg(size, -0.38, -0.58, false, fur, darkFur),
            createRabbitLeg(size, 0.38, -0.58, false, fur, darkFur),
            feedingNeckBridge,
            head,
            muzzle,
            lowerJaw,
            nose,
            leftEye,
            rightEye,
            leftEar,
            rightEar,
            tail
        );
        return rabbit;
    }

    private Group createRabbitEar(double size, int side, PhongMaterial fur, PhongMaterial inner) {
        Group ear = new Group();
        MeshView outer = createRabbitEarPlate(size, side, 0.24, 0.88, 0.14, fur, 0.0);
        MeshView innerPatch = createRabbitEarPlate(size, side, 0.13, 0.64, 0.08, inner, 0.025);
        ear.getChildren().addAll(outer, innerPatch);
        return ear;
    }

    private MeshView createRabbitEarPlate(double size, int side, double width, double height,
                                          double baseWidth, PhongMaterial material, double zOffset) {
        TriangleMesh mesh = new TriangleMesh();
        float rootX = (float) (side * size * 0.17);
        float outerRootX = (float) (side * size * (0.17 + baseWidth));
        float tipInnerX = (float) (side * size * (0.12 + width * 0.10));
        float tipOuterX = (float) (side * size * (0.12 + width));
        float yRoot = (float) (-size * 1.22);
        float yTip = (float) (yRoot - size * height);
        float zRoot = (float) (size * (0.72 + zOffset));
        float zTip = (float) (size * (0.62 + zOffset));

        mesh.getPoints().addAll(
            rootX, yRoot, zRoot,
            outerRootX, yRoot - (float) (size * 0.03), zRoot - (float) (size * 0.08),
            tipOuterX, yTip, zTip - (float) (size * 0.04),
            tipInnerX, yTip + (float) (size * 0.04), zTip + (float) (size * 0.04)
        );
        mesh.getTexCoords().addAll(0, 0);
        mesh.getFaces().addAll(
            0, 0, 1, 0, 2, 0,
            0, 0, 2, 0, 3, 0
        );
        mesh.getFaceSmoothingGroups().addAll(0, 0);

        MeshView plate = new MeshView(mesh);
        plate.setCullFace(CullFace.NONE);
        plate.setMaterial(material);
        return plate;
    }

    private Group createRabbitLeg(double size, double xScale, double zScale, boolean frontLeg,
                                  PhongMaterial legMaterial, PhongMaterial footMaterial) {
        Group leg = new Group();
        tagLegGroup(leg, frontLeg);
        double lowerZ = frontLeg ? 0.02 : -0.04;
        double footDepth = frontLeg ? 0.30 : 0.46;
        double footZ = frontLeg ? 0.16 : 0.04;

        Box upper = createLowPolyBox(size, frontLeg ? 0.11 : 0.15, frontLeg ? 0.36 : 0.44,
            frontLeg ? 0.12 : 0.18, 0.0, frontLeg ? -0.34 : -0.32, lowerZ, legMaterial);
        upper.getTransforms().add(new Rotate(frontLeg ? -4 : 18, Rotate.X_AXIS));

        Box lower = createLowPolyBox(size, frontLeg ? 0.085 : 0.11, 0.32,
            frontLeg ? 0.10 : 0.12, 0.0, -0.12, lowerZ + (frontLeg ? 0.02 : 0.06), legMaterial);
        lower.getTransforms().add(new Rotate(frontLeg ? 6 : -12, Rotate.X_AXIS));

        Box foot = createLowPolyBox(size, frontLeg ? 0.16 : 0.22, 0.08, footDepth, 0.0, -0.005, footZ, footMaterial);
        foot.getTransforms().add(new Rotate(frontLeg ? 8 : -8, Rotate.X_AXIS));

        leg.getChildren().addAll(upper, lower, foot);
        leg.setTranslateX(size * xScale);
        leg.setTranslateZ(size * zScale);
        return leg;
    }

    private void updateRabbitPlaceholder(RabbitRenderState renderState, Animal animal, World world, double elapsedSeconds) {
        Vector2 centered = toCenteredWorld(visualLandPosition(animal, world), world);
        Vector2 velocity = animal.getVelocity();
        double speed = velocity == null ? 0.0 : velocity.length();
        boolean moving = speed > 1.5;
        double gaitBlend = updateGaitBlend(renderState.motion, speed, moving, elapsedSeconds, animal.getSpeed() * 2.4);

        renderState.facingAngle = preferredFacingAngle(renderState.facingAngle, animal, world, moving);

        double hopAmplitude = rabbitHopAmplitude(animal, moving);
        double hopFrequency = animal.getState() == AnimalState.FLEEING ? 12.0 : 8.0;
        double hop = moving
            ? Math.abs(Math.sin(elapsedSeconds * hopFrequency + renderState.phaseOffset)) * hopAmplitude * gaitBlend
            : 0.0;

        applySurfaceMotion(renderState.motion, renderState.node, centered, -hop, renderState.facingAngle, elapsedSeconds);
        animateQuadrupedLegs(
            renderState.legs,
            animal,
            gaitBlend > 0.04,
            elapsedSeconds,
            renderState.phaseOffset,
            hopFrequency,
            animal.getState() == AnimalState.FLEEING ? 18.0 : 12.0,
            16.0,
            gaitBlend
        );
        animateHeadPose(renderState.headNodes, renderState.neckNodes, renderState.feedingNeckBridge, animal, renderState.motion, elapsedSeconds, renderState.phaseOffset);
        double scale = (animal.isJuvenile() ? 0.70 : 1.0) * SURFACE_ANIMAL_VISUAL_SCALE;
        setUniformScale(renderState.node, scale);
    }

    private double rabbitHopAmplitude(Animal animal, boolean moving) {
        if (!moving) return 0.0;
        AnimalState state = animal.getState();
        if (state == AnimalState.FLEEING) return 3.4;
        if (state == AnimalState.SEARCHING_FOOD || state == AnimalState.SEARCHING_WATER || state == AnimalState.MATE_SEARCHING) return 2.4;
        if (state == AnimalState.EATING || state == AnimalState.DRINKING || state == AnimalState.RESTING) return 0.6;
        return 1.7;
    }

    private Group createHunterPlaceholder(double animalSize) {
        double size = Math.max(14.0, animalSize * 0.82);
        Group hunter = new Group();

        PhongMaterial skin = glossyMaterial(Color.rgb(134, 94, 62), Color.rgb(205, 157, 106), 8);
        PhongMaterial shirt = glossyMaterial(Color.rgb(113, 136, 86), Color.rgb(176, 190, 122), 7);
        PhongMaterial vest = glossyMaterial(Color.rgb(128, 73, 38), Color.rgb(190, 118, 62), 8);
        PhongMaterial pants = glossyMaterial(Color.rgb(108, 68, 38), Color.rgb(166, 108, 62), 7);
        PhongMaterial boots = glossyMaterial(Color.rgb(52, 42, 32), Color.rgb(98, 78, 56), 5);
        PhongMaterial leather = glossyMaterial(Color.rgb(83, 54, 34), Color.rgb(150, 96, 56), 7);
        PhongMaterial metal = glossyMaterial(Color.rgb(34, 38, 40), Color.rgb(116, 126, 128), 18);
        PhongMaterial rifleWood = glossyMaterial(Color.rgb(146, 86, 46), Color.rgb(208, 132, 72), 10);
        PhongMaterial lightTrim = glossyMaterial(Color.rgb(210, 190, 128), Color.rgb(244, 226, 170), 12);

        MeshView torso = createLowPolyPrism(size, -0.20, 0.42, -1.12, -1.48, 0.32, 0.38, 0.30, 0.38, shirt);
        MeshView vestFront = createLowPolyPrism(size, -0.02, 0.48, -1.08, -1.46, 0.34, 0.40, 0.23, 0.29, vest);
        Box belt = createLowPolyBox(size, 0.78, 0.08, 0.42, 0.0, -0.98, 0.08, leather);
        Box buckle = createLowPolyBox(size, 0.18, 0.10, 0.045, 0.0, -0.98, 0.31, lightTrim);
        Box leftPouch = createLowPolyBox(size, 0.18, 0.26, 0.16, -0.34, -0.86, 0.18, leather);
        Box rightPouch = createLowPolyBox(size, 0.18, 0.26, 0.16, 0.34, -0.86, 0.18, leather);
        Box backpack = createLowPolyBox(size, 0.58, 0.70, 0.20, 0.0, -1.38, -0.28, leather);

        MeshView neck = createLowPolyPrism(size, -0.02, 0.16, -1.76, -1.77, 0.12, 0.13, 0.12, 0.11, skin);
        MeshView head = createLowPolyPrism(size, -0.05, 0.40, -2.08, -2.10, 0.23, 0.20, 0.26, 0.23, skin);
        MeshView jaw = createLowPolyPrism(size, 0.24, 0.52, -1.99, -1.98, 0.16, 0.12, 0.08, 0.06, skin);
        Box nose = createLowPolyBox(size, 0.08, 0.06, 0.10, 0.0, -2.10, 0.54, skin);
        Box leftEye = createLowPolyBox(size, 0.045, 0.030, 0.035, -0.11, -2.16, 0.42, metal);
        Box rightEye = createLowPolyBox(size, 0.045, 0.030, 0.035, 0.11, -2.16, 0.42, metal);

        Group hat = createHunterHat(size, leather, lightTrim);
        Group weaponGroup = createHunterWeaponGroup(size, shirt, leather, rifleWood, metal);
        tagHunterWeaponGroup(weaponGroup);
        tagNeckNodes(neck);
        tagHeadNodes(head, jaw, nose, leftEye, rightEye, hat);

        hunter.getChildren().addAll(
            createHunterLeg(size, -0.20, true, pants, boots),
            createHunterLeg(size, 0.20, false, pants, boots),
            torso,
            vestFront,
            backpack,
            belt,
            buckle,
            leftPouch,
            rightPouch,
            neck,
            head,
            jaw,
            nose,
            leftEye,
            rightEye,
            hat,
            weaponGroup
        );
        return hunter;
    }

    private Group createHunterLeg(double size, double xScale, boolean leftLeg,
                                  PhongMaterial pants, PhongMaterial boots) {
        Group leg = new Group();
        tagBipedLegGroup(leg, leftLeg);
        leg.setTranslateX(size * xScale);
        leg.setTranslateY(-size * 1.05);
        leg.setTranslateZ(-size * 0.03);
        leg.getProperties().put(BIPED_BASE_Y_KEY, leg.getTranslateY());

        Box upper = createLowPolyBox(size, 0.20, 0.54, 0.22, 0.0, 0.25, 0.0, pants);
        Box lower = createLowPolyBox(size, 0.17, 0.56, 0.20, 0.0, 0.70, 0.02, pants);
        Box boot = createLowPolyBox(size, 0.24, 0.15, 0.38, 0.0, 1.05, 0.10, boots);
        Box bootCuff = createLowPolyBox(size, 0.22, 0.14, 0.22, 0.0, 0.89, 0.02, boots);

        leg.getChildren().addAll(upper, lower, boot, bootCuff);
        return leg;
    }

    private Group createHunterHat(double size, PhongMaterial leather, PhongMaterial trim) {
        Group hat = new Group();
        Box brim = createLowPolyBox(size, 0.68, 0.035, 0.50, 0.0, -2.36, 0.22, leather);
        brim.getTransforms().add(new Rotate(-6, Rotate.X_AXIS));
        Box crown = createLowPolyBox(size, 0.42, 0.28, 0.34, 0.0, -2.50, 0.16, leather);
        Box band = createLowPolyBox(size, 0.45, 0.045, 0.36, 0.0, -2.42, 0.17, trim);
        Box frontBrim = createLowPolyBox(size, 0.50, 0.035, 0.26, 0.0, -2.35, 0.48, leather);
        frontBrim.getTransforms().add(new Rotate(-14, Rotate.X_AXIS));
        hat.getChildren().addAll(brim, crown, band, frontBrim);
        return hat;
    }

    private Group createHunterWeaponGroup(double size, PhongMaterial sleeve,
                                          PhongMaterial leather,
                                          PhongMaterial rifleWood,
                                          PhongMaterial metal) {
        Group weapon = new Group();
        weapon.setTranslateY(-size * 1.58);
        weapon.setTranslateZ(size * 0.08);

        Box leftShoulder = createLowPolyBox(size, 0.18, 0.18, 0.16, -0.42, -0.02, 0.04, sleeve);
        Box rightShoulder = createLowPolyBox(size, 0.18, 0.18, 0.16, 0.42, -0.02, 0.04, sleeve);

        Box leftUpperArm = createLowPolyBox(size, 0.16, 0.46, 0.16, -0.48, 0.12, 0.15, sleeve);
        leftUpperArm.getTransforms().addAll(new Rotate(-34, Rotate.X_AXIS), new Rotate(-18, Rotate.Z_AXIS));
        Box rightUpperArm = createLowPolyBox(size, 0.16, 0.46, 0.16, 0.48, 0.12, 0.15, sleeve);
        rightUpperArm.getTransforms().addAll(new Rotate(-34, Rotate.X_AXIS), new Rotate(18, Rotate.Z_AXIS));

        Box leftForearm = createLowPolyBox(size, 0.14, 0.44, 0.14, -0.30, -0.08, 0.48, sleeve);
        leftForearm.getTransforms().addAll(new Rotate(-68, Rotate.X_AXIS), new Rotate(13, Rotate.Z_AXIS));
        Box rightForearm = createLowPolyBox(size, 0.14, 0.44, 0.14, 0.30, -0.08, 0.48, sleeve);
        rightForearm.getTransforms().addAll(new Rotate(-68, Rotate.X_AXIS), new Rotate(-13, Rotate.Z_AXIS));

        Box leftHand = createLowPolyBox(size, 0.13, 0.10, 0.12, -0.15, -0.20, 0.66, leather);
        Box rightHand = createLowPolyBox(size, 0.13, 0.10, 0.12, 0.15, -0.20, 0.66, leather);

        Box rifleBarrel = createLowPolyBox(size, 0.055, 0.055, 1.18, 0.0, -0.20, 0.96, metal);
        Box muzzle = createLowPolyBox(size, 0.09, 0.09, 0.16, 0.0, -0.20, 1.58, metal);
        Box stock = createLowPolyBox(size, 0.22, 0.18, 0.34, 0.0, -0.13, 0.24, rifleWood);
        Box body = createLowPolyBox(size, 0.18, 0.12, 0.34, 0.0, -0.19, 0.52, rifleWood);
        Box scope = createLowPolyBox(size, 0.16, 0.06, 0.34, 0.0, -0.31, 0.68, metal);
        Box triggerGuard = createLowPolyBox(size, 0.12, 0.06, 0.08, 0.0, -0.07, 0.50, metal);

        Box strapA = createLowPolyBox(size, 0.045, 0.42, 0.045, -0.22, -0.05, 0.10, leather);
        strapA.getTransforms().add(new Rotate(-32, Rotate.Z_AXIS));
        Box strapB = createLowPolyBox(size, 0.045, 0.42, 0.045, 0.22, -0.05, 0.10, leather);
        strapB.getTransforms().add(new Rotate(32, Rotate.Z_AXIS));

        weapon.getChildren().addAll(
            leftShoulder,
            rightShoulder,
            leftUpperArm,
            rightUpperArm,
            leftForearm,
            rightForearm,
            leftHand,
            rightHand,
            stock,
            body,
            rifleBarrel,
            muzzle,
            scope,
            triggerGuard,
            strapA,
            strapB
        );
        return weapon;
    }

    private void updateHunterPlaceholder(HunterRenderState renderState, Animal animal, World world, double elapsedSeconds) {
        Vector2 centered = toCenteredWorld(visualLandPosition(animal, world), world);
        Vector2 velocity = animal.getVelocity();
        double speed = velocity == null ? 0.0 : velocity.length();
        boolean moving = speed > 1.0;
        double gaitBlend = updateGaitBlend(renderState.motion, speed, moving, elapsedSeconds, animal.getSpeed() * 1.9);

        renderState.facingAngle = preferredFacingAngle(renderState.facingAngle, animal, world, moving);

        AnimalState state = animal.getState();
        double strideFrequency = hunterStrideFrequency(state);
        double stride = moving ? Math.sin(elapsedSeconds * strideFrequency + renderState.phaseOffset) : 0.0;
        double bodyBob = Math.abs(stride) * hunterStrideAmplitude(state, moving) * gaitBlend;

        applySurfaceMotion(renderState.motion, renderState.node, centered, -bodyBob, renderState.facingAngle, elapsedSeconds);
        animateBipedLegs(
            renderState.legs,
            gaitBlend > 0.04,
            elapsedSeconds,
            renderState.phaseOffset,
            strideFrequency,
            state == AnimalState.CHASING || state == AnimalState.HUNTING ? 18.0 : 12.0,
            20.0,
            gaitBlend
        );
        animateHeadPose(renderState.headNodes, renderState.neckNodes, renderState.feedingNeckBridge, animal, renderState.motion, elapsedSeconds, renderState.phaseOffset);
        animateHunterWeapon(renderState, animal, elapsedSeconds);

        double scale = (animal.isJuvenile() ? 0.72 : 1.0) * SURFACE_ANIMAL_VISUAL_SCALE;
        setUniformScale(renderState.node, scale);
    }

    private double hunterStrideFrequency(AnimalState state) {
        if (state == AnimalState.CHASING || state == AnimalState.HUNTING) return 9.2;
        if (state == AnimalState.SEARCHING_FOOD || state == AnimalState.SEARCHING_WATER || state == AnimalState.WANDERING) return 6.2;
        return 3.4;
    }

    private double hunterStrideAmplitude(AnimalState state, boolean moving) {
        if (!moving) return 0.0;
        if (state == AnimalState.CHASING || state == AnimalState.HUNTING) return 1.8;
        if (state == AnimalState.SEARCHING_FOOD || state == AnimalState.SEARCHING_WATER || state == AnimalState.WANDERING) return 0.9;
        return 0.35;
    }

    private AlgaeRenderState createAlgaeRenderState(Algae algae) {
        double size = Math.max(4.0, algae.getSize());
        String id = algae.getId();
        Group algaeGroup = new Group();

        PhongMaterial stem = glossyMaterial(Color.rgb(32, 190, 126), Color.rgb(110, 255, 196), 18);
        PhongMaterial bright = glossyMaterial(Color.rgb(66, 236, 164), Color.rgb(152, 255, 218), 22);
        PhongMaterial teal = glossyMaterial(Color.rgb(44, 205, 182), Color.rgb(130, 255, 230), 24);
        PhongMaterial shadow = glossyMaterial(Color.rgb(24, 142, 96), Color.rgb(74, 218, 158), 12);

        algaeGroup.getChildren().addAll(
            createAlgaeBlade(size, -0.58, 0.0, 34.0, 0.56, 0.32, stem, bright, id, 11),
            createAlgaeBlade(size, 0.0, 0.05, 52.0, 0.82, 0.20, teal, bright, id, 17),
            createAlgaeBlade(size, 0.56, -0.04, 38.0, 0.58, -0.28, stem, bright, id, 23),
            createAlgaeBlade(size, -0.18, -0.28, 30.0, 0.42, -0.42, shadow, stem, id, 29),
            createAlgaeBlade(size, 0.26, 0.28, 28.0, 0.38, 0.38, shadow, stem, id, 31)
        );

        return new AlgaeRenderState(
            algaeGroup,
            deterministicRange(id, 61, 0.65, 1.15),
            deterministicRange(id, 67, 1.8, 4.8),
            deterministicRange(id, 71, 0.0, Math.PI * 2.0)
        );
    }

    private MeshView createAlgaeBlade(double size, double xOffset, double zOffset, double height,
                                      double width, double lean, PhongMaterial lowerMaterial,
                                      PhongMaterial upperMaterial, String id, int salt) {
        int segments = 7;
        TriangleMesh mesh = new TriangleMesh();
        for (int i = 0; i <= segments; i++) {
            double t = i / (double) segments;
            double taper = 1.0 - t * 0.72;
            double localWidth = size * width * taper;
            double wave = Math.sin(t * Math.PI * 2.8 + deterministicRange(id, salt, -1.8, 1.8)) * size * 0.24;
            double centerX = size * xOffset + wave + size * lean * t;
            double y = -height * t;
            double z = size * zOffset + Math.sin(t * Math.PI * 1.6 + salt) * size * 0.14;

            mesh.getPoints().addAll(
                (float) (centerX - localWidth * 0.5), (float) y, (float) z,
                (float) (centerX + localWidth * 0.5), (float) y, (float) z
            );
            mesh.getTexCoords().addAll((float) t, 0, (float) t, 1);
        }

        for (int i = 0; i < segments; i++) {
            int a = i * 2;
            int b = a + 1;
            int c = a + 2;
            int d = a + 3;
            mesh.getFaces().addAll(a, a, c, c, b, b);
            mesh.getFaces().addAll(b, b, c, c, d, d);
            mesh.getFaceSmoothingGroups().addAll(0, 0);
        }

        MeshView blade = new MeshView(mesh);
        blade.setCullFace(CullFace.NONE);
        blade.setMaterial(glossyMaterial(
            interpolateColor(lowerMaterial.getDiffuseColor(), upperMaterial.getDiffuseColor(), 0.62),
            upperMaterial.getSpecularColor(),
            18
        ));
        return blade;
    }

    private FishRenderState createFishRenderState(double animalSize, String id) {
        double size = Math.max(5.0, animalSize);
        Group fish = new Group();
        Group body = new Group();
        Group tail = new Group();

        PhongMaterial orange = glossyMaterial(Color.rgb(225, 112, 26), Color.rgb(255, 173, 68), 18);
        PhongMaterial brightOrange = glossyMaterial(Color.rgb(241, 134, 36), Color.rgb(255, 196, 92), 20);
        PhongMaterial white = glossyMaterial(Color.rgb(232, 235, 238), Color.WHITE, 28);
        PhongMaterial dark = glossyMaterial(Color.rgb(26, 30, 38), Color.rgb(70, 76, 90), 12);
        PhongMaterial eye = glossyMaterial(Color.rgb(8, 12, 18), Color.rgb(84, 94, 112), 24);

        MeshView belly = createLowPolyPrism(size, -0.78, 0.84, 0.13, 0.11, 0.36, 0.32, 0.22, 0.18, brightOrange);
        MeshView back = createLowPolyPrism(size, -0.96, 0.72, -0.13, -0.10, 0.42, 0.36, 0.25, 0.21, orange);
        MeshView nose = createLowPolyPrism(size, 0.68, 1.28, -0.04, -0.03, 0.34, 0.14, 0.23, 0.13, orange);

        body.getChildren().addAll(
            back,
            belly,
            nose,
            createFishStripe(size, 0.72, white, dark),
            createFishStripe(size, 0.04, white, dark),
            createFishStripe(size, -0.62, white, dark),
            createFishDorsalFin(size, -0.12, orange, dark),
            createFishPelvicFin(size, -0.08, orange, dark),
            createFishSideFin(size, -1, 0.36, orange, dark),
            createFishSideFin(size, 1, 0.36, orange, dark),
            createFishEye(size, -1, eye),
            createFishEye(size, 1, eye)
        );

        tail.getChildren().addAll(
            createFishTail(size, 1, orange, dark),
            createFishTail(size, -1, orange, dark),
            createLowPolyBox(size, 0.18, 0.18, 0.20, 0.0, -0.02, 0.0, orange)
        );
        tail.setTranslateZ(-size * 1.10);

        fish.getChildren().addAll(body, tail);
        return new FishRenderState(
            fish,
            body,
            tail,
            deterministicRange(id, 31, FISH_MIN_SWIM_Y + 22.0, FISH_MAX_SWIM_Y - 14.0),
            deterministicRange(id, 37, 18.0, 42.0),
            deterministicRange(id, 41, 0.55, 1.25),
            deterministicRange(id, 43, 4.2, 7.8),
            deterministicRange(id, 47, 0.0, Math.PI * 2.0)
        );
    }

    private Group createFishStripe(double size, double z, PhongMaterial white, PhongMaterial dark) {
        Group stripe = new Group();
        stripe.getChildren().addAll(
            createLowPolyBox(size, 0.90, 0.62, 0.045, 0.0, -0.03, z - 0.06, dark),
            createLowPolyBox(size, 0.86, 0.60, 0.12, 0.0, -0.03, z, white),
            createLowPolyBox(size, 0.90, 0.62, 0.045, 0.0, -0.03, z + 0.06, dark)
        );
        return stripe;
    }

    private MeshView createFishDorsalFin(double size, double z, PhongMaterial orange, PhongMaterial dark) {
        TriangleMesh mesh = new TriangleMesh();
        mesh.getPoints().addAll(
            0.0f, (float) (-0.39 * size), (float) (-0.58 * size),
            0.0f, (float) (-0.37 * size), (float) (0.56 * size),
            0.0f, (float) (-0.82 * size), (float) (z * size)
        );
        mesh.getTexCoords().addAll(0, 0);
        mesh.getFaces().addAll(0, 0, 1, 0, 2, 0);
        mesh.getFaceSmoothingGroups().addAll(0);
        MeshView fin = new MeshView(mesh);
        fin.setCullFace(CullFace.NONE);
        fin.setMaterial(glossyMaterial(orange.getDiffuseColor().darker(), dark.getDiffuseColor().brighter(), 12));
        return fin;
    }

    private MeshView createFishPelvicFin(double size, double z, PhongMaterial orange, PhongMaterial dark) {
        TriangleMesh mesh = new TriangleMesh();
        mesh.getPoints().addAll(
            (float) (-0.18 * size), (float) (0.36 * size), (float) (-0.28 * size),
            (float) (0.18 * size), (float) (0.36 * size), (float) (-0.28 * size),
            0.0f, (float) (0.72 * size), (float) (z * size)
        );
        mesh.getTexCoords().addAll(0, 0);
        mesh.getFaces().addAll(0, 0, 1, 0, 2, 0);
        mesh.getFaceSmoothingGroups().addAll(0);
        MeshView fin = new MeshView(mesh);
        fin.setCullFace(CullFace.NONE);
        fin.setMaterial(glossyMaterial(orange.getDiffuseColor().darker(), dark.getDiffuseColor().brighter(), 10));
        return fin;
    }

    private MeshView createFishSideFin(double size, int side, double z, PhongMaterial orange, PhongMaterial dark) {
        TriangleMesh mesh = new TriangleMesh();
        mesh.getPoints().addAll(
            (float) (side * 0.36 * size), (float) (0.02 * size), (float) (z * size),
            (float) (side * 0.82 * size), (float) (0.20 * size), (float) ((z - 0.24) * size),
            (float) (side * 0.44 * size), (float) (0.26 * size), (float) ((z - 0.42) * size)
        );
        mesh.getTexCoords().addAll(0, 0);
        mesh.getFaces().addAll(0, 0, 1, 0, 2, 0);
        mesh.getFaceSmoothingGroups().addAll(0);
        MeshView fin = new MeshView(mesh);
        fin.setCullFace(CullFace.NONE);
        fin.setMaterial(glossyMaterial(orange.getDiffuseColor().brighter(), dark.getDiffuseColor().brighter(), 14));
        return fin;
    }

    private MeshView createFishTail(double size, int verticalSide, PhongMaterial orange, PhongMaterial dark) {
        TriangleMesh mesh = new TriangleMesh();
        float zRoot = 0.0f;
        float zTip = (float) (-0.58 * size);
        float yRoot = (float) (-0.02 * size);
        float yTip = (float) (verticalSide * 0.52 * size);
        mesh.getPoints().addAll(
            (float) (-0.18 * size), yRoot, zRoot,
            (float) (0.18 * size), yRoot, zRoot,
            0.0f, yTip, zTip
        );
        mesh.getTexCoords().addAll(0, 0);
        mesh.getFaces().addAll(0, 0, 1, 0, 2, 0);
        mesh.getFaceSmoothingGroups().addAll(0);
        MeshView tailFin = new MeshView(mesh);
        tailFin.setCullFace(CullFace.NONE);
        tailFin.setMaterial(glossyMaterial(orange.getDiffuseColor(), dark.getDiffuseColor().brighter(), 16));
        return tailFin;
    }

    private Sphere createFishEye(double size, int side, PhongMaterial material) {
        Sphere eye = new Sphere(size * 0.055, 8);
        eye.setTranslateX(side * size * 0.24);
        eye.setTranslateY(-size * 0.08);
        eye.setTranslateZ(size * 1.12);
        eye.setMaterial(material);
        return eye;
    }

    private Group createDeerPlaceholder(double animalSize) {
        double size = Math.max(12.0, animalSize);
        Group deer = new Group();

        PhongMaterial coat = glossyMaterial(Color.rgb(154, 98, 50), Color.rgb(204, 139, 74), 7);
        PhongMaterial lightCoat = glossyMaterial(Color.rgb(188, 125, 64), Color.rgb(226, 169, 96), 9);
        PhongMaterial darkCoat = glossyMaterial(Color.rgb(92, 55, 30), Color.rgb(138, 85, 46), 5);
        PhongMaterial antler = glossyMaterial(Color.rgb(126, 81, 42), Color.rgb(184, 128, 70), 6);
        PhongMaterial hoof = glossyMaterial(Color.rgb(45, 31, 23), Color.rgb(84, 61, 43), 5);
        PhongMaterial eye = glossyMaterial(Color.rgb(18, 15, 12), Color.rgb(74, 54, 36), 10);

        MeshView body = createLowPolyPrism(size, -1.12, 0.58, -0.83, -0.88, 0.42, 0.48, 0.25, 0.30, coat);
        MeshView rump = createLowPolyPrism(size, -1.42, -0.96, -0.82, -0.82, 0.30, 0.42, 0.22, 0.25, coat);
        MeshView belly = createLowPolyPrism(size, -0.72, 0.30, -0.63, -0.66, 0.33, 0.36, 0.08, 0.10, darkCoat);
        MeshView chest = createLowPolyPrism(size, 0.42, 0.96, -0.92, -1.12, 0.44, 0.32, 0.32, 0.42, lightCoat);
        MeshView neck = createLowPolyPrism(size, 0.78, 1.28, -1.10, -1.54, 0.25, 0.20, 0.34, 0.26, coat);
        MeshView head = createLowPolyPrism(size, 1.18, 1.76, -1.62, -1.58, 0.28, 0.22, 0.23, 0.18, lightCoat);
        MeshView muzzle = createLowPolyPrism(size, 1.68, 2.12, -1.56, -1.52, 0.18, 0.11, 0.12, 0.08, darkCoat);
        Box nose = createLowPolyBox(size, 0.14, 0.07, 0.08, 0.0, -1.52, 2.15, hoof);

        Box leftEye = createLowPolyBox(size, 0.08, 0.035, 0.05, -0.20, -1.67, 1.62, eye);
        leftEye.getTransforms().add(new Rotate(-10, Rotate.Y_AXIS));
        Box rightEye = createLowPolyBox(size, 0.08, 0.035, 0.05, 0.20, -1.67, 1.62, eye);
        rightEye.getTransforms().add(new Rotate(10, Rotate.Y_AXIS));

        MeshView leftEar = createDeerEar(size, -1, darkCoat);
        MeshView rightEar = createDeerEar(size, 1, darkCoat);
        Group antlers = createDeerAntlers(size, antler);

        MeshView tail = createLowPolyPrism(size, -1.64, -1.34, -0.86, -0.92, 0.08, 0.14, 0.09, 0.12, darkCoat);
        Box feedingNeckBridge = createFeedingNeckBridge(size, 0.26, 0.20, coat);

        tagNeckNodes(neck);
        tagHeadNodes(head, muzzle, nose, leftEye, rightEye, leftEar, rightEar, antlers);

        deer.getChildren().addAll(
            body,
            rump,
            belly,
            chest,
            createDeerLeg(size, -0.32, 0.52, true, coat, hoof),
            createDeerLeg(size, 0.32, 0.52, true, coat, hoof),
            createDeerLeg(size, -0.34, -0.76, false, darkCoat, hoof),
            createDeerLeg(size, 0.34, -0.76, false, darkCoat, hoof),
            neck,
            feedingNeckBridge,
            head,
            muzzle,
            nose,
            leftEye,
            rightEye,
            leftEar,
            rightEar,
            antlers,
            tail
        );
        return deer;
    }

    private Group createDeerLeg(double size, double xScale, double zScale, boolean frontLeg,
                                PhongMaterial legMaterial, PhongMaterial hoofMaterial) {
        Group leg = new Group();
        tagLegGroup(leg, frontLeg);
        double kneeZ = frontLeg ? -0.02 : 0.06;
        double hoofZ = frontLeg ? 0.08 : -0.06;

        Box upper = createLowPolyBox(size, 0.12, 0.58, 0.14, 0.0, -0.43, kneeZ, legMaterial);
        upper.getTransforms().add(new Rotate(frontLeg ? -4 : 14, Rotate.X_AXIS));

        Box lower = createLowPolyBox(size, 0.085, 0.46, 0.10, 0.0, -0.17, hoofZ, legMaterial);
        lower.getTransforms().add(new Rotate(frontLeg ? 5 : -8, Rotate.X_AXIS));

        Box hoof = createLowPolyBox(size, 0.18, 0.07, 0.22, 0.0, -0.02, hoofZ + 0.08, hoofMaterial);
        hoof.getTransforms().add(new Rotate(frontLeg ? 5 : -5, Rotate.X_AXIS));

        leg.getChildren().addAll(upper, lower, hoof);
        leg.setTranslateX(size * xScale);
        leg.setTranslateZ(size * zScale);
        return leg;
    }

    private MeshView createDeerEar(double size, int side, PhongMaterial material) {
        TriangleMesh mesh = new TriangleMesh();
        float tipX = (float) (side * size * 0.42);
        float baseInnerX = (float) (side * size * 0.12);
        float baseOuterX = (float) (side * size * 0.32);
        float yBase = (float) (-size * 1.76);
        float yTip = (float) (-size * 1.98);
        float zBack = (float) (size * 1.28);
        float zFront = (float) (size * 1.56);
        mesh.getPoints().addAll(
            tipX, yTip, (float) (size * 1.44),
            baseInnerX, yBase, zFront,
            baseOuterX, yBase, zBack,
            (float) (side * size * 0.24), (float) (-size * 1.70), (float) (size * 1.42)
        );
        mesh.getTexCoords().addAll(0, 0);
        mesh.getFaces().addAll(
            0, 0, 1, 0, 2, 0,
            0, 0, 2, 0, 3, 0,
            0, 0, 3, 0, 1, 0,
            1, 0, 3, 0, 2, 0
        );
        mesh.getFaceSmoothingGroups().addAll(0, 0, 0, 0);

        MeshView ear = new MeshView(mesh);
        ear.setCullFace(CullFace.NONE);
        ear.setMaterial(material);
        return ear;
    }

    private Group createDeerAntlers(double size, PhongMaterial material) {
        Group antlers = new Group();
        antlers.getChildren().addAll(
            createAntlerSide(size, -1, material),
            createAntlerSide(size, 1, material)
        );
        return antlers;
    }

    private Group createAntlerSide(double size, int side, PhongMaterial material) {
        Group antler = new Group();
        Box base = createLowPolyBox(size, 0.055, 0.54, 0.055, side * 0.16, -2.00, 1.32, material);
        base.getTransforms().addAll(new Rotate(side * -18, Rotate.Z_AXIS), new Rotate(-18, Rotate.X_AXIS));

        Box beam = createLowPolyBox(size, 0.06, 0.74, 0.055, side * 0.34, -2.34, 1.24, material);
        beam.getTransforms().addAll(new Rotate(side * -46, Rotate.Z_AXIS), new Rotate(14, Rotate.X_AXIS));

        Box browTine = createLowPolyBox(size, 0.045, 0.42, 0.045, side * 0.24, -2.18, 1.54, material);
        browTine.getTransforms().addAll(new Rotate(side * -28, Rotate.Z_AXIS), new Rotate(-44, Rotate.X_AXIS));

        Box middleTine = createLowPolyBox(size, 0.045, 0.46, 0.045, side * 0.46, -2.42, 1.46, material);
        middleTine.getTransforms().addAll(new Rotate(side * -18, Rotate.Z_AXIS), new Rotate(-40, Rotate.X_AXIS));

        Box crownTine = createLowPolyBox(size, 0.045, 0.42, 0.045, side * 0.58, -2.62, 1.24, material);
        crownTine.getTransforms().addAll(new Rotate(side * -8, Rotate.Z_AXIS), new Rotate(-12, Rotate.X_AXIS));

        antler.getChildren().addAll(base, beam, browTine, middleTine, crownTine);
        return antler;
    }

    private void updateDeerPlaceholder(DeerRenderState renderState, Animal animal, World world, double elapsedSeconds) {
        Vector2 centered = toCenteredWorld(visualLandPosition(animal, world), world);
        Vector2 velocity = animal.getVelocity();
        double speed = velocity == null ? 0.0 : velocity.length();
        boolean moving = speed > 1.5;
        double gaitBlend = updateGaitBlend(renderState.motion, speed, moving, elapsedSeconds, animal.getSpeed() * 2.5);

        renderState.facingAngle = preferredFacingAngle(renderState.facingAngle, animal, world, moving);

        AnimalState state = animal.getState();
        double strideFrequency = deerStrideFrequency(state);
        double stride = moving ? Math.sin(elapsedSeconds * strideFrequency + renderState.phaseOffset) : 0.0;
        double bodyBob = Math.abs(stride) * deerStrideAmplitude(state, moving) * gaitBlend;

        applySurfaceMotion(renderState.motion, renderState.node, centered, -bodyBob, renderState.facingAngle, elapsedSeconds);
        animateQuadrupedLegs(
            renderState.legs,
            animal,
            gaitBlend > 0.04,
            elapsedSeconds,
            renderState.phaseOffset,
            strideFrequency,
            animal.getState() == AnimalState.FLEEING ? 14.0 : 10.0,
            12.0,
            gaitBlend
        );
        animateHeadPose(renderState.headNodes, renderState.neckNodes, renderState.feedingNeckBridge, animal, renderState.motion, elapsedSeconds, renderState.phaseOffset);
        double scale = (animal.isJuvenile() ? 0.66 : 1.0) * SURFACE_ANIMAL_VISUAL_SCALE;
        setUniformScale(renderState.node, scale);
    }

    private double deerStrideFrequency(AnimalState state) {
        if (state == AnimalState.FLEEING) return 13.0;
        if (state == AnimalState.SEARCHING_FOOD || state == AnimalState.SEARCHING_WATER || state == AnimalState.WANDERING) return 8.5;
        return 4.2;
    }

    private double deerStrideAmplitude(AnimalState state, boolean moving) {
        if (!moving) return 0.0;
        if (state == AnimalState.FLEEING) return 2.4;
        if (state == AnimalState.SEARCHING_FOOD || state == AnimalState.SEARCHING_WATER || state == AnimalState.WANDERING) return 1.2;
        return 0.45;
    }

    private Group createElephantPlaceholder(double animalSize) {
        double size = Math.max(24.0, animalSize * 0.82);
        Group elephant = new Group();

        PhongMaterial hide = glossyMaterial(Color.rgb(110, 103, 91), Color.rgb(156, 148, 132), 5);
        PhongMaterial lightHide = glossyMaterial(Color.rgb(137, 128, 112), Color.rgb(181, 173, 154), 7);
        PhongMaterial darkHide = glossyMaterial(Color.rgb(75, 68, 60), Color.rgb(116, 107, 94), 4);
        PhongMaterial footHide = glossyMaterial(Color.rgb(99, 88, 72), Color.rgb(145, 132, 111), 5);
        PhongMaterial ivory = glossyMaterial(Color.rgb(226, 226, 210), Color.WHITE, 10);
        PhongMaterial eye = glossyMaterial(Color.rgb(13, 13, 12), Color.rgb(72, 70, 64), 12);

        MeshView body = createLowPolyPrism(size, -1.28, 0.66, -1.06, -1.12, 0.66, 0.70, 0.42, 0.50, hide);
        MeshView rump = createLowPolyPrism(size, -1.72, -1.16, -1.02, -1.05, 0.52, 0.66, 0.42, 0.44, darkHide);
        MeshView shoulder = createLowPolyPrism(size, 0.48, 0.98, -1.18, -1.26, 0.66, 0.48, 0.50, 0.48, lightHide);
        MeshView head = createLowPolyPrism(size, 0.84, 1.42, -1.45, -1.38, 0.44, 0.36, 0.38, 0.34, hide);
        MeshView cheek = createLowPolyPrism(size, 1.28, 1.62, -1.30, -1.18, 0.34, 0.24, 0.28, 0.22, darkHide);

        MeshView leftEar = createElephantEar(size, -1, lightHide);
        MeshView rightEar = createElephantEar(size, 1, lightHide);
        Group trunk = createElephantTrunk(size, hide, darkHide);
        Group tusks = createElephantTusks(size, ivory);

        Box leftEye = createLowPolyBox(size, 0.08, 0.055, 0.05, -0.27, -1.55, 1.34, eye);
        leftEye.getTransforms().add(new Rotate(-12, Rotate.Y_AXIS));
        Box rightEye = createLowPolyBox(size, 0.08, 0.055, 0.05, 0.27, -1.55, 1.34, eye);
        rightEye.getTransforms().add(new Rotate(12, Rotate.Y_AXIS));

        Box tail = createLowPolyBox(size, 0.06, 0.52, 0.06, 0.0, -0.98, -1.88, darkHide);
        tail.getTransforms().add(new Rotate(20, Rotate.X_AXIS));
        Box tailTip = createLowPolyBox(size, 0.12, 0.08, 0.10, 0.0, -0.72, -1.98, darkHide);
        Box feedingNeckBridge = createFeedingNeckBridge(size, 0.42, 0.28, hide);

        tagHeadNodes(head, cheek, leftEar, rightEar, trunk, tusks, leftEye, rightEye);

        elephant.getChildren().addAll(
            body,
            rump,
            shoulder,
            createElephantLeg(size, -0.44, 0.48, lightHide, footHide),
            createElephantLeg(size, 0.44, 0.48, lightHide, footHide),
            createElephantLeg(size, -0.48, -0.82, darkHide, footHide),
            createElephantLeg(size, 0.48, -0.82, darkHide, footHide),
            feedingNeckBridge,
            head,
            cheek,
            leftEar,
            rightEar,
            trunk,
            tusks,
            leftEye,
            rightEye,
            tail,
            tailTip
        );
        return elephant;
    }

    private Group createElephantLeg(double size, double xScale, double zScale,
                                    PhongMaterial legMaterial, PhongMaterial footMaterial) {
        Group leg = new Group();
        tagLegGroup(leg, zScale > 0.0);
        Box upper = createLowPolyBox(size, 0.30, 0.62, 0.36, 0.0, -0.54, 0.0, legMaterial);
        Box lower = createLowPolyBox(size, 0.25, 0.58, 0.30, 0.0, -0.20, 0.02, legMaterial);
        Box foot = createLowPolyBox(size, 0.40, 0.13, 0.44, 0.0, -0.01, 0.08, footMaterial);
        foot.getTransforms().add(new Rotate(2, Rotate.X_AXIS));

        leg.getChildren().addAll(upper, lower, foot);
        leg.setTranslateX(size * xScale);
        leg.setTranslateZ(size * zScale);
        return leg;
    }

    private MeshView createElephantEar(double size, int side, PhongMaterial material) {
        TriangleMesh mesh = new TriangleMesh();
        float rootTopX = (float) (side * size * 0.34);
        float outerTopX = (float) (side * size * 0.98);
        float rootBottomX = (float) (side * size * 0.28);
        float outerBottomX = (float) (side * size * 0.86);
        float yTop = (float) (-size * 1.48);
        float yMid = (float) (-size * 1.12);
        float yBottom = (float) (-size * 0.76);
        float zRoot = (float) (size * 0.82);
        float zOuter = (float) (size * 0.56);
        float zBottom = (float) (size * 0.92);

        mesh.getPoints().addAll(
            rootTopX, yTop, zRoot,
            outerTopX, yMid, zOuter,
            outerBottomX, yBottom, zOuter + (float) (size * 0.08),
            rootBottomX, yBottom + (float) (size * 0.06), zBottom,
            (float) (side * size * 0.58), (float) (-size * 1.03), (float) (size * 0.74)
        );
        mesh.getTexCoords().addAll(0, 0);
        mesh.getFaces().addAll(
            0, 0, 1, 0, 4, 0,
            1, 0, 2, 0, 4, 0,
            2, 0, 3, 0, 4, 0,
            3, 0, 0, 0, 4, 0
        );
        mesh.getFaceSmoothingGroups().addAll(0, 0, 0, 0);

        MeshView ear = new MeshView(mesh);
        ear.setCullFace(CullFace.NONE);
        ear.setMaterial(material);
        return ear;
    }

    private Group createElephantTrunk(double size, PhongMaterial hide, PhongMaterial darkHide) {
        Group trunk = new Group();
        trunk.getChildren().addAll(
            createTaperedSegment(
                new double[] {0, -size * 1.18, size * 1.54},
                new double[] {0, -size * 0.74, size * 1.64},
                size * 0.17,
                size * 0.15,
                7,
                hide,
                301
            ),
            createTaperedSegment(
                new double[] {0, -size * 0.75, size * 1.64},
                new double[] {0, -size * 0.32, size * 1.52},
                size * 0.15,
                size * 0.12,
                7,
                hide,
                307
            ),
            createTaperedSegment(
                new double[] {0, -size * 0.32, size * 1.52},
                new double[] {0, -size * 0.16, size * 1.28},
                size * 0.12,
                size * 0.08,
                7,
                darkHide,
                313
            )
        );
        return trunk;
    }

    private Group createElephantTusks(double size, PhongMaterial material) {
        Group tusks = new Group();
        tusks.getChildren().addAll(
            createElephantTusk(size, -1, material),
            createElephantTusk(size, 1, material)
        );
        return tusks;
    }

    private Group createElephantTusk(double size, int side, PhongMaterial material) {
        Group tusk = new Group();
        tusk.getChildren().addAll(
            createTaperedSegment(
                new double[] {side * size * 0.18, -size * 1.10, size * 1.38},
                new double[] {side * size * 0.34, -size * 0.94, size * 1.78},
                size * 0.07,
                size * 0.045,
                6,
                material,
                331 + side
            ),
            createTaperedSegment(
                new double[] {side * size * 0.34, -size * 0.94, size * 1.78},
                new double[] {side * size * 0.38, -size * 0.90, size * 2.04},
                size * 0.045,
                size * 0.012,
                6,
                material,
                337 + side
            )
        );
        return tusk;
    }

    private void updateElephantPlaceholder(ElephantRenderState renderState, Animal animal, World world, double elapsedSeconds) {
        Vector2 centered = toCenteredWorld(visualLandPosition(animal, world), world);
        Vector2 velocity = animal.getVelocity();
        double speed = velocity == null ? 0.0 : velocity.length();
        boolean moving = speed > 1.5;
        double gaitBlend = updateGaitBlend(renderState.motion, speed, moving, elapsedSeconds, animal.getSpeed() * 2.0);

        renderState.facingAngle = preferredFacingAngle(renderState.facingAngle, animal, world, moving);

        double stride = moving ? Math.sin(elapsedSeconds * elephantStrideFrequency(animal.getState()) + renderState.phaseOffset) : 0.0;
        double bodyBob = Math.abs(stride) * elephantStrideAmplitude(animal.getState(), moving) * gaitBlend;

        applySurfaceMotion(renderState.motion, renderState.node, centered, -bodyBob, renderState.facingAngle, elapsedSeconds);
        animateQuadrupedLegs(
            renderState.legs,
            animal,
            gaitBlend > 0.04,
            elapsedSeconds,
            renderState.phaseOffset,
            elephantStrideFrequency(animal.getState()),
            animal.getState() == AnimalState.FLEEING ? 7.0 : 5.2,
            6.0,
            gaitBlend
        );
        animateHeadPose(renderState.headNodes, renderState.neckNodes, renderState.feedingNeckBridge, animal, renderState.motion, elapsedSeconds, renderState.phaseOffset);
        double scale = (animal.isJuvenile() ? 0.58 : 1.0) * SURFACE_ANIMAL_VISUAL_SCALE;
        setUniformScale(renderState.node, scale);
    }

    private double elephantStrideFrequency(AnimalState state) {
        if (state == AnimalState.FLEEING) return 6.2;
        if (state == AnimalState.SEARCHING_FOOD || state == AnimalState.SEARCHING_WATER || state == AnimalState.WANDERING) return 4.2;
        return 2.8;
    }

    private double elephantStrideAmplitude(AnimalState state, boolean moving) {
        if (!moving) return 0.0;
        if (state == AnimalState.FLEEING) return 1.2;
        if (state == AnimalState.SEARCHING_FOOD || state == AnimalState.SEARCHING_WATER || state == AnimalState.WANDERING) return 0.75;
        return 0.35;
    }

    private Group createTigerPlaceholder(double animalSize) {
        double size = Math.max(20.0, animalSize * 0.96);
        Group tiger = new Group();

        PhongMaterial coat = glossyMaterial(Color.rgb(218, 128, 55), Color.rgb(255, 174, 94), 10);
        PhongMaterial lightCoat = glossyMaterial(Color.rgb(238, 164, 88), Color.rgb(255, 202, 128), 12);
        PhongMaterial white = glossyMaterial(Color.rgb(238, 232, 218), Color.WHITE, 14);
        PhongMaterial dark = glossyMaterial(Color.rgb(34, 38, 34), Color.rgb(78, 82, 74), 6);
        PhongMaterial noseMaterial = glossyMaterial(Color.rgb(44, 29, 22), Color.rgb(118, 82, 54), 8);
        PhongMaterial eye = glossyMaterial(Color.rgb(22, 18, 8), Color.rgb(255, 218, 88), 24);

        MeshView rump = createLowPolyPrism(size, -1.42, -0.62, -0.82, -0.80, 0.48, 0.54, 0.31, 0.34, coat);
        MeshView body = createLowPolyPrism(size, -0.72, 0.58, -0.82, -0.90, 0.56, 0.48, 0.34, 0.38, coat);
        MeshView belly = createLowPolyPrism(size, -1.12, 0.52, -0.58, -0.64, 0.42, 0.34, 0.10, 0.12, white);
        MeshView shoulder = createLowPolyPrism(size, 0.42, 0.96, -0.94, -1.12, 0.46, 0.36, 0.42, 0.48, lightCoat);
        MeshView neck = createLowPolyPrism(size, 0.84, 1.34, -1.14, -1.54, 0.26, 0.22, 0.36, 0.30, lightCoat);
        MeshView throat = createLowPolyPrism(size, 0.74, 1.34, -0.96, -1.24, 0.18, 0.16, 0.14, 0.20, white);
        MeshView head = createLowPolyPrism(size, 1.18, 1.80, -1.60, -1.56, 0.36, 0.28, 0.30, 0.22, lightCoat);
        MeshView muzzle = createLowPolyPrism(size, 1.70, 2.20, -1.50, -1.46, 0.24, 0.15, 0.15, 0.10, white);
        MeshView lowerJaw = createLowPolyPrism(size, 1.70, 2.12, -1.34, -1.30, 0.22, 0.13, 0.08, 0.06, dark);

        Box nose = createLowPolyBox(size, 0.16, 0.08, 0.08, 0.0, -1.48, 2.22, noseMaterial);
        Box leftEye = createLowPolyBox(size, 0.10, 0.045, 0.050, -0.23, -1.67, 1.76, eye);
        leftEye.getTransforms().add(new Rotate(-12, Rotate.Y_AXIS));
        Box rightEye = createLowPolyBox(size, 0.10, 0.045, 0.050, 0.23, -1.67, 1.76, eye);
        rightEye.getTransforms().add(new Rotate(12, Rotate.Y_AXIS));

        Group leftEar = createTigerEar(size, -1, coat, white, dark);
        Group rightEar = createTigerEar(size, 1, coat, white, dark);
        Box feedingNeckBridge = createFeedingNeckBridge(size, 0.30, 0.22, lightCoat);
        tagNeckNodes(neck, throat);
        tagHeadNodes(head, muzzle, lowerJaw, nose, leftEye, rightEye, leftEar, rightEar);

        tiger.getChildren().addAll(
            rump,
            body,
            belly,
            shoulder,
            neck,
            throat,
            feedingNeckBridge,
            createTigerLeg(size, -0.34, 0.60, true, coat, white, dark),
            createTigerLeg(size, 0.34, 0.60, true, coat, white, dark),
            createTigerLeg(size, -0.38, -0.76, false, coat, white, dark),
            createTigerLeg(size, 0.38, -0.76, false, coat, white, dark),
            head,
            muzzle,
            lowerJaw,
            nose,
            leftEye,
            rightEye,
            leftEar,
            rightEar,
            createTigerTail(size, coat, dark),
            createTigerStripeCluster(size, dark)
        );
        return tiger;
    }

    private Group createTigerStripeCluster(double size, PhongMaterial stripeMaterial) {
        Group stripes = new Group();
        double[] bodyZ = { -1.18, -0.82, -0.46, -0.10, 0.26 };
        for (int i = 0; i < bodyZ.length; i++) {
            double z = bodyZ[i];
            stripes.getChildren().add(createTigerStripe(size, 0.58, -0.88, z, 0.035, 0.50, 0.070, 0, 0, -18 + i * 7, stripeMaterial));
            stripes.getChildren().add(createTigerStripe(size, -0.58, -0.88, z + 0.04, 0.035, 0.46, 0.070, 0, 0, 18 - i * 5, stripeMaterial));
            stripes.getChildren().add(createTigerStripe(size, 0.0, -1.20, z + 0.02, 0.74, 0.035, 0.055, 0, 0, 0, stripeMaterial));
        }

        stripes.getChildren().addAll(
            createTigerStripe(size, 0.42, -1.10, 0.72, 0.035, 0.42, 0.060, 0, 0, -18, stripeMaterial),
            createTigerStripe(size, -0.42, -1.10, 0.76, 0.035, 0.42, 0.060, 0, 0, 18, stripeMaterial),
            createTigerStripe(size, 0.0, -1.80, 1.56, 0.10, 0.035, 0.36, 0, 0, 0, stripeMaterial),
            createTigerStripe(size, 0.20, -1.64, 1.92, 0.035, 0.26, 0.055, 0, 0, -24, stripeMaterial),
            createTigerStripe(size, -0.20, -1.64, 1.92, 0.035, 0.26, 0.055, 0, 0, 24, stripeMaterial),
            createTigerStripe(size, 0.0, -1.48, 2.05, 0.34, 0.035, 0.045, 0, 0, 0, stripeMaterial)
        );
        return stripes;
    }

    private Box createTigerStripe(double size, double x, double y, double z,
                                  double width, double height, double depth,
                                  double rotateX, double rotateY, double rotateZ,
                                  PhongMaterial material) {
        Box stripe = createLowPolyBox(size, width, height, depth, x, y, z, material);
        if (rotateX != 0.0) stripe.getTransforms().add(new Rotate(rotateX, Rotate.X_AXIS));
        if (rotateY != 0.0) stripe.getTransforms().add(new Rotate(rotateY, Rotate.Y_AXIS));
        if (rotateZ != 0.0) stripe.getTransforms().add(new Rotate(rotateZ, Rotate.Z_AXIS));
        return stripe;
    }

    private Group createTigerLeg(double size, double xScale, double zScale, boolean frontLeg,
                                 PhongMaterial coat, PhongMaterial white, PhongMaterial stripeMaterial) {
        Group leg = new Group();
        tagLegGroup(leg, frontLeg);
        double kneeZ = frontLeg ? 0.02 : 0.08;
        double pawZ = frontLeg ? 0.13 : 0.05;

        Box upper = createLowPolyBox(size, frontLeg ? 0.18 : 0.22, frontLeg ? 0.58 : 0.62,
            frontLeg ? 0.18 : 0.22, 0.0, -0.57, kneeZ, coat);
        upper.getTransforms().add(new Rotate(frontLeg ? -5 : 10, Rotate.X_AXIS));

        Box lower = createLowPolyBox(size, frontLeg ? 0.14 : 0.16, 0.50,
            frontLeg ? 0.14 : 0.16, 0.0, -0.22, pawZ, coat);
        lower.getTransforms().add(new Rotate(frontLeg ? 5 : -8, Rotate.X_AXIS));

        Box paw = createLowPolyBox(size, frontLeg ? 0.28 : 0.30, 0.10, frontLeg ? 0.34 : 0.38,
            0.0, -0.02, pawZ + 0.11, white);
        paw.getTransforms().add(new Rotate(4, Rotate.X_AXIS));

        leg.getChildren().addAll(
            upper,
            lower,
            paw,
            createTigerStripe(size, 0.0, -0.66, kneeZ + 0.05, 0.20, 0.035, 0.045, 0, 0, 0, stripeMaterial),
            createTigerStripe(size, 0.0, -0.40, pawZ + 0.05, 0.16, 0.035, 0.045, 0, 0, 0, stripeMaterial)
        );
        leg.setTranslateX(size * xScale);
        leg.setTranslateZ(size * zScale);
        return leg;
    }

    private Group createTigerEar(double size, int side, PhongMaterial coat, PhongMaterial inner, PhongMaterial dark) {
        Group ear = new Group();
        MeshView outer = createTigerEarPlate(size, side, 0.24, 0.48, coat, 0.0);
        MeshView innerPatch = createTigerEarPlate(size, side, 0.13, 0.30, inner, 0.035);
        Box tip = createLowPolyBox(size, 0.08, 0.04, 0.06, side * 0.38, -2.02, 1.48, dark);
        ear.getChildren().addAll(outer, innerPatch, tip);
        return ear;
    }

    private MeshView createTigerEarPlate(double size, int side, double width, double height,
                                         PhongMaterial material, double zOffset) {
        TriangleMesh mesh = new TriangleMesh();
        float baseInnerX = (float) (side * size * 0.10);
        float baseOuterX = (float) (side * size * (0.10 + width));
        float tipX = (float) (side * size * (0.16 + width * 0.62));
        float yBase = (float) (-size * 1.76);
        float yTip = (float) ((-1.76 - height) * size);
        float zBase = (float) (size * (1.42 + zOffset));
        float zBack = (float) (size * (1.24 + zOffset));
        mesh.getPoints().addAll(
            tipX, yTip, (float) (size * (1.34 + zOffset)),
            baseInnerX, yBase, zBase,
            baseOuterX, yBase, zBack,
            (float) (side * size * (0.18 + width * 0.35)), yBase + (float) (0.06 * size), (float) (size * (1.34 + zOffset))
        );
        mesh.getTexCoords().addAll(0, 0);
        mesh.getFaces().addAll(
            0, 0, 1, 0, 2, 0,
            0, 0, 2, 0, 3, 0,
            0, 0, 3, 0, 1, 0,
            1, 0, 3, 0, 2, 0
        );
        mesh.getFaceSmoothingGroups().addAll(0, 0, 0, 0);

        MeshView ear = new MeshView(mesh);
        ear.setCullFace(CullFace.NONE);
        ear.setMaterial(material);
        return ear;
    }

    private Group createTigerTail(double size, PhongMaterial coat, PhongMaterial stripeMaterial) {
        Group tail = new Group();
        Box base = createLowPolyBox(size, 0.16, 0.14, 0.66, 0.0, -0.94, -1.62, coat);
        base.getTransforms().add(new Rotate(-32, Rotate.X_AXIS));
        Box mid = createLowPolyBox(size, 0.14, 0.13, 0.62, 0.0, -1.18, -2.00, coat);
        mid.getTransforms().add(new Rotate(-50, Rotate.X_AXIS));
        Box tip = createLowPolyBox(size, 0.18, 0.16, 0.28, 0.0, -1.46, -2.28, stripeMaterial);
        tip.getTransforms().add(new Rotate(-60, Rotate.X_AXIS));
        tail.getChildren().addAll(
            base,
            mid,
            tip,
            createTigerStripe(size, 0.0, -1.02, -1.80, 0.18, 0.17, 0.055, -34, 0, 0, stripeMaterial),
            createTigerStripe(size, 0.0, -1.25, -2.08, 0.17, 0.16, 0.055, -52, 0, 0, stripeMaterial)
        );
        return tail;
    }

    private void updateTigerPlaceholder(TigerRenderState renderState, Animal animal, World world, double elapsedSeconds) {
        Vector2 centered = toCenteredWorld(visualLandPosition(animal, world), world);
        Vector2 velocity = animal.getVelocity();
        double speed = velocity == null ? 0.0 : velocity.length();
        boolean moving = speed > 1.5;
        double gaitBlend = updateGaitBlend(renderState.motion, speed, moving, elapsedSeconds, animal.getSpeed() * 3.4);

        renderState.facingAngle = preferredFacingAngle(renderState.facingAngle, animal, world, moving);

        AnimalState state = animal.getState();
        double strideFrequency = tigerStrideFrequency(state);
        double stride = moving ? Math.sin(elapsedSeconds * strideFrequency + renderState.phaseOffset) : 0.0;
        double bodyBob = Math.abs(stride) * tigerStrideAmplitude(state, moving) * gaitBlend;

        applySurfaceMotion(renderState.motion, renderState.node, centered, -bodyBob, renderState.facingAngle, elapsedSeconds);
        animateQuadrupedLegs(
            renderState.legs,
            animal,
            gaitBlend > 0.04,
            elapsedSeconds,
            renderState.phaseOffset,
            strideFrequency,
            (state == AnimalState.CHASING || state == AnimalState.HUNTING) ? 18.0 : 12.5,
            18.0,
            gaitBlend
        );
        animateHeadPose(renderState.headNodes, renderState.neckNodes, renderState.feedingNeckBridge, animal, renderState.motion, elapsedSeconds, renderState.phaseOffset);
        double scale = (animal.isJuvenile() ? 0.60 : 1.0) * SURFACE_ANIMAL_VISUAL_SCALE;
        setUniformScale(renderState.node, scale);
    }

    private double tigerStrideFrequency(AnimalState state) {
        if (state == AnimalState.CHASING || state == AnimalState.HUNTING || state == AnimalState.FLEEING) return 12.5;
        if (state == AnimalState.SEARCHING_FOOD || state == AnimalState.SEARCHING_WATER || state == AnimalState.WANDERING) return 7.2;
        return 3.6;
    }

    private double tigerStrideAmplitude(AnimalState state, boolean moving) {
        if (!moving) return 0.0;
        if (state == AnimalState.CHASING || state == AnimalState.HUNTING || state == AnimalState.FLEEING) return 2.8;
        if (state == AnimalState.SEARCHING_FOOD || state == AnimalState.SEARCHING_WATER || state == AnimalState.WANDERING) return 1.35;
        return 0.45;
    }

    private Group createWolfPlaceholder(double animalSize) {
        double size = Math.max(12.0, animalSize);
        Group wolf = new Group();

        PhongMaterial coat = glossyMaterial(Color.rgb(30, 36, 36), Color.rgb(70, 78, 78), 5);
        PhongMaterial darkCoat = glossyMaterial(Color.rgb(12, 16, 17), Color.rgb(42, 46, 48), 4);
        PhongMaterial midCoat = glossyMaterial(Color.rgb(42, 49, 49), Color.rgb(82, 90, 90), 6);
        PhongMaterial legCoat = glossyMaterial(Color.rgb(39, 58, 64), Color.rgb(82, 104, 112), 6);
        PhongMaterial paw = glossyMaterial(Color.rgb(70, 94, 102), Color.rgb(120, 144, 150), 7);
        PhongMaterial claw = glossyMaterial(Color.rgb(4, 6, 7), Color.rgb(36, 38, 40), 4);
        PhongMaterial eye = glossyMaterial(Color.rgb(215, 42, 28), Color.rgb(255, 95, 70), 18);

        MeshView body = createWolfTorso(size, coat);
        MeshView chest = createLowPolyPrism(size, 0.42, 1.02, -0.95, -1.13, 0.42, 0.32, 0.34, 0.52, darkCoat);
        MeshView neck = createLowPolyPrism(size, 0.88, 1.42, -1.18, -1.48, 0.26, 0.34, 0.34, 0.36, darkCoat);
        MeshView head = createLowPolyPrism(size, 1.32, 1.94, -1.56, -1.50, 0.40, 0.30, 0.30, 0.22, midCoat);
        MeshView muzzle = createLowPolyPrism(size, 1.84, 2.38, -1.47, -1.43, 0.25, 0.16, 0.16, 0.10, darkCoat);
        MeshView lowerJaw = createLowPolyPrism(size, 1.92, 2.28, -1.34, -1.32, 0.20, 0.14, 0.08, 0.06, claw);

        Box nose = createLowPolyBox(size, 0.20, 0.10, 0.08, 0.0, -1.44, 2.40, claw);

        Box leftEye = createLowPolyBox(size, 0.13, 0.045, 0.055, -0.27, -1.61, 1.78, eye);
        leftEye.getTransforms().addAll(new Rotate(-10, Rotate.Z_AXIS), new Rotate(-12, Rotate.Y_AXIS));

        Box rightEye = createLowPolyBox(size, 0.13, 0.045, 0.055, 0.27, -1.61, 1.78, eye);
        rightEye.getTransforms().addAll(new Rotate(10, Rotate.Z_AXIS), new Rotate(12, Rotate.Y_AXIS));

        MeshView leftEar = createWolfEar(size, -1, darkCoat);
        MeshView rightEar = createWolfEar(size, 1, darkCoat);

        Box tailBase = createLowPolyBox(size, 0.20, 0.16, 0.82, 0.0, -1.04, -1.45, darkCoat);
        tailBase.getTransforms().addAll(new Rotate(-38, Rotate.X_AXIS), new Rotate(8, Rotate.Y_AXIS));

        Box tailTip = createLowPolyBox(size, 0.34, 0.26, 0.52, 0.0, -1.40, -1.72, coat);
        tailTip.getTransforms().addAll(new Rotate(-66, Rotate.X_AXIS), new Rotate(12, Rotate.Y_AXIS));
        Box feedingNeckBridge = createFeedingNeckBridge(size, 0.30, 0.22, darkCoat);

        tagNeckNodes(neck);
        tagHeadNodes(head, muzzle, lowerJaw, nose, leftEye, rightEye, leftEar, rightEar);

        wolf.getChildren().addAll(
            body,
            chest,
            neck,
            feedingNeckBridge,
            createWolfManePlate(size, 0.48, -1.28, 0.40, 0.22, darkCoat),
            createWolfManePlate(size, 0.70, -1.40, 0.44, 0.18, darkCoat),
            createWolfManePlate(size, 0.92, -1.48, 0.38, 0.16, darkCoat),
            createWolfLeg(size, -0.32, 0.66, true, legCoat, paw, claw),
            createWolfLeg(size, 0.32, 0.66, true, legCoat, paw, claw),
            createWolfLeg(size, -0.34, -0.66, false, legCoat, paw, claw),
            createWolfLeg(size, 0.34, -0.66, false, legCoat, paw, claw),
            head,
            muzzle,
            lowerJaw,
            nose,
            leftEye,
            rightEye,
            leftEar,
            rightEar,
            tailBase,
            tailTip
        );
        return wolf;
    }

    private MeshView createWolfTorso(double size, PhongMaterial material) {
        return createLowPolyPrism(size, -1.18, 0.50, -0.82, -0.96, 0.42, 0.50, 0.26, 0.34, material);
    }

    private MeshView createLowPolyPrism(
        double size,
        double zBack,
        double zFront,
        double yBack,
        double yFront,
        double halfWidthBack,
        double halfWidthFront,
        double halfHeightBack,
        double halfHeightFront,
        PhongMaterial material
    ) {
        TriangleMesh mesh = new TriangleMesh();
        float zb = (float) (zBack * size);
        float zf = (float) (zFront * size);
        float ybt = (float) ((yBack - halfHeightBack) * size);
        float ybb = (float) ((yBack + halfHeightBack) * size);
        float yft = (float) ((yFront - halfHeightFront) * size);
        float yfb = (float) ((yFront + halfHeightFront) * size);
        float wb = (float) (halfWidthBack * size);
        float wf = (float) (halfWidthFront * size);

        mesh.getPoints().addAll(
            -wb, ybt, zb,
             wb, ybt, zb,
            -wb, ybb, zb,
             wb, ybb, zb,
            -wf, yft, zf,
             wf, yft, zf,
            -wf, yfb, zf,
             wf, yfb, zf
        );
        mesh.getTexCoords().addAll(0, 0);

        mesh.getFaces().addAll(
            0, 0, 2, 0, 1, 0,
            1, 0, 2, 0, 3, 0,
            4, 0, 5, 0, 6, 0,
            5, 0, 7, 0, 6, 0,
            0, 0, 4, 0, 2, 0,
            4, 0, 6, 0, 2, 0,
            1, 0, 3, 0, 5, 0,
            5, 0, 3, 0, 7, 0,
            0, 0, 1, 0, 4, 0,
            1, 0, 5, 0, 4, 0,
            2, 0, 6, 0, 3, 0,
            3, 0, 6, 0, 7, 0
        );
        for (int i = 0; i < 12; i++) {
            mesh.getFaceSmoothingGroups().addAll(0);
        }

        MeshView prism = new MeshView(mesh);
        prism.setCullFace(CullFace.NONE);
        prism.setMaterial(material);
        return prism;
    }

    private Box createLowPolyBox(double size, double width, double height, double depth,
                              double x, double y, double z, PhongMaterial material) {
        Box box = new Box(size * width, size * height, size * depth);
        box.setTranslateX(size * x);
        box.setTranslateY(size * y);
        box.setTranslateZ(size * z);
        box.setMaterial(material);
        return box;
    }

    private Box createFeedingNeckBridge(double size, double widthRatio, double heightRatio, PhongMaterial material) {
        Box bridge = new Box(size * widthRatio, size * heightRatio, 1.0);
        bridge.setMaterial(material);
        bridge.setVisible(false);
        tagFeedingNeckBridge(bridge);
        return bridge;
    }

    private Group createWolfLeg(double size, double xScale, double zScale, boolean frontLeg,
                                PhongMaterial legMaterial, PhongMaterial pawMaterial, PhongMaterial clawMaterial) {
        Group leg = new Group();
        tagLegGroup(leg, frontLeg);
        double kneeZ = frontLeg ? -0.02 : 0.02;
        double pawZ = frontLeg ? 0.12 : 0.04;

        Box upper = createLowPolyBox(size, 0.15, 0.50, 0.18, 0.0, -0.55, kneeZ, legMaterial);
        upper.getTransforms().add(new Rotate(frontLeg ? -8 : 10, Rotate.X_AXIS));

        Box lower = createLowPolyBox(size, 0.12, 0.48, 0.14, 0.0, -0.22, pawZ, legMaterial);
        lower.getTransforms().add(new Rotate(frontLeg ? 6 : -6, Rotate.X_AXIS));

        Box foot = createLowPolyBox(size, 0.24, 0.08, 0.30, 0.0, -0.03, pawZ + 0.10, pawMaterial);
        foot.getTransforms().add(new Rotate(4, Rotate.X_AXIS));

        leg.getChildren().addAll(
            upper,
            lower,
            foot,
            createWolfClaw(size, -0.075, pawZ + 0.26, clawMaterial),
            createWolfClaw(size, 0.0, pawZ + 0.28, clawMaterial),
            createWolfClaw(size, 0.075, pawZ + 0.26, clawMaterial)
        );
        leg.setTranslateX(size * xScale);
        leg.setTranslateZ(size * zScale);
        return leg;
    }

    private Box createWolfClaw(double size, double x, double z, PhongMaterial material) {
        Box claw = createLowPolyBox(size, 0.045, 0.035, 0.14, x, -0.005, z, material);
        claw.getTransforms().add(new Rotate(16, Rotate.X_AXIS));
        return claw;
    }

    private MeshView createWolfManePlate(double size, double z, double yBase, double height,
                                         double width, PhongMaterial material) {
        TriangleMesh mesh = new TriangleMesh();
        float w = (float) (width * size);
        float baseY = (float) (yBase * size);
        float tipY = (float) ((yBase - height) * size);
        float centerZ = (float) (z * size);
        float backZ = (float) ((z - 0.18) * size);
        float frontZ = (float) ((z + 0.12) * size);

        mesh.getPoints().addAll(
            -w, baseY, backZ,
             w, baseY, backZ,
             0, tipY, centerZ,
             0, baseY + (float) (0.08 * size), frontZ
        );
        mesh.getTexCoords().addAll(0, 0);
        mesh.getFaces().addAll(
            0, 0, 1, 0, 2, 0,
            0, 0, 3, 0, 1, 0,
            0, 0, 2, 0, 3, 0,
            1, 0, 3, 0, 2, 0
        );
        mesh.getFaceSmoothingGroups().addAll(0, 0, 0, 0);

        MeshView plate = new MeshView(mesh);
        plate.setCullFace(CullFace.NONE);
        plate.setMaterial(material);
        return plate;
    }

    private MeshView createWolfEar(double size, int side, PhongMaterial material) {
        TriangleMesh mesh = new TriangleMesh();
        float tipX = (float) (side * size * 0.31);
        float innerX = (float) (side * size * 0.12);
        float outerX = (float) (side * size * 0.50);
        float yBase = (float) (-size * 1.74);
        float yTip = (float) (-size * 2.30);
        float zBack = (float) (size * 1.30);
        float zFront = (float) (size * 1.70);
        mesh.getPoints().addAll(
            tipX, yTip, (float) (size * 1.54),
            innerX, yBase, zFront,
            outerX, yBase, zBack,
            tipX, yBase, (float) (size * 1.42)
        );
        mesh.getTexCoords().addAll(0, 0);
        mesh.getFaces().addAll(0, 0, 1, 0, 2, 0);
        mesh.getFaces().addAll(0, 0, 2, 0, 3, 0);
        mesh.getFaces().addAll(0, 0, 3, 0, 1, 0);
        mesh.getFaces().addAll(1, 0, 3, 0, 2, 0);
        mesh.getFaceSmoothingGroups().addAll(0, 0, 0, 0);

        MeshView ear = new MeshView(mesh);
        ear.setCullFace(CullFace.NONE);
        ear.setMaterial(material);
        return ear;
    }

    private void updateWolfPlaceholder(WolfRenderState renderState, Animal animal, World world, double elapsedSeconds) {
        Vector2 centered = toCenteredWorld(visualLandPosition(animal, world), world);
        Vector2 velocity = animal.getVelocity();
        double speed = velocity == null ? 0.0 : velocity.length();
        boolean moving = speed > 1.5;
        double gaitBlend = updateGaitBlend(renderState.motion, speed, moving, elapsedSeconds, animal.getSpeed() * 3.3);

        renderState.facingAngle = preferredFacingAngle(renderState.facingAngle, animal, world, moving);

        AnimalState state = animal.getState();
        double strideFrequency = wolfStrideFrequency(state);
        double stride = moving ? Math.sin(elapsedSeconds * strideFrequency + renderState.phaseOffset) : 0.0;
        double bodyBob = Math.abs(stride) * wolfStrideAmplitude(state, moving) * gaitBlend;

        applySurfaceMotion(renderState.motion, renderState.node, centered, -bodyBob, renderState.facingAngle, elapsedSeconds);
        animateQuadrupedLegs(
            renderState.legs,
            animal,
            gaitBlend > 0.04,
            elapsedSeconds,
            renderState.phaseOffset,
            strideFrequency,
            (state == AnimalState.CHASING || state == AnimalState.HUNTING || state == AnimalState.FLEEING) ? 17.0 : 11.5,
            16.0,
            gaitBlend
        );
        animateHeadPose(renderState.headNodes, renderState.neckNodes, renderState.feedingNeckBridge, animal, renderState.motion, elapsedSeconds, renderState.phaseOffset);
        double scale = (animal.isJuvenile() ? 0.65 : 1.0) * SURFACE_ANIMAL_VISUAL_SCALE;
        setUniformScale(renderState.node, scale);
    }

    private double wolfStrideFrequency(AnimalState state) {
        if (state == AnimalState.CHASING || state == AnimalState.HUNTING || state == AnimalState.FLEEING) return 13.0;
        if (state == AnimalState.SEARCHING_FOOD || state == AnimalState.SEARCHING_WATER || state == AnimalState.WANDERING) return 8.0;
        return 4.0;
    }

    private double wolfStrideAmplitude(AnimalState state, boolean moving) {
        if (!moving) return 0.0;
        if (state == AnimalState.CHASING || state == AnimalState.HUNTING || state == AnimalState.FLEEING) return 2.6;
        if (state == AnimalState.SEARCHING_FOOD || state == AnimalState.SEARCHING_WATER || state == AnimalState.WANDERING) return 1.4;
        return 0.5;
    }

    private Node createSun() {
        celestialBody = new Sphere(42, 20);
        celestialBody.setTranslateX(-660);
        celestialBody.setTranslateY(-720);
        celestialBody.setTranslateZ(-780);
        celestialBody.setMaterial(celestialBodyMaterial);
        return celestialBody;
    }

    private Node createStarSkyDome(World world) {
        double radius = Math.max(
            3600.0,
            Math.max(renderedWorldWidth(world), renderedWorldHeight(world)) * 2.35
        );
        starSkyDome = new Sphere(radius, 48);
        starSkyDome.setCullFace(CullFace.FRONT);
        starSkyDome.setMouseTransparent(true);
        starSkyDome.setMaterial(starSkyMaterial);
        starSkyDome.setOpacity(0.0);
        starSkyDome.setVisible(false);
        return starSkyDome;
    }

    private void updateAtmosphere(World world) {
        if (world == null || underwaterMode) return;

        double nightBlend = getNightBlend(world);
        if (Math.abs(lastAtmosphereBlend - nightBlend) < 0.002) return;

        lastAtmosphereBlend = nightBlend;
        subScene.setFill(interpolateColor(DAY_SKY_COLOR, NIGHT_SKY_COLOR, nightBlend));
        updateStarSky(nightBlend);

        if (ambientLight != null) {
            ambientLight.setColor(interpolateColor(DAY_AMBIENT_LIGHT, NIGHT_AMBIENT_LIGHT, nightBlend));
        }
        if (celestialLight != null) {
            celestialLight.setColor(interpolateColor(DAY_CELESTIAL_LIGHT, NIGHT_CELESTIAL_LIGHT, nightBlend));
        }
        if (celestialBody != null) {
            celestialBodyMaterial.setDiffuseColor(interpolateColor(SUN_COLOR, MOON_COLOR, nightBlend));
            celestialBodyMaterial.setSpecularColor(interpolateColor(SUN_SPECULAR_COLOR, MOON_SPECULAR_COLOR, nightBlend));
            celestialBodyMaterial.setSpecularPower(80.0 - nightBlend * 20.0);
        }
    }

    private void updateStarSky(double nightBlend) {
        if (starSkyDome == null) return;
        double opacity = clamp01((nightBlend - 0.08) / 0.92);
        starSkyDome.setOpacity(opacity);
        starSkyDome.setVisible(opacity > 0.01);
    }

    private double getNightBlend(World world) {
        double timeInCycle = world.getElapsedTimeSeconds() % DAY_NIGHT_CYCLE_SECONDS;
        if (timeInCycle < NIGHT_START_SECONDS - NIGHT_FADE_SECONDS) {
            return 0.0;
        }
        if (timeInCycle < NIGHT_START_SECONDS) {
            double progress = (timeInCycle - (NIGHT_START_SECONDS - NIGHT_FADE_SECONDS)) / NIGHT_FADE_SECONDS;
            return clamp01(progress);
        }
        if (timeInCycle > DAY_NIGHT_CYCLE_SECONDS - NIGHT_FADE_SECONDS) {
            double progress = (DAY_NIGHT_CYCLE_SECONDS - timeInCycle) / NIGHT_FADE_SECONDS;
            return clamp01(progress);
        }
        return world.isNight() ? 1.0 : 0.0;
    }

    private Color interpolateColor(Color day, Color night, double amount) {
        double t = clamp01(amount);
        return new Color(
            day.getRed() + (night.getRed() - day.getRed()) * t,
            day.getGreen() + (night.getGreen() - day.getGreen()) * t,
            day.getBlue() + (night.getBlue() - day.getBlue()) * t,
            day.getOpacity() + (night.getOpacity() - day.getOpacity()) * t
        );
    }

    private Node createCloudLayer(World world) {
        Group clouds = new Group();
        double[][] cloudData = {
            {-0.46, -0.78, 0.0},
            {-0.15, -0.88, 10.0},
            {0.28, -0.82, -8.0},
            {0.58, -0.74, 6.0}
        };

        for (double[] data : cloudData) {
            Group cloud = new Group();
            double x = data[0] * renderedWorldWidth(world);
            double z = data[1] * renderedWorldHeight(world);
            double y = -455 + data[2];
            for (int i = 0; i < 4; i++) {
                Sphere puff = new Sphere(22 + i * 3, 12);
                puff.setTranslateX(x + (i - 1.5) * 24);
                puff.setTranslateY(y + ((i % 2 == 0) ? 0 : -8));
                puff.setTranslateZ(z + ((i % 2 == 0) ? 0 : 10));
                puff.setScaleY(0.55);
                puff.setMaterial(material(Color.rgb(235, 246, 250), Color.rgb(255, 255, 255)));
                cloud.getChildren().add(puff);
            }
            clouds.getChildren().add(cloud);
        }
        return clouds;
    }

    private Node createUnderwaterDome(World world, Lake lake) {
        double radius = underwaterDomeRadius(world, lake);
        Sphere waterVolume = new Sphere(radius, 32);
        waterVolume.setCullFace(CullFace.FRONT);
        waterVolume.setTranslateY(UNDERWATER_DOME_CENTER_Y);
        waterVolume.setMaterial(material(Color.rgb(34, 108, 126), Color.rgb(52, 156, 176)));
        return waterVolume;
    }

    private Group createUnderwaterMap(World world, Lake lake) {
        Group underwater = new Group();
        Bounds bounds = lake.getShape().getBounds();
        Vector2 lakeCenter = toCenteredWorld(lake.getShape().getCenter(), world);
        double underwaterScale = underwaterMapScale(world, bounds);

        MeshView lakeBed = createUnderwaterSedimentMesh(lake, world, 0.0, underwaterFloorMaterial());
        if (lakeBed != null) {
            lakeBed.setScaleX(underwaterScale);
            lakeBed.setScaleZ(underwaterScale);
            underwater.getChildren().add(lakeBed);
        }
        addSedimentRockDecorations(underwater, lake, world, lakeCenter, underwaterScale);
        addUnderwaterBubbles(underwater, lake, world, lakeCenter, underwaterScale);
        return underwater;
    }

    private MeshView createUnderwaterSedimentMesh(Lake lake, World world, double y, PhongMaterial material) {
        PolygonShape shape = lake.getShape();
        if (shape == null) return null;
        List<Vector2> points = shape.getPoints();
        if (points.size() < 3) return null;

        Bounds bounds = shape.getBounds();
        TriangleMesh mesh = new TriangleMesh();
        Vector2 centeredLake = toCenteredWorld(shape.getCenter(), world);

        for (Vector2 point : points) {
            Vector2 centered = toCenteredWorld(point, world);
            double localX = centered.getX() - centeredLake.getX();
            double localZ = centered.getY() - centeredLake.getY();
            mesh.getPoints().addAll((float) localX, (float) y, (float) localZ);
            float u = (float) ((point.getX() - bounds.getMinX()) / Math.max(1.0, bounds.getWidth()));
            float v = (float) ((point.getY() - bounds.getMinY()) / Math.max(1.0, bounds.getHeight()));
            mesh.getTexCoords().addAll(u, v);
        }

        for (int[] triangle : triangulatePolygon(points)) {
            mesh.getFaces().addAll(
                triangle[0], triangle[0],
                triangle[1], triangle[1],
                triangle[2], triangle[2]
            );
            mesh.getFaceSmoothingGroups().addAll(0);
        }

        MeshView bed = new MeshView(mesh);
        bed.setCullFace(CullFace.NONE);
        bed.setMaterial(material);
        return bed;
    }

    private double underwaterMapScale(World world, Bounds bounds) {
        double widthScale = world.getWidth() / Math.max(1.0, bounds.getWidth());
        double heightScale = world.getHeight() / Math.max(1.0, bounds.getHeight());
        return clamp(Math.max(widthScale, heightScale) * UNDERWATER_MAP_SCALE_RATIO, 1.0, MAX_UNDERWATER_MAP_SCALE);
    }

    private double underwaterDomeRadius(World world, Lake lake) {
        if (world == null || lake == null || lake.getShape() == null) {
            return 1800.0;
        }

        Bounds bounds = lake.getShape().getBounds();
        double underwaterScale = underwaterMapScale(world, bounds);
        double halfWidth = bounds.getWidth() * underwaterScale * mapScale * 0.5;
        double halfHeight = bounds.getHeight() * underwaterScale * mapScale * 0.5;
        double footprintRadius = Math.sqrt(halfWidth * halfWidth + halfHeight * halfHeight);
        double radiusAtSediment = footprintRadius + UNDERWATER_DOME_PADDING;
        return Math.sqrt(radiusAtSediment * radiusAtSediment
            + UNDERWATER_DOME_CENTER_Y * UNDERWATER_DOME_CENTER_Y);
    }

    private void addSedimentRockDecorations(Group underwater, Lake lake, World world, Vector2 lakeCenter, double underwaterScale) {
        Bounds bounds = lake.getShape().getBounds();
        int placed = 0;
        for (int i = 0; i < 160 && placed < 12; i++) {
            Vector2 point = pointInBounds(bounds, i, 701);
            if (!lake.contains(point)) continue;

            int seed = 9000 + i * 43;
            double size = deterministicRange(i, 719, 13.0, 25.0);
            Vector2 renderPoint = safeSedimentPoint(lake, point, size * 1.35, underwaterScale);
            if (renderPoint == null) continue;

            Vector2 centered = toCenteredWorld(renderPoint, world);
            MeshView rock = createBoulderMesh(size, seed);
            rock.setTranslateX((centered.getX() - lakeCenter.getX()) * underwaterScale);
            rock.setTranslateY(0.8);
            rock.setTranslateZ((centered.getY() - lakeCenter.getY()) * underwaterScale);
            rock.setRotationAxis(Rotate.Y_AXIS);
            rock.setRotate(deterministicRange(i, 727, 0, 360));
            rock.setMaterial(rockMaterial());
            underwater.getChildren().add(rock);
            placed++;
        }
    }

    private void addUnderwaterBubbles(Group underwater, Lake lake, World world, Vector2 lakeCenter, double underwaterScale) {
        Bounds bounds = lake.getShape().getBounds();
        int placed = 0;
        PhongMaterial bubbleMaterial = material(Color.rgb(178, 235, 242, 0.54), Color.rgb(232, 252, 255));
        for (int i = 0; i < 80 && placed < 9; i++) {
            Vector2 point = pointInBounds(bounds, i, 631);
            if (!lake.contains(point)) continue;
            Vector2 renderPoint = safeSedimentPoint(lake, point, 6.0, underwaterScale);
            if (renderPoint == null) continue;

            Vector2 centered = toCenteredWorld(renderPoint, world);
            Sphere bubble = new Sphere(deterministicRange(i, 641, 2.0, 4.6), 8);
            bubble.setTranslateX((centered.getX() - lakeCenter.getX()) * underwaterScale);
            bubble.setTranslateY(deterministicRange(i, 647, -10.0, 12.0));
            bubble.setTranslateZ((centered.getY() - lakeCenter.getY()) * underwaterScale);
            bubble.setOpacity(0.68);
            bubble.setMaterial(bubbleMaterial);
            underwater.getChildren().add(bubble);
            animateBubble(bubble, i);
            placed++;
        }
    }

    private void animateBubble(Sphere bubble, int index) {
        PauseTransition pause = new PauseTransition(Duration.seconds(deterministicRange(index, 661, 0.0, 4.5)));
        TranslateTransition rise = new TranslateTransition(Duration.seconds(deterministicRange(index, 673, 3.0, 6.2)), bubble);
        rise.setFromY(bubble.getTranslateY());
        rise.setToY(bubble.getTranslateY() - deterministicRange(index, 677, 45.0, 78.0));
        rise.setInterpolator(Interpolator.EASE_OUT);

        javafx.animation.SequentialTransition loop = new javafx.animation.SequentialTransition(pause, rise);
        loop.setCycleCount(Animation.INDEFINITE);
        bubbleAnimations.add(loop);
        loop.play();
    }

    private void stopBubbleAnimations() {
        for (Animation animation : bubbleAnimations) {
            animation.stop();
        }
        bubbleAnimations.clear();
    }

    private Vector2 pointInBounds(Bounds bounds, int index, int salt) {
        double x = deterministicRange(index, salt, bounds.getMinX(), bounds.getMaxX());
        double y = deterministicRange(index, salt + 17, bounds.getMinY(), bounds.getMaxY());
        return new Vector2(x, y);
    }

    private Vector2 safeSedimentPoint(Lake lake, Vector2 point, double visualRadiusScene, double underwaterScale) {
        if (lake == null || lake.getShape() == null || point == null) return null;

        double marginWorld = Math.max(2.0, visualRadiusScene / Math.max(1.0, underwaterScale));
        if (isInsideSedimentWithMargin(lake, point, marginWorld)) {
            return point;
        }

        Vector2 center = lake.getShape().getCenter();
        for (int i = 1; i <= 12; i++) {
            Vector2 candidate = point.lerp(center, i / 12.0);
            if (isInsideSedimentWithMargin(lake, candidate, marginWorld)) {
                return candidate;
            }
        }

        return isInsideSedimentWithMargin(lake, center, marginWorld * 0.4) ? center : null;
    }

    private boolean isInsideSedimentWithMargin(Lake lake, Vector2 point, double marginWorld) {
        return lake != null
            && point != null
            && lake.contains(point)
            && distanceToLakeBoundary(lake, point) >= marginWorld;
    }

    private double distanceToLakeBoundary(Lake lake, Vector2 point) {
        if (lake == null || lake.getShape() == null || point == null) return 0.0;

        double nearest = Double.MAX_VALUE;
        List<Vector2> points = lake.getShape().getPoints();
        for (int i = 0; i < points.size(); i++) {
            Vector2 a = points.get(i);
            Vector2 b = points.get((i + 1) % points.size());
            nearest = Math.min(nearest, GeometryUtils.distancePointToSegment(point, a, b));
        }
        return nearest;
    }

    private Node createGround(World world) {
        Group ground = new Group();
        Box base = new Box(renderedWorldWidth(world), GROUND_THICKNESS, renderedWorldHeight(world));
        base.setTranslateY(GROUND_THICKNESS * 0.5 + 3.0);
        base.setMaterial(cliffMaterial());

        MeshView top = createGroundTopMesh(world, -0.08, grassGroundMaterial(false));
        ground.getChildren().addAll(base, createRaisedCliffSides(world), top);
        return ground;
    }

    private Group createRaisedCliffSides(World world) {
        Group cliffs = new Group();
        double halfWidth = renderedWorldWidth(world) * 0.5;
        double halfHeight = renderedWorldHeight(world) * 0.5;
        PhongMaterial cliff = cliffMaterial();

        cliffs.getChildren().addAll(
            createCliffWall(-halfHeight, true, -1, halfWidth, 34, cliff, 101),
            createCliffWall(halfHeight, true, 1, halfWidth, 34, cliff, 211),
            createCliffWall(-halfWidth, false, -1, halfHeight, 24, cliff, 307),
            createCliffWall(halfWidth, false, 1, halfHeight, 24, cliff, 419),
            createCliffBottom(halfWidth, halfHeight)
        );
        return cliffs;
    }

    private MeshView createCliffWall(double fixedCoord, boolean horizontal, int outwardSign,
                                     double halfLength, int segments, PhongMaterial material, int salt) {
        TriangleMesh mesh = new TriangleMesh();
        for (int i = 0; i <= segments; i++) {
            double t = -halfLength + (halfLength * 2.0) * i / segments;
            double topLift = deterministicRange(i, salt + 3, -0.4, 0.9);
            double bottomDrop = deterministicRange(i, salt + 7, -5.5, 6.0);
            double outward = deterministicRange(i, salt + 11, 4.0, 18.0) * outwardSign;
            double midOutward = deterministicRange(i, salt + 13, 1.5, 8.0) * outwardSign;

            addCliffPoint(mesh, horizontal, t, fixedCoord, 0.0, CLIFF_TOP_Y + topLift, i, 0.0);
            addCliffPoint(mesh, horizontal, t, fixedCoord, midOutward, (CLIFF_TOP_Y + CLIFF_BOTTOM_Y) * 0.50 + bottomDrop * 0.28, i, 0.48);
            addCliffPoint(mesh, horizontal, t, fixedCoord, outward, CLIFF_BOTTOM_Y + bottomDrop, i, 1.0);
        }

        for (int i = 0; i < segments; i++) {
            int current = i * 3;
            int next = current + 3;
            mesh.getFaces().addAll(current, current, next, next, current + 1, current + 1);
            mesh.getFaces().addAll(next, next, next + 1, next + 1, current + 1, current + 1);
            mesh.getFaces().addAll(current + 1, current + 1, next + 1, next + 1, current + 2, current + 2);
            mesh.getFaces().addAll(next + 1, next + 1, next + 2, next + 2, current + 2, current + 2);
            mesh.getFaceSmoothingGroups().addAll(0, 0, 0, 0);
        }

        MeshView wall = new MeshView(mesh);
        wall.setCullFace(CullFace.NONE);
        wall.setMaterial(material);
        return wall;
    }

    private void addCliffPoint(TriangleMesh mesh, boolean horizontal, double along, double fixed,
                               double outward, double y, int index, double v) {
        double x = horizontal ? along : fixed + outward;
        double z = horizontal ? fixed + outward : along;
        mesh.getPoints().addAll((float) x, (float) y, (float) z);
        mesh.getTexCoords().addAll((float) (index * 0.16), (float) v);
    }

    private MeshView createCliffBottom(double halfWidth, double halfHeight) {
        TriangleMesh mesh = new TriangleMesh();
        double inset = 12.0;
        double y = CLIFF_BOTTOM_Y + 4.0;
        mesh.getPoints().addAll(
            (float) (-halfWidth - inset), (float) y, (float) (-halfHeight - inset),
            (float) (halfWidth + inset), (float) y, (float) (-halfHeight - inset),
            (float) (halfWidth + inset), (float) y, (float) (halfHeight + inset),
            (float) (-halfWidth - inset), (float) y, (float) (halfHeight + inset)
        );
        mesh.getTexCoords().addAll(0, 0, 1, 0, 1, 1, 0, 1);
        mesh.getFaces().addAll(0, 0, 1, 1, 2, 2);
        mesh.getFaces().addAll(0, 0, 2, 2, 3, 3);
        mesh.getFaceSmoothingGroups().addAll(0, 0);

        MeshView bottom = new MeshView(mesh);
        bottom.setCullFace(CullFace.NONE);
        bottom.setMaterial(cliffMaterial());
        return bottom;
    }

    private MeshView createTerrainMesh(TerrainZone zone, World world) {
        double elevation;
        PhongMaterial terrainMaterial;

        if (zone.getTerrainType() == TerrainType.FOREST) {
            elevation = -0.58;
            terrainMaterial = grassGroundMaterial(true);
        } else if (zone.getTerrainType() == TerrainType.GRASS) {
            elevation = -0.54;
            terrainMaterial = grassGroundMaterial(false);
        } else {
            return null;
        }

        return createPolygonMesh(zone.getShape(), world, elevation, terrainMaterial);
    }

    private void installLakeInteraction(MeshView lakeMesh, Lake lake, World world) {
        lakeMesh.setOnMouseEntered(event -> {
            if (underwaterMode) return;
            highlightedLakeMesh = lakeMesh;
            lakeMesh.setMaterial(waterHighlightMaterial());
            subScene.setCursor(Cursor.HAND);
            event.consume();
        });

        lakeMesh.setOnMouseExited(event -> {
            if (highlightedLakeMesh == lakeMesh) {
                highlightedLakeMesh = null;
                lakeMesh.setMaterial(waterMaterial());
                subScene.setCursor(Cursor.DEFAULT);
            }
            event.consume();
        });

        lakeMesh.setOnMouseClicked(event -> {
            if (event.getButton() != MouseButton.PRIMARY || underwaterMode) return;
            enterUnderwaterMap(lake, world);
            event.consume();
        });
    }

    private void registerAnimalInteraction(Node node, Animal animal) {
        registerInteractionRecursively(node, animal);
    }

    private void registerInteractionRecursively(Node node, Object entity) {
        if (node == null) return;
        node.setUserData(entity);
        if (node instanceof MeshView || node instanceof Box || node instanceof Sphere) {
            node.setOnMouseEntered(event -> {
                subScene.setCursor(Cursor.HAND);
            });
            node.setOnMouseExited(event -> {
                subScene.setCursor(Cursor.DEFAULT);
            });
            node.setOnMouseClicked(event -> {
                if (isDragAction) return;
                if (event.getButton() != MouseButton.PRIMARY) return;
                util.SoundManager.playSFX(util.SoundManager.SoundType.UI_SELECT);
                FXRenderer.setSelectedEntity(entity);
                if (entity instanceof Animal && ((Animal) entity).getCurrentState() != null) {
                    ((Animal) entity).getCurrentState().triggerSoundOnSelection((Animal) entity);
                }
                event.consume();
            });
        }
        if (node instanceof Group) {
            for (Node child : ((Group) node).getChildren()) {
                registerInteractionRecursively(child, entity);
            }
        }
    }

    private void enterUnderwaterMap(Lake lake, World world) {
        underwaterMode = true;
        activeUnderwaterLake = lake;
        highlightedLakeMesh = null;
        subScene.setCursor(Cursor.DEFAULT);
        configureUnderwaterCameraForLake(world, lake);
        resetCamera();
        updateModeUi();
        rebuildEnvironment(world);
    }

    public boolean exitUnderwaterMap() {
        if (!underwaterMode) return false;
        underwaterMode = false;
        activeUnderwaterLake = null;
        highlightedLakeMesh = null;
        subScene.setCursor(Cursor.DEFAULT);
        clearFishEntities();
        clearAlgaeEntities();
        clearCorpseEntities();
        resetCamera();
        updateModeUi();
        if (renderedWorld != null) {
            rebuildEnvironment(renderedWorld);
        }
        return true;
    }

    private MeshView createGroundTopMesh(World world, double y, PhongMaterial material) {
        double halfWidth = renderedWorldWidth(world) * 0.5;
        double halfHeight = renderedWorldHeight(world) * 0.5;
        double width = halfWidth * 2.0;
        double height = halfHeight * 2.0;
        int columns = Math.max(1, (int) Math.ceil(width / GROUND_GRID_CELL_SIZE));
        int rows = Math.max(1, (int) Math.ceil(height / GROUND_GRID_CELL_SIZE));

        TriangleMesh mesh = new TriangleMesh();
        for (int row = 0; row <= rows; row++) {
            double z = -halfHeight + height * row / rows;
            for (int column = 0; column <= columns; column++) {
                double x = -halfWidth + width * column / columns;
                mesh.getPoints().addAll((float) x, (float) y, (float) z);
                addGrassTexCoord(mesh, x, z, world);
            }
        }

        int pointsPerRow = columns + 1;
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                int topLeft = row * pointsPerRow + column;
                int topRight = topLeft + 1;
                int bottomLeft = topLeft + pointsPerRow;
                int bottomRight = bottomLeft + 1;
                mesh.getFaces().addAll(topLeft, topLeft, topRight, topRight, bottomRight, bottomRight);
                mesh.getFaces().addAll(topLeft, topLeft, bottomRight, bottomRight, bottomLeft, bottomLeft);
                mesh.getFaceSmoothingGroups().addAll(0, 0);
            }
        }

        MeshView top = new MeshView(mesh);
        top.setCullFace(CullFace.NONE);
        top.setMaterial(material);
        return top;
    }

    private Node createRock(Rock rock, World world) {
        Vector2 p = toCenteredWorld(rock.getPosition(), world);
        int seed = Math.abs(rock.getId().hashCode());
        double size = Math.max(7.0, rock.getSize() * SURFACE_ROCK_VISUAL_SCALE);
        MeshView boulder = createBoulderMesh(size, seed);
        boulder.setTranslateX(p.getX());
        boulder.setTranslateY(0.8);
        boulder.setTranslateZ(p.getY());
        boulder.setRotationAxis(Rotate.Y_AXIS);
        boulder.setRotate(deterministicRange(seed, 17, 0, 360));
        boulder.setMaterial(rockMaterial());
        
        registerInteractionRecursively(boulder, rock);
        
        return boulder;
    }

    private MeshView createBoulderMesh(double size, int seed) {
        TriangleMesh mesh = new TriangleMesh();
        double halfX = size * deterministicRange(seed, 21, 0.85, 1.12);
        double halfZ = size * deterministicRange(seed, 23, 0.78, 1.06);
        double height = size * deterministicRange(seed, 29, 0.92, 1.25);
        double topHalfX = halfX * deterministicRange(seed, 31, 0.68, 0.88);
        double topHalfZ = halfZ * deterministicRange(seed, 37, 0.66, 0.90);

        double[][] outline = {
            {-0.72, -1.00}, {0.60, -1.00}, {1.00, -0.58}, {1.00, 0.68},
            {0.70, 1.00}, {-0.64, 1.00}, {-1.00, 0.58}, {-1.00, -0.64}
        };
        double[][] bottom = new double[outline.length][3];
        double[][] top = new double[outline.length][3];
        for (int i = 0; i < outline.length; i++) {
            double bottomJitter = deterministicRange(seed + i, 41, 0.90, 1.12);
            double topJitter = deterministicRange(seed + i, 43, 0.86, 1.10);
            bottom[i][0] = outline[i][0] * halfX * bottomJitter;
            bottom[i][1] = deterministicRange(seed + i, 47, -1.2, 1.8);
            bottom[i][2] = outline[i][1] * halfZ * bottomJitter;
            top[i][0] = outline[i][0] * topHalfX * topJitter;
            top[i][1] = -height + deterministicRange(seed + i, 53, -2.2, 2.6);
            top[i][2] = outline[i][1] * topHalfZ * topJitter;
        }

        double[] topCenter = { deterministicRange(seed, 59, -1.5, 1.5), -height - 1.5, deterministicRange(seed, 61, -1.5, 1.5) };
        double[] bottomCenter = { 0, 1.4, 0 };
        for (int i = 0; i < outline.length; i++) {
            int next = (i + 1) % outline.length;
            addBoulderTriangle(mesh, topCenter, top[i], top[next], 0.50, 0.50, outline[i][0] * 0.5 + 0.5, outline[i][1] * 0.5 + 0.5, outline[next][0] * 0.5 + 0.5, outline[next][1] * 0.5 + 0.5);
            addBoulderQuad(mesh, bottom[i], bottom[next], top[next], top[i]);
            addBoulderTriangle(mesh, bottomCenter, bottom[next], bottom[i], 0.50, 0.50, outline[next][0] * 0.5 + 0.5, outline[next][1] * 0.5 + 0.5, outline[i][0] * 0.5 + 0.5, outline[i][1] * 0.5 + 0.5);
        }

        MeshView meshView = new MeshView(mesh);
        meshView.setCullFace(CullFace.NONE);
        return meshView;
    }

    private void addBoulderQuad(TriangleMesh mesh, double[] a, double[] b, double[] c, double[] d) {
        int base = mesh.getPoints().size() / 3;
        addBoulderPoint(mesh, a, 0, 1);
        addBoulderPoint(mesh, b, 1, 1);
        addBoulderPoint(mesh, c, 1, 0);
        addBoulderPoint(mesh, d, 0, 0);
        mesh.getFaces().addAll(base, base, base + 1, base + 1, base + 2, base + 2);
        mesh.getFaces().addAll(base, base, base + 2, base + 2, base + 3, base + 3);
        mesh.getFaceSmoothingGroups().addAll(0, 0);
    }

    private void addBoulderTriangle(TriangleMesh mesh, double[] a, double[] b, double[] c, double au, double av, double bu, double bv, double cu, double cv) {
        int base = mesh.getPoints().size() / 3;
        addBoulderPoint(mesh, a, au, av);
        addBoulderPoint(mesh, b, bu, bv);
        addBoulderPoint(mesh, c, cu, cv);
        mesh.getFaces().addAll(base, base, base + 1, base + 1, base + 2, base + 2);
        mesh.getFaceSmoothingGroups().addAll(0);
    }

    private void addBoulderPoint(TriangleMesh mesh, double[] point, double u, double v) {
        mesh.getPoints().addAll((float) point[0], (float) point[1], (float) point[2]);
        mesh.getTexCoords().addAll((float) u, (float) v);
    }

    private Node createPlant(Plant plant, World world) {
        Node node;
        if ("FruitTree".equals(plant.getName())) {
            node = createFruitTree(plant, world);
        } else if (isWaterArea(world, plant.getPosition())) {
            node = new Group();
        } else {
            node = createGrassClump(plant, world);
        }
        
        registerInteractionRecursively(node, plant);
        
        return node;
    }

    private Node createBush(Bush bush, World world) {
        Group bushGroup = new Group();
        bushGroup.setUserData(bush);

        Vector2 p = toCenteredWorld(bush.getPosition(), world);
        int seed = Math.abs(bush.getId().hashCode());
        double radius = Math.max(9.0, bush.getSize() * SURFACE_BUSH_VISUAL_SCALE);

        PhongMaterial darkLeaves = glossyMaterial(Color.rgb(49, 140, 32), Color.rgb(118, 198, 58), 8);
        PhongMaterial midLeaves = glossyMaterial(Color.rgb(87, 190, 36), Color.rgb(166, 235, 72), 12);
        PhongMaterial lightLeaves = glossyMaterial(Color.rgb(146, 224, 42), Color.rgb(224, 255, 88), 14);
        PhongMaterial petals = glossyMaterial(Color.rgb(246, 226, 27), Color.rgb(255, 247, 106), 18);
        PhongMaterial flowerCenters = glossyMaterial(Color.rgb(206, 142, 26), Color.rgb(255, 198, 58), 16);

        bushGroup.getChildren().addAll(
            createBushCanopyBlob(radius * 0.88, seed + 503, darkLeaves),
            createBushLeafLayer(radius, seed, 30, 0.48, 0.18, 0.92, darkLeaves),
            createBushLeafLayer(radius * 0.90, seed + 101, 26, 0.78, 0.10, 0.78, midLeaves),
            createBushLeafLayer(radius * 0.70, seed + 211, 20, 1.08, 0.02, 0.58, lightLeaves),
            createBushLeafLayer(radius * 0.48, seed + 313, 14, 1.28, 0.00, 0.34, lightLeaves),
            createBushFlowerPetals(radius, seed + 307, petals),
            createBushFlowerCenters(radius, seed + 401, flowerCenters)
        );

        bushGroup.setTranslateX(p.getX());
        bushGroup.setTranslateY(0);
        bushGroup.setTranslateZ(p.getY());
        bushGroup.setRotationAxis(Rotate.Y_AXIS);
        bushGroup.setRotate(deterministicRange(seed, 173, 0.0, 360.0));

        registerInteractionRecursively(bushGroup, bush);

        return bushGroup;
    }

    private MeshView createBushCanopyBlob(double radius, int seed, PhongMaterial material) {
        TriangleMesh mesh = new TriangleMesh();
        int segments = 10;
        int bottomStart = mesh.getPoints().size() / 3;
        for (int i = 0; i < segments; i++) {
            double angle = Math.PI * 2.0 * i / segments;
            double jitter = deterministicRange(seed + i, 521, 0.86, 1.12);
            double x = Math.cos(angle) * radius * jitter;
            double z = Math.sin(angle) * radius * deterministicRange(seed + i, 523, 0.82, 1.10);
            double y = -radius * deterministicRange(seed + i, 527, 0.18, 0.30);
            mesh.getPoints().addAll((float) x, (float) y, (float) z);
            mesh.getTexCoords().addAll((float) i / segments, 1.0f);
        }

        int middleStart = mesh.getPoints().size() / 3;
        for (int i = 0; i < segments; i++) {
            double angle = Math.PI * 2.0 * (i + 0.5) / segments;
            double jitter = deterministicRange(seed + i, 541, 0.76, 1.02);
            double x = Math.cos(angle) * radius * 0.78 * jitter;
            double z = Math.sin(angle) * radius * 0.78 * deterministicRange(seed + i, 547, 0.74, 1.04);
            double y = -radius * deterministicRange(seed + i, 557, 0.68, 0.84);
            mesh.getPoints().addAll((float) x, (float) y, (float) z);
            mesh.getTexCoords().addAll((float) i / segments, 0.48f);
        }

        int topIndex = mesh.getPoints().size() / 3;
        mesh.getPoints().addAll(0.0f, (float) (-radius * 1.18), 0.0f);
        mesh.getTexCoords().addAll(0.5f, 0.0f);

        for (int i = 0; i < segments; i++) {
            int next = (i + 1) % segments;
            int bottom = bottomStart + i;
            int nextBottom = bottomStart + next;
            int middle = middleStart + i;
            int nextMiddle = middleStart + next;
            mesh.getFaces().addAll(bottom, bottom, nextBottom, nextBottom, middle, middle);
            mesh.getFaces().addAll(nextBottom, nextBottom, nextMiddle, nextMiddle, middle, middle);
            mesh.getFaces().addAll(middle, middle, nextMiddle, nextMiddle, topIndex, topIndex);
            mesh.getFaceSmoothingGroups().addAll(0, 0, 0);
        }

        MeshView canopy = new MeshView(mesh);
        canopy.setCullFace(CullFace.NONE);
        canopy.setMaterial(material);
        return canopy;
    }

    private MeshView createBushFootprintMesh(Bush bush, double y, PhongMaterial material) {
        if (bush == null || bush.getShape() == null || bush.getShape().getPoints().size() < 3) return null;

        Vector2 center = bush.getPosition();
        double spacingScale = currentWorldSpacingScale() * SURFACE_BUSH_VISUAL_SCALE;
        TriangleMesh mesh = new TriangleMesh();
        for (Vector2 point : bush.getShape().getPoints()) {
            double localX = (point.getX() - center.getX()) * spacingScale;
            double localZ = (point.getY() - center.getY()) * spacingScale;
            mesh.getPoints().addAll((float) localX, (float) y, (float) localZ);
            mesh.getTexCoords().addAll((float) (localX / 64.0 + 0.5), (float) (localZ / 64.0 + 0.5));
        }

        for (int[] triangle : triangulatePolygon(bush.getShape().getPoints())) {
            mesh.getFaces().addAll(triangle[0], triangle[0], triangle[1], triangle[1], triangle[2], triangle[2]);
            mesh.getFaceSmoothingGroups().addAll(0);
        }

        MeshView footprint = new MeshView(mesh);
        footprint.setCullFace(CullFace.NONE);
        footprint.setMaterial(material);
        return footprint;
    }

    private MeshView createBushLeafLayer(double radius, int seed, int leafCount,
                                         double heightRatio, double minSpread, double maxSpread,
                                         PhongMaterial material) {
        TriangleMesh mesh = new TriangleMesh();
        for (int i = 0; i < leafCount; i++) {
            double angle = (Math.PI * 2.0 * i) / leafCount + deterministicRange(seed + i, 191, -0.24, 0.24);
            double spread = radius * deterministicRange(seed + i, 193, minSpread, maxSpread);
            double leafLength = radius * deterministicRange(seed + i, 197, 0.42, 0.74);
            double leafWidth = radius * deterministicRange(seed + i, 199, 0.15, 0.25);
            double lift = radius * (heightRatio + deterministicRange(seed + i, 211, -0.05, 0.07));
            double tilt = radius * deterministicRange(seed + i, 223, 0.06, 0.17);
            double facing = angle + deterministicRange(seed + i, 227, -0.75, 0.75);
            addBushLeaf(mesh, angle, spread, facing, leafLength, leafWidth, lift, tilt);
        }

        MeshView leaves = new MeshView(mesh);
        leaves.setCullFace(CullFace.NONE);
        leaves.setMaterial(material);
        return leaves;
    }

    private void addBushLeaf(TriangleMesh mesh, double centerAngle, double spread,
                             double facingAngle, double length, double width,
                             double lift, double tilt) {
        double centerX = Math.cos(centerAngle) * spread;
        double centerZ = Math.sin(centerAngle) * spread;
        double forwardX = Math.cos(facingAngle);
        double forwardZ = Math.sin(facingAngle);
        double rightX = -forwardZ;
        double rightZ = forwardX;
        double baseY = -lift + tilt * 0.36;
        double midY = -lift - tilt * 0.20;
        double tipY = -lift - tilt;
        int base = mesh.getPoints().size() / 3;

        addBushPoint(mesh, centerX - forwardX * length * 0.42, baseY, centerZ - forwardZ * length * 0.42, 0.5, 1.0);
        addBushPoint(mesh, centerX + rightX * width, midY, centerZ + rightZ * width, 0.0, 0.45);
        addBushPoint(mesh, centerX - rightX * width, midY, centerZ - rightZ * width, 1.0, 0.45);
        addBushPoint(mesh, centerX + forwardX * length * 0.58, tipY, centerZ + forwardZ * length * 0.58, 0.5, 0.0);

        mesh.getFaces().addAll(base, base, base + 1, base + 1, base + 3, base + 3);
        mesh.getFaces().addAll(base, base, base + 3, base + 3, base + 2, base + 2);
        mesh.getFaceSmoothingGroups().addAll(0, 0);
    }

    private MeshView createBushFlowerPetals(double radius, int seed, PhongMaterial material) {
        TriangleMesh mesh = new TriangleMesh();
        int flowerCount = Math.max(5, Math.min(10, (int) Math.round(radius * 0.45)));
        for (int i = 0; i < flowerCount; i++) {
            double angle = (Math.PI * 2.0 * i) / flowerCount + deterministicRange(seed + i, 241, -0.38, 0.38);
            double spread = radius * deterministicRange(seed + i, 251, 0.22, 0.88);
            double x = Math.cos(angle) * spread;
            double z = Math.sin(angle) * spread;
            double y = -radius * deterministicRange(seed + i, 257, 0.82, 1.24);
            double flowerSize = radius * deterministicRange(seed + i, 263, 0.14, 0.21);
            addBushFlower(mesh, x, y, z, flowerSize, angle + deterministicRange(seed + i, 269, -0.6, 0.6));
        }

        MeshView petals = new MeshView(mesh);
        petals.setCullFace(CullFace.NONE);
        petals.setMaterial(material);
        return petals;
    }

    private MeshView createBushFlowerCenters(double radius, int seed, PhongMaterial material) {
        TriangleMesh mesh = new TriangleMesh();
        int flowerCount = Math.max(5, Math.min(10, (int) Math.round(radius * 0.45)));
        for (int i = 0; i < flowerCount; i++) {
            double angle = (Math.PI * 2.0 * i) / flowerCount + deterministicRange(seed - 94 + i, 241, -0.38, 0.38);
            double spread = radius * deterministicRange(seed - 94 + i, 251, 0.22, 0.88);
            double x = Math.cos(angle) * spread;
            double z = Math.sin(angle) * spread;
            double y = -radius * deterministicRange(seed - 94 + i, 257, 0.82, 1.24) - radius * 0.015;
            addBushFlowerCenter(mesh, x, y, z, radius * 0.045);
        }

        MeshView centers = new MeshView(mesh);
        centers.setCullFace(CullFace.NONE);
        centers.setMaterial(material);
        return centers;
    }

    private void addBushFlower(TriangleMesh mesh, double x, double y, double z,
                               double size, double rotation) {
        for (int petal = 0; petal < 5; petal++) {
            double petalAngle = rotation + (Math.PI * 2.0 * petal) / 5.0;
            double forwardX = Math.cos(petalAngle);
            double forwardZ = Math.sin(petalAngle);
            double rightX = -forwardZ;
            double rightZ = forwardX;
            double centerX = x + forwardX * size * 0.32;
            double centerZ = z + forwardZ * size * 0.32;
            int base = mesh.getPoints().size() / 3;

            addBushPoint(mesh, x, y, z, 0.5, 0.5);
            addBushPoint(mesh, centerX + rightX * size * 0.28, y - size * 0.035, centerZ + rightZ * size * 0.28, 0.0, 0.5);
            addBushPoint(mesh, centerX + forwardX * size * 0.74, y - size * 0.08, centerZ + forwardZ * size * 0.74, 0.5, 0.0);
            addBushPoint(mesh, centerX - rightX * size * 0.28, y - size * 0.035, centerZ - rightZ * size * 0.28, 1.0, 0.5);

            mesh.getFaces().addAll(base, base, base + 1, base + 1, base + 2, base + 2);
            mesh.getFaces().addAll(base, base, base + 2, base + 2, base + 3, base + 3);
            mesh.getFaceSmoothingGroups().addAll(0, 0);
        }
    }

    private void addBushFlowerCenter(TriangleMesh mesh, double x, double y, double z, double size) {
        int base = mesh.getPoints().size() / 3;
        addBushPoint(mesh, x, y - size * 0.20, z - size, 0.5, 0.0);
        addBushPoint(mesh, x + size, y, z, 1.0, 0.5);
        addBushPoint(mesh, x, y - size * 0.20, z + size, 0.5, 1.0);
        addBushPoint(mesh, x - size, y, z, 0.0, 0.5);
        mesh.getFaces().addAll(base, base, base + 1, base + 1, base + 2, base + 2);
        mesh.getFaces().addAll(base, base, base + 2, base + 2, base + 3, base + 3);
        mesh.getFaceSmoothingGroups().addAll(0, 0);
    }

    private void addBushPoint(TriangleMesh mesh, double x, double y, double z, double u, double v) {
        mesh.getPoints().addAll((float) x, (float) y, (float) z);
        mesh.getTexCoords().addAll((float) u, (float) v);
    }

    private Node createGrassClump(Plant plant, World world) {
        Vector2 p = toCenteredWorld(plant.getPosition(), world);
        double growthRatio = plant.getMaxGrowth() <= 0 ? 1.0 : plant.getGrowth() / plant.getMaxGrowth();
        int seed = Math.abs(plant.getId().hashCode());
        double grassSize = GRASS_CLUMP_BASE_SIZE * clamp(growthRatio, 0.78, 1.22);
        Group clump = createTallGrassClump(seed, grassSize);
        clump.setTranslateX(p.getX());
        clump.setTranslateY(0);
        clump.setTranslateZ(p.getY());
        clump.setRotationAxis(Rotate.Y_AXIS);
        clump.setRotate(deterministicRange(seed, 31, 0, 360));
        return clump;
    }

    private Group createTallGrassClump(int seed, double size) {
        Group clump = new Group();
        PhongMaterial bladeMaterial = glossyMaterial(Color.rgb(158, 198, 34), Color.rgb(222, 236, 82), 10);
        TriangleMesh mesh = new TriangleMesh();

        int bladeCount = 14;
        for (int i = 0; i < bladeCount; i++) {
            double angle = Math.toRadians((360.0 / bladeCount) * i + deterministicRange(seed + i, 71, -24, 24));
            double length = size * deterministicRange(seed + i, 73, 0.95, 1.70);
            double width = size * deterministicRange(seed + i, 79, 0.060, 0.115);
            double bend = size * deterministicRange(seed + i, 83, 0.30, 0.72);
            double baseSpread = size * deterministicRange(seed + i, 89, 0.04, 0.24);
            double yOffset = -size * deterministicRange(seed + i, 97, 0.03, 0.13);

            addTallGrassBlade(mesh, angle, length, width, bend, baseSpread, yOffset);
        }

        MeshView blades = new MeshView(mesh);
        blades.setCullFace(CullFace.NONE);
        blades.setMaterial(bladeMaterial);
        clump.getChildren().add(blades);
        return clump;
    }

    private void addTallGrassBlade(TriangleMesh mesh, double angle, double length,
                                   double width, double bend, double baseSpread,
                                   double yOffset) {
        int segments = 4;
        double sin = Math.sin(angle);
        double cos = Math.cos(angle);
        int start = mesh.getPoints().size() / 3;

        for (int i = 0; i <= segments; i++) {
            double t = (double) i / segments;
            double halfWidth = width * (1.0 - t * 0.88);
            double localY = -length * t + yOffset;
            double localZ = bend * Math.pow(t, 1.55);
            double xCurl = Math.sin(t * Math.PI) * width * 0.35;

            addTallGrassBladePoint(mesh, -halfWidth + xCurl, localY, localZ, sin, cos, baseSpread, 0.0, t);
            addTallGrassBladePoint(mesh, halfWidth + xCurl, localY, localZ, sin, cos, baseSpread, 1.0, t);
        }

        for (int i = 0; i < segments; i++) {
            int a = start + i * 2;
            int b = a + 1;
            int c = a + 2;
            int d = a + 3;
            mesh.getFaces().addAll(a, a, b, b, c, c);
            mesh.getFaces().addAll(b, b, d, d, c, c);
            mesh.getFaceSmoothingGroups().addAll(0, 0);
        }
    }

    private void addTallGrassBladePoint(TriangleMesh mesh, double localX, double localY, double localZ,
                                        double sin, double cos, double baseSpread, double u, double v) {
        double x = sin * baseSpread + localX * cos + localZ * sin;
        double z = cos * baseSpread - localX * sin + localZ * cos;
        mesh.getPoints().addAll((float) x, (float) localY, (float) z);
        mesh.getTexCoords().addAll((float) u, (float) v);
    }

    private MeshView createTallGrassBladeMesh(double length, double width, double bend, PhongMaterial material) {
        TriangleMesh mesh = new TriangleMesh();
        int segments = 5;
        for (int i = 0; i <= segments; i++) {
            double t = (double) i / segments;
            double halfWidth = width * (1.0 - t * 0.88);
            double y = -length * t;
            double z = bend * Math.pow(t, 1.55);
            double xCurl = Math.sin(t * Math.PI) * width * 0.35;
            mesh.getPoints().addAll((float) (-halfWidth + xCurl), (float) y, (float) z);
            mesh.getPoints().addAll((float) (halfWidth + xCurl), (float) y, (float) z);
            mesh.getTexCoords().addAll(0, (float) t);
            mesh.getTexCoords().addAll(1, (float) t);
        }
        for (int i = 0; i < segments; i++) {
            int a = i * 2;
            int b = a + 1;
            int c = a + 2;
            int d = a + 3;
            mesh.getFaces().addAll(a, a, b, b, c, c);
            mesh.getFaces().addAll(b, b, d, d, c, c);
        }

        MeshView blade = new MeshView(mesh);
        blade.setCullFace(CullFace.NONE);
        blade.setMaterial(material);
        return blade;
    }

    private Node createFruitTree(Plant plant, World world) {
        Vector2 p = toCenteredWorld(plant.getPosition(), world);
        double growthRatio = plant.getMaxGrowth() <= 0 ? 1.0 : plant.getGrowth() / plant.getMaxGrowth();
        double treeScale = TREE_BASE_SCALE * clamp(growthRatio, 0.78, 1.18);
        int seed = Math.abs(plant.getId().hashCode());

        Group tree = createBranchingTree(treeScale, seed);
        tree.setTranslateX(p.getX());
        tree.setTranslateY(TREE_LIFT);
        tree.setTranslateZ(p.getY());
        tree.setRotationAxis(Rotate.Y_AXIS);
        tree.setRotate(deterministicRange(seed, 43, 0, 360));
        return tree;
    }

    private Group createBranchingTree(double treeScale, int seed) {
        Group tree = new Group();
        PhongMaterial bark = barkMaterial();
        PhongMaterial[] canopyMaterials = {
            glossyMaterial(Color.rgb(34, 82, 28), Color.rgb(69, 122, 50), 7),
            glossyMaterial(Color.rgb(43, 103, 35), Color.rgb(86, 148, 56), 8),
            glossyMaterial(Color.rgb(27, 68, 25), Color.rgb(59, 111, 43), 6)
        };

        double trunkHeight = treeScale * 1.34;
        double trunkBase = treeScale * 0.108;
        double trunkTop = treeScale * 0.052;
        tree.getChildren().add(createTaperedSegment(
            new double[] { 0, 0, 0 },
            new double[] { 0, -trunkHeight, 0 },
            trunkBase,
            trunkTop,
            12,
            bark,
            seed
        ));

        for (int i = 0; i < 4; i++) {
            double angle = Math.toRadians(i * 90.0 + deterministicRange(seed + i, 11, -13, 13));
            double[] rootEnd = {
                Math.cos(angle) * treeScale * deterministicRange(seed + i, 13, 0.15, 0.26),
                deterministicRange(seed + i, 17, 0.4, 1.4),
                Math.sin(angle) * treeScale * deterministicRange(seed + i, 19, 0.15, 0.26)
            };
            tree.getChildren().add(createTaperedSegment(new double[] { 0, -2.0, 0 }, rootEnd, trunkBase * 0.40, trunkBase * 0.15, 8, bark, seed + i * 5));
        }

        double forkY = -trunkHeight * 0.66;
        for (int i = 0; i < 3; i++) {
            double yaw = Math.toRadians(i * 120.0 + deterministicRange(seed + i, 71, -20, 20));
            double outward = treeScale * deterministicRange(seed + i, 79, 0.50, 0.76);
            double lift = treeScale * deterministicRange(seed + i, 83, 0.24, 0.42);
            double[] start = {
                Math.cos(yaw) * trunkTop * 0.28,
                forkY - treeScale * deterministicRange(seed + i, 87, -0.04, 0.12),
                Math.sin(yaw) * trunkTop * 0.28
            };
            double[] end = {
                Math.cos(yaw) * outward,
                start[1] - lift,
                Math.sin(yaw) * outward
            };
            double branchRadius = trunkBase * deterministicRange(seed + i, 89, 0.42, 0.56);
            tree.getChildren().add(createTaperedSegment(start, end, branchRadius, branchRadius * 0.24, 10, bark, seed + i * 19));

            MeshView canopy = createCanopyBlockMesh(
                treeScale * deterministicRange(seed + i, 97, 0.28, 0.36),
                seed + i * 37,
                canopyMaterials[i % canopyMaterials.length]
            );
            canopy.setTranslateX(end[0]);
            canopy.setTranslateY(end[1] - treeScale * deterministicRange(seed + i, 101, 0.04, 0.10));
            canopy.setTranslateZ(end[2]);
            canopy.setScaleX(deterministicRange(seed + i, 103, 1.02, 1.26));
            canopy.setScaleY(deterministicRange(seed + i, 107, 0.72, 0.92));
            canopy.setScaleZ(deterministicRange(seed + i, 109, 0.92, 1.18));
            canopy.setRotationAxis(Rotate.Y_AXIS);
            canopy.setRotate(deterministicRange(seed + i, 113, 0, 360));
            tree.getChildren().add(canopy);
        }

        return tree;
    }

    private MeshView createTaperedSegment(double[] start, double[] end, double startRadius, double endRadius, int sides, PhongMaterial material, int seed) {
        TriangleMesh mesh = new TriangleMesh();
        double[] axis = normalize(new double[] { end[0] - start[0], end[1] - start[1], end[2] - start[2] });
        double[] reference = Math.abs(axis[1]) > 0.94 ? new double[] { 1, 0, 0 } : new double[] { 0, 1, 0 };
        double[] sideA = normalize(cross(axis, reference));
        double[] sideB = normalize(cross(sideA, axis));

        for (int ring = 0; ring < 2; ring++) {
            double[] center = ring == 0 ? start : end;
            double radius = ring == 0 ? startRadius : endRadius;
            for (int i = 0; i < sides; i++) {
                double angle = Math.PI * 2.0 * i / sides;
                double jitter = deterministicRange(seed + i + ring * sides, 121, 0.90, 1.10);
                double x = center[0] + (sideA[0] * Math.cos(angle) + sideB[0] * Math.sin(angle)) * radius * jitter;
                double y = center[1] + (sideA[1] * Math.cos(angle) + sideB[1] * Math.sin(angle)) * radius * jitter;
                double z = center[2] + (sideA[2] * Math.cos(angle) + sideB[2] * Math.sin(angle)) * radius * jitter;
                mesh.getPoints().addAll((float) x, (float) y, (float) z);
                mesh.getTexCoords().addAll((float) i / sides, ring);
            }
        }

        for (int i = 0; i < sides; i++) {
            int next = (i + 1) % sides;
            int a = i;
            int b = next;
            int c = sides + next;
            int d = sides + i;
            mesh.getFaces().addAll(a, a, b, b, c, c);
            mesh.getFaces().addAll(a, a, c, c, d, d);
            mesh.getFaceSmoothingGroups().addAll(1, 1);
        }

        MeshView segment = new MeshView(mesh);
        segment.setCullFace(CullFace.NONE);
        segment.setMaterial(material);
        return segment;
    }

    private MeshView createCanopyBlockMesh(double size, int seed, PhongMaterial material) {
        TriangleMesh mesh = new TriangleMesh();
        double[][] outline = {
            { -0.72, -0.92 }, { 0.30, -1.00 }, { 0.92, -0.58 }, { 1.02, 0.16 },
            { 0.58, 0.86 }, { -0.10, 1.06 }, { -0.88, 0.58 }, { -1.04, -0.24 }
        };

        double[][] top = new double[outline.length][3];
        double[][] bottom = new double[outline.length][3];
        for (int i = 0; i < outline.length; i++) {
            double topJitter = deterministicRange(seed + i, 131, 0.88, 1.16);
            double bottomJitter = deterministicRange(seed + i, 137, 0.78, 1.03);
            top[i] = new double[] {
                outline[i][0] * size * topJitter,
                -size * deterministicRange(seed + i, 139, 0.54, 0.76),
                outline[i][1] * size * deterministicRange(seed + i, 149, 0.82, 1.14)
            };
            bottom[i] = new double[] {
                outline[i][0] * size * bottomJitter,
                size * deterministicRange(seed + i, 151, 0.18, 0.36),
                outline[i][1] * size * deterministicRange(seed + i, 157, 0.74, 1.03)
            };
        }

        double[] topCenter = { 0, -size * 0.72, 0 };
        double[] bottomCenter = { 0, size * 0.28, 0 };
        for (int i = 1; i <= outline.length; i++) {
            int index = i - 1;
            int next = i == outline.length ? 0 : i;
            addBoulderTriangle(mesh, topCenter, top[index], top[next], 0.5, 0.5, 0, 0, 1, 0);
            addBoulderQuad(mesh, bottom[index], bottom[next], top[next], top[index]);
            addBoulderTriangle(mesh, bottomCenter, bottom[next], bottom[index], 0.5, 0.5, 1, 1, 0, 1);
        }

        MeshView canopy = new MeshView(mesh);
        canopy.setCullFace(CullFace.NONE);
        canopy.setMaterial(material);
        return canopy;
    }

    private MeshView createPolygonMesh(PolygonShape shape, World world, double y, PhongMaterial material) {
        if (shape == null) return null;
        List<Vector2> points = shape.getPoints();
        if (points.size() < 3) return null;

        return createFlatPolygonMesh(points, world, y, material);
    }

    private MeshView createLakeSurfaceMesh(PolygonShape shape, World world, double y, PhongMaterial material) {
        if (shape == null) return null;
        List<Vector2> points = shape.getPoints();
        if (points.size() < 3) return null;

        Vector2 centeredLake = toCenteredWorld(shape.getCenter(), world);
        TriangleMesh mesh = new TriangleMesh();

        for (Vector2 point : points) {
            Vector2 centered = toCenteredWorld(point, world);
            mesh.getPoints().addAll((float) centered.getX(), (float) y, (float) centered.getY());
            float u = (float) ((centered.getX() - centeredLake.getX()) / (renderedWorldWidth(world) * 0.36) + 0.5);
            float v = (float) ((centered.getY() - centeredLake.getY()) / (renderedWorldHeight(world) * 0.36) + 0.5);
            mesh.getTexCoords().addAll(u, v);
        }

        for (int[] triangle : triangulatePolygon(points)) {
            mesh.getFaces().addAll(
                triangle[0], triangle[0],
                triangle[1], triangle[1],
                triangle[2], triangle[2]
            );
            mesh.getFaceSmoothingGroups().addAll(0);
        }

        MeshView lake = new MeshView(mesh);
        lake.setCullFace(CullFace.NONE);
        lake.setMaterial(material);
        return lake;
    }

    private MeshView createFlatPolygonMesh(List<Vector2> points, World world, double y, PhongMaterial material) {
        TriangleMesh mesh = new TriangleMesh();
        for (Vector2 point : points) {
            Vector2 centered = toCenteredWorld(point, world);
            mesh.getPoints().addAll((float) centered.getX(), (float) y, (float) centered.getY());
            addGrassTexCoord(mesh, centered.getX(), centered.getY(), world);
        }
        for (int[] triangle : triangulatePolygon(points)) {
            mesh.getFaces().addAll(triangle[0], triangle[0], triangle[1], triangle[1], triangle[2], triangle[2]);
        }

        MeshView view = new MeshView(mesh);
        view.setCullFace(CullFace.NONE);
        view.setMaterial(material);
        return view;
    }

    private void addGrassTexCoord(TriangleMesh mesh, double centeredX, double centeredZ, World world) {
        float u = (float) ((centeredX + renderedWorldWidth(world) * 0.5) / GRASS_TEXTURE_WORLD_SIZE);
        float v = (float) ((centeredZ + renderedWorldHeight(world) * 0.5) / GRASS_TEXTURE_WORLD_SIZE);
        mesh.getTexCoords().addAll(u, v);
    }

    private List<int[]> triangulatePolygon(List<Vector2> points) {
        List<int[]> triangles = new ArrayList<>();
        List<Integer> remaining = new ArrayList<>();
        for (int i = 0; i < points.size(); i++) {
            remaining.add(i);
        }

        boolean clockwise = polygonArea(points) < 0;
        int guard = 0;
        while (remaining.size() > 3 && guard++ < points.size() * points.size()) {
            boolean clippedEar = false;
            for (int i = 0; i < remaining.size(); i++) {
                int previous = remaining.get((i - 1 + remaining.size()) % remaining.size());
                int current = remaining.get(i);
                int next = remaining.get((i + 1) % remaining.size());

                if (!isConvex(points.get(previous), points.get(current), points.get(next), clockwise)) {
                    continue;
                }
                if (containsAnyPoint(points, remaining, previous, current, next, clockwise)) {
                    continue;
                }

                triangles.add(clockwise
                    ? new int[] { previous, next, current }
                    : new int[] { previous, current, next });
                remaining.remove(i);
                clippedEar = true;
                break;
            }
            if (!clippedEar) {
                return fanTriangulation(points.size(), clockwise);
            }
        }

        if (remaining.size() == 3) {
            triangles.add(clockwise
                ? new int[] { remaining.get(0), remaining.get(2), remaining.get(1) }
                : new int[] { remaining.get(0), remaining.get(1), remaining.get(2) });
        }
        return triangles;
    }

    private List<int[]> fanTriangulation(int pointCount, boolean clockwise) {
        List<int[]> triangles = new ArrayList<>();
        for (int i = 1; i < pointCount - 1; i++) {
            triangles.add(clockwise ? new int[] { 0, i + 1, i } : new int[] { 0, i, i + 1 });
        }
        return triangles;
    }

    private boolean containsAnyPoint(List<Vector2> points, List<Integer> remaining, int a, int b, int c, boolean clockwise) {
        for (Integer index : remaining) {
            if (index == a || index == b || index == c) continue;
            if (isPointInTriangle(points.get(index), points.get(a), points.get(b), points.get(c), clockwise)) {
                return true;
            }
        }
        return false;
    }

    private boolean isConvex(Vector2 a, Vector2 b, Vector2 c, boolean clockwise) {
        double cross = cross(a, b, c);
        return clockwise ? cross < -0.000001 : cross > 0.000001;
    }

    private boolean isPointInTriangle(Vector2 p, Vector2 a, Vector2 b, Vector2 c, boolean clockwise) {
        double c1 = cross(a, b, p);
        double c2 = cross(b, c, p);
        double c3 = cross(c, a, p);
        double epsilon = 0.000001;
        if (clockwise) {
            return c1 <= epsilon && c2 <= epsilon && c3 <= epsilon;
        }
        return c1 >= -epsilon && c2 >= -epsilon && c3 >= -epsilon;
    }

    private double cross(Vector2 a, Vector2 b, Vector2 c) {
        return (b.getX() - a.getX()) * (c.getY() - a.getY())
            - (b.getY() - a.getY()) * (c.getX() - a.getX());
    }

    private double[] cross(double[] a, double[] b) {
        return new double[] {
            a[1] * b[2] - a[2] * b[1],
            a[2] * b[0] - a[0] * b[2],
            a[0] * b[1] - a[1] * b[0]
        };
    }

    private double[] normalize(double[] v) {
        double length = Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
        if (length < 0.000001) {
            return new double[] { 0, -1, 0 };
        }
        return new double[] { v[0] / length, v[1] / length, v[2] / length };
    }

    private double polygonArea(List<Vector2> points) {
        double area = 0;
        for (int i = 0; i < points.size(); i++) {
            Vector2 current = points.get(i);
            Vector2 next = points.get((i + 1) % points.size());
            area += current.getX() * next.getY() - next.getX() * current.getY();
        }
        return area * 0.5;
    }

    private Vector2 toCenteredWorld(Vector2 point, World world) {
        double spacingScale = currentWorldSpacingScale();
        return new Vector2(
            (point.getX() - world.getWidth() * 0.5) * spacingScale,
            (point.getY() - world.getHeight() * 0.5) * spacingScale
        );
    }

    private double renderedWorldWidth(World world) {
        return world.getWidth() * currentWorldSpacingScale();
    }

    private double renderedWorldHeight(World world) {
        return world.getHeight() * currentWorldSpacingScale();
    }

    private double currentWorldSpacingScale() {
        return underwaterMode ? 1.0 : SURFACE_WORLD_SPACING_SCALE;
    }

    private void setUniformScale(Node node, double scale) {
        if (node == null) return;
        if (Math.abs(node.getScaleX() - scale) < 0.0001
            && Math.abs(node.getScaleY() - scale) < 0.0001
            && Math.abs(node.getScaleZ() - scale) < 0.0001) {
            return;
        }
        node.setScaleX(scale);
        node.setScaleY(scale);
        node.setScaleZ(scale);
    }

    private boolean isWaterArea(World world, Vector2 point) {
        if (world == null || point == null) return false;

        for (Lake lake : world.getLakes()) {
            if (lake.contains(point)) {
                return true;
            }
        }

        for (TerrainZone zone : world.getTerrainZones()) {
            if (zone.getTerrainType() == TerrainType.WATER && zone.contains(point)) {
                return true;
            }
        }

        return false;
    }

    private PhongMaterial material(Color diffuse) {
        return material(diffuse, Color.rgb(45, 45, 45));
    }

    private PhongMaterial material(Color diffuse, Color specular) {
        PhongMaterial material = new PhongMaterial();
        material.setDiffuseColor(diffuse);
        material.setSpecularColor(specular);
        material.setSpecularPower(10.0);
        return material;
    }

    private PhongMaterial flatMaterial(Color diffuse) {
        PhongMaterial material = new PhongMaterial();
        material.setDiffuseColor(diffuse);
        material.setSpecularColor(Color.BLACK);
        material.setSpecularPower(0.0);
        return material;
    }

    private PhongMaterial grassGroundMaterial() {
        return grassGroundMaterial(false);
    }

    private PhongMaterial grassGroundMaterial(boolean forest) {
        return forest ? cachedForestGrassGroundMaterial : cachedPlainGrassGroundMaterial;
    }

    private PhongMaterial createGrassGroundMaterial(boolean forest) {
        PhongMaterial material = new PhongMaterial();
        material.setDiffuseColor(Color.WHITE);
        material.setDiffuseMap(forest ? FOREST_GRASS_TEXTURE : PLAIN_GRASS_TEXTURE);
        material.setSpecularColor(Color.BLACK);
        material.setSpecularPower(0.0);
        return material;
    }

    private static Image loadTexture(String fileName, Image fallback) {
        URL resource = FXEnvironment3DRenderer.class.getClassLoader().getResource(fileName);
        if (resource != null) {
            Image image = new Image(resource.toExternalForm(), false);
            if (!image.isError()) return image;
        }

        Path projectRelative = Paths.get(fileName).toAbsolutePath().normalize();
        if (Files.exists(projectRelative)) {
            Image image = new Image(projectRelative.toUri().toString(), false);
            if (!image.isError()) return image;
        }

        Path userDirRelative = Paths.get(System.getProperty("user.dir"), fileName).toAbsolutePath().normalize();
        if (Files.exists(userDirRelative)) {
            Image image = new Image(userDirRelative.toUri().toString(), false);
            if (!image.isError()) return image;
        }

        return fallback;
    }

    private static Image loadMaterialTexture(String fileName, Image fallback) {
        return loadTexture(MATERIAL_TEXTURE_DIRECTORY + fileName, fallback);
    }

    private PhongMaterial rockMaterial() {
        return cachedRockMaterial;
    }

    private PhongMaterial createRockMaterial() {
        PhongMaterial material = new PhongMaterial();
        material.setDiffuseColor(Color.rgb(93, 91, 87));
        material.setDiffuseMap(ROCK_TEXTURE);
        material.setSpecularColor(Color.rgb(118, 116, 110));
        material.setSpecularPower(5.0);
        return material;
    }

    private PhongMaterial cliffMaterial() {
        return cachedCliffMaterial;
    }

    private PhongMaterial createCliffMaterial() {
        PhongMaterial material = new PhongMaterial();
        material.setDiffuseColor(Color.rgb(92, 78, 62));
        material.setDiffuseMap(ROCK_TEXTURE);
        material.setSpecularColor(Color.rgb(128, 116, 98));
        material.setSpecularPower(3.0);
        return material;
    }

    private PhongMaterial barkMaterial() {
        return cachedBarkMaterial;
    }

    private PhongMaterial createBarkMaterial() {
        PhongMaterial material = new PhongMaterial();
        material.setDiffuseColor(Color.rgb(92, 65, 43));
        material.setDiffuseMap(BARK_TEXTURE);
        material.setSpecularColor(Color.rgb(120, 91, 61));
        material.setSpecularPower(4.0);
        return material;
    }

    private PhongMaterial waterMaterial() {
        return cachedWaterMaterial;
    }

    private PhongMaterial createWaterMaterial() {
        PhongMaterial material = new PhongMaterial();
        material.setDiffuseColor(Color.rgb(58, 148, 172));
        material.setDiffuseMap(WATER_TEXTURE);
        material.setSpecularColor(Color.BLACK);
        material.setSpecularPower(0.0);
        return material;
    }

    private PhongMaterial waterHighlightMaterial() {
        return cachedWaterHighlightMaterial;
    }

    private PhongMaterial createWaterHighlightMaterial() {
        PhongMaterial material = new PhongMaterial();
        material.setDiffuseColor(Color.rgb(112, 230, 255));
        material.setDiffuseMap(WATER_TEXTURE);
        material.setSpecularColor(Color.rgb(210, 252, 255));
        material.setSpecularPower(26.0);
        return material;
    }

    private PhongMaterial underwaterFloorMaterial() {
        return cachedUnderwaterFloorMaterial;
    }

    private PhongMaterial createUnderwaterFloorMaterial() {
        PhongMaterial material = new PhongMaterial();
        material.setDiffuseColor(Color.WHITE);
        material.setDiffuseMap(SEDIMENT_TEXTURE);
        material.setSpecularColor(Color.BLACK);
        material.setSpecularPower(0.0);
        return material;
    }

    private PhongMaterial createStarSkyMaterial() {
        PhongMaterial material = new PhongMaterial();
        material.setDiffuseColor(Color.WHITE);
        material.setDiffuseMap(STAR_SKY_TEXTURE);
        material.setSelfIlluminationMap(STAR_SKY_TEXTURE);
        material.setSpecularColor(Color.BLACK);
        material.setSpecularPower(0.0);
        return material;
    }

    private static WritableImage createGrassTexture(boolean forest) {
        WritableImage image = new WritableImage(GRASS_TEXTURE_SIZE, GRASS_TEXTURE_SIZE);
        PixelWriter writer = image.getPixelWriter();
        for (int y = 0; y < GRASS_TEXTURE_SIZE; y++) {
            for (int x = 0; x < GRASS_TEXTURE_SIZE; x++) {
                writer.setColor(x, y, grassPixelColor(x, y, forest));
            }
        }
        return image;
    }

    private static Color grassPixelColor(int x, int y, boolean forest) {
        double broad = (
            Math.sin(x * 0.026 + y * 0.014) +
            Math.sin(x * 0.012 - y * 0.028 + 1.7) +
            Math.sin((x + y) * 0.018 + 3.2)
        ) / 3.0;
        double fine = textureNoise(x, y, 17) * 2.0 - 1.0;
        double fiber = Math.sin(x * 0.20 + y * 0.34 + fine * 1.25) * 0.5 + 0.5;

        if (forest) {
            double hue = 125 + broad * 6 + fine * 2;
            double saturation = 0.60 + broad * 0.08 + fine * 0.04;
            double brightness = 0.30 + broad * 0.06 + fiber * 0.020 + fine * 0.018;
            return Color.hsb(hue, clamp01(saturation), clamp01(brightness));
        }

        double dryPatch = Math.max(0, broad - 0.18) * 0.24;
        double hue = 92 + broad * 8 + fine * 2;
        double saturation = 0.42 + fine * 0.06 - dryPatch;
        double brightness = 0.64 + broad * 0.075 + fiber * 0.026 + fine * 0.020 + dryPatch * 0.36;
        return Color.hsb(hue, clamp01(saturation), clamp01(brightness));
    }

    private static WritableImage createWaterTexture() {
        WritableImage image = new WritableImage(GRASS_TEXTURE_SIZE, GRASS_TEXTURE_SIZE);
        PixelWriter writer = image.getPixelWriter();
        for (int y = 0; y < GRASS_TEXTURE_SIZE; y++) {
            for (int x = 0; x < GRASS_TEXTURE_SIZE; x++) {
                writer.setColor(x, y, waterPixelColor(x, y));
            }
        }
        return image;
    }

    private static Color waterPixelColor(int x, int y) {
        double waveA = Math.sin(x * 0.075 + Math.sin(y * 0.032) * 2.6);
        double waveB = Math.sin(y * 0.068 + Math.sin(x * 0.036) * 2.2 + 1.4);
        double waveC = Math.sin((x + y) * 0.030 + Math.sin((x - y) * 0.022) * 2.0);
        double broad = (waveA + waveB + waveC) / 3.0;
        double noise = textureNoise(x, y, 29);
        double caustic = Math.pow(Math.max(0.0, broad * 0.72 + noise * 0.28), 5.0);
        double highlight = caustic > 0.18 ? caustic * 0.46 : 0.0;
        double hue = 191 + broad * 7.0;
        double saturation = 0.56 - highlight * 0.36 + noise * 0.04;
        double brightness = 0.44 + broad * 0.10 + noise * 0.08 + highlight;
        return Color.hsb(hue, clamp01(saturation), clamp01(brightness));
    }

    private static WritableImage createUnderwaterFloorTexture() {
        WritableImage image = new WritableImage(GRASS_TEXTURE_SIZE, GRASS_TEXTURE_SIZE);
        PixelWriter writer = image.getPixelWriter();
        for (int y = 0; y < GRASS_TEXTURE_SIZE; y++) {
            for (int x = 0; x < GRASS_TEXTURE_SIZE; x++) {
                writer.setColor(x, y, underwaterFloorPixelColor(x, y));
            }
        }
        return image;
    }

    private static Color underwaterFloorPixelColor(int x, int y) {
        double broad = (
            Math.sin(x * 0.025 + y * 0.018) +
            Math.sin(x * 0.052 - y * 0.020 + 1.8) +
            Math.sin((x + y) * 0.031 + 4.2)
        ) / 3.0;
        double grain = textureNoise(x, y, 37);
        double pebble = textureNoise(x * 3 + 5, y * 3 + 19, 39);
        double brightness = 0.44 + broad * 0.08 + grain * 0.08 + (pebble > 0.82 ? 0.09 : 0.0);
        double saturation = 0.30 + grain * 0.06;
        return Color.hsb(43 + broad * 8, clamp01(saturation), clamp01(brightness));
    }

    private static WritableImage createRockTexture() {
        WritableImage image = new WritableImage(GRASS_TEXTURE_SIZE, GRASS_TEXTURE_SIZE);
        PixelWriter writer = image.getPixelWriter();
        for (int y = 0; y < GRASS_TEXTURE_SIZE; y++) {
            for (int x = 0; x < GRASS_TEXTURE_SIZE; x++) {
                writer.setColor(x, y, rockPixelColor(x, y));
            }
        }
        return image;
    }

    private static Color rockPixelColor(int x, int y) {
        double broad = (
            Math.sin(x * 0.042 + y * 0.018) +
            Math.sin(x * 0.024 - y * 0.054 + 2.4) +
            Math.sin((x + y) * 0.026 + 5.1)
        ) / 3.0;
        double grain = textureNoise(x, y, 41);
        double speckle = textureNoise(x * 3 + 11, y * 3 + 7, 43);
        double crackLine = Math.abs(Math.sin(x * 0.065 + y * 0.115 + Math.sin(y * 0.041) * 2.4));
        double crack = crackLine < 0.055 ? 0.20 : 0.0;
        double brightness = 0.36 + broad * 0.10 + grain * 0.10 + speckle * 0.06 - crack;
        double saturation = 0.05 + speckle * 0.04;
        return Color.hsb(38 + broad * 8, clamp01(saturation), clamp01(brightness));
    }

    private static WritableImage createBarkTexture() {
        WritableImage image = new WritableImage(GRASS_TEXTURE_SIZE, GRASS_TEXTURE_SIZE);
        PixelWriter writer = image.getPixelWriter();
        for (int y = 0; y < GRASS_TEXTURE_SIZE; y++) {
            for (int x = 0; x < GRASS_TEXTURE_SIZE; x++) {
                writer.setColor(x, y, barkPixelColor(x, y));
            }
        }
        return image;
    }

    private static Color barkPixelColor(int x, int y) {
        double vertical = Math.sin(x * 0.16 + Math.sin(y * 0.041) * 2.4) * 0.5 + 0.5;
        double groove = Math.pow(vertical, 3.0);
        double grain = textureNoise(x, y, 67);
        double broad = Math.sin(y * 0.038 + x * 0.012) * 0.5 + 0.5;
        double brightness = 0.26 + broad * 0.10 + grain * 0.06 - groove * 0.12;
        double saturation = 0.38 + grain * 0.08;
        return Color.hsb(31 + broad * 10, clamp01(saturation), clamp01(brightness));
    }

    private static WritableImage createStarSkyTexture() {
        WritableImage image = new WritableImage(STAR_SKY_TEXTURE_WIDTH, STAR_SKY_TEXTURE_HEIGHT);
        PixelWriter writer = image.getPixelWriter();
        for (int y = 0; y < STAR_SKY_TEXTURE_HEIGHT; y++) {
            for (int x = 0; x < STAR_SKY_TEXTURE_WIDTH; x++) {
                writer.setColor(x, y, starSkyPixelColor(x, y));
            }
        }

        for (int i = 0; i < STAR_SKY_STAR_COUNT; i++) {
            int x = (int) Math.round(starRandom(i, 11) * (STAR_SKY_TEXTURE_WIDTH - 1));
            int y = (int) Math.round(starRandom(i, 17) * (STAR_SKY_TEXTURE_HEIGHT - 1));
            double brightness = 0.48 + starRandom(i, 23) * 0.52;
            double blueTint = starRandom(i, 29);
            int radius = starRandom(i, 31) > 0.93 ? 3 : (starRandom(i, 37) > 0.74 ? 2 : 1);
            Color color = Color.hsb(218.0 + blueTint * 26.0, 0.10 + blueTint * 0.28, brightness);
            drawStar(writer, x, y, radius, color);

            if (radius >= 3 || starRandom(i, 41) > 0.985) {
                drawStarGlint(writer, x, y, 7 + (int) (starRandom(i, 43) * 7), color);
            }
        }
        return image;
    }

    private static Color starSkyPixelColor(int x, int y) {
        double vertical = y / Math.max(1.0, STAR_SKY_TEXTURE_HEIGHT - 1.0);
        double broad = (
            Math.sin(x * 0.008 + y * 0.012) +
            Math.sin(x * 0.017 - y * 0.006 + 2.3)
        ) * 0.5;
        double grain = textureNoise(x, y, 83) * 0.018;
        double brightness = 0.040 + vertical * 0.030 + broad * 0.010 + grain;
        return Color.hsb(232.0 + broad * 6.0, 0.78, clamp01(brightness));
    }

    private static void drawStar(PixelWriter writer, int centerX, int centerY, int radius, Color color) {
        int glowRadius = Math.max(1, radius + 2);
        for (int y = centerY - glowRadius; y <= centerY + glowRadius; y++) {
            if (y < 0 || y >= STAR_SKY_TEXTURE_HEIGHT) continue;
            for (int x = centerX - glowRadius; x <= centerX + glowRadius; x++) {
                if (x < 0 || x >= STAR_SKY_TEXTURE_WIDTH) continue;
                double distance = Math.hypot(x - centerX, y - centerY);
                if (distance > glowRadius) continue;
                double falloff = 1.0 - distance / glowRadius;
                double brightness = clamp01(color.getBrightness() * (0.28 + falloff * 0.72));
                double saturation = clamp01(color.getSaturation() * (0.32 + falloff * 0.68));
                writer.setColor(x, y, Color.hsb(color.getHue(), saturation, brightness));
            }
        }
        writer.setColor(centerX, centerY, Color.WHITE);
    }

    private static void drawStarGlint(PixelWriter writer, int centerX, int centerY, int radius, Color color) {
        for (int i = -radius; i <= radius; i++) {
            double falloff = 1.0 - Math.abs(i) / (double) radius;
            Color glint = Color.hsb(color.getHue(), color.getSaturation() * 0.35, clamp01(color.getBrightness() * falloff));
            setStarPixel(writer, centerX + i, centerY, glint);
            setStarPixel(writer, centerX, centerY + i, glint);
            if (Math.abs(i) <= radius / 2) {
                Color diagonal = Color.hsb(color.getHue(), color.getSaturation() * 0.42, clamp01(color.getBrightness() * falloff * 0.58));
                setStarPixel(writer, centerX + i, centerY + i, diagonal);
                setStarPixel(writer, centerX + i, centerY - i, diagonal);
            }
        }
        setStarPixel(writer, centerX, centerY, Color.WHITE);
    }

    private static void setStarPixel(PixelWriter writer, int x, int y, Color color) {
        if (x < 0 || x >= STAR_SKY_TEXTURE_WIDTH || y < 0 || y >= STAR_SKY_TEXTURE_HEIGHT) return;
        writer.setColor(x, y, color);
    }

    private static double starRandom(int index, int salt) {
        double raw = Math.sin((index * 97.173 + salt * 41.937)) * 43758.5453;
        return raw - Math.floor(raw);
    }

    private static double textureNoise(int x, int y, int salt) {
        double raw = Math.sin((x * 127.1 + y * 311.7 + salt * 74.7) * 0.0174533) * 43758.5453;
        return raw - Math.floor(raw);
    }

    private static double clamp01(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }

    private PhongMaterial glossyMaterial(Color diffuse, Color specular, double specularPower) {
        PhongMaterial material = new PhongMaterial();
        material.setDiffuseColor(diffuse);
        material.setSpecularColor(specular);
        material.setSpecularPower(specularPower);
        return material;
    }

    private void setZoomPercent(double percent) {
        double clampedPercent = clamp(percent, MIN_ZOOM_PERCENT, MAX_ZOOM_PERCENT);
        camera.setFieldOfView(zoomPercentToFieldOfView(clampedPercent));
        setCameraDistance(-zoomPercentToCameraDistance(clampedPercent));
        setCameraScreenOffset(cameraScreenX, cameraScreenY);
        updateZoomUi();
    }

    private double getZoomPercent() {
        return fieldOfViewToZoomPercent(camera.getFieldOfView());
    }

    private void setCameraDistance(double distance) {
        cameraDistance = distance;
        applyCameraTransform();
    }

    private void applyMapScale() {
        worldRoot.setScaleX(mapScale);
        worldRoot.setScaleY(mapScale);
        worldRoot.setScaleZ(mapScale);
    }

    private void moveCameraScreen(double deltaX, double deltaY) {
        setCameraScreenOffset(cameraScreenX + deltaX, cameraScreenY + deltaY);
    }

    private void setCameraScreenOffset(double x, double y) {
        cameraScreenX = x;
        cameraScreenY = y;
        applyCameraTransform();
    }

    private void applyCameraTransform() {
        applyCameraTransform(camera);
    }

    private void applyCameraTransform(PerspectiveCamera perspectiveCamera) {
        double viewDistance = Math.abs(cameraDistance);
        double pitchRadians = Math.toRadians(Math.abs(cameraPitch));
        perspectiveCamera.setTranslateX(cameraScreenX);
        perspectiveCamera.setTranslateY(-viewDistance * Math.sin(pitchRadians));
        perspectiveCamera.setTranslateZ(cameraScreenY - viewDistance * Math.cos(pitchRadians));
    }

    private double underwaterFootprintWidth(World world, Lake lake) {
        if (world == null) return Math.abs(DEFAULT_CAMERA_DISTANCE);
        if (lake == null || lake.getShape() == null) return renderedWorldWidth(world);
        Bounds bounds = lake.getShape().getBounds();
        return bounds.getWidth() * underwaterMapScale(world, bounds);
    }

    private double underwaterFootprintHeight(World world, Lake lake) {
        if (world == null) return Math.abs(DEFAULT_CAMERA_DISTANCE);
        if (lake == null || lake.getShape() == null) return renderedWorldHeight(world);
        Bounds bounds = lake.getShape().getBounds();
        return bounds.getHeight() * underwaterMapScale(world, bounds);
    }

    private double currentAspectRatio() {
        return subScene.getHeight() <= 1.0
            ? 16.0 / 9.0
            : Math.max(0.75, subScene.getWidth() / subScene.getHeight());
    }

    private void updateZoomUi() {
        if (zoomSlider == null || zoomLabel == null) return;
        double percent = clamp(getZoomPercent(), MIN_ZOOM_PERCENT, MAX_ZOOM_PERCENT);
        syncingZoomUi = true;
        zoomSlider.setValue(percent);
        syncingZoomUi = false;
        zoomLabel.setText(String.format("Zoom %.0f%%", percent));
    }

    private void updateModeUi() {
        if (surfaceButton == null) return;
        surfaceButton.setVisible(underwaterMode);
        surfaceButton.setManaged(underwaterMode);
    }

    private double zoomPercentToFieldOfView(double percent) {
        double normalized = clamp(percent, MIN_ZOOM_PERCENT, MAX_ZOOM_PERCENT) / 100.0;
        return MAX_FIELD_OF_VIEW - normalized * (MAX_FIELD_OF_VIEW - MIN_FIELD_OF_VIEW);
    }

    private double fieldOfViewToZoomPercent(double fieldOfView) {
        double normalized = (MAX_FIELD_OF_VIEW - clamp(fieldOfView, MIN_FIELD_OF_VIEW, MAX_FIELD_OF_VIEW))
            / (MAX_FIELD_OF_VIEW - MIN_FIELD_OF_VIEW);
        return normalized * 100.0;
    }

    private void configureSurfaceCameraForWorld(World world) {
        if (world == null) return;

        double previousZoom = getZoomPercent();
        surfaceFitCameraDistance = calculateSurfaceFitCameraDistance(world);
        surfaceCloseCameraDistance = calculateSurfaceCloseCameraDistance(surfaceFitCameraDistance);
        setZoomPercent(previousZoom);
    }

    private void configureUnderwaterCameraForLake(World world, Lake lake) {
        if (world == null || lake == null) return;

        double previousZoom = getZoomPercent();
        underwaterFitCameraDistance = calculateUnderwaterFitCameraDistance(world, lake);
        underwaterCloseCameraDistance = calculateUnderwaterCloseCameraDistance(underwaterFitCameraDistance);
        setZoomPercent(previousZoom);
    }

    private void refreshCameraFit() {
        if (renderedWorld == null) return;
        if (underwaterMode && activeUnderwaterLake != null) {
            configureUnderwaterCameraForLake(renderedWorld, activeUnderwaterLake);
        } else {
            configureSurfaceCameraForWorld(renderedWorld);
        }
    }

    private double calculateSurfaceFitCameraDistance(World world) {
        double worldWidth = Math.max(1.0, world.getWidth()) * SURFACE_WORLD_SPACING_SCALE * mapScale;
        double worldHeight = Math.max(1.0, world.getHeight()) * SURFACE_WORLD_SPACING_SCALE * mapScale;
        return calculateFitCameraDistance(
            worldWidth,
            worldHeight,
            FIT_CAMERA_PITCH,
            FIT_CAMERA_PADDING,
            Math.abs(DEFAULT_CAMERA_DISTANCE)
        );
    }

    private double calculateSurfaceCloseCameraDistance(double fitDistance) {
        return clamp(
            fitDistance * CLOSE_CAMERA_DISTANCE_RATIO,
            MIN_CLOSE_CAMERA_DISTANCE,
            MAX_CLOSE_CAMERA_DISTANCE
        );
    }

    private double calculateUnderwaterFitCameraDistance(World world, Lake lake) {
        double footprintWidth = Math.max(1.0, underwaterFootprintWidth(world, lake)) * mapScale;
        double footprintHeight = Math.max(1.0, underwaterFootprintHeight(world, lake)) * mapScale;
        return calculateFitCameraDistance(
            footprintWidth,
            footprintHeight,
            UNDERWATER_FIT_CAMERA_PITCH,
            UNDERWATER_FIT_CAMERA_PADDING,
            360.0
        );
    }

    private double calculateFitCameraDistance(
        double footprintWidth,
        double footprintHeight,
        double pitchDegrees,
        double padding,
        double minimumDistance
    ) {
        double aspect = currentAspectRatio();
        double halfWidth = Math.max(1.0, footprintWidth) * 0.5;
        double halfHeight = Math.max(1.0, footprintHeight) * 0.5;
        double pitchRadians = Math.toRadians(Math.abs(pitchDegrees));
        double tanHalfVerticalFov = Math.tan(Math.toRadians(MAX_FIELD_OF_VIEW) * 0.5);
        double tanHalfHorizontalFov = tanHalfVerticalFov * aspect;

        double frontEdgeDepthOffset = halfHeight * Math.cos(pitchRadians);
        double verticalDistance = frontEdgeDepthOffset + (halfHeight * Math.sin(pitchRadians)) / tanHalfVerticalFov;
        double horizontalDistance = frontEdgeDepthOffset + halfWidth / tanHalfHorizontalFov;
        double distance = Math.max(verticalDistance, horizontalDistance) * padding;
        return Math.max(minimumDistance, distance);
    }

    private double calculateUnderwaterCloseCameraDistance(double fitDistance) {
        return clamp(
            fitDistance * UNDERWATER_CLOSE_CAMERA_DISTANCE_RATIO,
            MIN_UNDERWATER_CLOSE_CAMERA_DISTANCE,
            MAX_UNDERWATER_CLOSE_CAMERA_DISTANCE
        );
    }

    private double zoomPercentToCameraDistance(double percent) {
        double normalized = clamp(percent, MIN_ZOOM_PERCENT, MAX_ZOOM_PERCENT) / 100.0;
        double easedZoom = Math.pow(normalized, 0.85);
        double fitDistance = underwaterMode ? underwaterFitCameraDistance : surfaceFitCameraDistance;
        double closeDistance = underwaterMode ? underwaterCloseCameraDistance : surfaceCloseCameraDistance;
        return fitDistance - easedZoom * (fitDistance - closeDistance);
    }

    private double deterministicRange(int index, int salt, double min, double max) {
        double raw = Math.sin((index + 1) * (salt * 12.9898)) * 43758.5453;
        double normalized = raw - Math.floor(raw);
        return min + normalized * (max - min);
    }

    private double deterministicRange(String key, int salt, double min, double max) {
        int hash = key == null ? 0 : key.hashCode();
        double raw = Math.sin((hash * 0.0137 + salt * 12.9898)) * 43758.5453;
        double normalized = raw - Math.floor(raw);
        return min + normalized * (max - min);
    }

    private double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private static WritableImage createSelectionRingTexture() {
        int size = 128;
        WritableImage image = new WritableImage(size, size);
        PixelWriter writer = image.getPixelWriter();
        double center = size / 2.0;
        double innerR = 48.0;
        double outerR = 58.0;
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                double dist = Math.hypot(x - center, y - center);
                if (dist >= innerR && dist <= outerR) {
                    double factor;
                    if (dist < (innerR + outerR) / 2.0) {
                        factor = (dist - innerR) / ((outerR - innerR) / 2.0);
                    } else {
                        factor = (outerR - dist) / ((outerR - innerR) / 2.0);
                    }
                    double alpha = clamp01(factor);
                    writer.setColor(x, y, Color.hsb(45.0, 0.90, 1.0, alpha));
                } else {
                    writer.setColor(x, y, Color.TRANSPARENT);
                }
            }
        }
        return image;
    }

    private Node findNodeForEntity(Object entity) {
        if (entity == null) return null;
        if (entity instanceof Rabbit) {
            RabbitRenderState rs = rabbitRenderStates.get(((Rabbit) entity).getId());
            return rs != null ? rs.node : null;
        }
        if (entity instanceof Deer) {
            DeerRenderState rs = deerRenderStates.get(((Deer) entity).getId());
            return rs != null ? rs.node : null;
        }
        if (entity instanceof Elephant) {
            ElephantRenderState rs = elephantRenderStates.get(((Elephant) entity).getId());
            return rs != null ? rs.node : null;
        }
        if (entity instanceof Wolf) {
            WolfRenderState rs = wolfRenderStates.get(((Wolf) entity).getId());
            return rs != null ? rs.node : null;
        }
        if (entity instanceof Tiger) {
            TigerRenderState rs = tigerRenderStates.get(((Tiger) entity).getId());
            return rs != null ? rs.node : null;
        }
        if (entity instanceof Hunter) {
            HunterRenderState rs = hunterRenderStates.get(((Hunter) entity).getId());
            return rs != null ? rs.node : null;
        }
        if (entity instanceof Fish) {
            FishRenderState rs = fishRenderStates.get(((Fish) entity).getId());
            return rs != null ? rs.node : null;
        }
        if (entity instanceof DeadAnimal) {
            CorpseRenderState rs = corpseRenderStates.get(((DeadAnimal) entity).getId());
            return rs != null ? rs.node : null;
        }
        if (entity instanceof Plant) {
            Plant plant = (Plant) entity;
            if ("Algae".equals(plant.getName())) {
                AlgaeRenderState rs = algaeRenderStates.get(plant.getId());
                return rs != null ? rs.node : null;
            } else {
                return surfacePlantNodes.get(plant.getId());
            }
        }
        if (entity instanceof Rock || entity instanceof Bush) {
            for (Node child : environmentRoot.getChildren()) {
                if (child.getUserData() == entity) {
                    return child;
                }
            }
        }
        return null;
    }

    private Vector2 getEntityPosition(Object entity) {
        if (entity instanceof Entity) {
            return ((Entity) entity).getPosition();
        }
        if (entity instanceof Rock) {
            return ((Rock) entity).getPosition();
        }
        if (entity instanceof Bush) {
            return ((Bush) entity).getPosition();
        }
        return null;
    }

    private void updateSelectionRing(World world) {
        Object selected = FXRenderer.getSelectedEntity();
        if (selected == null) {
            selectionRing.setVisible(false);
            return;
        }

        Node node = findNodeForEntity(selected);
        if (node == null || !node.isVisible()) {
            selectionRing.setVisible(false);
            return;
        }

        double r = 20.0;
        if (selected instanceof Animal) {
            double animalSize = ((Animal) selected).getSize();
            if (selected instanceof Fish) {
                r = Math.max(12.0, animalSize * UNDERWATER_FISH_VISUAL_SCALE * 0.6);
            } else {
                r = Math.max(15.0, animalSize * SURFACE_ANIMAL_VISUAL_SCALE * 1.25);
            }
        } else if (selected instanceof DeadAnimal) {
            double corpseSize = ((DeadAnimal) selected).getSize();
            if (((DeadAnimal) selected).isFishCorpse()) {
                r = Math.max(12.0, corpseSize * UNDERWATER_FISH_VISUAL_SCALE * 0.6);
            } else {
                r = Math.max(15.0, corpseSize * SURFACE_ANIMAL_VISUAL_SCALE * 1.25);
            }
        } else if (selected instanceof Rock) {
            r = Math.max(15.0, ((Rock) selected).getSize() * SURFACE_ROCK_VISUAL_SCALE * 1.35);
        } else if (selected instanceof Bush) {
            r = Math.max(15.0, ((Bush) selected).getSize() * SURFACE_BUSH_VISUAL_SCALE * 1.35);
        } else if (selected instanceof Plant) {
            Plant plant = (Plant) selected;
            if ("Algae".equals(plant.getName())) {
                r = Math.max(12.0, algaeVisualGrowthScale((Algae) plant) * 16.0);
            } else if ("FruitTree".equals(plant.getName())) {
                r = 38.0;
            } else {
                r = 15.0;
            }
        }

        selectionRing.setScaleX(r * 2.0);
        selectionRing.setScaleZ(r * 2.0);

        double posX = node.getTranslateX();
        double posZ = node.getTranslateZ();
        double posY;

        if (underwaterMode) {
            posY = node.getTranslateY();
        } else {
            Vector2 pos = getEntityPosition(selected);
            if (pos != null && isWaterArea(world, pos)) {
                posY = -1.35;
            } else {
                posY = -0.65;
            }
        }

        selectionRing.setTranslateX(posX);
        selectionRing.setTranslateY(posY);
        selectionRing.setTranslateZ(posZ);
        selectionRing.setVisible(true);
    }

    private static class RabbitRenderState {
        private final Group node;
        private final List<Group> legs;
        private final List<Node> headNodes;
        private final List<Node> neckNodes;
        private final Node feedingNeckBridge;
        private final SurfaceMotionState motion;
        private final double phaseOffset;
        private double facingAngle;

        private RabbitRenderState(Group node) {
            this.node = node;
            this.legs = collectTaggedLegs(node);
            this.headNodes = collectTaggedHeadNodes(node);
            this.neckNodes = collectTaggedNeckNodes(node);
            this.feedingNeckBridge = findTaggedNode(node, FEEDING_NECK_BRIDGE_TAG);
            this.motion = new SurfaceMotionState();
            this.phaseOffset = Math.random() * Math.PI * 2.0;
        }
    }

    private static class DeerRenderState {
        private final Group node;
        private final List<Group> legs;
        private final List<Node> headNodes;
        private final List<Node> neckNodes;
        private final Node feedingNeckBridge;
        private final SurfaceMotionState motion;
        private final double phaseOffset;
        private double facingAngle;

        private DeerRenderState(Group node) {
            this.node = node;
            this.legs = collectTaggedLegs(node);
            this.headNodes = collectTaggedHeadNodes(node);
            this.neckNodes = collectTaggedNeckNodes(node);
            this.feedingNeckBridge = findTaggedNode(node, FEEDING_NECK_BRIDGE_TAG);
            this.motion = new SurfaceMotionState();
            this.phaseOffset = Math.random() * Math.PI * 2.0;
        }
    }

    private static class ElephantRenderState {
        private final Group node;
        private final List<Group> legs;
        private final List<Node> headNodes;
        private final List<Node> neckNodes;
        private final Node feedingNeckBridge;
        private final SurfaceMotionState motion;
        private final double phaseOffset;
        private double facingAngle;

        private ElephantRenderState(Group node) {
            this.node = node;
            this.legs = collectTaggedLegs(node);
            this.headNodes = collectTaggedHeadNodes(node);
            this.neckNodes = collectTaggedNeckNodes(node);
            this.feedingNeckBridge = findTaggedNode(node, FEEDING_NECK_BRIDGE_TAG);
            this.motion = new SurfaceMotionState();
            this.phaseOffset = Math.random() * Math.PI * 2.0;
        }
    }

    private static class WolfRenderState {
        private final Group node;
        private final List<Group> legs;
        private final List<Node> headNodes;
        private final List<Node> neckNodes;
        private final Node feedingNeckBridge;
        private final SurfaceMotionState motion;
        private final double phaseOffset;
        private double facingAngle;

        private WolfRenderState(Group node) {
            this.node = node;
            this.legs = collectTaggedLegs(node);
            this.headNodes = collectTaggedHeadNodes(node);
            this.neckNodes = collectTaggedNeckNodes(node);
            this.feedingNeckBridge = findTaggedNode(node, FEEDING_NECK_BRIDGE_TAG);
            this.motion = new SurfaceMotionState();
            this.phaseOffset = Math.random() * Math.PI * 2.0;
        }
    }

    private static class TigerRenderState {
        private final Group node;
        private final List<Group> legs;
        private final List<Node> headNodes;
        private final List<Node> neckNodes;
        private final Node feedingNeckBridge;
        private final SurfaceMotionState motion;
        private final double phaseOffset;
        private double facingAngle;

        private TigerRenderState(Group node) {
            this.node = node;
            this.legs = collectTaggedLegs(node);
            this.headNodes = collectTaggedHeadNodes(node);
            this.neckNodes = collectTaggedNeckNodes(node);
            this.feedingNeckBridge = findTaggedNode(node, FEEDING_NECK_BRIDGE_TAG);
            this.motion = new SurfaceMotionState();
            this.phaseOffset = Math.random() * Math.PI * 2.0;
        }
    }

    private static class HunterRenderState {
        private final Group node;
        private final List<Group> legs;
        private final List<Node> headNodes;
        private final List<Node> neckNodes;
        private final Node feedingNeckBridge;
        private final Group weaponGroup;
        private final SurfaceMotionState motion;
        private final double phaseOffset;
        private double facingAngle;

        private HunterRenderState(Group node) {
            this.node = node;
            this.legs = collectTaggedBipedLegs(node);
            this.headNodes = collectTaggedHeadNodes(node);
            this.neckNodes = collectTaggedNeckNodes(node);
            this.feedingNeckBridge = findTaggedNode(node, FEEDING_NECK_BRIDGE_TAG);
            this.weaponGroup = findTaggedGroup(node, HUNTER_WEAPON_TAG);
            this.motion = new SurfaceMotionState();
            this.phaseOffset = Math.random() * Math.PI * 2.0;
        }
    }

    private static class SurfaceMotionState {
        private boolean initialized;
        private double x;
        private double y;
        private double z;
        private double yaw;
        private double lastTransformUpdateSeconds;
        private boolean gaitInitialized;
        private double gaitBlend;
        private double lastGaitUpdateSeconds;
        private boolean headInitialized;
        private double headDip;
        private double lastHeadUpdateSeconds;
    }

    private static class FishRenderState {
        private final Group node;
        private final Group body;
        private final Group tail;
        private final double baseSwimY;
        private final double verticalAmplitude;
        private final double verticalFrequency;
        private final double tailFrequency;
        private final double phaseOffset;
        private double facingAngle;

        private FishRenderState(Group node, Group body, Group tail,
                                double baseSwimY, double verticalAmplitude,
                                double verticalFrequency, double tailFrequency,
                                double phaseOffset) {
            this.node = node;
            this.body = body;
            this.tail = tail;
            this.baseSwimY = baseSwimY;
            this.verticalAmplitude = verticalAmplitude;
            this.verticalFrequency = verticalFrequency;
            this.tailFrequency = tailFrequency;
            this.phaseOffset = phaseOffset;
        }
    }

    private static class AlgaeRenderState {
        private final Group node;
        private final double swayFrequency;
        private final double swayAmplitude;
        private final double phaseOffset;

        private AlgaeRenderState(Group node,
                                 double swayFrequency,
                                 double swayAmplitude,
                                 double phaseOffset) {
            this.node = node;
            this.swayFrequency = swayFrequency;
            this.swayAmplitude = swayAmplitude;
            this.phaseOffset = phaseOffset;
        }
    }

    private static class CorpseRenderState {
        private final Group node;
        private final Group body;
        private final double size;
        private final double createdAtSeconds;
        private final double facingAngle;
        private final double phaseOffset;
        private final boolean fishCorpse;
        private Vector2 lastPosition;
        private boolean vanishing;
        private double vanishStartSeconds;

        private CorpseRenderState(Group node, Group body, Vector2 lastPosition,
                                  double createdAtSeconds, double facingAngle,
                                  double phaseOffset, boolean fishCorpse) {
            this.node = node;
            this.body = body;
            this.size = Math.max(1.0, node.getBoundsInLocal().getWidth());
            this.lastPosition = lastPosition;
            this.createdAtSeconds = createdAtSeconds;
            this.facingAngle = facingAngle;
            this.phaseOffset = phaseOffset;
            this.fishCorpse = fishCorpse;
            this.vanishStartSeconds = createdAtSeconds;
        }
    }
}
