package Entity.Plant;

import java.awt.Color;

import Environment.Environment;

public abstract class Tree extends Plant {

	public static final int MATURE_SIZE = 20;

	protected Tree(double x, double y, Environment env, int size, Color color) {
		super(x, y, env);
		this.size = size;
		this.growthRate = 15;
		this.color = color;
	}

	/**
	 * Seedlings return false so animals can walk through them.
	 */
	public boolean isSolidObstacle() {
		return true;
	}

	// --- THÊM VÀO PHẦN KHAI BÁO CỦA TREE.JAVA ---
    private java.util.List<Entity.Plant.Apple> apples = new java.util.ArrayList<>();
    private int appleRespawnTimer = 0;

    // --- CẬP NHẬT HÀM update() CỦA TREE.JAVA ---
    @Override
    public void update(Environment env) {
        if (!isAlive()) return;
        
        // Dọn dẹp những quả táo đã bị Voi cắn hết (chết)
        apples.removeIf(apple -> !apple.isAlive());

        // Kiểm tra mùa sinh sản từ Clock
        boolean isBreedingSeason = false;
        if (env.getClock() != null) {
            isBreedingSeason = env.getClock().isBreedingSeason();
        }

        // Mùa sinh sản max 3 quả, mùa thường max 2 quả
        int maxApples = isBreedingSeason ? 3 : 2;

        if (apples.size() < maxApples) {
            this.appleRespawnTimer++;
            
            // 20 giây * 60 FPS = 1200 frames (Thêm chút random cho tự nhiên)
            if (this.appleRespawnTimer >= 1200 + (Math.random() * 200)) {
                this.appleRespawnTimer = 0;
                spawnApple(env);
            }
        } else {
            this.appleRespawnTimer = 0; // Đầy cây rồi thì ngừng đếm
        }
    }

    // --- THÊM HÀM MỌC TÁO ---
    private void spawnApple(Environment env) {
        // Mọc ngẫu nhiên lưa thưa xung quanh tán cây (bán kính size / 2)
        double radius = this.getSize() / 2.0 - 5;
        double offsetX = (Math.random() * 2 - 1) * radius;
        double offsetY = (Math.random() * 2 - 1) * radius;

        Apple newApple = new Apple(this.x + offsetX, this.y + offsetY, env);
        apples.add(newApple);
        
        // Đưa vào map (Dùng hàm spawnEntity để tránh lỗi Concurrent)
        env.spawnEntity(newApple); 
    }
}
