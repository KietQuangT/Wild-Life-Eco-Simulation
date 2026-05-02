package SurvivalStrategy;

import java.util.List;

import Entity.Animal;
import Entity.Entity;
import Entity.Carnivore; 
import Environment.Environment;
import Vector2D.Vector2D;

public class ScaredStrategy implements SurvivalStrategy {
    private Vector2D currentDirection = new Vector2D(0, 0);
    
    // THÊM BIẾN NÀY: Đồng hồ đếm ngược số frame để con Thỏ lách khỏi chỗ kẹt
    private int escapeFrames = 0; 

    @Override
    public void executeAction(Animal animal, Environment env) {
        List<Entity> entitiesInRadius = env.getEntitiesInRadius(animal.getX(), animal.getY(), animal.getVision());
        
        Entity predator = null;
        double minDistance = Double.MAX_VALUE; 

        if (entitiesInRadius != null) {
            for (Entity entity : entitiesInRadius) {
                // Chỉ tìm thú ăn thịt (Carnivore)
                if (entity == animal || !entity.isAlive() || !(entity instanceof Carnivore)) {
                    continue; 
                }

                double distX = entity.getX() - animal.getX();
                double distY = entity.getY() - animal.getY();
                double distance = Math.sqrt(distX * distX + distY * distY);

                if (distance < minDistance) {
                    minDistance = distance;
                    predator = entity; // Lưu lại con sói gần nhất
                }
            }
        }

        // ==========================================
        // QUYẾT ĐỊNH HƯỚNG CHẠY TRỐN
        // ==========================================
        if (escapeFrames > 0) {
            // ĐANG BẬN TÁCH NHAU RA -> Bỏ ngoài tai mọi thứ, cắm đầu chạy theo hướng random
            escapeFrames--;
        } 
        else if (predator != null) {
            // HẾT KẸT -> Dò lại vị trí Sói để chạy ngược lại
            double dirX = predator.getX() - animal.getX();
            double dirY = predator.getY() - animal.getY();
            
            // ĐẢO NGƯỢC VECTOR (Chạy theo hướng ngược lại)
            Vector2D newDir = new Vector2D(-dirX, -dirY);
            if (newDir.length() > 0) {
                currentDirection = newDir.normalize(); 
            }
        } 
        else {
            // An toàn -> Chạy thẳng theo quán tính thêm một chút
            if (currentDirection.x == 0 && currentDirection.y == 0) {
                double angle = Math.random() * 2 * Math.PI;
                currentDirection = new Vector2D(Math.cos(angle), Math.sin(angle));
            }
        }

        // ==========================================
        // DI CHUYỂN VÀ XỬ LÝ KẸT ĐƯỜNG
        // ==========================================
        boolean success = animal.move(currentDirection.x * animal.getSpeed(), currentDirection.y * animal.getSpeed());
        
        // Chạy hoảng loạn mà đập mặt vào tường hoặc vào con Thỏ khác
        if (!success) {
            // Lập tức bẻ lái sang một góc ngẫu nhiên
            double angle = Math.random() * 2 * Math.PI;
            currentDirection = new Vector2D(Math.cos(angle), Math.sin(angle));
            
            // Ép con thỏ phải chạy theo hướng bẻ lái này trong 15 frames để thoát hẳn ra ngoài
            escapeFrames = 15; 
        }
    }
}