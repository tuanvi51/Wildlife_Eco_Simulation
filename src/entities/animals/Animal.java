package entities.animals;

import ai.strategy.SurvivalStrategy;
import ai.state.State;
import ai.state.WanderState;
import ai.state.DeadState;
import entities.Entity;
import environment.Lake;
import geometry.Vector2;
import world.World;
import config.GameConfig;
import util.GameLogger;
import java.util.Optional;
import java.util.Random;

public abstract class Animal extends Entity {
    protected double hunger, thirst, energy, speed;
    protected double maxStamina = 100.0, stamina = maxStamina;
    protected double visionRange = GameConfig.DEFAULT_VISION_RANGE;
    protected double attackRange = GameConfig.DEFAULT_ATTACK_RANGE;
    protected double attackSpeed = 1.5, damage = 20.0;

    protected SurvivalStrategy strategy;
    protected State currentState;
    protected AnimalState state;

    protected double maxHunger, maxThirst, maxEnergy;
    protected Vector2 wanderDirection;
    protected double wanderTimer;
    protected Random random;
    protected Vector2 knownWaterPosition;

    // ==========================================
    // HỆ THỐNG TRAITS (ĐẶC ĐIỂM SINH HỌC)
    // ==========================================
    protected boolean isFearless = false; // Bật cờ này cho Voi, Tê giác, Hổ...
    protected Entity lastAttacker;

    // Tự động nhận diện thú ăn thịt mà không cần instanceof lặp lại
    public boolean isPredator() { return this instanceof Carnivore; }
    public boolean isFearless() { return isFearless; }
    public void setFearless(boolean fearless) { this.isFearless = fearless; }
    public Entity getLastAttacker() { return lastAttacker; }
    public void clearLastAttacker() { this.lastAttacker = null; }
    public void rememberAttacker(Entity attacker) {
        if (attacker != null && attacker != this) this.lastAttacker = attacker;
    }

    public Vector2 getKnownWaterPosition() { return knownWaterPosition; }
    public void clearKnownWaterPosition() { this.knownWaterPosition = null; }
    public void rememberWaterPosition(Vector2 position) {
        if (position != null) this.knownWaterPosition = position;
    }

    public void scanVisibleWater(World world) {
        if (world == null || position == null) return;
        Optional<Lake> lakeOpt = world.findNearestVisibleLake(position, visionRange);
        if (lakeOpt.isPresent()) {
            Lake lake = lakeOpt.get();
            rememberWaterPosition(lake.getNearestShorePoint(position));
        }
    }

    public boolean isSurvivalEmergency() {
        return hunger >= maxHunger * 0.90 || thirst >= maxThirst * 0.90;
    }
    // ==========================================

    protected Animal(String id, String name, Vector2 position, double size, double maxHealth,
                     double maxHunger, double maxThirst, double maxEnergy, double speed) {
        super(id, name, position, size, maxHealth);
        this.maxHunger = maxHunger;
        this.maxThirst = maxThirst;
        this.maxEnergy = maxEnergy;

        this.random = new Random();
        this.hunger = this.random.nextDouble() * (maxHunger * 0.4);
        this.thirst = this.random.nextDouble() * (maxThirst * 0.4);
        this.energy = maxEnergy - this.random.nextDouble() * (maxEnergy * 0.2);
        this.health = maxHealth - (this.random.nextDouble() * 2.0);

        this.speed = speed;
        this.state = AnimalState.IDLE;
        this.wanderDirection = new Vector2(0, 0);
        this.wanderTimer = 0;
        this.changeState(new WanderState());
    }

