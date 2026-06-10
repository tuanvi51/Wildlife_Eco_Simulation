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
    private double soundCooldown = 0.0;

    public ChaseState(Entity prey) {
        this.prey = prey;
    }

    public Entity getTarget() {
        return prey;
    }

    @Override
    public void enter(Animal animal) {
        animal.setAnimationState(AnimalState.CHASING);
        if (animal instanceof entities.animals.Wolf) {
            util.SoundManager.playSFX(util.SoundManager.SoundType.WOLF_HOWL, animal, 0.45);
            soundCooldown = 1.5; // Giãn cách tiếng gầm cắn đầu tiên
        } else if (animal instanceof entities.animals.Tiger) {
            util.SoundManager.playSFX(util.SoundManager.SoundType.TIGER_ROAR, animal, 0.45);
            soundCooldown = 2.2; // Giãn cách tiếng gầm cắn đầu tiên của hổ
        }
    }

    @Override
    public void execute(Animal animal, World world, double deltaTime) {
        entities.Entity threat = animal.getActiveThreat(world);
        if (threat != null && threat != prey && threat.isAlive()) {
            animal.changeState(new FleeState(threat));
            return;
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

        if (animal instanceof Carnivore && world != null) {
            java.util.Optional<DeadAnimal> corpseOpt = world.findNearestVisibleCorpse(animal.getPosition(), animal.getVisionRange());
            if (corpseOpt.isPresent() && corpseOpt.get().isEdible()) {
                DeadAnimal corpse = corpseOpt.get();
                double distToCorpse = animal.getPosition().distanceTo(corpse.getPosition());
                double eatThreshold = animal.getInteractDistance() + animal.getSize() * 0.5 + corpse.getSize() * 0.5;

                if (distToCorpse <= eatThreshold || distToCorpse <= animal.getVisionRange() * 0.5) {
                    animal.changeState(new SearchFoodState());
                    return;
                }
            }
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
            if (lostTargetTimer >= 1.5) {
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
            if (animal instanceof entities.animals.Wolf) {
                soundCooldown -= deltaTime;
                if (soundCooldown <= 0) {
                    util.SoundManager.playSFX(util.SoundManager.SoundType.WOLF_BITE, animal, 0.30);
                    soundCooldown = 1.5 + Math.random() * 0.8; // Nhịp gầm cắn từ 1.5 - 2.3s
                }
            } else if (animal instanceof entities.animals.Tiger) {
                soundCooldown -= deltaTime;
                if (soundCooldown <= 0) {
                    util.SoundManager.playSFX(util.SoundManager.SoundType.TIGER_BITE, animal, 0.30);
                    soundCooldown = 2.2 + Math.random() * 1.0; // Nhịp hổ gầm cắn từ 2.2 - 3.2s
                }
            }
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
    public void triggerSoundOnSelection(Animal animal) {
        if (animal instanceof entities.animals.Wolf) {
            util.SoundManager.playSFX(util.SoundManager.SoundType.WOLF_BITE, animal, 0.30);
            soundCooldown = 1.5 + Math.random() * 0.8;
        } else if (animal instanceof entities.animals.Tiger) {
            util.SoundManager.playSFX(util.SoundManager.SoundType.TIGER_BITE, animal, 0.30);
            soundCooldown = 2.2 + Math.random() * 1.0;
        }
    }

    @Override
    public void exit(Animal animal) {}

    @Override
    public String getName() { return "CHASING"; }
}
