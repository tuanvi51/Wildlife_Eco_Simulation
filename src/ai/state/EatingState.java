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
    private double soundCooldown = 0.0;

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
            soundCooldown = 0.0;
        }
    }

    @Override
    public void execute(Animal animal, World world, double deltaTime) {
        if (animal == null || world == null || deltaTime <= 0) {
            return;
        }

        animal.setVelocity(new Vector2(0, 0));
        animal.setAnimationState(AnimalState.EATING);

        entities.Entity threat = animal.getActiveThreat(world);
        if (threat != null && threat.isAlive()) {
            animal.changeState(new FleeState(threat));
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

        soundCooldown -= deltaTime;
        if (soundCooldown <= 0) {
            if (herbivore instanceof entities.animals.Fish) {
                util.SoundManager.playSFX(util.SoundManager.SoundType.FISH_BUBBLE, herbivore, 0.20);
                soundCooldown = 1.5 + Math.random() * 2.0;
            } else {
                util.SoundManager.playSFX(util.SoundManager.SoundType.RABBIT_CHEWING, herbivore, 0.35);
                soundCooldown = 1.8 + Math.random() * 0.8; // Nhịp nhai thỏ/hươu từ 1.8 - 2.6s
            }
        }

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

        soundCooldown -= deltaTime;
        if (soundCooldown <= 0) {
            if (carnivore instanceof entities.animals.Tiger) {
                util.SoundManager.playSFX(util.SoundManager.SoundType.TIGER_BITE, carnivore, 0.40);
            } else {
                util.SoundManager.playSFX(util.SoundManager.SoundType.WOLF_BITE, carnivore, 0.40);
            }
            soundCooldown = 2.0 + Math.random() * 0.8; // Nhịp xé thịt sói/hổ từ 2.0 - 2.8s
        }

        if (carnivore.getHunger() <= 0) {
            carnivore.changeState(new WanderState());
        }
    }

    @Override
    public void triggerSoundOnSelection(Animal animal) {
        if (animal instanceof entities.animals.Fish) {
            util.SoundManager.playSFX(util.SoundManager.SoundType.FISH_BUBBLE, animal, 0.25);
            ((entities.animals.Fish) animal).resetBubbleTimer();
        } else if (animal instanceof Herbivore) {
            util.SoundManager.playSFX(util.SoundManager.SoundType.RABBIT_CHEWING, animal, 0.35);
            soundCooldown = 1.8 + Math.random() * 0.8;
        } else if (animal instanceof Carnivore) {
            if (animal instanceof entities.animals.Tiger) {
                util.SoundManager.playSFX(util.SoundManager.SoundType.TIGER_BITE, animal, 0.40);
            } else {
                util.SoundManager.playSFX(util.SoundManager.SoundType.WOLF_BITE, animal, 0.40);
            }
            soundCooldown = 2.0 + Math.random() * 0.8;
        }
    }

    @Override
    public void exit(Animal animal) {}

    @Override
    public String getName() {
        return "EATING";
    }
}
