package ai.behavior;

import entities.animals.Animal;
import entities.animals.Carnivore;
import entities.animals.Herbivore;
import entities.animals.DeadAnimal;
import entities.plants.Plant;
import environment.Lake;
import world.World;
import config.GameConfig;
import java.util.Optional;

public class UtilityAI {

    public enum Action {
        SLEEP, DRINK, EAT, FLEE_DANGER, CHASE_FOOD, SEEK_FOOD, SEEK_WATER, WANDER
    }

    public static class UtilityScore {
        public Action bestAction;
        public double score;

        public UtilityScore(Action action, double score) {
            this.bestAction = action;
            this.score = score;
        }
    }

    public static UtilityScore evaluateActions(Animal animal, World world, String lockedChain) {
        if (animal == null || world == null)
            return new UtilityScore(Action.WANDER, 0);

        double sleepScore = calculateSleepScore(animal, world, lockedChain);
        double drinkScore = calculateDrinkScore(animal, world, lockedChain);
        double eatScore = calculateEatScore(animal, world, lockedChain);
        double fleeScore = calculateFleeScore(animal, world, lockedChain);
        double chaseScore = calculateChaseScore(animal, world, lockedChain);
        double seekFoodScore = calculateSeekFoodScore(animal, world, lockedChain);
        double seekWaterScore = calculateSeekWaterScore(animal, world, lockedChain);

        if (fleeScore > 0) {
            return new UtilityScore(Action.FLEE_DANGER, fleeScore);
        }

        if (sleepScore >= 6000) {
            return new UtilityScore(Action.SLEEP, sleepScore);
        }

        double lockBonus = 2000.0;

        if ("FOOD_CHAIN".equals(lockedChain)) {
            if (eatScore > 0)
                eatScore += lockBonus;
            if (chaseScore > 0)
                chaseScore += lockBonus;
            if (seekFoodScore > 0)
                seekFoodScore += lockBonus;
        } else if ("WATER_CHAIN".equals(lockedChain)) {
            if (drinkScore > 0)
                drinkScore += lockBonus;
            if (seekWaterScore > 0)
                seekWaterScore += lockBonus;
        } else if ("REST_CHAIN".equals(lockedChain)) {
            if (sleepScore > 0)
                sleepScore += lockBonus;
        }

        Action bestAction = Action.WANDER;
        double highestScore = 0;

        if (fleeScore > highestScore) {
            highestScore = fleeScore;
            bestAction = Action.FLEE_DANGER;
        }
        if (chaseScore > highestScore) {
            highestScore = chaseScore;
            bestAction = Action.CHASE_FOOD;
        }
        if (eatScore > highestScore) {
            highestScore = eatScore;
            bestAction = Action.EAT;
        }
        if (drinkScore > highestScore) {
            highestScore = drinkScore;
            bestAction = Action.DRINK;
        }
        if (sleepScore > highestScore) {
            highestScore = sleepScore;
            bestAction = Action.SLEEP;
        }
        if (seekWaterScore > highestScore) {
            highestScore = seekWaterScore;
            bestAction = Action.SEEK_WATER;
        }
        if (seekFoodScore > highestScore) {
            highestScore = seekFoodScore;
            bestAction = Action.SEEK_FOOD;
        }

        return new UtilityScore(bestAction, highestScore);
    }

    private static double calculateFleeScore(Animal animal, World world, String lockedChain) {
        // Fearless animals never flee
        if (animal.isFearless())
            return 0;

        double hungerRatio = animal.getHunger() / animal.getMaxHunger();
        double recklessnessMultiplier = 1.0 - (hungerRatio * 0.7); // Càng đói càng liều, khoảng cách sợ hãi thu hẹp lại

        entities.Entity attacker = animal.getLastAttacker() != null ? animal.getLastAttacker() : animal.getChasingOrAttackingPredator(world);
        boolean isFleeing = animal.getCurrentState() != null && "FLEEING".equals(animal.getCurrentState().getName());

        if (attacker != null) {
            if (attacker.isAlive()) {
                // Predator only flees from stronger attacker
                if (!animal.isPredator() || !(attacker instanceof Animal) || 
                    animal.getPackCombatStrength(world) < ((Animal) attacker).getPackCombatStrength(world)) {
                    double distance = animal.getPosition().distanceTo(attacker.getPosition());
                    double safeDistance = animal.getBaseVisionRange() * 1.3 * recklessnessMultiplier;
                    if (isFleeing) {
                        safeDistance *= 1.25; // Hysteresis to match FleeState exit distance
                    }
                    if (distance <= safeDistance) {
                        return 5000.0;
                    }
                }
            }
        }

        // For predators, only flee from STRONGER predators
        if (animal.isPredator()) {
            Optional<Carnivore> predatorOpt = world.findNearestVisiblePredator(animal.getPosition(),
                    animal.getVisionRange());
            if (predatorOpt.isPresent()) {
                Carnivore predator = predatorOpt.get();
                if (animal.getPackCombatStrength(world) < predator.getPackCombatStrength(world)) {
                    double distance = animal.getPosition().distanceTo(predator.getPosition());
                    double dangerThreshold = isFleeing ? (animal.getBaseVisionRange() * 1.3 * 1.25) : (animal.getVisionRange() * 0.55);
                    dangerThreshold *= recklessnessMultiplier;
                    if (distance <= dangerThreshold)
                        return 5000.0;
                }
            }
            return 0;
        }

        // Herbivores flee from any visible predator
        Optional<Carnivore> predatorOpt = world.findNearestVisiblePredator(animal.getPosition(),
                animal.getVisionRange());
        if (predatorOpt.isPresent()) {
            double distance = animal.getPosition().distanceTo(predatorOpt.get().getPosition());
            double dangerThreshold = isFleeing ? (animal.getBaseVisionRange() * 1.3 * 1.25) : (animal.getVisionRange() * 0.55);
            dangerThreshold *= recklessnessMultiplier;
            if (distance <= dangerThreshold)
                return 5000.0;
        }
        return 0;
    }

