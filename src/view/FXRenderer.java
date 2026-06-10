package view;

import entities.Entity;
import entities.animals.*;
import entities.plants.Plant;
import environment.Lake;
import environment.Rock;
import environment.Bush;
import environment.TerrainType;
import environment.TerrainZone;
import geometry.PolygonShape;
import geometry.Vector2;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import world.World;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FXRenderer {

    private static final Color VOID_COLOR = Color.rgb(20, 25, 20);
    private static final Color BG_COLOR = Color.rgb(91, 151, 73);
    private static final Color GRASS_PATTERN = Color.rgb(118, 176, 83, 0.22);
    private static final Color FOREST_COLOR = Color.rgb(25, 87, 39, 0.62);
    private static final Color FOREST_DEEP_COLOR = Color.rgb(10, 48, 21, 0.34);
    private static final Color FOREST_STROKE = Color.rgb(11, 55, 23, 0.82);
    private static final Color WATER_ZONE_COLOR = Color.rgb(45, 113, 139, 0.26);
    private static final Color WATER_ZONE_STROKE = Color.rgb(61, 141, 170, 0.65);
    private static final Color LAKE_FILL = Color.rgb(19, 86, 104);
    private static final Color LAKE_STROKE = Color.rgb(103, 182, 199, 0.74);
    private static final Color ROCK_FILL = Color.rgb(84, 89, 79);
    private static final Color ROCK_STROKE = Color.rgb(111, 118, 104);
    private static final Color DEFAULT_ANIMAL_COLOR = Color.WHITE;
    private static final Color CORPSE_COLOR = Color.rgb(105, 30, 30);
    private static final double DAY_NIGHT_CYCLE_SECONDS = 90.0;
    private static final double NIGHT_START_SECONDS = 60.0;
    private static final double NIGHT_FADE_SECONDS = 6.0;
    private static final double NIGHT_DARKNESS_ALPHA = 0.36;

    public enum RenderMode {
        BASIC,
        STYLIZED,
        SPRITE
    }

    private RenderMode renderMode = RenderMode.STYLIZED;
    private final Map<Class<? extends Animal>, javafx.scene.image.Image> spriteSheets = new HashMap<>();

    public void setRenderMode(RenderMode mode) { this.renderMode = mode; }
    public RenderMode getRenderMode() { return this.renderMode; }

    private final Canvas canvas;
    private final GraphicsContext gc;
    private boolean showDebug = true;
    private static Object selectedEntity;
    private final Map<Class<? extends Animal>, Color> animalRenderConfig;

    public FXRenderer(Canvas canvas) {
        this.canvas = canvas;
        this.gc = canvas.getGraphicsContext2D();
        this.animalRenderConfig = new HashMap<>();
        setupRenderConfig();
        loadSpriteSheets();
    }

    private void setupRenderConfig() {
        animalRenderConfig.put(Wolf.class, Color.rgb(169, 46, 35));
        animalRenderConfig.put(Rabbit.class, Color.rgb(186, 220, 143));
        animalRenderConfig.put(Deer.class, Color.rgb(200, 150, 100));
        animalRenderConfig.put(Elephant.class, Color.rgb(145, 140, 110));
        animalRenderConfig.put(Tiger.class, Color.rgb(235, 110, 25));
        animalRenderConfig.put(Hunter.class, Color.rgb(190, 100, 210));
        animalRenderConfig.put(Fish.class, Color.rgb(0, 240, 255)); // Bright neon cyan
    }

    private void loadSpriteSheets() {
        loadSpriteSheet(Rabbit.class, "/images/rabbit_sprite.png");
        loadSpriteSheet(Wolf.class, "/images/wolf_sprite.png");
        loadSpriteSheet(Tiger.class, "/images/tiger_sprite.png");
        loadSpriteSheet(Deer.class, "/images/deer_sprite.png");
        loadSpriteSheet(Elephant.class, "/images/elephant_sprite.png");
        loadSpriteSheet(Hunter.class, "/images/hunter_sprite.png");
        loadSpriteSheet(Fish.class, "/images/fish_sprite.png");
    }

    private void loadSpriteSheet(Class<? extends Animal> clazz, String path) {
        try {
            InputStream stream = openResourceStream(path);
            if (stream != null) {
                javafx.scene.image.Image rawImg = new javafx.scene.image.Image(stream);
                javafx.scene.image.Image transparentImg = makeColorTransparent(rawImg, Color.WHITE);
                spriteSheets.put(clazz, transparentImg);
                stream.close();
            } else {
                System.err.println("Could not find sprite sheet resource: " + path);
            }
        } catch (Exception e) {
            System.err.println("Error loading sprite sheet for " + clazz.getSimpleName() + ": " + e.getMessage());
        }
    }

    public static InputStream openResourceStream(String path) {
        InputStream stream = FXRenderer.class.getResourceAsStream(path);
        if (stream != null) return stream;

        String normalizedPath = path.startsWith("/") ? path.substring(1) : path;
        Path sourcePath = Path.of("src", normalizedPath);
        if (Files.exists(sourcePath)) {
            try {
                return Files.newInputStream(sourcePath);
            } catch (Exception e) {
                System.err.println("Error opening resource file " + sourcePath + ": " + e.getMessage());
            }
        }
        return null;
    }

    private javafx.scene.image.Image makeColorTransparent(javafx.scene.image.Image inputImage, Color colorToRemove) {
        int w = (int) inputImage.getWidth();
        int h = (int) inputImage.getHeight();
        if (w <= 0 || h <= 0) return inputImage;
        javafx.scene.image.WritableImage outputImage = new javafx.scene.image.WritableImage(w, h);
        javafx.scene.image.PixelReader pr = inputImage.getPixelReader();
        javafx.scene.image.PixelWriter pw = outputImage.getPixelWriter();
        
        double tr = colorToRemove.getRed();
        double tg = colorToRemove.getGreen();
        double tb = colorToRemove.getBlue();
        
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                Color c = pr.getColor(x, y);
                double diff = Math.abs(c.getRed() - tr) + Math.abs(c.getGreen() - tg) + Math.abs(c.getBlue() - tb);
                if (diff < 0.05) {
                    pw.setColor(x, y, Color.TRANSPARENT);
                } else {
                    pw.setColor(x, y, c);
                }
            }
        }
        return outputImage;
    }

    public void toggleDebug() { this.showDebug = !this.showDebug; }
    public static void setSelectedAnimal(Animal animal) { selectedEntity = animal; }
    public static void setSelectedEntity(Object entity) { selectedEntity = entity; }
    public static Object getSelectedEntity() { return selectedEntity; }
    public static Animal getSelectedAnimal() {
        return selectedEntity instanceof Animal ? (Animal) selectedEntity : null;
    }

    public Animal findAnimalAt(World world, double screenX, double screenY, Camera camera) {
        Object selected = findEntityAt(world, screenX, screenY, camera);
        return selected instanceof Animal ? (Animal) selected : null;
    }

    public Object findEntityAt(World world, double screenX, double screenY, Camera camera) {
        if (world == null || camera == null) return null;
        Vector2 worldPoint = camera.screenToWorld(screenX, screenY);
        Object nearest = null;
        double nearestDistance = Double.MAX_VALUE;

        for (Animal animal : world.getAnimals()) {
            double baseRadius = animal.getSize();
            if (animal instanceof Fish) {
                baseRadius = Math.max(10.0, baseRadius * 1.6);
            } else if (animal instanceof Tiger) {
                baseRadius = baseRadius * 1.28;
            } else if (animal instanceof Wolf) {
                baseRadius = baseRadius * 1.08;
            }
            double radius = Math.max(8.0, baseRadius * 0.65);
            double distance = worldPoint.distanceTo(animal.getPosition());
            if (distance <= radius && distance < nearestDistance) {
                nearest = animal;
                nearestDistance = distance;
            }
        }

        for (Plant plant : world.getPlants()) {
            double radius = Math.max(7.0, plant.getSize() * 0.9);
            double distance = worldPoint.distanceTo(plant.getPosition());
            if ("FruitTree".equals(plant.getName())) {
                Vector2 canopyCenter = plant.getPosition().add(new Vector2(0, -24));
                Vector2 trunkCenter = plant.getPosition().add(new Vector2(0, -9));
                radius = 30.0;
                distance = Math.min(worldPoint.distanceTo(canopyCenter), worldPoint.distanceTo(trunkCenter));
            }
            if (distance <= radius && distance < nearestDistance) {
                nearest = plant;
                nearestDistance = distance;
            }
        }

        for (Rock rock : world.getRocks()) {
            double radius = Math.max(14.0, rock.getSize());
            double distance = worldPoint.distanceTo(rock.getPosition());
            if (distance <= radius && distance < nearestDistance) {
                nearest = rock;
                nearestDistance = distance;
            }
        }

        for (Bush bush : world.getBushes()) {
            double radius = Math.max(15.0, bush.getSize());
            double distance = worldPoint.distanceTo(bush.getPosition());
            if (distance <= radius && distance < nearestDistance) {
                nearest = bush;
                nearestDistance = distance;
            }
        }

        for (DeadAnimal corpse : world.getCorpses()) {
            double radius = Math.max(8.0, corpse.getSize());
            double distance = worldPoint.distanceTo(corpse.getPosition());
            if (distance <= radius && distance < nearestDistance) {
                nearest = corpse;
                nearestDistance = distance;
            }
        }

        return nearest;
    }

    public boolean isDeleteButtonAt(double screenX, double screenY) {
        if (selectedEntity == null) return false;
        double panelW = 300;
        double x = canvas.getWidth() - panelW - 16;
        double y = 16;
        if (x < 380) x = Math.max(16, canvas.getWidth() - panelW - 16);
        double buttonX = x + 14;
        double buttonY = y + getSelectedPanelHeight() - 42;
        double buttonW = panelW - 28;
        double buttonH = 28;
        return screenX >= buttonX && screenX <= buttonX + buttonW
            && screenY >= buttonY && screenY <= buttonY + buttonH;
    }

    public void renderOnlyHUD(World world) {
        if (world == null) return;
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        if (selectedEntity != null && !world.containsEntity(selectedEntity)) {
            selectedEntity = null;
        }
        drawSelectedEntityHud();
    }

    public void renderWorld(World world, Camera camera) {
        if (world == null || camera == null) return;

        // --- Render Background (Void) ---
        gc.setFill(VOID_COLOR);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        gc.save();
        
        // --- Apply Camera Transformation ---
        gc.translate(canvas.getWidth() / 2, canvas.getHeight() / 2);
        gc.scale(camera.getZoom(), camera.getZoom());
        gc.translate(-camera.getX(), -camera.getY());

        // --- Render Map Floor ---
        gc.setFill(BG_COLOR);
        gc.fillRect(0, 0, world.getWidth(), world.getHeight());
        
        // --- Render Border ---
        gc.setStroke(Color.rgb(0, 0, 0, 0.45));
        gc.setLineWidth(2.0 / camera.getZoom());
        gc.strokeRect(0, 0, world.getWidth(), world.getHeight());

        drawGrassBasePattern(world);
        drawWindGusts(world);

        for (TerrainZone zone : world.getTerrainZones()) {
            drawTerrainZone(zone);
        }
        for (TerrainZone zone : world.getTerrainZones()) {
            drawTerrainLabel(zone);
        }
        drawForestCanopyPoints(world);
        for (Lake lake : world.getLakes()) {
            drawPolygon(lake.getShape(), LAKE_FILL, LAKE_STROKE, 4);
            
            // Vẽ các gợn sóng nước lan tỏa sinh động trong lòng hồ
            List<Vector2> pts = lake.getShape().getPoints();
            if (!pts.isEmpty()) {
                double avgX = 0;
                double avgY = 0;
                for (Vector2 p : pts) {
                    avgX += p.getX();
                    avgY += p.getY();
                }
                avgX /= pts.size();
                avgY /= pts.size();
                
                double time = world.getElapsedTimeSeconds();
                for (int j = 0; j < 2; j++) {
                    double offset = j * 1.5;
                    double rippleTime = (time + offset) % 3.0;
                    double radius = rippleTime * 14.0;
                    double alpha = 0.22 * (1.0 - rippleTime / 3.0);
                    if (alpha > 0) {
                        gc.setStroke(Color.rgb(255, 255, 255, alpha));
                        gc.setLineWidth(1.0);
                        gc.strokeOval(avgX - radius, avgY - radius, radius * 2, radius * 2);
                    }
                }
            }
        }

        for (Plant plant : world.getPlants()) {
            Vector2 pos = plant.getPosition();
            double size = plant.getSize() + (plant.getGrowth() / plant.getMaxGrowth() * plant.getSize());
            double time = world.getElapsedTimeSeconds();

            if (plant.getName().equals("FruitTree")) {
                // 1. Soft Shadow (không lắc lư)
                gc.save();
                gc.translate(pos.getX(), pos.getY());
                gc.setFill(Color.rgb(0, 0, 0, 0.12));
                gc.fillOval(-18, -4, 36, 10);
                
                // Hiệu ứng lắc lư trong gió (Wind sway) cho thân và tán cây
                double sway = Math.sin(time * 2.2 + pos.getX() * 0.01) * 2.2; // góc lắc lư
                gc.rotate(sway);

                // 2. Trunk (Vẽ thân cây có gốc loe)
                gc.setFill(Color.rgb(96, 60, 30));
                double[] tx = { -8, 8, 12, -12 };
                double[] ty = { -22, -22, 0, 0 };
                gc.fillPolygon(tx, ty, 4);
                gc.setStroke(Color.rgb(60, 35, 15));
                gc.setLineWidth(1.5);
                gc.strokePolygon(tx, ty, 4);
                
                // 3. Canopy (Vẽ tán lá dạng đám mây nhiều lớp màu gradient)
                double cx = 0;
                double cy = -38;
                
                gc.save();
                if (plant == selectedEntity) {
                    gc.setStroke(Color.GOLD);
                    gc.setLineWidth(3.0);
                } else {
                    gc.setStroke(Color.rgb(11, 52, 20, 0.8));
                    gc.setLineWidth(1.5);
                }
                
                // Lớp tán lá dưới trái
                gc.setFill(Color.rgb(20, 68, 25));
                gc.fillOval(cx - 30, cy - 8, 32, 28);
                gc.strokeOval(cx - 30, cy - 8, 32, 28);
                
                // Lớp tán lá dưới phải
                gc.fillOval(cx - 2, cy - 8, 32, 28);
                gc.strokeOval(cx - 2, cy - 8, 32, 28);
                
                // Lớp tán lá trên đỉnh
                gc.setFill(Color.rgb(34, 102, 42));
                gc.fillOval(cx - 24, cy - 25, 48, 38);
                gc.strokeOval(cx - 24, cy - 25, 48, 38);
                
                gc.restore();
                
                // 4. Quả táo đỏ trĩu cành (vẽ nhiều quả)
                gc.setFill(Color.rgb(220, 50, 50));
                gc.fillOval(cx - 16, cy - 2, 8, 8);
                gc.fillOval(cx + 8, cy - 2, 8, 8);
                gc.fillOval(cx - 6, cy - 14, 8, 8);
                gc.fillOval(cx + 6, cy - 18, 8, 8);

                gc.restore();
            } else if (plant.getName().equals("Algae")) {
                gc.save();
                gc.translate(pos.getX(), pos.getY());
                
                // Hiệu ứng sóng nước lay động tảo biển
                double waterSway = Math.sin(time * 1.6 + pos.getX() * 0.05) * 3.5;
                gc.rotate(waterSway);

                gc.setFill(Color.rgb(40, 180, 110, 0.8));
                // Vẽ 3 lá tròn tụ lại dạng cỏ ba lá nước
                gc.fillOval(-5, -5, 6, 6);
                gc.fillOval(-1, -5, 6, 6);
                gc.fillOval(-3, -1, 6, 6);
                
                if (plant == selectedEntity) {
                    gc.setStroke(Color.GOLD);
                    gc.setLineWidth(1.5);
                    gc.strokeOval(-6, -6, 12, 12);
                }
                gc.restore();
            } else {
                gc.save();
                gc.translate(pos.getX(), pos.getY());

                // Bóng đổ nhẹ dưới bụi cỏ (không lắc lư)
                gc.setFill(Color.rgb(0, 0, 0, 0.08));
                gc.fillOval(-size * 0.6, size * 0.1, size * 1.2, size * 0.4);
                
                // Hiệu ứng gió thổi lắc lư cỏ
                double grassSway = Math.sin(time * 3.0 + pos.getX() * 0.04) * 4.5;
                gc.rotate(grassSway);

                gc.setFill(Color.rgb(95, 174, 60));
                if (plant == selectedEntity) {
                    gc.setStroke(Color.GOLD);
                    gc.setLineWidth(2.0);
                } else {
                    gc.setStroke(Color.rgb(65, 134, 30));
                    gc.setLineWidth(1.0);
                }
                
                // Vẽ bụi cỏ 3 nhành nhọn vươn lên
                gc.beginPath();
                gc.moveTo(-size * 0.5, size * 0.3);
                gc.quadraticCurveTo(-size * 0.4, -size * 0.4, -size * 0.6, -size * 0.5);
                gc.quadraticCurveTo(-size * 0.2, -size * 0.3, -size * 0.2, size * 0.3);
                
                gc.quadraticCurveTo(0, -size * 0.6, 0, -size * 0.7);
                gc.quadraticCurveTo(size * 0.2, -size * 0.3, size * 0.2, size * 0.3);
                
                gc.quadraticCurveTo(size * 0.4, -size * 0.4, size * 0.6, -size * 0.5);
                gc.quadraticCurveTo(size * 0.3, size * 0.2, size * 0.5, size * 0.3);
                gc.closePath();
                gc.fill();
                gc.stroke();
                gc.restore();
            }
        }

        for (Rock rock : world.getRocks()) {
            Vector2 pos = rock.getPosition();
            double size = rock.getSize();
            
            // 1. Soft Shadow
            gc.setFill(Color.rgb(0, 0, 0, 0.12));
            gc.fillOval(pos.getX() - size * 1.1, pos.getY() - size * 0.5, size * 2.2, size * 1.1);
            
            gc.save();
            if (rock == selectedEntity) {
                gc.setStroke(Color.GOLD);
                gc.setLineWidth(3.0);
            } else {
                gc.setStroke(ROCK_STROKE);
                gc.setLineWidth(1.5);
            }
            
            // Vẽ viên đá có góc cạnh phong cách low-poly
            double x = pos.getX();
            double y = pos.getY();
            
            // Mặt bên trái (tối hơn)
            gc.setFill(Color.rgb(75, 79, 70));
            double[] px1 = { x, x - size, x - size * 0.3, x };
            double[] py1 = { y - size * 0.7, y, y + size * 0.5, y - size * 0.1 };
            gc.fillPolygon(px1, py1, 4);
            gc.strokePolygon(px1, py1, 4);
            
            // Mặt bên phải (sáng hơn)
            gc.setFill(Color.rgb(105, 110, 100));
            double[] px2 = { x, x + size, x + size * 0.3, x };
            double[] py2 = { y - size * 0.7, y, y + size * 0.5, y - size * 0.1 };
            gc.fillPolygon(px2, py2, 4);
            gc.strokePolygon(px2, py2, 4);
            
            gc.restore();
        }

        for (Bush bush : world.getBushes()) {
            Vector2 pos = bush.getPosition();
            double size = bush.getSize();
            
            // Soft Shadow
            gc.setFill(Color.rgb(0, 0, 0, 0.10));
            gc.fillOval(pos.getX() - size * 1.2, pos.getY() - size * 0.2, size * 2.4, size * 0.8);
            
            gc.save();
            if (bush == selectedEntity) {
                gc.setStroke(Color.GOLD);
                gc.setLineWidth(3.0);
            } else {
                gc.setStroke(Color.rgb(16, 60, 20));
                gc.setLineWidth(1.5);
            }
            
            // Bụi cây dạng đám mây nhiều lớp
            double bx = pos.getX();
            double by = pos.getY();
            
            gc.setFill(Color.rgb(25, 75, 34));
            gc.fillOval(bx - size, by - size * 0.7, size, size);
            gc.strokeOval(bx - size, by - size * 0.7, size, size);
            
            gc.fillOval(bx, by - size * 0.7, size, size);
            gc.strokeOval(bx, by - size * 0.7, size, size);
            
            gc.setFill(Color.rgb(38, 105, 48));
            gc.fillOval(bx - size * 0.6, by - size, size * 1.2, size);
            gc.strokeOval(bx - size * 0.6, by - size, size * 1.2, size);
            
            gc.restore();
        }

        for (DeadAnimal corpse : world.getCorpses()) {
            Vector2 pos = corpse.getPosition();
            double radius = corpse.getSize();
            
            // Soft Shadow
            gc.setFill(Color.rgb(0, 0, 0, 0.12));
            gc.fillOval(pos.getX() - radius * 0.9, pos.getY() + radius * 0.2, radius * 1.8, radius * 0.6);
            
            gc.save();
            if (corpse == selectedEntity) {
                gc.setStroke(Color.GOLD);
                gc.setLineWidth(3.0);
            } else {
                gc.setStroke(Color.rgb(60, 60, 60));
                gc.setLineWidth(1.5);
            }
            
            double cx = pos.getX();
            double cy = pos.getY();
            
            // Tấm bia mộ (tombstone)
            gc.setFill(Color.rgb(110, 110, 110));
            gc.beginPath();
            gc.moveTo(cx - radius * 0.5, cy + radius * 0.4);
            gc.lineTo(cx - radius * 0.5, cy - radius * 0.3);
            gc.quadraticCurveTo(cx, cy - radius * 0.75, cx + radius * 0.5, cy - radius * 0.3);
            gc.lineTo(cx + radius * 0.5, cy + radius * 0.4);
            gc.closePath();
            gc.fill();
            gc.stroke();
            
            // Hình chữ thập xám sẫm trên bia
            gc.setStroke(Color.rgb(70, 70, 70));
            gc.setLineWidth(2.0);
            gc.strokeLine(cx, cy - radius * 0.4, cx, cy + radius * 0.1);
            gc.strokeLine(cx - radius * 0.25, cy - radius * 0.15, cx + radius * 0.25, cy - radius * 0.15);
            
            gc.restore();
        }

        for (Animal animal : world.getAnimals()) {
            Vector2 pos = animal.getPosition();
            Color renderColor = animalRenderConfig.getOrDefault(animal.getClass(), DEFAULT_ANIMAL_COLOR);
            if (renderColor == DEFAULT_ANIMAL_COLOR && animal instanceof Carnivore) {
                renderColor = Color.rgb(169, 46, 35);
            }

            double radius = animal.getSize();
            if (animal instanceof Fish) {
                radius = Math.max(10.0, radius * 1.6);
            } else if (animal instanceof Tiger) {
                radius = radius * 1.28; // Phóng to Hổ 28% để nổi bật và dễ phân biệt với Sói
            } else if (animal instanceof Wolf) {
                radius = radius * 1.08; // Phóng to Sói 8% để dễ nhìn và rõ nét dáng sói
            }
            
            // Góc xoay và tạo chuyển động lắc lư nhảy cho con vật
            double angle = 0.0;
            Vector2 vel = animal.getVelocity();
            if (vel != null && vel.length() > 0.1) {
                angle = Math.toDegrees(Math.atan2(vel.getY(), vel.getX()));
            }
            
            if (renderMode == RenderMode.BASIC) {
                double size = radius * 2;
                gc.save();
                gc.translate(pos.getX(), pos.getY());
                
                Color basicColor = renderColor;
                if (animal instanceof Rabbit) basicColor = Color.GREEN;
                else if (animal instanceof Wolf) basicColor = Color.RED;
                else if (animal instanceof Tiger) basicColor = Color.ORANGE;
                else if (animal instanceof Deer) basicColor = Color.rgb(139, 69, 19);
                else if (animal instanceof Elephant) basicColor = Color.GRAY;
                else if (animal instanceof Hunter) basicColor = Color.PURPLE;
                else if (animal instanceof Fish) basicColor = Color.CYAN;
                
                gc.setFill(basicColor);
                if (animal == selectedEntity) {
                    gc.setStroke(Color.GOLD);
                    gc.setLineWidth(3.0);
                } else {
                    gc.setStroke(Color.BLACK);
                    gc.setLineWidth(1.5);
                }
                
                if (animal instanceof Wolf || animal instanceof Tiger || animal instanceof Hunter) {
                    gc.fillRect(-radius, -radius, size, size);
                    gc.strokeRect(-radius, -radius, size, size);
                } else {
                    gc.fillOval(-radius, -radius, size, size);
                    gc.strokeOval(-radius, -radius, size, size);
                }
                
                gc.rotate(angle);
                gc.setStroke(Color.BLACK);
                gc.setLineWidth(2.0);
                gc.strokeLine(0, 0, radius, 0);
                
                gc.restore();
            } else {
                gc.save();
                double hopY = 0;
                double scaleX = 1.0;
                double scaleY = 1.0;
                
                boolean isRunning = false;
                boolean isEating = false;
                boolean isDrinking = false;
                if (animal.getCurrentState() != null) {
                    String stateName = animal.getCurrentState().getName();
                    isRunning = "FLEEING".equals(stateName) || "CHASING".equals(stateName);
                    isEating = "EATING".equals(stateName);
                    isDrinking = "DRINKING".equals(stateName);
                }
                
                double time = world.getElapsedTimeSeconds();
                double speed = vel == null ? 0 : vel.length();
                
                if (speed > 2.0) {
                    if (animal instanceof Rabbit || animal instanceof Deer) {
                        double frequency = isRunning ? 15.0 : 8.0;
                        double hopAmp = isRunning ? 5.0 : 2.5;
                        double sinVal = Math.sin(time * frequency);
                        hopY = -Math.abs(sinVal) * hopAmp;
                        scaleX = 1.0 + sinVal * 0.08;
                        scaleY = 1.0 - sinVal * 0.08;
                    } else {
                        double frequency = isRunning ? 18.0 : 10.0;
                        double wobbleAmp = isRunning ? 4.0 : 2.0;
                        double cosVal = Math.cos(time * frequency);
                        scaleX = 1.0 + cosVal * 0.05;
                        scaleY = 1.0 - cosVal * 0.05;
                    }
                } else if (isEating || isDrinking) {
                    double sinVal = Math.sin(time * 10.0);
                    hopY = Math.abs(sinVal) * 2.0;
                }
                
                // Vẽ bóng đổ dưới đất
                gc.setFill(Color.rgb(0, 0, 0, 0.15));
                double shadowRadius = radius * 0.9;
                double shadowScale = 1.0 + (hopY / 20.0);
                gc.fillOval(pos.getX() - shadowRadius * shadowScale / 2.0, pos.getY() + radius * 0.3, shadowRadius * shadowScale, radius * 0.4);
                
                // Dịch chuyển và xoay
                gc.translate(pos.getX(), pos.getY() + hopY);
                if (renderMode == RenderMode.SPRITE && !(animal instanceof Fish)) {
                    // Trong chế độ Sprite, thú trên cạn luôn đứng thẳng (không chổng ngược), chỉ lật ngang nếu đi về bên trái
                    if (vel != null && vel.getX() < -0.1) {
                        gc.scale(-scaleX, scaleY);
                    } else {
                        gc.scale(scaleX, scaleY);
                    }
                } else {
                    gc.rotate(angle);
                    gc.scale(scaleX, scaleY);
                }
                
                if (renderMode == RenderMode.SPRITE) {
                    javafx.scene.image.Image sheet = spriteSheets.get(animal.getClass());
                    if (sheet != null) {
                        drawAnimalSprite(gc, animal, radius, sheet, animal == selectedEntity, world);
                    } else {
                        drawStylizedAnimal(gc, animal, radius, renderColor, animal == selectedEntity);
                    }
                } else {
                    drawStylizedAnimal(gc, animal, radius, renderColor, animal == selectedEntity);
                }
                
                gc.restore();
            }

            // Vòng tròn tầm nhìn màu vàng nếu được chọn
            if (animal == selectedEntity) {
                gc.save();
                gc.setStroke(Color.rgb(255, 215, 0, 0.28));
                gc.setLineWidth(1.5);
                double vr = animal.getVisionRange();
                gc.strokeOval(pos.getX() - vr, pos.getY() - vr, vr * 2, vr * 2);
                gc.restore();
            }

            if (showDebug) {
                gc.setFont(Font.font("Consolas", 10));
                gc.setFill(Color.WHITE);
                gc.fillText(animal.getName() + " [" + animal.getState() + "]", pos.getX() + 8, pos.getY() - 6);
            }
        }

        gc.restore();

        drawNightOverlay(world);

        if (showDebug) drawDebugHud(world, camera);
        if (selectedEntity != null && !world.containsEntity(selectedEntity)) {
            selectedEntity = null;
        }
        drawSelectedEntityHud();
    }

    private void drawNightOverlay(World world) {
        double alpha = getNightOverlayAlpha(world);
        if (alpha <= 0) return;

        // Vẽ màn đêm bao phủ
        gc.setFill(Color.rgb(4, 8, 18, alpha));
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        // Vẽ đom đóm lấp lánh bay lơ lửng vào ban đêm
        if (alpha > 0.1) {
            gc.save();
            double time = world.getElapsedTimeSeconds();
            for (int i = 0; i < 40; i++) {
                // Xác định vị trí đom đóm giả lập ngẫu nhiên cố định dựa trên index
                double rawX = Math.abs(Math.sin(i * 1234.56));
                double rawY = Math.abs(Math.cos(i * 789.10));
                double bx = rawX * world.getWidth();
                double by = rawY * world.getHeight();
                
                // Hiệu ứng bay trôi dạt chậm rãi
                double driftX = Math.sin(time * 0.8 + i) * 20.0;
                double driftY = Math.cos(time * 0.5 + i) * 20.0;
                double fx = bx + driftX;
                double fy = by + driftY;
                
                // Tần suất nhấp nháy phát sáng
                double glow = 0.4 + 0.4 * Math.sin(time * 3.0 + i);
                double currentAlpha = alpha * glow;
                
                // Tâm sáng đom đóm
                gc.setFill(Color.rgb(220, 255, 100, currentAlpha));
                gc.fillOval(fx - 2, fy - 2, 4, 4);
                
                // Hào quang tỏa sáng mềm xung quanh đom đóm
                gc.setFill(Color.rgb(200, 255, 50, currentAlpha * 0.25));
                gc.fillOval(fx - 8, fy - 8, 16, 16);
            }
            gc.restore();
        }
    }

    private double getNightOverlayAlpha(World world) {
        double timeInCycle = world.getElapsedTimeSeconds() % DAY_NIGHT_CYCLE_SECONDS;
        if (timeInCycle < NIGHT_START_SECONDS - NIGHT_FADE_SECONDS) {
            return 0;
        }
        if (timeInCycle < NIGHT_START_SECONDS) {
            double progress = (timeInCycle - (NIGHT_START_SECONDS - NIGHT_FADE_SECONDS)) / NIGHT_FADE_SECONDS;
            return NIGHT_DARKNESS_ALPHA * progress;
        }
        if (timeInCycle > DAY_NIGHT_CYCLE_SECONDS - NIGHT_FADE_SECONDS) {
            double progress = (DAY_NIGHT_CYCLE_SECONDS - timeInCycle) / NIGHT_FADE_SECONDS;
            return NIGHT_DARKNESS_ALPHA * Math.max(0, progress);
        }
        return world.isNight() ? NIGHT_DARKNESS_ALPHA : 0;
    }

    private void drawGrassBasePattern(World world) {
        gc.setStroke(GRASS_PATTERN);
        gc.setLineWidth(1.0);
        for (int x = 18; x < world.getWidth(); x += 34) {
            for (int y = 20; y < world.getHeight(); y += 30) {
                // Vẽ bụi cỏ nhỏ làm nền
                gc.setStroke(GRASS_PATTERN);
                gc.strokeLine(x, y, x + 4, y - 6);
                gc.strokeLine(x + 4, y, x + 8, y - 5);
                
                // Điểm xuyết các bông hoa nhí lấp lánh (hoa vàng, hồng, trắng)
                if ((x * 7 + y * 13) % 11 == 0) {
                    gc.save();
                    Color flowerColor = Color.rgb(255, 220, 100, 0.45); // Hoa vàng mặc định
                    int cId = (x + y) % 3;
                    if (cId == 1) flowerColor = Color.rgb(255, 150, 180, 0.45); // Hoa hồng
                    else if (cId == 2) flowerColor = Color.rgb(240, 240, 255, 0.45); // Hoa trắng
                    
                    // Nhị hoa
                    gc.setFill(flowerColor);
                    gc.fillOval(x + 10, y + 2, 2.5, 2.5);
                    // Cánh hoa nhí xung quanh nhị
                    gc.setFill(Color.rgb(255, 255, 255, 0.35));
                    gc.fillOval(x + 8.5, y + 2, 1.5, 1.5);
                    gc.fillOval(x + 11.5, y + 2, 1.5, 1.5);
                    gc.fillOval(x + 10, y + 0.5, 1.5, 1.5);
                    gc.fillOval(x + 10, y + 3.5, 1.5, 1.5);
                    gc.restore();
                }
            }
        }
    }

    private void drawWindGusts(World world) {
        double time = world.getElapsedTimeSeconds();
        gc.save();
        gc.setStroke(Color.rgb(255, 255, 255, 0.08));
        gc.setLineWidth(1.5);
        for (int i = 0; i < 6; i++) {
            double speed = 120.0;
            double startY = (i * 250.0 + 100.0) % world.getHeight();
            // Vệt gió lướt ngang qua bản đồ rộng
            double startX = ((time * speed) + i * 450.0) % (world.getWidth() + 400.0) - 200.0;
            
            gc.beginPath();
            gc.moveTo(startX, startY);
            gc.quadraticCurveTo(startX + 40, startY + 5, startX + 90, startY + 2);
            gc.stroke();
        }
        gc.restore();
    }

    private void drawTerrainZone(TerrainZone zone) {
        if (zone == null || zone.getShape() == null) return;

        if (zone.getTerrainType() == TerrainType.FOREST) {
            drawPolygon(zone.getShape(), FOREST_COLOR, FOREST_STROKE, 2.5);
        } else if (zone.getTerrainType() == TerrainType.WATER) {
            drawPolygon(zone.getShape(), WATER_ZONE_COLOR, WATER_ZONE_STROKE, 2);
        } else {
            // Xử lý cho các loại địa hình khác nếu có
        }
    }

    private void drawForestCanopyPoints(World world) {
        gc.setFill(FOREST_DEEP_COLOR);
        int index = 0;
        double time = world.getElapsedTimeSeconds();
        for (Vector2 pos : world.getTreePositions()) {
            double canopy = 12.0 + (index % 5) * 2.4;
            gc.fillOval(pos.getX() - canopy * 0.5, pos.getY() - canopy * 0.42, canopy, canopy * 0.84);
            
            // Tia nắng vàng lấp lánh (Sunbeams) len lỏi trong rừng rậm
            if (index % 3 == 0) {
                double beamX = pos.getX() + Math.sin(time * 0.5 + index) * 15.0;
                double beamY = pos.getY() + Math.cos(time * 0.4 + index) * 15.0;
                double glow = 0.35 + 0.25 * Math.sin(time * 1.2 + index);
                
                // Hào quang nắng
                gc.setFill(Color.rgb(255, 250, 180, glow * 0.25));
                gc.fillOval(beamX - 6, beamY - 6, 12, 12);
                
                // Tâm tia nắng sáng
                gc.setFill(Color.rgb(255, 255, 230, glow * 0.45));
                gc.fillOval(beamX - 2, beamY - 2, 4, 4);
            }
            index++;
        }
    }


    private void drawTerrainLabel(TerrainZone zone) {
        if (zone == null || zone.getTerrainType() == null) return;
        if (zone.getTerrainType() == TerrainType.FOREST) return;
        String label = zone.getTerrainType().name();
        Vector2 pos = zone.getPosition();
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 14));
        gc.setFill(Color.rgb(0, 0, 0, 0.35));
        gc.fillRoundRect(pos.getX() - 38, pos.getY() - 14, 76, 22, 8, 8);
        gc.setFill(Color.rgb(255, 255, 255, 0.82));
        gc.fillText(label, pos.getX() - 30, pos.getY() + 2);
    }

    private void drawDebugHud(World world, Camera camera) {
        gc.setFill(Color.rgb(0, 0, 0, 0.75));
        gc.fillRoundRect(10, 10, 360, 98, 10, 10);

        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 13));
        gc.setFill(Color.rgb(220, 220, 220));
        gc.fillText(String.format("Entities: Animals [%d] | Plants [%d] | Rocks [%d]",
            world.getAnimals().size(), world.getPlants().size(), world.getRocks().size()), 20, 30);
        gc.fillText(String.format("          Corpses [%d] | Zoom %.2fx",
            world.getCorpses().size(), camera.getZoom()), 20, 50);
        gc.fillText(String.format("World Time: %02d:%02d",
            (int) (world.getElapsedTimeSeconds() / 60),
            (int) (world.getElapsedTimeSeconds() % 60)), 20, 70);

        gc.setFill(Color.rgb(255, 215, 0));
        gc.fillText("Controls: [D] Debug | [R] Reset/Menu | Click entity = Inspect", 20, 90);
    }

    public int getSelectedPanelHeight() {
        return selectedEntity instanceof Animal ? 282 : 180;
    }

    private void drawSelectedEntityHud() {
        if (selectedEntity == null) return;
        if (selectedEntity instanceof Animal && !((Animal) selectedEntity).isAlive()) return;
        if (selectedEntity instanceof Plant && !((Plant) selectedEntity).isAlive()) return;
        if (selectedEntity instanceof DeadAnimal && !((DeadAnimal) selectedEntity).isAlive()) return;

        Animal selectedAnimal = selectedEntity instanceof Animal ? (Animal) selectedEntity : null;
        double panelW = 300;
        double panelH = getSelectedPanelHeight();
        double x = canvas.getWidth() - panelW - 16;
        double y = 16;
        if (x < 380) x = Math.max(16, canvas.getWidth() - panelW - 16);

        gc.setFill(Color.rgb(0, 0, 0, 0.78));
        gc.fillRoundRect(x, y, panelW, panelH, 12, 12);
        gc.setStroke(Color.GOLD);
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(x, y, panelW, panelH, 12, 12);

        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 15));
        gc.setFill(Color.WHITE);
        gc.fillText("Selected: " + getSelectedName(), x + 14, y + 24);
        gc.setFont(Font.font("Consolas", 12));
        gc.fillText("Id: " + getSelectedId(), x + 14, y + 44);

        if (selectedAnimal != null) {
            gc.fillText("State: " + selectedAnimal.getState(), x + 14, y + 64);
            drawBar("HP", selectedAnimal.getHealth(), selectedAnimal.getMaxHealth(), x + 14, y + 84, panelW - 28);
            drawBar("Hunger", selectedAnimal.getHunger(), selectedAnimal.getMaxHunger(), x + 14, y + 110, panelW - 28);
            drawBar("Thirst", selectedAnimal.getThirst(), selectedAnimal.getMaxThirst(), x + 14, y + 136, panelW - 28);
            drawBar("Energy", selectedAnimal.getEnergy(), selectedAnimal.getMaxEnergy(), x + 14, y + 162, panelW - 28);
            drawBar("Strength", selectedAnimal.getCombatStrength(), selectedAnimal.getStrength(), x + 14, y + 188, panelW - 28);
        } else if (selectedEntity instanceof Plant) {
            Plant plant = (Plant) selectedEntity;
            drawBar("HP", plant.getHealth(), plant.getMaxHealth(), x + 14, y + 66, panelW - 28);
            drawBar("Growth", plant.getGrowth(), plant.getMaxGrowth(), x + 14, y + 92, panelW - 28);
        } else if (selectedEntity instanceof Rock) {
            Rock rock = (Rock) selectedEntity;
            gc.fillText(String.format("Size: %.0f", rock.getSize()), x + 14, y + 68);
            gc.fillText("Blocks movement: " + rock.blocksMovement(), x + 14, y + 88);
        } else if (selectedEntity instanceof Bush) {
            Bush bush = (Bush) selectedEntity;
            gc.fillText(String.format("Size: %.0f", bush.getSize()), x + 14, y + 68);
            gc.fillText("Blocks movement: true", x + 14, y + 88);
        } else if (selectedEntity instanceof DeadAnimal) {
            DeadAnimal corpse = (DeadAnimal) selectedEntity;
            gc.fillText(String.format("Size: %.0f", corpse.getSize()), x + 14, y + 68);
            gc.fillText("Type: Corpse", x + 14, y + 88);
        }

        drawDeleteButton(x + 14, y + panelH - 42, panelW - 28, 28);
    }

    private String getSelectedName() {
        if (selectedEntity instanceof Entity) return ((Entity) selectedEntity).getName();
        if (selectedEntity instanceof Rock) return "Rock";
        if (selectedEntity instanceof Bush) return "Bush";
        if (selectedEntity instanceof DeadAnimal) return "Corpse";
        return selectedEntity.getClass().getSimpleName();
    }

    private String getSelectedId() {
        if (selectedEntity instanceof Entity) return ((Entity) selectedEntity).getId();
        if (selectedEntity instanceof Rock) return ((Rock) selectedEntity).getId();
        if (selectedEntity instanceof Bush) return ((Bush) selectedEntity).getId();
        if (selectedEntity instanceof DeadAnimal) return ((DeadAnimal) selectedEntity).getId();
        return "unknown";
    }

    private void drawDeleteButton(double x, double y, double width, double height) {
        gc.setFill(Color.rgb(154, 34, 34));
        gc.fillRoundRect(x, y, width, height, 8, 8);
        gc.setStroke(Color.rgb(245, 150, 132));
        gc.setLineWidth(1.2);
        gc.strokeRoundRect(x, y, width, height, 8, 8);
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 12));
        gc.setFill(Color.WHITE);
        gc.fillText("Delete Entity", x + 88, y + 18);
    }

    private void drawBar(String label, double value, double max, double x, double y, double width) {
        double labelWidth = 62;
        double barX = x + labelWidth;
        double barW = width - labelWidth;
        double ratio = max <= 0 ? 0 : Math.max(0, Math.min(1, value / max));

        gc.setFont(Font.font("Consolas", 12));
        gc.setFill(Color.WHITE);
        gc.fillText(label, x, y + 12);
        gc.setFill(Color.rgb(55, 55, 55));
        gc.fillRoundRect(barX, y, barW, 14, 6, 6);
        gc.setFill(Color.rgb(230, 230, 230));
        gc.fillRoundRect(barX, y, barW * ratio, 14, 6, 6);
        gc.setFill(Color.WHITE);
        gc.fillText(String.format("%.0f/%.0f", value, max), barX + 6, y + 12);
    }

    private void drawPolygon(PolygonShape shape, Color fillColor, Color strokeColor, double lineWidth) {
        List<Vector2> points = shape.getPoints();
        if (points.isEmpty()) return;

        gc.beginPath();
        gc.moveTo(points.get(0).getX(), points.get(0).getY());
        for (int i = 1; i < points.size(); i++) {
            gc.lineTo(points.get(i).getX(), points.get(i).getY());
        }
        gc.closePath();

        if (fillColor != null) { gc.setFill(fillColor); gc.fill(); }
        if (strokeColor != null) { gc.setStroke(strokeColor); gc.setLineWidth(lineWidth); gc.stroke(); }
    }

    private void drawStylizedAnimal(GraphicsContext gc, Animal animal, double radius, Color color, boolean isSelected) {
        double r = radius * 0.5; // bán kính
        
        // Vẽ viền ngoài phát sáng nếu được chọn
        if (isSelected) {
            gc.setStroke(Color.GOLD);
            gc.setLineWidth(4.0);
        } else {
            gc.setStroke(Color.BLACK);
            gc.setLineWidth(2.0);
        }
        
        // --- Vẽ các bộ phận đặc trưng trước/sau body ---
        
        if (animal instanceof Rabbit) {
            // Đuôi thỏ tròn bông
            gc.setFill(Color.WHITE);
            gc.fillOval(-r * 1.3, -r * 0.25, r * 0.5, r * 0.5);
            gc.strokeOval(-r * 1.3, -r * 0.25, r * 0.5, r * 0.5);

            // Thân thỏ hình bầu dục nhỏ nằm ngang
            gc.setFill(color);
            gc.fillOval(-r * 1.1, -r * 0.6, r * 1.6, r * 1.2);
            gc.strokeOval(-r * 1.1, -r * 0.6, r * 1.6, r * 1.2);

            // Đầu thỏ tròn nhỏ nhô ra trước
            gc.fillOval(r * 0.2, -r * 0.45, r * 0.9, r * 0.9);
            gc.strokeOval(r * 0.2, -r * 0.45, r * 0.9, r * 0.9);

            // Tai thỏ dài hướng về phía sau dọc thân
            // Lòng tai hồng
            gc.setFill(Color.rgb(240, 190, 200));
            gc.fillOval(-r * 0.3, -r * 0.75, r * 0.7, r * 0.3);
            gc.fillOval(-r * 0.3, r * 0.45, r * 0.7, r * 0.3);
            // Vỏ tai ngoài
            gc.setFill(color);
            gc.strokeOval(-r * 0.4, -r * 0.8, r * 0.8, r * 0.35);
            gc.strokeOval(-r * 0.4, r * 0.45, r * 0.8, r * 0.35);

            // Má hồng dễ thương
            gc.setFill(Color.rgb(255, 140, 150, 0.6));
            gc.fillOval(r * 0.4, -r * 0.35, r * 0.2, r * 0.16);
            gc.fillOval(r * 0.4, r * 0.19, r * 0.2, r * 0.16);
            
            // Mắt thỏ đỏ tròn
            gc.setFill(Color.rgb(220, 60, 90));
            gc.fillOval(r * 0.65, -r * 0.32, r * 0.22, r * 0.22);
            gc.fillOval(r * 0.65, r * 0.1, r * 0.22, r * 0.22);

            // Điểm sáng mắt
            gc.setFill(Color.WHITE);
            gc.fillOval(r * 0.78, -r * 0.28, r * 0.07, r * 0.07);
            gc.fillOval(r * 0.78, r * 0.14, r * 0.07, r * 0.07);

            // Ria thỏ
            gc.setStroke(Color.rgb(80, 80, 80));
            gc.setLineWidth(1.0);
            gc.strokeLine(r * 0.75, -r * 0.1, r * 1.1, -r * 0.22);
            gc.strokeLine(r * 0.75, -r * 0.05, r * 1.15, -r * 0.05);
            gc.strokeLine(r * 0.75, r * 0.05, r * 1.15, r * 0.05);
            gc.strokeLine(r * 0.75, r * 0.1, r * 1.1, r * 0.22);

            // Chân thỏ co lại phía dưới thân
            gc.setFill(Color.WHITE);
            gc.fillOval(r * 0.1, -r * 0.65, r * 0.35, r * 0.35);
            gc.strokeOval(r * 0.1, -r * 0.65, r * 0.35, r * 0.35);
            gc.fillOval(r * 0.1, r * 0.3, r * 0.35, r * 0.35);
            gc.strokeOval(r * 0.1, r * 0.3, r * 0.35, r * 0.35);
            
        } else if (animal instanceof Wolf) {
            // Đuôi sói dài, xù phía sau chuyển động vẫy sinh động
            gc.save();
            gc.translate(-r * 1.3, 0);
            double tailAngle = Math.sin(System.currentTimeMillis() * 0.005) * 0.22;
            gc.rotate(Math.toDegrees(tailAngle));
            
            // Lông đuôi xù xám chính
            gc.setFill(Color.rgb(100, 100, 100));
            gc.fillOval(-r * 1.0, -r * 0.25, r * 1.1, r * 0.5);
            gc.strokeOval(-r * 1.0, -r * 0.25, r * 1.1, r * 0.5);
            
            // Vệt đuôi sẫm màu
            gc.setFill(Color.rgb(65, 65, 65));
            gc.fillOval(-r * 0.8, -r * 0.18, r * 0.8, r * 0.36);
            
            // Chóp đuôi lông xù trắng xám
            gc.setFill(Color.rgb(230, 230, 230));
            gc.fillOval(-r * 1.15, -r * 0.15, r * 0.35, r * 0.3);
            gc.strokeOval(-r * 1.15, -r * 0.15, r * 0.35, r * 0.3);
            gc.restore();
            
            // Bốn chân thon gọn của sói sẵn sàng chạy nhảy (Vẽ trước thân để tạo chiều sâu)
            gc.setFill(color);
            gc.fillOval(-r * 0.8, -r * 0.65, r * 0.45, r * 0.32);
            gc.strokeOval(-r * 0.8, -r * 0.65, r * 0.45, r * 0.32);
            gc.fillOval(r * 0.1, -r * 0.65, r * 0.45, r * 0.32);
            gc.strokeOval(r * 0.1, -r * 0.65, r * 0.45, r * 0.32);
            gc.fillOval(-r * 0.8, r * 0.33, r * 0.45, r * 0.32);
            gc.strokeOval(-r * 0.8, r * 0.33, r * 0.45, r * 0.32);
            gc.fillOval(r * 0.1, r * 0.33, r * 0.45, r * 0.32);
            gc.strokeOval(r * 0.1, r * 0.33, r * 0.45, r * 0.32);
            
            // Đệm móng chân trắng nhạt
            gc.setFill(Color.rgb(235, 235, 235));
            gc.fillOval(-r * 0.55, -r * 0.62, r * 0.18, r * 0.15);
            gc.fillOval(r * 0.35, -r * 0.62, r * 0.18, r * 0.15);
            gc.fillOval(-r * 0.55, r * 0.47, r * 0.18, r * 0.15);
            gc.fillOval(r * 0.35, r * 0.47, r * 0.18, r * 0.15);
            
            // Thân sói thon dài khỏe khoắn (Cải thiện dáng đứng)
            gc.setFill(color);
            gc.fillOval(-r * 1.4, -r * 0.5, r * 2.0, r * 1.0);
            gc.strokeOval(-r * 1.4, -r * 0.5, r * 2.0, r * 1.0);

            // Vùng lông yên ngựa sẫm màu trên lưng (Back saddle fur)
            gc.setFill(Color.rgb(65, 65, 65));
            gc.fillOval(-r * 1.2, -r * 0.46, r * 1.5, r * 0.5);

            // Phần lông bụng trắng xù đặc trưng của loài sói
            gc.setFill(Color.rgb(240, 240, 240));
            gc.fillOval(-r * 0.8, -r * 0.35, r * 1.2, r * 0.7);
            
            // Đầu sói thon nhô về phía trước
            gc.setFill(color);
            gc.fillOval(r * 0.2, -r * 0.4, r * 0.9, r * 0.8);
            gc.strokeOval(r * 0.2, -r * 0.4, r * 0.9, r * 0.8);

            // Má lông xù hoang dã vểnh sang hai bên má (pointy wild cheeks)
            gc.setFill(color);
            double[] cheekX1 = { r * 0.25, r * 0.02, r * 0.5 };
            double[] cheekY1 = { -r * 0.3, -r * 0.65, -r * 0.2 };
            double[] cheekX2 = { r * 0.25, r * 0.02, r * 0.5 };
            double[] cheekY2 = { r * 0.3, r * 0.65, r * 0.2 };
            gc.fillPolygon(cheekX1, cheekY1, 3);
            gc.strokePolygon(cheekX1, cheekY1, 3);
            gc.fillPolygon(cheekX2, cheekY2, 3);
            gc.strokePolygon(cheekX2, cheekY2, 3);

            // Mõm sói nhọn nhô dài hẳn ra trước
            gc.setFill(Color.rgb(120, 120, 120));
            gc.fillOval(r * 0.75, -r * 0.2, r * 0.6, r * 0.4);
            gc.strokeOval(r * 0.75, -r * 0.2, r * 0.6, r * 0.4);

            // Mũi đen nhỏ ở đầu mõm
            gc.setFill(Color.BLACK);
            gc.fillOval(r * 1.2, -r * 0.1, r * 0.18, r * 0.2);
            
            // Tai sói hình tam giác dựng cao và hướng lên/ngoài
            gc.setFill(Color.rgb(80, 80, 80));
            double[] tx = { r * 0.1, r * 0.4, r * 0.1 };
            double[] ty1 = { -r * 0.3, -r * 0.8, -r * 0.6 };
            double[] ty2 = { r * 0.3, r * 0.8, r * 0.6 };
            gc.fillPolygon(tx, ty1, 3);
            gc.strokePolygon(tx, ty1, 3);
            gc.fillPolygon(tx, ty2, 3);
            gc.strokePolygon(tx, ty2, 3);

            // Lòng tai hồng nhẹ bên trong tai tam giác
            gc.setFill(Color.rgb(240, 180, 190));
            double[] innerTx = { r * 0.15, r * 0.33, r * 0.15 };
            double[] innerTy1 = { -r * 0.38, -r * 0.72, -r * 0.58 };
            double[] innerTy2 = { r * 0.38, r * 0.72, r * 0.58 };
            gc.fillPolygon(innerTx, innerTy1, 3);
            gc.fillPolygon(innerTx, innerTy2, 3);

            // Mắt sói màu vàng xếch ngược hoang dã
            gc.setFill(Color.YELLOW);
            gc.fillOval(r * 0.42, -r * 0.32, r * 0.22, r * 0.18);
            gc.fillOval(r * 0.42, r * 0.14, r * 0.22, r * 0.18);

            // Đồng tử đen dẹt ngầu
            gc.setFill(Color.BLACK);
            gc.fillOval(r * 0.48, -r * 0.27, r * 0.1, r * 0.08);
            gc.fillOval(r * 0.48, r * 0.19, r * 0.1, r * 0.08);

            // Vệt lông chữ V oai vệ trên sống mũi sói
            gc.setStroke(Color.rgb(230, 230, 230));
            gc.setLineWidth(1.8);
            gc.strokeLine(r * 0.45, -r * 0.12, r * 0.75, -r * 0.05);
            gc.strokeLine(r * 0.45, r * 0.12, r * 0.75, r * 0.05);

            // Má hồng nhẹ
            gc.setFill(Color.rgb(255, 140, 150, 0.4));
            gc.fillOval(r * 0.3, -r * 0.4, r * 0.15, r * 0.12);
            gc.fillOval(r * 0.3, r * 0.28, r * 0.15, r * 0.12);
            
        } else if (animal instanceof Tiger) {
            // Đuôi hổ dày, dài, sọc cam-đen
            gc.setFill(color);
            gc.fillOval(-r * 2.3, -r * 0.2, r * 1.1, r * 0.4);
            gc.strokeOval(-r * 2.3, -r * 0.2, r * 1.1, r * 0.4);
            
            // Thân hổ vạm vỡ, to lớn, dạng bo chữ nhật (Tạo cảm giác chắc nịch của mãnh thú)
            gc.setFill(color);
            gc.fillRoundRect(-r * 1.5, -r * 0.75, r * 2.3, r * 1.5, r * 0.4, r * 0.4);
            gc.strokeRoundRect(-r * 1.5, -r * 0.75, r * 2.3, r * 1.5, r * 0.4, r * 0.4);
            
            // Sọc đen đặc trưng trên thân hổ to khỏe
            gc.setStroke(Color.BLACK);
            gc.setLineWidth(2.5);
            gc.strokeLine(-r * 1.1, -r * 0.65, -r * 1.1, -r * 0.15);
            gc.strokeLine(-r * 0.7, -r * 0.65, -r * 0.7, -r * 0.15);
            gc.strokeLine(-r * 0.3, -r * 0.65, -r * 0.3, -r * 0.15);
            gc.strokeLine(r * 0.1, -r * 0.65, r * 0.1, -r * 0.15);

            gc.strokeLine(-r * 1.1, r * 0.65, -r * 1.1, r * 0.15);
            gc.strokeLine(-r * 0.7, r * 0.65, -r * 0.7, r * 0.15);
            gc.strokeLine(-r * 0.3, r * 0.65, -r * 0.3, r * 0.15);
            gc.strokeLine(r * 0.1, r * 0.65, r * 0.1, r * 0.15);

            // Đầu hổ tròn lớn vươn ra trước thân
            gc.setFill(color);
            gc.fillOval(r * 0.3, -r * 0.65, r * 1.3, r * 1.3);
            gc.strokeOval(r * 0.3, -r * 0.65, r * 1.3, r * 1.3);

            // Má trắng xù hai bên bờ má hổ
            gc.setFill(Color.WHITE);
            gc.fillOval(r * 0.35, -r * 0.8, r * 0.5, r * 0.4);
            gc.strokeOval(r * 0.35, -r * 0.8, r * 0.5, r * 0.4);
            gc.fillOval(r * 0.35, r * 0.4, r * 0.5, r * 0.4);
            gc.strokeOval(r * 0.35, r * 0.4, r * 0.5, r * 0.4);
            
            // Tai hổ tròn màu sẫm
            gc.setFill(Color.rgb(40, 40, 40));
            gc.fillOval(r * 0.15, -r * 0.92, r * 0.4, r * 0.4);
            gc.fillOval(r * 0.15, r * 0.52, r * 0.4, r * 0.4);
            gc.strokeOval(r * 0.15, -r * 0.92, r * 0.4, r * 0.4);
            gc.strokeOval(r * 0.15, r * 0.52, r * 0.4, r * 0.4);

            // Lòng tai hổ tròn màu trắng sữa
            gc.setFill(Color.WHITE);
            gc.fillOval(r * 0.25, -r * 0.82, r * 0.2, r * 0.2);
            gc.fillOval(r * 0.25, r * 0.62, r * 0.2, r * 0.2);
            
            // Mắt hổ vàng to tròn ngơ ngác đáng yêu
            gc.setFill(Color.YELLOW);
            gc.fillOval(r * 0.68, -r * 0.35, r * 0.25, r * 0.25);
            gc.fillOval(r * 0.68, r * 0.1, r * 0.25, r * 0.25);

            // Đồng tử đen lay láy
            gc.setFill(Color.BLACK);
            gc.fillOval(r * 0.74, -r * 0.28, r * 0.13, r * 0.13);
            gc.fillOval(r * 0.74, r * 0.15, r * 0.13, r * 0.13);

            // Điểm sáng mắt hổ
            gc.setFill(Color.WHITE);
            gc.fillOval(r * 0.82, -r * 0.31, r * 0.05, r * 0.05);
            gc.fillOval(r * 0.82, r * 0.12, r * 0.05, r * 0.05);

            // Chữ "王" (Vương) trên trán hổ oai phong
            gc.setStroke(Color.BLACK);
            gc.setLineWidth(1.8);
            gc.strokeLine(r * 0.65, 0, r * 1.05, 0); // Trục dọc
            gc.strokeLine(r * 0.67, -r * 0.2, r * 0.67, r * 0.2); // Vạch ngang 1
            gc.strokeLine(r * 0.85, -r * 0.13, r * 0.85, r * 0.13); // Vạch ngang 2
            gc.strokeLine(r * 1.03, -r * 0.24, r * 1.03, r * 0.24); // Vạch ngang 3

            // Má hồng nhỏ trên má trắng
            gc.setFill(Color.rgb(255, 140, 150, 0.65));
            gc.fillOval(r * 0.45, -r * 0.6, r * 0.18, r * 0.14);
            gc.fillOval(r * 0.45, r * 0.46, r * 0.18, r * 0.14);
            
        } else if (animal instanceof Elephant) {
            // Thân voi khổng lồ (Kích thước đồ sộ lấn át tất cả động vật khác)
            gc.setFill(color);
            gc.fillOval(-r * 1.5, -r * 1.4, r * 2.6, r * 2.8);
            gc.strokeOval(-r * 1.5, -r * 1.4, r * 2.6, r * 2.8);

            // Đầu voi lớn hình bầu dung nhô phía trước
            gc.fillOval(r * 0.4, -r * 0.8, r * 1.6, r * 1.6);
            gc.strokeOval(r * 0.4, -r * 0.8, r * 1.6, r * 1.6);

            // Đuôi voi nhỏ có lông đuôi
            gc.setStroke(color);
            gc.setLineWidth(2.5);
            gc.strokeLine(-r * 1.5, 0, -r * 2.0, r * 0.2);
            gc.setFill(Color.rgb(60, 60, 60));
            gc.fillOval(-r * 2.1, r * 0.15, r * 0.22, r * 0.22);

            // Tai voi khổng lồ xòe to hai bên thân (Đặc trưng dễ nhận biết nhất từ trên cao)
            gc.setFill(Color.rgb(120, 115, 90));
            gc.fillOval(-r * 0.2, -r * 1.9, r * 1.1, r * 1.2);
            gc.fillOval(-r * 0.2, r * 0.7, r * 1.1, r * 1.2);
            gc.strokeOval(-r * 0.2, -r * 1.9, r * 1.1, r * 1.2);
            gc.strokeOval(-r * 0.2, r * 0.7, r * 1.1, r * 1.2);

            // Lòng tai hồng phấn to của voi
            gc.setFill(Color.rgb(245, 195, 205));
            gc.fillOval(-r * 0.05, -r * 1.75, r * 0.8, r * 0.9);
            gc.fillOval(-r * 0.05, r * 0.85, r * 0.8, r * 0.9);
            
            // Ngà voi trắng cong nhọn dài hẳn ra trước
            gc.setFill(Color.WHITE);
            gc.fillOval(r * 1.4, -r * 0.45, r * 0.6, r * 0.18);
            gc.fillOval(r * 1.4, r * 0.27, r * 0.6, r * 0.18);
            
            // Vòi voi dài uốn cong mềm mại
            gc.setStroke(color);
            gc.setLineWidth(r * 0.35);
            gc.beginPath();
            gc.moveTo(r * 1.8, 0);
            gc.quadraticCurveTo(r * 2.6, -r * 0.4, r * 2.8, r * 0.4);
            gc.stroke();
            
            // Má hồng voi siêu ngộ nghĩnh
            gc.setFill(Color.rgb(255, 140, 160, 0.65));
            gc.fillOval(r * 0.6, -r * 0.38, r * 0.2, r * 0.16);
            gc.fillOval(r * 0.6, r * 0.22, r * 0.2, r * 0.16);

            // Mắt voi tròn to đen
            gc.setFill(Color.BLACK);
            gc.fillOval(r * 0.75, -r * 0.35, r * 0.18, r * 0.18);
            gc.fillOval(r * 0.75, r * 0.17, r * 0.18, r * 0.18);
            
            // Điểm sáng mắt voi
            gc.setFill(Color.WHITE);
            gc.fillOval(r * 0.83, -r * 0.31, r * 0.06, r * 0.06);
            gc.fillOval(r * 0.83, r * 0.21, r * 0.06, r * 0.06);

            // Móng chân voi tròn trắng ở rìa thân
            gc.setFill(Color.rgb(240, 240, 240));
            gc.fillOval(r * 0.25, -r * 0.85, r * 0.25, r * 0.2);
            gc.strokeOval(r * 0.25, -r * 0.85, r * 0.25, r * 0.2);
            gc.fillOval(r * 0.35, -r * 0.1, r * 0.25, r * 0.2);
            gc.strokeOval(r * 0.35, -r * 0.1, r * 0.25, r * 0.2);
            gc.fillOval(r * 0.25, r * 0.65, r * 0.25, r * 0.2);
            gc.strokeOval(r * 0.25, r * 0.65, r * 0.25, r * 0.2);
            
        } else if (animal instanceof Deer) {
            // Thân hươu thon thả, thanh mảnh (Silhouette dài thuôn)
            gc.setFill(color);
            gc.fillOval(-r * 1.4, -r * 0.5, r * 2.1, r * 1.0);
            gc.strokeOval(-r * 1.4, -r * 0.5, r * 2.1, r * 1.0);

            // Đốm hươu sao trắng tròn (Bambi spots) trên thân thon
            gc.setFill(Color.WHITE);
            gc.fillOval(-r * 0.8, -r * 0.25, r * 0.18, r * 0.18);
            gc.fillOval(-r * 0.4, -r * 0.3, r * 0.15, r * 0.15);
            gc.fillOval(-r * 0.6, r * 0.1, r * 0.18, r * 0.18);
            gc.fillOval(-r * 0.2, r * 0.15, r * 0.15, r * 0.15);

            // Đuôi hươu nhỏ có vệt lông trắng
            gc.setFill(Color.WHITE);
            gc.fillOval(-r * 1.5, -r * 0.15, r * 0.4, r * 0.4);
            gc.strokeOval(-r * 1.5, -r * 0.15, r * 0.4, r * 0.4);

            // Đầu hươu nhỏ nhắn nhô lên phía trước
            gc.setFill(color);
            gc.fillOval(r * 0.3, -r * 0.4, r * 0.9, r * 0.8);
            gc.strokeOval(r * 0.3, -r * 0.4, r * 0.9, r * 0.8);

            // Tai hươu lá cây vểnh sang hai bên
            gc.setFill(color);
            gc.fillOval(r * 0.1, -r * 0.9, r * 0.35, r * 0.7);
            gc.fillOval(r * 0.1, r * 0.2, r * 0.35, r * 0.7);
            gc.strokeOval(r * 0.1, -r * 0.9, r * 0.35, r * 0.7);
            gc.strokeOval(r * 0.1, r * 0.2, r * 0.35, r * 0.7);

            // Lòng tai hồng phấn
            gc.setFill(Color.rgb(245, 185, 195));
            gc.fillOval(r * 0.18, -r * 0.8, r * 0.2, r * 0.5);
            gc.fillOval(r * 0.18, r * 0.3, r * 0.2, r * 0.5);
            
            // Bộ sừng nai phân nhánh phức tạp đặc trưng
            if (radius > 16) {
                gc.setStroke(Color.rgb(90, 60, 40));
                gc.setLineWidth(2.0);
                // Sừng trái phân nhánh
                gc.strokeLine(r * 0.5, -r * 0.25, r * 0.7, -r * 0.95);
                gc.strokeLine(r * 0.6, -r * 0.6, r * 0.85, -r * 0.7);
                // Sừng phải phân nhánh
                gc.strokeLine(r * 0.5, r * 0.25, r * 0.7, r * 0.95);
                gc.strokeLine(r * 0.6, r * 0.6, r * 0.85, r * 0.7);
            }

            // Má hồng dễ thương
            gc.setFill(Color.rgb(255, 140, 150, 0.55));
            gc.fillOval(r * 0.4, -r * 0.32, r * 0.2, r * 0.16);
            gc.fillOval(r * 0.4, r * 0.16, r * 0.2, r * 0.16);
            
            // Mắt nai đen to tròn lay láy
            gc.setFill(Color.BLACK);
            gc.fillOval(r * 0.55, -r * 0.3, r * 0.2, r * 0.2);
            gc.fillOval(r * 0.55, r * 0.1, r * 0.2, r * 0.2);

            // Điểm sáng lấp lánh mắt hươu
            gc.setFill(Color.WHITE);
            gc.fillOval(r * 0.63, -r * 0.25, r * 0.07, r * 0.07);
            gc.fillOval(r * 0.63, r * 0.15, r * 0.07, r * 0.07);
            
        } else if (animal instanceof Hunter) {
            // Thân người (Phần vai rộng vạm vỡ bên dưới mũ)
            gc.setFill(color);
            gc.fillOval(-r * 1.0, -r * 0.85, r * 1.6, r * 1.7);
            gc.strokeOval(-r * 1.0, -r * 0.85, r * 1.6, r * 1.7);

            // Ba lô đi phượt màu nâu sau lưng
            gc.setFill(Color.rgb(110, 75, 40));
            gc.fillRect(-r * 1.35, -r * 0.4, r * 0.45, r * 0.8);
            gc.strokeRect(-r * 1.35, -r * 0.4, r * 0.45, r * 0.8);
            
            // Đầu người nhô lên ở trung tâm/trước
            gc.setFill(Color.rgb(235, 180, 140));
            gc.fillOval(r * 0.1, -r * 0.45, r * 0.9, r * 0.9);
            gc.strokeOval(r * 0.1, -r * 0.45, r * 0.9, r * 0.9);
            
            // Mũ cao bồi rộng vành bao phủ cả đầu (Nhìn từ trên xuống rất rõ)
            gc.setFill(Color.rgb(100, 75, 45));
            gc.fillOval(-r * 0.1, -r * 0.65, r * 1.2, r * 1.3);
            gc.strokeOval(-r * 0.1, -r * 0.65, r * 1.2, r * 1.3);

            // Lông mũ màu đỏ cắm nổi bật
            gc.setFill(Color.rgb(220, 40, 40));
            gc.fillOval(-r * 0.05, -r * 0.95, r * 0.2, r * 0.5);
            gc.strokeOval(-r * 0.05, -r * 0.95, r * 0.2, r * 0.5);
            
            // Súng trường dài nhô hẳn ra phía trước (Thiết bị định danh Thợ săn)
            gc.setFill(Color.rgb(50, 50, 50));
            gc.fillRect(r * 0.6, r * 0.25, r * 1.5, r * 0.18);
            gc.setStroke(Color.BLACK);
            gc.setLineWidth(1.0);
            gc.strokeRect(r * 0.6, r * 0.25, r * 1.5, r * 0.18);
            
            // Mắt
            gc.setFill(Color.BLACK);
            gc.fillOval(r * 0.45, -r * 0.2, r * 0.15, r * 0.15);
            gc.fillOval(r * 0.45, r * 0.05, r * 0.15, r * 0.15);

            // Bộ râu quai nón dễ thương dưới vành mũ
            gc.setFill(Color.rgb(80, 50, 30));
            gc.fillOval(r * 0.62, -r * 0.15, r * 0.25, r * 0.3);
            
        } else if (animal instanceof Fish) {
            // Đuôi cá tam giác vươn dài và uốn lượn
            double time = System.currentTimeMillis() / 1000.0;
            double tailWobble = Math.sin(time * 15.0) * r * 0.35;
            
            gc.setFill(color);
            double[] tx = { -r * 0.9, -r * 2.0, -r * 2.0 };
            double[] ty = { 0, -r * 0.65 + tailWobble, r * 0.65 + tailWobble };
            gc.fillPolygon(tx, ty, 3);
            gc.strokePolygon(tx, ty, 3);
            
            // Vây bên hông hoạt ảnh đập cánh vây nhẹ (Flapping side fins)
            double finWobble = Math.cos(time * 15.0) * 0.15;
            gc.save();
            gc.translate(-r * 0.2, -r * 0.6);
            gc.rotate(finWobble * 30.0);
            gc.fillOval(0, 0, r * 0.45, r * 0.3);
            gc.strokeOval(0, 0, r * 0.45, r * 0.3);
            gc.restore();

            gc.save();
            gc.translate(-r * 0.2, r * 0.3);
            gc.rotate(-finWobble * 30.0);
            gc.fillOval(0, 0, r * 0.45, r * 0.3);
            gc.strokeOval(0, 0, r * 0.45, r * 0.3);
            gc.restore();
            
            // Thân cá thuôn dài hình thoi/giọt nước cực kỳ mềm mại
            gc.setFill(color);
            gc.fillOval(-r * 1.0, -r * 0.55, r * 1.9, r * 1.1);
            gc.strokeOval(-r * 1.0, -r * 0.55, r * 1.9, r * 1.1);

            // Vảy cá xếp lớp chìm mờ
            gc.setStroke(Color.rgb(255, 255, 255, 0.45));
            gc.setLineWidth(1.0);
            gc.strokeArc(-r * 0.4, -r * 0.25, r * 0.3, r * 0.5, 90, 180, javafx.scene.shape.ArcType.OPEN);
            gc.strokeArc(-r * 0.1, -r * 0.25, r * 0.3, r * 0.5, 90, 180, javafx.scene.shape.ArcType.OPEN);
            gc.strokeArc(r * 0.2, -r * 0.25, r * 0.3, r * 0.5, 90, 180, javafx.scene.shape.ArcType.OPEN);

            // Má hồng nhỏ cho cá
            gc.setFill(Color.rgb(255, 120, 150, 0.6));
            gc.fillOval(r * 0.2, -r * 0.32, r * 0.18, r * 0.14);
            gc.fillOval(r * 0.2, r * 0.18, r * 0.18, r * 0.14);
            
            // Mắt cá
            gc.setFill(Color.WHITE);
            gc.fillOval(r * 0.45, -r * 0.32, r * 0.25, r * 0.25);
            gc.fillOval(r * 0.45, r * 0.07, r * 0.25, r * 0.25);
            gc.setFill(Color.BLACK);
            gc.fillOval(r * 0.52, -r * 0.25, r * 0.14, r * 0.14);
            gc.fillOval(r * 0.52, r * 0.14, r * 0.14, r * 0.14);

            // Điểm sáng mắt cá
            gc.setFill(Color.WHITE);
            gc.fillOval(r * 0.6, -r * 0.22, r * 0.05, r * 0.05);
            gc.fillOval(r * 0.6, r * 0.17, r * 0.05, r * 0.05);

            // Miệng cá tròn hé mở ngộ nghĩnh
            gc.setFill(Color.rgb(255, 100, 120));
            gc.fillOval(r * 0.88, -r * 0.1, r * 0.15, r * 0.2);
            gc.strokeOval(r * 0.88, -r * 0.1, r * 0.15, r * 0.2);
            
        } else {
            // Fallback
            gc.setFill(color);
            gc.fillOval(-r, -r, radius, radius);
            gc.strokeOval(-r, -r, radius, radius);
        }
    }

    private void drawAnimalSprite(GraphicsContext gc, Animal animal, double radius, javafx.scene.image.Image sheet, boolean isSelected, World world) {
        double w = sheet.getWidth();
        double h = sheet.getHeight();
        
        int cols = (animal instanceof Wolf) ? 3 : 4;
        int rows = 4;
        
        double cellW = w / cols;
        double cellH = h / rows;
        
        boolean isRunning = false;
        boolean isEating = false;
        boolean isDrinking = false;
        boolean isSleeping = false;
        boolean isAttacking = false;
        if (animal.getCurrentState() != null) {
            String stateName = animal.getCurrentState().getName();
            isRunning = "FLEEING".equals(stateName) || "CHASING".equals(stateName);
            isEating = "EATING".equals(stateName);
            isDrinking = "DRINKING".equals(stateName);
            isSleeping = "RESTING".equals(stateName) || "SLEEPING".equals(stateName);
            isAttacking = "ATTACKING".equals(stateName);
        }
        
        int row = 0;
        int frameCount = cols;
        
        if (animal instanceof Wolf) {
            if (isRunning) {
                row = 1;
            } else if (isEating || isDrinking) {
                row = 3;
            } else if (isSleeping) {
                row = 2;
            } else {
                row = 0;
            }
        } else if (animal instanceof Hunter) {
            if (isAttacking) {
                row = 2; // Shooting/muzzle flash
            } else if (isRunning) {
                row = 3; // Running
            } else if (isSleeping) {
                row = 3; // Crouching/resting
            } else if (animal.getVelocity() != null && animal.getVelocity().length() > 0.1) {
                row = 1; // Walking with rifle
            } else {
                row = 0; // Standing/aiming
            }
        } else {
            if (isRunning) {
                row = 0;
            } else if (isEating || isDrinking) {
                row = 2;
            } else if (isSleeping) {
                row = 3;
            } else {
                row = 1;
            }
        }
        
        double time = world != null ? world.getElapsedTimeSeconds() : (System.currentTimeMillis() / 1000.0);
        double velLength = animal.getVelocity() != null ? animal.getVelocity().length() : 0;
        double animSpeed = (isRunning || isAttacking) ? 12.0 : (velLength > 0.1 ? 6.0 : 3.0);
        
        int col = 0;
        if (isSleeping && !(animal instanceof Wolf)) {
            col = (int) (time * 2.0) % frameCount;
        } else if (velLength > 0.1 || isRunning || isAttacking || isEating || isDrinking) {
            col = (int) (time * animSpeed) % frameCount;
        } else {
            col = 0;
        }
        
        double insetX = cellW * 0.02; // 2% inset to avoid border outlines
        double insetY = cellH * 0.02;
        double sx = col * cellW + insetX;
        double sy = row * cellH + insetY;
        double sw = cellW - insetX * 2;
        double sh = cellH - insetY * 2;
        
        gc.save();
        if (isSelected) {
            gc.setStroke(Color.GOLD);
            gc.setLineWidth(3.0);
            gc.strokeOval(-radius * 1.1, -radius * 1.1, radius * 2.2, radius * 2.2);
        }
        gc.drawImage(sheet, sx, sy, sw, sh, -radius, -radius, radius * 2, radius * 2);
        gc.restore();
    }
}
