package entities.plants;

import geometry.Vector2;

public class Grass extends Plant {
    public Grass(String id, Vector2 position) {
        super(id, "Grass", position, 5, 10, 0, 10, 2.0, 10);
    }
}
