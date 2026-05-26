package Entity.Animal.Herbivore;
import java.awt.Color;
import java.util.List;

import Entity.Entity;
import Environment.Environment;
import SurvivalStrategy.PassiveStrategy;
public class Rabbit extends Herbivore {
	public Rabbit(double x,double y,Environment env) {
		// TODO Auto-generated constructor stub
		super(x,y,env);	
		this.buffForest=1.5;
		this.buffLake=0.25;
		this.speed=2;
		this.thirst=100;
		this.hunger=100;
		this.size=15;
		this.color=Color.WHITE;
		this.reproductionRate = 0.75;
		this.setCurrentStrategy(new PassiveStrategy());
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
            Rabbit baby = new Rabbit(babyX, babyY, env);
            // baby.setSize((int) babySize); // Bật lên nếu class của bạn có hàm setSize
        
            
            // QUAN TRỌNG: Dùng Pending để không văng game!
            baby.setHasBredThisSeason(true);
            env.spawnEntity(baby);
        }
    }
	
}
