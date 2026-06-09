package entities.plants;

import geometry.Vector2;

public class Tree extends Plant {
    public Tree(String id, Vector2 position) {
        super(id, "Tree", position, 15.0, 50.0, 0.0, 30.0, 0.05, 20.0);
    }
}