    public double getFleeThreshold() { return GameConfig.FLEE_THRESHOLD; }
    public double getInteractDistance() { return GameConfig.EATING_INTERACTION_DISTANCE; }
    public double getHunger() { return hunger; }
    public double getThirst() { return thirst; }
    public double getEnergy() { return energy; }
    public double getSpeed() { return speed; }
    public AnimalState getState() { return state; }
    public double getMaxEnergy() { return maxEnergy; }
    public double getMaxHunger() { return maxHunger; }
    public double getMaxThirst() { return maxThirst; }
    public boolean needsFood() { return hunger >= maxHunger * GameConfig.HUNGER_ALERT_LEVEL; }
    public boolean needsWater() { return thirst >= maxThirst * GameConfig.THIRST_ALERT_LEVEL; }
    public double getVisionRange() { return visionRange; }

    public void eat(double amount) { if (amount > 0) hunger = Math.max(0, hunger - amount); }
    public void drink(double amount) { if (amount > 0) thirst = Math.max(0, thirst - amount); }
    public void rest(double amount) { if (amount > 0) energy = Math.min(maxEnergy, energy + amount); }

    public void setState(AnimalState state) { if (state != null) this.state = state; }
    public void setStrategy(SurvivalStrategy strategy) { this.strategy = strategy; }
    public State getCurrentState() { return currentState; }
    public void takeDamage(double amount) { super.takeDamage(amount); }

    public void chase(Vector2 targetPosition, double deltaTime) {
        Vector2 direction = targetPosition.subtract(position).normalize();
        velocity = direction.scale(speed * GameConfig.CHASE_SPEED_MULTIPLIER);
    }

    public void fleeFrom(Vector2 dangerPosition, double deltaTime) {
        Vector2 fleeDirection = this.getPosition().subtract(dangerPosition).normalize();
        velocity = fleeDirection.scale(speed * GameConfig.FLEE_SPEED_MULTIPLIER);
    }

    public void wander(World world, double deltaTime) {
        wander(world, deltaTime, AnimalState.WANDERING);
    }

    public void wander(World world, double deltaTime, AnimalState animationState) {
        if (!alive || deltaTime <= 0) return;

        boolean emergency = isSurvivalEmergency();
        if (energy <= 0 && !emergency) {
            velocity = new Vector2(0, 0);
            return;
        }

        wanderTimer -= deltaTime;

        if (wanderTimer <= 0 || wanderDirection.length() == 0) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            wanderDirection = new Vector2(Math.cos(angle), Math.sin(angle));
            wanderTimer = emergency
                ? 0.35 + random.nextDouble() * 0.55
                : 1.0 + random.nextDouble() * 2.0;
        }
        this.state = animationState != null ? animationState : AnimalState.WANDERING;

        if (world != null) {
            double terrainModifier = world.getTerrainModifierAt(position);
            double panicMultiplier = emergency ? 1.35 : 1.0;
            double targetSpeed = speed * GameConfig.WANDER_SPEED_MULTIPLIER * panicMultiplier * terrainModifier;
            Vector2 virtualTarget = position.add(wanderDirection.scale(emergency ? 90.0 : 50.0));
            Vector2 steer = ai.behavior.SteeringBehaviors.seek(this.position, virtualTarget, targetSpeed, this.velocity);
            applySteeringForce(steer, world, targetSpeed, deltaTime);
        } else {
            double panicMultiplier = emergency ? 1.35 : 1.0;
            velocity = wanderDirection.scale(speed * GameConfig.WANDER_SPEED_MULTIPLIER * panicMultiplier);
        }

