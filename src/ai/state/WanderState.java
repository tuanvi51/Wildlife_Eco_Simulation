package ai.state;

import entities.animals.Animal;
import entities.animals.AnimalState;
import world.World;

public class WanderState implements State {
    
    @Override
    public void enter(Animal animal) {
        if (animal != null) {
            // Đồng bộ Enum của Animal
            animal.setState(AnimalState.WANDERING); 
        }
    }

    @Override
    public void execute(Animal animal, World world, double deltaTime) {
        // [FIXED] Xóa TOÀN BỘ logic "if đói/khát" và "if thấy kẻ thù".
        // Những logic đó thuộc về trách nhiệm của UtilityAI và SurvivalStrategy!
        // State WANDER chỉ việc làm đúng nhiệm vụ: Cung cấp lực đẩy Lang thang.
        
        if (animal == null || world == null || !animal.isAlive()) return;
        
        // Gọi hàm wander đã được định nghĩa và xử lý vật lý bên trong Animal.java
        animal.wander(world, deltaTime);
    }

    @Override
    public void exit(Animal animal) {
        // Reset bộ đếm hoặc hướng đi nếu cần
    }

    @Override
    public String getName() { return "WANDERING"; }
}