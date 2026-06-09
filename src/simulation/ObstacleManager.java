package simulation;

import world.World;
import geometry.Vector2;
import geometry.PolygonShape;
import environment.Lake;

public class ObstacleManager {
    
    private final World world;

    public ObstacleManager(World world) {
        this.world = world;
    }

    public void placeLake(int x, int y) {
        System.out.println("Placing Lake at: X = " + x + ", Y = " + y);
        Vector2 position = new Vector2(x, y);

        PolygonShape lakeShape = null; // Placeholder for actual shape creation logic
        double waterAmount = 100; // Placeholder for water amount
        boolean lake_movement = true; // Placeholder for movement blocking logic
        
        Lake new_lake = new Lake("lake_" + System.currentTimeMillis(), position, lakeShape, lake_movement, waterAmount);
        
        this.world.addLake(new_lake);
    }
}