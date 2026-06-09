package world;

import entities.animals.Animal;
import entities.animals.Deer;
import entities.animals.Wolf;
import entities.plants.Grass;
import entities.plants.Plant;
import environment.Lake;
import geometry.OrganicShapeFactory;
import geometry.PolygonShape;
import geometry.Vector2;
import simulation.InteractionSystem;
import simulation.PopulationConfig;
import simulation.SaveLoadManager;
import simulation.Clock;
import simulation.PopulationConfig;
import simulation.SaveLoadManager;  

import simulation.PlantSeeder;
import simulation.ObstacleManager;
import simulation.InputHandler;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class EcoMapDemo {
    public static void main(String[] args) {
        SaveLoadManager saveLoadManager = new SaveLoadManager();

        PopulationConfig config = saveLoadManager.loadConfig("savegame.json");
        
        Clock clock = new Clock(500);

        saveLoadManager.saveConfig(config, "savegame.json");

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                JFrame frame = new JFrame("Eco Wildlife Map Demo");
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                frame.setContentPane(new MapPanel());
                frame.pack();
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);
            }
        });
    }

    private static class MapPanel extends JPanel {
        private final World world;
        private final InteractionSystem interactionSystem;
        private final List<Vector2> trees;
        private final List<Vector2> rocks;
        private long lastFrameTime;

        MapPanel() {
            setPreferredSize(new Dimension(1000, 700));
            setBackground(new Color(82, 132, 68));

            world = new World(1000, 700);
            interactionSystem = new InteractionSystem(28, 8, 8);

            Random random = new Random();
            PolygonShape lakeShape = OrganicShapeFactory.createBlob(
                    new Vector2(520, 330),
                    165,
                    54,
                    0.22,
                    random
            );
            world.addLake(new Lake("lake-1", lakeShape.getCenter(), lakeShape, true, 2000));

            trees = createTrees(random);
            rocks = createRocks(random);
            addGrass(random, 38);
            Vector2 deerPosition = findLandPositionNear(random, new Vector2(295, 405), 0, 40);
            Vector2 wolfPosition = findLandPositionNear(random, deerPosition, 140, 165);
            world.addAnimal(new Deer("deer-1", deerPosition));
            world.addAnimal(new Wolf("wolf-1", wolfPosition));

            PlantSeeder seeder = new PlantSeeder(world);
            ObstacleManager obstacleManager = new ObstacleManager(world);
            InputHandler inputHandler = new InputHandler(seeder, obstacleManager);

            this.addMouseListener(inputHandler);

            lastFrameTime = System.nanoTime();
            Timer timer = new Timer(16, event -> {
                updateSimulation();
                repaint();
            });
            timer.start();
        }

        private void updateSimulation() {
            long now = System.nanoTime();
            double deltaTime = (now - lastFrameTime) / 1_000_000_000.0;
            lastFrameTime = now;

            if (deltaTime <= 0) {
                return;
            }
            if (deltaTime > 0.05) {
                deltaTime = 0.05;
            }

            world.update(deltaTime);
            interactionSystem.update(world, deltaTime);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);

            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            drawGround(g);
            for (Lake lake : world.getLakes()) {
                drawLake(g, lake.getShape());
            }
            drawPlants(g);
            drawRocks(g);
            drawTrees(g);
            drawAnimals(g);

            g.dispose();
        }

        private void drawGround(Graphics2D g) {
            GradientPaint grass = new GradientPaint(
                    0, 0, new Color(93, 150, 78),
                    0, getHeight(), new Color(53, 101, 58)
            );
            g.setPaint(grass);
            g.fillRect(0, 0, getWidth(), getHeight());

            Random random = new Random(4);
            for (int i = 0; i < 1100; i++) {
                int x = random.nextInt(getWidth());
                int y = random.nextInt(getHeight());
                int alpha = 18 + random.nextInt(28);
                g.setColor(new Color(219, 230, 145, alpha));
                g.fillOval(x, y, 2, 2);
            }

            g.setColor(new Color(42, 83, 45, 32));
            g.fillOval(-130, 430, 540, 260);
            g.fillOval(720, 40, 430, 270);
        }

        private void drawLake(Graphics2D g, PolygonShape lakeShape) {
            Path2D path = toPath(lakeShape);
            Vector2 center = lakeShape.getCenter();
            double radius = Math.max(lakeShape.getBounds().getWidth(), lakeShape.getBounds().getHeight()) / 2.0;

            g.setColor(new Color(18, 59, 70, 80));
            g.fill(translatedPath(path, 8, 10));

            RadialGradientPaint water = new RadialGradientPaint(
                    (float) center.getX(),
                    (float) center.getY(),
                    (float) radius,
                    new float[]{0.0f, 0.62f, 1.0f},
                    new Color[]{
                            new Color(22, 103, 135),
                            new Color(42, 144, 166),
                            new Color(107, 190, 185)
                    }
            );

            g.setPaint(water);
            g.fill(path);

            Shape oldClip = g.getClip();
            g.setClip(path);
            drawWaterRipples(g);
            g.setClip(oldClip);

            g.setStroke(new BasicStroke(10.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(new Color(177, 215, 178, 150));
            g.draw(path);

            g.setStroke(new BasicStroke(3.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(new Color(225, 245, 225, 135));
            g.draw(path);
        }

        private void drawWaterRipples(Graphics2D g) {
            g.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(new Color(218, 248, 245, 82));

            for (int i = 0; i < 8; i++) {
                double y = 225 + i * 28;
                Path2D ripple = new Path2D.Double();
                ripple.moveTo(360, y);
                ripple.curveTo(420, y - 18, 475, y + 18, 540, y);
                ripple.curveTo(585, y - 13, 635, y + 12, 690, y - 5);
                g.draw(ripple);
            }
        }

        private void drawTrees(Graphics2D g) {
            for (Vector2 tree : trees) {
                drawTree(g, tree.getX(), tree.getY());
            }
        }

        private void drawTree(Graphics2D g, double x, double y) {
            g.setColor(new Color(25, 57, 34, 80));
            g.fill(new Ellipse2D.Double(x - 22, y + 17, 52, 15));

            g.setColor(new Color(84, 56, 35));
            g.fillRoundRect((int) x - 5, (int) y + 9, 10, 24, 6, 6);

            g.setColor(new Color(25, 87, 42));
            g.fill(new Ellipse2D.Double(x - 24, y - 24, 48, 43));
            g.setColor(new Color(38, 118, 52));
            g.fill(new Ellipse2D.Double(x - 15, y - 36, 43, 43));
            g.setColor(new Color(70, 150, 68));
            g.fill(new Ellipse2D.Double(x - 30, y - 13, 42, 38));
        }

        private void drawRocks(Graphics2D g) {
            for (Vector2 rock : rocks) {
                g.setColor(new Color(50, 65, 58, 60));
                g.fillOval((int) rock.getX() - 12, (int) rock.getY() + 6, 34, 10);
                g.setColor(new Color(101, 111, 96));
                g.fillOval((int) rock.getX() - 12, (int) rock.getY() - 8, 29, 22);
                g.setColor(new Color(151, 157, 136, 120));
                g.fillOval((int) rock.getX() - 6, (int) rock.getY() - 5, 9, 6);
            }
        }

       private void drawPlants(Graphics2D g) {
            for (Plant plant : world.getPlants()) {
                if (!plant.isAlive()) {
                    continue;
                }

                if (plant instanceof entities.plants.Tree) {
                    drawTree(g, plant.getPosition().getX(), plant.getPosition().getY());
                    continue; 
                }
                
                Vector2 position = plant.getPosition();
                double growthRatio = plant.getGrowth() / plant.getMaxGrowth();
                double diameter = plant.getSize() + growthRatio * plant.getSize();

                g.setColor(new Color(22, 70, 30, 70));
                g.fill(new java.awt.geom.Ellipse2D.Double(
                        position.getX() - diameter / 2.0 + 2,
                        position.getY() - diameter / 2.0 + 4,
                        diameter,
                        diameter * 0.55
                ));

                g.setColor(new Color(95, 178, 71));
                g.fill(new java.awt.geom.Ellipse2D.Double(
                        position.getX() - diameter / 2.0,
                        position.getY() - diameter / 2.0,
                        diameter,
                        diameter
                ));
            }
        }

        private void drawAnimals(Graphics2D g) {
            for (Animal animal : world.getAnimals()) {
                String label = animal instanceof Wolf ? "W" : "D";
                Color color = animal instanceof Wolf
                        ? new Color(92, 101, 105)
                        : new Color(195, 130, 72);

                drawAnimal(g, animal.getPosition(), animal.getSize(), label, color);
            }
        }

        private void drawAnimal(Graphics2D g, Vector2 position, double size, String label, Color color) {
            double diameter = size * 2.0;
            double x = position.getX() - size;
            double y = position.getY() - size;

            g.setColor(new Color(20, 35, 28, 95));
            g.fill(new Ellipse2D.Double(x + 4, y + diameter - 3, diameter, size * 0.55));

            g.setColor(color);
            g.fill(new Ellipse2D.Double(x, y, diameter, diameter));

            g.setStroke(new BasicStroke(3.0f));
            g.setColor(new Color(248, 241, 217));
            g.draw(new Ellipse2D.Double(x, y, diameter, diameter));

            Font oldFont = g.getFont();
            g.setFont(new Font("Serif", Font.BOLD, (int) Math.max(16, size)));
            FontMetrics metrics = g.getFontMetrics();
            int textX = (int) (position.getX() - metrics.stringWidth(label) / 2.0);
            int textY = (int) (position.getY() + (metrics.getAscent() - metrics.getDescent()) / 2.0);

            g.setColor(new Color(28, 30, 26));
            g.drawString(label, textX, textY);
            g.setFont(oldFont);
        }

        private List<Vector2> createTrees(Random random) {
            List<Vector2> result = new ArrayList<Vector2>();
            int attempts = 0;

            while (result.size() < 45 && attempts < 1000) {
                attempts++;
                Vector2 position = new Vector2(
                        40 + random.nextInt(920),
                        60 + random.nextInt(585)
                );

                if (!isInAnyLake(position)) {
                    result.add(position);
                }
            }

            return result;
        }

        private List<Vector2> createRocks(Random random) {
            List<Vector2> result = new ArrayList<Vector2>();
            int attempts = 0;

            while (result.size() < 18 && attempts < 500) {
                attempts++;

                Vector2 position = new Vector2(
                        80 + random.nextInt(850),
                        95 + random.nextInt(520)
                );

                if (!isInAnyLake(position)) {
                    result.add(position);
                }
            }

            return result;
        }

        private void addGrass(Random random, int count) {
            int created = 0;
            int attempts = 0;

            while (created < count && attempts < 1000) {
                attempts++;

                Vector2 position = new Vector2(
                        70 + random.nextInt(860),
                        80 + random.nextInt(540)
                );

                if (isInAnyLake(position)) {
                    continue;
                }

                world.addPlant(new Grass("grass-" + created, position));
                created++;
            }
        }

        private Vector2 findLandPositionNear(Random random, Vector2 center, double minDistance, double maxDistance) {
            for (int attempt = 0; attempt < 300; attempt++) {
                double angle = random.nextDouble() * Math.PI * 2.0;
                double distance = minDistance + random.nextDouble() * (maxDistance - minDistance);
                Vector2 position = new Vector2(
                        center.getX() + Math.cos(angle) * distance,
                        center.getY() + Math.sin(angle) * distance
                );

                if (isInsideMap(position) && !isInAnyLake(position)) {
                    return position;
                }
            }

            return center;
        }

        private boolean isInsideMap(Vector2 position) {
            return position.getX() >= 30
                    && position.getX() <= world.getWidth() - 30
                    && position.getY() >= 30
                    && position.getY() <= world.getHeight() - 30;
        }

        private boolean isInAnyLake(Vector2 position) {
            for (Lake lake : world.getLakes()) {
                if (lake.contains(position)) {
                    return true;
                }
            }

            return false;
        }

        private Path2D toPath(PolygonShape polygonShape) {
            List<Vector2> points = polygonShape.getPoints();
            Path2D path = new Path2D.Double();
            path.moveTo(points.get(0).getX(), points.get(0).getY());

            for (int i = 1; i < points.size(); i++) {
                Vector2 point = points.get(i);
                path.lineTo(point.getX(), point.getY());
            }

            path.closePath();
            return path;
        }

        private Path2D translatedPath(Path2D path, double x, double y) {
            Path2D translated = (Path2D) path.clone();
            translated.transform(java.awt.geom.AffineTransform.getTranslateInstance(x, y));
            return translated;
        }
    }
}
