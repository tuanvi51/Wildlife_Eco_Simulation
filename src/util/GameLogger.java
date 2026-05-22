package util;

import ai.state.State;
import entities.animals.Animal;
import java.util.logging.Logger;
import java.util.logging.Level;
import config.GameConfig;

/**
 * Centralized logging system for debugging and monitoring.
 * Uses Java's built-in logging framework with config-driven levels.
 */
public class GameLogger {
    
    private static final Logger logger = Logger.getLogger("OOP-Simulation");
    
    static {
        logger.setLevel(Level.ALL);
    }
    
    // ==========================================
    // AI DECISION LOGGING
    // ==========================================
    public static void logStateTransition(Animal animal, State oldState, State newState) {
        if (GameConfig.DEBUG_AI) {
            String oldName = oldState != null ? oldState.getClass().getSimpleName() : "NULL";
            String newName = newState != null ? newState.getClass().getSimpleName() : "NULL";
            logger.info(String.format("[AI] %s: %s → %s",
                animal.getId(), oldName, newName));
        }
    }
    
    public static void logUtilityScore(Animal animal, String action, double score) {
        if (GameConfig.DEBUG_UTILITY) {
            logger.fine(String.format("[UTILITY] %s: %s = %.2f",
                animal.getId(), action, score));
        }
    }
    
    public static void logActionSelected(Animal animal, String action) {
        if (GameConfig.DEBUG_AI) {
            logger.fine(String.format("[ACTION] %s selected: %s",
                animal.getId(), action));
        }
    }
    
    // ==========================================
    // STEERING & MOVEMENT LOGGING
    // ==========================================
    public static void logSteeringForce(Animal animal, double forceX, double forceY) {
        if (GameConfig.DEBUG_STEERING) {
            logger.finest(String.format("[STEERING] %s: (%.2f, %.2f)",
                animal.getId(), forceX, forceY));
        }
    }
    
    public static void logMovement(Animal animal, double velocityX, double velocityY) {
        if (GameConfig.DEBUG_STEERING) {
            logger.finest(String.format("[MOVE] %s: vel=(%.2f, %.2f)",
                animal.getId(), velocityX, velocityY));
        }
    }
    
    // ==========================================
    // INTERACTION LOGGING
    // ==========================================
    public static void logEating(Animal animal, double amount) {
        if (GameConfig.DEBUG_INTERACTIONS) {
            logger.info(String.format("[EAT] %s consumed %.2f nutrition",
                animal.getId(), amount));
        }
    }
    
    public static void logDrinking(Animal animal, double amount) {
        if (GameConfig.DEBUG_INTERACTIONS) {
            logger.info(String.format("[DRINK] %s consumed %.2f water",
                animal.getId(), amount));
        }
    }
    
    public static void logAttack(Animal attacker, Animal target, double damage) {
        if (GameConfig.DEBUG_INTERACTIONS) {
            logger.info(String.format("[ATTACK] %s attacks %s for %.2f damage",
                attacker.getId(), target.getId(), damage));
        }
    }
    
    public static void logDeath(Animal animal, String cause) {
        if (GameConfig.DEBUG_AI) {
            logger.warning(String.format("[DEATH] %s died: %s", animal.getId(), cause));
        }
    }
    
    // ==========================================
    // RENDERING LOGGING
    // ==========================================
    public static void logRenderingIssue(String message) {
        if (GameConfig.DEBUG_RENDERING) {
            logger.warning("[RENDER] " + message);
        }
    }
    
    // ==========================================
    // GENERAL LOGGING
    // ==========================================
    public static void info(String message) {
        logger.info(message);
    }
    
    public static void warning(String message) {
        logger.warning(message);
    }
    
    public static void error(String message, Exception e) {
        logger.log(Level.SEVERE, message, e);
    }
    
    public static void debug(String message) {
        if (GameConfig.DEBUG_AI) {
            logger.fine(message);
        }
    }
    
    public static Logger getLogger() {
        return logger;
    }
}
