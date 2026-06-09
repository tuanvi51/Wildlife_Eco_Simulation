package ai.state;

import entities.animals.Animal;
import entities.animals.AnimalState;
import geometry.Vector2;
import world.World;

public class DeadState implements State {
    @Override
    public void enter(Animal animal) {
        if (animal != null) {
            animal.setVelocity(new Vector2(0, 0));
            // FIX: Đồng nhất dùng setAnimationState
            animal.setAnimationState(AnimalState.DEAD);
            util.SoundManager.playAnimalDeath(animal);
        }
    }

    @Override
    public void execute(Animal animal, World world, double deltaTime) {}

    @Override
    public void exit(Animal animal) {}

    @Override
    public String getName() { return "DEAD"; }
}
