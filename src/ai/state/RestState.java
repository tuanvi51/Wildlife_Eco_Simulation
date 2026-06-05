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
        if (animal == null || world == null)
            return;

        // Bừng tỉnh nếu bị tấn công
        entities.Entity attacker = animal.getLastAttacker();
        if (attacker != null && attacker.isAlive()) {
            animal.changeState(new FleeState(attacker));
            return;
        }

        // Đang nghỉ mà thấy predator thì phải bật dậy chạy ngay, không nằm chờ bị cắn.
        if (animal.detectsPredatorWithinDangerRange(world)) {
            Carnivore predator = animal.getNearestPredator(world);
            if (predator != null) {
                animal.changeState(new FleeState(predator));
                return;
            }
        }

        // Bừng tỉnh nếu đói khát khẩn cấp (tránh ngủ lịm đến chết)
        if (animal.isSurvivalEmergency()) {
            animal.changeState(new WanderState());
            return;
        }

        // Hồi phục cực nhanh
        animal.rest(50.0 * deltaTime);
        animal.recoverStamina(50.0 * deltaTime);

        // Hồi máu nhanh khi ngủ bình yên (không đói/khát nghiêm trọng dưới 50%)
        if (animal.getHunger() < animal.getMaxHunger() * 0.50 && animal.getThirst() < animal.getMaxThirst() * 0.50) {
            animal.heal(12.0 * deltaTime);
        }

        // Thức dậy khi pha ngủ kết thúc (nếu không bị kiệt thể lực), hoặc khi đã đầy
        // năng lượng (>= 95%)
        boolean isSleepPhase = (world.isNight() && !animal.isNocturnal()) || (!world.isNight() && animal.isNocturnal());
        boolean isExhausted = animal.getStamina() < 50.0;
        if ((!isSleepPhase && !isExhausted)
                || (animal.getEnergy() >= animal.getMaxEnergy() * 0.95 && animal.getStamina() >= 95.0)) {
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
