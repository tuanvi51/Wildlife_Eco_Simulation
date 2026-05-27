package view;

import entities.animals.*;
import entities.plants.Plant;
import environment.Lake;
import environment.Rock;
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

    private static final Color BG_COLOR = Color.rgb(92, 148, 76);
    private static final Color FOREST_COLOR = Color.rgb(38, 84, 40, 0.5);
    private static final Color MUD_COLOR = Color.rgb(104, 70, 44, 0.43);
    private static final Color LAKE_FILL = Color.rgb(19, 86, 104);
    private static final Color LAKE_STROKE = Color.rgb(103, 182, 199, 0.47);
    private static final Color ROCK_FILL = Color.rgb(84, 89, 79);
    private static final Color ROCK_STROKE = Color.rgb(111, 118, 104);
    private static final Color DEFAULT_ANIMAL_COLOR = Color.WHITE;
    private static final Color CORPSE_COLOR = Color.rgb(105, 30, 30);

    private final Canvas canvas;
    private final GraphicsContext gc;
    private boolean showDebug = true;
    private double currentScale = 1.0;
    private Animal selectedAnimal;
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
    }

    public void toggleDebug() { this.showDebug = !this.showDebug; }
    public double getCurrentScale() { return currentScale; }
    public void setSelectedAnimal(Animal animal) { this.selectedAnimal = animal; }

    public Vector2 screenToWorld(double screenX, double screenY) {
        double scale = currentScale <= 0 ? 1.0 : currentScale;
        return new Vector2(screenX / scale, screenY / scale);
    }

    public Animal findAnimalAt(World world, double screenX, double screenY) {
        if (world == null) return null;
        Vector2 worldPoint = screenToWorld(screenX, screenY);
        Animal nearest = null;
        double nearestDistance = Double.MAX_VALUE;

        for (Animal animal : world.getAnimals()) {
            double radius = Math.max(8.0, animal.getSize() * 0.65);
            double distance = worldPoint.distanceTo(animal.getPosition());
            if (distance <= radius && distance < nearestDistance) {
                nearest = animal;
                nearestDistance = distance;
            }
        }
        return nearest;
    }

    public void renderWorld(World world) {
        if (world == null) return;
        currentScale = Math.min(canvas.getWidth() / world.getWidth(), canvas.getHeight() / world.getHeight());
        if (Double.isNaN(currentScale) || currentScale <= 0) currentScale = 1.0;

        gc.setFill(BG_COLOR);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        gc.save();
        gc.scale(currentScale, currentScale);

        for (TerrainZone zone : world.getTerrainZones()) {
            Color fill = zone.getTerrainType() == environment.TerrainType.FOREST ? FOREST_COLOR : MUD_COLOR;
            drawPolygon(zone.getShape(), fill, null, 0);
        }
        for (Lake lake : world.getLakes()) {
            drawPolygon(lake.getShape(), LAKE_FILL, LAKE_STROKE, 4);
        }

        for (Plant plant : world.getPlants()) {
            Vector2 pos = plant.getPosition();
            double size = plant.getSize() + (plant.getGrowth() / plant.getMaxGrowth() * plant.getSize());
            if (plant.getName().equals("FruitTree")) {
                gc.setFill(Color.rgb(126, 81, 42));
                gc.fillRect(pos.getX() - 8, pos.getY() - 18, 16, 18);
                gc.setFill(Color.rgb(36, 87, 36));
                gc.fillOval(pos.getX() - 24, pos.getY() - 44, 48, 40);
                gc.setFill(Color.rgb(223, 120, 92));
                gc.fillOval(pos.getX() - 10, pos.getY() - 34, 12, 12);
            } else {
                gc.setFill(Color.rgb(100, 172, 65));
                gc.fillOval(pos.getX() - size * 0.5, pos.getY() - size * 0.5, size, size);
            }
        }

        for (Rock rock : world.getRocks()) {
            Vector2 pos = rock.getPosition();
            gc.setFill(ROCK_FILL);
            gc.fillOval(pos.getX() - 14, pos.getY() - 10, 28, 18);
            gc.setStroke(ROCK_STROKE);
            gc.setLineWidth(1);
            gc.strokeOval(pos.getX() - 12, pos.getY() - 9, 24, 16);
        }

        for (DeadAnimal corpse : world.getCorpses()) {
            Vector2 pos = corpse.getPosition();
            double radius = 14.0;
            gc.setFill(CORPSE_COLOR);
            gc.fillOval(pos.getX() - radius / 2.0, pos.getY() - radius / 2.0, radius, radius);
        }

        for (Animal animal : world.getAnimals()) {
            Vector2 pos = animal.getPosition();
            Color renderColor = animalRenderConfig.getOrDefault(animal.getClass(), DEFAULT_ANIMAL_COLOR);
            if (renderColor == DEFAULT_ANIMAL_COLOR && animal instanceof Carnivore) {
                renderColor = Color.rgb(169, 46, 35);
            }

            double radius = animal.getSize();
            gc.setFill(renderColor);
            gc.fillOval(pos.getX() - radius / 2.0, pos.getY() - radius / 2.0, radius, radius);
            gc.setStroke(animal == selectedAnimal ? Color.GOLD : Color.BLACK);
            gc.setLineWidth(animal == selectedAnimal ? 4 : 2);
            gc.strokeOval(pos.getX() - radius / 2.0, pos.getY() - radius / 2.0, radius, radius);

            if (showDebug) {
                gc.setFont(Font.font("Consolas", 10));
                gc.setFill(Color.WHITE);
                gc.fillText(animal.getName() + " [" + animal.getState() + "]", pos.getX() + 8, pos.getY() - 6);
            }
        }

        gc.restore();

        if (showDebug) drawDebugHud(world);
        drawSelectedAnimalHud();
    }

    private void drawDebugHud(World world) {
        gc.setFill(Color.rgb(0, 0, 0, 0.75));
        gc.fillRoundRect(10, 10, 360, 78, 10, 10);

        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 13));
        gc.setFill(Color.rgb(220, 220, 220));
        gc.fillText(String.format("Entities: Animals [%d] | Plants [%d] | Rocks [%d]",
            world.getAnimals().size(), world.getPlants().size(), world.getRocks().size()), 20, 30);
        gc.fillText(String.format("          Corpses [%d] | Scale %.2fx", world.getCorpses().size(), currentScale), 20, 50);

        gc.setFill(Color.rgb(255, 215, 0));
        gc.fillText("Controls: [D] Debug | [R] Reset/Menu | Click animal = Inspect", 20, 70);
    }

    private void drawSelectedAnimalHud() {
        if (selectedAnimal == null || !selectedAnimal.isAlive()) return;

        double panelW = 300;
        double panelH = 178;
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
        gc.fillText("Selected: " + selectedAnimal.getName() + "  " + selectedAnimal.getId(), x + 14, y + 24);
        gc.setFont(Font.font("Consolas", 12));
        gc.fillText("State: " + selectedAnimal.getState(), x + 14, y + 44);

        drawBar("HP", selectedAnimal.getHealth(), selectedAnimal.getMaxHealth(), x + 14, y + 66, panelW - 28);
        drawBar("Hunger", selectedAnimal.getHunger(), selectedAnimal.getMaxHunger(), x + 14, y + 92, panelW - 28);
        drawBar("Thirst", selectedAnimal.getThirst(), selectedAnimal.getMaxThirst(), x + 14, y + 118, panelW - 28);
        drawBar("Energy", selectedAnimal.getEnergy(), selectedAnimal.getMaxEnergy(), x + 14, y + 144, panelW - 28);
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
