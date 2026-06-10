package entities.animals;

import ai.strategy.HumanHunterStrategy;
import geometry.Vector2;
import config.AnimalSpecies;
import world.World;

public class Hunter extends Animal {
    public Hunter(String id, Vector2 position) {
        super(id, "Hunter", position, AnimalSpecies.HUNTER.size, AnimalSpecies.HUNTER.maxHealth,
              AnimalSpecies.HUNTER, AnimalSpecies.HUNTER.maxHunger, AnimalSpecies.HUNTER.maxThirst,
              AnimalSpecies.HUNTER.maxEnergy, AnimalSpecies.HUNTER.speed);
        this.strategy = new HumanHunterStrategy();
        this.setFearless(true); // Thợ săn không sợ thú dữ
    }

    @Override
    public void update(double deltaTime, World world) {
        this.hunger = 0;
        this.thirst = 0;
        super.update(deltaTime, world);
    }

    @Override
    public Animal createOffspring(String id, Vector2 position) {
        // Con người không tự nhân bản/sinh sản trong khu rừng này
        return null;
    }
}
