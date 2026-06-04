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
        87,      // visionRange (2/3 of 130)
        0.9,     // attackCooldown seconds
        22,      // attack damage
        70,      // breeding cycle seconds
        8,       // breeding season starts at second 8 of each cycle
        14,      // breeding season duration
        1,       // min offspring
        1,       // max offspring
        0.55,    // child size multiplier
        28,      // food/water care required to mature
        80       // strength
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
        43,      // visionRange (2/3 of 65)
        0,       // attackCooldown: rabbits cannot attack
        0,       // attack damage
        46,      // breeding cycle seconds
        24,      // breeding season starts later than wolf
        12,      // breeding season duration
        2,       // min offspring
        3,       // max offspring
        0.45,    // child size multiplier
        24,      // food/water care required to mature
        10       // strength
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
        67,      // visionRange (2/3 of 100)
        1.6,     // attackCooldown seconds
        4,       // attack damage: deer can retaliate, but weakly
        90,      // breeding cycle seconds
        26,      // breeding season starts after rabbit and wolf
        14,      // breeding season duration
        1,       // min offspring
        2,       // max offspring
        0.5,     // child size multiplier
        80,      // food/water care required to mature
        20       // strength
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
        77,      // visionRange (2/3 of 115)
        1.4,     // attackCooldown seconds
        50,      // attack damage: more than 2x wolf
        180,     // breeding cycle seconds: slower than all other species
        120,     // breeding season starts much later in each cycle
        16,      // breeding season duration
        1,       // min offspring
        1,       // max offspring
        0.5,     // child size multiplier
        120,     // food/water care required to mature
        250      // strength
    );

    public static final AnimalSpecies TIGER = new AnimalSpecies(
        "Tiger",
        24,      // size
        140,     // maxHealth
        120,     // maxHunger
        100,     // maxThirst
        110,     // maxEnergy
        12,      // attackRange
        80.0,    // speed
        77,      // visionRange (2/3 of 115)
        1.0,     // attackCooldown seconds
        32,      // attack damage
        120,     // breeding cycle
        40,      // breeding starts
        15,      // breeding duration
        1,       // min offspring
        2,       // max offspring
        0.5,     // child size multiplier
        40,      // care required
        120      // strength
    );

    public static final AnimalSpecies HUNTER = new AnimalSpecies(
        "Hunter",
        20,      // size
        100,     // maxHealth
        100,     // maxHunger
        100,     // maxThirst
        100,     // maxEnergy
        30,      // attackRange (rifle shot range - reduced to minimum)
        26.0,    // speed (reduced from 50.0 to prevent running like wolf)
        87,      // visionRange (2/3 of 130)
        2.0,     // attackCooldown
        40,      // damage
        999999,  // no breeding cycle
        0,
        0,
        0,
        0,
        1.0,
        0,
        180      // strength
    );

    public static final AnimalSpecies FISH = new AnimalSpecies(
        "Fish",
        6,       // size
        20,      // maxHealth
        30,      // maxHunger
        30,      // maxThirst (infinite in lake)
        50,      // maxEnergy
        0,       // attackRange
        40.0,    // speed
        23,      // visionRange (2/3 of 35)
        0,       // attackCooldown
        0,       // damage
        360,     // breeding cycle: fish reproduce very rarely to avoid population spikes
        300,     // breeding starts near the end of the cycle
        4,       // short breeding duration
        1,       // min offspring
        1,       // max offspring
        0.4,     // child size multiplier
        10,      // care required
        5        // strength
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
    public final double breedingCycleSeconds;
    public final double breedingSeasonStartSeconds;
    public final double breedingSeasonDurationSeconds;
    public final int minOffspring;
    public final int maxOffspring;
    public final double childSizeMultiplier;
    public final double childGrowthCareRequired;
    public final double strength;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================
    private AnimalSpecies(String name, double size, double maxHealth,
                         double maxHunger, double maxThirst, double maxEnergy,
                         double attackRange, double speed, double visionRange,
                         double attackSpeed, double damage,
                         double breedingCycleSeconds,
                         double breedingSeasonStartSeconds,
                         double breedingSeasonDurationSeconds,
                         int minOffspring,
                         int maxOffspring,
                         double childSizeMultiplier,
                         double childGrowthCareRequired,
                         double strength) {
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
        this.breedingCycleSeconds = breedingCycleSeconds;
        this.breedingSeasonStartSeconds = breedingSeasonStartSeconds;
        this.breedingSeasonDurationSeconds = breedingSeasonDurationSeconds;
        this.minOffspring = minOffspring;
        this.maxOffspring = maxOffspring;
        this.childSizeMultiplier = childSizeMultiplier;
        this.childGrowthCareRequired = childGrowthCareRequired;
        this.strength = strength;
    }

    @Override
    public String toString() {
        return String.format("AnimalSpecies{%s: health=%f, speed=%f, vision=%f}",
            name, maxHealth, speed, visionRange);
    }
}
