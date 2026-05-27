package Entity.Animal.Herbivore;

import java.awt.Color;
import java.util.List;

import Entity.Entity;
import Entity.Animal.Carnivore.Wolf; // NHỚ IMPORT CLASS WOLF
import Environment.Environment;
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
        this.reproductionRate=0.1;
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

        // --- 4. HỆ THỐNG ƯU TIÊN CHIẾN THUẬT ---
        // Voi không có shouldFlee vì nó không sợ Sói
        if (prioritizeWater) {
            if (!(this.currentStrategy instanceof FindWaterStrategy)) {
                this.setCurrentStrategy(new FindWaterStrategy());
            }
        } 
        else if (prioritizeFood && seeFood) {
            if (!(getCurrentStrategy() instanceof HunterStrategy)) {
                setCurrentStrategy(new HunterStrategy());
            }
        } 
        else {
            if (!(getCurrentStrategy() instanceof PassiveStrategy)) {
                setCurrentStrategy(new PassiveStrategy());
            }
        }
    }
    // --- THÊM HÀM NÀY ĐỂ XỬ LÝ LOGIC DẪM CHẾT SÓI ---
    @Override
    public void update(Environment env) {
        // 1. Chạy các logic sinh tồn, đói, khát, di chuyển mặc định của Animal
        super.update(env);

        // 2. Kiểm tra va chạm vật lý với Sói
        if (this.isAlive()) {
            // Lấy danh sách thực thể xung quanh (quét bằng kích thước của voi là đủ)
            double checkRadius = this.getSize(); 
            List<Entity> nearby = env.getEntitiesInRadius(this.getX(), this.getY(), checkRadius);

            if (nearby != null) {
                for (Entity e : nearby) {
                    // Nếu chạm trúng con sói đang sống
                    if (e instanceof Wolf && e.isAlive()) {
                        
                        // Tính toán khoảng cách chính xác giữa tâm Voi và tâm Sói
                        double dx = this.getX() - e.getX();
                        double dy = this.getY() - e.getY();
                        double distance = Math.sqrt(dx * dx + dy * dy);
                        
                        // Bán kính va chạm = Bán kính Voi + Bán kính Sói
                        double touchDistance = (this.getSize() / 2.0) + (e.getSize() / 2.0);

                        // Nếu khoảng cách thực tế nhỏ hơn hoặc bằng tổng bán kính -> Va chạm!
                        if (distance <= touchDistance) {
                            e.setAlive(false); // Sói bẹp ruột chết ngay lập tức
                        }
                    }
                }
            }
        }
    }
    @Override
    protected void reproduce(Environment env) {
        double babySize = 10.0; // Thỏ con đẻ ra nhỏ hơn thỏ mẹ (mẹ size 15)
        double halfSize = babySize / 2.0;
        
        double babyX = this.getX();
        double babyY = this.getY();
        boolean validPosition = false;

        // Thử tìm chỗ trống xung quanh tối đa 10 lần
        for (int i = 0; i < 10; i++) {
            double offset = 50.0; // Bán kính tìm chỗ đẻ
            double tempX = this.getX() + (Math.random() * offset * 2 - offset);
            double tempY = this.getY() + (Math.random() * offset * 2 - offset);

            // 1. Chặn không cho văng ra mép map
            if (tempX < halfSize) tempX = halfSize;
            if (tempY < halfSize) tempY = halfSize;
            if (tempX > env.getWidth() - halfSize) tempX = env.getWidth() - halfSize;
            if (tempY > env.getHeight() - halfSize) tempY = env.getHeight() - halfSize;

            // ==========================================
            // 2. CHẶN RỚT XUỐNG NƯỚC: Nếu không phải đất liền -> Bỏ qua, tìm lại!
            // ==========================================
            if (!env.isTerrestrialTerrainAt(tempX, tempY)) {
                continue; // Lệnh continue sẽ bỏ qua các bước dưới và vòng lại (i++)
            }

            // 3. Kiểm tra xem vị trí tempX, tempY này có đè lên ai không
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

            // Nếu không chạm ai và là đất liền -> Vị trí tuyệt vời!
            if (!isColliding) {
                babyX = tempX;
                babyY = tempY;
                validPosition = true;
                break; // Tìm được rồi thì thoát vòng lặp
            }
        }

        // CHỈ sinh con ra nếu tìm được chỗ trống
        if (validPosition) {
            Elephant baby = new Elephant(babyX, babyY, env);
            // Có thể thêm baby.setHunger(60) và baby.setThirst(60) để nó tự đi tìm ăn
            
            // Khóa sinh sản mùa đầu tiên của con non
            baby.setHasBredThisSeason(true);
            
            // QUAN TRỌNG: Dùng addPendingEntity để game không bị Crash!
            env.spawnEntity(baby);
        }
    }
}