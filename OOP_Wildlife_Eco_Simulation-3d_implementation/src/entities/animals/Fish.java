package entities.animals;

import ai.strategy.ScaredStrategy;
import geometry.Vector2;
import config.AnimalSpecies;
import world.World;

public class Fish extends Herbivore {
    public Fish(String id, Vector2 position) {
        super(id, AnimalSpecies.FISH, position);
        this.strategy = new ScaredStrategy();
        this.setMovementType(MovementType.AQUATIC);
    }

    @Override
    public void update(double deltaTime, World world) {
        super.update(deltaTime, world);
        // Cá tự lọc tảo và sinh vật phù du thụ động trong hồ nước để sinh tồn
        if (this.isAlive() && this.needsFood()) {
            this.eat(deltaTime * 1.8);
        }
        // Nước hồ ở xung quanh cá nên không sợ khát
        if (this.isAlive() && this.needsWater()) {
            this.drink(deltaTime * 2.0);
        }
    }

    @Override
    public Animal createOffspring(String id, Vector2 position) {
        return new Fish(id, position);
    }
}
