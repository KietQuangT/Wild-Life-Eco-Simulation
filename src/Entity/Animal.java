package Entity;
import SurvivalStrategy.*;

import java.util.List;

import Environment.*;
public abstract class Animal extends Entity{
	protected double buffForest;
	protected double buffLake;
	protected int hp;
	protected int hunger;
	protected int thirst;
	protected double speed;
	protected SurvivalStrategy currentStrategy;
	private int lastBiomeColor = -1;
	protected double vision;
    // 3. CẬP NHẬT LẠI HÀM NÀY
	public int getLastBiomeColor() { return lastBiomeColor; }
	public double getVision() {
		return vision;
	}
	public void setLastBiomeColor(int color) { this.lastBiomeColor = color; }
	public double getSpeed() {
		return speed;
	}
	
	public void setSpeed(double speed) {
		this.speed = speed;
	}

	public Animal(double x,double y,Environment env) {
		// TODO Auto-generated constructor stub
		super(x,y,env);
	}
	public boolean move(double dx, double dy) {
	    // 1. Tính toán tọa độ "tương lai" nếu di chuyển
	    double nextX = this.x + dx;
	    double nextY = this.y + dy;
	    boolean isColliding = false;

	    // 2. Lấy danh sách tất cả vật thể
	    List<Entity> allEntities = this.env.getEntities(); 

	    // 3. Quét qua từng vật thể để kiểm tra
	    for (Entity other : allEntities) {
	        
	        // Bỏ qua việc tự xét va chạm với chính mình, hoặc bỏ qua xác chết
	        if (this == other || !other.isAlive()) {
	            continue; 
	        }

	        // ==================================================
	        // ĐÂY LÀ KHÚC FIX LỖI "DỘI NGƯỢC" KHI ĐI SĂN
	        // ==================================================
	        
	        // 1. Sói không bị dội ra khi đụng Thỏ (Xuyên qua để cắn)
	        if (this instanceof Carnivore && other instanceof Herbivore) {
	            continue; 
	        }
	        
	        // 2. Thực vật (Cỏ non) thì ai giẫm lên cũng được, không phải bức tường
	        if (other instanceof Glass) {
	            continue;
	        }

	        // ==================================================

	        // Tính khoảng cách từ VỊ TRÍ TƯƠNG LAI đến vật thể khác
	        double distanceX = nextX - other.x;
	        double distanceY = nextY - other.y;
	        double distance = Math.sqrt(distanceX * distanceX + distanceY * distanceY);

	        // Nếu khoảng cách < tổng 2 bán kính -> Đụng nhau!
	        if (2*distance <= (this.size + other.size)) {
	            isColliding = true;
	            break; // Đụng tường/đụng đồng loại là dừng lại luôn
	        }
	    }

	    // 4. Quyết định: Nếu không đụng ai thì mới thực sự đi
	    if (!isColliding) {
	        this.x = nextX;
	        this.y = nextY;
	        return true; // Di chuyển thành công
	    } else {
	        return false; // Bị kẹt
	    }
	}
	@Override
	public void update(Environment env) {
	    if (!isAlive()) return;
	    	env.applySurvivalRules(this);
	    // 1. Não bộ quyết định hướng đi và gọi hàm move()
	    this.updateStrategy(env);
	    if (currentStrategy != null) {
	        currentStrategy.executeAction(this, env);
	    }
	    
	    // --- KHAI BÁO KÍCH THƯỚC ĐỂ TRỪ HAO ---
	    // Nếu ông chưa tạo biến size trong class Entity thì cứ hardcode số 15 vào đây tạm
	    
	    // 2. CHẶN BIÊN: Đã trừ đi kích thước cơ thể để không lọt ra ngoài
	    if (this.getX() < size/2) {
	        this.x = size/2; 
	    } else if (this.getX() > env.getWidth() - size/2) { // Ép x không được vượt quá (Map - 15)
	        this.x = env.getWidth() - size/2;
	    }

	    if (this.getY() < size/2) {
	        this.y = this.size/2;
	    } else if (this.getY() > env.getHeight() - this.size/2) { // Ép y không được vượt quá (Map - 15)
	        this.y = env.getHeight() - size/2;
	    }
	    // 3. Tụt độ no
	    //hunger -= 5;
	}
	public SurvivalStrategy getCurrentStrategy() {
		return currentStrategy;
	}
	public void setCurrentStrategy(SurvivalStrategy currentStrategy) {
		this.currentStrategy = currentStrategy;
	}
		
	public double getBuffForest() {
		return buffForest;
	}
	public double getBuffLake() {
		return buffLake;
	}
	public abstract boolean eat(Entity food);
	public boolean isCloseEnoughToEat(Entity food) {
		double dx = this.x - food.getX();
		double dy = this.y - food.getY();
		double distance = Math.sqrt(dx * dx + dy * dy);
		
		// Tầm cắn = Tổng 2 bán kính cộng thêm một chút xíu sai số (ví dụ 5 pixel)
		// Tránh trường hợp phải đè khít lên nhau mới ăn được
		double biteRange = (this.size / 2.0) + (food.getSize() / 2.0) +2;
		
		return distance <= biteRange;
	}
	public abstract void updateStrategy(Environment env);
}
