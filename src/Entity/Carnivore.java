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
        if (this.canEat(food) && food.isAlive() && this.isCloseEnoughToEat(food)) {
            this.targetFood = food;
            this.timeEat = 5000 + (int)(Math.random() * 1000); 
            this.eatingTimer = this.timeEat; 
            
            // ==========================================
            // TÓM CỔ CON THỎ LẠI KHÔNG CHO NÓ CHẠY!
            // ==========================================
            if (food instanceof Animal) {
                ((Animal) food).setGrabbed(true);
            }
            
            return true;
        }
        return false;
    }
	@Override
    public void finishEating() {
        // Kiểm tra lại lần cuối xem con mồi còn sống và còn ở gần không
        if (targetFood != null && targetFood.isAlive() && this.isCloseEnoughToEat(targetFood)) {
            
            // THỰC SỰ NUỐT MỒI
            this.hunger += 50; 
            targetFood.setAlive(false); // Lúc này Thỏ mới chính thức "bay màu" khỏi bản đồ
            
            System.out.println("Sói đã ăn thịt Thỏ thành công!");
        }
        
        // Ăn xong thì quên con mồi đó đi để săn con khác
        this.targetFood = null; 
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
	@Override
	public boolean canEat(Entity food) {
	    return food instanceof Herbivore;
	}

}
