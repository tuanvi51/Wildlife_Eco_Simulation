package ai.state;

import entities.animals.Animal;
import entities.animals.AnimalState;
import environment.Lake;
import geometry.Vector2;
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
        if (animal == null || world == null) return;

        var lakeOpt = world.findNearestVisibleLake(animal.getPosition(), animal.getVisionRange());

        if (lakeOpt.isPresent()) {
            Lake lake = lakeOpt.get();
            animal.rememberWaterPosition(lake.getNearestShorePoint(animal.getPosition()));

            double drinkRange = animal.getSize() + 5.0;

            if (lake.canDrinkFrom(animal.getPosition(), drinkRange)) {
                animal.changeState(new DrinkingState(lake));
                return;
            }

            Vector2 shorePoint = lake.getNearestShorePoint(animal.getPosition());
            Vector2 dirFromLake = shorePoint.subtract(lake.getPosition()).normalize();
            Vector2 safeDrinkPoint = shorePoint.add(
                dirFromLake.scale(animal.getSize() + 3.0)
            );

            animal.moveToward(safeDrinkPoint, world, deltaTime);
            return;
        }

        Vector2 rememberedWater = animal.getKnownWaterPosition();
        if (rememberedWater != null) {
            if (animal.getPosition().distanceTo(rememberedWater) <= animal.getVisionRange() * 0.25) {
                animal.clearKnownWaterPosition();
            } else {
                animal.moveToward(rememberedWater, world, deltaTime);
                return;
            }
        }

        // Không thấy hồ và chưa từng nhớ hồ: panic search bằng wander nhanh hơn.
        animal.wander(world, deltaTime, AnimalState.SEARCHING_WATER);
    }

    @Override
    public void exit(Animal animal) {}

    @Override
    public String getName() { return "SEARCHING_WATER"; }
}
