package ai.state;

import entities.animals.Animal;
import entities.animals.AnimalState;
import environment.Lake;
import world.World;
import util.GameLogger;

public class SearchWaterState implements State {
    @Override
    public void enter(Animal animal) {
        if (animal != null) {
            animal.setAnimationState(AnimalState.SEARCHING_WATER);
            GameLogger.debug("Entered SearchWaterState: " + animal.getId());
        }
    }

    @Override
    public void execute(Animal animal, World world, double deltaTime) {
        var lakeOpt = world.findNearestLake(animal.getPosition());
        
        if (lakeOpt.isPresent()) {
            Lake lake = lakeOpt.get();
            if (lake.canDrinkFrom(animal.getPosition(), 2.0)) {
                animal.changeState(new DrinkingState(lake));
            } else {
                // Move toward lake - create helper method if needed
                animal.moveToward(lake.getPosition(), world, deltaTime);
            }
        } else {
            // No lake found, wander
            animal.wander(world, deltaTime);
        }
    }

    @Override
    public void exit(Animal animal) {}

    @Override
    public String getName() { return "SEARCHING_WATER"; }
}