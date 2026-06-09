package geometry;

import java.util.Objects;

public class Vector2 {
    private final double x;
    private final double y;

    public Vector2(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public Vector2 add(Vector2 other) {
        return new Vector2(x + other.x, y + other.y);
    }

    public Vector2 subtract(Vector2 other) {
        return new Vector2(x - other.x, y - other.y);
    }

    public Vector2 scale(double factor) {
        return new Vector2(x * factor, y * factor);
    }

    public Vector2 limit(double max) {
        double len = length();
        if (len <= 0 || len <= max) {
            return this;
        }
        return scale(max / len);
    }

    public Vector2 perpendicular() {
        return new Vector2(-y, x);
    }

    public double length() {
        return Math.sqrt(x * x + y * y);
    }

    public double distanceTo(Vector2 other) {
        if (other == null) {
            return Double.MAX_VALUE;
        }
        double dx = x - other.x;
        double dy = y - other.y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    public Vector2 normalize() {
        double length = length();
        if (length == 0) {
            return new Vector2(0, 0);
        }
        return new Vector2(x / length, y / length);
    }

    public double dot(Vector2 other) {
        return x * other.x + y * other.y;
    }

    public Vector2 lerp(Vector2 other, double amount) {
        return new Vector2(
                x + (other.x - x) * amount,
                y + (other.y - y) * amount
        );
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof Vector2)) {
            return false;
        }
        Vector2 vector2 = (Vector2) object;
        return Double.compare(vector2.x, x) == 0
                && Double.compare(vector2.y, y) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }

    @Override
    public String toString() {
        return "Vector2{x=" + x + ", y=" + y + "}";
    }
}
