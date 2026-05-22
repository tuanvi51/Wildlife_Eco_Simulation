package ai.state;

import java.util.*;

/**
 * Centralized validation for state transitions.
 * Prevents invalid state combinations and ensures consistency.
 */
public class StateTransitionValidator {
    
    // Map of which states can be active together for the same action
    private static final Map<String, Set<Class<? extends State>>> 
        COMPATIBLE_STATES = new HashMap<>();
    
    static {
        // FOOD-RELATED states (can be in sequence without interruption)
        COMPATIBLE_STATES.put("FOOD_CHAIN", new HashSet<>(Arrays.asList(
            SearchFoodState.class,
            ChaseState.class,
            AttackState.class,
            EatingState.class
        )));
        
        // WATER-RELATED states
        COMPATIBLE_STATES.put("WATER_CHAIN", new HashSet<>(Arrays.asList(
            SearchWaterState.class,
            DrinkingState.class
        )));
        
        // REST states
        COMPATIBLE_STATES.put("REST_CHAIN", new HashSet<>(Arrays.asList(
            RestState.class
        )));
        
        // FLEE states
        COMPATIBLE_STATES.put("FLEE_CHAIN", new HashSet<>(Arrays.asList(
            FleeState.class
        )));
        
        // WANDER states
        COMPATIBLE_STATES.put("WANDER_CHAIN", new HashSet<>(Arrays.asList(
            WanderState.class
        )));
        
        // TERMINAL state
        COMPATIBLE_STATES.put("DEAD_CHAIN", new HashSet<>(Arrays.asList(
            DeadState.class
        )));
    }
    
    /**
     * Check if we can transition from current state to a new state type
     * for the given action.
     */
    public static boolean canTransition(String actionChain, State currentState) {
        if (currentState == null) return true;
        
        Set<Class<? extends State>> compatible = COMPATIBLE_STATES.get(actionChain);
        if (compatible == null) {
            return true; // Unknown action, allow transition
        }
        
        // Already in compatible state, no need to change
        for (Class<? extends State> compatibleClass : compatible) {
            if (compatibleClass.isInstance(currentState)) {
                return false; // Stay in current state
            }
        }
        
        return true; // Safe to transition
    }
    
    /**
     * Get the action chain for a given state type
     */
    public static String getActionChain(State state) {
        if (state == null) return null;
        
        for (Map.Entry<String, Set<Class<? extends State>>> entry : COMPATIBLE_STATES.entrySet()) {
            for (Class<? extends State> stateClass : entry.getValue()) {
                if (stateClass.isInstance(state)) {
                    return entry.getKey();
                }
            }
        }
        
        return null;
    }
    
    /**
     * Check if a state is "terminal" (cannot be interrupted)
     */
    public static boolean isTerminalState(State state) {
        return state instanceof DeadState;
    }
    
    /**
     * Check if transitioning would interrupt an important chain
     */
    public static boolean wouldInterruptImportantState(State currentState, String newActionChain) {
        String currentChain = getActionChain(currentState);
        
        // Don't interrupt eating/drinking with wander
        if ("FOOD_CHAIN".equals(currentChain) || "WATER_CHAIN".equals(currentChain)) {
            return "WANDER_CHAIN".equals(newActionChain);
        }
        
        // Don't interrupt fleeing with wander
        if ("FLEE_CHAIN".equals(currentChain)) {
            return "WANDER_CHAIN".equals(newActionChain);
        }
        
        return false;
    }
    
}
