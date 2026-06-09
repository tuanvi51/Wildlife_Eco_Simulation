package ai.strategy;

import ai.state.AttackState;
import ai.state.ChaseState;
import ai.state.RestState;
import ai.state.State;
import entities.animals.Animal;
import entities.animals.Carnivore;
import world.World;

public class PassiveStrategy extends BaseStrategy {

    @Override
    public void apply(Animal animal, World world, double deltaTime) {
        if (animal == null || world == null || !animal.isAlive()) return;

        // Herbivore "fearless" như Elephant KHÔNG chủ động gây chiến chỉ vì thấy predator.
        // Nó chỉ phản công nếu predator đã thật sự đánh nó trước đó.
        if (animal.getLastAttacker() instanceof Carnivore) {
            Carnivore attacker = (Carnivore) animal.getLastAttacker();
            double distance = animal.getPosition().distanceTo(attacker.getPosition());

            if (attacker.isAlive() && distance <= animal.getVisionRange()) {
                State currentState = animal.getCurrentState();

                if (currentState instanceof RestState) {
                    super.apply(animal, world, deltaTime);
                    return;
                }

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
    public String getName() { return "Berserk Elephant Strategy"; }
}