    private static double calculateSleepScore(Animal animal, World world, String lockedChain) {
        boolean isResting = animal.getCurrentState() != null && "RESTING".equals(animal.getCurrentState().getName());
        
        // Hysteresis: force sleep if the animal is currently resting and has not recovered at least 30% stamina
        if (isResting && animal.getStamina() < 30.0) {
            return 6000;
        }

        double hungerRatio = animal.getHunger() / animal.getMaxHunger();
        double thirstRatio = animal.getThirst() / animal.getMaxThirst();
        if (hungerRatio >= 0.90 || thirstRatio >= 0.90)
            return 0;
        if (animal.isPredator() && hungerRatio >= GameConfig.HUNGER_ALERT_LEVEL
                && world.findBestVisiblePreyFor(animal).isPresent())
            return 0;
        if (animal.getEnergy() <= 0 || animal.getStamina() <= 0)
            return 6000;

        // Tránh gián đoạn chuỗi hành vi tìm thức ăn/nước uống/chạy trốn bởi giấc ngủ sinh học
        if (!isResting && ("FOOD_CHAIN".equals(lockedChain) || "WATER_CHAIN".equals(lockedChain) || "FLEE_CHAIN".equals(lockedChain))) {
            return 0;
        }
        
        double baseScore = 0;
        if (world.isNight() && !animal.isNocturnal()) {
            baseScore += 3000.0; // Thú ăn ngày tự động muốn ngủ sâu vào ban đêm
        } else if (!world.isNight() && animal.isNocturnal()) {
            baseScore += 3000.0; // Thú ăn đêm tự động muốn ngủ sâu vào ban ngày
        }

        // Nếu đã ở trong trạng thái nghỉ ngơi, tiếp tục nghỉ cho đến khi hồi phục tốt
        if (isResting) {
            if (animal.getEnergy() < animal.getMaxEnergy() * 0.95 || animal.getStamina() < 95.0) {
                return 800 + baseScore;
            }
            return 0; // Đã hồi phục đầy đủ, phá khóa để thức dậy
        }

        double energyRatio = 1.0 - (animal.getEnergy() / animal.getMaxEnergy());
        boolean isSleepPhase = (world.isNight() && !animal.isNocturnal()) || (!world.isNight() && animal.isNocturnal());
        double threshold = isSleepPhase ? 0.3 : 0.85; // Ngủ ở pha ngủ khi < 70% energy, ở pha hoạt động chỉ ngủ khi < 15% energy
        
        if (energyRatio > threshold) {
            return energyRatio * 50 + baseScore;
        } else {
            return 0; // Chưa đủ mệt để đi ngủ
        }
    }

    private static double calculateDrinkScore(Animal animal, World world, String lockedChain) {
        double thirstRatio = animal.getThirst() / animal.getMaxThirst();
        boolean isDrinking = animal.getCurrentState() != null && "DRINKING".equals(animal.getCurrentState().getName());

        if (thirstRatio <= 0.05)
            return 0;
        if (!isDrinking && thirstRatio < GameConfig.THIRST_ALERT_LEVEL)
            return 0;

        Optional<Lake> lakeOpt = world.findNearestVisibleLake(animal.getPosition(), animal.getVisionRange());
        if (lakeOpt.isPresent()) {
            double drinkRange = animal.getSize() + 5.0;
            if (lakeOpt.get().canDrinkFrom(animal.getPosition(), drinkRange)) {
                return thirstRatio * 100;
            }
        }
        return 0;
    }

