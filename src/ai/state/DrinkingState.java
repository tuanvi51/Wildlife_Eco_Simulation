package ai.state;

import entities.animals.Animal;
import entities.animals.AnimalState;
import environment.Lake;
import geometry.Vector2;
import world.World;

public class DrinkingState implements State {
    private final Lake lake;

    public DrinkingState(Lake lake) {
        this.lake = lake;
    }

    @Override
    public void enter(Animal animal) {
        animal.setVelocity(new Vector2(0, 0));
        animal.setAnimationState(AnimalState.DRINKING);
    }

    @Override
    public void execute(Animal animal, World world, double deltaTime) {
        if (lake == null || lake.isDry()) {
            animal.changeState(new WanderState());
            return;
        }

        // FIX: Uống nước làm giảm Thirst (Độ khát giảm về 0)
        animal.drink(20.0 * deltaTime); 
        lake.drink(10.0 * deltaTime); // Trừ lượng nước của hồ (nếu hồ có dung tích)

        if (animal.detectsPredator(world)) {
            animal.changeState(new FleeState(animal.getNearestPredator(world)));
            return;
        }

        // FIX: Khát <= 0 nghĩa là đã uống no nước
        if (animal.getThirst() <= 0) {
            animal.changeState(new WanderState());
        }
    }

    @Override
    public void exit(Animal animal) {}

    @Override
    public String getName() { return "DRINKING"; }
}