package simulation;

import world.World;
import entities.animals.Animal;
import entities.animals.AnimalState;
import entities.animals.Herbivore;
import entities.animals.Carnivore;
import entities.plants.Plant;
import environment.Lake;

public class InteractionSystem {
	private double drinkRange;
	private double drinkAmount;
	private double eatAmount;
	
	public InteractionSystem (double drinkRange, double drinkAmount, double eatAmount) {
		if (drinkRange <= 0) throw new IllegalArgumentException("Drink range must be positive");
	    if (drinkAmount <= 0) throw new IllegalArgumentException("Drink amount must be positive");
	    if (eatAmount <= 0) throw new IllegalArgumentException("Eat amount must be positive");
	    
	    this.drinkRange = drinkRange;
	    this.drinkAmount = drinkAmount;
	    this.eatAmount = eatAmount;
	}
	
	private void handleFleeing(World world, double deltaTime) {
		for (Animal animal : world.getAnimals()) {
		    if (!(animal instanceof Herbivore)) continue;
		    
		    Herbivore herbivore = (Herbivore) animal;
		    if (!herbivore.isAlive()) continue;

		    Carnivore predator = world.findNearestPredator(herbivore.getPosition());
		    if (predator == null) continue;

		    if (herbivore.canDetectPredator(predator.getPosition())) {
		        herbivore.fleeFrom(predator.getPosition(), deltaTime);
		    }
		}
	}
	
	private void handlePredation(World world, double deltaTime) {
		for (Animal animal : world.getAnimals()) {
		    if (!(animal instanceof Carnivore)) continue;

		    Carnivore carnivore = (Carnivore) animal;
		    if (!carnivore.isAlive() || !carnivore.needsFood()) continue;

		    Herbivore prey = world.findNearestPrey(carnivore.getPosition());
		    if (prey == null) continue;

		    if (carnivore.canAttack(prey.getPosition())) {
		        carnivore.attack(prey);
		    } else if (carnivore.canDetectPrey(prey.getPosition())) {
		        carnivore.chase(prey.getPosition(), deltaTime);
		    }
		}
	}
	
	private void handleDrinking(World world, double deltaTime) {
		for (Animal animal : world.getAnimals()) {
		    if (!animal.isAlive() || !animal.needsWater() || animal.getState() == AnimalState.FLEEING) continue;

		    Lake lake = world.findNearestLake(animal.getPosition());
		    if (lake == null) continue;

		    if (lake.canDrinkFrom(animal.getPosition(), drinkRange)) {
		        double water = lake.drink(drinkAmount);
		        animal.drink(water);
		    } else {
		        animal.moveToward(lake.getPosition(), deltaTime);
		    }
		}
	}
	
	private void handleHerbivoreEating(World world, double deltaTime) {
		for (Animal animal : world.getAnimals()) {
		    if (!(animal instanceof Herbivore)) continue;

		    Herbivore herbivore = (Herbivore) animal;
		    if (!herbivore.isAlive() || !herbivore.needsFood() || herbivore.getState() == AnimalState.FLEEING) continue;

		    Plant plant = world.findNearestPlant(herbivore.getPosition());
		    if (plant == null) continue;

		    if (herbivore.canEatPlant(plant)) {
		        herbivore.eatPlant(plant, eatAmount);
		    } else {
		        herbivore.moveTowardPlant(plant, deltaTime);
		    }
		}
	}

	private void handleWandering(World world, double deltaTime) {
		for (Animal animal : world.getAnimals()) {
			if (!animal.isAlive()) continue;
			if (animal.getState() != AnimalState.IDLE) continue;

			animal.wander(deltaTime);
		}
	}
	
	public void update(World world, double deltaTime) {
		if (world == null || deltaTime <= 0) return;

	    handleFleeing(world, deltaTime);
	    handlePredation(world, deltaTime);
	    handleDrinking(world, deltaTime);
	    handleHerbivoreEating(world, deltaTime);
	    handleWandering(world, deltaTime);
	}
}
