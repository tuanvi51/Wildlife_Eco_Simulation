package ai.state;

import entities.animals.Animal;
import entities.animals.AnimalState;
import environment.Lake;
import geometry.Vector2;
import world.World;

public class DrinkingState implements State {
    private final Lake lake;
    private double soundCooldown = 0.0;

    public DrinkingState(Lake lake) {
        this.lake = lake;
    }

    @Override
    public void enter(Animal animal) {
        if (animal == null) return;
        animal.setVelocity(new Vector2(0, 0));
        animal.setAnimationState(AnimalState.DRINKING);
        if (lake != null && !lake.isDry()) {
            animal.rememberWaterPosition(lake.getNearestShorePoint(animal.getPosition()));
        }
        soundCooldown = 0.0;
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

        entities.Entity threat = animal.getActiveThreat(world);
        if (threat != null && threat.isAlive()) {
            animal.changeState(new FleeState(threat));
            return;
        }

        double actualWater = lake.drink(10.0 * deltaTime);
        animal.drink(actualWater * 2.0);
        animal.rememberWaterPosition(lake.getNearestShorePoint(animal.getPosition()));

        soundCooldown -= deltaTime;
        if (soundCooldown <= 0) {
            util.SoundManager.playSFX(util.SoundManager.SoundType.DRINKING_WATER, animal, 0.35);
            soundCooldown = 1.8 + Math.random() * 0.8; // Nhịp uống nước từ 1.8 - 2.6s
        }

        if (animal.getThirst() <= 0) {
            animal.changeState(new WanderState());
        }
    }

    @Override
    public void triggerSoundOnSelection(Animal animal) {
        util.SoundManager.playSFX(util.SoundManager.SoundType.DRINKING_WATER, animal, 0.35);
        soundCooldown = 1.8 + Math.random() * 0.8;
    }

    @Override
    public void exit(Animal animal) {}

    @Override
    public String getName() { return "DRINKING"; }
}
