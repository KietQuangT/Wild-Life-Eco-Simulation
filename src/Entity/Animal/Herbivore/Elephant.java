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
        this.speed = 1.8;   
        this.vision = 85;   
        this.hunger = 100;
        this.thirst = 100;
        this.size = 40;    
        this.color = new Color(105, 105, 105); // Xám đậm
        this.buffForest = 0.8;  
        this.buffLake   = 0.3;
        this.setCurrentStrategy(new PassiveStrategy());
    }

    @Override
    public void updateStrategy(Environment env) {
        if (this.thirst >= this.maxThirst) {
            this.thirst = this.maxThirst;
            if (this.currentStrategy instanceof FindWaterStrategy) {
                this.setDrinking(false);
                this.setCurrentStrategy(null); 
            }
        }
        List<Entity> inVision =
                env.getEntitiesInRadius(this.getX(), this.getY(), this.getVision());
 
        boolean seeFood = false;
        if (inVision != null) {
            for (Entity e : inVision) {
                if (e != this && canEat(e) && e.isAlive()) {
                    seeFood = true;
                    break;
                }
            }
        }
        boolean isThirsty = (this.thirst <= 66.6) || (getCurrentStrategy() instanceof FindWaterStrategy);
        if (isThirsty) {
            if (!(this.currentStrategy instanceof FindWaterStrategy)) {
                this.setCurrentStrategy(new FindWaterStrategy());
            }
        }
        else if (seeFood && this.hunger<=60) {
            if (!(getCurrentStrategy() instanceof HunterStrategy)) {
                setCurrentStrategy(new HunterStrategy());
            }
        } else {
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
        double babySize = 20.0; // Voi con đẻ ra nhỏ bằng nửa (Tùy chỉnh)
        double halfSize = babySize / 2.0;
        
        double babyX = this.getX();
        double babyY = this.getY();
        boolean validPosition = false;

        // Thử tìm chỗ trống xung quanh tối đa 10 lần
        for (int i = 0; i < 10; i++) {
            double offset = 50.0; // Bán kính tìm chỗ đẻ xa hơn một chút
            double tempX = this.getX() + (Math.random() * offset * 2 - offset);
            double tempY = this.getY() + (Math.random() * offset * 2 - offset);

            // Chặn không cho văng ra mép map
            if (tempX < halfSize) tempX = halfSize;
            if (tempY < halfSize) tempY = halfSize;
            if (tempX > env.getWidth() - halfSize) tempX = env.getWidth() - halfSize;
            if (tempY > env.getHeight() - halfSize) tempY = env.getHeight() - halfSize;

            // Kiểm tra xem vị trí tempX, tempY này có đè lên ai không
            boolean isColliding = false;
            List<Entity> nearby = env.getEntitiesInRadius(tempX, tempY, babySize * 2);
            if (nearby != null) {
                for (Entity e : nearby) {
                    if (e != this && e.isAlive()) {
                        double dist = Math.sqrt(Math.pow(tempX - e.getX(), 2) + Math.pow(tempY - e.getY(), 2));
                        // Bán kính an toàn = nửa size voi con + nửa size vật cản + 2 pixel khoảng cách
                        if (dist < (halfSize + e.getSize() / 2.0 + 2)) {
                            isColliding = true;
                            break; 
                        }
                    }
                }
            }

            // Nếu không chạm ai -> Vị trí hợp lệ!
            if (!isColliding) {
                babyX = tempX;
                babyY = tempY;
                validPosition = true;
                break; // Thoát vòng lặp ngay lập tức
            }
        }

        // CHỈ sinh con ra nếu tìm được chỗ trống
        if (validPosition) {
            Elephant baby = new Elephant(babyX, babyY, env);
            // baby.setSize((int) babySize); // Bật lên nếu class của bạn có hàm setSize
            
            // QUAN TRỌNG: Dùng Pending để không văng game!
            baby.setHasBredThisSeason(true);
            env.spawnEntity(baby);
        }
    }
}