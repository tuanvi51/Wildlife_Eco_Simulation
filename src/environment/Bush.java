package environment;

import geometry.PolygonShape;
import geometry.Vector2;
import java.util.ArrayList;
import java.util.List;
import entities.Entity;
import entities.animals.Rabbit;

public class Bush extends EnvironmentObject {
    private double estimatedSize;

    public Bush(String id, Vector2 position, PolygonShape shape) {
        super(id, position, shape == null ? createDefaultShape(position) : shape, true);
        this.estimatedSize = calculateEstimatedSize();
    }

    public double getSize() {
        return estimatedSize;
    }

    private double calculateEstimatedSize() {
        if (shape == null || shape.getPoints().isEmpty()) return 18.0;
        double maxDistSq = 0;
        for (Vector2 p : shape.getPoints()) {
            double distSq = Math.pow(p.getX() - position.getX(), 2) + Math.pow(p.getY() - position.getY(), 2);
            if (distSq > maxDistSq) maxDistSq = distSq;
        }
        return Math.sqrt(maxDistSq);
    }

    public boolean blocksEntity(Entity entity) {
        // Thỏ (Rabbit) được quyền chui qua bụi rậm để trốn tránh. Các loài to khác bị chặn.
        if (entity instanceof Rabbit) {
            return false;
        }
        return true;
    }

    private static PolygonShape createDefaultShape(Vector2 center) {
        if (center == null) {
            center = new Vector2(0, 0);
        }
        List<Vector2> points = new ArrayList<>();
        points.add(new Vector2(center.getX() - 12, center.getY() - 4));
        points.add(new Vector2(center.getX() - 4, center.getY() - 12));
        points.add(new Vector2(center.getX() + 12, center.getY() - 4));
        points.add(new Vector2(center.getX() + 8, center.getY() + 8));
        points.add(new Vector2(center.getX() - 8, center.getY() + 8));
        return new PolygonShape(points);
    }
}
