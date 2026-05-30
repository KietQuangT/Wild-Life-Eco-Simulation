package SurvivalStrategy;

import Entity.Animal.Animal;
import Environment.Environment;
import Vector2D.Vector2D;

public class FindFoodStrategy implements SurvivalStrategy {

    private Vector2D targetWaypoint = null;
    private int waypointTimer = 0;

    @Override
    public void executeAction(Animal animal, Environment env) {
        Vector2D myPos = new Vector2D(animal.getX(), animal.getY());

        // 1. TẠO MỤC TIÊU DÒ ĐƯỜNG (WAYPOINT)
        if (targetWaypoint == null || myPos.subtract(targetWaypoint).length() < 50 || waypointTimer <= 0) {
            
            // --- THÊM VÒNG LẶP KIỂM TRA NƯỚC Ở ĐÂY ---
            int maxAttempts = 15; // Thử random tối đa 15 lần
            boolean foundSafeSpot = false;

            for (int i = 0; i < maxAttempts; i++) {
                double randX = Math.random() * env.getWidth();
                double randY = Math.random() * env.getHeight();
                
                // Kiểm tra xem tọa độ này có phải là đất liền không
                boolean isLand = env.isTerrestrialTerrainAt(randX, randY);
                
                // Chấp nhận nếu tọa độ là đất liền, HOẶC nếu con vật này biết bơi
                if (isLand || animal.canTraverseWater()) {
                    targetWaypoint = new Vector2D(randX, randY);
                    waypointTimer = 300; 
                    foundSafeSpot = true;
                    break; // Tìm được chỗ ngon rồi thì thoát vòng lặp sớm!
                }
            }

            // (Safety Fallback) Nếu cực kỳ xui xẻo, random 15 lần đều rớt xuống hồ
            // Cho nó nhích bừa một đoạn ngắn xung quanh nó để chống kẹt
            if (!foundSafeSpot) {
                targetWaypoint = new Vector2D(
                    myPos.x + (Math.random() - 0.5) * 100, 
                    myPos.y + (Math.random() - 0.5) * 100
                );
                waypointTimer = 60; // Set timer ngắn lại để mau tìm điểm mới
            }
            // ------------------------------------------
        }
        waypointTimer--;

        // 2. TÍNH HƯỚNG CHẠY VỀ WAYPOINT
        Vector2D moveForce = targetWaypoint.subtract(myPos).normalize();

        // 3. NÉ CÂY, NÉ HỒ VÀ BỜ TƯỜNG (Trọng số 1.0 vì lúc này chỉ đang dò đường)
        Vector2D avoidForce = animal.getObstacleAvoidanceVector(animal.getVision());
        Vector2D finalDir = moveForce.add(avoidForce).normalize();

        // 4. DI CHUYỂN
        boolean success = animal.move(finalDir.x * animal.getSpeed(), finalDir.y * animal.getSpeed());

        // CHỐT KẸT: Nếu đập mặt vào hồ hoặc tường mà không lách được, lập tức bỏ waypoint này để random chỗ khác!
        if (!success) {
            targetWaypoint = null; 
        }
    }
}