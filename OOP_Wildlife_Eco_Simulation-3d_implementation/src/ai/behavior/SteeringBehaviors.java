package ai.behavior;

import entities.animals.Animal;
import geometry.Vector2;
import world.World;
import java.util.List;

public class SteeringBehaviors {

    // =========================================================
    // 1. SEEK — Lực hướng thẳng về phía mục tiêu
    // =========================================================
    public static Vector2 seek(Vector2 position, Vector2 target, double maxSpeed, Vector2 currentVelocity) {
        if (position == null || target == null || currentVelocity == null) return new Vector2(0, 0);

        Vector2 dir = target.subtract(position);
        if (dir.length() == 0) return new Vector2(0, 0);

        Vector2 desiredVelocity = dir.normalize().scale(maxSpeed);
        return desiredVelocity.subtract(currentVelocity);
    }

    // =========================================================
    // 2. FLEE — Lực chạy trốn ngược hướng khỏi một điểm nguy hiểm
    // =========================================================
    public static Vector2 flee(Vector2 position, Vector2 danger, double maxSpeed, Vector2 currentVelocity) {
        if (position == null || danger == null || currentVelocity == null) return new Vector2(0, 0);

        Vector2 dir = position.subtract(danger);
        if (dir.length() == 0) return new Vector2(0, 0);

        Vector2 desiredVelocity = dir.normalize().scale(maxSpeed);
        return desiredVelocity.subtract(currentVelocity);
    }

    // =========================================================
    // 3. FLEE MULTIPLE — Tránh nhiều hiểm họa
    // =========================================================
    public static Vector2 fleeMultiple(Vector2 position, List<Vector2> dangers, double maxSpeed, Vector2 currentVelocity) {
        if (position == null || dangers == null || dangers.isEmpty() || currentVelocity == null) return new Vector2(0, 0);

        Vector2 totalDesired = new Vector2(0, 0);
        int count = 0;

        for (Vector2 danger : dangers) {
            if (danger == null) continue;
            double dist = position.distanceTo(danger);
            if (dist == 0) continue;

            Vector2 away = position.subtract(danger).normalize();
            totalDesired = totalDesired.add(away.scale(1.0 / (dist * dist)));
            count++;
        }

        if (count == 0 || totalDesired.length() == 0) return new Vector2(0, 0);

        Vector2 desiredVelocity = totalDesired.normalize().scale(maxSpeed);
        return desiredVelocity.subtract(currentVelocity);
    }

    // =========================================================
    // 4. ARRIVE — Giảm tốc mượt mà khi tiến sát đích
    // =========================================================
    public static Vector2 arrive(Vector2 position, Vector2 target, double maxSpeed, double slowingDistance, Vector2 currentVelocity) {
        if (position == null || target == null || currentVelocity == null) return new Vector2(0, 0);

        Vector2 desired = target.subtract(position);
        double distance = desired.length();
        if (distance == 0) return new Vector2(0, 0);

        Vector2 desiredVelocity;
        if (distance < slowingDistance) {
            desiredVelocity = desired.normalize().scale(maxSpeed * (distance / slowingDistance));
        } else {
            desiredVelocity = desired.normalize().scale(maxSpeed);
        }

        return desiredVelocity.subtract(currentVelocity);
    }

    // =========================================================
    // 5. WANDER — Lang thang mượt mà
    // =========================================================
    public static Vector2 wander(Vector2 position, Vector2 currentVelocity, double maxSpeed,
                                  double wanderDistance, double wanderRadius, double wanderJitter,
                                  java.util.Random random) {
        if (position == null || currentVelocity == null || random == null) return new Vector2(0, 0);

        double baseAngle = (currentVelocity.length() == 0)
                ? random.nextDouble() * Math.PI * 2.0
                : Math.atan2(currentVelocity.getY(), currentVelocity.getX());

        double wanderAngle = baseAngle + (random.nextDouble() - 0.5) * wanderJitter;

        Vector2 circleCenter = (currentVelocity.length() == 0)
                ? new Vector2(0, 0)
                : currentVelocity.normalize().scale(wanderDistance);

        Vector2 displacement = new Vector2(Math.cos(wanderAngle) * wanderRadius, Math.sin(wanderAngle) * wanderRadius);
        Vector2 wanderTarget = circleCenter.add(displacement);

        Vector2 desiredVelocity = wanderTarget.normalize().scale(maxSpeed);
        return desiredVelocity.subtract(currentVelocity);
    }

