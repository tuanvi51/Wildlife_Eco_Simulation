package geometry;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class OrganicShapeFactory {
    private OrganicShapeFactory() {
    }

    public static PolygonShape createBlob( Vector2 center, double radius, int pointCount,
                                           double roughness, Random random) {
        if (radius <= 0) {
            throw new IllegalArgumentException("Radius must be positive.");
        }
        if (pointCount < 8) {
            throw new IllegalArgumentException("Organic shapes need at least 8 points.");
        }
        if (roughness < 0 || roughness > 1) {
            throw new IllegalArgumentException("Roughness must be between 0 and 1.");
        }
        if (random == null) {
            throw new IllegalArgumentException("Random must not be null.");
        }

        List<Vector2> points = new ArrayList<Vector2>();
        double angleStep = Math.PI * 2.0 / pointCount;

        for (int i = 0; i < pointCount; i++) {
            double angle = i * angleStep;
            double radiusOffset = (random.nextDouble() * 2.0 - 1.0) * roughness;
            double currentRadius = radius * (1.0 + radiusOffset);

            double x = center.getX() + Math.cos(angle) * currentRadius;
            double y = center.getY() + Math.sin(angle) * currentRadius;
            points.add(new Vector2(x, y));
        }

        return new PolygonShape(smooth(points));
    }

    private static List<Vector2> smooth(List<Vector2> points) {
        List<Vector2> smoothed = new ArrayList<Vector2>();
        int pointCount = points.size();

        for (int i = 0; i < pointCount; i++) {
            Vector2 previous = points.get((i - 1 + pointCount) % pointCount);
            Vector2 current = points.get(i);
            Vector2 next = points.get((i + 1) % pointCount);

            double x = previous.getX() * 0.25 + current.getX() * 0.5 + next.getX() * 0.25;
            double y = previous.getY() * 0.25 + current.getY() * 0.5 + next.getY() * 0.25;
            smoothed.add(new Vector2(x, y));
        }

        return smoothed;
    }
}
