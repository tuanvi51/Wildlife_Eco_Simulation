package entities.animals;

import ai.strategy.ScaredStrategy;
import geometry.Vector2;
import config.AnimalSpecies;

public class Deer extends Herbivore {
	public Deer (String id, Vector2 position) {
		super(id, AnimalSpecies.DEER, position);
		this.strategy = new ScaredStrategy();
	}

	@Override
	public Animal createOffspring(String id, Vector2 position) {
		return new Deer(id, position);
	}
}

