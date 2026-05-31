package Entity.Animal.Herbivore;

import java.awt.Color;
import java.util.List;

import Entity.Entity;
import Entity.Animal.Carnivore.Wolf;
import Entity.Plant.Apple;
import Environment.Environment;
import Event.EventManager;
import Event.EventType;
import SurvivalStrategy.FindFoodStrategy; // <-- THÊM IMPORT NÀY
import SurvivalStrategy.FindWaterStrategy;
import SurvivalStrategy.HunterStrategy;
import SurvivalStrategy.PassiveStrategy;

public class Elephant extends Herbivore {
    public Elephant(double x, double y, Environment env) {
        super(x, y, env);
        this.speed = 1.2;
        this.vision = 100;   
        this.hunger = 100;
        this.thirst = 100;
        this.size = 45;
        this.reproductionRate=0.12;
        this.color = new Color(105, 105, 105); // Xám đậm
        this.buffForest = 0.9;  
        this.setCurrentStrategy(new PassiveStrategy());
    }

    @Override
    public void updateStrategy(Environment env) {
        // --- 1. KHÓA NƯỚC KHI ĐÃ UỐNG NO ---
        if (this.thirst >= this.maxThirst) {
            this.thirst = this.maxThirst;
            if (this.currentStrategy instanceof FindWaterStrategy) {
                this.setDrinking(false);
                this.setCurrentStrategy(null); 
            }
        }
        
        // --- 2. QUÉT THỨC ĂN ---
        List<Entity> inVision = env.getEntitiesInRadius(this.getX(), this.getY(), this.getVision());
        boolean seeFood = false;
        if (inVision != null) {
            for (Entity e : inVision) {
                if (e != this && canEat(e) && e.isAlive()) {
                    seeFood = true;
                    break;
                }
            }
        }
        
        // ==========================================
        // 3. KHỐI AI THÔNG MINH: QUYẾT ĐỊNH SINH TỒN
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
            prioritizeFood = (this.hunger <= 60);
        }

