package SurvivalStrategy;

import Entity.Entity;
import Entity.Animal.Animal;
import Environment.Environment;
import Vector2D.Vector2D;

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
            chaseForce = targetPos.subtract(myPos).normalize().multiply(2.0); 
        } else {
            if (currentDirection.length() == 0) {
                double angle = Math.random() * 2 * Math.PI;
                currentDirection = new Vector2D(Math.cos(angle), Math.sin(angle));
            }
            chaseForce = currentDirection;
        }

        // SỬA ĐIỂM 1: Tăng sức mạnh của lực né tránh (nhân thêm một hằng số, ví dụ 3.0 hoặc 5.0)
        // Nếu getObstacleAvoidanceVector trả về vector quá nhỏ, nó sẽ không thắng được chaseForce
        Vector2D avoidForce = animal.getObstacleAvoidanceVector(30).multiply(4.0); 
        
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

        // SỬA ĐIỂM 2: Xử lý khi di chuyển thất bại (bị kẹt vào cây hoặc biên)
        if (!success) {
            double angle;
            if (target != null) {
                // Nếu đang đuổi mồi mà đâm vào tường/cây -> Rẽ sang một góc 90 độ (trái hoặc phải) để lách
                double currentAngle = Math.atan2(currentDirection.y, currentDirection.x);
                double turnAngle = (Math.random() > 0.5) ? (Math.PI / 2) : (-Math.PI / 2);
                angle = currentAngle + turnAngle;
            } else {
                // Nếu đang đi dạo mà đâm tường -> Quay mặt ngẫu nhiên
                angle = Math.random() * 2 * Math.PI;
            }
            currentDirection = new Vector2D(Math.cos(angle), Math.sin(angle));
        }
    }
}