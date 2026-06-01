package Entity.Animal.Carnivore;
import java.awt.Color;
import java.util.List;

import Entity.Entity;
import Environment.Environment;
import SurvivalStrategy.PassiveStrategy;
import Event.EventManager;
import Event.EventType;
import UIandRenderer.Sounds.SoundManager;


public class Wolf extends Carnivore{

	public Wolf(double x,double y,Environment env) {
		// TODO Auto-generated constructor stub
		super(x,y,env);
		this.buffForest=0.75;
		this.speed=2.3;
		this.thirst=100;
		this.hunger=100;
		this.size=22;
		this.reproductionRate=0.2;
		this.color=Color.RED;
		this.vision=150;
		this.setCurrentStrategy(new PassiveStrategy());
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
            Wolf baby = new Wolf(babyX, babyY, env);
            // Có thể thêm baby.setHunger(60) và baby.setThirst(60) để nó tự đi tìm ăn
            
            // Khóa sinh sản mùa đầu tiên của con non
            baby.setHasBredThisSeason(true);
            
            // QUAN TRỌNG: Dùng addPendingEntity để game không bị Crash!
            env.spawnEntity(baby);
            // sói đẻ con
            onBirth(baby);
            SoundManager.playClickSound("Wolf.wav");
        }
    }
}
