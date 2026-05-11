package environment;

import geometry.PolygonShape;
import geometry.Vector2;

public class Lake extends EnvironmentObject {
	private double waterAmount;
	
	public Lake(String id, Vector2 position, PolygonShape shape, boolean blocksMovement, double waterAmount) {
		super(id, position, shape, blocksMovement);
		
		if (waterAmount <= 0) throw new IllegalArgumentException("Water amount must be positive");

	    this.waterAmount = waterAmount;
	}
	
	public double getWaterAmount() {
		return waterAmount;
	}
	
	public boolean canDrinkFrom(Vector2 position, double range) {
		if (position == null || range < 0) return false;

	    if (contains(position)) {
	        return true;
	    }

	    for (Vector2 point : shape.getPoints()) {
	        if (position.distanceTo(point) <= range) {
	        	return true;
	        }
	    }

	    return false;
	}
	
	public double drink(double amount) {
		if (amount <= 0 || waterAmount <= 0) return 0; 
		
		double actualAmount = Math.min(amount, waterAmount);
	    waterAmount -= actualAmount;

	    return actualAmount;
	}
}
