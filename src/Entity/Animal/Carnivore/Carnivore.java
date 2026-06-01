package Entity.Animal.Carnivore;
import Event.EventManager;
import Event.EventType;
import java.util.List;

import Entity.Entity;
import Entity.Animal.Animal;
import Entity.Animal.Herbivore.Elephant;
import Entity.Animal.Herbivore.Herbivore;
import Environment.Environment;
import SurvivalStrategy.FindWaterStrategy;
import SurvivalStrategy.FindFoodStrategy; // <-- THÊM IMPORT NÀY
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

        // --- 3. Xử lý ưu tiên chạy trốn (Tuyệt đối quan trọng) ---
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
                return; // KHÓA AI: Chặn không cho chuyển sang săn thỏ
            }
            
            // ==========================================
            // 4. KHỐI AI THÔNG MINH CHO SÓI
            // ==========================================
            boolean emergencyHunger = this.hunger <= 20;
            boolean emergencyThirst = this.thirst <= 20;
            boolean prioritizeWater = false;
            boolean prioritizeFood = false;

            if (emergencyHunger || emergencyThirst) {
                if (this.thirst < this.hunger) {
                    prioritizeWater = true;
                } else {
                    prioritizeFood = true;
                }
            } else {
                prioritizeWater = (this.thirst <= 66.6) || (this.currentStrategy instanceof FindWaterStrategy);
                prioritizeFood = (this.hunger <= 70);
            }

            // SỬA Ở ĐÂY: Triển khai 2 giai đoạn tìm mồi
            if (prioritizeWater) {
                if (!(this.currentStrategy instanceof FindWaterStrategy)) {
                    this.setCurrentStrategy(new FindWaterStrategy());
                }
            }
            else if (prioritizeFood) {
                if (seePrey) {
                    // Thấy mồi -> Rượt cắn
                    if (!(this.currentStrategy instanceof HunterStrategy)) {
                        this.setCurrentStrategy(new HunterStrategy());
                    }
                } else {
                    // Mù mờ -> Chạy dò map lùng sục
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
            SoundManager.playClickSound("Wolf.wav");
            // Chỉ ăn nếu con mồi chưa bị con sói khác tóm
            return !prey.isGrabbed(); 
        }
        return false;
    }
}