    // =========================================================
    // 6. PURSUIT — Sói rượt đuổi đón đầu
    // =========================================================
    public static Vector2 pursuit(Vector2 position, Vector2 targetPosition,
                                   Vector2 targetVelocity, double maxSpeed,
                                   double maxPredictionTime, Vector2 currentVelocity) {
        if (position == null || targetPosition == null || currentVelocity == null) return new Vector2(0, 0);

        if (targetVelocity == null || targetVelocity.length() == 0) {
            return seek(position, targetPosition, maxSpeed, currentVelocity);
        }

        double distance = position.distanceTo(targetPosition);
        double T = Math.min(distance / maxSpeed, maxPredictionTime);

        Vector2 futurePosition = targetPosition.add(targetVelocity.scale(T));
        return seek(position, futurePosition, maxSpeed, currentVelocity);
    }

    // =========================================================
    // 7. EVADE — Chạy trốn né trước điểm đón đầu
    // =========================================================
    public static Vector2 evade(Vector2 position, Vector2 predatorPosition,
                                 Vector2 predatorVelocity, double maxSpeed,
                                 double maxPredictionTime, Vector2 currentVelocity) {
        if (position == null || predatorPosition == null || currentVelocity == null) return new Vector2(0, 0);

        double distance = position.distanceTo(predatorPosition);
        double T = (predatorVelocity != null && predatorVelocity.length() > 0)
                   ? Math.min(distance / predatorVelocity.length(), maxPredictionTime)
                   : 0;

        Vector2 futurePredPos = (predatorVelocity != null)
                ? predatorPosition.add(predatorVelocity.scale(T))
                : predatorPosition;

        return flee(position, futurePredPos, maxSpeed, currentVelocity);
    }

    public static Vector2 obstacleAvoidance(Animal animal, Vector2 currentVelocity,
                                             double lookAhead, World world) {
        if (animal == null || animal.getPosition() == null || currentVelocity == null || world == null) {
            return new Vector2(0, 0);
        }

        Vector2 position = animal.getPosition();
        Vector2 normVel = currentVelocity.length() > 0.1 ? currentVelocity.normalize() : new Vector2(1, 0);
        Vector2 aheadPos  = position.add(normVel.scale(lookAhead));
        Vector2 leftPos   = position.add(rotate(normVel, -30).scale(lookAhead * 0.7));
        Vector2 rightPos  = position.add(rotate(normVel, +30).scale(lookAhead * 0.7));

        if (animal.getMovementType() == Animal.MovementType.AQUATIC) {
            // Find the lake that the fish is currently in
            environment.Lake currentLake = null;
            for (environment.Lake lake : world.getLakes()) {
                if (lake.contains(position)) {
                    currentLake = lake;
                    break;
                }
            }
            if (currentLake == null) {
                // Fallback to the nearest lake if somehow pushed out
                double nearestDist = Double.MAX_VALUE;
                for (environment.Lake lake : world.getLakes()) {
                    double dist = position.distanceTo(lake.getPosition());
                    if (dist < nearestDist) {
                        nearestDist = dist;
                        currentLake = lake;
                    }
                }
            }
            if (currentLake != null) {
                // If any probe point goes out of the lake, steer back to the lake center
                if (!currentLake.contains(aheadPos) || !currentLake.contains(leftPos) || !currentLake.contains(rightPos)) {
                    double speed = Math.max(animal.getSpeed(), 30.0);
                    return seek(position, currentLake.getPosition(), speed, currentVelocity);
                }
            }
        } else {
            for (environment.Rock rock : world.getRocks()) {
                if (!rock.blocksMovement()) continue;
                if (rock.getPosition().distanceTo(position) > lookAhead + rock.getSize()) continue;

                if (rock.contains(aheadPos) || rock.contains(leftPos) || rock.contains(rightPos)) {
                    return buildAvoidForce(animal, currentVelocity, rock.getPosition(), position, leftPos, rightPos);
                }
            }

            for (environment.Lake lake : world.getLakes()) {
                // [FIXED] Phải chặn Radar nếu hồ thực sự cản đường
                if (!lake.blocksMovement()) continue;

                if (lake.getPosition().distanceTo(position) > lookAhead + lake.getSize()) continue;

                if (lake.contains(aheadPos) || lake.contains(leftPos) || lake.contains(rightPos)) {
                    return buildAvoidForce(animal, currentVelocity, lake.getPosition(), position, leftPos, rightPos);
                }
            }
        }

        return new Vector2(0, 0);
    }

    // =========================================================
    // 9. SEPARATION — Giữ cự ly an toàn
    // =========================================================
    public static Vector2 separation(Animal animal, List<? extends Animal> neighbors,
                                      double separationRadius, double maxSpeed) {
        if (animal == null || neighbors == null || neighbors.isEmpty()) return new Vector2(0, 0);

        Vector2 steerForce = new Vector2(0, 0);
        int count = 0;

        for (Animal neighbor : neighbors) {
            if (neighbor == null || !neighbor.isAlive() || neighbor == animal) continue;

            double distance = animal.getPosition().distanceTo(neighbor.getPosition());
            if (distance > 0 && distance < separationRadius) {
                Vector2 diff = animal.getPosition().subtract(neighbor.getPosition()).normalize().scale(1.0 / distance);
                steerForce = steerForce.add(diff);
                count++;
            }
        }

        if (count > 0 && steerForce.length() > 0) {
            Vector2 desiredVelocity = steerForce.normalize().scale(maxSpeed);
            return desiredVelocity.subtract(animal.getVelocity());
        }
        return new Vector2(0, 0);
    }

