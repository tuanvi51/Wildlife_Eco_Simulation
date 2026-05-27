package environment;

import geometry.PolygonShape;
import geometry.Vector2;
import java.util.ArrayList;
import java.util.List;

public class Rock extends EnvironmentObject {
    private double estimatedSize;

    public Rock(String id, Vector2 position, PolygonShape shape, boolean blocksMovement) {
        super(id, position, shape == null ? createDefaultShape(position) : shape, blocksMovement);
        this.estimatedSize = calculateEstimatedSize();
    }

    // [FIXED] Trả về kích thước để phục vụ Radar
    public double getSize() {
        return estimatedSize;
    }

    private double calculateEstimatedSize() {
        if (shape == null || shape.getPoints().isEmpty()) return 20.0;
        double maxDistSq = 0;
        for (Vector2 p : shape.getPoints()) {
            double distSq = Math.pow(p.getX() - position.getX(), 2) + Math.pow(p.getY() - position.getY(), 2);
            if (distSq > maxDistSq) maxDistSq = distSq;
        }
        return Math.sqrt(maxDistSq);
    }

    private static PolygonShape createDefaultShape(Vector2 center) {
        if (center == null) {
            center = new Vector2(0, 0);
        }
        List<Vector2> points = new ArrayList<Vector2>();
        points.add(new Vector2(center.getX() - 10, center.getY()));
        points.add(new Vector2(center.getX(), center.getY() - 8));
        points.add(new Vector2(center.getX() + 10, center.getY()));
        points.add(new Vector2(center.getX() + 8, center.getY() + 8));
        points.add(new Vector2(center.getX() - 8, center.getY() + 8));
        return new PolygonShape(points);
    }
}
