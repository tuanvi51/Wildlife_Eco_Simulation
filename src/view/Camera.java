package view;

import geometry.Vector2;
import javafx.scene.canvas.Canvas;

public class Camera {
    private double x, y; // Camera center in world coordinates
    private double zoom = 1.0;
    private double minZoom = 0.1;
    private final Canvas canvas;

    public Camera(double startX, double startY, Canvas canvas) {
        this.x = startX;
        this.y = startY;
        this.canvas = canvas;
    }

    public void setConstraints(double worldWidth, double worldHeight) {
        // Minimum zoom is set so that the world fits exactly into the screen
        this.minZoom = Math.min(canvas.getWidth() / worldWidth, canvas.getHeight() / worldHeight);
        if (this.zoom < minZoom) this.zoom = minZoom;
    }

    public double getX() { return x; }
    public void setX(double x) { this.x = x; clampPosition(); }

    public double getY() { return y; }
    public void setY(double y) { this.y = y; clampPosition(); }

    public double getZoom() { return zoom; }
    public void setZoom(double zoom) {
        this.zoom = Math.max(minZoom, Math.min(zoom, 5.0));
        clampPosition();
    }

    public void move(double dx, double dy) {
        this.x += dx / zoom;
        this.y += dy / zoom;
        clampPosition();
    }

    private void clampPosition() {
        // We can add logic here to prevent camera from going too far outside the world
        // For now, just allow some margin
    }

    public Vector2 screenToWorld(double screenX, double screenY) {
        double centeredX = screenX - canvas.getWidth() / 2;
        double centeredY = screenY - canvas.getHeight() / 2;

        double worldX = (centeredX / zoom) + x;
        double worldY = (centeredY / zoom) + y;

        return new Vector2(worldX, worldY);
    }

    public void focusOn(Vector2 position) {
        this.x = position.getX();
        this.y = position.getY();
    }
}
