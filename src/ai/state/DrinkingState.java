package ai.state;

import entities.animals.Animal;
import entities.animals.AnimalState;
import environment.Lake;
import geometry.Vector2;
import world.World;

public class DrinkingState implements State {
    private final Lake lake;

    public DrinkingState(Lake lake) {
        this.lake = lake;
    }

    @Override
    public void enter(Animal animal) {
        if (animal == null)
            return;
        animal.setVelocity(new Vector2(0, 0));
        animal.setAnimationState(AnimalState.DRINKING);
        if (lake != null && !lake.isDry()) {
            animal.rememberWaterPosition(lake.getNearestShorePoint(animal.getPosition()));
        }
    }

    @Override
    public void execute(Animal animal, World world, double deltaTime) {
        if (lake == null || lake.isDry()) {
            animal.changeState(new WanderState());
            return;
        }

        double drinkRange = animal.getSize() + 5.0;

        if (!lake.canDrinkFrom(animal.getPosition(), drinkRange)) {
            animal.changeState(new SearchWaterState());
            return;
        }

        // Ngừng uống nước nếu bị tấn công
        entities.Entity attacker = animal.getLastAttacker();
        if (attacker != null && attacker.isAlive()) {
            animal.changeState(new FleeState(attacker));
            return;
        }

        if (animal.detectsPredatorWithinDangerRange(world)) {
            animal.changeState(new FleeState(animal.getNearestPredator(world)));
            return;
        }

        double actualWater = lake.drink(10.0 * deltaTime);
        animal.drink(actualWater * 2.0);
        animal.rememberWaterPosition(lake.getNearestShorePoint(animal.getPosition()));

        if (animal.getThirst() <= 0) {
            animal.changeState(new WanderState());
        }
    }

    @Override
    public void exit(Animal animal) {
    }

    @Override
    public String getName() {
        return "DRINKING";
    }
}
