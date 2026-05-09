package Entity;

import SurvivalStrategy.*;
import java.util.List;
import Vector2D.Vector2D;
import Environment.*;

public abstract class Animal extends Entity {
    protected double buffForest;
    protected double buffLake;
    protected int hp;
    protected int hunger;
    protected int thirst;
    protected double speed;
    protected SurvivalStrategy currentStrategy;
    private int lastBiomeColor = -1;
    protected double vision;
    
    // ==========================================
    // CÁC BIẾN CHO CƠ CHẾ ĂN & BỊ TÓM (VẬN CÔNG)
    // ==========================================
    protected int eatingTimer = 0; 
    protected int timeEat = 5000;  
    protected Entity targetFood = null; 
    protected boolean isGrabbed = false; 

    public Animal(double x, double y, Environment env) {
        super(x, y, env);
    }

    // ==========================================
    // GETTER & SETTER
    // ==========================================
    public boolean isGrabbed() { return isGrabbed; }
    public void setGrabbed(boolean grabbed) { this.isGrabbed = grabbed; }
    public int getLastBiomeColor() { return lastBiomeColor; }
    public void setLastBiomeColor(int color) { this.lastBiomeColor = color; }
    public double getVision() { return vision; }
    public double getSpeed() { return speed; }
    public void setSpeed(double speed) { this.speed = speed; }
    public SurvivalStrategy getCurrentStrategy() { return currentStrategy; }
    public void setCurrentStrategy(SurvivalStrategy currentStrategy) { this.currentStrategy = currentStrategy; }
    public double getBuffForest() { return buffForest; }
    public double getBuffLake() { return buffLake; }

    // ==========================================
    // CÁC HÀM ABSTRACT (Cho Class Con tự định nghĩa)
    // ==========================================
    public abstract void updateStrategy(Environment env);
    public abstract boolean eat(Entity food);
    public abstract boolean canEat(Entity food);
    public abstract void finishEating(); 

    // ==========================================
    // LOGIC HÀNH ĐỘNG CƠ BẢN
    // ==========================================
    public boolean isCloseEnoughToEat(Entity food) {
        double dx = this.x - food.getX();
        double dy = this.y - food.getY();
        double distance = Math.sqrt(dx * dx + dy * dy);
        
        // Tầm cắn = Tổng 2 bán kính + 2 pixel sai số
        double biteRange = (this.size / 2.0) + (food.getSize() / 2.0) + 2;
        return distance <= biteRange;
    }

    public boolean move(double dx, double dy) {
        double nextX = this.x + dx;
        double nextY = this.y + dy;
        boolean isColliding = false;

        List<Entity> allEntities = this.env.getEntities(); 

        for (Entity other : allEntities) {
            if (this == other || !other.isAlive()) {
                continue; 
            }

            // Fix dội ngược: Sói đi xuyên qua Thỏ, Thỏ đi xuyên qua Cỏ
            if (this instanceof Carnivore && other instanceof Herbivore) {
                continue; 
            }
            if (this instanceof Herbivore && other instanceof Glass) {
                continue;
            }
            if (this.getClass() == other.getClass()) {
                continue;
            }
            // Thực vật thì ai giẫm lên cũng được
            if (other instanceof Glass) {
                continue;
            }

            double distanceX = nextX - other.x;
            double distanceY = nextY - other.y;
            double distance = Math.sqrt(distanceX * distanceX + distanceY * distanceY);

            // Nếu khoảng cách < tổng 2 bán kính -> Đụng nhau!
            if (2 * distance <= (this.size + other.size)) {
                isColliding = true;
                break; 
            }
        }

        if (!isColliding) {
            this.x = nextX;
            this.y = nextY;
            return true; 
        } else {
            return false; 
        }
    }

