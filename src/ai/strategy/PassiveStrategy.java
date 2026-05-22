package ai.strategy;

import ai.state.AttackState;
import ai.state.ChaseState;
import ai.state.RestState;
import ai.state.State;
import entities.animals.Animal;
import entities.animals.Carnivore;
import world.World;
import java.util.Optional;

public class PassiveStrategy extends BaseStrategy {

    @Override
    public void apply(Animal animal, World world, double deltaTime) {
        if (animal == null || world == null || !animal.isAlive()) return;

        // BERSERK MODE: Radar dò tìm thú ăn thịt (Sói)
        Optional<Carnivore> predatorOpt = world.findNearestPredator(animal.getPosition());
        
        if (predatorOpt.isPresent()) {
            Carnivore predator = predatorOpt.get();
            double distance = animal.getPosition().distanceTo(predator.getPosition());

            // Nếu Sói dám bước vào vùng cấm (40% tầm nhìn của Voi)
            if (distance <= animal.getVisionRange() * 0.4) {
                State currentState = animal.getCurrentState();
                
                // Nếu Voi đang kiệt sức nằm thở dốc, đành nhịn nhục chờ hồi thể lực
                if (currentState instanceof RestState) {
                    super.apply(animal, world, deltaTime);
                    return;
                }
                
                // Còn đang khỏe mạnh thì lập tức lao vào nghiền nát kẻ thù!
                if (!(currentState instanceof ChaseState) && !(currentState instanceof AttackState)) {
                    animal.changeState(new ChaseState(predator));
                }
                
                // [LỆNH RETURN SỐNG CÒN]: Bắt buộc phải ngắt hàm tại đây!
                // Khi đã nổi điên thì chặn đứng việc gọi xuống BaseStrategy. Không đói khát gì hết!
                return; 
            }
        }

        // Nếu xung quanh yên bình (không có Sói), Voi trở lại làm sinh vật hiền hòa.
        // Gọi super.apply() để xài lại toàn bộ logic ăn/uống/ngủ/dạo của BaseStrategy.
        super.apply(animal, world, deltaTime);
    }

    @Override
    public String getName() { return "Berserk Elephant Strategy"; }
}