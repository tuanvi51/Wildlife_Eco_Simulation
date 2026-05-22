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

    public void renderWorld(World world, double viewScale) {
        // 1. Clear nền
        gc.setFill(BG_COLOR);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        // 2. Bắt đầu lưu trạng thái Camera (Chỉ áp dụng cho map)
        gc.save();
        gc.scale(viewScale, viewScale);

        // --- VẼ ĐỊA HÌNH & HỒ NƯỚC ---
        for (TerrainZone zone : world.getTerrainZones()) {
            Color fill = zone.getTerrainType() == environment.TerrainType.FOREST ? FOREST_COLOR : MUD_COLOR;
            drawPolygon(zone.getShape(), fill, null, 0);
        }
        for (Lake lake : world.getLakes()) {
            drawPolygon(lake.getShape(), LAKE_FILL, LAKE_STROKE, 4);
        }

        // --- VẼ THỰC VẬT ---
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

        // --- VẼ VẬT CẢN (ĐÁ) ---
        for (Rock rock : world.getRocks()) {
            Vector2 pos = rock.getPosition();
            gc.setFill(ROCK_FILL);
            gc.fillOval(pos.getX() - 14, pos.getY() - 10, 28, 18);
            gc.setStroke(ROCK_STROKE);
            gc.setLineWidth(1);
            gc.strokeOval(pos.getX() - 12, pos.getY() - 9, 24, 16);
        }
        
        // --- VẼ XÁC CHẾT ---
        for (DeadAnimal corpse : world.getCorpses()) {
            Vector2 pos = corpse.getPosition();
            double radius = 14.0;
            gc.setFill(CORPSE_COLOR); 
            gc.fillOval(pos.getX() - radius / 2.0, pos.getY() - radius / 2.0, radius, radius);
        }

        // --- VẼ ĐỘNG VẬT ---
        for (Animal animal : world.getAnimals()) {
            Vector2 pos = animal.getPosition();
            Color renderColor = animalRenderConfig.getOrDefault(animal.getClass(), DEFAULT_ANIMAL_COLOR);
            
            if (renderColor == DEFAULT_ANIMAL_COLOR && animal instanceof Carnivore) {
                renderColor = Color.rgb(169, 46, 35);
            }

            double radius = animal.getSize();
            gc.setFill(renderColor);
            gc.fillOval(pos.getX() - radius / 2.0, pos.getY() - radius / 2.0, radius, radius);
            gc.setStroke(Color.BLACK);
            gc.setLineWidth(2);
            gc.strokeOval(pos.getX() - radius / 2.0, pos.getY() - radius / 2.0, radius, radius);

            if (showDebug) {
                gc.setFont(Font.font("Consolas", 10));
                gc.setFill(Color.WHITE);
                gc.fillText(animal.getName() + " [" + animal.getState() + "]", pos.getX() + 8, pos.getY() - 6);
            }
        }

        // 3. [FIXED] Phục hồi trạng thái Camera về mặc định trước khi vẽ HUD
        gc.restore();

        // 4. VẼ HUD (Giao diện cố định trên màn hình)
        if (showDebug) {
            // Đổ bóng mờ cho HUD
            gc.setFill(Color.rgb(0, 0, 0, 0.75));
            gc.fillRoundRect(10, 10, 320, 65, 10, 10);

            gc.setFont(Font.font("Consolas", FontWeight.BOLD, 13));
            gc.setFill(Color.rgb(220, 220, 220));
            gc.fillText(String.format("Entities:  Animals [%d] | Plants [%d]", 
                world.getAnimals().size(), world.getPlants().size()), 20, 30);
            gc.fillText(String.format("           Corpses [%d]", world.getCorpses().size()), 20, 50);
            
            gc.setFill(Color.rgb(255, 215, 0)); // Màu vàng cho phím tắt
            gc.fillText("Controls: [Z] Zoom | [D] Toggle Debug", 20, 70);
        }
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