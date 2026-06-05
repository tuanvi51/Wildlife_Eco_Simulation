package environment;

import geometry.PolygonShape;
import geometry.Vector2;
import geometry.GeometryUtils;

public class Lake extends EnvironmentObject {
    private double waterAmount;
    private final double maxWaterAmount; // [FIXED] Sức chứa tối đa của hồ nước
    private double estimatedSize; // [FIXED] Bộ nhớ đệm kích thước để không phải tính lại

    public Lake(String id, Vector2 position, PolygonShape shape, boolean blocksMovement, double waterAmount) {
        super(id, position, shape, blocksMovement);
        if (waterAmount <= 0) throw new IllegalArgumentException("Water amount must be positive");
        this.waterAmount = waterAmount;
        this.maxWaterAmount = waterAmount;
        this.estimatedSize = calculateEstimatedSize();
    }

    public double getMaxWaterAmount() {
        return maxWaterAmount;
    }

    public void refill(double amount) {
        if (amount <= 0) return;
        this.waterAmount = Math.min(maxWaterAmount, this.waterAmount + amount);
    }

    // [FIXED] Trả về kích thước hồ để phục vụ Radar AABB trong SteeringBehaviors
    public double getSize() {
        return estimatedSize;
    }

    private double calculateEstimatedSize() {
        if (shape == null || shape.getPoints().isEmpty()) return 100.0;
        double maxDistSq = 0;
        for (Vector2 p : shape.getPoints()) {
            double distSq = Math.pow(p.getX() - position.getX(), 2) + Math.pow(p.getY() - position.getY(), 2);
            if (distSq > maxDistSq) maxDistSq = distSq;
        }
        return Math.sqrt(maxDistSq);
    }

    public double getWaterAmount() {
        return waterAmount;
    }

    public boolean isDry() {
        return waterAmount <= 0;
    }


    public double distanceToShore(Vector2 from) {
        if (from == null || shape == null || shape.getPoints().isEmpty()) {
            return Double.MAX_VALUE;
        }

        if (contains(from)) {
            return 0.0;
        }

        double bestDist = Double.MAX_VALUE;
        java.util.List<Vector2> points = shape.getPoints();

        for (int i = 0; i < points.size(); i++) {
            Vector2 a = points.get(i);
            Vector2 b = points.get((i + 1) % points.size());
            double dist = GeometryUtils.distancePointToSegment(from, a, b);

            if (dist < bestDist) {
                bestDist = dist;
            }
        }

        return bestDist;
    }

    public boolean canDrinkFrom(Vector2 animalPos, double range) {
        if (animalPos == null || range < 0 || isDry()) return false;

        if (contains(animalPos)) {
            return true;
        }

        java.util.List<geometry.Vector2> points = shape.getPoints();
        int numPoints = points.size();

        for (int i = 0; i < numPoints; i++) {
            geometry.Vector2 currentVertex = points.get(i);
            geometry.Vector2 nextVertex = points.get((i + 1) % numPoints);

            double distanceToEdge = geometry.GeometryUtils.distancePointToSegment(animalPos, currentVertex, nextVertex);

            if (distanceToEdge <= range) {
                return true;
            }
        }

        return false;
    }

    public double drink(double amount) {
        if (amount <= 0 || waterAmount <= 0) return 0;

        double actualAmount = Math.min(amount, waterAmount);
        waterAmount -= actualAmount;

        return actualAmount;
    }

    public Vector2 getNearestShorePoint(Vector2 from) {
        if (from == null || shape == null || shape.getPoints().isEmpty()) {
            return position;
        }

        Vector2 nearest = null;
        double bestDist = Double.MAX_VALUE;

        java.util.List<Vector2> points = shape.getPoints();

        for (int i = 0; i < points.size(); i++) {
            Vector2 a = points.get(i);
            Vector2 b = points.get((i + 1) % points.size());

            Vector2 candidate = GeometryUtils.closestPointOnSegment(from, a, b);
            double dist = from.distanceTo(candidate);

            if (dist < bestDist) {
                bestDist = dist;
                nearest = candidate;
            }
        }

        return nearest == null ? position : nearest;
    }
}
