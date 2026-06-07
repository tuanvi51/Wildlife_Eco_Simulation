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

    private final Canvas canvas;
    private final GraphicsContext gc;
    private boolean showDebug = true;
    private Object selectedEntity;
    private final Map<Class<? extends Animal>, Color> animalRenderConfig;

    public FXRenderer(Canvas canvas) {
        this.canvas = canvas;
        this.gc = canvas.getGraphicsContext2D();
        this.animalRenderConfig = new HashMap<>();
        setupRenderConfig();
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

    public void toggleDebug() { this.showDebug = !this.showDebug; }
    public void setSelectedAnimal(Animal animal) { this.selectedEntity = animal; }
    public void setSelectedEntity(Object entity) { this.selectedEntity = entity; }
    public Object getSelectedEntity() { return selectedEntity; }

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
            double radius = Math.max(8.0, animal.getSize() * 0.65);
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

        for (TerrainZone zone : world.getTerrainZones()) {
            drawTerrainZone(zone);
        }
        for (TerrainZone zone : world.getTerrainZones()) {
            drawTerrainLabel(zone);
        }
        drawForestCanopyPoints(world);
        for (Lake lake : world.getLakes()) {
            drawPolygon(lake.getShape(), LAKE_FILL, LAKE_STROKE, 4);
        }

        for (Plant plant : world.getPlants()) {
            Vector2 pos = plant.getPosition();
            double size = plant.getSize() + (plant.getGrowth() / plant.getMaxGrowth() * plant.getSize());
            if (plant.getName().equals("FruitTree")) {
                gc.setFill(Color.rgb(96, 60, 30));
                gc.fillRect(pos.getX() - 8, pos.getY() - 18, 16, 18);
                gc.setFill(Color.rgb(24, 77, 31));
                gc.fillOval(pos.getX() - 26, pos.getY() - 46, 52, 43);
                gc.setStroke(plant == selectedEntity ? Color.GOLD : Color.rgb(11, 52, 20, 0.7));
                gc.setLineWidth(plant == selectedEntity ? 3.0 : 1.4);
                gc.strokeOval(pos.getX() - 26, pos.getY() - 46, 52, 43);
                gc.setFill(Color.rgb(223, 120, 92));
                gc.fillOval(pos.getX() - 10, pos.getY() - 34, 12, 12);
            } else if (plant.getName().equals("Algae")) {
                gc.setFill(Color.rgb(120, 220, 60));
                gc.fillOval(pos.getX() - 2.0, pos.getY() - 2.0, 4.0, 4.0);
            } else {
                gc.setFill(Color.rgb(105, 184, 70));
                gc.fillOval(pos.getX() - size * 0.5, pos.getY() - size * 0.5, size, size);
                if (plant == selectedEntity) {
                    gc.setStroke(Color.GOLD);
                    gc.setLineWidth(3.0);
                    gc.strokeOval(pos.getX() - size * 0.5, pos.getY() - size * 0.5, size, size);
                }
            }
        }

        for (Rock rock : world.getRocks()) {
            Vector2 pos = rock.getPosition();
            gc.setFill(ROCK_FILL);
            gc.fillOval(pos.getX() - 14, pos.getY() - 10, 28, 18);
            gc.setStroke(rock == selectedEntity ? Color.GOLD : ROCK_STROKE);
            gc.setLineWidth(rock == selectedEntity ? 3.0 : 1.0);
            gc.strokeOval(pos.getX() - 12, pos.getY() - 9, 24, 16);
        }

        for (Bush bush : world.getBushes()) {
            Vector2 pos = bush.getPosition();
            gc.setFill(Color.rgb(38, 105, 48, 0.85));
            gc.fillOval(pos.getX() - 15, pos.getY() - 12, 30, 24);
            gc.setStroke(bush == selectedEntity ? Color.GOLD : Color.rgb(22, 75, 28));
            gc.setLineWidth(bush == selectedEntity ? 3.0 : 1.5);
            gc.strokeOval(pos.getX() - 13, pos.getY() - 11, 26, 22);
        }

        for (DeadAnimal corpse : world.getCorpses()) {
            Vector2 pos = corpse.getPosition();
            double radius = 14.0;
            gc.setFill(CORPSE_COLOR);
            gc.fillOval(pos.getX() - radius / 2.0, pos.getY() - radius / 2.0, radius, radius);
            if (corpse == selectedEntity) {
                gc.setStroke(Color.GOLD);
                gc.setLineWidth(3.0);
                gc.strokeOval(pos.getX() - radius / 2.0, pos.getY() - radius / 2.0, radius, radius);
            }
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
            }
            gc.setFill(renderColor);
            gc.fillOval(pos.getX() - radius / 2.0, pos.getY() - radius / 2.0, radius, radius);
            gc.setStroke(animal == selectedEntity ? Color.GOLD : Color.BLACK);
            gc.setLineWidth(animal == selectedEntity ? 4 : 2);
            gc.strokeOval(pos.getX() - radius / 2.0, pos.getY() - radius / 2.0, radius, radius);

            // Draw vision range circle for selected animal
            if (animal == selectedEntity) {
                gc.setStroke(Color.rgb(255, 215, 0, 0.28)); // Semitransparent Gold
                gc.setLineWidth(1.5);
                double vr = animal.getVisionRange();
                gc.strokeOval(pos.getX() - vr, pos.getY() - vr, vr * 2, vr * 2);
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

        gc.setFill(Color.rgb(4, 8, 18, alpha));
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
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
                gc.strokeLine(x, y, x + 4, y - 6);
                gc.strokeLine(x + 4, y, x + 8, y - 5);
            }
        }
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
        for (Vector2 pos : world.getTreePositions()) {
            double canopy = 12.0 + (index % 5) * 2.4;
            gc.fillOval(pos.getX() - canopy * 0.5, pos.getY() - canopy * 0.42, canopy, canopy * 0.84);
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

    private int getSelectedPanelHeight() {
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
}
