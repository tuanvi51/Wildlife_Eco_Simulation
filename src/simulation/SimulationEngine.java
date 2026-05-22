package simulation;

import world.World;
import config.GameConfig;

public class SimulationEngine {
    private final World world;
    private final InteractionSystem interactionSystem;
    
    // Fixed Physics Timestep: 60 FPS
    private static final double TIME_STEP = GameConfig.TIME_STEP;
    private double accumulator = 0.0;

    public SimulationEngine(World world) {
        if (world == null) throw new IllegalArgumentException("World must not be null");
        this.world = world;
        this.interactionSystem = new InteractionSystem(32, 8, 10);
    }

    public void update(double deltaTime) {
        if (deltaTime <= 0) return;
        
        // Prevent "Spiral of Death" (lag cascading) when game is heavily lagged
        if (deltaTime > GameConfig.MAX_DELTATIME) {
            deltaTime = GameConfig.MAX_DELTATIME;
        }
        
        accumulator += deltaTime;

        // Fixed Timestep Loop: Ensures deterministic physics and AI
        while (accumulator >= TIME_STEP) {
            world.update(TIME_STEP);
            interactionSystem.update(world, TIME_STEP);
            accumulator -= TIME_STEP;
        }
    }
}