package ai.state;

import entities.animals.Animal;
import entities.animals.AnimalState;
import geometry.Vector2;
import world.World;

public class RestState implements State {
    private boolean initialized = false;
    private boolean biologicalSleep = false;

    @Override
    public void enter(Animal animal) {
        if (animal != null) {
            animal.setVelocity(new Vector2(0, 0));
            animal.setAnimationState(AnimalState.RESTING);
        }
        initialized = false;
    }

    @Override
    public void execute(Animal animal, World world, double deltaTime) {
        if (animal == null || world == null) return;

        if (!initialized) {
            biologicalSleep = (world.isNight() && !animal.isNocturnal()) || (!world.isNight() && animal.isNocturnal());
            initialized = true;
        }

        entities.Entity threat = animal.getActiveThreat(world);
        if (threat != null && threat.isAlive()) {
            animal.changeState(new FleeState(threat));
            return;
        }

        if (animal.isSurvivalEmergency() && animal.getStamina() >= 30.0) {
            animal.changeState(new WanderState());
            return;
        }

        boolean isSleepPhase = (world.isNight() && !animal.isNocturnal()) || (!world.isNight() && animal.isNocturnal());
        double recoveryRate = biologicalSleep ? 12.0 : 45.0;
        animal.rest(recoveryRate * deltaTime);
        animal.recoverStamina(recoveryRate * deltaTime);

        if (animal.getHunger() < animal.getMaxHunger() * 0.50 && animal.getThirst() < animal.getMaxThirst() * 0.50) {
            animal.heal(12.0 * deltaTime);
        }

        boolean shouldWakeUp = false;
        if (biologicalSleep) {
            boolean isExhausted = animal.getStamina() < 50.0;
            if (!isSleepPhase && !isExhausted) {
                shouldWakeUp = true;
            }
        } else if (animal.getEnergy() >= animal.getMaxEnergy() * 0.95 && animal.getStamina() >= 95.0) {
            shouldWakeUp = true;
        }

        if (shouldWakeUp) {
            animal.changeState(new WanderState());
        }
    }

    @Override
    public void exit(Animal animal) {}

    @Override
    public String getName() { return "RESTING"; }
}
