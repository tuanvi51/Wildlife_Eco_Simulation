package entities.plants;

import entities.Entity;
import geometry.Vector2;

public abstract class Plant extends Entity {
	 protected double growth;
	 protected double maxGrowth;
	 protected double growthRate;
	 protected double nutritionValue;
	 
	 protected Plant (String id, String name, Vector2 position, double size, double maxHealth, double growth, 
			          double maxGrowth, double growthRate, double nutritionValue) {
		 super(id, name, position, size, maxHealth);
		 
		 if (growth < 0) throw new IllegalArgumentException("Growth must not be negative");
		 if (maxGrowth <= 0) throw new IllegalArgumentException("Max growth must be positive");
		 if (growthRate <= 0) throw new IllegalArgumentException("Growth rate must be positive");
		 if (nutritionValue <= 0)     throw new IllegalArgumentException("Nutrition value must be positive");
		 if (growth > maxGrowth) throw new IllegalArgumentException("Growth must not exceed max growth");
		 
		 this.growth = growth;
		 this.maxGrowth = maxGrowth;
		 this.growthRate = growthRate;
		 this.nutritionValue = nutritionValue;
	 }
	 
	 public double getGrowth() {
		 return growth;
	 }
	 
	 public double getMaxGrowth() {
		 return maxGrowth;
	 }
	 
	 public double getGrowthRate() {
		 return growthRate;
	 }
	 
	 public double getNutritionValue() {
		 return nutritionValue;
	 }
	 
	 public boolean isFullyGrown() {
		 return growth >= maxGrowth;
	 }
	 
	 public double harvest (double amount) {
		 if (!alive || amount <= 0) return 0;
		 
		 double eaten = Math.min(amount, nutritionValue);
	     nutritionValue -= eaten;
	     takeDamage(eaten);

	     if (nutritionValue <= 0) {
	    	 die();
	     }

	     return eaten;
	  }
	 
	 @Override 
	 public void update(double deltaTime) {
		 if (deltaTime <= 0 || !alive) return;
		 
		 if (!isFullyGrown()) {
			 growth += growthRate * deltaTime;
			 if (growth > maxGrowth) growth = maxGrowth;
		 }
	 }
}
