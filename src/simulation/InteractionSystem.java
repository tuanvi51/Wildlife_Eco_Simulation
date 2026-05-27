package simulation;

import world.World;

public class InteractionSystem {
    public InteractionSystem() {}

    public void update(World world, double deltaTime) {
        // Interactions are now handled by specific states:
        // EatingState handles eating.
        // DrinkingState handles drinking.
    }
}