    @Override
    public void update(Environment env) {
        if (!isAlive()) return;
        
        // 1. TÊ LIỆT NẾU BỊ TÓM CỔ: Không suy nghĩ, không chạy trốn!
        if (this.isGrabbed) {
            return; 
        }

        env.applySurvivalRules(this);

        // 2. CẬP NHẬT NÃO BỘ TRƯỚC (QUÉT KẺ THÙ)
        this.updateStrategy(env);

        // 3. PHẢN XẠ: NẾU ĐANG CẮN MỒI MÀ PHẢI BỎ CHẠY -> NHẢ CON MỒI RA CHO NÓ SỐNG!
        if (this.currentStrategy instanceof ScaredStrategy) {
            if (this.targetFood instanceof Animal) {
                ((Animal) this.targetFood).setGrabbed(false);
            }
            this.eatingTimer = 0;
            this.targetFood = null;
        }

        // 4. XỬ LÝ QUÁ TRÌNH NHAI (VẬN CÔNG)
        if (this.eatingTimer > 0) {
            if (targetFood == null || !targetFood.isAlive() || !this.isCloseEnoughToEat(targetFood)) {
                // Hủy ăn vì mồi chạy mất -> Nhả con mồi ra
                if (this.targetFood instanceof Animal) {
                    ((Animal) this.targetFood).setGrabbed(false);
                }
                this.eatingTimer = 0; 
                this.targetFood = null;
            } else {
                this.eatingTimer -= 30; 
                if (this.eatingTimer <= 0) {
                    this.finishEating(); 
                }
                return; // Đang nhai nên chặn lệnh gọi di chuyển bên dưới
            }
        }

        // 5. THỰC THI DI CHUYỂN
        if (currentStrategy != null) {
            currentStrategy.executeAction(this, env);
        }

        // 6. CHẶN BIÊN: Đã trừ đi kích thước cơ thể để không lọt ra ngoài
        if (this.getX() < size/2) {
            this.x = size/2; 
        } else if (this.getX() > env.getWidth() - size/2) { 
            this.x = env.getWidth() - size/2;
        }

        if (this.getY() < size/2) {
            this.y = this.size/2;
        } else if (this.getY() > env.getHeight() - this.size/2) { 
            this.y = env.getHeight() - size/2;
        }
    }

    // ==========================================
    // LOGIC NÉ TRÁNH CHƯỚNG NGẠI VẬT
    // ==========================================
    public Vector2D getObstacleAvoidanceVector(double radarRadius) {
        Vector2D avoidanceVector = new Vector2D(0, 0);
        List<Entity> nearbyEntities = this.env.getEntitiesInRadius(this.x, this.y, radarRadius);
        Vector2D myPos = new Vector2D(this.x, this.y);

        for (Entity other : nearbyEntities) {
            if (other instanceof Tree) { 
                Vector2D treePos = new Vector2D(other.getX(), other.getY());
                Vector2D pushDir = myPos.subtract(treePos);
                double distance = pushDir.length();
                if (distance > 0) {
                    double pushForce = radarRadius / distance; 
                    avoidanceVector = avoidanceVector.add(pushDir.normalize().multiply(pushForce));
                }
            }
        }

        double pushX = 0;
        double pushY = 0;
        double minSafeDist = 0.1; 

        if (this.x < radarRadius) {
            double dist = Math.max(this.x, minSafeDist);
            pushX += radarRadius / dist; 
        }
        double distRight = env.getWidth() - this.x;
        if (distRight < radarRadius) {
            double dist = Math.max(distRight, minSafeDist);
            pushX -= radarRadius / dist; 
        }

        if (this.y < radarRadius) {
            double dist = Math.max(this.y, minSafeDist);
            pushY += radarRadius / dist; 
        }
        double distBottom = env.getHeight() - this.y;
        if (distBottom < radarRadius) {
            double dist = Math.max(distBottom, minSafeDist);
            pushY -= radarRadius / dist; 
        }

        avoidanceVector = avoidanceVector.add(new Vector2D(pushX, pushY));
        return avoidanceVector;
    }
}