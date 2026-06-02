package wildlife.strategy;

import java.util.List;

import wildlife.entity.Entity;
import wildlife.entity.animal.Animal;
import wildlife.entity.animal.carnivore.Carnivore;
import wildlife.entity.animal.herbivore.Elephant;
import wildlife.entity.animal.herbivore.Herbivore;
import wildlife.environment.Environment;
import wildlife.util.Vector2D;

public class AggressiveStrategy implements SurvivalStrategy {

    @Override
    public void executeAction(Animal animal, Environment env) {
        // 1. HIỆU ỨNG TUNNEL VISION: Thu hẹp tầm nhìn còn 30%
        double desperateVision = animal.getVision() * 0.3;
        Entity threat = findNearestPredator(animal, env, desperateVision);

        // 2. QUYẾT ĐỊNH HÀNH ĐỘNG
        if (threat != null) {
            // Có kẻ thù ngay sát bên -> Ưu tiên giữ mạng trước
            fleeFrom(animal, threat);
        } else {
            // So sánh chính xác xem khát hay đói đang tụt thấp hơn
            if (animal.getExactThirst() < animal.getExactHunger()) {
                seekWater(animal, env); // Ưu tiên tìm nước
            } else {
                seekFood(animal, env);  // Ưu tiên tìm mồi/cỏ
            }
        }
    }

    private Entity findNearestPredator(Animal animal, Environment env, double radius) {
        List<Entity> nearby = env.getEntitiesInRadius(animal.getX(), animal.getY(), radius);
        for (Entity e : nearby) {
            if (e.isAlive()) {
                // Nếu mình là động vật ăn cỏ -> Kẻ thù là động vật ăn thịt
                if (animal instanceof Herbivore && e instanceof Carnivore) {
                    return e;
                }
                // Nếu mình là thú ăn thịt -> Kẻ thù là Voi (hoặc các loài khổng lồ)
                if (animal instanceof Carnivore && e instanceof Elephant) {
                    return e;
                }
            }
        }
        return null;
    }

    private void fleeFrom(Animal animal, Entity threat) {
        Vector2D fleeDir = new Vector2D(animal.getX() - threat.getX(), animal.getY() - threat.getY());
        if (fleeDir.length() > 0) {
            fleeDir = fleeDir.normalize();
            double sprintSpeed = animal.getSpeed() * 1.5; // Chạy nhanh 1.5 lần
            
            Vector2D avoidVec = animal.getObstacleAvoidanceVector(animal.getSize() * 1.5);
            Vector2D moveVec = fleeDir.add(avoidVec).normalize();

            animal.move(moveVec.x * sprintSpeed, moveVec.y * sprintSpeed);
        }
    }

    private void seekWater(Animal animal, Environment env) {
        Vector2D waterDir = animal.getWaterScentDirection(env);
        if (waterDir != null) {
            double speed = animal.getSpeed() * 1.2; // Lao đi uống nước
            animal.move(waterDir.x * speed, waterDir.y * speed);
        }
    }

    private void seekFood(Animal animal, Environment env) {
        List<Entity> nearby = env.getEntitiesInRadius(animal.getX(), animal.getY(), animal.getVision());
        Entity targetFood = null;
        double minDistance = Double.MAX_VALUE;

        // Quét tìm thức ăn gần nhất mà loài này có thể ăn (dựa trên hàm canEat)
        for (Entity e : nearby) {
            if (animal.canEat(e) && e.isAlive()) {
                double dist = Math.sqrt(Math.pow(animal.getX() - e.getX(), 2) + Math.pow(animal.getY() - e.getY(), 2));
                if (dist < minDistance) {
                    minDistance = dist;
                    targetFood = e;
                }
            }
        }

        if (targetFood != null) {
            if (animal.isCloseEnoughToEat(targetFood)) {
                animal.eat(targetFood); // Ăn ngay khi tới gần
            } else {
                // Di chuyển về phía thức ăn
                Vector2D foodDir = new Vector2D(targetFood.getX() - animal.getX(), targetFood.getY() - animal.getY());
                if (foodDir.length() > 0) {
                    foodDir = foodDir.normalize();
                    double speed = animal.getSpeed() * 1.2;
                    Vector2D avoidVec = animal.getObstacleAvoidanceVector(animal.getSize());
                    Vector2D moveVec = foodDir.add(avoidVec).normalize();
                    animal.move(moveVec.x * speed, moveVec.y * speed);
                }
            }
        }
    }
}