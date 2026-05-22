package entities;

import geometry.Vector2;
import world.World; // [FIXED] Import World

public abstract class Entity {
	protected String id;
	protected String name;
	protected Vector2 position;
	protected Vector2 velocity;
	protected double size;
	protected double health;
	protected double maxHealth;
	protected boolean alive;
	
	protected Entity (String id, String name, Vector2 position, double size, double maxHealth) {
		if (name == null) throw new IllegalArgumentException("Name must not be null"); 
		if (position == null) throw new IllegalArgumentException("Position must not be null");
		if (size <= 0) throw new IllegalArgumentException("Size must be positive");
		if (maxHealth <= 0) throw new IllegalArgumentException("Max health must be positive");
		
		this.id = id;
		this.name = name;
		this.position = position;
		this.velocity = new Vector2(0, 0);
		this.size = size;
		this.health = maxHealth;
		this.maxHealth = maxHealth;
		this.alive = true;
	}
	
	public String getId() { return id; }
	public String getName() { return name; }
	public Vector2 getPosition() { return position; }
	public Vector2 getVelocity() { return velocity; }
	public double getSize() { return size; }
	public double getHealth() { return health; }
	public double getMaxHealth() { return maxHealth; }
	public boolean isAlive() { return alive; }
	
	public void setPosition(Vector2 position) {
		if (position == null) return;
		this.position = position;
	}
	
	public void setVelocity(Vector2 velocity) {
		if (velocity == null) { this.velocity = new Vector2(0, 0); return; }
		this.velocity = velocity;
	}
	
	public void move(double deltaTime) {
		if (!alive) return;
	    position = position.add(velocity.scale(deltaTime));
	}

	public void takeDamage(double amount) {
		if (amount <= 0 || !alive) return;
		health -= amount;
		if (health <= 0) die();
	}
	
	public void heal(double amount) {
		if (amount <= 0 || !alive) return;
		health += amount;
		if (health > maxHealth) health = maxHealth;
	}
	
	public void die() { health = 0; alive = false; }
	
	// [FIXED] Chuẩn hóa hợp đồng Interface, truyền World vào ngay từ lớp cha
	public abstract void update(double deltaTime, World world);
}