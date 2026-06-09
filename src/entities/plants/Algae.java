package entities.plants;

import geometry.Vector2;

public class Algae extends Plant {
    public Algae(String id, Vector2 position) {
        // Algae: small seaweed/algae, size 4, maxHealth 8, maxGrowth 8
        super(id, "Algae", position, 4.0, 8.0, 8.0);
    }
}
