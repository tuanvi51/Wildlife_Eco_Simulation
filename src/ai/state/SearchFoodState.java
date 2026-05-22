package ai.state;

import entities.animals.Animal;
import entities.animals.AnimalState;
import entities.animals.Carnivore;
import entities.animals.Herbivore;
import entities.animals.DeadAnimal;
import entities.plants.Plant;
import entities.Entity;
import world.World;
import java.util.Optional;

public class SearchFoodState implements State {
    @Override
    public void enter(Animal animal) {
        if (animal != null) {
            animal.setAnimationState(AnimalState.SEARCHING_FOOD);
        }
    }

    @Override
    public void execute(Animal animal, World world, double deltaTime) {
        if (animal instanceof Herbivore) {
            Herbivore herb = (Herbivore) animal;
            Optional<Plant> plantOpt = world.findNearestPlant(herb.getPosition());
            
            if (plantOpt.isPresent() && plantOpt.get().isAlive() && herb.canEatPlant(plantOpt.get())) {
                Plant plant = plantOpt.get();
                double distance = animal.getPosition().distanceTo(plant.getPosition());
                
                // [FIXED] Ngưỡng ăn = Khoảng cách cắn + Bán kính bụi cỏ
                double eatThreshold = animal.getInteractDistance() + plant.getSize() * 0.5;
                
                if (distance <= eatThreshold) {
                    animal.changeState(new EatingState(plant));
                } else {
                    animal.moveToward(plant.getPosition(), world, deltaTime);
                }
            } else {
                animal.changeState(new WanderState());
            }
        } 
        else if (animal instanceof Carnivore) {
            Carnivore hunter = (Carnivore) animal;
            Optional<DeadAnimal> corpseOpt = world.findNearestCorpse(hunter.getPosition());
            
            if (corpseOpt.isPresent() && corpseOpt.get().isEdible()) {
                DeadAnimal corpse = corpseOpt.get();
                double distance = hunter.getPosition().distanceTo(corpse.getPosition());
                double eatThreshold = animal.getInteractDistance() + corpse.getSize() * 0.5;
                
                if (distance <= eatThreshold) {
                    animal.changeState(new EatingState(corpse));
                } else {
                    hunter.moveToward(corpse.getPosition(), world, deltaTime);
                }
                return;
            }

            Optional<Herbivore> preyOpt = world.findNearestPrey(hunter.getPosition());
            if (preyOpt.isPresent() && preyOpt.get().isAlive()) {
                Entity prey = preyOpt.get();
                double distance = hunter.getPosition().distanceTo(prey.getPosition());
                
                if (distance <= hunter.getVisionRange()) {
                    if (distance <= hunter.getChaseRange()) {
                        animal.changeState(new ChaseState(prey));
                    } else {
                        hunter.moveToward(prey.getPosition(), world, deltaTime);
                    }
                } else {
                    animal.changeState(new WanderState());
                }
            } else {
                animal.changeState(new WanderState());
            }
        }
    }

    @Override
    public void exit(Animal animal) {}

    @Override
    public String getName() { return "SEARCHING_FOOD"; }
}