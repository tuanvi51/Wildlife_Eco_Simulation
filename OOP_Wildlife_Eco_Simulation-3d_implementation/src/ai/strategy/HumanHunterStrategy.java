package ai.strategy;

import ai.state.*;
import entities.Entity;
import entities.animals.Animal;
import world.World;

public class HumanHunterStrategy extends BaseStrategy {
    @Override
    public void apply(Animal animal, World world, double deltaTime) {
        if (animal == null || world == null || !animal.isAlive()) return;

        State currentState = animal.getCurrentState();

        if (currentState instanceof RestState) {
            super.apply(animal, world, deltaTime);
            return;
        }

        // Thợ săn lùng sục mọi loài động vật (cả ăn thịt lẫn ăn cỏ) trừ đồng loại người
        double bestDist = Double.MAX_VALUE;
        Animal targetPrey = null;
        for (Animal other : world.getAnimals()) {
            if (other == animal || !other.isAlive() || other instanceof entities.animals.Hunter) continue;
            if (animal.getFamilyCombatStrength() < other.getCombatStrength()) continue;
            double dist = animal.getPosition().distanceTo(other.getPosition());
            if (dist <= animal.getVisionRange() && dist < bestDist) {
                bestDist = dist;
                targetPrey = other;
            }
        }

        if (targetPrey != null) {
            Entity currentTarget = null;
            if (currentState instanceof ChaseState) {
                currentTarget = ((ChaseState) currentState).getTarget();
            } else if (currentState instanceof AttackState) {
                currentTarget = ((AttackState) currentState).getTarget();
            }

            if (animal.edgeDistanceTo(targetPrey) <= animal.getAttackRange()) {
                if (!(currentState instanceof AttackState) || currentTarget != targetPrey) {
                    animal.changeState(new AttackState(targetPrey));
                }
            } else if (!(currentState instanceof ChaseState) || currentTarget != targetPrey) {
                animal.changeState(new ChaseState(targetPrey));
            }
            return;
        }

        super.apply(animal, world, deltaTime);
    }

    @Override
    public String getName() { return "Human Hunter Strategy"; }
}
