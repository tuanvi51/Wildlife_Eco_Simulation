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
        if (animal == null || world == null) return;

        if (animal instanceof Herbivore) {
            Herbivore herb = (Herbivore) animal;
            double hungerRatio = herb.getHunger() / herb.getMaxHunger();
            if (hungerRatio < 0.45) {
                animal.changeState(new WanderState());
                return;
            }
            Optional<Plant> plantOpt = world.findNearestVisiblePlant(herb, herb.getVisionRange());

            if (plantOpt.isPresent() && plantOpt.get().isAlive()) {
                Plant plant = plantOpt.get();
                double distance = animal.getPosition().distanceTo(plant.getPosition());
                double eatThreshold = animal.getInteractDistance() + plant.getSize() * 0.5;

                if (distance <= eatThreshold && herb.canEatPlant(plant)) {
                    animal.changeState(new EatingState(plant));
                } else {
                    animal.moveToward(plant.getPosition(), world, deltaTime);
                }
            } else {
                // Không được biết đồ ăn toàn map. Khi đói/đói nguy hiểm thì panic-wander
                // để quét bằng vision liên tục, thay vì đứng yên hoặc lock target vô hình.
                animal.wander(world, deltaTime, AnimalState.SEARCHING_FOOD);
            }
        }
        else if (animal instanceof Carnivore) {
            Carnivore hunter = (Carnivore) animal;
            double hungerRatio = hunter.getHunger() / hunter.getMaxHunger();
            if (hungerRatio < 0.45) {
                animal.changeState(new WanderState());
                return;
            }
            Optional<DeadAnimal> corpseOpt = world.findNearestVisibleCorpse(hunter.getPosition(), hunter.getVisionRange());

            if (corpseOpt.isPresent() && corpseOpt.get().isEdible()) {
                DeadAnimal corpse = corpseOpt.get();
                double distance = hunter.getPosition().distanceTo(corpse.getPosition());
                double eatThreshold = animal.getInteractDistance() + animal.getSize() * 0.5 + corpse.getSize() * 0.5;

                if (distance <= eatThreshold) {
                    animal.changeState(new EatingState(corpse));
                } else if (distance <= hunter.getVisionRange()) {
                    hunter.moveToward(corpse.getPosition(), world, deltaTime);
                } else {
                    animal.wander(world, deltaTime, AnimalState.SEARCHING_FOOD);
                }
                return;
            }

            Optional<Animal> preyOpt = world.findBestVisiblePreyFor(hunter);
            if (preyOpt.isPresent() && preyOpt.get().isAlive()) {
                Animal prey = preyOpt.get();

                if (hunter.edgeDistanceTo(prey) <= hunter.getAttackRange()) {
                    animal.changeState(new AttackState(prey));
                } else {
                    boolean hasPackSupport = hunter.getPackCombatStrength(world) > hunter.getCombatStrength();
                    double startChaseThreshold = hasPackSupport ? config.GameConfig.HUNGER_ALERT_LEVEL : 0.85;
                    if (hungerRatio >= startChaseThreshold) {
                        animal.changeState(new ChaseState(prey));
                    } else {
                        hunter.moveToward(prey.getPosition(), world, deltaTime);
                    }
                }
            } else {
                animal.wander(world, deltaTime, AnimalState.SEARCHING_FOOD);
            }
        }
    }

    @Override
    public void exit(Animal animal) {}

    @Override
    public String getName() { return "SEARCHING_FOOD"; }
}
