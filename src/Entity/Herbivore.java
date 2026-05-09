package Entity;

import java.util.List;
import Environment.Environment;
import SurvivalStrategy.*;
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
	    boolean seeFood = false; // Thêm biến cờ để báo hiệu tìm thấy thức ăn
	    
	    if (inVision != null && !inVision.isEmpty()) {
	        // --- QUÉT ƯU TIÊN 1: CÓ KẺ THÙ (SÓI) KHÔNG? ---
	        for (Entity e : inVision) {
	            if (e != this && e instanceof Carnivore && e.isAlive()) {
	                seePredator = true;
	                break; // Thấy 1 con Sói là đủ vắt chân lên cổ chạy rồi, bỏ qua mọi thứ khác
	            }
	        }

	        // --- QUÉT ƯU TIÊN 2: NẾU KHÔNG CÓ SÓI, THÌ CÓ THỨC ĂN (CỎ) KHÔNG? ---
	        if (!seePredator) {
	            for (Entity e : inVision) {
	                // Sử dụng hàm canEat() từ Cách 1, hoặc bạn có thể dùng (e instanceof Glass)
	                if (e != this && this.canEat(e) && e.isAlive()) {
	                    seeFood = true;
	                    break; // Thấy cỏ rồi thì chuẩn bị ăn thôi
	                }
	            }
	        }
	    }

	    // --- ĐỔI CHIẾN THUẬT DỰA TRÊN ĐỘ ƯU TIÊN ---
	    
	    if (seePredator) {
	        // Ưu tiên 1: Chạy trốn
	        if (!(this.getCurrentStrategy() instanceof ScaredStrategy)) {
	            this.setCurrentStrategy(new ScaredStrategy());
	            System.out.println("Thỏ phát hiện Sói! Bỏ chạy ngay lập tức!");
	        }
	    } else if (seeFood) {
	        // Ưu tiên 2: Tiến tới ăn thức ăn
	        // Lưu ý: Tuy tên class là HunterStrategy, nhưng giờ nó đã là "Chiến lược tìm đồ ăn" chung.
	        if (!(this.getCurrentStrategy() instanceof HunterStrategy)) {
	            this.setCurrentStrategy(new HunterStrategy());
	            System.out.println("Thỏ phát hiện Cỏ! Chuyển sang tìm đồ ăn!");
	        }
	    } else {
	        // Ưu tiên 3: Rảnh rỗi đi dạo (Không Sói, không Cỏ)
	        if (!(this.getCurrentStrategy() instanceof PassiveStrategy)) {
	            this.setCurrentStrategy(new PassiveStrategy());
	            System.out.println("Thỏ an toàn. Tiếp tục đi dạo.");
	        }
	    }
	}
	@Override
    public boolean eat(Entity food) {
        if (this.canEat(food) && food.isAlive() && this.isCloseEnoughToEat(food)) {
            // 1. NHỚ MỤC TIÊU (Rất quan trọng, nếu không hàm finishEating sẽ không biết xóa cây nào)
            this.targetFood = food;
            
            // 2. KÍCH HOẠT THỜI GIAN NHAI (900ms)
            this.timeEat = 500; 
            this.eatingTimer = this.timeEat; 
            
            // LƯU Ý: KHÔNG ĐƯỢC setAlive(false) Ở ĐÂY NỮA NHÉ!
            
            return true;
        }
        return false;
    }
	@Override
	public boolean canEat(Entity food) {
	    return food instanceof Glass; // Hoặc Plant, tùy bạn định nghĩa
	}
	@Override
    public void finishEating() {
        // Kiểm tra xem cây cỏ còn đó không (lỡ con thỏ khác ăn mất trong lúc mình đang nhai)
        if (targetFood != null && targetFood.isAlive() && this.isCloseEnoughToEat(targetFood)) {
            
            // LÚC NÀY MỚI CỘNG MÁU VÀ GIẾT CÂY CỎ
            this.hunger += 30; // Cỏ ít no hơn
            targetFood.setAlive(false); // Cỏ trụi lủi
            
            System.out.println("Thỏ đã ăn xong cỏ!");
        }
        
        // Ăn xong thì xóa trí nhớ về cây cỏ này để đi tìm cây khác
        this.targetFood = null; 
    }
}
