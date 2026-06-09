package ai.state;

import entities.animals.Animal;
import entities.animals.AnimalState;
import world.World;

import entities.animals.Deer;
import entities.animals.Rabbit;
import entities.animals.Wolf;
import entities.animals.Tiger;
import entities.animals.Elephant;
import entities.animals.Hunter;
import entities.animals.Fish;
import util.SoundManager;
import util.SoundManager.SoundType;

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
    public void triggerSoundOnSelection(Animal animal) {
        if (animal instanceof Elephant) {
            SoundManager.playSFX(SoundType.ELEPHANT_FOOTSTEP, animal);
            animal.resetFootstepTimer(0.8);
        } else if (animal instanceof Deer) {
            SoundManager.playSFX(SoundType.DEER_GALLOP, animal, 0.16);
            animal.resetFootstepTimer(1.4);
        } else if (animal instanceof Rabbit) {
            SoundManager.playSFX(SoundType.DEER_GALLOP, animal, 0.08);
            animal.resetFootstepTimer(1.7);
        } else if (animal instanceof Wolf || animal instanceof Tiger) {
            SoundManager.playSFX(SoundType.DEER_GALLOP, animal, 0.06);
            animal.resetFootstepTimer(1.3);
        } else if (animal instanceof Hunter) {
            SoundManager.playSFX(SoundType.DEER_GALLOP, animal, 0.08);
            animal.resetFootstepTimer(1.2);
        } else if (animal instanceof Fish) {
            SoundManager.playSFX(SoundType.FISH_BUBBLE, animal, 0.25);
            ((Fish) animal).resetBubbleTimer();
        }
    }

    @Override
    public void exit(Animal animal) {
        // Reset bộ đếm hoặc hướng đi nếu cần
    }

    @Override
    public String getName() { return "WANDERING"; }
}
