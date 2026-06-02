package wildlife.strategy;

import java.util.List;

import wildlife.entity.Entity;
import wildlife.entity.animal.Animal;
import wildlife.entity.animal.carnivore.Carnivore;
import wildlife.entity.animal.herbivore.Elephant;
import wildlife.entity.animal.herbivore.Herbivore;
import wildlife.environment.Environment;
import wildlife.util.Vector2D;

public class ScaredStrategy implements SurvivalStrategy {

    private Vector2D currentDirection = new Vector2D(0, 0);

    /** Làm mượt hướng chạy (0..1): càng cao càng bám nhanh hướng mới, càng thấp càng ít giật. */
    private static final double TURN_SMOOTHING = 0.22;

    /**
     * Hàm định nghĩa quy luật sợ hãi trong hệ sinh thái.
     */
    private boolean isAfraidOf(Animal me, Entity threat) {
        // 1. Voi không sợ ai
        if (me instanceof Elephant) {
            return false; 
        }

        // 2. Thỏ (Động vật ăn cỏ, không phải Voi) chỉ sợ Sói
        if (me instanceof Herbivore && !(me instanceof Elephant)) {
            if (threat instanceof Carnivore) {
                return true;
            }
        }

        // 3. Sói (Động vật ăn thịt) chỉ sợ Voi
        if (me instanceof Carnivore) {
            if (threat instanceof Elephant) {
                return true;
            }
        }

        return false;
    }

    @Override
    public void executeAction(Animal animal, Environment env) {
        double awareness = animal.getPredatorAwarenessRadius();
        List<Entity> entitiesInRadius =
                env.getEntitiesInRadius(animal.getX(), animal.getY(), awareness);

        Vector2D fleeForce = new Vector2D(0, 0);
        boolean isHunted = false;
        Vector2D myPos = new Vector2D(animal.getX(), animal.getY());

        if (entitiesInRadius != null) {
            for (Entity entity : entitiesInRadius) {
                // Bỏ qua nếu là chính mình hoặc thực thể đã chết
                if (entity == animal || !entity.isAlive()) {
                    continue;
                }

                // KIỂM TRA QUY LUẬT SỢ HÃI TẠI ĐÂY
                if (!isAfraidOf(animal, entity)) {
                    continue; // Nếu không sợ thì bỏ qua, không tính lực chạy trốn
                }

                Vector2D predatorPos = new Vector2D(entity.getX(), entity.getY());
                Vector2D pushAway = myPos.subtract(predatorPos);
                double distance = pushAway.length();

                if (distance > 1e-6) {
                    double panicWeight = awareness / distance;
                    fleeForce = fleeForce.add(pushAway.normalize().multiply(panicWeight));
                    isHunted = true;
                }
            }
        }

        if (isHunted) {
            if (fleeForce.length() < 0.1) {
                double escapeAngle = Math.random() * 2 * Math.PI;
                fleeForce = new Vector2D(Math.cos(escapeAngle), Math.sin(escapeAngle)).multiply(2.0);
            } else {
                fleeForce = fleeForce.normalize().multiply(2.0);
            }
        } else {
            if (currentDirection.length() == 0) {
                double angle = Math.random() * 2 * Math.PI;
                currentDirection = new Vector2D(Math.cos(angle), Math.sin(angle));
            }
            fleeForce = currentDirection;
        }

        Vector2D avoidForce = animal.getObstacleAvoidanceVector(30);
        Vector2D combined = fleeForce.add(avoidForce);
        Vector2D desired;
        if (combined.length() > 1e-6) {
            desired = combined.normalize();
        } else {
            desired = fleeForce.normalize();
        }

        if (desired.length() > 1e-6) {
            if (currentDirection.length() < 1e-6) {
                currentDirection = desired;
            } else {
                double ax =
                        currentDirection.x * (1.0 - TURN_SMOOTHING) + desired.x * TURN_SMOOTHING;
                double ay =
                        currentDirection.y * (1.0 - TURN_SMOOTHING) + desired.y * TURN_SMOOTHING;
                Vector2D blended = new Vector2D(ax, ay);
                if (blended.length() > 1e-6) {
                    currentDirection = blended.normalize();
                }
            }
        }

        boolean success =
                animal.move(currentDirection.x * animal.getSpeed(), currentDirection.y * animal.getSpeed());

        if (!success) {
                currentDirection = new Vector2D(-currentDirection.y, currentDirection.x);
        } 
    }
}