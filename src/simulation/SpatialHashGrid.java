package simulation;

import entities.Entity;
import geometry.Vector2;
import java.util.*;

public class SpatialHashGrid {
    private final int cellSize;
    private final int cols;
    private final int rows;
    private final Map<Long, List<Entity>> cells;
    private final Map<Entity, Long> entityGridKeys;  // Track which cell each entity is in

    public SpatialHashGrid(int worldWidth, int worldHeight, int cellSize) {
        if (worldWidth <= 0 || worldHeight <= 0 || cellSize <= 0) {
            throw new IllegalArgumentException("World dimensions and cell size must be positive");
        }
        this.cellSize = cellSize;
        this.cols = (worldWidth + cellSize - 1) / cellSize;
        this.rows = (worldHeight + cellSize - 1) / cellSize;
        this.cells = new HashMap<>();
        this.entityGridKeys = new HashMap<>();
    }

    /**
     * Incremental update: only update entities that moved to different cells.
     * This is much more efficient than full refresh every frame.
     */
    public void update(List<? extends Entity> entities) {
        if (entities == null) return;

        for (Entity entity : entities) {
            if (entity == null || !entity.isAlive()) {
                removeEntity(entity);
                continue;
            }

            Long oldKey = entityGridKeys.get(entity);
            Long newKey = computeGridKey(entity.getPosition());

            // Only update if entity moved to a different cell
            if (!Objects.equals(oldKey, newKey)) {
                // Remove from old cell
                if (oldKey != null) {
                    List<Entity> oldCell = cells.get(oldKey);
                    if (oldCell != null) {
                        oldCell.remove(entity);
                    }
                }

                // Add to new cell
                cells.computeIfAbsent(newKey, k -> new ArrayList<>()).add(entity);
                entityGridKeys.put(entity, newKey);
            }
        }
    }

    /**
     * Old refresh method for backward compatibility.
     * Rebuilds entire grid - less efficient but sometimes needed.
     */
    public void refresh(List<? extends Entity> entities) {
        // Clear all cells
        for (List<Entity> list : cells.values()) {
            list.clear();
        }
        entityGridKeys.clear();

        if (entities == null) return;
        for (Entity entity : entities) {
            if (entity == null || !entity.isAlive()) continue;
            addEntity(entity);
        }
    }

    /**
     * Add entity to grid at its current position
     */
    private void addEntity(Entity entity) {
        if (entity == null) return;

        Long key = computeGridKey(entity.getPosition());
        cells.computeIfAbsent(key, k -> new ArrayList<>()).add(entity);
        entityGridKeys.put(entity, key);
    }

    /**
     * Remove entity from grid completely
     */
    public void removeEntity(Entity entity) {
        if (entity == null) return;

        Long key = entityGridKeys.remove(entity);
        if (key != null) {
            List<Entity> cell = cells.get(key);
            if (cell != null) {
                cell.remove(entity);
            }
        }
    }

    /**
     * Query all entities within radius of position.
     * Returns new list (caller can modify safely).
     */
    public List<Entity> queryRadius(Vector2 position, double radius) {
        if (position == null || radius <= 0) return Collections.emptyList();

        int minCellX = clampX(toCellIndex(position.getX() - radius));
        int maxCellX = clampX(toCellIndex(position.getX() + radius));
        int minCellY = clampY(toCellIndex(position.getY() - radius));
        int maxCellY = clampY(toCellIndex(position.getY() + radius));

        double radiusSquared = radius * radius;
        List<Entity> results = new ArrayList<>();

        for (int x = minCellX; x <= maxCellX; x++) {
            for (int y = minCellY; y <= maxCellY; y++) {
                List<Entity> list = cells.get(cellKey(x, y));
                if (list == null || list.isEmpty()) continue;

                for (Entity entity : list) {
                    if (entity == null || !entity.isAlive()) continue;
                    Vector2 entityPosition = entity.getPosition();
                    if (entityPosition == null) continue;

                    double dx = entityPosition.getX() - position.getX();
                    double dy = entityPosition.getY() - position.getY();
                    if (dx * dx + dy * dy <= radiusSquared) {
                        results.add(entity);
                    }
                }
            }
        }
        return results;
    }

    /**
     * Compute grid key for a world position
     */
    private Long computeGridKey(Vector2 position) {
        if (position == null) return 0L;
        int x = clampX(toCellIndex(position.getX()));
        int y = clampY(toCellIndex(position.getY()));
        return cellKey(x, y);
    }

    private int toCellIndex(double coordinate) {
        return (int) Math.floor(coordinate / cellSize);
    }

    private int clampX(int index) {
        return Math.max(0, Math.min(index, cols - 1));
    }

    private int clampY(int index) {
        return Math.max(0, Math.min(index, rows - 1));
    }

    private long cellKey(int x, int y) {
        return ((long) x << 32) | (y & 0xffffffffL);
    }

    public int getCellSize() { return cellSize; }
    public int getCols() { return cols; }
    public int getRows() { return rows; }
}