        // --- 4. SỬA Ở ĐÂY: HỆ THỐNG ƯU TIÊN CHIẾN THUẬT ---
        // Voi không có shouldFlee vì nó không sợ Sói
        if (prioritizeWater) {
            if (!(this.currentStrategy instanceof FindWaterStrategy)) {
                this.setCurrentStrategy(new FindWaterStrategy());
            }
        } 
        else if (prioritizeFood) {
            if (seeFood) {
                // Thấy cỏ -> Bật Hunter ăn cỏ
                if (!(getCurrentStrategy() instanceof HunterStrategy)) {
                    setCurrentStrategy(new HunterStrategy());
                }
            } else {
                // Mù mờ -> Chạy tìm cỏ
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
    
    // --- THÊM HÀM NÀY ĐỂ XỬ LÝ LOGIC DẪM CHẾT SÓI ---
 // --- THÊM HÀM NÀY ĐỂ XỬ LÝ LOGIC VOI HÚC VĂNG VÀ DẪM CHẾT SÓI ---
    @Override
    public void update(Environment env) {
        // 1. Chạy các logic sinh tồn, AI, và xô đẩy vật lý mặc định của Animal
        super.update(env);

        // 2. Kỹ năng đặc biệt của Voi: HÚC VĂNG
        if (this.isAlive()) {
            double checkRadius = this.getSize(); 
            List<Entity> nearby = env.getEntitiesInRadius(this.getX(), this.getY(), checkRadius);

            if (nearby != null) {
                for (Entity e : nearby) {
                    // Nếu kẻ va chạm là một con Sói đang sống
                    if (e instanceof Wolf && e.isAlive()) {
                        
                        // Tính hướng văng: Vector từ tâm Voi chĩa thẳng sang tâm Sói
                        double dx = e.getX() - this.getX(); 
                        double dy = e.getY() - this.getY();
                        double distance = Math.sqrt(dx * dx + dy * dy);
                        
                        double touchDistance = (this.getSize() / 2.0) + (e.getSize() / 2.0);

                        // Va chạm xảy ra!
                        if (distance <= touchDistance) {
                            
                            // Tránh lỗi chia cho 0 nếu 2 con xui xẻo sinh ra trùng tâm 100%
                            if (distance == 0) distance = 0.1;

                            // TÍNH TOÁN LỰC HẤT VĂNG (Văng xa 40 pixel)
                            double knockbackForce = 40.0;
                            double pushX = (dx / distance) * knockbackForce;
                            double pushY = (dy / distance) * knockbackForce;

                            // Ép Sói văng ra bằng hàm move() (tự động trượt dọc theo gốc cây/bờ hồ nếu bị kẹt)
                            ((Wolf) e).move(pushX, pushY);

                            // Sau khi văng ra, Sói bẹp ruột chết luôn!
                            // (Mẹo: Nếu sau này bạn có làm thanh máu HP, thay lệnh setAlive thành trừ máu nhé)
                            e.setAlive(false); 
                            EventManager.addEvent(
                                    EventType.DEATH, 
                                    "Elephant violently crushed a Wolf at (" + (int)e.getX() + ", " + (int)e.getY() + ")"
                            );
                        }
                    }
                }
            }
        }
    }
    

    @Override
    protected void reproduce(Environment env) {
        double babySize = 10.0; 
        double halfSize = babySize / 2.0;
        
        double babyX = this.getX();
        double babyY = this.getY();
        boolean validPosition = false;

        for (int i = 0; i < 10; i++) {
            double offset = 50.0; 
            double tempX = this.getX() + (Math.random() * offset * 2 - offset);
            double tempY = this.getY() + (Math.random() * offset * 2 - offset);

            if (tempX < halfSize) tempX = halfSize;
            if (tempY < halfSize) tempY = halfSize;
            if (tempX > env.getWidth() - halfSize) tempX = env.getWidth() - halfSize;
            if (tempY > env.getHeight() - halfSize) tempY = env.getHeight() - halfSize;

            if (!env.isTerrestrialTerrainAt(tempX, tempY)) {
                continue; 
            }

            boolean isColliding = false;
            List<Entity> nearby = env.getEntitiesInRadius(tempX, tempY, babySize * 2);
            if (nearby != null) {
                for (Entity e : nearby) {
                    if (e != this && e.isAlive()) {
                        double dist = Math.sqrt(Math.pow(tempX - e.getX(), 2) + Math.pow(tempY - e.getY(), 2));
                        if (dist < (halfSize + e.getSize() / 2.0 + 2)) {
                            isColliding = true;
                            break; 
                        }
                    }
                }
            }

            if (!isColliding) {
                babyX = tempX;
                babyY = tempY;
                validPosition = true;
                break; 
            }
        }

        if (validPosition) {
            Elephant baby = new Elephant(babyX, babyY, env);
            baby.setHasBredThisSeason(true);
            env.spawnEntity(baby);
            onBirth(baby);
        }
    }
    @Override
    public boolean canEat(Entity food) {
        // Voi sành ăn: Chỉ thèm ăn Táo, chê Cỏ!
        return food instanceof Apple;
    }

    @Override
    public void finishEating() {
        if (targetFood != null && targetFood.isAlive() && this.isCloseEnoughToEat(targetFood)) {
            
            this.hunger += 40; // Ăn 1 quả táo hồi 40 đói
            if (this.hunger > this.maxHunger) {
                this.hunger = this.maxHunger;
            }

            // Ăn xong thì quả táo biến mất (chết) ngay lập tức
            targetFood.setAlive(false);
        }
        
        // Nhai xong thì xóa mục tiêu
        this.targetFood = null;
    }
 // --- 1. CHO VOI VÒI DÀI ĐỂ VỚI LẤY TÁO MÀ KHÔNG CẦN ÉP SÁT CÂY ---
    @Override
    public boolean isCloseEnoughToEat(Entity food) {
        double dist = Math.hypot(this.getX() - food.getX(), this.getY() - food.getY());
        // Bán kính voi + Bán kính thức ăn + 25 pixel (Chiều dài cái vòi)
        // Voi có thể thò vòi hái táo từ xa mà không sợ bị gốc cây đẩy ra!
        return dist <= (this.getSize() / 2.0 + food.getSize() / 2.0 + 10.0);
    }
    @Override
    public void setDrinking(boolean drinking) {
        // Chỉ báo log vào khoảnh khắc nó BẮT ĐẦU cúi xuống uống nước (từ false sang true)
        if (!this.isDrinking && drinking) {
            this.onDrink(); // Gọi hàm báo log ở class cha Animal
        }
        super.setDrinking(drinking); // Cập nhật biến trạng thái
    }
}