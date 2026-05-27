package ai.behavior;

import geometry.Vector2;

public class SteeringOutput {
    private final Vector2 velocity;

    public SteeringOutput(Vector2 velocity) {
        if (velocity == null) throw new IllegalArgumentException("Velocity must not be null");
        this.velocity = velocity;
    }

    public Vector2 getVelocity() {
        return velocity;
    }
}
