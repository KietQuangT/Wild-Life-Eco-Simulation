package SurvivalStrategy;

import Environment.Environment;
import Vector2D.Vector2D;

import java.util.Random;

import Entity.Animal.Animal;

public class PassiveStrategy implements SurvivalStrategy {

    private final Random random = new Random();

    private Vector2D currentDirection = new Vector2D(0, 0);
    private int framesRemaining = 0;

    @Override
    public void executeAction(Animal animal, Environment env) {
        if (animal.isEatingInProgress()) {
            return;
        }

        if (framesRemaining <= 0) {
            if (Math.random() < 0.30) {
                currentDirection = new Vector2D(0, 0);
                framesRemaining = random.nextInt(30) + 40;
            } else {
                double angle = Math.random() * 2 * Math.PI;
                currentDirection = new Vector2D(Math.cos(angle), Math.sin(angle));
                framesRemaining = random.nextInt(30) + 30;
            }
        }
        boolean success = animal.move(
                this.currentDirection.x * animal.getSpeed(),
                this.currentDirection.y * animal.getSpeed());

        // Nếu di chuyển thất bại (đâm tường), ép nó đổi hướng ngẫu nhiên ở frame tiếp theo
        if (!success && (currentDirection.x != 0 || currentDirection.y != 0)) {
        		framesRemaining = 0; // Reset lại bộ đếm để lọt vào lệnh if trên cùng ở frame sau
        } else {
        		framesRemaining--; // Chỉ giảm biến đếm nếu đi thành công hoặc đang đứng im
        }
    }
}