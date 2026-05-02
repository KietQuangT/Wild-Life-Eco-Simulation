package Entity;

import java.util.List;
import Environment.Environment;
import SurvivalStrategy.PassiveStrategy;
import SurvivalStrategy.ScaredStrategy;
public abstract class Herbivore extends Animal{

	public Herbivore(double x,double y,Environment env){
		// TODO Auto-generated constructor stub
		super(x,y,env);
		this.vision=50;
	}
	@Override
    public void updateStrategy(Environment env) {
        List<Entity> inVision = env.getEntitiesInRadius(this.getX(), this.getY(), this.getVision());
        boolean seePredator = false;
        
        // Quét xem trong tầm nhìn CÓ KẺ THÙ (Thú ăn thịt) KHÔNG?
        if (inVision != null && !inVision.isEmpty()) {
            for (Entity e : inVision) {
                // Kẻ thù là Carnivore và phải còn sống
                if (e != this && e instanceof Carnivore && e.isAlive()) {
                    seePredator = true;
                    break; // Thấy 1 con Sói là đủ vắt chân lên cổ chạy rồi
                }
            }
        }

        // Đổi chiến thuật dựa vào việc CÓ THẤY SÓI HAY KHÔNG
        if (seePredator) {
            // Lưu ý: currentStrategy ở class Animal đang để private, 
            // nên ở class con phải dùng Getter/Setter để lấy và gán nhé
            if (!(this.getCurrentStrategy() instanceof ScaredStrategy)) {
                this.setCurrentStrategy(new ScaredStrategy());
                System.out.println("Thỏ phát hiện Sói! Bỏ chạy ngay lập tức!");
            }
        } else {
            // AN TOÀN: Tự động chuyển về mode Đi dạo
            if (!(this.getCurrentStrategy() instanceof PassiveStrategy)) {
                this.setCurrentStrategy(new PassiveStrategy());
            }
        }
    }
	public boolean eat(Entity food) {
		return false;
	}
}
