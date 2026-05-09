package SurvivalStrategy;

import java.util.List;
import Entity.*;
import Environment.Environment;
import Vector2D.Vector2D;

public class HunterStrategy implements SurvivalStrategy {
    private Vector2D currentDirection = new Vector2D(0, 0);

    @Override
    public void executeAction(Animal animal, Environment env) {
        List<Entity> entitiesInRadius = env.getEntitiesInRadius(animal.getX(), animal.getY(), animal.getVision());
        Entity target = null;
        double minDistance = Double.MAX_VALUE; 

        // ... (Đoạn code vòng lặp for tìm target bạn giữ nguyên nhé) ...
        if (entitiesInRadius != null) {
            for (Entity entity : entitiesInRadius) {
                if (entity == animal || !entity.isAlive() || !animal.canEat(entity)) continue; 
                double distance = Math.sqrt(Math.pow(entity.getX() - animal.getX(), 2) + Math.pow(entity.getY() - animal.getY(), 2));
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
                double angle = Math.random() * 2 * Math.PI;
                currentDirection = new Vector2D(Math.cos(angle), Math.sin(angle));
                chaseForce = currentDirection;
            } else {
                Vector2D targetPos = new Vector2D(target.getX(), target.getY());
                
                // Hướng về con mồi = (Mồi - Mình). Chuẩn hóa rồi Nhân đôi lực!
                chaseForce = targetPos.subtract(myPos).normalize().multiply(2.0);
            }
        } 
        else {
            if (currentDirection.length() == 0) {
                double angle = Math.random() * 2 * Math.PI;
                currentDirection = new Vector2D(Math.cos(angle), Math.sin(angle));
            }
            chaseForce = currentDirection;
        }

        // Xin lực né cây
        Vector2D avoidForce = animal.getObstacleAvoidanceVector(30);

        // HỢP LỰC: (Lực đuổi + Lực né). Chuẩn hóa!
        Vector2D finalDirection = chaseForce.add(avoidForce).normalize();

        if (finalDirection.length() > 0) {
            currentDirection = finalDirection; 
        }

        // Di chuyển
        
     // Di chuyển
        boolean success = animal.move(currentDirection.x * animal.getSpeed(), currentDirection.y * animal.getSpeed());
        
        // SỬA Ở ĐÂY: Chỉ đi lạc (random hướng) khi không có mục tiêu
        if (!success && target == null) {
            double angle = Math.random() * 2 * Math.PI;
            currentDirection = new Vector2D(Math.cos(angle), Math.sin(angle));
        }
    }
}