package ai.state;

import entities.animals.Animal;
import entities.animals.AnimalState;
import entities.animals.Herbivore;
import entities.Entity;
import geometry.Vector2;
import world.World;

public class FleeState implements State {
    private final Entity predator;

    public FleeState(Entity predator) {
        this.predator = predator;
    }

    @Override
    public void enter(Animal animal) {
        if (animal != null) {
            animal.setAnimationState(AnimalState.FLEEING);
        }
    }

    @Override
    public void execute(Animal animal, World world, double deltaTime) {
        if (animal == null)
            return;
        if (predator == null) {
            animal.changeState(new WanderState());
            return;
        }

        double hungerRatio = animal.getHunger() / animal.getMaxHunger();
        double recklessnessMultiplier = 1.0 - (hungerRatio * 0.7);
        double safeDistance = animal.getBaseVisionRange() * 1.3 * recklessnessMultiplier;
        double exitDistance = safeDistance * 1.25; // Thêm dung sai trễ 25% chống lặp chuyển trạng thái

        if (!predator.isAlive() || animal.getPosition().distanceTo(predator.getPosition()) > exitDistance) {
            animal.changeState(new WanderState());
            return;
        }

        if (animal instanceof Herbivore) {
            Vector2 refuge = world == null
                    || animal.getMovementType() != Animal.MovementType.TERRESTRIAL
                            ? null
                            : world.findBestForestRefuge(animal, predator.getPosition(),
                                    animal.getBaseVisionRange() * 1.25).orElse(null);
            if (refuge != null) {
                animal.moveToward(refuge, world, deltaTime);
                animal.setAnimationState(AnimalState.FLEEING);
            } else {
                ((Herbivore) animal).fleeFrom(predator.getPosition(), world, deltaTime);
            }
        } else {
            animal.fleeFrom(predator.getPosition(), world, deltaTime);
        }

        // Mức tụt thể lực khi hoảng loạn
        animal.decreaseStamina(16.0 * deltaTime);

        // Hết stamina nhưng predator vẫn gần thì vẫn giữ FLEEING.
        // Nếu chuyển RestState ở đây, rabbit/deer sẽ nằm im cho wolf cắn chết.
        if (animal.getStamina() <= 0 &&
                (!predator.isAlive() || animal.getPosition().distanceTo(predator.getPosition()) > exitDistance)) {
            animal.changeState(new RestState());
        }
    }

    @Override
    public void exit(Animal animal) {
    }

    @Override
    public String getName() {
        return "FLEEING";
    }
}
