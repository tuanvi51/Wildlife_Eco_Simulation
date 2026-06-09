package entities.animals;

import ai.strategy.SurvivalStrategy;
import ai.state.AttackState;
import ai.state.ChaseState;
import ai.state.State;
import ai.state.WanderState;
import ai.state.DeadState;
import ai.state.MateSearchState;
import entities.Entity;
import environment.Lake;
import geometry.Vector2;
import world.World;
import config.GameConfig;
import config.AnimalSpecies;
import util.GameLogger;
import java.util.Optional;
import java.util.Random;

public abstract class Animal extends Entity {
    public enum MovementType {
        TERRESTRIAL,
        AQUATIC,
        AMPHIBIOUS
    }

    protected MovementType movementType = MovementType.TERRESTRIAL;
    protected double hunger, thirst, energy, speed;
    protected double strength;
    protected double maxStamina = 100.0, stamina = maxStamina;
    protected final AnimalSpecies species;
    protected final double baseVisionRange;
    protected final double adultSize;
    protected double visionRange = GameConfig.DEFAULT_VISION_RANGE;
    protected double attackRange = GameConfig.DEFAULT_ATTACK_RANGE;
    protected double attackSpeed = 1.5, damage = 20.0;
    protected double attackCooldown = 0.0;

    protected SurvivalStrategy strategy;
    protected SurvivalStrategy defaultStrategy;
    protected State currentState;
    protected AnimalState state;

    protected double maxHunger, maxThirst, maxEnergy;
    protected Vector2 wanderDirection;
    protected double wanderTimer;
    protected Random random;
    protected Vector2 knownWaterPosition;
    protected FamilyGroup familyGroup;
    protected boolean juvenile;
    protected double familyFoodCare;
    protected double familyWaterCare;
    protected Vector2 lastProgressPosition;
    protected double stuckTimer;
    protected Vector2 unstuckDirection;
    protected double unstuckTimer;
    protected double breedingCooldown;
    protected double hurtSoundCooldown = 0.0;
    protected double footstepTimer = 0.0;

    // ==========================================
    // HỆ THỐNG TRAITS (ĐẶC ĐIỂM SINH HỌC)
    // ==========================================
    protected boolean isFearless = false; // Bật cờ này cho Voi, Tê giác, Hổ...
    protected boolean isNocturnal = false;
    protected Entity lastAttacker;
    protected Animal matePartner;

