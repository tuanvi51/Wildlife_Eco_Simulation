package simulation;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.SwingUtilities;

public class InputHandler extends MouseAdapter {
    
    // Tools managed by the InputHandler
    private final PlantSeeder plantSeeder;
    private final ObstacleManager obstacleManager;

    // Constructor: Assign the tools to this handler
    public InputHandler(PlantSeeder plantSeeder, ObstacleManager obstacleManager) {
        this.plantSeeder = plantSeeder;
        this.obstacleManager = obstacleManager;
    }

    // This method is automatically triggered whenever a mouse button is pressed
    @Override
    public void mousePressed(MouseEvent e) {
        // Get exact X and Y pixel coordinates of the mouse cursor
        int x = e.getX();
        int y = e.getY();

        // Check which mouse button was pressed
        if (SwingUtilities.isLeftMouseButton(e)) {
            // LEFT CLICK -> Plant Grass
            this.plantSeeder.plantSeed(x, y);
            
        } else if (SwingUtilities.isRightMouseButton(e)) {
            // RIGHT CLICK -> Place Lake
            this.obstacleManager.placeLake(x, y);
        }
    }
}