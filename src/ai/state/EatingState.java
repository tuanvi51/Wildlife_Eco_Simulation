package ai.state;

import entities.animals.Animal;
import entities.animals.AnimalState;
import entities.plants.Plant;
import entities.animals.DeadAnimal;
import world.World;

public class EatingState implements State {
    private Plant targetPlant;
    private DeadAnimal targetCorpse;

    public EatingState(Plant plant) { this.targetPlant = plant; }
    public EatingState(DeadAnimal corpse) { this.targetCorpse = corpse; }

    @Override
    public void enter(Animal animal) {
        if (animal != null) {
            animal.setVelocity(new geometry.Vector2(0, 0));
            animal.setAnimationState(AnimalState.EATING);
        }
    }

    @Override
    public void execute(Animal animal, World world, double deltaTime) {
        // [CỰC KỲ QUAN TRỌNG]: Không được tự ý check needsFood() để thoát ra!
        // Quyền quyết định thoát hay không giờ đây do UtilityAI (lockedChain) nắm giữ.
        
        if (targetPlant != null && targetPlant.isAlive()) {
            animal.eat(20.0 * deltaTime);
            targetPlant.takeDamage(20.0 * deltaTime); // Cỏ bị cắn mất máu
        } 
        else if (targetCorpse != null && targetCorpse.isEdible()) {
            animal.eat(30.0 * deltaTime);
            targetCorpse.consume(30.0 * deltaTime);
        } 
        else {
            // Chỉ khi thức ăn ĐÃ BỊ NHAI HẾT SẠCH, mới nhả ra đi dạo để AI tìm mục tiêu mới
            animal.changeState(new WanderState());
        }
    }

    @Override
    public void exit(Animal animal) {}

    @Override
    public String getName() { return "EATING"; }
}