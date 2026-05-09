package SurvivalStrategy;

import java.util.List;

import Entity.Animal;
import Entity.Entity;
import Entity.Carnivore; 
import Environment.Environment;
import Vector2D.Vector2D;

public class ScaredStrategy implements SurvivalStrategy {
    private Vector2D currentDirection = new Vector2D(0, 0);

    @Override
    public void executeAction(Animal animal, Environment env) {
        List<Entity> entitiesInRadius = env.getEntitiesInRadius(animal.getX(), animal.getY(), animal.getVision());
        
        Vector2D fleeForce = new Vector2D(0, 0);
        boolean isHunted = false;
        Vector2D myPos = new Vector2D(animal.getX(), animal.getY());

        if (entitiesInRadius != null) {
            for (Entity entity : entitiesInRadius) {
                // Quét TẤT CẢ Thú ăn thịt trong tầm nhìn
                if (entity == animal || !entity.isAlive() || !(entity instanceof Carnivore)) continue;

                Vector2D predatorPos = new Vector2D(entity.getX(), entity.getY());
                
                // Vector hướng từ Sói -> Mình
                Vector2D pushAway = myPos.subtract(predatorPos);
                double distance = pushAway.length();

                if (distance > 0) {
                    // CÔNG THỨC TRỌNG SỐ: Sói càng gần, lực đẩy càng mạnh
                    double panicWeight = animal.getVision() / distance; 
                    
                    // CỘNG DỒN tất cả các lực đẩy từ đàn Sói lại
                    fleeForce = fleeForce.add(pushAway.normalize().multiply(panicWeight));
                    isHunted = true;
                }
            }
        }

        // ==========================================
        // XỬ LÝ LỰC CHẠY TRỐN VÀ CHỐNG "CHẾT ĐỨNG"
        // ==========================================
        if (isHunted) {
            // NẾU BỊ KẸP GIỮA 2 CON SÓI: 2 lực đẩy ngược chiều sẽ triệt tiêu nhau khiến độ dài Vector ~ 0.
            if (fleeForce.length() < 0.1) {
                // Bẻ lái vọt ra một góc bất kỳ (như một cú lách vuông góc) để thoát khỏi đường thẳng
                double escapeAngle = Math.random() * 2 * Math.PI;
                fleeForce = new Vector2D(Math.cos(escapeAngle), Math.sin(escapeAngle)).multiply(2.0);
            } else {
                // Tình huống bình thường: Chuẩn hóa hướng trốn chạy cuối cùng
                fleeForce = fleeForce.normalize().multiply(2.0);
            }
        } else {
            // Không có con sói nào -> Đi dạo
            if (currentDirection.length() == 0) {
                double angle = Math.random() * 2 * Math.PI;
                currentDirection = new Vector2D(Math.cos(angle), Math.sin(angle));
            }
            fleeForce = currentDirection;
        }

        // Xin thêm lực né cây (Radar quét 40 pixel)
        Vector2D avoidForce = animal.getObstacleAvoidanceVector(30);

        // HỢP LỰC CUỐI: (Lực trốn Sói + Lực né Cây)
        Vector2D finalDirection = fleeForce.add(avoidForce).normalize();

        if (finalDirection.length() > 0) {
            currentDirection = finalDirection;
        }

        // ==========================================
        // DI CHUYỂN
        // ==========================================
        boolean success = animal.move(currentDirection.x * animal.getSpeed(), currentDirection.y * animal.getSpeed());
        
        // Tránh kẹt vào tường hoặc đàn thỏ khác
        if (!success) {
            double angle = Math.random() * 2 * Math.PI;
            currentDirection = new Vector2D(Math.cos(angle), Math.sin(angle));
        }
    }
}