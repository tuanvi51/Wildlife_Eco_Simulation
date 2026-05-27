package ai.state;

import entities.animals.Animal;
import entities.animals.AnimalState;
import entities.animals.Carnivore;
import entities.Entity;
import world.World;

public class ChaseState implements State {
    private final Entity prey;

    public ChaseState(Entity prey) {
        this.prey = prey;
    }

    @Override
    public void enter(Animal animal) {
        animal.setAnimationState(AnimalState.HUNTING); 
    }

    @Override
    public void execute(Animal animal, World world, double deltaTime) {
        // [FIXED] Spatial Hysteresis: Phát hiện ở 1x tầm nhìn, nhưng mất dấu ở 1.5x tầm nhìn.
        // Tránh hiện tượng rớt target liên tục khi con mồi lấp lửng ở ranh giới.
        if (!prey.isAlive() || animal.getPosition().distanceTo(prey.getPosition()) > animal.getVisionRange() * 1.5) {
            animal.changeState(new WanderState());
            return;
        }

        // Bắt kịp mục tiêu. Dùng edge distance để attackRange là tầm cắn thật từ mép thân.
        if (animal.edgeDistanceTo(prey) <= animal.getAttackRange()) {
            animal.changeState(new AttackState(prey));
            return;
        }
        
        // ... (Phần logic chạy và giảm Stamina bên dưới giữ nguyên)

        // [FIXED] Dùng hàm chạy có nội suy bẻ lái né đá/hồ nước
        if (animal instanceof Carnivore) {
            ((Carnivore) animal).chase(prey.getPosition(), world, deltaTime);
        } else {
            animal.moveToward(prey.getPosition(), world, deltaTime);
        }
        
        // [FIXED] Sói là loài Endurance Hunter -> Trừ rất ít Stamina
        animal.decreaseStamina(3.0 * deltaTime); 
        
        // Kiệt sức phải bỏ cuộc
        if (animal.getStamina() <= 0) {
            animal.changeState(new RestState());
        }
    }

    @Override
    public void exit(Animal animal) {}

    @Override
    public String getName() { return "CHASING"; }
}