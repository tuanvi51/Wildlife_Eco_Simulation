package entities.animals;

import ai.strategy.PassiveStrategy;
import geometry.Vector2;
import config.AnimalSpecies;

public class Elephant extends Herbivore {
    public Elephant(String id, Vector2 position) {
        super(id, AnimalSpecies.ELEPHANT, position);
        this.strategy = new PassiveStrategy();
        // Trong file Elephant.java
        this.setFearless(true);
    }

    @Override
    public Animal createOffspring(String id, Vector2 position) {
        return new Elephant(id, position);
    }
}
