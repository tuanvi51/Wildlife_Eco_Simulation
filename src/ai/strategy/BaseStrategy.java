package ai.strategy;

import ai.behavior.UtilityAI;
import ai.state.*;
import entities.animals.Animal;
import entities.animals.Carnivore;
import world.World;
import java.util.Optional;

public abstract class BaseStrategy implements SurvivalStrategy {
    protected String lockedChain = "";

    @Override
    public void apply(Animal animal, World world, double deltaTime) {
        if (animal == null || world == null || !animal.isAlive())
            return;

        // [FIXED] DUNG SAI 5% (0.05): Bù trừ hoàn toàn độ hao hụt dấu phẩy động mỗi
        // frame.
        // Ăn uống được 95% bình là tự động mở khóa bộ não để ưu tiên nhu cầu khác!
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

    protected void handleTransition(Animal animal, State currentState, String targetChain, State defaultState) {
        boolean isInChain = isStateInChain(currentState, targetChain);
        if (!isInChain) {
            animal.changeState(defaultState);
        }
    }

    protected boolean isStateInChain(State state, String chain) {
        if (state == null)
            return false;
        String name = state.getName().toUpperCase();

        if ("FOOD_CHAIN".equals(chain)) {
            return name.contains("FOOD") || name.contains("EAT") || name.contains("CHASE") || name.contains("ATTACK")
                    || name.contains("HUNT");
        }
        if ("WATER_CHAIN".equals(chain)) {
            return name.contains("WATER") || name.contains("DRINK");
        }
        if ("REST_CHAIN".equals(chain)) {
            return name.contains("REST") || name.contains("SLEEP");
        }
        if ("FLEE_CHAIN".equals(chain)) {
            return name.contains("FLEE");
        }
        if ("WANDER_CHAIN".equals(chain)) {
            return name.contains("WANDER") || name.contains("IDLE");
        }
        return false;
    }
}
