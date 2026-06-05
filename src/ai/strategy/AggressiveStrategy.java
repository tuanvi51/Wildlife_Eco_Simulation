package ai.strategy;

import ai.behavior.UtilityAI;
import ai.state.*;
import entities.animals.Animal;
import entities.animals.Carnivore;
import world.World;
import java.util.Optional;

public class AggressiveStrategy extends BaseStrategy {
    @Override
    public void apply(Animal animal, World world, double deltaTime) {
        if (animal == null || world == null || !animal.isAlive())
            return;

        // Bù trừ khóa nhu cầu
        if (animal.getHunger() <= animal.getMaxHunger() * 0.05 && "FOOD_CHAIN".equals(lockedChain))
            lockedChain = "";
        if (animal.getThirst() <= animal.getMaxThirst() * 0.05 && "WATER_CHAIN".equals(lockedChain))
            lockedChain = "";
        boolean isSleepPhase = (world.isNight() && !animal.isNocturnal()) || (!world.isNight() && animal.isNocturnal());
        boolean isExhausted = animal.getStamina() < 50.0;

        if (animal.getEnergy() >= animal.getMaxEnergy() * 0.95 && animal.getStamina() >= 95.0 && "REST_CHAIN".equals(lockedChain)) {
            lockedChain = "";
        }

        // Giải phóng REST_CHAIN khi kết thúc pha ngủ sinh học (nếu không bị kiệt thể lực)
        if (!isSleepPhase && !isExhausted && "REST_CHAIN".equals(lockedChain)) {
            lockedChain = "";
        }

        UtilityAI.UtilityScore bestScore = UtilityAI.evaluateActions(animal, world, lockedChain);

        // CƠ CHẾ LIỀU LĨNH (Bold/Aggressive): Phớt lờ trốn chạy nếu sói/predator còn ở
        // xa (chỉ áp dụng khi chưa bắt đầu chạy trốn và không có kẻ tấn công trực tiếp)
        boolean isFleeing = "FLEE_CHAIN".equals(lockedChain);
        if (bestScore.bestAction == UtilityAI.Action.FLEE_DANGER && !isFleeing) {
            Animal activeAttacker = animal.getLastAttacker() instanceof Animal ? (Animal) animal.getLastAttacker() : animal.getChasingOrAttackingPredator(world);
            if (activeAttacker == null || !activeAttacker.isAlive()) {
                Optional<Carnivore> predatorOpt = world.findNearestVisiblePredator(animal.getPosition(),
                        animal.getVisionRange());
                if (predatorOpt.isPresent()) {
                    double distance = animal.getPosition().distanceTo(predatorOpt.get().getPosition());
                    double immediateThreatRange = Math.max(45.0,
                            animal.getBodyRadius() + predatorOpt.get().getBodyRadius() + 15.0);
                    if (distance > immediateThreatRange) {
                        // Bỏ qua sợ hãi và tập trung kiếm ăn hoặc uống nước
                        double hungerRatio = animal.getHunger() / animal.getMaxHunger();
                        double thirstRatio = animal.getThirst() / animal.getMaxThirst();

                        if (thirstRatio > hungerRatio && thirstRatio >= 0.5) {
                            bestScore = new UtilityAI.UtilityScore(UtilityAI.Action.SEEK_WATER, 4000.0);
                        } else {
                            bestScore = new UtilityAI.UtilityScore(UtilityAI.Action.SEEK_FOOD, 4000.0);
                        }
                    }
                }
            }
        }

        State currentState = animal.getCurrentState();
        switch (bestScore.bestAction) {
            case CHASE_FOOD:
            case SEEK_FOOD:
            case EAT:
                lockedChain = "FOOD_CHAIN";
                handleTransition(animal, currentState, "FOOD_CHAIN", new SearchFoodState());
                break;

            case SEEK_WATER:
            case DRINK:
                lockedChain = "WATER_CHAIN";
                handleTransition(animal, currentState, "WATER_CHAIN", new SearchWaterState());
                break;

            case SLEEP:
                lockedChain = "REST_CHAIN";
                handleTransition(animal, currentState, "REST_CHAIN", new RestState());
                break;

            case FLEE_DANGER:
                lockedChain = "FLEE_CHAIN";
                if (!isStateInChain(currentState, "FLEE_CHAIN")) {
                    Animal threat = animal.getLastAttacker() instanceof Animal ? (Animal) animal.getLastAttacker() : animal.getChasingOrAttackingPredator(world);
                    if (threat != null && threat.isAlive()) {
                        animal.changeState(new FleeState(threat));
                    } else {
                        Optional<Carnivore> predatorOpt = world.findNearestVisiblePredator(animal.getPosition(),
                                animal.getVisionRange());
                        if (predatorOpt.isPresent()) {
                            animal.changeState(new FleeState(predatorOpt.get()));
                        }
                    }
                }
                break;

            case WANDER:
            default:
                lockedChain = "";
                handleTransition(animal, currentState, "WANDER_CHAIN", new WanderState());
                break;
        }
    }

    @Override
    public String getName() {
        return "Aggressive/Reckless Strategy";
    }
}
