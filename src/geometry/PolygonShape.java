package geometry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PolygonShape {
    private final List<Vector2> points;
    private final Bounds bounds;
    private final Vector2 center;

    public PolygonShape(List<Vector2> points) {
        if (points == null || points.size() < 3) {
            throw new IllegalArgumentException("A polygon needs at least 3 points.");
        }
        this.points = Collections.unmodifiableList(new ArrayList<Vector2>(points));
        this.bounds = calculateBounds(this.points);
        this.center = calculateCenter(this.points);
    }

    public List<Vector2> getPoints() {
        return points;
    }

    public Bounds getBounds() {
        return bounds;
    }

    public Vector2 getCenter() {
        return center;
    }

    private Vector2 calculateCenter(List<Vector2> points) {
        double totalX = 0;
        double totalY = 0;
        for (Vector2 point : points) {
            totalX += point.getX();
            totalY += point.getY();
        }
        return new Vector2(totalX / points.size(), totalY / points.size());
    }

    public boolean contains(Vector2 point) {
        if (!bounds.contains(point)) {
            return false;
        }

        boolean inside = false;
        int pointCount = points.size();

        for (int i = 0, j = pointCount - 1; i < pointCount; j = i++) {
            Vector2 current = points.get(i);
            Vector2 previous = points.get(j);

            boolean crossesY = (current.getY() > point.getY()) != (previous.getY() > point.getY());
            if (crossesY) {
                double intersectionX = (previous.getX() - current.getX())
                        * (point.getY() - current.getY())
                        / (previous.getY() - current.getY())
                        + current.getX();

                if (point.getX() < intersectionX) {
                    inside = !inside;
                }
            }
        }

        return inside;
    }

    public PolygonShape movedBy(Vector2 offset) {
        List<Vector2> movedPoints = new ArrayList<Vector2>();
        for (Vector2 point : points) {
            movedPoints.add(point.add(offset));
        }
        return new PolygonShape(movedPoints);
    }

    private Bounds calculateBounds(List<Vector2> points) {
        double minX = points.get(0).getX();
        double minY = points.get(0).getY();
        double maxX = minX;
        double maxY = minY;

        for (Vector2 point : points) {
            minX = Math.min(minX, point.getX());
            minY = Math.min(minY, point.getY());
            maxX = Math.max(maxX, point.getX());
            maxY = Math.max(maxY, point.getY());
        }

        return new Bounds(minX, minY, maxX, maxY);
    }
}
