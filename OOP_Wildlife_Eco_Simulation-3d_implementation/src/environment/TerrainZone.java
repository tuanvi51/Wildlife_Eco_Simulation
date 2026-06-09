package environment;

import geometry.PolygonShape;
import geometry.Vector2;

public class TerrainZone extends EnvironmentObject {
    private final TerrainType terrainType;
    private final double speedModifier;

    public TerrainZone(String id, Vector2 position, PolygonShape shape, boolean blocksMovement, TerrainType terrainType, double speedModifier) {
        super(id, position, shape, blocksMovement);
        if (terrainType == null) throw new IllegalArgumentException("TerrainType must not be null");
        if (speedModifier <= 0 || speedModifier > 1.5) {
            throw new IllegalArgumentException("Speed modifier must be positive and reasonable");
        }
        this.terrainType = terrainType;
        this.speedModifier = speedModifier;
    }

    public TerrainType getTerrainType() {
        return terrainType;
    }

    public double getSpeedModifier() {
        return speedModifier;
    }
}
