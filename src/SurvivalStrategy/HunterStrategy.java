package SurvivalStrategy;

import java.util.List;
import Entity.*;
import Environment.Environment;
import Vector2D.Vector2D;

public class HunterStrategy implements SurvivalStrategy {
    private Vector2D currentDirection = new Vector2D(0, 0);
    
    // THÊM BIẾN NÀY: Đồng hồ đếm ngược số frame cần để lách qua chỗ kẹt
    private int escapeFrames = 0; 

    @Override
    public void executeAction(Animal animal, Environment env) {
        List<Entity> entitiesInRadius = env.getEntitiesInRadius(animal.getX(), animal.getY(), animal.getVision());
        Entity target = null;
        double minDistance = Double.MAX_VALUE; 

        // ... (Đoạn code vòng lặp for tìm target bạn giữ nguyên nhé) ...
        if (entitiesInRadius != null) {
            for (Entity entity : entitiesInRadius) {
                if (entity == animal || !entity.isAlive() || !(entity instanceof Herbivore)) continue; 
                double distance = Math.sqrt(Math.pow(entity.getX() - animal.getX(), 2) + Math.pow(entity.getY() - animal.getY(), 2));
                if (distance < minDistance) {
                    minDistance = distance;
                    target = entity; 
                }
            }
        }

        // ==========================================
        // QUYẾT ĐỊNH HƯỚNG ĐI 
        // ==========================================
        if (escapeFrames > 0) {
            // ĐANG BẬN LÁCH QUA NHAU -> Trừ thời gian và KHÔNG THÈM NHÌN TARGET NỮA
            escapeFrames--;
        } 
        else if (target != null) {
            // NẾU HẾT KẸT RỒI -> Đuổi theo target bình thường
            if (animal.eat(target)) {
                // Ăn xong thì đi dạo
                double angle = Math.random() * 2 * Math.PI;
                currentDirection = new Vector2D(Math.cos(angle), Math.sin(angle));
            } else {
                double dirX = target.getX() - animal.getX();
                double dirY = target.getY() - animal.getY();
                Vector2D newDir = new Vector2D(dirX, dirY);
                if (newDir.length() > 0) {
                    currentDirection = newDir.normalize(); 
                }
            }
        } 
        else {
            // Không thấy mồi -> Đi thẳng
            if (currentDirection.x == 0 && currentDirection.y == 0) {
                double angle = Math.random() * 2 * Math.PI;
                currentDirection = new Vector2D(Math.cos(angle), Math.sin(angle));
            }
        }

        // ==========================================
        // DI CHUYỂN VÀ KIỂM TRA KẸT
        // ==========================================
        boolean success = animal.move(currentDirection.x * animal.getSpeed(), currentDirection.y * animal.getSpeed());
        
        if (!success) {
            // BỊ KẸT -> Đổi hướng ngẫu nhiên
            double angle = Math.random() * 2 * Math.PI;
            currentDirection = new Vector2D(Math.cos(angle), Math.sin(angle));
            
            // SET THỜI GIAN "MÙ": Bắt buộc đi theo hướng random này trong 15 frames để thoát ra hẳn
            escapeFrames = 15; 
        }
    }
}