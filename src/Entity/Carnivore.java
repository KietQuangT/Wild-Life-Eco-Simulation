package Entity;

import java.util.List;

import Environment.Environment;
import SurvivalStrategy.HunterStrategy;
import SurvivalStrategy.PassiveStrategy;
import java.util.random.*;
public abstract class Carnivore extends Animal{

	public Carnivore(double x,double y,Environment env){
		// TODO Auto-generated constructor stub
		super(x,y,env);
		this.vision=120;
	}
	@Override
	public boolean eat(Entity food) {
		// Sói chỉ ăn Thỏ (hoặc Động vật ăn cỏ) và con mồi phải còn sống
		if (food instanceof Herbivore && food.isAlive()) {
			
			// Kiểm tra xem đã đuổi kịp chưa?
			if (this.isCloseEnoughToEat(food)) {
				this.hunger += 30; // Sói ăn xong no thêm 30 chỉ số
				food.setAlive(false); // Con Thỏ bị cắn -> Chết (Biến mất khỏi Map)
				System.out.println("Sói đã ăn thịt 1 con Thỏ!");
				return true; // Báo cáo ăn thành công
			}
		}
		return false; // Không ăn được (Sai thức ăn hoặc ở quá xa)
	}
	public void updateStrategy(Environment env) {
		// 1. Chỉ Sói (Carnivore) mới có chế độ đi săn
		if (this instanceof Carnivore) {
			
			List<Entity> inVision = env.getEntitiesInRadius(this.getX(), this.getY(), this.getVision());
			boolean seePrey = false;
			
			// 2. Quét xem trong tầm nhìn CÓ THỎ KHÔNG?
			if (inVision != null && !inVision.isEmpty()) {
				for (Entity e : inVision) {
					// Bỏ qua chính mình, kiểm tra xem có con Thỏ nào còn sống không
					if (e != this && e instanceof Herbivore && e.isAlive()) {
						seePrey = true;
						break; // Thấy 1 con là đủ bật mode đi săn rồi, không cần tìm thêm
					}
				}
			}

			// 3. Đổi chiến thuật dựa vào việc CÓ THẤY MỒI HAY KHÔNG
			if (seePrey) {
				// CHỐNG LAG: Chỉ tạo mới HunterStrategy nếu nó CHƯA PHẢI là Hunter
				if (!(this.currentStrategy instanceof HunterStrategy)) {
					this.setCurrentStrategy(new HunterStrategy());
					System.out.println("Sói phát hiện mồi! Chuyển sang Đi Săn!");
				}
			} else {
				// MẤT DẤU MỒI: Tự động chuyển về mode Đi dạo
				if (!(this.currentStrategy instanceof PassiveStrategy)) {
					this.setCurrentStrategy(new PassiveStrategy());
					System.out.println("Sói mất dấu mồi. Quay về Đi Dạo.");
				}
			}
		}
	}

}
