package entities.animals;

import ai.strategy.AmbushStrategy;
import geometry.Vector2;
import config.AnimalSpecies;

public class Tiger extends Carnivore {
    public Tiger(String id, Vector2 position) {
        super(id, AnimalSpecies.TIGER, position);
        this.strategy = new AmbushStrategy();
        this.isNocturnal = true;
    }

    @Override
    public Animal createOffspring(String id, Vector2 position) {
        return new Tiger(id, position);
    }
}
