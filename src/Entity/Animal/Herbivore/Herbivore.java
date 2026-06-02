package Entity.Animal.Herbivore;

import java.util.List;

import Entity.Entity;
import Entity.Animal.Animal;
import Entity.Animal.Carnivore.Carnivore;
import Entity.Plant.Grass;
import Environment.Environment;
import Event.EventManager;
import Event.EventType;
import SurvivalStrategy.AggressiveStrategy;
import SurvivalStrategy.FindFoodStrategy; // <-- THÊM IMPORT NÀY
import SurvivalStrategy.FindWaterStrategy;
import SurvivalStrategy.HunterStrategy;
import SurvivalStrategy.PassiveStrategy;
import SurvivalStrategy.ScaredStrategy;

public abstract class Herbivore extends Animal {

    /**
     * Khi đã sợ: chỉ bình tĩnh lại khi không còn sói trong vòng vision * factor
     */
    private static final double PREDATOR_RELEASE_FACTOR = 1.42;
    
    // --- KHAI BÁO BIẾN COOLDOWN ---
    protected int scaredCooldownTimer = 0;
    protected final int MAX_SCARED_COOLDOWN = 120; // 120 frames tiếp tục hoảng loạn sau khi mất dấu sói

    public Herbivore(double x, double y, Environment env) {
        super(x, y, env);
    }

    private static boolean listHasLiveCarnivore(List<Entity> list, Entity self) {
        if (list == null || list.isEmpty()) {
            return false;
        }
        for (Entity e : list) {
            if (e != self && e instanceof Carnivore && e.isAlive()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public double getPredatorAwarenessRadius() {
        if (getCurrentStrategy() instanceof ScaredStrategy) {
            return vision * PREDATOR_RELEASE_FACTOR;
        }
        return vision;
    }

    @Override
    public void updateStrategy(Environment env) {
        // --- 1. KHÓA NƯỚC KHI ĐÃ UỐNG NO ---
        if (this.thirst >= this.maxThirst) {
            this.thirst = this.maxThirst;
            onDrink();
            if (this.currentStrategy instanceof FindWaterStrategy) {
                this.setDrinking(false);
                this.setCurrentStrategy(null); 
            }
        }
        
        List<Entity> inStrictVision = env.getEntitiesInRadius(this.getX(), this.getY(), this.getVision());
        List<Entity> inLooseVision = env.getEntitiesInRadius(this.getX(), this.getY(), this.getVision() * PREDATOR_RELEASE_FACTOR);

        boolean predatorInSight = listHasLiveCarnivore(inStrictVision, this);
        boolean predatorStillNearby = listHasLiveCarnivore(inLooseVision, this);

        // --- 2. LOGIC SCARED COOLDOWN MỚI ---
        boolean isActivelyThreatened = predatorInSight || (getCurrentStrategy() instanceof ScaredStrategy && predatorStillNearby);

        if (isActivelyThreatened) {
            this.scaredCooldownTimer = MAX_SCARED_COOLDOWN;
        } else if (this.scaredCooldownTimer > 0) {
            this.scaredCooldownTimer--;
        }

        boolean shouldFlee = (this.scaredCooldownTimer > 0);

        // --- 3. QUÉT TẦM NHÌN THỨC ĂN ---
        boolean seeFood = false;
        if (inStrictVision != null && !shouldFlee) {
            for (Entity e : inStrictVision) {
                if (e != this && this.canEat(e) && e.isAlive()) {
                    seeFood = true;
                    break;
                }
            }
        }
        
     // ==========================================
        // 4. TRẠNG THÁI NGUY KỊCH (TUNNEL VISION)
        // ==========================================
        if (this.hunger <= 20 || this.thirst <= 20) {
            this.setDrinking(false); // Bỏ uống nước thong thả
            this.scaredCooldownTimer = 0; // Xóa luôn dư âm hoảng loạn cũ
            
            if (!(getCurrentStrategy() instanceof AggressiveStrategy)) {
                setCurrentStrategy(new AggressiveStrategy());
            }
            return; // CHỐT CHẶN: Dừng luôn tại đây, giao toàn quyền cho AggressiveStrategy lo di chuyển!
        }

        // ==========================================
        // 5. KHỐI AI THÔNG MINH BÌNH THƯỜNG (Chỉ số > 15)
        // ==========================================
        boolean prioritizeWater = (this.thirst <= 66.6) || (this.currentStrategy instanceof FindWaterStrategy);
        boolean prioritizeFood = (this.hunger <= 60);

        // --- HỆ THỐNG ƯU TIÊN CHIẾN THUẬT ---
        if (shouldFlee) {
            this.setDrinking(false);
            if (!(getCurrentStrategy() instanceof ScaredStrategy)) {
                setCurrentStrategy(new ScaredStrategy());
            }
        } 
        else if (prioritizeWater) {
            if (!(getCurrentStrategy() instanceof FindWaterStrategy)) {
                setCurrentStrategy(new FindWaterStrategy());
            }
        } 
        else if (prioritizeFood) {
            if (seeFood) {
                // Thấy cỏ -> Lao tới ăn
                if (!(getCurrentStrategy() instanceof HunterStrategy)) {
                    setCurrentStrategy(new HunterStrategy());
                }
            } else {
                // Đói mà chưa thấy cỏ -> Chạy dò đường
                if (!(getCurrentStrategy() instanceof FindFoodStrategy)) {
                    setCurrentStrategy(new FindFoodStrategy());
                }
            }
        } 
        else {
            if (!(getCurrentStrategy() instanceof PassiveStrategy)) {
                setCurrentStrategy(new PassiveStrategy());
            }
        }
    }

    @Override
    public boolean eat(Entity food) {
        if (this.canEat(food) && food.isAlive() && this.isCloseEnoughToEat(food)) {
            this.targetFood = food;
            this.timeEat = 500;
            this.eatingTimer = this.timeEat;
            return true;
        }
        return false;
    }

    @Override
    public boolean canEat(Entity food) {
        return food instanceof Grass;
    }

    @Override
    public void finishEating() {
        if (targetFood != null && targetFood.isAlive() && this.isCloseEnoughToEat(targetFood)) {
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
}	