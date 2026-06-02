package wildlife.strategy;

import wildlife.entity.animal.Animal;
import wildlife.environment.Environment;
import wildlife.util.Vector2D;

public class FindFoodStrategy implements SurvivalStrategy {
    private static final int MAX_RANDOM_ATTEMPTS = 18;
    private static final int BAD_DIRECTION_MEMORY_FRAMES = 180;
    private static final double DIRECTION_REJECTION_DOT = 0.75;

    private Vector2D targetWaypoint = null;
    private int waypointTimer = 0;
    private Vector2D badDirection = null;
    private int badDirectionTimer = 0;
    private int failedMoves = 0;

    @Override
    public void executeAction(Animal animal, Environment env) {
        Vector2D myPos = new Vector2D(animal.getX(), animal.getY());
        tickBadDirectionMemory();

        // 1. TẠO MỤC TIÊU DÒ ĐƯỜNG (WAYPOINT)
        if (targetWaypoint == null || myPos.subtract(targetWaypoint).length() < 50 || waypointTimer <= 0) {
            targetWaypoint = pickSafeWaypoint(animal, env, myPos);
            waypointTimer = 300;
        }
        waypointTimer--;

        // 2. TÍNH HƯỚNG CHẠY VỀ WAYPOINT
        Vector2D moveForce = targetWaypoint.subtract(myPos).normalize();

        // 3. NÉ CÂY, NÉ HỒ VÀ BỜ TƯỜNG (Trọng số 1.0 vì lúc này chỉ đang dò đường)
        Vector2D avoidForce = animal.getObstacleAvoidanceVector(animal.getVision());
        Vector2D finalDir = moveForce.add(avoidForce).normalize();

        // 4. DI CHUYỂN
        boolean success = animal.move(finalDir.x * animal.getSpeed(), finalDir.y * animal.getSpeed());

        boolean nearEdge = isNearMapEdge(animal, env);

        if (!success || nearEdge) {
            failedMoves++;

            if (!success) {
                rememberBadDirection(finalDir);
            } else if (isHeadingTowardEdge(animal, env, finalDir)) {
                rememberBadDirection(finalDir);
            }

            if (failedMoves >= 2 || nearEdge) {
                targetWaypoint = pickSafeWaypoint(animal, env, myPos);
                waypointTimer = 180;
                failedMoves = 0;
            }
        } else {
            failedMoves = 0;
        }
    }

    private Vector2D pickSafeWaypoint(Animal animal, Environment env, Vector2D myPos) {
        double margin = Math.max(64.0, animal.getSize() * 4.0);
        double minX = margin;
        double maxX = Math.max(minX + 1, env.getWidth() - margin);
        double minY = margin;
        double maxY = Math.max(minY + 1, env.getHeight() - margin);

        for (int i = 0; i < MAX_RANDOM_ATTEMPTS; i++) {
            double randX = minX + Math.random() * Math.max(1.0, maxX - minX);
            double randY = minY + Math.random() * Math.max(1.0, maxY - minY);
            if (!animal.canTraverseWater() && !env.isTerrestrialTerrainAt(randX, randY)) {
                continue;
            }

            Vector2D candidate = new Vector2D(randX, randY);
            Vector2D candidateDir = candidate.subtract(myPos);
            if (candidateDir.length() < 1e-6 || isBadDirection(candidateDir.normalize())) {
                continue;
            }
            return candidate;
        }

        Vector2D fallback = new Vector2D(env.getWidth() / 2.0, env.getHeight() / 2.0).subtract(myPos);
        if (fallback.length() > 1e-6) {
            Vector2D dir = fallback.normalize();
            double step = Math.min(140.0, Math.max(80.0, animal.getVision()));
            return new Vector2D(
                    clamp(myPos.x + dir.x * step, margin, env.getWidth() - margin),
                    clamp(myPos.y + dir.y * step, margin, env.getHeight() - margin));
        }

        return new Vector2D(
                clamp(env.getWidth() / 2.0, margin, env.getWidth() - margin),
                clamp(env.getHeight() / 2.0, margin, env.getHeight() - margin));
    }

    private void rememberBadDirection(Vector2D direction) {
        if (direction.length() <= 1e-6) {
            return;
        }
        badDirection = direction.normalize();
        badDirectionTimer = BAD_DIRECTION_MEMORY_FRAMES;
    }

    private void tickBadDirectionMemory() {
        if (badDirectionTimer > 0) {
            badDirectionTimer--;
            if (badDirectionTimer == 0) {
                badDirection = null;
            }
        }
    }

    private boolean isBadDirection(Vector2D candidateDirection) {
        if (badDirection == null || candidateDirection.length() <= 1e-6) {
            return false;
        }
        double dot = badDirection.x * candidateDirection.x + badDirection.y * candidateDirection.y;
        return dot >= DIRECTION_REJECTION_DOT;
    }

    private boolean isNearMapEdge(Animal animal, Environment env) {
        double margin = Math.max(36.0, animal.getSize() * 2.5);
        return animal.getX() <= margin
                || animal.getX() >= env.getWidth() - margin
                || animal.getY() <= margin
                || animal.getY() >= env.getHeight() - margin;
    }

    private boolean isHeadingTowardEdge(Animal animal, Environment env, Vector2D direction) {
        Vector2D inward = new Vector2D(env.getWidth() / 2.0 - animal.getX(), env.getHeight() / 2.0 - animal.getY());
        if (inward.length() <= 1e-6 || direction.length() <= 1e-6) {
            return false;
        }
        Vector2D inwardNorm = inward.normalize();
        Vector2D dirNorm = direction.normalize();
        double dot = inwardNorm.x * dirNorm.x + inwardNorm.y * dirNorm.y;
        return dot < -0.2;
    }

    private double clamp(double value, double min, double max) {
        if (value < min) return min;
        if (value > max) return max;
        return value;
    }
}
