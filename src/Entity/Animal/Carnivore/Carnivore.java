package Entity.Animal.Carnivore;

import java.util.List;

import Entity.Entity;
import Entity.Animal.Animal;
import Entity.Animal.Herbivore.Elephant;
import Entity.Animal.Herbivore.Herbivore;
import Environment.Environment;
import SurvivalStrategy.HunterStrategy;
import SurvivalStrategy.PassiveStrategy;
import SurvivalStrategy.ScaredStrategy;

public abstract class Carnivore extends Animal {
    
    // Thêm biến đếm thời gian hoảng loạn
    protected int scaredCooldown = 0;

    public Carnivore(double x, double y, Environment env) {
        super(x, y, env);
        this.vision = 70;
    }

    @Override
    public boolean eat(Entity food) {
        if (this.canEat(food) && food.isAlive() && this.isCloseEnoughToEat(food)) {
            this.targetFood = food;
            this.timeEat = 5000 + (int) (Math.random() * 1000);
            this.eatingTimer = this.timeEat;

            if (food instanceof Animal) {
                ((Animal) food).setGrabbed(true);
            }
            return true;
        }
        return false;
    }

    @Override
    public void finishEating() {
        if (targetFood != null && targetFood.isAlive() && this.isCloseEnoughToEat(targetFood)) {
            this.hunger += 50;
            targetFood.setAlive(false);
        }
        this.targetFood = null;
    }

    @Override
    public void updateStrategy(Environment env) {
        // 1. Giảm dần thời gian sợ hãi sau mỗi lần update
        if (this.scaredCooldown > 0) {
            this.scaredCooldown--;
        }

        List<Entity> inVision = env.getEntitiesInRadius(this.getX(), this.getY(), this.getVision());
        boolean seePrey = false;
        boolean seeFather = false; 

        if (inVision != null && !inVision.isEmpty()) {
            for (Entity e : inVision) {
                if (e != this && e instanceof Herbivore && e.isAlive()) {
                    if (e instanceof Elephant) {
                        seeFather = true;
                        break; // Thấy voi là ưu tiên bỏ chạy, ngừng quét các con khác
                    } else {
                        seePrey = true;
                    }
                }
            }
        }

        // 2. Xử lý logic ưu tiên
        if (seeFather) {
            // Nhả mồi ngay lập tức để chạy cho nhanh
            if (this.targetFood != null || this.eatingTimer > 0) {
                if (this.targetFood instanceof Animal) {
                    ((Animal) this.targetFood).setGrabbed(false);
                }
                this.targetFood = null;
                this.eatingTimer = 0;
            }

            // Kích hoạt lại thời gian sợ hãi (tạo "quán tính" chạy trốn)
            // Bạn có thể tinh chỉnh con số 60 này tùy theo tốc độ update của game
            this.scaredCooldown = 60; 
            
            if (!(this.currentStrategy instanceof ScaredStrategy)) {
                this.setCurrentStrategy(new ScaredStrategy());
            }
        } else {
            // QUAN TRỌNG: Không thấy voi, nhưng VẪN ĐANG TRONG THỜI GIAN SỢ HÃI
            if (this.scaredCooldown > 0) {
                if (!(this.currentStrategy instanceof ScaredStrategy)) {
                    this.setCurrentStrategy(new ScaredStrategy());
                }
                return; // Lệnh return này sẽ chặn đứng việc chuyển sang đi săn thỏ
            }

            // 3. Chỉ khi nào hoảng hồn xong (scaredCooldown == 0) mới được đi săn tiếp
            if (seePrey) {
                if (!(this.currentStrategy instanceof HunterStrategy)) {
                    this.setCurrentStrategy(new HunterStrategy());
                }
            } else {
                if (!(this.currentStrategy instanceof PassiveStrategy)) {
                    this.setCurrentStrategy(new PassiveStrategy());
                }
            }
        }
    }

    @Override
    public boolean canEat(Entity food) {
        return food instanceof Herbivore && !(food instanceof Elephant);
    }
}