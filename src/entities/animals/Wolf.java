package entities.animals;

import ai.strategy.HunterStrategy;
import geometry.Vector2;
import config.AnimalSpecies;

public class Wolf extends Carnivore {
	public Wolf (String id, Vector2 position) {
		super(id, AnimalSpecies.WOLF, position);
		this.strategy = new HunterStrategy();
        this.isNocturnal = true;
	}

    @Override
    public Animal createOffspring(String id, Vector2 position) {
        return new Wolf(id, position);
    }

    @Override
    protected double getHungerDecayMultiplier() {
        return 2.2;
    }
}
