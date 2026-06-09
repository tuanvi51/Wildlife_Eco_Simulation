package geometry;

public class Bounds {
    private final double minX;
    private final double minY;
    private final double maxX;
    private final double maxY;

    public Bounds(double minX, double minY, double maxX, double maxY) {
        if (maxX < minX || maxY < minY) {
            throw new IllegalArgumentException("Bounds max values must be greater than min values.");
        }
        this.minX = minX;
        this.minY = minY;
        this.maxX = maxX;
        this.maxY = maxY;
    }

    public double getMinX() {
        return minX;
    }

    public double getMinY() {
        return minY;
    }

    public double getMaxX() {
        return maxX;
    }

    public double getMaxY() {
        return maxY;
    }

    public double getWidth() {
        return maxX - minX;
    }

    public double getHeight() {
        return maxY - minY;
    }

    public Vector2 getCenter() {
        return new Vector2((minX + maxX) / 2.0, (minY + maxY) / 2.0);
    }

    public boolean contains(Vector2 point) {
        return point.getX() >= minX
                && point.getX() <= maxX
                && point.getY() >= minY
                && point.getY() <= maxY;
    }

    public boolean intersects(Bounds other) {
        return minX <= other.maxX
                && maxX >= other.minX
                && minY <= other.maxY
                && maxY >= other.minY;
    }

    public Bounds expand(double amount) {
        return new Bounds(minX - amount, minY - amount, maxX + amount, maxY + amount);
    }

    @Override
    public String toString() {
        return "Bounds{minX=" + minX
                + ", minY=" + minY
                + ", maxX=" + maxX
                + ", maxY=" + maxY
                + "}";
    }
}
