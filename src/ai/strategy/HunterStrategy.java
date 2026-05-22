package ai.strategy;

import ai.state.AttackState;
import ai.state.ChaseState;
import ai.state.RestState;
import ai.state.State;
import entities.animals.Animal;
import entities.animals.Herbivore;
import world.World;
import java.util.Optional;

public class HunterStrategy extends BaseStrategy {

    @Override
    public void apply(Animal animal, World world, double deltaTime) {
        if (animal == null || world == null || !animal.isAlive()) return;

        // [BẢN NĂNG TỰ VỆ]: Sói là dã thú, quét xem có kẻ nào dám áp sát không
        Optional<Herbivore> threatOpt = world.findNearestPrey(animal.getPosition());
        
        if (threatOpt.isPresent()) {
            Herbivore threat = threatOpt.get();
            double distance = animal.getPosition().distanceTo(threat.getPosition());

            // Vùng đe dọa = Gấp 2 lần tầm cắn (Khoảng 120 pixel đối với Sói)
            // Kẻ nào lọt vào vòng này, Sói sẽ cắn luôn không cần suy nghĩ!
            if (distance <= animal.getAttackRange() * 2.0) {
                State currentState = animal.getCurrentState();
                
                // Nếu đang kiệt sức nằm thở dốc thì đành chịu trận một lúc
                if (currentState instanceof RestState) {
                    super.apply(animal, world, deltaTime);
                    return;
                }
                
                // Nếu đang không đánh nhau, lập tức lao vào cắn trả!
                if (!(currentState instanceof ChaseState) && !(currentState instanceof AttackState)) {
                    animal.changeState(new ChaseState(threat));
                }
                
                // [LỆNH RETURN SỐNG CÒN]: Khóa UtilityAI lại!
                // Đang bị Voi đánh thì dẹp hết chuyện ăn uống đi dạo sang một bên.
                return; 
            }
        }

        // Nếu an toàn, hoạt động theo hệ thống AI bình thường (đói thì đi săn, khát uống nước)
        super.apply(animal, world, deltaTime);
    }

    @Override
    public String getName() { return "Defensive Hunter Strategy"; }
}