package environment;

import entities.animals.Animal;
import entities.animals.Carnivore;
import entities.animals.Herbivore;
import entities.animals.Hunter;
import entities.animals.Rabbit;

public class TerrainEffectSystem {

    private TerrainEffectSystem() {
    }

    public static double getSpeedModifier(Animal animal, TerrainType terrainType, double zoneModifier) {
        if (animal == null || terrainType == null) return Math.max(0.1, zoneModifier);

        double animalModifier = 1.0;

        switch (terrainType) {
            case FOREST:
                animalModifier = getForestModifier(animal);
                break;
            case GRASS:
                animalModifier = getGrassModifier(animal);
                break;
            default:
                animalModifier = 1.0;
                break;
        }

        return clamp(zoneModifier * animalModifier, 0.25, 1.6);
    }

    private static double getForestModifier(Animal animal) {
        if (animal instanceof Rabbit) return 1.35;
        if (animal instanceof Herbivore) return 1.10;
        if (animal instanceof Hunter) return 0.85;
        if (animal instanceof Carnivore) return 0.78;
        return 1.0;
    }

    private static double getGrassModifier(Animal animal) {
        if (animal instanceof Rabbit) return 0.95;
        if (animal instanceof Herbivore) return 1.0;
        if (animal instanceof Hunter) return 1.05;
        if (animal instanceof Carnivore) return 1.25;
        return 1.0;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
