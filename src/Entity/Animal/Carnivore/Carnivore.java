package Entity.Animal.Carnivore;

import java.util.List;

import Entity.Entity;
import Entity.Animal.Animal;
import Entity.Animal.Herbivore.Elephant;
import Entity.Animal.Herbivore.Herbivore;
import Environment.Environment;
import SurvivalStrategy.FindWaterStrategy;
import SurvivalStrategy.HunterStrategy;
import SurvivalStrategy.PassiveStrategy;
import SurvivalStrategy.ScaredStrategy;

public abstract class Carnivore extends Animal {
    
    // Thêm biến đếm thời gian hoảng loạn
    protected int scaredCooldown = 0;

    public Carnivore(double x, double y, Environment env) {
        super(x, y, env);
        this.vision = 90;
    }

    @Override
    public boolean eat(Entity food) {
        if (this.canEat(food) && food.isAlive() && this.isCloseEnoughToEat(food)) {
            
            // THÊM KIỂM TRA CHỐT CUỐI CÙNG
            if (food instanceof Animal) {
                Animal prey = (Animal) food;
                if (prey.isGrabbed()) {
                    return false; // Bị con khác hớt tay trên rồi, hủy bỏ!
                }
                prey.setGrabbed(true); // Đánh dấu chủ quyền ngay lập tức
            }
            
            this.targetFood = food;
            this.timeEat = 5000 + (int) (Math.random() * 1000);
            this.eatingTimer = this.timeEat;
            return true;
        }
        return false;
    }
    @Override
    public void finishEating() {
        if (targetFood != null && targetFood.isAlive() && this.isCloseEnoughToEat(targetFood)) {
            this.hunger += 50; // Ăn 1 miếng hồi 50 đói
            
            // Khóa max 100 để không bị lố
            if (this.hunger > this.maxHunger) {
                this.hunger = this.maxHunger;
            }
            
            targetFood.setAlive(false);
        }
        this.targetFood = null;
    }

    @Override
    public void updateStrategy(Environment env) {
    	
        // 1. Giảm dần thời gian sợ hãi sau mỗi lần update
        if (this.scaredCooldown > 0) {
            this.scaredCooldown--;
        } else // --- 1. KHÓA NƯỚC KHI ĐÃ UỐNG NO ---
            if (this.thirst >= this.maxThirst) {
                this.thirst = this.maxThirst;
                if (this.currentStrategy instanceof FindWaterStrategy) {
                    this.setDrinking(false);
                    this.setCurrentStrategy(null); // Reset để check lại từ đầu
                }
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
        	this.setDrinking(false);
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
            this.scaredCooldown = 40; 
            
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
            boolean isThirsty = (this.thirst <= 66.6) || (this.currentStrategy instanceof FindWaterStrategy);
            // 3. Chỉ khi nào hoảng hồn xong (scaredCooldown == 0) mới được đi săn tiếp
            if (isThirsty) {
                if (!(this.currentStrategy instanceof FindWaterStrategy)) {
                    this.setCurrentStrategy(new FindWaterStrategy());
                }
            }
            else if (this.hunger<=70 && seePrey) {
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
        if (food instanceof Herbivore && !(food instanceof Elephant)) {
            Herbivore prey = (Herbivore) food;
            // Chỉ ăn nếu con mồi chưa bị con sói khác tóm
            return !prey.isGrabbed(); 
        }
        return false;
    }
}