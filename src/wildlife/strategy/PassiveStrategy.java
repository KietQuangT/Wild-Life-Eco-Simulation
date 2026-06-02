package wildlife.strategy;

import java.util.Random;
import wildlife.entity.animal.Animal;
import wildlife.environment.Environment;
import wildlife.util.Vector2D;

public class PassiveStrategy implements SurvivalStrategy {
    private static final int BAD_DIRECTION_MEMORY_FRAMES = 120;
    private static final double DIRECTION_REJECTION_DOT = 0.7;

    private final Random random = new Random();

    private Vector2D currentDirection = new Vector2D(0, 0);
    private double currentAngle = 0; // Thêm biến lưu góc để xoay mượt hơn
    private int framesRemaining = 0;
    private boolean isResting = false; // Đánh dấu xem nó đang nghỉ hay đang đi
    private Vector2D badDirection = null;
    private int badDirectionTimer = 0;

    @Override
    public void executeAction(Animal animal, Environment env) {
        if (animal.isEatingInProgress()) {
            return;
        }
        tickBadDirectionMemory();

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
                    currentAngle = chooseSafeAngle(animal, env);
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

            boolean nearEdge = isNearMapEdge(animal, env);

            // -- Xử lý đụng tường (Map bounds) --
            if (!success || nearEdge) {
                rememberBadDirection(currentDirection);
                currentAngle = chooseSafeAngle(animal, env);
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

    private double chooseSafeAngle(Animal animal, Environment env) {
        Vector2D centerBias = new Vector2D(env.getWidth() / 2.0 - animal.getX(), env.getHeight() / 2.0 - animal.getY());
        
        // Sửa toán tử 3 ngôi thành if-else tường minh để tránh lỗi VerifyError của Eclipse
        Vector2D centerDir;
        if (centerBias.length() > 1e-6) {
            centerDir = centerBias.normalize();
        } else {
            centerDir = new Vector2D(1, 0);
        }

        for (int i = 0; i < 12; i++) {
            double angle = Math.random() * 2 * Math.PI;
            Vector2D candidate = new Vector2D(Math.cos(angle), Math.sin(angle));
            if (isBadDirection(candidate)) {
                continue;
            }
            double dot = candidate.x * centerDir.x + candidate.y * centerDir.y;
            if (isNearMapEdge(animal, env)) {
                if (dot > -0.15) {
                    return angle;
                }
            } else if (dot > -0.65) {
                return angle;
            }
        }

        return Math.atan2(centerDir.y, centerDir.x) + (Math.random() - 0.5) * 0.5;
    }

    private void rememberBadDirection(Vector2D direction) {
        if (direction.length() <= 1e-6) {
            return;
        }
        badDirection = direction.normalize();
        badDirectionTimer = BAD_DIRECTION_MEMORY_FRAMES;
    }

    private void tickBadDirectionMemory() {
        if (badDirectionTimer > 0) {
            badDirectionTimer--;
            if (badDirectionTimer == 0) {
                badDirection = null;
            }
        }
    }

    private boolean isBadDirection(Vector2D candidate) {
        if (badDirection == null || candidate.length() <= 1e-6) {
            return false;
        }
        Vector2D norm = candidate.normalize();
        double dot = norm.x * badDirection.x + norm.y * badDirection.y;
        return dot >= DIRECTION_REJECTION_DOT;
    }

    private boolean isNearMapEdge(Animal animal, Environment env) {
        double margin = Math.max(34.0, animal.getSize() * 2.2);
        return animal.getX() <= margin
                || animal.getX() >= env.getWidth() - margin
                || animal.getY() <= margin
                || animal.getY() >= env.getHeight() - margin;
    }
}
