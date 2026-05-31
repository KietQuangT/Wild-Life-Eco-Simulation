package SurvivalStrategy;

import Environment.Environment;
import Vector2D.Vector2D;

import java.util.Random;
import Entity.Animal.Animal;

public class PassiveStrategy implements SurvivalStrategy {

    private final Random random = new Random();

    private Vector2D currentDirection = new Vector2D(0, 0);
    private double currentAngle = 0; // Thêm biến lưu góc để xoay mượt hơn
    private int framesRemaining = 0;
    private boolean isResting = false; // Đánh dấu xem nó đang nghỉ hay đang đi

    @Override
    public void executeAction(Animal animal, Environment env) {
        if (animal.isEatingInProgress()) {
            return;
        }

        // 1. CẬP NHẬT TRẠNG THÁI (Đứng im nghỉ ngơi HOẶC Bắt đầu đi dạo)
        if (framesRemaining <= 0) {
            if (Math.random() < 0.30) {
                // 30% cơ hội đứng im nghỉ ngơi
                isResting = true;
                currentDirection = new Vector2D(0, 0);
                framesRemaining = random.nextInt(40) + 40; // Nghỉ từ 40-80 frames
            } else {
                // 70% cơ hội đi dạo
                isResting = false;
                
                // Khởi tạo hướng đi ngẫu nhiên lúc ban đầu
                if (currentDirection.x == 0 && currentDirection.y == 0) {
                    currentAngle = Math.random() * 2 * Math.PI;
                }
                framesRemaining = random.nextInt(60) + 60; // Đi quãng dài hơn (60-120 frames)
            }
        }

        // 2. THỰC HIỆN DI CHUYỂN
        if (!isResting) {
            // -- Lượn cong tự nhiên (Wander) --
            // Thay vì random góc mới 100%, ta chỉ làm lệch góc hiện tại một xíu (~14 độ)
            // Việc này giúp con vật đi theo đường cong mềm mại như đang thong dong gặm cỏ
            double angleJitter = (Math.random() - 0.5) * 0.08;
            currentAngle += angleJitter;

            Vector2D wanderForce = new Vector2D(Math.cos(currentAngle), Math.sin(currentAngle));

            // -- Radar né Nước từ xa --
            // Bán kính radar khoảng 32 pixel (2 ô). Nếu thấy nước, vector này sẽ đẩy con vật ra xa
         // -- Radar né Nước từ xa --
            double radarRadius = 32.0; 
            Vector2D avoidForce = new Vector2D(0, 0);

            // CHỈ NÉ NƯỚC NẾU LÀ ĐỘNG VẬT TRÊN CẠN (Không biết bơi)
            if (!animal.canTraverseWater()) {
                avoidForce = env.getWaterAvoidanceVector(animal.getX(), animal.getY(), radarRadius);
            }

            // -- Kết hợp lực --
            if (avoidForce.length() > 0) {
                // Nếu có nước gần đó -> Bị đẩy ra -> Ưu tiên né nước
                currentDirection = blendDirection(currentDirection, wanderForce.add(avoidForce).normalize(), 0.18);
                
                // Cập nhật lại currentAngle theo hướng vừa né để không bị giật lại hướng cũ
                currentAngle = Math.atan2(currentDirection.y, currentDirection.x); 
            } else {
                // Không có nước -> Thong dong đi theo hướng Wander
                currentDirection = blendDirection(currentDirection, wanderForce, 0.12);
            }

            // -- Thực hiện bước đi --
            boolean success = animal.move(
                    currentDirection.x * animal.getSpeed(),
                    currentDirection.y * animal.getSpeed());

            // -- Xử lý đụng tường (Map bounds) --
            if (!success) {
                // Nếu đi thất bại, thay vì random mù quáng (có thể làm nó đâm tường tiếp),
                // Ép nó quay ngoắt 180 độ (Math.PI) cộng thêm một chút lệch ngẫu nhiên.
                currentAngle += Math.PI + (Math.random() - 0.5); 
                framesRemaining = 0; // Tính toán lại ngay ở frame tiếp theo
            } else {
                framesRemaining--; // Chỉ trừ frame khi đi thành công
            }
            
        } else {
            // Nếu đang nghỉ ngơi thì chỉ cần giảm thời gian đếm ngược
            framesRemaining--;
        }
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
}
