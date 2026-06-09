package ai.state;

import entities.animals.Animal;
import entities.animals.AnimalState;
import geometry.Vector2;
import world.World;

public class MateSearchState implements State {
    private Animal initialPartner;
    private double mateTimer = 0.0;
    private double stateTimeoutTimer = 0.0;
    private static final double MATE_DURATION_SECONDS = 1.5;
    private static final double STATE_TIMEOUT_SECONDS = 12.0;

    public MateSearchState() {
        this.initialPartner = null;
    }

    public MateSearchState(Animal partner) {
        this.initialPartner = partner;
    }

    @Override
    public void enter(Animal animal) {
        if (animal != null) {
            animal.setAnimationState(AnimalState.MATE_SEARCHING);
            if (initialPartner != null) {
                animal.setMatePartner(initialPartner);
            }
        }
    }

    @Override
    public void execute(Animal animal, World world, double deltaTime) {
        if (animal == null || world == null || deltaTime <= 0) return;

        stateTimeoutTimer += deltaTime;
        if (stateTimeoutTimer > STATE_TIMEOUT_SECONDS) {
            animal.setBreedingCooldown(6.0);
            animal.changeState(new WanderState());
            return;
        }

        entities.Entity threat = animal.getActiveThreat(world);
        if (threat != null && threat.isAlive()) {
            animal.changeState(new FleeState(threat));
            return;
        }

        if (!animal.canBreed(world) || animal.isSurvivalEmergency()) {
            animal.changeState(new WanderState());
            return;
        }

        Animal partner = animal.getMatePartner();
        if (partner != null) {
            boolean partnerIsActive = partner.isAlive()
                && partner.getCurrentState() instanceof MateSearchState
                && partner.getMatePartner() == animal
                && partner.isAvailableForMating(world);
            if (!partnerIsActive) {
                partner = null;
                animal.setMatePartner(null);
            }
        }

        if (partner == null) {
            partner = world.findNearestMate(animal, animal.getVisionRange()).orElse(null);
            if (partner != null) {
                animal.setMatePartner(partner);
                partner.setMatePartner(animal);
                partner.changeState(new MateSearchState(animal));
            }
            mateTimer = 0.0;
        }

        if (partner == null) {
            mateTimer = 0.0;
            animal.wanderFaster(world, deltaTime, AnimalState.MATE_SEARCHING, 1.25);
            return;
        }

        double mateDistance = animal.getBodyRadius() + partner.getBodyRadius() + 8.0;
        double currentDist = animal.getPosition().distanceTo(partner.getPosition());
        if (currentDist <= mateDistance) {
            animal.setVelocity(new Vector2(0, 0));
            partner.setVelocity(new Vector2(0, 0));
            animal.setAnimationState(AnimalState.MATE_SEARCHING);
            partner.setAnimationState(AnimalState.MATE_SEARCHING);

            mateTimer += deltaTime;
            if (mateTimer < MATE_DURATION_SECONDS) {
                return;
            }

            if (animal.getId().compareTo(partner.getId()) < 0) {
                boolean reproduced = animal.reproduceWith(partner, world);
                if (!reproduced) {
                    animal.setBreedingCooldown(8.0);
                    partner.setBreedingCooldown(8.0);
                }
            }

            animal.changeState(new WanderState());
            partner.changeState(new WanderState());
            return;
        }

        mateTimer = 0.0;
        animal.moveToward(partner.getPosition(), world, deltaTime);
        animal.setAnimationState(AnimalState.MATE_SEARCHING);
    }

    @Override
    public void exit(Animal animal) {
        if (animal == null) return;
        Animal partner = animal.getMatePartner();
        animal.setMatePartner(null);
        if (partner != null && partner.getMatePartner() == animal) {
            partner.setMatePartner(null);
        }
    }

    @Override
    public String getName() { return "MATE_SEARCHING"; }
}
