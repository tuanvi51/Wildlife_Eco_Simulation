package entities.animals;

import geometry.Vector2;
import entities.plants.Plant;
import world.World;
import config.AnimalSpecies;

public abstract class Herbivore extends Animal {
    protected double fleeSpeedMultiplier;
    protected double detectionRange;
    protected double grazingRange;

    protected Herbivore(String id, AnimalSpecies species, Vector2 position) {
        super(id, species.name, position, species.size, species.maxHealth,
              species,
              species.maxHunger, species.maxThirst, species.maxEnergy, species.speed);
        this.fleeSpeedMultiplier = 1.5;
        this.detectionRange = species.visionRange;
        this.grazingRange = species.size + 8;
        this.visionRange = species.visionRange;
    }

    public boolean canDetectPredator(Vector2 predatorPosition) {
         if (predatorPosition == null) return false;
         return position.distanceTo(predatorPosition) <= detectionRange;
    }

    // [FIXED] Logic Flee nay đã dùng chung với Animal, gọn và an toàn
    public void fleeFrom(Vector2 predatorPosition, World world, double deltaTime) {
        if (predatorPosition == null || !alive || deltaTime <= 0) return;
        if (!canDetectPredator(predatorPosition)) return;

        state = AnimalState.FLEEING;
        double terrainModifier = world == null ? 1.0 : world.getTerrainModifierFor(this);
        double maxSpeed = speed * fleeSpeedMultiplier * terrainModifier;

        Vector2 smartFleeDir = calculateSmartFleeDirection(predatorPosition, world);
        Vector2 desiredVelocity = smartFleeDir.scale(maxSpeed);
        Vector2 steerForce = desiredVelocity.subtract(velocity);
        applySteeringForce(steerForce, world, maxSpeed, deltaTime);

        energy = Math.max(0, energy - deltaTime * 4);
    }

    public boolean canEatPlant(Plant plant) {
        if (plant == null || !plant.isAlive()) return false;
        double eatThreshold = getInteractDistance() + plant.getSize() * 0.5;
        return position.distanceTo(plant.getPosition()) <= eatThreshold;
    }

    // [FIXED] Tương tự với seek tới Plant
    public void moveTowardPlant(Plant plant, World world, double deltaTime) {
         if (plant == null || !plant.isAlive() || deltaTime <= 0) return;

         state = AnimalState.SEARCHING_FOOD;
         double terrainModifier = world == null ? 1.0 : world.getTerrainModifierFor(this);
         double maxSpeed = speed * terrainModifier;
         Vector2 steerForce = ai.behavior.SteeringBehaviors.seek(position, plant.getPosition(), maxSpeed, velocity);
         applySteeringForce(steerForce, world, maxSpeed, deltaTime);
    }

    public double getDetectionRange() { return detectionRange; }
    public double getFleeSpeedMultiplier() { return fleeSpeedMultiplier; }

    public void eatPlant(Plant plant, double amount) {
        if (plant == null || !alive || amount <= 0) return;
        if (!canEatPlant(plant)) return;

        state = AnimalState.EATING;
        double eaten = plant.harvest(amount);
        eat(eaten);
    }
}
