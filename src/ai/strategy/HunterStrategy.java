package ai.strategy;

import ai.state.AttackState;
import ai.state.ChaseState;
import ai.state.EatingState;
import ai.state.RestState;
import ai.state.SearchFoodState;
import ai.state.State;
import config.GameConfig;
import entities.animals.Animal;
import entities.animals.Herbivore;
import world.World;
import java.util.Optional;

public class HunterStrategy extends BaseStrategy {

    @Override
    public void apply(Animal animal, World world, double deltaTime) {
        if (animal == null || world == null || !animal.isAlive()) return;

        State currentState = animal.getCurrentState();

        // Nếu đang kiệt sức nghỉ hoặc đang tìm nước/uống nước thì để BaseStrategy xử lý nhu cầu, không ép combat.
        if (currentState instanceof RestState || isStateInChain(currentState, "WATER_CHAIN")) {
            super.apply(animal, world, deltaTime);
            return;
        }

        if (currentState instanceof EatingState || currentState instanceof SearchFoodState) {
            super.apply(animal, world, deltaTime);
            return;
        }

        // [PREDATOR HUNTING]
        // Sói đói thì CHỦ ĐỘNG săn Herbivore. Không cần Herbivore đánh trước.
        double hungerRatio = animal.getHunger() / animal.getMaxHunger();
        if (hungerRatio >= GameConfig.HUNGER_ALERT_LEVEL) {
            Optional<Animal> preyOpt = world.findBestVisiblePreyFor(animal);
            if (preyOpt.isPresent() && preyOpt.get().isAlive()) {
                Animal prey = preyOpt.get();
                double strengthToleranceMultiplier = 1.0 + (hungerRatio * 0.5); // Càng đói càng liều lĩnh
                if (animal.getPackCombatStrength(world) * strengthToleranceMultiplier >= prey.getPackCombatStrength(world)) {
                    double distance = animal.getPosition().distanceTo(prey.getPosition());

                    if (distance <= animal.getVisionRange()) {
                        boolean hasPackSupport = animal.getPackCombatStrength(world) > animal.getCombatStrength();
                        double startChaseThreshold = hasPackSupport ? GameConfig.HUNGER_ALERT_LEVEL : 0.85;
                        if (hungerRatio >= startChaseThreshold) {
                            if (!(currentState instanceof ChaseState) && !(currentState instanceof AttackState)) {
                                animal.changeState(new ChaseState(prey));
                            }
                        } else {
                            if (!(currentState instanceof SearchFoodState) && !(currentState instanceof AttackState) && !(currentState instanceof ChaseState)) {
                                animal.changeState(new SearchFoodState());
                            }
                        }
                        return;
                    }
                }
            }
        }

        // [RETALIATION]
        // Phản công bất kỳ kẻ tấn công nào trong tầm nhìn hoặc đang rượt đuổi mình (chỉ khi mình mạnh hơn/bằng)
        Animal attacker = animal.getLastAttacker() instanceof Animal ? (Animal) animal.getLastAttacker() : animal.getChasingOrAttackingPredator(world);
        if (attacker != null) {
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
    public String getName() { return "Hunter Strategy"; }
}
