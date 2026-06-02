package wildlife.strategy;

import wildlife.entity.Entity;
import wildlife.entity.animal.Animal;
import wildlife.environment.Environment;
import wildlife.util.Vector2D;

import java.util.List;

public class HunterStrategy implements SurvivalStrategy {

    private Vector2D currentDirection = new Vector2D(0, 0);

    @Override
    public void executeAction(Animal animal, Environment env) {
        if (animal.isEatingInProgress()) {
            return;
        }

        List<Entity> entitiesInRadius = env.getEntitiesInRadius(animal.getX(), animal.getY(), animal.getVision());
        Entity target = null;
        double minDistance = Double.MAX_VALUE;

        if (entitiesInRadius != null) {
            for (Entity entity : entitiesInRadius) {
                if (entity == animal || !entity.isAlive() || !animal.canEat(entity)) {
                    continue;
                }
                double distance = Math.hypot(entity.getX() - animal.getX(), entity.getY() - animal.getY());
                if (distance < minDistance) {
                    minDistance = distance;
                    target = entity;
                }
            }
        }

        Vector2D chaseForce = new Vector2D(0, 0);
        Vector2D myPos = new Vector2D(animal.getX(), animal.getY());

        if (target != null) {
            if (animal.eat(target)) {
                return;
            }
            Vector2D targetPos = new Vector2D(target.getX(), target.getY());
            // Lực hút tới mồi đang có độ lớn là 2.0
            chaseForce = targetPos.subtract(myPos).normalize().multiply(2.0); 
        } else {
            if (currentDirection.length() == 0) {
                double angle = Math.random() * 2 * Math.PI;
                currentDirection = new Vector2D(Math.cos(angle), Math.sin(angle));
            }
            chaseForce = currentDirection;
        }

        // SỬA ĐIỂM 1: Điều chỉnh linh hoạt lực né tránh để không áp đảo lực săn mồi
        Vector2D avoidForce;
        if (target != null) {
            // Khi đang săn mồi: Lực né max = 0.9 * 1.5 = 1.35.
            // Vì 1.35 < 2.0 (lực hút mồi), thú vẫn sẽ có xu hướng tịnh tiến vào mồi
            // nhưng vẫn giữ được một chút lực đẩy để trượt (slide) men theo bờ hồ/viền map.
            avoidForce = animal.getObstacleAvoidanceVector(30).multiply(1.5); 
        } else {
            // Khi đi dạo (không có target): Né tường/hồ mạnh hơn để đi mượt mà ở khu vực trống
            avoidForce = animal.getObstacleAvoidanceVector(30).multiply(2.0);
        }
        
        Vector2D combined = chaseForce.add(avoidForce);
        Vector2D finalDirection;
        if (combined.length() > 1e-6) {
            finalDirection = combined.normalize();
        } else {
            finalDirection = chaseForce.normalize();
        }

        if (finalDirection.length() > 1e-6) {
            currentDirection = finalDirection;
        }

        boolean success = animal.move(currentDirection.x * animal.getSpeed(), currentDirection.y * animal.getSpeed());

        // SỬA ĐIỂM 2: Xử lý khi di chuyển thất bại
        if (!success) {
            double angle;
            if (target != null) {
                double currentAngle = Math.atan2(currentDirection.y, currentDirection.x);
                double turnAngle = (Math.random() > 0.5) ? (Math.PI / 2) : (-Math.PI / 2);
                angle = currentAngle + turnAngle;
            } else {
                angle = Math.random() * 2 * Math.PI;
            }
            currentDirection = new Vector2D(Math.cos(angle), Math.sin(angle));
        }
    }
}