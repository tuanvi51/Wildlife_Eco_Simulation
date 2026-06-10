package entities.animals;

import ai.strategy.ScaredStrategy;
import geometry.Vector2;
import config.AnimalSpecies;
import world.World;

public class Fish extends Herbivore {
    private double bubbleTimer = 0.0;

    public Fish(String id, Vector2 position) {
        super(id, AnimalSpecies.FISH, position);
        this.strategy = new ScaredStrategy();
        this.setMovementType(MovementType.AQUATIC);
        resetBubbleTimer();
    }

    public void resetBubbleTimer() {
        this.bubbleTimer = 1.5 + Math.random() * 2.0; // Khoảng thời gian ngắn hơn 1.5 - 3.5s
    }

    @Override
    public void update(double deltaTime, World world) {
        super.update(deltaTime, world);
        
        if (this.isAlive()) {
            // Cá tự lọc tảo và sinh vật phù du thụ động trong hồ nước để sinh tồn
            if (this.needsFood()) {
                this.eat(deltaTime * 1.8);
            }
            // Nước hồ ở xung quanh cá nên không sợ khát
            if (this.needsWater()) {
                this.drink(deltaTime * 2.0);
            }

            // Phát tiếng sủi bọt bong bóng định kỳ nếu chú cá này đang được click chọn
            if (this == view.FXRenderer.getSelectedAnimal()) {
                bubbleTimer -= deltaTime;
                if (bubbleTimer <= 0) {
                    util.SoundManager.playSFX(util.SoundManager.SoundType.FISH_BUBBLE, this, 0.20);
                    resetBubbleTimer();
                }
            }
        }
    }

    @Override
    public Animal createOffspring(String id, Vector2 position) {
        return new Fish(id, position);
    }
}
