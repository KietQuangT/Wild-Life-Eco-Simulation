package SimulationEngine;

import Environment.*;
import java.util.function.BiFunction;
import java.util.List;
import UIandRender.*;
import Entity.*;

public class SimulationEngine {
    private Environment env;
    private IRenderer renderer;
    private boolean isRunning = true;
    private boolean isPaused = false;

    public void setPaused(boolean paused) {
        this.isPaused = paused;
    }

    public SimulationEngine(IRenderer currentRenderer, double forestRatio, double lakeRatio, int numRabbits, int numWolves, int numTrees,int numGlass) {
        // Khởi tạo Map
        env = new Map(1500, 800, forestRatio / 100, lakeRatio / 100);
        this.renderer = currentRenderer;
        
        // Sinh sản ngẫu nhiên với thuật toán an toàn
        spawnRandom(numRabbits, (x, y) -> new Rabbit(x, y, env), true);
        spawnRandom(numWolves, (x, y) -> new Wolf(x, y, env), true);
        spawnRandom(numTrees, (x, y) -> new Tree(x, y, env), true);
        spawnRandom(numGlass,(x,y)->new Glass(x,y,env),true);
    }

    public void gameLoop() {
        while (isRunning) {
            
            // 1. CHỈ CẬP NHẬT LOGIC KHI KHÔNG BỊ TẠM DỪNG
            if (!isPaused) {
                // Mẹo: Dùng vòng lặp chạy ngược từ cuối lên. 
                // Như vậy khi có con vật nào chết và bị xóa khỏi List, game sẽ không bị văng lỗi.
                List<Entity> list = env.getEntities();
                for (int i = list.size() - 1; i >= 0; i--) {
                    list.get(i).update(env);
                }
            }

            // 2. LUÔN LUÔN VẼ (Dù game có đang Pause thì vẫn phải vẽ)
            renderer.drawMap(env);
            renderer.drawEntities(env.getEntities());
            renderer.updateFrame();

            // 3. LUÔN LUÔN SLEEP ĐỂ KHÔNG CHÁY CPU
            try {
                Thread.sleep(30); 
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    // =========================================================================
    // HỆ THỐNG SPAWN AN TOÀN CHỐNG KẸT
    // =========================================================================

    // Hàm Mắt Thần: Quét xem tọa độ (x,y) dự tính có bị đè lên con nào đã đẻ trước đó không
    private boolean isValidSpawnSpot(double x, double y, int newSize) {
        for (Entity e : env.getEntities()) {
            double dx = x - e.getX();
            double dy = y - e.getY();
            double distance = Math.sqrt(dx * dx + dy * dy);
            
            // Khoảng cách an toàn = Bán kính con mới + Bán kính con cũ + 2 pixel nhô ra cho thoáng
            double safeDistance = (newSize / 2.0) + (e.getSize() / 2.0) + 2;
            
            if (distance < safeDistance) {
                return false; // Bị đè lên con khác rồi!
            }
        }
        return true; // Chỗ này trống trải, an toàn!
    }

    // Hàm Spawn chính
    private void spawnRandom(int count, BiFunction<Double, Double, Entity> entityFactory, boolean targetOnLand) {
        
        // Tính toán diện tích khả dụng
        double requiredArea = targetOnLand ? (1 - env.getPercentLake()) * env.getTotalArea() 
                                           : env.getPercentLake() * env.getTotalArea();

        if (requiredArea >= count) {
            
            // --- THỦ THUẬT LẤY SIZE ĐỘNG ---
            // Tạo một con "nháp" ở toạ độ (0,0) tạm thời để đo kích thước
            Entity dummy = entityFactory.apply(0.0, 0.0);
            int size = dummy.getSize(); 
            int radius = size / 2;
            // -------------------------------

            for (int i = 0; i < count; i++) {
                double randX = 0;
                double randY = 0;
                boolean validSpot = false;
                int attempts = 0; // Bộ đếm chống treo máy (Infinite Loop)

                // Cố gắng tìm chỗ trống (tối đa 100 lần thử cho mỗi con)
                while (!validSpot && attempts < 100) {
                    randX = radius + Math.random() * (env.getWidth() - size);
                    randY = radius + Math.random() * (env.getHeight() - size);

                    // Kiểm tra ĐIỀU KIỆN 1: Có đúng loại địa hình (Đất/Nước) không?
                    boolean correctTerrain = (env.onLand((int) randX, (int) randY) == targetOnLand);
                    
                    // Kiểm tra ĐIỀU KIỆN 2: Có bị đè lên con nào không?
                    boolean noOverlap = false;
                    if (correctTerrain) { // Chỉ kiểm tra đè khi địa hình đã đúng để tiết kiệm CPU
                        noOverlap = isValidSpawnSpot(randX, randY, size);
                    }

                    // Nếu thỏa mãn cả 2 điều kiện -> Chốt tọa độ!
                    if (correctTerrain && noOverlap) {
                        validSpot = true;
                    } else {
                        attempts++; // Tìm thất bại, thử lại lần nữa
                    }
                }

                // Có tọa độ chuẩn rồi thì đẻ thật và ném vào môi trường
                if (validSpot) {
                    Entity newEntity = entityFactory.apply(randX, randY);
                    env.spawnEntity(newEntity);
                } else {
                    // Nếu tìm 100 lần vẫn không ra chỗ trống (Map quá chật)
                    System.out.println("Bản đồ quá chật! Không tìm được chỗ trống cho sinh vật thứ " + (i+1));
                }
            }
        }
    }

    // Hàm gọi khi muốn dọn dẹp Engine
    public void stopEngine() {
        this.isRunning = false;
    }
}