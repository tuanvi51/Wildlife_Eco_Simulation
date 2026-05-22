package simulation;

import world.World;
import entities.animals.Animal;
import entities.animals.AnimalState;
import entities.animals.Herbivore;
import entities.animals.Carnivore;
import entities.animals.DeadAnimal;
import entities.plants.Plant;
import environment.Lake;
import util.GameLogger;

public class InteractionSystem {
    private final double drinkRange;
    private final double drinkAmount;
    private final double eatAmount;
    
    public InteractionSystem(double drinkRange, double drinkAmount, double eatAmount) {
        if (drinkRange <= 0) throw new IllegalArgumentException("Drink range must be positive");
        if (drinkAmount <= 0) throw new IllegalArgumentException("Drink amount must be positive");
        if (eatAmount <= 0) throw new IllegalArgumentException("Eat amount must be positive");
        
        this.drinkRange = drinkRange;
        this.drinkAmount = drinkAmount;
        this.eatAmount = eatAmount;
    }
    
    public void update(World world, double deltaTime) {
        if (world == null || deltaTime <= 0) return;
        
        // Process interactions for all animals
        for (Animal animal : world.getAnimals()) {
            if (!animal.isAlive()) continue;
            
            // Handle drinking logic
            if (animal.getState() == AnimalState.DRINKING) {
                var lakeOpt = world.findNearestLake(animal.getPosition());
                if (lakeOpt.isPresent()) {
                    Lake lake = lakeOpt.get();
                    if (lake.canDrinkFrom(animal.getPosition(), drinkRange)) {
                        double actualWater = lake.drink(drinkAmount * deltaTime);
                        animal.drink(actualWater);
                        GameLogger.logDrinking(animal, actualWater);
                    }
                }
            }
            
            // Handle eating logic
            if (animal.getState() == AnimalState.EATING) {
                
                // Herbivore eating plants
                if (animal instanceof Herbivore) {
                    Herbivore herbivore = (Herbivore) animal;
                    var plantOpt = world.findNearestPlant(herbivore.getPosition());
                    
                    if (plantOpt.isPresent()) {
                        Plant plant = plantOpt.get();
                        if (herbivore.canEatPlant(plant)) {
                            double nutritionHarvested = plant.harvest(eatAmount * deltaTime);
                            herbivore.eat(nutritionHarvested);
                            GameLogger.logEating(herbivore, nutritionHarvested);
                        }
                    }
                }
                
                // Carnivore eating corpses
                else if (animal instanceof Carnivore) {
                    Carnivore carnivore = (Carnivore) animal;
                    var corpseOpt = world.findNearestCorpse(carnivore.getPosition());
                    
                    if (corpseOpt.isPresent()) {
                        DeadAnimal corpse = corpseOpt.get();
                        if (corpse.isEdible() && 
                            carnivore.getPosition().distanceTo(corpse.getPosition()) <= drinkRange) {
                            
                            double meatHarvested = corpse.consume(eatAmount * deltaTime);
                            carnivore.eat(meatHarvested);
                            carnivore.rest(meatHarvested * 0.5);
                            GameLogger.logEating(carnivore, meatHarvested);
                        }
                    }
                }
            }
        }
    }
}