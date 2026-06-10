package ai.state;

import entities.animals.Animal;
import world.World;

public interface State {
    void enter(Animal animal);
    void execute(Animal animal, World world, double deltaTime);
    void exit(Animal animal);
    String getName();
    default void triggerSoundOnSelection(Animal animal) {}
}
