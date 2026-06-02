package Entity.Animal.Carnivore;
import java.util.List;

import Entity.Entity;
import Entity.Animal.Animal;
import Entity.Animal.Herbivore.Elephant;
import Entity.Animal.Herbivore.Herbivore;
import Environment.Environment;
import Event.EventManager;
import Event.EventType;
import SurvivalStrategy.AggressiveStrategy;
import SurvivalStrategy.FindFoodStrategy; // <-- THÊM IMPORT NÀY
import SurvivalStrategy.FindWaterStrategy;
import SurvivalStrategy.HunterStrategy;
import SurvivalStrategy.PassiveStrategy;
import SurvivalStrategy.ScaredStrategy;
import UIandRenderer.Sounds.SoundManager;


public abstract class Carnivore extends Animal {
    
    // Thêm biến đếm thời gian hoảng loạn
    protected int scaredCooldown = 0;

    public Carnivore(double x, double y, Environment env) {
        super(x, y, env);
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
// thêm code thông báo sự kiện ăn 
    @Override
    public void finishEating() {

        if (targetFood != null &&
            targetFood.isAlive() &&
            this.isCloseEnoughToEat(targetFood)) {

            this.hunger += 50;
            if (this.hunger > this.maxHunger) {
                this.hunger = this.maxHunger;
            }
            EventManager.addEvent(
                EventType.EAT,
                this.getClass().getSimpleName()
                + " ate "
                + targetFood.getClass().getSimpleName()
                + " at ("
                + (int)this.getX() + ", "
                + (int)this.getY() + ")"
            );

            targetFood.setAlive(false);
        }

        this.targetFood = null;
    }

    @Override
    public void updateStrategy(Environment env) {
        
        // --- 1. Giảm dần thời gian sợ hãi hoặc Reset nước khi no ---
        if (this.scaredCooldown > 0) {
            this.scaredCooldown--;
        } else if (this.thirst >= this.maxThirst) {
            this.thirst = this.maxThirst;
            onDrink();
            if (this.currentStrategy instanceof FindWaterStrategy) {
                this.setDrinking(false);
                this.setCurrentStrategy(null); 
            }
        }
        
        // --- 2. Quét tầm nhìn ---
        List<Entity> inVision = env.getEntitiesInRadius(this.getX(), this.getY(), this.getVision());
        boolean seePrey = false;
        boolean seeFather = false; 

        if (inVision != null && !inVision.isEmpty()) {
            for (Entity e : inVision) {
                if (e != this && e instanceof Herbivore && e.isAlive()) {
                    if (e instanceof Elephant) {
                        seeFather = true;
                        break; // Thấy voi là bỏ quét các con khác
                    } else {
                        seePrey = true;
                    }
                }
            }
        }

     // ==========================================
        // 3. TRẠNG THÁI NGUY KỊCH (TUNNEL VISION)
        // ==========================================
        if (this.hunger <= 20 || this.thirst < 20) {
            this.setDrinking(false);
            this.scaredCooldown = 0; 
            
            if (!(this.currentStrategy instanceof AggressiveStrategy)) {
                this.setCurrentStrategy(new AggressiveStrategy());
            }
            return; // Khóa AI sợ Voi thông thường, ưu tiên sống còn!
        }

        // --- 4. Xử lý ưu tiên chạy trốn bình thường (Khi an toàn > 15) ---
        if (seeFather) {
            this.setDrinking(false);
            if (this.targetFood != null || this.eatingTimer > 0) {
                if (this.targetFood instanceof Animal) {
                    ((Animal) this.targetFood).setGrabbed(false);
                }
                this.targetFood = null;
                this.eatingTimer = 0;
            }
            this.scaredCooldown = 40; 
            
            if (!(this.currentStrategy instanceof ScaredStrategy)) {
                this.setCurrentStrategy(new ScaredStrategy());
            }
        } else {
            // Vẫn đang trong trạng thái hoảng loạn dư âm
            if (this.scaredCooldown > 0) {
                if (!(this.currentStrategy instanceof ScaredStrategy)) {
                    this.setCurrentStrategy(new ScaredStrategy());
                }
                return; 
            }
            
            // ==========================================
            // 5. KHỐI AI TÌM MỒI/NƯỚC (BÌNH THƯỜNG)
            // ==========================================
            boolean prioritizeWater = (this.thirst <= 66.6) || (this.currentStrategy instanceof FindWaterStrategy);
            boolean prioritizeFood = (this.hunger <= 70);

            if (prioritizeWater) {
                if (!(this.currentStrategy instanceof FindWaterStrategy)) {
                    this.setCurrentStrategy(new FindWaterStrategy());
                }
            }
            else if (prioritizeFood) {
                if (seePrey) {
                    if (!(this.currentStrategy instanceof HunterStrategy)) {
                        this.setCurrentStrategy(new HunterStrategy());
                    }
                } else {
                    if (!(this.currentStrategy instanceof FindFoodStrategy)) {
                        this.setCurrentStrategy(new FindFoodStrategy());
                    }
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