package ai.state;

import entities.Entity;
import entities.animals.Animal;
import entities.animals.AnimalState;
import entities.animals.Carnivore;
import entities.animals.DeadAnimal;
import world.World;

public class ChaseState implements State {
    private final Entity prey;
    private double lostTargetTimer = 0.0;

    public ChaseState(Entity prey) {
        this.prey = prey;
    }

    public Entity getTarget() {
        return prey;
    }

    @Override
    public void enter(Animal animal) {
        animal.setAnimationState(AnimalState.CHASING);
    }

    @Override
    public void execute(Animal animal, World world, double deltaTime) {
        if (world != null) {
            java.util.Optional<Animal> threat = world.findNearestVisibleThreatFor(animal);
            if (threat.isPresent() && threat.get() != prey) {
                animal.changeState(new FleeState(threat.get()));
                return;
            }
        }

        if (animal.getEnergy() <= 0 && !animal.isSurvivalEmergency()) {
            animal.changeState(new RestState());
            return;
        }

        if (prey == null || !prey.isAlive()) {
            if (animal instanceof Carnivore && world != null && prey != null) {
                DeadAnimal corpse = world.getCorpseOf(prey);
                if (corpse == null) {
                    corpse = world.ensureCorpseOf(prey);
                }
                if (corpse != null && corpse.isEdible()) {
                    animal.changeState(new EatingState(corpse));
                    return;
                }
            }
            animal.changeState(new SearchFoodState());
            return;
        }

        if (prey instanceof Animal) {
            double hungerRatio = animal.getHunger() / animal.getMaxHunger();
            double strengthToleranceMultiplier = 1.0 + (hungerRatio * 0.5); // Càng đói càng liều, ít sợ hãi bỏ chạy hơn
            if (animal.getPackCombatStrength(world) * strengthToleranceMultiplier < ((Animal) prey).getPackCombatStrength(world)) {
                animal.changeState(new FleeState(prey));
                return;
            }
        }

        double distanceToPrey = animal.getPosition().distanceTo(prey.getPosition());
        double softLoseDistance = animal.getVisionRange() * 1.12;
        double hardLoseDistance = animal.getVisionRange() * 1.35;

        if (distanceToPrey > hardLoseDistance) {
            animal.changeState(new SearchFoodState());
            return;
        }

        if (distanceToPrey > softLoseDistance) {
            lostTargetTimer += deltaTime;
            if (lostTargetTimer >= 0.45) {
                animal.changeState(new SearchFoodState());
                return;
            }
        } else {
            lostTargetTimer = 0.0;
        }

        if (animal.edgeDistanceTo(prey) <= animal.getAttackRange()) {
            animal.changeState(new AttackState(prey));
            return;
        }

        if (animal instanceof Carnivore) {
            ((Carnivore) animal).chase(prey.getPosition(), world, deltaTime);
        } else {
            animal.moveToward(prey.getPosition(), world, deltaTime);
            animal.setAnimationState(AnimalState.CHASING);
        }

        animal.decreaseStamina(3.0 * deltaTime);
        if (animal.getStamina() <= 0) {
            animal.changeState(new RestState());
        }
    }

    @Override
    public void exit(Animal animal) {}

    @Override
    public String getName() { return "CHASING"; }
}
