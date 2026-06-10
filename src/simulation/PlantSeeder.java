package simulation;

import world.World;
import entities.plants.Plant;
import entities.plants.Grass;
import geometry.Vector2; 

public class PlantSeeder {
    
    // Reference to the game world environment
    private final World world;

    // Constructor: Links the seeder to the specific game world
    public PlantSeeder(World world) {
        this.world = world;
    }

    // Receives mouse click coordinates and spawns a grass entity
    public void plantSeed(int x, int y) {
        System.out.println("Planting seed at coordinates: X = " + x + ", Y = " + y);

        // 1. Convert raw x, y integers into a standard Vector2 coordinate
        Vector2 position = new Vector2(x, y);

        // 2. Instantiate a Grass object with a unique ID based on current time
        Plant new_plant = new Grass("grass_" + System.currentTimeMillis(), position);
        
        // 3. Add the new plant to the World's entity manager to render it
        this.world.addPlant(new_plant); 
    }

    public void plantTree(int x, int y) {
        System.out.println("🌳 Planting tree at coordinates: X = " + x + ", Y = " + y);

        Vector2 position = new Vector2(x, y);

        // Tạo ra một cái cây (Tree) thay vì cỏ (Grass)
        Plant new_tree = new entities.plants.Tree("tree_" + System.currentTimeMillis(), position);
        
        this.world.addPlant(new_tree); 
    }
}