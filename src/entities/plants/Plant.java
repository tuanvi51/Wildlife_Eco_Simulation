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

    public Plant(String id, String name, Vector2 position, int p1, int p2, int p3, int p4, double maxHealth, int maxGrowth) {
        super(id, name, position, (double) p1, maxHealth); 
        this.maxGrowth = maxGrowth;
        this.growth = maxGrowth;
    }

    public double harvest(double amount) {
        return this.consume(amount); 
    }

    public double getGrowth() { return this.growth; }
    public double getMaxGrowth() { return this.maxGrowth; }
    
    @Override
    public boolean hasResource() {
        return this.isAlive() && this.growth > 0;
    }

    @Override
    public double consume(double amount) {
        if (!hasResource()) return 0;
        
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
        if (this.isAlive() && this.growth < this.maxGrowth) {
            this.growth = Math.min(this.maxGrowth, this.growth + deltaTime * 2.0); 
        }
    }
}