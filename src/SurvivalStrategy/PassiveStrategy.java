package SurvivalStrategy;
import java.util.Random;

import Entity.Animal;
import Environment.Environment;
import Vector2D.Vector2D;

public class PassiveStrategy implements SurvivalStrategy {
    private Random random = new Random();
    
    private Vector2D currentDirection = new Vector2D(0, 0);
    // Đồng hồ đếm ngược: Số frame tiếp theo sẽ giữ nguyên hành động này
    private int framesRemaining = 0; 

    @Override
    public void executeAction(Animal animal, Environment env) {
        
        // 1. Kiểm tra xem đã đến lúc phải đổi hành động chưa?
        if (framesRemaining <= 0) {
            
            // TUNG XÚC XẮC: 30% cơ hội đứng im, 70% cơ hội di chuyển
            if (Math.random() < 0.30) {
                // TRẠNG THÁI NGHỈ NGƠI
                currentDirection = new Vector2D(0, 0); // Vận tốc bằng 0
                // Cho nó đứng nghỉ lâu một chút (ví dụ: 60 đến 150 frames)
                framesRemaining = random.nextInt(30) + 40; 
                
            } else {
                // TRẠNG THÁI DI CHUYỂN
                double angle = Math.random() * 2 * Math.PI;
                // Lưu ý: cos và sin mặc định đã tạo ra vector độ dài = 1 rồi
                currentDirection = new Vector2D(Math.cos(angle), Math.sin(angle));
                
                // Di chuyển một quãng ngắn rồi dừng lại suy nghĩ tiếp
                framesRemaining = random.nextInt(30) + 30; 
            }
        }

        // 2. Thực hiện hành động (Nếu currentDirection là 0,0 thì nó sẽ đứng im)
        boolean success = animal.move(this.currentDirection.x * animal.getSpeed(), this.currentDirection.y * animal.getSpeed());
        
        // 3. Xử lý va chạm mép bản đồ / mép hồ
        // LƯU Ý QUAN TRỌNG: Chỉ đổi hướng khi nó thực sự ĐANG ĐI (hướng != 0,0) mà bị kẹt
        if (!success && (currentDirection.x != 0 || currentDirection.y != 0)) {
            // Đụng tường rồi, quay đầu đi hướng ngẫu nhiên khác ngay lập tức
            double angle = Math.random() * 2 * Math.PI;
            currentDirection = new Vector2D(Math.cos(angle), Math.sin(angle));
        }  
        
        // 4. Trừ đi 1 frame thời gian chờ
        framesRemaining--;
    }
}