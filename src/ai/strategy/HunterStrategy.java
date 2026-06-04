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

        // Nếu đang kiệt sức nghỉ thì để BaseStrategy xử lý hồi phục, không ép combat.
        if (currentState instanceof RestState) {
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
        if (hungerRatio >= 0.45) {
            Optional<Herbivore> preyOpt = world.findBestVisiblePreyFor(animal);
            if (preyOpt.isPresent() && preyOpt.get().isAlive()) {
                Herbivore prey = preyOpt.get();
                double distance = animal.getPosition().distanceTo(prey.getPosition());

                if (distance <= animal.getVisionRange()) {
                    if (!(currentState instanceof ChaseState) && !(currentState instanceof AttackState)) {
                        animal.changeState(new ChaseState(prey));
                    }
                    return;
                }
            }
        }

        // [RETALIATION]
        // Phần này chỉ là phản công nếu về sau có Herbivore nào thật sự gây damage cho sói.
        // Nó KHÔNG phải điều kiện để sói đi săn.
        if (animal.getLastAttacker() instanceof Herbivore) {
            Herbivore attacker = (Herbivore) animal.getLastAttacker();
            double distance = animal.getPosition().distanceTo(attacker.getPosition());

            if (attacker.isAlive() && distance <= animal.getVisionRange()) {
                if (!(currentState instanceof ChaseState) && !(currentState instanceof AttackState)) {
                    animal.changeState(new ChaseState(attacker));
                }
                return;
            }

            animal.clearLastAttacker();
        }

        super.apply(animal, world, deltaTime);
    }

    @Override
    public String getName() { return "Hunter Strategy"; }
}
