package ai.state;

import entities.animals.Animal;
import entities.animals.AnimalState;
import entities.animals.Carnivore;
import geometry.Vector2;
import world.World;

public class RestState implements State {
    private boolean initialized = false;
    private boolean biologicalSleep = false;

    @Override
    public void enter(Animal animal) {
        if (animal != null) {
            animal.setVelocity(new Vector2(0, 0));
            animal.setAnimationState(AnimalState.RESTING);
        }
        initialized = false;
    }

    @Override
    public void execute(Animal animal, World world, double deltaTime) {
        if (animal == null || world == null)
            return;

        if (!initialized) {
            biologicalSleep = (world.isNight() && !animal.isNocturnal()) || (!world.isNight() && animal.isNocturnal());
            initialized = true;
        }

        // Bừng tỉnh nếu bị đe dọa hoặc tấn công
        entities.Entity threat = animal.getActiveThreat(world);
        if (threat != null && threat.isAlive()) {
            animal.changeState(new FleeState(threat));
            return;
        }

        // Bừng tỉnh nếu đói khát khẩn cấp (tránh ngủ lịm đến chết)
        // Nhưng cần đảm bảo đã phục hồi tối thiểu stamina để không bị lặp vô hạn
        if (animal.isSurvivalEmergency() && animal.getStamina() >= 30.0) {
            animal.changeState(new WanderState());
            return;
        }

        boolean isSleepPhase = (world.isNight() && !animal.isNocturnal()) || (!world.isNight() && animal.isNocturnal());

        // Tách biệt tốc độ hồi phục giữa ngủ sinh học (chậm, tự nhiên) và ngủ do kiệt sức (nhanh)
        double recoveryRate = biologicalSleep ? 12.0 : 45.0;
        animal.rest(recoveryRate * deltaTime);
        animal.recoverStamina(recoveryRate * deltaTime);

        // Hồi máu nhanh khi ngủ bình yên (không đói/khát nghiêm trọng dưới 50%)
        if (animal.getHunger() < animal.getMaxHunger() * 0.50 && animal.getThirst() < animal.getMaxThirst() * 0.50) {
            animal.heal(12.0 * deltaTime);
        }

        boolean shouldWakeUp = false;

        if (biologicalSleep) {
            // Ngủ sinh học: Thức dậy khi kết thúc pha ngủ sinh học và không kiệt thể lực (stamina >= 50.0)
            boolean isExhausted = animal.getStamina() < 50.0;
            if (!isSleepPhase && !isExhausted) {
                shouldWakeUp = true;
            }
        } else {
            // Ngủ do kiệt sức (nap): Chỉ thức dậy khi nạp đầy năng lượng & thể lực
            if (animal.getEnergy() >= animal.getMaxEnergy() * 0.95 && animal.getStamina() >= 95.0) {
                shouldWakeUp = true;
            }
        }

        if (shouldWakeUp) {
            animal.changeState(new WanderState());
        }
    }

    @Override
    public void exit(Animal animal) {
    }

    @Override
    public String getName() {
        return "RESTING";
    }
}
