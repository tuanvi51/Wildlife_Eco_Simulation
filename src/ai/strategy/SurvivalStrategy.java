package ai.strategy;

import entities.animals.Animal;
import world.World;

public interface SurvivalStrategy {
    void apply(Animal animal, World world, double deltaTime);
    String getName();
}
