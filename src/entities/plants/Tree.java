package entities.plants;

import geometry.Vector2;

public class Tree extends Plant {
    public Tree(String id, Vector2 position) {
        super(id, "Tree", position, 15, 50, 0, 30, 0.05, 20);
    }
}
