package ai.state;

import entities.animals.Animal;
import entities.animals.AnimalState;
import entities.animals.Carnivore;
import entities.animals.DeadAnimal;
import entities.Entity;
import geometry.Vector2;
import world.World;

public class AttackState implements State {
    private final Entity target;
    private double attackCooldown = 0.0;

    public AttackState(Entity target) {
        this.target = target;
    }

    @Override
    public void enter(Animal animal) {
        animal.setVelocity(new Vector2(0, 0));
        animal.setAnimationState(AnimalState.ATTACKING);
    }

    @Override
    public void execute(Animal animal, World world, double deltaTime) {
        if (animal == null || target == null) return;

        // Target chạy thoát khỏi tầm cắn -> Đuổi theo tiếp.
        // Dùng khoảng cách mép-thân thay vì tâm-với-tâm để tránh đứng xa vẫn cắn được.
        if (animal.edgeDistanceTo(target) > animal.getAttackRange()) {
            animal.changeState(new ChaseState(target));
            return;
        }

        // Target đã bị hạ gục
        if (!target.isAlive()) {
            // [FIXED] Chỉ có thú ăn thịt (Carnivore) mới ăn xác chết sau khi hạ gục mục tiêu
            if (animal instanceof Carnivore) {
                DeadAnimal corpse = world.getCorpseOf(target);
                if (corpse != null) {
                    animal.changeState(new EatingState(corpse));
                    return;
                }
            }
            // Nếu là động vật ăn cỏ tự vệ thành công -> Quay về trạng thái an toàn
            animal.changeState(new WanderState());
            return;
        }

        // Logic tấn công theo cooldown
        attackCooldown -= deltaTime;
        if (attackCooldown <= 0) {
            animal.dealDamageTo(target);
            attackCooldown = animal.getAttackSpeed();
        }
    }

    @Override
    public void exit(Animal animal) {}

    @Override
    public String getName() { return "ATTACKING"; }
}
