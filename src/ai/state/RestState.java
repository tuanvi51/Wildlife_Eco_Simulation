package ai.state;

import entities.animals.Animal;
import entities.animals.AnimalState;
import entities.animals.Carnivore;
import geometry.Vector2;
import world.World;

public class RestState implements State {
    @Override
    public void enter(Animal animal) {
        if (animal != null) {
            animal.setVelocity(new Vector2(0, 0));
            animal.setAnimationState(AnimalState.RESTING);
        }
    }

    @Override
    public void execute(Animal animal, World world, double deltaTime) {
        if (animal == null || world == null) return;

        // Đang nghỉ mà thấy predator thì phải bật dậy chạy ngay, không nằm chờ bị cắn.
        Carnivore predator = animal.getNearestPredator(world);
        if (predator != null) {
            animal.changeState(new FleeState(predator));
            return;
        }

        // Hồi phục cực nhanh
        animal.rest(50.0 * deltaTime); 
        animal.recoverStamina(50.0 * deltaTime); 
        
        // [FIXED] Phải đầy 90% (khớp hoàn toàn với UtilityAI ở trên) mới cho chuyển State
        if (animal.getEnergy() >= animal.getMaxEnergy() * 0.90 && animal.getStamina() >= 90.0) {
            animal.changeState(new WanderState());
        }
    }

    @Override
    public void exit(Animal animal) {}

    @Override
    public String getName() { return "RESTING"; }
}