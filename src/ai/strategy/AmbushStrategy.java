package ai.strategy;

import ai.state.AttackState;
import ai.state.ChaseState;
import ai.state.RestState;
import ai.state.SearchFoodState;
import ai.state.State;
import entities.animals.Animal;
import entities.animals.Herbivore;
import world.World;
import java.util.Optional;

/**
 * Chiến thuật Phục kích: Đứng im hoặc vờ đi dạo cho đến khi mồi vào cực sát
 * Thích hợp cho Báo, Cá sấu...
 */
public class AmbushStrategy extends BaseStrategy {

    @Override
    public void apply(Animal animal, World world, double deltaTime) {
        if (animal == null || world == null || !animal.isAlive()) return;

        double hungerRatio = animal.getHunger() / animal.getMaxHunger();
        if (hungerRatio >= config.GameConfig.HUNGER_ALERT_LEVEL) {
            Optional<Animal> preyOpt = world.findBestVisiblePreyFor(animal);

            if (preyOpt.isPresent()) {
                Animal prey = preyOpt.get();
                double strengthToleranceMultiplier = 1.0 + (hungerRatio * 0.5); // Càng đói càng liều lĩnh
                if (animal.getPackCombatStrength(world) * strengthToleranceMultiplier >= prey.getPackCombatStrength(world)) {
                    double distance = animal.getPosition().distanceTo(prey.getPosition());

                    // Vùng kích hoạt phục kích: Cực ngắn (Gấp 3 lần tầm cắn)
                    if (distance <= animal.getAttackRange() * 3.0) {
                        State currentState = animal.getCurrentState();

                        if (currentState instanceof RestState || isStateInChain(currentState, "WATER_CHAIN")) {
                            super.apply(animal, world, deltaTime);
                            return;
                        }

                        boolean hasPackSupport = animal.getPackCombatStrength(world) > animal.getCombatStrength();
                        double startChaseThreshold = hasPackSupport ? config.GameConfig.HUNGER_ALERT_LEVEL : 0.85;
                        if (hungerRatio >= startChaseThreshold) {
                            if (!(currentState instanceof ChaseState) && !(currentState instanceof AttackState)) {
                                animal.changeState(new ChaseState(prey));
                            }
                        } else {
                            if (!(currentState instanceof SearchFoodState) && !(currentState instanceof AttackState) && !(currentState instanceof ChaseState)) {
                                animal.changeState(new SearchFoodState());
                            }
                        }
                        return; // Ngắt hệ thống AI cơ bản
                    }
                }
            }
        }

        // [RETALIATION]
        // Phản công bất kỳ kẻ tấn công nào trong tầm nhìn hoặc đang rượt đuổi mình (chỉ khi mình mạnh hơn/bằng)
        State currentState = animal.getCurrentState();
        Animal attacker = animal.getLastAttacker() instanceof Animal ? (Animal) animal.getLastAttacker() : animal.getChasingOrAttackingPredator(world);
        if (attacker != null && !(currentState instanceof RestState)) {
            double distance = animal.getPosition().distanceTo(attacker.getPosition());

            if (attacker.isAlive() && distance <= animal.getVisionRange()) {
                if (animal.getPackCombatStrength(world) >= attacker.getPackCombatStrength(world)) {
                    if (!(currentState instanceof ChaseState) && !(currentState instanceof AttackState)) {
                        animal.changeState(new ChaseState(attacker));
                    }
                    return;
                }
            }
            if (animal.getLastAttacker() != null) animal.clearLastAttacker();
        }

        super.apply(animal, world, deltaTime);
    }

    @Override
    public String getName() { return "Ambush Predator Strategy"; }
}
