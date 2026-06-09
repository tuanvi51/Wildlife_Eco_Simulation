package view;

import geometry.Vector2;
import javafx.scene.canvas.Canvas;

public class Camera {
    private double x, y; // Camera center in world coordinates
    private double zoom = 1.0;
    private double minZoom = 0.1;
    private double worldWidth = 1.0;
    private double worldHeight = 1.0;
    private final Canvas canvas;

    public Camera(double startX, double startY, Canvas canvas) {
        this.x = startX;
        this.y = startY;
        this.canvas = canvas;
    }

    public void setConstraints(double worldWidth, double worldHeight) {
        this.worldWidth = Math.max(1.0, worldWidth);
        this.worldHeight = Math.max(1.0, worldHeight);
        // Minimum zoom is set so that the world fits exactly into the screen.
        this.minZoom = Math.min(canvas.getWidth() / this.worldWidth, canvas.getHeight() / this.worldHeight);
        
        // Auto-scale to full screen on initial set or if current zoom is too small
        if (this.zoom <= 1.0 || this.zoom < minZoom) {
            this.zoom = minZoom;
        }
        
        clampPosition();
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

    public void zoomAt(double screenX, double screenY, double zoomFactor) {
        Vector2 before = screenToWorld(screenX, screenY);
        setZoom(zoom * zoomFactor);
        Vector2 after = screenToWorld(screenX, screenY);

        x += before.getX() - after.getX();
        y += before.getY() - after.getY();
        clampPosition();
    }

    public void move(double dx, double dy) {
        this.x += dx / zoom;
        this.y += dy / zoom;
        clampPosition();
    }

    private void clampPosition() {
        double viewWidth = canvas.getWidth() / zoom;
        double viewHeight = canvas.getHeight() / zoom;

        // Constraint X
        if (viewWidth >= worldWidth) {
            // If world is smaller than screen width, center it
            x = worldWidth / 2.0;
        } else {
            // Keep view within world bounds
            double minX = viewWidth / 2.0;
            double maxX = worldWidth - viewWidth / 2.0;
            x = Math.max(minX, Math.min(x, maxX));
        }

        // Constraint Y
        if (viewHeight >= worldHeight) {
            // If world is smaller than screen height, center it
            y = worldHeight / 2.0;
        } else {
            // Keep view within world bounds
            double minY = viewHeight / 2.0;
            double maxY = worldHeight - viewHeight / 2.0;
            y = Math.max(minY, Math.min(y, maxY));
        }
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
