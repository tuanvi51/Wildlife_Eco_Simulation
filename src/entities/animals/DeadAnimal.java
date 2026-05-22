package entities.animals;

import entities.interfaces.Eatable;
import geometry.Vector2;
import world.World; // [FIXED] Import World

public class DeadAnimal implements Eatable {
    private final String id;
    private final Vector2 position;
    private final double size;
    private double nutrition;
    private double decayTimer = 25.0; 
    private boolean alive = true;

    public DeadAnimal(String id, Vector2 position, double size, double nutrition) {
        this.id = id;
        this.position = position;
        this.size = size;
        this.nutrition = nutrition;
    }

    public String getId() { return id; }
    public Vector2 getPosition() { return position; }
    public double getSize() { return size; }
    
    public boolean isEdible() { return nutrition > 0 && alive; }
    public boolean isAlive() { return alive; }

    // [FIXED] Thêm tham số World để tương thích với World.java update loop
    public void update(double deltaTime, World world) {
        if (!alive) return;
        decayTimer -= deltaTime;
        
        if (decayTimer <= 0 || nutrition <= 0) {
            alive = false;
            nutrition = 0;
        } else {
            nutrition = Math.max(0, nutrition - deltaTime * 1.0);
        }
    }

    public void tick() {
        this.update(0.016, null); 
    }

    @Override
    public boolean hasResource() {
        return isEdible();
    }

    @Override
    public double consume(double amount) {
        if (!hasResource()) return 0;
        double actualEaten = Math.min(amount, nutrition);
        nutrition -= actualEaten;
        if (nutrition <= 0) alive = false; 
        return actualEaten;
    }
}