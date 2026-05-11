package world;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

import geometry.Vector2;
import entities.animals.Animal;
import entities.animals.Carnivore;
import entities.animals.Herbivore;
import entities.plants.Plant;
import environment.Lake;

public class World {
	private int width;
	private int height;

	private List<Animal> animals;
	private List<Herbivore> herbivores;
	private List<Carnivore> carnivores;
	private List<Plant> plants;
	private List<Lake> lakes;
	
	public World(int width, int height) {
	    if (width <= 0) throw new IllegalArgumentException("Width must be positive");
	    if (height <= 0) throw new IllegalArgumentException("Height must be positive");

	    this.width = width;
	    this.height = height;

	    this.animals = new ArrayList<Animal>();
	    this.herbivores = new ArrayList<Herbivore>();
	    this.carnivores = new ArrayList<Carnivore>();
	    this.plants = new ArrayList<Plant>();
	    this.lakes = new ArrayList<Lake>();
	}
	
	public int getWidth() {
		return width;
	}
	
	public int getHeight() {
		return height;
	}
	
	public List<Animal> getAnimals() {
		return Collections.unmodifiableList(animals);
	}
	
	public List<Carnivore> getCarnivores() {
		return Collections.unmodifiableList(carnivores);
	}
	
	public List<Herbivore> getHerbivores() {
		return Collections.unmodifiableList(herbivores);
	}
	
	public List<Plant> getPlants() {
		return Collections.unmodifiableList(plants);
	}
	
	public List<Lake> getLakes() {
		return Collections.unmodifiableList(lakes);
	}
	
	public void update(double deltaTime) 
	{
		if (deltaTime <= 0) return;

	    for (Animal animal : animals) {
	        animal.update(deltaTime);
	    }

	    for (Plant plant : plants) {
	        plant.update(deltaTime);
	    }
	}
	
	public Lake findNearestLake(Vector2 position) {
		if (position == null) return null;
	    Lake nearest = null;
	    double nearestDistance = Double.MAX_VALUE;
	
	    for (Lake lake : lakes) {
	    	double distance = position.distanceTo(lake.getPosition());
	        if (distance < nearestDistance) {
	            nearestDistance = distance;
	            nearest = lake;
	        }
	    }
	
	    return nearest;
	}
	
	public Plant findNearestPlant(Vector2 position) {
		if (position == null) return null;
	    Plant nearest = null;
	    double nearestDistance = Double.MAX_VALUE;
	
	    for (Plant plant : plants) {
	    	if (!plant.isAlive()) continue;
	    	double distance = position.distanceTo(plant.getPosition());
	        if (distance < nearestDistance) {
	            nearestDistance = distance;
	            nearest = plant;
	        }
	    }
	
	    return nearest;
	}
	
	public Herbivore findNearestPrey(Vector2 position) {
		if (position == null) return null;
	    Herbivore nearest = null;
	    double nearestDistance = Double.MAX_VALUE;
	
	    for (Herbivore herbivore : herbivores) {
	    	if (!herbivore.isAlive()) continue;
	    	double distance = position.distanceTo(herbivore.getPosition());
	        if (distance < nearestDistance) {
	            nearestDistance = distance;
	            nearest = herbivore;
	        }
	    }
	
	    return nearest;
	}

	public Carnivore findNearestPredator(Vector2 position) {
		if (position == null) return null;
	    Carnivore nearest = null;
	    double nearestDistance = Double.MAX_VALUE;
	
	    for (Carnivore carnivore : carnivores) {
	    	if (!carnivore.isAlive()) continue;
	    	double distance = position.distanceTo(carnivore.getPosition());
	        if (distance < nearestDistance) {
	            nearestDistance = distance;
	            nearest = carnivore;
	        }
	    }
	
	    return nearest;
	}
	
	public void addAnimal(Animal animal) {
	    if (animal == null) return;

	    animals.add(animal);

	    if (animal instanceof Herbivore) {
	        herbivores.add((Herbivore) animal);
	    }

	    if (animal instanceof Carnivore) {
	        carnivores.add((Carnivore) animal);
	    }
	}
	
	public void addPlant(Plant plant) {
		if (plant == null) return;
		plants.add(plant);
	}
	
	public void addLake(Lake lake) {
		if (lake == null) return;
		lakes.add(lake);
	}
	
}