    private static double calculateEatScore(Animal animal, World world, String lockedChain) {
        double hungerRatio = animal.getHunger() / animal.getMaxHunger();
        boolean isEating = animal.getCurrentState() != null && "EATING".equals(animal.getCurrentState().getName());

        if (hungerRatio <= 0.05)
            return 0;
        if (!isEating && hungerRatio < GameConfig.HUNGER_ALERT_LEVEL)
            return 0;

        if (!animal.isPredator() && animal instanceof Herbivore) {
            Optional<Plant> plantOpt = world.findNearestVisiblePlant(animal, animal.getVisionRange());
            if (plantOpt.isPresent()) {
                Plant plant = plantOpt.get();
                double distance = animal.getPosition().distanceTo(plant.getPosition());

                // [FIXED] Đồng bộ điểm ĂN với điểm va chạm ở State
                double eatThreshold = animal.getInteractDistance() + plant.getSize() * 0.5;
                if (distance <= eatThreshold && ((Herbivore) animal).canEatPlant(plant)) {
                    return hungerRatio * 100;
                }
            }
        } else if (animal.isPredator()) {
            Optional<DeadAnimal> corpseOpt = world.findNearestVisibleCorpse(animal.getPosition(),
                    animal.getVisionRange());
            if (corpseOpt.isPresent()) {
                DeadAnimal corpse = corpseOpt.get();
                double distance = animal.getPosition().distanceTo(corpse.getPosition());
                double eatThreshold = animal.getInteractDistance() + animal.getSize() * 0.5 + corpse.getSize() * 0.5;
                if (distance <= eatThreshold) {
                    return hungerRatio * 100;
                }
            }
        }
        return 0;
    }

    private static double calculateChaseScore(Animal animal, World world, String lockedChain) {
        if (!animal.isPredator())
            return 0;
        double hungerRatio = animal.getHunger() / animal.getMaxHunger();
        boolean isEating = animal.getCurrentState() != null && 
            ("EATING".equals(animal.getCurrentState().getName()) || 
             "CHASING".equals(animal.getCurrentState().getName()) || 
             "SEARCHING_FOOD".equals(animal.getCurrentState().getName()));

        boolean hasPackSupport = animal.getPackCombatStrength(world) > animal.getCombatStrength();
        double startChaseThreshold = hasPackSupport ? GameConfig.HUNGER_ALERT_LEVEL : 0.85;
        if (!isEating && hungerRatio < startChaseThreshold)
            return 0;

        Optional<Animal> preyOpt = world.findBestVisiblePreyFor(animal);
        if (preyOpt.isPresent()) {
            Animal prey = preyOpt.get();
            double strengthToleranceMultiplier = 1.0 + (hungerRatio * 0.5); // Càng đói càng liều, săn cả mục tiêu mạnh
                                                                            // hơn
            if (animal.getPackCombatStrength(world) * strengthToleranceMultiplier < prey.getPackCombatStrength(world))
                return 0;
            double distance = animal.getPosition().distanceTo(prey.getPosition());
            if (distance <= animal.getVisionRange())
                return hungerRatio * 80;
        }
        return 0;
    }

    private static double calculateSeekFoodScore(Animal animal, World world, String lockedChain) {
        double hungerRatio = animal.getHunger() / animal.getMaxHunger();
        boolean isEating = animal.getCurrentState() != null && 
            ("EATING".equals(animal.getCurrentState().getName()) || 
             "SEARCHING_FOOD".equals(animal.getCurrentState().getName()) || 
             "CHASING".equals(animal.getCurrentState().getName()));

        if (hungerRatio <= 0.05)
            return 0;
        if (!isEating && hungerRatio < GameConfig.HUNGER_ALERT_LEVEL)
            return 0; // Đổi ngưỡng bắt đầu tìm thức ăn thành HUNGER_ALERT_LEVEL

        if (hungerRatio >= 0.90)
            return 5000.0 + hungerRatio * 1000.0;
        return hungerRatio * 40;
    }

    private static double calculateSeekWaterScore(Animal animal, World world, String lockedChain) {
        double thirstRatio = animal.getThirst() / animal.getMaxThirst();
        boolean isSeekingWater = animal.getCurrentState() != null && 
            ("DRINKING".equals(animal.getCurrentState().getName()) || 
             "SEARCHING_WATER".equals(animal.getCurrentState().getName()));

        if (thirstRatio <= 0.05)
            return 0;
        if (!isSeekingWater && thirstRatio < GameConfig.THIRST_ALERT_LEVEL)
            return 0;

        if (thirstRatio >= 0.90)
            return 5200.0 + thirstRatio * 1000.0;
        return thirstRatio * 40;
    }
}
