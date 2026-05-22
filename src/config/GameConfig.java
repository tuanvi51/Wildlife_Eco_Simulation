package config;

/**
 * Centralized configuration for all magic numbers and constants.
 * Eliminates hardcoded values throughout the codebase.
 */
public class GameConfig {
    
    // ==========================================
    // WORLD SETTINGS
    // ==========================================
    public static final int WORLD_WIDTH = 1200;
    public static final int WORLD_HEIGHT = 800;
    public static final int SPATIAL_GRID_CELL_SIZE = 100;
    
    // ==========================================
    // PHYSICS & TIMING
    // ==========================================
    public static final double TIME_STEP = 1.0 / 60.0;  // 60 FPS
    public static final double MAX_DELTATIME = 0.25;   // Prevent spiral of death
    
    // ==========================================
    // AI - VISION & DETECTION
    // ==========================================
    public static final double DEFAULT_VISION_RANGE = 150.0;
    public static final double PREDATOR_VISION_RANGE = 300.0;
    public static final double DEFAULT_ATTACK_RANGE = 15.0;
    
    // ==========================================
    // AI - BEHAVIOR THRESHOLDS
    // ==========================================
    public static final double HUNGER_ALERT_LEVEL = 0.7;       // 70% full = hungry
    public static final double THIRST_ALERT_LEVEL = 0.7;       // 70% full = thirsty
    public static final double ENERGY_SLEEP_THRESHOLD = 0.3;   // Sleep when energy < 30%
    public static final double ENERGY_WAKE_THRESHOLD = 0.95;   // Wake when energy > 95%
    
    // ==========================================
    // AI - FLEE & COMBAT
    // ==========================================
    public static final double FLEE_THRESHOLD = 55.0;          // Flee when predator closer than this
    public static final double FLEE_SCORE_BONUS = 1.5;         // Multiply flee score by this
    public static final double FLEE_SPEED_MULTIPLIER = 1.8;    // Move at 1.5x speed when fleeing
    
    // ==========================================
    // AI - MOVEMENT MODIFIERS
    // ==========================================
    public static final double CHASE_SPEED_MULTIPLIER = 1.8;   // Carnivore chasing prey
    public static final double WANDER_SPEED_MULTIPLIER = 0.6;  // Idle roaming speed - much faster
    public static final double TERRAIN_WATER_SLOWDOWN = 0.6;   // 60% speed in water
    
    // ==========================================
    // AI - UTILITY SCORING
    // ==========================================
    public static final double SLEEP_SCORE_BASE = 100.0;
    public static final double HYSTERESIS_BONUS = 40.0;        // Stick with current action
    public static final double WANDER_SCORE_DEFAULT = 20.0;
    
    // ==========================================
    // RESOURCE DECAY RATES (per second) - FAST for testing
    // ==========================================
    public static final double HUNGER_DECAY_RATE = 0.25;       // Hungry in 4 seconds (100/0.25)
    public static final double THIRST_DECAY_RATE = 0.25;       // Thirsty in 4 seconds
    public static final double ENERGY_DECAY_RATE = 0.15;       // Tired in 6-7 seconds
    public static final double STAMINA_DECAY_CHASE = 2.0;      // While chasing/fleeing
    
    // ==========================================
    // INTERACTION DISTANCES
    // ==========================================
    public static final double EATING_INTERACTION_DISTANCE = 20.0;
    public static final double DRINKING_INTERACTION_DISTANCE = 20.0;
    
    // ==========================================
    // DEBUG & LOGGING
    // ==========================================
    public static final boolean DEBUG_AI = false;
    public static final boolean DEBUG_UTILITY = false;
    public static final boolean DEBUG_STEERING = false;
    public static final boolean DEBUG_INTERACTIONS = false;
    public static final boolean DEBUG_RENDERING = false;
    
    // ==========================================
    // RENDERING
    // ==========================================
    public static final boolean RENDER_DEBUG_GRID = false;
    public static final boolean RENDER_VISION_RANGES = false;
    public static final boolean RENDER_PATHFINDING = false;
    
}
