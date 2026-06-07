package ai.state;

import entities.animals.Animal;
import entities.animals.AnimalState;
import geometry.Vector2;
import world.World;

public class MateSearchState implements State {
    private Animal partner;
    private double mateTimer = 0.0;
    private static final double MATE_DURATION_SECONDS = 1.5;

    @Override
    public void enter(Animal animal) {
        if (animal != null) {
            animal.setAnimationState(AnimalState.MATE_SEARCHING);
        }
    }

    @Override
    public void execute(Animal animal, World world, double deltaTime) {
        if (animal == null || world == null || deltaTime <= 0) return;

        if (!animal.canBreed(world) || animal.isSurvivalEmergency() || animal.detectsPredator(world)) {
            animal.changeState(new WanderState());
            return;
        }

        if (partner == null || !partner.isAvailableForMating(world) || !animal.isCompatibleMate(partner)) {
            partner = world.findNearestMate(animal, animal.getVisionRange()).orElse(null);
            mateTimer = 0.0;
        }

        if (partner == null) {
            mateTimer = 0.0;
            animal.wanderFaster(world, deltaTime, AnimalState.MATE_SEARCHING, 1.25);
            return;
        }

        double mateDistance = animal.getBodyRadius() + partner.getBodyRadius() + 8.0;
        if (animal.getPosition().distanceTo(partner.getPosition()) <= mateDistance) {
            animal.setVelocity(new Vector2(0, 0));
            partner.setVelocity(new Vector2(0, 0));
            animal.setAnimationState(AnimalState.MATE_SEARCHING);
            partner.setAnimationState(AnimalState.MATE_SEARCHING);

            mateTimer += deltaTime;
            if (mateTimer < MATE_DURATION_SECONDS) {
                return;
            }

            boolean reproduced = animal.reproduceWith(partner, world);
            if (!reproduced) {
                animal.setBreedingCooldown(8.0);
                partner.setBreedingCooldown(8.0);
            }
            animal.changeState(new WanderState());
            if (partner.getCurrentState() instanceof MateSearchState) {
                partner.changeState(new WanderState());
            }
            return;
        }

        mateTimer = 0.0;
        animal.moveToward(partner.getPosition(), world, deltaTime);
        animal.setAnimationState(AnimalState.MATE_SEARCHING);
    }

    @Override
    public void exit(Animal animal) {}

    @Override
    public String getName() { return "MATE_SEARCHING"; }
}
