package entities.animals;

import geometry.Vector2;

public class Wolf extends Carnivore {
	public Wolf (String id, Vector2 position) {
		super(id, "Wolf", position, 22, 120, 100, 100, 100, 60, 1.6, 220, 25, 18);
	}
}
