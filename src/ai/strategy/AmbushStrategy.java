package ai.strategy;

import ai.state.AttackState;
import ai.state.ChaseState;
import ai.state.RestState;
import ai.state.State;
import entities.animals.Animal;
import entities.animals.Herbivore;
import world.World;
import java.util.Optional;

/**
 * Chiến thuật Phục kích: Đứng im hoặc vờ đi dạo cho đến khi mồi vào cực sát
 * Thích hợp cho Báo, Cá sấu...
 */
public class AmbushStrategy extends BaseStrategy {

    @Override
    public void apply(Animal animal, World world, double deltaTime) {
        if (animal == null || world == null || !animal.isAlive()) return;

        Optional<Herbivore> preyOpt = world.findNearestVisiblePrey(animal.getPosition(), animal.getVisionRange());
        
        if (preyOpt.isPresent()) {
            Herbivore prey = preyOpt.get();
            double distance = animal.getPosition().distanceTo(prey.getPosition());

            // Vùng kích hoạt phục kích: Cực ngắn (Gấp 3 lần tầm cắn, thay vì 1x tầm nhìn như Sói)
            if (distance <= animal.getAttackRange() * 3.0) {
                State currentState = animal.getCurrentState();
                
                if (currentState instanceof RestState) {
                    super.apply(animal, world, deltaTime);
                    return;
                }
                
                // Bật mode Nước rút (Chase) hoặc cắn ngay lập tức
                if (!(currentState instanceof ChaseState) && !(currentState instanceof AttackState)) {
                    animal.changeState(new ChaseState(prey));
                }
                
                return; // Ngắt hệ thống AI cơ bản
            }
        }

        super.apply(animal, world, deltaTime);
    }

    @Override
    public String getName() { return "Ambush Predator Strategy"; }
}