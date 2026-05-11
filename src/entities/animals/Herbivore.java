package entities.animals;

import geometry.Vector2;
import entities.plants.Plant;

public abstract class Herbivore extends Animal {
	protected double fleeSpeedMultiplier;
	protected double detectionRange;
	protected double grazingRange;
	
	protected Herbivore (String id, String name, Vector2 position, double size, double maxHealth, 
			             double maxHunger, double maxThirst, double maxEnergy, double speed, 
			             double fleeSpeedMultiplier, double detectionRange) {
		super(id, name, position, size, maxHealth, maxHunger, maxThirst, maxEnergy, speed);
		
		if (fleeSpeedMultiplier <= 1) throw new IllegalArgumentException("Flee speed multiplier must be greater than 1");
		if (detectionRange <= 0) throw new IllegalArgumentException("Detection range must be positive");
		
		this.fleeSpeedMultiplier = fleeSpeedMultiplier;
		this.detectionRange = detectionRange;
		this.grazingRange = size + 8;
		
	}
	
	public boolean canDetectPredator(Vector2 predatorPosition) {
		 if (predatorPosition == null) return false;

	     return position.distanceTo(predatorPosition) <= detectionRange;
	}
	
	public void fleeFrom(Vector2 predatorPosition, double deltaTime) {
		if (predatorPosition == null || !alive || energy <= 0 || deltaTime <= 0) return;
		if (!canDetectPredator(predatorPosition)) return;
		
		state = AnimalState.FLEEING;
		
		Vector2 direction = position.subtract(predatorPosition).normalize();
		velocity = direction.scale(speed * fleeSpeedMultiplier);
		
		move(deltaTime);
		
		energy -= deltaTime * 4;
		if (energy <= 0) energy = 0;
	}
	
	 public boolean canEatPlant(Plant plant) {
	    if (plant == null || !plant.isAlive()) return false;

	    return position.distanceTo(plant.getPosition()) <= grazingRange;
	}
	 
	 public void moveTowardPlant(Plant plant, double deltaTime) {
		 if (plant == null || !plant.isAlive() || deltaTime <= 0) return;
		 
		 moveToward(plant.getPosition(), deltaTime);
	 }
	 
	 public void eatPlant(Plant plant, double amount) {
	    if (plant == null || !alive || amount <= 0) return;
	    if (!canEatPlant(plant)) return;
	    
	    state = AnimalState.EATING;

	    double eaten = plant.harvest(amount);
	    eat(eaten);
	}
}
