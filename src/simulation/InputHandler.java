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
        int x = e.getX();
        int y = e.getY();

        if (SwingUtilities.isLeftMouseButton(e)) {
            // LEFT CLICK -> plants a seed (calls the existing method to plant grass)
            this.plantSeeder.plantSeed(x, y);
            
        } else if (SwingUtilities.isRightMouseButton(e)) {
            // RIGHT CLICK -> plants a tree (calls the new method to plant a tree)
            this.plantSeeder.plantTree(x, y);
        }
    }
}