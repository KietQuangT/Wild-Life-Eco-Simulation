package Entity.Animal.Herbivore;

import java.util.List;

import Entity.Entity;
import Entity.Animal.Animal;
import Entity.Animal.Carnivore.Carnivore;
import Entity.Plant.Grass;
import Environment.Environment;
import SurvivalStrategy.FindWaterStrategy;
import SurvivalStrategy.HunterStrategy;
import SurvivalStrategy.PassiveStrategy;
import SurvivalStrategy.ScaredStrategy;

public abstract class Herbivore extends Animal {

    /**
     * Khi đã sợ: chỉ bình tĩnh lại khi không còn sói trong vòng vision * factor (tránh bật tắt Scared/Passive
     * liên tục khi sói lướt qua biên tầm nhìn).
     */
    private static final double PREDATOR_RELEASE_FACTOR = 1.42;
    
    // --- KHAI BÁO BIẾN COOLDOWN ---
    protected int scaredCooldownTimer = 0;
    protected final int MAX_SCARED_COOLDOWN = 120; // 120 frames (khoảng 2 giây ở 60FPS) tiếp tục hoảng loạn sau khi mất dấu sói

    public Herbivore(double x, double y, Environment env) {
        super(x, y, env);
        this.vision = 50;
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
            if (this.currentStrategy instanceof FindWaterStrategy) {
                this.setDrinking(false);
                this.setCurrentStrategy(null); // Reset để check lại
            }
        }
        
        List<Entity> inStrictVision = env.getEntitiesInRadius(this.getX(), this.getY(), this.getVision());
        List<Entity> inLooseVision = env.getEntitiesInRadius(this.getX(), this.getY(), this.getVision() * PREDATOR_RELEASE_FACTOR);

        boolean predatorInSight = listHasLiveCarnivore(inStrictVision, this);
        boolean predatorStillNearby = listHasLiveCarnivore(inLooseVision, this);

        // --- 2. LOGIC SCARED COOLDOWN MỚI ---
        boolean isActivelyThreatened = predatorInSight || (getCurrentStrategy() instanceof ScaredStrategy && predatorStillNearby);

        if (isActivelyThreatened) {
            // Sói vẫn còn trong tầm nhìn -> Hoảng loạn tột độ, reset timer liên tục
            this.scaredCooldownTimer = MAX_SCARED_COOLDOWN;
        } else if (this.scaredCooldownTimer > 0) {
            // Sói đã đi khuất -> Bắt đầu bình tĩnh lại dần dần
            this.scaredCooldownTimer--;
        }

        // Quyết định chạy trốn dựa trên Timer (Chừng nào timer > 0 thì vẫn cắm đầu chạy)
        boolean shouldFlee = (this.scaredCooldownTimer > 0);

        // --- 3. QUÉT TẦM NHÌN THỨC ĂN (Tối ưu: Chỉ quét khi không còn hoảng sợ) ---
        boolean seeFood = false;
        if (inStrictVision != null && !shouldFlee) {
            for (Entity e : inStrictVision) {
                if (e != this && this.canEat(e) && e.isAlive()) {
                    seeFood = true;
                    break;
                }
            }
        }
        
        boolean isThirsty = (this.thirst <= 66.6) || (getCurrentStrategy() instanceof FindWaterStrategy);
        
        // --- 4. HỆ THỐNG ƯU TIÊN CHIẾN THUẬT ---
        // Ưu tiên 1: Chạy trốn (Bảo toàn mạng sống quan trọng nhất)
        if (shouldFlee) {
            this.setDrinking(false);
            if (!(getCurrentStrategy() instanceof ScaredStrategy)) {
                setCurrentStrategy(new ScaredStrategy());
            }
        } 
        // Ưu tiên 2: Tìm nước (Nếu khát và an toàn)
        else if (isThirsty) {
            if (!(getCurrentStrategy() instanceof FindWaterStrategy)) {
                setCurrentStrategy(new FindWaterStrategy());
            }
        } 
        // Ưu tiên 3: Tìm thức ăn (Nếu thấy cỏ)
        else if (seeFood && this.hunger<=60) {
            if (!(getCurrentStrategy() instanceof HunterStrategy)) {
                setCurrentStrategy(new HunterStrategy());
            }
        } 
        // Ưu tiên 4: Đi lang thang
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
            this.hunger += 50; // Ăn 1 miếng hồi 50 đói
            
            // Khóa max 100 để không bị lố
            if (this.hunger > this.maxHunger) {
                this.hunger = this.maxHunger;
            }
            
            targetFood.setAlive(false);
        }
        this.targetFood = null;
    }
}