    // Tự động nhận diện thú ăn thịt mà không cần instanceof lặp lại
    public boolean isPredator() { return this instanceof Carnivore; }
    public boolean isFearless() { return isFearless; }
    public boolean isNocturnal() { return isNocturnal; }
    public void setFearless(boolean fearless) { this.isFearless = fearless; }
    public Animal getMatePartner() { return matePartner; }
    public void setMatePartner(Animal partner) { this.matePartner = partner; }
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
        return getHunger() >= maxHunger * 0.90 || getThirst() >= maxThirst * 0.90;
    }
    // ==========================================

    protected Animal(String id, String name, Vector2 position, double size, double maxHealth,
                     AnimalSpecies species,
                     double maxHunger, double maxThirst, double maxEnergy, double speed) {
        super(id, name, position, size, maxHealth);
        this.species = species;
        this.baseVisionRange = species == null ? GameConfig.DEFAULT_VISION_RANGE : species.visionRange;
        this.adultSize = size;
        this.maxHunger = maxHunger;
        this.maxThirst = maxThirst;
        this.maxEnergy = maxEnergy;

        this.random = new Random();
        this.hunger = this.random.nextDouble() * (maxHunger * 0.4);
        this.thirst = this.random.nextDouble() * (maxThirst * 0.4);
        this.energy = maxEnergy - this.random.nextDouble() * (maxEnergy * 0.2);
        this.health = maxHealth - (this.random.nextDouble() * 2.0);

        this.speed = speed;
        this.attackRange = species == null ? GameConfig.DEFAULT_ATTACK_RANGE : species.attackRange;
        this.attackSpeed = species == null ? 1.5 : species.attackSpeed;
        this.damage = species == null ? 0.0 : species.damage;
        this.strength = species == null ? 10.0 : species.strength;
        this.state = AnimalState.IDLE;
        this.wanderDirection = new Vector2(0, 0);
        this.wanderTimer = 0;
        this.changeState(new WanderState());
    }

    public double getFleeThreshold() { return GameConfig.FLEE_THRESHOLD; }
    public double getInteractDistance() { return GameConfig.EATING_INTERACTION_DISTANCE; }
    public double getEnergy() { return energy; }
    public double getSpeed() { return speed; }
    public AnimalState getState() { return state; }
    public double getMaxEnergy() { return maxEnergy; }
    public double getMaxHunger() { return maxHunger; }
    public double getMaxThirst() { return maxThirst; }
    public boolean needsFood() { return getHunger() >= maxHunger * GameConfig.HUNGER_ALERT_LEVEL; }
    public boolean needsWater() { return getThirst() >= maxThirst * GameConfig.THIRST_ALERT_LEVEL; }
    public double getVisionRange() { return visionRange; }
    public double getBaseVisionRange() { return baseVisionRange; }

    public void resetFootstepTimer(double value) { this.footstepTimer = value; }

    public double getIndividualHunger() { return hunger; }
    public double getIndividualThirst() { return thirst; }
    public boolean isJuvenile() { return juvenile; }
    public boolean hasFamily() { return familyGroup != null && familyGroup.isActive(); }
    public String getFamilyId() { return hasFamily() ? familyGroup.getId() : ""; }

    public void setFamilyGroup(FamilyGroup familyGroup) { this.familyGroup = familyGroup; }

    public double getStrength() { return strength; }
    public double getCombatStrength() { return strength * (health / maxHealth); }
    public double getFamilyCombatStrength() { return hasFamily() ? familyGroup.getTotalCombatStrength() : getCombatStrength(); }

    public double getPackCombatStrength(World world) {
        if (world == null || !isPredator()) return getFamilyCombatStrength();
        double total = 0;
        double range = getVisionRange() * 1.5;
        for (Animal other : world.getAnimals()) {
            if (other.isAlive() && other.getClass() == this.getClass()) {
                double dist = this.position.distanceTo(other.getPosition());
                if (dist <= range) {
                    total += other.getCombatStrength();
                }
            }
        }
        return total;
    }

    public void synchronizeFamilyStatsFrom(Animal leader) {
        if (leader == null || leader == this) return;
        this.hunger = leader.hunger;
        this.thirst = leader.thirst;
        this.energy = leader.energy;
        this.stamina = leader.stamina;
        this.state = leader.state;
    }

    public double getHunger() {
        return hasFamily() ? Math.max(hunger, familyGroup.getHighestHunger()) : hunger;
    }

    public double getThirst() {
        return hasFamily() ? Math.max(thirst, familyGroup.getHighestThirst()) : thirst;
    }

    public void eat(double amount) {
        if (amount <= 0) return;
        if (hasFamily()) {
            familyGroup.shareFood(amount);
            return;
        }
        reduceHungerFromFamily(amount);
    }

    public void drink(double amount) {
        if (amount <= 0) return;
        if (hasFamily()) {
            familyGroup.shareWater(amount);
            return;
        }
        reduceThirstFromFamily(amount);
    }
    public void rest(double amount) { if (amount > 0) energy = Math.min(maxEnergy, energy + amount); }

    public void setState(AnimalState state) { if (state != null) this.state = state; }
    public void setStrategy(SurvivalStrategy strategy) {
        this.strategy = strategy;
        if (this.defaultStrategy == null) {
            this.defaultStrategy = strategy;
        }
    }
    public void restoreDefaultStrategy() {
        if (this.defaultStrategy != null) {
            this.strategy = this.defaultStrategy;
        }
    }
    public SurvivalStrategy getDefaultStrategy() { return defaultStrategy; }
    public MovementType getMovementType() { return movementType; }
    public void setMovementType(MovementType movementType) { this.movementType = movementType; }
    public State getCurrentState() { return currentState; }
    @Override
    public void takeDamage(double amount) {
        super.takeDamage(amount);
        if (alive && hurtSoundCooldown <= 0 && amount > 1.0) { // Chỉ kêu đau khi bị tấn công thực tế
            util.SoundManager.playAnimalHurt(this);
            hurtSoundCooldown = 1.5; // Cooldown 1.5 giây
        }
    }

    public void chase(Vector2 targetPosition, double deltaTime) {
        Vector2 direction = targetPosition.subtract(position).normalize();
        velocity = direction.scale(speed * GameConfig.CHASE_SPEED_MULTIPLIER);
    }

    public void fleeFrom(Vector2 dangerPosition, double deltaTime) {
        Vector2 fleeDirection = this.getPosition().subtract(dangerPosition).normalize();
        velocity = fleeDirection.scale(speed * GameConfig.FLEE_SPEED_MULTIPLIER);
    }

    public void fleeFrom(Vector2 dangerPosition, World world, double deltaTime) {
        if (dangerPosition == null || world == null || !alive || deltaTime <= 0) return;
        double terrainModifier = world.getTerrainModifierFor(this);
        double maxSpeed = speed * GameConfig.FLEE_SPEED_MULTIPLIER * terrainModifier;
        Vector2 steer = ai.behavior.SteeringBehaviors.flee(position, dangerPosition, maxSpeed, velocity);
        applySteeringForce(steer, world, maxSpeed, deltaTime);
    }

    public void wander(World world, double deltaTime) {
        wander(world, deltaTime, AnimalState.WANDERING);
    }

    public void wander(World world, double deltaTime, AnimalState animationState) {
        wanderWithSpeedScale(world, deltaTime, animationState, 1.0);
    }

    public void wanderFaster(World world, double deltaTime, AnimalState animationState, double speedScale) {
        wanderWithSpeedScale(world, deltaTime, animationState, speedScale);
    }

    private void wanderWithSpeedScale(World world, double deltaTime, AnimalState animationState, double speedScale) {
        if (!alive || deltaTime <= 0) return;

        boolean emergency = isSurvivalEmergency();
        if (energy <= 0 && !emergency) {
            if (animationState == AnimalState.WANDERING || animationState == AnimalState.MATE_SEARCHING) {
                velocity = new Vector2(0, 0);
                return;
            }
            speedScale = Math.min(speedScale, 0.35);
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
            double terrainModifier = world.getTerrainModifierFor(this);
            double panicMultiplier = emergency ? 1.35 : 1.0;
            double targetSpeed = speed * GameConfig.WANDER_SPEED_MULTIPLIER * panicMultiplier * terrainModifier * Math.max(0.1, speedScale);
            Vector2 virtualTarget;
            if (unstuckTimer > 0 && unstuckDirection != null && unstuckDirection.length() > 0) {
                virtualTarget = this.position.add(unstuckDirection.scale(85.0));
                targetSpeed = targetSpeed * 0.75;
                unstuckTimer -= deltaTime;
            } else {
                virtualTarget = position.add(wanderDirection.scale(emergency ? 90.0 : 50.0));
            }
            Vector2 steer = ai.behavior.SteeringBehaviors.seek(this.position, virtualTarget, targetSpeed, this.velocity);
            applySteeringForce(steer, world, targetSpeed, deltaTime);
        } else {
            double panicMultiplier = emergency ? 1.35 : 1.0;
            Vector2 dir = wanderDirection;
            double currentSpeedScale = speedScale;
            if (unstuckTimer > 0 && unstuckDirection != null && unstuckDirection.length() > 0) {
                dir = unstuckDirection;
                currentSpeedScale = currentSpeedScale * 0.75;
                unstuckTimer -= deltaTime;
            }
            velocity = dir.scale(speed * GameConfig.WANDER_SPEED_MULTIPLIER * panicMultiplier * Math.max(0.1, currentSpeedScale));
        }

        double decay = emergency ? GameConfig.ENERGY_DECAY_RATE * 1.8 : GameConfig.ENERGY_DECAY_RATE;
        energy = Math.max(0, energy - deltaTime * decay);
    }

    public Animal createOffspring(String id, Vector2 position) {
        return null;
    }

    public boolean supportsReproduction() {
        return species != null && species.maxOffspring > 0 && species.breedingCycleSeconds > 0;
    }

    public boolean isBreedingSeason(World world) {
        if (!supportsReproduction() || world == null) return false;
        double cycleTime = world.getElapsedTimeSeconds() % species.breedingCycleSeconds;
        return cycleTime >= species.breedingSeasonStartSeconds
            && cycleTime <= species.breedingSeasonStartSeconds + species.breedingSeasonDurationSeconds;
    }

    public boolean canBreed(World world) {
        return alive
            && supportsReproduction()
            && !juvenile
            && !hasFamily()
            && breedingCooldown <= 0
            && isBreedingSeason(world)
            && !isSurvivalEmergency();
    }

    public boolean isAvailableForMating(World world) {
        if (!canBreed(world)) return false;
        if (currentState == null) return true;
        String stateName = currentState.getName();
        return "WANDERING".equals(stateName) || "MATE_SEARCHING".equals(stateName);
    }

    public void setBreedingCooldown(double seconds) {
        breedingCooldown = Math.max(breedingCooldown, seconds);
    }

    public boolean isCompatibleMate(Animal other) {
        return other != null
            && other != this
            && other.getClass() == this.getClass()
            && other.isAlive()
            && !other.isJuvenile()
            && !other.hasFamily();
    }

    public boolean reproduceWith(Animal partner, World world) {
        if (partner == null || world == null || !canBreed(world) || !partner.canBreed(world) || !isCompatibleMate(partner)) {
            return false;
        }

        int offspringCount = species.minOffspring;
        if (species.maxOffspring > species.minOffspring) {
            offspringCount += random.nextInt(species.maxOffspring - species.minOffspring + 1);
        }

        Vector2 midpoint = this.position.add(partner.getPosition()).scale(0.5);
        FamilyGroup family = new FamilyGroup(world.nextFamilyId(this.name));
        family.addMember(this);
        family.addMember(partner);

        for (int i = 0; i < offspringCount; i++) {
            Vector2 childPosition = world.findNearbyOpenPosition(midpoint, Math.max(12.0, this.getBodyRadius() + 12.0));
            Animal child = createOffspring(world.nextAnimalId(this.name.toLowerCase() + "-baby"), childPosition);
            if (child == null) continue;
            child.markAsJuvenile();
            child.hunger = Math.min(child.maxHunger * 0.35, child.hunger);
            child.thirst = Math.min(child.maxThirst * 0.35, child.thirst);
            if (world.addAnimal(child)) {
                family.addMember(child);
            }
        }

        if (family.getMembers().size() <= 2) {
            family.dissolve();
            setBreedingCooldown(12.0);
            partner.setBreedingCooldown(12.0);
            return false;
        }

        boolean spawnedAny = family.getMembers().size() > 2;
        if (spawnedAny) {
            util.SoundManager.playSFX(util.SoundManager.SoundType.REPRODUCE_POP);
        }

        setBreedingCooldown(Math.max(8.0, species.breedingCycleSeconds * 0.35));
        partner.setBreedingCooldown(Math.max(8.0, partner.species.breedingCycleSeconds * 0.35));
        return true;
    }

    protected void markAsJuvenile() {
        juvenile = true;
        familyFoodCare = 0;
        familyWaterCare = 0;
        double scale = species == null ? 0.5 : species.childSizeMultiplier;
        size = Math.max(3.0, adultSize * scale);
        health = Math.min(health, maxHealth * 0.65);
    }

    void receiveFamilyFood(double amount) {
        if (!juvenile || amount <= 0) return;
        familyFoodCare += amount;
        updateJuvenileGrowth();
    }

    void receiveFamilyWater(double amount) {
        if (!juvenile || amount <= 0) return;
        familyWaterCare += amount;
        updateJuvenileGrowth();
    }

    void reduceHungerFromFamily(double amount) {
        if (amount > 0) hunger = Math.max(0, hunger - amount);
    }

    void reduceThirstFromFamily(double amount) {
        if (amount > 0) thirst = Math.max(0, thirst - amount);
    }

    private void updateJuvenileGrowth() {
        if (!juvenile || species == null || species.childGrowthCareRequired <= 0) return;
        double progress = Math.min(1.0, Math.min(familyFoodCare, familyWaterCare) / species.childGrowthCareRequired);
        double startScale = species.childSizeMultiplier;
        size = adultSize * (startScale + (1.0 - startScale) * progress);
        if (progress >= 1.0) {
            juvenile = false;
            size = adultSize;
            familyFoodCare = 0;
            familyWaterCare = 0;
            if (familyGroup != null) {
                familyGroup.update();
            }
        }
    }

    private void updateFamilyBehavior(World world, double deltaTime) {
        if (!hasFamily()) return;
        familyGroup.update();
        if (!hasFamily()) return;
        familyGroup.synchronizeMembersFromLeader();

        String stateName = currentState == null ? "" : currentState.getName();
        if (stateName.contains("FLEE") || stateName.contains("ATTACK") || stateName.contains("EAT") || stateName.contains("DRINK")) {
            return;
        }

        Vector2 center = familyGroup.getCenter();
        double desiredDistance = juvenile ? 36.0 : 58.0;
        if (position.distanceTo(center) > desiredDistance) {
            moveToward(center, world, deltaTime);
        }
    }

    private boolean isFamilyLeader() {
        return !hasFamily() || familyGroup.isLeader(this);
    }

    private void updateFamilyFollower(World world, double deltaTime) {
        if (!hasFamily() || world == null) return;

        Animal leader = familyGroup.getLeader();
        if (leader == null || leader == this) return;

        synchronizeFamilyStatsFrom(leader);

        AnimalState leaderState = leader.getState();
        setAnimationState(leaderState);

        Entity combatTarget = leader.getCombatTarget();
        if ((leaderState == AnimalState.HUNTING || leaderState == AnimalState.CHASING || leaderState == AnimalState.ATTACKING)
            && combatTarget != null && combatTarget.isAlive()) {
            double supportDistance = getBodyRadius() + leader.getBodyRadius() + 18.0;
            if (position.distanceTo(combatTarget.getPosition()) > supportDistance) {
                moveToward(combatTarget.getPosition(), world, deltaTime);
            } else {
                velocity = new Vector2(0, 0);
            }
            return;
        }

        if (leaderState == AnimalState.DRINKING) {
            double drinkFollowDistance = getBodyRadius() + leader.getBodyRadius() + 8.0;
            double distance = position.distanceTo(leader.getPosition());
            if (distance > drinkFollowDistance) {
                setAnimationState(AnimalState.SEARCHING_WATER);
                moveToward(leader.getPosition(), world, deltaTime);
            } else {
                setAnimationState(AnimalState.DRINKING);
                velocity = new Vector2(0, 0);
            }
            return;
        }

        if (leaderState == AnimalState.EATING) {
            double eatFollowDistance = getBodyRadius() + leader.getBodyRadius() + 8.0;
            double distance = position.distanceTo(leader.getPosition());
            if (distance > eatFollowDistance) {
                setAnimationState(AnimalState.SEARCHING_FOOD);
                moveToward(leader.getPosition(), world, deltaTime);
            } else {
                setAnimationState(AnimalState.EATING);
                velocity = new Vector2(0, 0);
            }
            return;
        }

        double followDistance = juvenile ? 34.0 : 54.0;
        double distance = position.distanceTo(leader.getPosition());
        if (distance > followDistance) {
            moveToward(leader.getPosition(), world, deltaTime);
        } else {
            velocity = new Vector2(0, 0);
        }
    }

    private void updateDynamicVisionAndReproduction(World world) {
        if (world != null) {
            double hungerRatio = hunger / maxHunger;
            double thirstRatio = thirst / maxThirst;
            double maxNeedRatio = Math.max(hungerRatio, thirstRatio);
            double needMultiplier = 1.0 + (maxNeedRatio * 0.45); // Tầm nhìn mở rộng tối đa +45% khi đói/khát cực hạn
            double breedMultiplier = isBreedingSeason(world) ? 1.45 : 1.0;
            double multiplier = Math.min(1.45, Math.max(needMultiplier, breedMultiplier)); // Giới hạn trần 1.45 lần
            visionRange = baseVisionRange * multiplier;
        } else {
            visionRange = baseVisionRange;
        }

        if (!supportsReproduction() || world == null || juvenile || hasFamily()) return;

        if (canBreed(world)
            && !detectsPredator(world)
            && !(currentState instanceof MateSearchState)
            && (currentState == null || "WANDERING".equals(currentState.getName()))) {
            changeState(new MateSearchState());
        }
    }

    public void changeState(State newState) {
        if (newState == null) return;
        if (this.currentState != null && this.currentState.getClass() == newState.getClass()) return;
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
            hunger = Math.min(maxHunger, hunger + deltaTime * GameConfig.HUNGER_DECAY_RATE * getHungerDecayMultiplier());
            thirst = Math.min(maxThirst, thirst + deltaTime * GameConfig.THIRST_DECAY_RATE);
            energy = Math.max(0, energy - deltaTime * GameConfig.ENERGY_DECAY_RATE);
            if (stamina < maxStamina) stamina += deltaTime * 2.0;
            if (breedingCooldown > 0) breedingCooldown = Math.max(0, breedingCooldown - deltaTime);
            if (attackCooldown > 0) attackCooldown = Math.max(0, attackCooldown - deltaTime);
            if (hurtSoundCooldown > 0) hurtSoundCooldown = Math.max(0, hurtSoundCooldown - deltaTime);

            if (hunger > maxHunger * 0.95 || thirst > maxThirst * 0.95) takeDamage(deltaTime * 0.5);
            if (health < maxHealth
                && hunger < maxHunger * 0.70
                && thirst < maxThirst * 0.70
                && energy > maxEnergy * 0.20) {
                heal(deltaTime * 0.35);
            }
            updateDynamicVisionAndReproduction(world);

            if (hasFamily() && !isFamilyLeader()) {
                if (lastAttacker != null && lastAttacker.isAlive()) {
                    Animal leader = familyGroup.getLeader();
                    changeState(new ai.state.FleeState(lastAttacker));
                    if (leader != null && leader != this && leader.isAlive()) {
                        leader.rememberAttacker(lastAttacker);
                        leader.changeState(new ai.state.FleeState(lastAttacker));
                    }
                    clearLastAttacker();
                    if (currentState != null) currentState.execute(this, world, deltaTime);
                    boolean hadVelocity = velocity != null && velocity.length() > 0;
                    if (velocity != null && velocity.length() > 0) {
                        moveWithCollision(deltaTime, world);
                    }
                    updateMovementProgress(hadVelocity, deltaTime);
                    return;
                }
                updateFamilyFollower(world, deltaTime);
                boolean hadVelocity = velocity != null && velocity.length() > 0;
                if (velocity != null && velocity.length() > 0) {
                    moveWithCollision(deltaTime, world);
                }
                updateMovementProgress(hadVelocity, deltaTime);
                return;
            }

            if (isCommittedInteractionState()) {
                if (currentState != null) currentState.execute(this, world, deltaTime);
                updateFamilyBehavior(world, deltaTime);

                boolean hadVelocity = velocity != null && velocity.length() > 0;
                if (velocity != null && velocity.length() > 0) {
                    moveWithCollision(deltaTime, world);
                }
                updateMovementProgress(hadVelocity, deltaTime);
                return;
            }

            // Cập nhật bộ não năng động khi đói (Dynamic Strategy Switch)
            if (this instanceof Herbivore) {
                if (this.hunger >= this.maxHunger * 0.85) {
                    if (!(this.strategy instanceof ai.strategy.AggressiveStrategy)) {
                        this.setStrategy(new ai.strategy.AggressiveStrategy());
                    }
                } else if (this.hunger < this.maxHunger * 0.50) {
                    if (this.strategy instanceof ai.strategy.AggressiveStrategy) {
                        this.restoreDefaultStrategy();
                    }
                }
            }

            if (strategy != null && !(currentState instanceof MateSearchState)) strategy.apply(this, world, deltaTime);
            if (currentState != null) currentState.execute(this, world, deltaTime);
            updateFamilyBehavior(world, deltaTime);

            boolean hadVelocity = velocity != null && velocity.length() > 0;
            if (velocity != null && velocity.length() > 0) {
                moveWithCollision(deltaTime, world);
            }
            updateMovementProgress(hadVelocity, deltaTime);
        }
    }

    private boolean isCommittedInteractionState() {
        if (currentState == null) return false;
        String name = currentState.getName();
        return "EATING".equals(name)
            || "DRINKING".equals(name)
            || "CHASING".equals(name)
            || "ATTACKING".equals(name)
            || "FLEEING".equals(name)
            || "RESTING".equals(name);
    }


    private void moveWithCollision(double deltaTime, World world) {
        if (velocity != null && velocity.length() > 2.0) {
            footstepTimer -= deltaTime;
            if (footstepTimer <= 0) {
                if (movementType == MovementType.AQUATIC) {
                    util.SoundManager.playSFX(util.SoundManager.SoundType.FISH_SPLASH, this, 0.15);
                    footstepTimer = 1.0 + Math.random() * 0.5;
                } else {
                    boolean isRunning = false;
                    if (currentState != null) {
                        String stateName = currentState.getName();
                        isRunning = "FLEEING".equals(stateName) || "CHASING".equals(stateName);
                    }

                    if (this instanceof Elephant) {
                        util.SoundManager.playSFX(util.SoundManager.SoundType.ELEPHANT_FOOTSTEP, this);
                        footstepTimer = 0.8;
                    } else if (this instanceof Deer) {
                        if (isRunning) {
                            util.SoundManager.playSFX(util.SoundManager.SoundType.DEER_GALLOP, this, 0.75);
                            footstepTimer = 0.5;
                        } else {
                            util.SoundManager.playSFX(util.SoundManager.SoundType.DEER_GALLOP, this, 0.16);
                            footstepTimer = 1.4;
                        }
                    } else if (this instanceof Rabbit) {
                        if (isRunning) {
                            util.SoundManager.playSFX(util.SoundManager.SoundType.DEER_GALLOP, this, 0.38);
                            footstepTimer = 0.4;
                        } else {
                            util.SoundManager.playSFX(util.SoundManager.SoundType.DEER_GALLOP, this, 0.08);
                            footstepTimer = 1.7;
                        }
                    } else if (this instanceof Wolf || this instanceof Tiger) {
                        if (isRunning) {
                            util.SoundManager.playSFX(util.SoundManager.SoundType.DEER_GALLOP, this, 0.20);
                            footstepTimer = 0.5;
                        } else {
                            util.SoundManager.playSFX(util.SoundManager.SoundType.DEER_GALLOP, this, 0.06);
                            footstepTimer = 1.3;
                        }
                    } else if (this instanceof Hunter) {
                        if (isRunning) {
                            util.SoundManager.playSFX(util.SoundManager.SoundType.DEER_GALLOP, this, 0.30);
                            footstepTimer = 0.5;
                        } else {
                            util.SoundManager.playSFX(util.SoundManager.SoundType.DEER_GALLOP, this, 0.08);
                            footstepTimer = 1.2;
                        }
                    }
                }
            }
        }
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
        return candidate != null && !world.isPositionBlocked(this, candidate, clearance);
    }

    protected void applySteeringForce(Vector2 steerForce, World world, double maxSpeed, double deltaTime) {
        if (world != null) {
            Vector2 boundaryForce = calculateBoundaryAvoidanceForce(world);
            if (boundaryForce.length() > 0) steerForce = steerForce.add(boundaryForce.scale(2.6));

            Vector2 avoidForce = ai.behavior.SteeringBehaviors.obstacleAvoidance(this, this.velocity, this.visionRange * 0.4, world);
            if (avoidForce.length() > 0) steerForce = steerForce.add(avoidForce.scale(1.8));

            Vector2 separationForce = calculateLocalSeparationForce(world);
            if (separationForce.length() > 0) steerForce = steerForce.add(separationForce.scale(2.2));
        }

        this.velocity = this.velocity.add(steerForce.scale(deltaTime * 12.0));
        if (this.velocity.length() > maxSpeed) this.velocity = this.velocity.normalize().scale(maxSpeed);
    }

    private Vector2 calculateBoundaryAvoidanceForce(World world) {
        if (world == null || position == null) return new Vector2(0, 0);

        double clearance = Math.max(world.getMovementClearance(this), this.getBodyRadius() + 14.0);
        double margin = clearance + Math.max(34.0, this.getBodyRadius() * 1.8);
        Vector2 force = new Vector2(0, 0);

        if (position.getX() < margin) {
            force = force.add(new Vector2((margin - position.getX()) / margin, 0));
        } else if (position.getX() > world.getWidth() - margin) {
            force = force.add(new Vector2(-(position.getX() - (world.getWidth() - margin)) / margin, 0));
        }

        if (position.getY() < margin) {
            force = force.add(new Vector2(0, (margin - position.getY()) / margin));
        } else if (position.getY() > world.getHeight() - margin) {
            force = force.add(new Vector2(0, -(position.getY() - (world.getHeight() - margin)) / margin));
        }

        return force.length() == 0 ? force : force.normalize().scale(maxSpeedForBoundary());
    }

    private double maxSpeedForBoundary() {
        return Math.max(18.0, speed * 0.75);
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

            // THUẬT TOÁN NHƯỜNG ĐƯỜNG PHÂN CẤP (Hierarchy Yielding)
            boolean thisIsPredator = this.isPredator();
            boolean otherIsPredator = other.isPredator();
            boolean thisIsFearless = this.isFearless();
            boolean otherIsFearless = other.isFearless();

            int thisPriority = 0;
            if (thisIsFearless) thisPriority += 2;
            if (thisIsPredator) thisPriority += 1;

            int otherPriority = 0;
            if (otherIsFearless) otherPriority += 2;
            if (otherIsPredator) otherPriority += 1;

            if (thisPriority < otherPriority) {
                // Loài yếu/nhỏ chủ động nhường đường -> Chịu lực đẩy mạnh hơn để tránh xa
                force = force.add(away.scale(Math.max(0, strength) * 3.5));
            } else if (thisPriority > otherPriority) {
                // Loài mạnh/to có quyền ưu tiên di chuyển -> Hầu như phớt lờ lực đẩy từ con nhỏ
                force = force.add(away.scale(Math.max(0, strength) * 0.1));
            } else {
                // Cùng cấp ưu tiên di chuyển, so sánh kích thước cơ thể
                if (this.getSize() < other.getSize() * 0.9) {
                    force = force.add(away.scale(Math.max(0, strength) * 2.5));
                } else if (this.getSize() > other.getSize() * 1.1) {
                    force = force.add(away.scale(Math.max(0, strength) * 0.2));
                } else {
                    // Kích thước tương đương -> Lực đẩy cân bằng đôi bên
                    force = force.add(away.scale(Math.max(0, strength)));
                }
            }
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
        Vector2 actualTarget = target;
        double terrainModifier = world.getTerrainModifierFor(this);
        double maxSpeed = this.speed * terrainModifier;

        if (unstuckTimer > 0 && unstuckDirection != null && unstuckDirection.length() > 0) {
            actualTarget = this.position.add(unstuckDirection.scale(85.0));
            maxSpeed = this.speed * terrainModifier * 0.75;
            unstuckTimer -= deltaTime;
        }

        Vector2 steer = ai.behavior.SteeringBehaviors.seek(this.position, actualTarget, maxSpeed, this.velocity);
        applySteeringForce(steer, world, maxSpeed, deltaTime);
    }

    private void updateMovementProgress(boolean expectedMovement, double deltaTime) {
        if (position == null) return;

        if (lastProgressPosition == null) {
            lastProgressPosition = position;
            return;
        }

        double moved = position.distanceTo(lastProgressPosition);
        if (!expectedMovement || moved > 1.2) {
            stuckTimer = 0;
            lastProgressPosition = position;
            return;
        }

        stuckTimer += deltaTime;
        if (stuckTimer >= 0.9) {
            beginUnstuckManeuver();
            stuckTimer = 0;
            lastProgressPosition = position;
        }
    }

    private void beginUnstuckManeuver() {
        Vector2 base = velocity != null && velocity.length() > 0 ? velocity.normalize() : wanderDirection;
        if (base == null || base.length() == 0) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            base = new Vector2(Math.cos(angle), Math.sin(angle));
        }

        unstuckDirection = random.nextBoolean() ? base.perpendicular() : base.perpendicular().scale(-1.0);
        unstuckTimer = 0.75;
        wanderTimer = 0;
    }

    public void setAnimationState(AnimalState state) { this.setState(state); }
    public double getAttackRange() { return attackRange; }
    public double getAttackSpeed() { return attackSpeed; }
    public double getAttackCooldown() { return attackCooldown; }
    public void setAttackCooldown(double cooldown) { this.attackCooldown = Math.max(0, cooldown); }
    public double getAttackDamage() {
        if (!alive || damage <= 0) return 0;
        return damage;
    }
    public double getFamilyAttackDamage() {
        if (!hasFamily()) return getAttackDamage();
        return familyGroup.getTotalAttackDamage();
    }
    public double getStamina() { return stamina; }

    public void decreaseStamina(double amount) { this.stamina = Math.max(0, this.stamina - amount); }
    public void recoverStamina(double amount) { this.stamina = Math.min(this.maxStamina, this.stamina + amount); }
    public void increaseEnergy(double amount) { this.rest(amount); }
    public void dealDamageTo(Entity target) {
        if (target == null || !target.isAlive()) return;

        if (target instanceof Animal) {
            Animal targetAnimal = (Animal) target;
            targetAnimal.rememberAttacker(this);

            double strengthSelf = this.getFamilyCombatStrength();
            double strengthTarget = targetAnimal.getFamilyCombatStrength();

            double baseDmgToTarget = this.getFamilyAttackDamage();
            double baseDmgToSelf = targetAnimal.getFamilyAttackDamage();

            double dmgToTarget = baseDmgToTarget;
            double dmgToSelf = 0;

            double totalStrength = strengthSelf + strengthTarget;
            if (totalStrength > 0) {
                double ratioSelf = strengthSelf / totalStrength;
                double ratioTarget = strengthTarget / totalStrength;

                // Scale damage: stronger side deals more and takes less damage.
                // Multiplying by (ratio/0.5) keeps damage unchanged if strengths are equal.
                dmgToTarget = baseDmgToTarget * (ratioSelf / 0.5);
                dmgToSelf = baseDmgToSelf * (ratioTarget / 0.5);
            }

            // Apply damage to target
            if (dmgToTarget > 0) {
                targetAnimal.takeDamage(dmgToTarget);
                GameLogger.logAttack(this, targetAnimal, dmgToTarget);
            }

            // Apply retaliatory damage to attacker
            if (dmgToSelf > 0) {
                this.takeDamage(dmgToSelf);
                GameLogger.logAttack(targetAnimal, this, dmgToSelf);
            }
        } else {
            // Target is not an animal (e.g., a plant)
            double attackDamage = getFamilyAttackDamage();
            if (attackDamage > 0) {
                target.takeDamage(attackDamage);
            }
        }
    }

    public Entity getCombatTarget() {
        if (currentState instanceof ChaseState) {
            return ((ChaseState) currentState).getTarget();
        }
        if (currentState instanceof AttackState) {
            return ((AttackState) currentState).getTarget();
        }
        return null;
    }

    // [FIXED] Tích hợp cờ Traits vào Radar
    public boolean detectsPredator(World world) {
        if (world == null || this.isPredator() || this.isFearless()) return false;
        return world.findNearestVisiblePredator(this.position, this.visionRange).isPresent();
    }

    public boolean detectsPredatorWithinDangerRange(World world) {
        if (world == null || this.isPredator() || this.isFearless()) return false;
        Optional<Carnivore> predatorOpt = world.findNearestVisiblePredator(this.position, this.visionRange);
        if (predatorOpt.isPresent()) {
            double distance = this.position.distanceTo(predatorOpt.get().getPosition());
            double hungerRatio = this.hunger / this.maxHunger;
            double recklessnessMultiplier = 1.0 - (hungerRatio * 0.7);
            double dangerThreshold = this.visionRange * 0.55 * recklessnessMultiplier;
            return distance <= dangerThreshold;
        }
        return false;
    }

    public Entity getActiveThreat(World world) {
        if (!alive || world == null) return null;
        if (lastAttacker != null && lastAttacker.isAlive()) return lastAttacker;

        Animal chasing = getChasingOrAttackingPredator(world);
        if (chasing != null && chasing.isAlive()) return chasing;

        if (isFearless()) return null;

        if (isPredator()) {
            Optional<Animal> threat = world.findNearestVisibleThreatFor(this);
            return threat.orElse(null);
        }

        Optional<Carnivore> predatorOpt = world.findNearestVisiblePredator(this.position, this.visionRange);
        if (predatorOpt.isPresent()) {
            Carnivore predator = predatorOpt.get();
            double distance = this.position.distanceTo(predator.getPosition());
            double hungerRatio = this.hunger / this.maxHunger;
            double recklessnessMultiplier = 1.0 - (hungerRatio * 0.7);
            double dangerThreshold = this.visionRange * 0.55 * recklessnessMultiplier;
            if (distance <= dangerThreshold) return predator;
        }
        return null;
    }

    public boolean isUnderAttackOrThreatened(World world) {
        return getActiveThreat(world) != null;
    }

    public Animal getChasingOrAttackingPredator(World world) {
        if (world == null || !alive) return null;
        for (Animal other : world.getAnimals()) {
            if (other == this || !other.isAlive()) continue;
            State otherState = other.getCurrentState();
            if (otherState instanceof ChaseState && ((ChaseState) otherState).getTarget() == this) {
                return other;
            }
            if (otherState instanceof AttackState && ((AttackState) otherState).getTarget() == this) {
                return other;
            }
        }
        return null;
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

    protected double getHungerDecayMultiplier() {
        return 1.0;
    }

    public double edgeDistanceTo(Entity entity) {
        if (entity == null || entity.getPosition() == null) return Double.MAX_VALUE;
        double otherRadius = entity.getSize() * 0.5;
        return Math.max(0.0, this.position.distanceTo(entity.getPosition()) - this.getBodyRadius() - otherRadius);
    }
}
