package config;

/**
 * Species-specific configuration for all animal types.
 * Eliminates constructor parameter explosion and hardcoded values.
 */
public class AnimalSpecies {
    
    // ==========================================
    // SPECIES DEFINITIONS
    // ==========================================
    public static final AnimalSpecies WOLF = new AnimalSpecies(
        "Wolf",
        22,      // size
        120,     // maxHealth
        100,     // maxHunger
        100,     // maxThirst
        100,     // maxEnergy
        8,       // attackRange: bite reach from body edge, not center distance
        75.0,    // [FIXED] speed (Tăng từ 3.5 lên 75.0 pixel/giây)
        400,     // visionRange
        0.9,     // attackCooldown seconds: rabbit dies in ~1-2s, deer ~3s
        22       // damage: rabbit 30 HP dies in 2 hits, deer 80 HP dies in 4 hits
    );
    
    public static final AnimalSpecies RABBIT = new AnimalSpecies(
        "Rabbit",
        8,       // size
        30,      // maxHealth
        40,      // maxHunger
        40,      // maxThirst
        60,      // maxEnergy
        40,      // attackRange
        55.0,    // [FIXED] speed (Tăng từ 1.8 lên 55.0 pixel/giây)
        200,     // visionRange
        5,       // attackSpeed
        2        // damage
    );
    
    public static final AnimalSpecies DEER = new AnimalSpecies(
        "Deer",
        18,      // size
        80,      // maxHealth
        90,      // maxHunger
        90,      // maxThirst
        100,     // maxEnergy
        45,      // attackRange
        65.0,    // [FIXED] speed (Tăng từ 2.5 lên 65.0 pixel/giây)
        300,     // visionRange
        20,      // attackSpeed
        5        // damage
    );
    
    public static final AnimalSpecies ELEPHANT = new AnimalSpecies(
        "Elephant",
        40,      // size
        200,     // maxHealth
        180,     // maxHunger
        150,     // maxThirst
        150,     // maxEnergy
        100,     // attackRange
        35.0,    // [FIXED] speed (Tăng từ 1.8 lên 35.0 pixel/giây)
        350,     // visionRange
        30,      // attackSpeed
        35       // damage
    );
    
    // ==========================================
    // FIELD DEFINITIONS
    // ==========================================
    public final String name;
    public final double size;
    public final double maxHealth;
    public final double maxHunger;
    public final double maxThirst;
    public final double maxEnergy;
    public final double attackRange;
    public final double speed;
    public final double visionRange;
    public final double attackSpeed;
    public final double damage;
    
    // ==========================================
    // CONSTRUCTOR
    // ==========================================
    private AnimalSpecies(String name, double size, double maxHealth,
                         double maxHunger, double maxThirst, double maxEnergy,
                         double attackRange, double speed, double visionRange,
                         double attackSpeed, double damage) {
        this.name = name;
        this.size = size;
        this.maxHealth = maxHealth;
        this.maxHunger = maxHunger;
        this.maxThirst = maxThirst;
        this.maxEnergy = maxEnergy;
        this.attackRange = attackRange;
        this.speed = speed;
        this.visionRange = visionRange;
        this.attackSpeed = attackSpeed;
        this.damage = damage;
    }
    
    @Override
    public String toString() {
        return String.format("AnimalSpecies{%s: health=%f, speed=%f, vision=%f}",
            name, maxHealth, speed, visionRange);
    }
}