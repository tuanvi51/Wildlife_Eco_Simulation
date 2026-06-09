package entities.animals;

import geometry.Vector2;
import world.World;
import config.AnimalSpecies;

public abstract class Carnivore extends Animal {
    protected double chaseRange;
    protected double chaseSpeedMultiplier;

    protected Carnivore(String id, AnimalSpecies species, Vector2 position) {
        super(id, species.name, position, species.size, species.maxHealth,
              species,
              species.maxHunger, species.maxThirst, species.maxEnergy, species.speed);
        this.chaseSpeedMultiplier = 1.6;
        this.chaseRange = species.visionRange;
        this.damage = species.damage;
        this.attackRange = species.attackRange;
        this.visionRange = species.visionRange;
        this.attackSpeed = species.attackSpeed;
    }

    // [FIXED] Code đã gọn gàng hơn 50% nhờ kế thừa hàm applySteeringForce
    public void chase(Vector2 preyPosition, World world, double deltaTime) {
        if (preyPosition == null || !alive || deltaTime <= 0) return;
        if (energy <= 0 && hunger < maxHunger * 0.70) return;
        state = AnimalState.CHASING;
        double terrainModifier = world == null ? 1.0 : world.getTerrainModifierFor(this);
        double maxSpeed = speed * chaseSpeedMultiplier * terrainModifier;

        Vector2 steerForce = ai.behavior.SteeringBehaviors.seek(position, preyPosition, maxSpeed, velocity);
        applySteeringForce(steerForce, world, maxSpeed, deltaTime);

        energy = Math.max(0, energy - deltaTime * 4);
    }

    public boolean canDetectPrey(Vector2 preyPosition) {
        if (preyPosition == null) return false;
        return position.distanceTo(preyPosition) <= chaseRange;
    }

    public boolean canAttack(Vector2 preyPosition) {
        if (preyPosition == null) return false;
        // Fallback cho code cũ chỉ có position. AttackState/ChaseState dùng edgeDistanceTo(Entity) chính xác hơn.
        return Math.max(0.0, position.distanceTo(preyPosition) - this.getBodyRadius()) <= attackRange;
    }

    public boolean canAttack(Animal prey) {
        if (prey == null) return false;
        return edgeDistanceTo(prey) <= attackRange;
    }

    public double getChaseRange() { return chaseRange; }

    public void attack(Animal prey) {
        if (prey == null || !alive || !prey.isAlive()) return;
        if (!canAttack(prey)) return;

        state = AnimalState.ATTACKING;
        dealDamageTo(prey);

        if (!prey.isAlive()) {
            state = AnimalState.EATING;
            eat(prey.getSize() * 2);
        }
    }
}
