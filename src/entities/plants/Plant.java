package entities.plants;

import entities.Entity;
import entities.interfaces.Eatable;
import geometry.Vector2;
import world.World; // [FIXED] Import World

public abstract class Plant extends Entity implements Eatable {

    protected double growth;
    protected double maxGrowth;

    public Plant(String id, String name, Vector2 position, double size, double maxHealth, double maxGrowth) {
        super(id, name, position, size, maxHealth);
        this.maxGrowth = maxGrowth;
        this.growth = maxGrowth;
    }

    public Plant(String id, String name, Vector2 position, int p1, int p2, int p3, int p4, double maxHealth,
            int maxGrowth) {
        super(id, name, position, (double) p1, maxHealth);
        this.maxGrowth = maxGrowth;
        this.growth = maxGrowth;
    }

    public double harvest(double amount) {
        return this.consume(amount);
    }

    public double getGrowth() {
        return this.growth;
    }

    public double getMaxGrowth() {
        return this.maxGrowth;
    }

    @Override
    public boolean hasResource() {
        return this.isAlive() && this.growth > 0;
    }

    @Override
    public double consume(double amount) {
        if (!hasResource())
            return 0;

        double actualEaten = Math.min(amount, this.growth);
        this.growth -= actualEaten;

        if (this.growth < 0) {
            this.growth = 0;
        }

        return actualEaten;
    }

    // [FIXED] Thêm tham số World vào để thoả mãn điều kiện kế thừa từ Entity
    @Override
    public void update(double deltaTime, World world) {
        if (!this.isAlive())
            return;

        if (this.growth < this.maxGrowth) {
            this.growth = Math.min(this.maxGrowth, this.growth + deltaTime * 2.0);
        } else {
            // THUẬT TOÁN TỰ SINH SÔI (Plant Propagation)
            double spawnChance = "FruitTree".equals(this.name) ? 0.0004 : 0.0018;
            if (world.isDrought()) {
                spawnChance *= 0.25; // Giảm sinh sản 4 lần khi hạn hán
            }

            if (Math.random() < spawnChance * deltaTime) {
                double range = "FruitTree".equals(this.name) ? 90.0 : 45.0;
                double angle = Math.random() * Math.PI * 2.0;
                double distance = 25.0 + Math.random() * range;
                Vector2 spawnPos = this.position.add(new Vector2(Math.cos(angle), Math.sin(angle)).scale(distance));

                double clearance = this.getSize() * 1.2;
                boolean canPlace = false;
                if ("Algae".equals(this.name)) {
                    canPlace = !world.isPositionBlocked(this, spawnPos, clearance);
                } else {
                    canPlace = world.canPlaceOnLand(spawnPos, clearance);
                }

                if (canPlace) {
                    Plant offspring;
                    if ("FruitTree".equals(this.name)) {
                        offspring = new FruitTree(world.nextPlantId("tree"), spawnPos);
                    } else if ("Algae".equals(this.name)) {
                        offspring = new Algae(world.nextPlantId("algae"), spawnPos);
                    } else {
                        offspring = new Grass(world.nextPlantId("grass"), spawnPos);
                    }
                    world.addPlant(offspring);
                }
            }
        }
    }
}
