package entities.animals;

import ai.strategy.ScaredStrategy;
import geometry.Vector2;
import config.AnimalSpecies;

public class Rabbit extends Herbivore {
    public Rabbit(String id, Vector2 position) {
        super(id, AnimalSpecies.RABBIT, position);
        this.strategy = new ScaredStrategy();
    }

    @Override
    public Animal createOffspring(String id, Vector2 position) {
        return new Rabbit(id, position);
    }
}
