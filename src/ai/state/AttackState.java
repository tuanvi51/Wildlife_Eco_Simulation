package ai.state;

import entities.Entity;
import entities.animals.Animal;
import entities.animals.AnimalState;
import entities.animals.Carnivore;
import entities.animals.DeadAnimal;
import geometry.Vector2;
import world.World;

public class AttackState implements State {
    private final Entity target;

    public AttackState(Entity target) {
        this.target = target;
    }

    public Entity getTarget() {
        return target;
    }

    @Override
    public void enter(Animal animal) {
        animal.setVelocity(new Vector2(0, 0));
        animal.setAnimationState(AnimalState.ATTACKING);
    }

    @Override
    public void execute(Animal animal, World world, double deltaTime) {
        if (animal == null || target == null)
            return;

        // Hủy tấn công nếu bị đe dọa bởi kẻ khác (không phải mục tiêu đang đánh)
        entities.Entity threat = animal.getActiveThreat(world);
        if (threat != null && threat != target && threat.isAlive()) {
            animal.changeState(new FleeState(threat));
            return;
        }

        if (animal.getFamilyAttackDamage() <= 0) {
            animal.changeState(new WanderState());
            return;
        }

        if (animal.getEnergy() <= 0 && !animal.isSurvivalEmergency()) {
            animal.changeState(new RestState());
            return;
        }

        if (!target.isAlive()) {
            handleDefeatedTarget(animal, world);
            return;
        }

        if (target instanceof Animal) {
            double hungerRatio = animal.getHunger() / animal.getMaxHunger();
            double strengthToleranceMultiplier = 1.0 + (hungerRatio * 0.5); // Càng đói càng liều, ít sợ hãi bỏ chạy hơn
            if (animal.getPackCombatStrength(world) * strengthToleranceMultiplier < ((Animal) target)
                    .getPackCombatStrength(world)) {
                animal.changeState(new FleeState(target));
                return;
            }
        }

        if (animal.edgeDistanceTo(target) > animal.getAttackRange()) {
            animal.changeState(new ChaseState(target));
            return;
        }

        double currentCooldown = animal.getAttackCooldown();
        if (currentCooldown <= 0) {
            animal.dealDamageTo(target);
            animal.setAttackCooldown(animal.getAttackSpeed());

            if (!target.isAlive()) {
                handleDefeatedTarget(animal, world);
            }
        }
    }

    private void handleDefeatedTarget(Animal animal, World world) {
        if (animal instanceof Carnivore && world != null) {
            DeadAnimal corpse = world.ensureCorpseOf(target);
            if (corpse != null && corpse.isEdible()) {
                animal.changeState(new EatingState(corpse));
                return;
            }
        }
        animal.changeState(new WanderState());
    }

    @Override
    public void exit(Animal animal) {
    }

    @Override
    public String getName() {
        return "ATTACKING";
    }
}