    // =========================================================
    // 10. ALIGN — Đồng bộ góc hướng đi chung bầy
    // =========================================================
    public static Vector2 align(Animal animal, List<? extends Animal> neighbors,
                                 double neighborRadius, double maxSpeed) {
        if (animal == null || neighbors == null || neighbors.isEmpty()) return new Vector2(0, 0);

        Vector2 avgVelocity = new Vector2(0, 0);
        int count = 0;

        for (Animal neighbor : neighbors) {
            if (neighbor == null || !neighbor.isAlive() || neighbor == animal) continue;
            if (animal.getPosition().distanceTo(neighbor.getPosition()) < neighborRadius) {
                avgVelocity = avgVelocity.add(neighbor.getVelocity());
                count++;
            }
        }

        if (count == 0 || avgVelocity.length() == 0) return new Vector2(0, 0);

        Vector2 desiredVelocity = avgVelocity.normalize().scale(maxSpeed);
        return desiredVelocity.subtract(animal.getVelocity());
    }

    // =========================================================
    // 11. COHESION — Di chuyển bám tụ về tâm khối lượng
    // =========================================================
    public static Vector2 cohesion(Animal animal, List<? extends Animal> neighbors,
                                    double neighborRadius, double maxSpeed) {
        if (animal == null || neighbors == null || neighbors.isEmpty()) return new Vector2(0, 0);

        Vector2 centerOfMass = new Vector2(0, 0);
        int count = 0;

        for (Animal neighbor : neighbors) {
            if (neighbor == null || !neighbor.isAlive() || neighbor == animal) continue;
            if (animal.getPosition().distanceTo(neighbor.getPosition()) < neighborRadius) {
                centerOfMass = centerOfMass.add(neighbor.getPosition());
                count++;
            }
        }

        if (count == 0) return new Vector2(0, 0);

        centerOfMass = centerOfMass.scale(1.0 / count);
        return seek(animal.getPosition(), centerOfMass, maxSpeed, animal.getVelocity());
    }

    // =========================================================
    // 12. PERPENDICULAR EVADE — Lực đẩy dạt vuông góc
    // =========================================================
    public static Vector2 perpendicularEvade(Vector2 position, Vector2 elephantPosition,
                                              Vector2 elephantVelocity, double maxSpeed, Vector2 currentVelocity) {
        if (position == null || elephantVelocity == null || elephantVelocity.length() == 0 || currentVelocity == null) {
            return new Vector2(0, 0);
        }

        Vector2 toAnimal = position.subtract(elephantPosition);
        Vector2 elephantDir = elephantVelocity.normalize();

        double projection = toAnimal.dot(elephantDir);
        Vector2 parallel  = elephantDir.scale(projection);
        Vector2 perpendicular = toAnimal.subtract(parallel);

        if (perpendicular.length() == 0) {
            perpendicular = elephantDir.perpendicular();
        }

        Vector2 desiredVelocity = perpendicular.normalize().scale(maxSpeed);
        return desiredVelocity.subtract(currentVelocity);
    }

    // =========================================================
    // HELPERS
    // =========================================================
    private static Vector2 rotate(Vector2 v, double angleDegrees) {
        double rad = Math.toRadians(angleDegrees);
        double cos = Math.cos(rad);
        double sin = Math.sin(rad);
        return new Vector2(
            v.getX() * cos - v.getY() * sin,
            v.getX() * sin + v.getY() * cos
        );
    }

    private static Vector2 buildAvoidForce(Animal animal, Vector2 currentVelocity, Vector2 obstaclePosition,
                                           Vector2 position, Vector2 leftPos, Vector2 rightPos) {
        double animalSpeed = animal != null ? animal.getSpeed() : 50.0;
        double forceScale = Math.max(animalSpeed * 1.5, currentVelocity.length() * 1.2);
        Vector2 refDir = currentVelocity.length() > 0.1 ? currentVelocity : new Vector2(1, 0);
        Vector2 avoidForce = refDir.perpendicular().normalize().scale(forceScale);

        if (leftPos.distanceTo(obstaclePosition) > rightPos.distanceTo(obstaclePosition)) {
            avoidForce = avoidForce.scale(-1.0);
        }
        return avoidForce;
    }
}