        double decay = emergency ? GameConfig.ENERGY_DECAY_RATE * 1.8 : GameConfig.ENERGY_DECAY_RATE;
        energy = Math.max(0, energy - deltaTime * decay);
    }

    public void changeState(State newState) {
        if (newState == null) return;
        State oldState = this.currentState;
        if (this.currentState != null) this.currentState.exit(this);
        this.currentState = newState;
        this.currentState.enter(this);
        GameLogger.logStateTransition(this, oldState, newState);
    }

    @Override
    public void update(double deltaTime, World world) {
        if (deltaTime <= 0 || world == null) return;

        if (!alive && !(currentState instanceof DeadState)) {
            changeState(new DeadState());
            return;
        }

        if (alive) {
            hunger = Math.min(maxHunger, hunger + deltaTime * GameConfig.HUNGER_DECAY_RATE);
            thirst = Math.min(maxThirst, thirst + deltaTime * GameConfig.THIRST_DECAY_RATE);
            energy = Math.max(0, energy - deltaTime * GameConfig.ENERGY_DECAY_RATE);
            if (stamina < maxStamina) stamina += deltaTime * 2.0;

            if (hunger > maxHunger * 0.95 || thirst > maxThirst * 0.95) takeDamage(deltaTime * 0.5);
            scanVisibleWater(world);

            if (strategy != null) strategy.apply(this, world, deltaTime);
            if (currentState != null) currentState.execute(this, world, deltaTime);

            if (velocity != null && velocity.length() > 0) {
                moveWithCollision(deltaTime, world);
            }
        }
    }


    private void moveWithCollision(double deltaTime, World world) {
        double clearance = world.getMovementClearance(this);
        Vector2 delta = velocity.scale(deltaTime);
        Vector2 next = position.add(delta);

        if (canMoveTo(world, next, clearance)) {
            position = next;
            return;
        }

        Vector2 xOnly = new Vector2(position.getX() + delta.getX(), position.getY());
        if (canMoveTo(world, xOnly, clearance)) {
            position = xOnly;
            velocity = new Vector2(velocity.getX(), velocity.getY() * 0.25);
            return;
        }

        Vector2 yOnly = new Vector2(position.getX(), position.getY() + delta.getY());
        if (canMoveTo(world, yOnly, clearance)) {
            position = yOnly;
            velocity = new Vector2(velocity.getX() * 0.25, velocity.getY());
            return;
        }

        if (tryEscapeProbe(world, clearance)) {
            return;
        }

        double clampedX = Math.max(clearance, Math.min(world.getWidth() - clearance, position.getX()));
        double clampedY = Math.max(clearance, Math.min(world.getHeight() - clearance, position.getY()));
        position = new Vector2(clampedX, clampedY);

        Vector2 center = new Vector2(world.getWidth() * 0.5, world.getHeight() * 0.5);
        Vector2 inward = center.subtract(position).normalize();
        if (inward.length() > 0) {
            wanderDirection = inward;
            velocity = inward.scale(Math.min(speed, Math.max(24.0, velocity.length() * 0.65)));
        } else {
            velocity = new Vector2(0, 0);
        }
        wanderTimer = 0;
    }

    private boolean tryEscapeProbe(World world, double clearance) {
        double probeDistance = Math.max(10.0, clearance * 0.85);
        Vector2 bestCandidate = null;
        Vector2 bestDirection = null;
        double bestScore = Double.MAX_VALUE;

        for (int i = 0; i < 16; i++) {
            double angle = (Math.PI * 2.0 * i) / 16.0;
            Vector2 dir = new Vector2(Math.cos(angle), Math.sin(angle));
            Vector2 candidate = position.add(dir.scale(probeDistance));
            if (!canMoveTo(world, candidate, clearance)) continue;

            double score = velocity.length() > 0 ? dir.distanceTo(velocity.normalize()) : 0.0;
            if (score < bestScore) {
                bestScore = score;
                bestCandidate = candidate;
                bestDirection = dir;
            }
        }

        if (bestCandidate != null) {
            position = bestCandidate;
            wanderDirection = bestDirection;
            velocity = bestDirection.scale(Math.min(speed, Math.max(24.0, velocity.length() * 0.7)));
            wanderTimer = 0;
            return true;
        }
        return false;
    }

    private boolean canMoveTo(World world, Vector2 candidate, double clearance) {
        return candidate != null && !world.isPositionBlocked(candidate, clearance);
    }

    protected void applySteeringForce(Vector2 steerForce, World world, double maxSpeed, double deltaTime) {
        if (world != null) {
            Vector2 avoidForce = ai.behavior.SteeringBehaviors.obstacleAvoidance(this.position, this.velocity, this.visionRange * 0.4, world);
            if (avoidForce.length() > 0) steerForce = steerForce.add(avoidForce.scale(1.8));

            Vector2 separationForce = calculateLocalSeparationForce(world);
            if (separationForce.length() > 0) steerForce = steerForce.add(separationForce.scale(2.2));
        }

        this.velocity = this.velocity.add(steerForce.scale(deltaTime * 12.0));
        if (this.velocity.length() > maxSpeed) this.velocity = this.velocity.normalize().scale(maxSpeed);
    }

    private Vector2 calculateLocalSeparationForce(World world) {
        Vector2 force = new Vector2(0, 0);
        double animalRange = Math.max(18.0, this.getBodyRadius() + 18.0);

        for (Animal other : world.getAnimals()) {
            if (other == this || !other.isAlive()) continue;
            double desiredDistance = this.getBodyRadius() + other.getBodyRadius() + 10.0;
            double distance = this.position.distanceTo(other.getPosition());
            if (distance <= 0 || distance > Math.max(animalRange, desiredDistance)) continue;
            Vector2 away = this.position.subtract(other.getPosition()).normalize();
            double strength = (desiredDistance - distance) / desiredDistance;
            force = force.add(away.scale(Math.max(0, strength)));
        }

        for (environment.Rock rock : world.getRocks()) {
            double desiredDistance = this.getBodyRadius() + rock.getSize() + 8.0;
            double distance = this.position.distanceTo(rock.getPosition());
            if (distance <= 0 || distance > desiredDistance) continue;
            Vector2 away = this.position.subtract(rock.getPosition()).normalize();
            double strength = (desiredDistance - distance) / desiredDistance;
            force = force.add(away.scale(Math.max(0, strength) * 1.4));
        }

        return force;
    }

    public void moveToward(Vector2 target, World world, double deltaTime) {
        if (target == null || world == null || deltaTime <= 0) return;
        Vector2 steer = ai.behavior.SteeringBehaviors.seek(this.position, target, this.speed, this.velocity);
        applySteeringForce(steer, world, this.speed, deltaTime);
    }

    public void setAnimationState(AnimalState state) { this.setState(state); }
    public double getAttackRange() { return attackRange; }
    public double getAttackSpeed() { return attackSpeed; }
    public double getStamina() { return stamina; }

    public void decreaseStamina(double amount) { this.stamina = Math.max(0, this.stamina - amount); }
    public void recoverStamina(double amount) { this.stamina = Math.min(this.maxStamina, this.stamina + amount); }
    public void increaseEnergy(double amount) { this.rest(amount); }
    public void dealDamageTo(Entity target) {
        if (target == null || !target.isAlive()) return;
        if (target instanceof Animal) {
            ((Animal) target).rememberAttacker(this);
        }
        target.takeDamage(this.damage);
    }

    // [FIXED] Tích hợp cờ Traits vào Radar
    public boolean detectsPredator(World world) {
        if (world == null || this.isPredator() || this.isFearless()) return false;
        return world.findNearestVisiblePredator(this.position, this.visionRange).isPresent();
    }

    public Carnivore getNearestPredator(World world) {
        if (world == null || this.isPredator() || this.isFearless()) return null;
        return world.findNearestVisiblePredator(this.position, this.visionRange).orElse(null);
    }

    public boolean canDetect(Entity entity) {
        if (entity == null) return false;
        return this.position.distanceTo(entity.getPosition()) <= visionRange;
    }

    public double getBodyRadius() {
        return this.size * 0.5;
    }

    public double edgeDistanceTo(Entity entity) {
        if (entity == null || entity.getPosition() == null) return Double.MAX_VALUE;
        double otherRadius = entity.getSize() * 0.5;
        return Math.max(0.0, this.position.distanceTo(entity.getPosition()) - this.getBodyRadius() - otherRadius);
    }
}
