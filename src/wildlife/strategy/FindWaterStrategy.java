package wildlife.strategy;

import wildlife.entity.animal.Animal;
import wildlife.environment.Environment;
import wildlife.environment.Map;
import wildlife.util.Vector2D;

public class FindWaterStrategy implements SurvivalStrategy {
    
    private Vector2D currentScentDir = null;
    private int scentTimer = 0;
    
    // --- THÊM 2 BIẾN NÀY ĐỂ MƯỢT HÓA ĐỘ NHIỄU ---
    private Vector2D currentNoise = new Vector2D(0, 0);
    private int noiseTimer = 0;
    private Vector2D currentMoveDir = new Vector2D(0, 0);

    @Override
    public void executeAction(Animal animal, Environment env) {
        if (!(env instanceof Map)) return;
        Map map = (Map) env;
        Vector2D myPos = new Vector2D(animal.getX(), animal.getY());

        if (isAtWaterEdge(animal, map)) {
            animal.setDrinking(true);
            animal.setThirst(animal.getExactThirst() + 1); 
            return; 
        }

        animal.setDrinking(false);
        Vector2D moveDir = new Vector2D(0, 0);

        if (animal.getKnownWaterLocation() != null) {
            Vector2D exactDir = animal.getKnownWaterLocation().subtract(myPos).normalize();
            
            // --- SỬA Ở ĐÂY: Dùng Timer để giữ nguyên hướng lách trong 15 frame ---
            if (noiseTimer <= 0) {
                currentNoise = new Vector2D(Math.random() - 0.5, Math.random() - 0.5).normalize();
                noiseTimer = 45; // Giữ hướng nhiễu lâu hơn để đi mềm hơn
            } else {
                noiseTimer--;
            }
            
            moveDir = exactDir.multiply(0.92).add(currentNoise.multiply(0.08)).normalize();
            // ----------------------------------------------------------------------
            
        } else {
            if (scentTimer <= 0 || currentScentDir == null) {
                currentScentDir = animal.getWaterScentDirection(map);
                scentTimer = 60; 
            } else {
                scentTimer--;
            }
            
            if (currentScentDir != null) {
                moveDir = currentScentDir;
            } else {
                moveDir = new Vector2D(Math.random() - 0.5, Math.random() - 0.5).normalize();
            }
        }

        // TẮT lực đẩy của hồ (đã hướng dẫn ở phần trước, nếu bạn sửa rồi thì gọi true)
        Vector2D avoidance = animal.getObstacleAvoidanceVector(animal.getVision());
        Vector2D finalDir = moveDir.add(avoidance).normalize();
        currentMoveDir = blendDirection(currentMoveDir, finalDir, 0.22);

        animal.move((currentMoveDir.x) * animal.getSpeed(), currentMoveDir.y * animal.getSpeed());
    }

    private Vector2D blendDirection(Vector2D current, Vector2D target, double targetWeight) {
        if (current.length() <= 1e-6) {
            return target.normalize();
        }

        Vector2D blended = current.multiply(1.0 - targetWeight).add(target.multiply(targetWeight));
        if (blended.length() <= 1e-6) {
            return target.normalize();
        }
        return blended.normalize();
    }

    private boolean isAtWaterEdge(Animal animal, Map map) {
        int px = (int) animal.getX();
        int py = (int) animal.getY();
        int lakeRgb = map.getLakeColor().getRGB();
        
        int r = (int)(animal.getSize() / 2) + 2; 
        int[][] checks = { {px-r, py}, {px+r, py}, {px, py-r}, {px, py+r} };
        for (int[] pos : checks) {
            int x = pos[0]; int y = pos[1];
            if (x >= 0 && x < map.getWidth() && y >= 0 && y < map.getHeight()) {
                if (map.getRGB(x, y) == lakeRgb) {
                    return true;
                }
            }
        }
        return false;
    }
}
