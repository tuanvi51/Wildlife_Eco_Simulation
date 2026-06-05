package ai.state;

import entities.animals.Animal;
import entities.animals.AnimalState;
import entities.animals.Herbivore;
import entities.animals.Carnivore;
import entities.animals.DeadAnimal;
import entities.plants.Plant;
import geometry.Vector2;
import world.World;
import util.GameLogger;

public class EatingState implements State {
    private Plant targetPlant;
    private DeadAnimal targetCorpse;

    public EatingState(Plant plant) {
        this.targetPlant = plant;
    }

    public EatingState(DeadAnimal corpse) {
        this.targetCorpse = corpse;
    }

    @Override
    public void enter(Animal animal) {
        if (animal != null) {
            animal.setVelocity(new Vector2(0, 0));
            animal.setAnimationState(AnimalState.EATING);
        }
    }

    @Override
    public void execute(Animal animal, World world, double deltaTime) {
        if (animal == null || world == null || deltaTime <= 0) {
            return;
        }

        animal.setVelocity(new Vector2(0, 0));
        animal.setAnimationState(AnimalState.EATING);

        // Ngừng ăn nếu bị tấn công
        entities.Entity attacker = animal.getLastAttacker();
        if (attacker != null && attacker.isAlive()) {
            animal.changeState(new FleeState(attacker));
            return;
        }

        if (animal.detectsPredatorWithinDangerRange(world)) {
            animal.changeState(new FleeState(animal.getNearestPredator(world)));
            return;
        }

        if (animal instanceof Herbivore) {
            handleHerbivoreEating((Herbivore) animal, world, deltaTime);
            return;
        }

        if (animal instanceof Carnivore) {
            handleCarnivoreEating((Carnivore) animal, world, deltaTime);
            return;
        }

        animal.changeState(new WanderState());
    }

    private void handleHerbivoreEating(Herbivore herbivore, World world, double deltaTime) {
        if (targetPlant == null || !targetPlant.isAlive()) {
            herbivore.changeState(new SearchFoodState());
            return;
        }

        if (!herbivore.canEatPlant(targetPlant)) {
            herbivore.changeState(new SearchFoodState());
            return;
        }

        double nutrition = targetPlant.harvest(20.0 * deltaTime);

        if (nutrition <= 0) {
            herbivore.changeState(new SearchFoodState());
            return;
        }

        herbivore.eat(nutrition);
        GameLogger.logEating(herbivore, nutrition);

        if (herbivore.getHunger() <= 0) {
            herbivore.changeState(new WanderState());
        }
    }

    private void handleCarnivoreEating(Carnivore carnivore, World world, double deltaTime) {
        if (targetCorpse == null || !targetCorpse.isEdible()) {
            carnivore.changeState(new SearchFoodState());
            return;
        }

        double eatRange = carnivore.getInteractDistance() + carnivore.getSize() * 0.5 + targetCorpse.getSize() * 0.5;

        if (carnivore.getPosition().distanceTo(targetCorpse.getPosition()) > eatRange) {
            carnivore.changeState(new SearchFoodState());
            return;
        }

        double meat = targetCorpse.consume(30.0 * deltaTime);

        if (meat <= 0) {
            carnivore.changeState(new SearchFoodState());
            return;
        }

        carnivore.eat(meat);
        carnivore.rest(meat * 0.5);
        GameLogger.logEating(carnivore, meat);

        if (carnivore.getHunger() <= 0) {
            carnivore.changeState(new WanderState());
        }
    }

    @Override
    public void exit(Animal animal) {
    }

    @Override
    public String getName() {
        return "EATING";
    }
}
