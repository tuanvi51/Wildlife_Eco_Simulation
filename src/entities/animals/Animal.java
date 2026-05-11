package entities.animals;

import entities.Entity;
import geometry.Vector2;

import java.util.Random;

public abstract class Animal extends Entity {
	protected double hunger;
	protected double thirst;
	protected double energy;
	protected double speed;

	protected double maxHunger;
	protected double maxThirst;
	protected double maxEnergy;

	protected AnimalState state;
	protected Vector2 wanderDirection;
	protected double wanderTimer;
	protected Random random;

	protected Animal(String id, String name, Vector2 position, double size, double maxHealth, double maxHunger, double maxThirst, double maxEnergy, double speed) {
		super(id, name, position, size, maxHealth);

		if (maxHunger <= 0) throw new IllegalArgumentException("Max hunger must be positive");
		if (maxThirst <= 0) throw new IllegalArgumentException("Max thirst must be positive");
		if (maxEnergy <= 0) throw new IllegalArgumentException("Max energy must be positive");
		if (speed <= 0)     throw new IllegalArgumentException("Speed must be positive");

		this.maxHunger = maxHunger;
		this.maxThirst = maxThirst;
		this.maxEnergy = maxEnergy;

		this.hunger = 0;
		this.thirst = 0;
		this.energy = maxEnergy;
		this.speed = speed;
		this.state = AnimalState.IDLE;
		this.wanderDirection = new Vector2(0, 0);
		this.wanderTimer = 0;
		this.random = new Random();
	}

	public double getHunger() {
		return hunger;
	}

	public double getThirst() {
		return thirst;
	}

	public double getEnergy() {
		return energy;
	}

	public double getSpeed() {
		return speed;
	}

	public AnimalState getState() {
		return state;
	}

	public boolean needsFood() {
		return hunger >= maxHunger * 0.7;
	}

	public boolean needsWater() {
		return thirst >= maxThirst * 0.7;
	}

	public void eat(double amount) {
		if (amount <= 0) return;

		hunger -= amount;
		if (hunger < 0) hunger = 0;
	}

	public void drink(double amount) {
		if (amount <= 0) return;

		thirst -= amount;
		if (thirst < 0) thirst = 0;
	}

	public void rest(double amount) {
		if (amount <= 0) return;

		energy += amount;
		if (energy > maxEnergy) energy = maxEnergy;
	}

	public void moveToward(Vector2 target, double deltaTime) {
		if (target == null || !alive || energy <= 0 || deltaTime <= 0) return;

		Vector2 direction = target.subtract(position).normalize();
		velocity = direction.scale(speed);

		move(deltaTime);

		energy -= deltaTime * 2;
		if (energy < 0) energy = 0;
	}

	public void wander(double deltaTime) {
		if (!alive || energy <= 0 || deltaTime <= 0) return;

		wanderTimer -= deltaTime;
		if (wanderTimer <= 0 || wanderDirection.length() == 0) {
			double angle = random.nextDouble() * Math.PI * 2.0;
			wanderDirection = new Vector2(Math.cos(angle), Math.sin(angle));
			wanderTimer = 1.0 + random.nextDouble() * 2.0;
		}

		state = AnimalState.WANDERING;
		velocity = wanderDirection.scale(speed * 0.35);
		move(deltaTime);

		energy -= deltaTime * 0.4;
		if (energy < 0) energy = 0;
	}

	@Override
	public void update(double deltaTime) {
		if (deltaTime <= 0) return;
		if (!alive) {
			state = AnimalState.DEAD;
			return;
		}

		hunger += deltaTime * 0.5;
		thirst += deltaTime * 0.8;

		if (hunger > maxHunger)
			hunger = maxHunger;
		if (thirst > maxThirst)
			thirst = maxThirst;

		if (hunger >= maxHunger || thirst >= maxThirst) {
			takeDamage(deltaTime * 3);
			if (!alive) {
				state = AnimalState.DEAD;
				return;
			}
		}

		if (needsWater()) {
			state = AnimalState.SEARCHING_WATER;
		} else if (needsFood()) {
			state = AnimalState.SEARCHING_FOOD;
		} else {
			state = AnimalState.IDLE;
		}
	}
}
