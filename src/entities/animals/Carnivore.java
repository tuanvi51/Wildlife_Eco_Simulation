package entities.animals;

import geometry.Vector2;

public abstract class Carnivore extends Animal{
	protected double chaseRange;
	protected double chaseSpeedMultiplier;
	protected double attackDamage;
	protected double attackRange;
	
	protected Carnivore (String id, String name, Vector2 position, double size, double maxHealth, 
            double maxHunger, double maxThirst, double maxEnergy, double speed, double chaseSpeedMultiplier, 
            double chaseRange, double attackDamage, double attackRange) {
		super(id, name, position, size, maxHealth, maxHunger, maxThirst, maxEnergy, speed);
		
		if (chaseSpeedMultiplier <= 1) throw new IllegalArgumentException("Chase speed multiplier must be greater than 1");
		if (chaseRange <= 0) throw new IllegalArgumentException("Chase range must be positive");
		if (attackDamage <= 0) throw new IllegalArgumentException("Attack damage must be positive");
		if (attackRange <= 0) throw new IllegalArgumentException("Attack range must be positive");
		
		this.chaseSpeedMultiplier = chaseSpeedMultiplier;
		this.chaseRange = chaseRange;
		this.attackDamage = attackDamage;
		this.attackRange = attackRange;
	}
	
	public void chase (Vector2 preyPosition, double deltaTime) {
		if (preyPosition == null || !alive || energy <= 0 || deltaTime <= 0) return;
		if (!canDetectPrey(preyPosition)) return;
		
		state = AnimalState.SEARCHING_FOOD;
		
		Vector2 direction = preyPosition.subtract(position).normalize();
		velocity = direction.scale(speed * chaseSpeedMultiplier);
		
		move(deltaTime);
		
		energy -= deltaTime * 4;
		if (energy <= 0) energy = 0;
	}

	public boolean canDetectPrey(Vector2 preyPosition) {
	      if (preyPosition == null) return false;

	      return position.distanceTo(preyPosition) <= chaseRange;
	  }
	
	public boolean canAttack(Vector2 preyPosition) {
		if (preyPosition == null) return false;
		
		return position.distanceTo(preyPosition) <= attackRange;
	}
	
	public void attack (Animal prey) {
		if (prey == null || !alive || !prey.isAlive()) return;
	    if (!canAttack(prey.getPosition())) return;
	    
	    state = AnimalState.ATTACKING;
		prey.takeDamage(attackDamage);
		
		if (!prey.isAlive()) {
	          state = AnimalState.EATING;
	          eat(prey.getSize());
	      }
	  }
}
