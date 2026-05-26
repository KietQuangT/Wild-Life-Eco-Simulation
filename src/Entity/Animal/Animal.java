package Entity.Animal;

import java.util.List;

import Entity.Entity;
import Entity.Animal.Carnivore.Wolf;
import Entity.Animal.Herbivore.Elephant;
import Entity.Animal.Herbivore.Herbivore;
import Entity.Animal.Herbivore.Rabbit;
import Entity.Obtacle.Stone;
import Entity.Plant.Grass;
import Entity.Plant.Tree;
import Environment.Environment;
import Environment.Map;
import SurvivalStrategy.FindWaterStrategy;
import SurvivalStrategy.ScaredStrategy;
import SurvivalStrategy.SurvivalStrategy;
import Vector2D.Vector2D;

public abstract class Animal extends Entity {
	protected boolean hasBredThisSeason = false;
    protected double buffForest;
    protected double buffLake;
    protected int hp;
    protected double hunger;
    protected double maxHunger=100;
    protected double thirst;
    protected double maxThirst=100;
    protected double speed;
    protected SurvivalStrategy currentStrategy;
    private int lastBiomeColor = -1;
    protected double vision;
    protected boolean isDrinking=false;
    protected int eatingTimer = 0;
    protected int timeEat = 5000;
    protected Vector2D knownWaterLocation = null;
    protected Entity targetFood = null;
    protected boolean isGrabbed = false;
    protected double reproductionRate = 0.5;
    /** Lực steering từ hồ: nhân thêm so với đóng góp tránh cây (cùng radar). Giá trị 2 = mạnh gấp đôi phần nước thuần so với một cây tương đương. */

    private static final double LAKE_STEERING_MULTIPLIER = 1.0;

    public Animal(double x, double y, Environment env) {
        super(x, y, env);
    }

    /**
     * Terrestrial animals ({@code false} by default) cannot enter lake tiles.
     * Override to {@code true} for aquatic or amphibious species.
     */
    public void setHasBredThisSeason(boolean hasBred) {
        this.hasBredThisSeason = hasBred;
    }
    protected boolean canTraverseWater() {
        return false;
    }
    public boolean isGrabbed() { return isGrabbed; }
    public void setGrabbed(boolean grabbed) { this.isGrabbed = grabbed; }
    public Vector2D getKnownWaterLocation() { return knownWaterLocation; }
    public void setKnownWaterLocation(Vector2D loc) { this.knownWaterLocation = loc; }
    public boolean isDrinking() { return isDrinking; }
    public void setDrinking(boolean drinking) { this.isDrinking = drinking; }
    public int getLastBiomeColor() { return lastBiomeColor; }
    public void setLastBiomeColor(int color) { this.lastBiomeColor = color; }

    public double getVision() { return vision; }

    public double getPredatorAwarenessRadius() { return vision; }

    public double getSpeed() { return speed; }
    public void setSpeed(double speed) { this.speed = speed; }

    public SurvivalStrategy getCurrentStrategy() { return currentStrategy; }
    public void setCurrentStrategy(SurvivalStrategy s) { this.currentStrategy = s; }

    public double getBuffForest() { return buffForest; }
    public double getBuffLake()   { return buffLake; }
    public double getExactThirst() { return thirst; }
    public void setThirst(double thirst) { this.thirst = thirst; }
    public double getExactHunger() { return hunger; }
    public void setHunger(double hunger) { this.hunger = hunger; }
    // ── Getter mới cho StatPanel + EntityPopup ────────────────────────────────
    public int getHp()     { return hp; }
    public int getHunger() { return (int) hunger; }
    public int getThirst() { return (int) thirst; }
    protected int birthingTimer = 0; 
    
    // THÊM: Getter để UI (Renderer) có thể lấy thông tin vẽ dấu hiệu
    public boolean isBirthing() {
        return this.birthingTimer > 0;
    }
    public abstract void updateStrategy(Environment env);
    public abstract boolean eat(Entity food);
    public abstract boolean canEat(Entity food);
    public abstract void finishEating();

    public boolean isEatingInProgress() {
        return eatingTimer > 0
                && targetFood != null
                && targetFood.isAlive()
                && isCloseEnoughToEat(targetFood);
    }

    public boolean isCloseEnoughToEat(Entity food) {
        double dx = this.x - food.getX();
        double dy = this.y - food.getY();
        double distance = Math.sqrt(dx * dx + dy * dy);
        double biteRange = (this.size / 2.0) + (food.getSize() / 2.0) + 2;
        return distance <= biteRange;
    }
    /**
     * Khứu giác: Trả về một hướng đi VỀ PHÍA NƯỚC nhưng bị lệch (nhiễu)
     * giúp con vật đi lảo đảo tìm nước tự nhiên hơn.
     */
    public Vector2D getWaterScentDirection(Environment env) {
        if (!(env instanceof Map)) return null;
        Map map = (Map) env;

        Vector2D randomWater = map.getRandomWaterPixel();
        if (randomWater == null) return null;

        // Tính hướng từ thú tới hồ nước
        Vector2D dir = randomWater.subtract(new Vector2D(this.x, this.y)).normalize();

        // THÊM NHIỄU (Bóp méo hướng đi): Lệch một góc ngẫu nhiên từ -45 đến +45 độ
        double angle = Math.atan2(dir.y, dir.x);
        double randomOffset = (Math.random() - 0.5) * (Math.PI / 2); 
        double newAngle = angle + randomOffset;

        return new Vector2D(Math.cos(newAngle), Math.sin(newAngle));
    }
    private boolean collidesWithOtherEntitiesAt(double nextX, double nextY) {
        List<Entity> allEntities = this.env.getEntities();
        for (Entity other : allEntities) {
            if (this == other || !other.isAlive()) continue;
            if (this instanceof Wolf && other instanceof Rabbit) continue;
            if (this instanceof Elephant && other instanceof Wolf) continue;
            if (other instanceof Tree && !((Tree) other).isSolidObstacle()) continue;
            if (this instanceof Herbivore && other instanceof Grass) continue;
            if (this.getClass() == other.getClass()) continue;
            if (other instanceof Grass) continue;

            double distanceX = nextX - other.getX();
            double distanceY = nextY - other.getY();
            double distance = Math.sqrt(distanceX * distanceX + distanceY * distanceY);
            if (2 * distance <= (this.getSize() + other.getSize())) return true;
        }
        return false;
    }

    private boolean isTerrainStepAllowed(double nextX, double nextY) {
        if (canTraverseWater()) return true;
        return this.env.isTerrestrialTerrainAt(nextX, nextY);
    }

    private boolean tryMoveTo(double nextX, double nextY) {
        if (!isTerrainStepAllowed(nextX, nextY)) return false;
        if (collidesWithOtherEntitiesAt(nextX, nextY)) return false;
        this.x = nextX;
        this.y = nextY;
        return true;
    }

    public boolean move(double dx, double dy) {
        if (dx == 0 && dy == 0) return true;
        double len = Math.hypot(dx, dy);
        if (len < 1e-9) return true;
        double nx = dx / len;
        double ny = dy / len;

        if (tryMoveTo(this.x + dx, this.y + dy)) return true;

        for (double frac = 0.5; frac >= 0.125; frac *= 0.5) {
            double step = len * frac;
            if (tryMoveTo(this.x + nx * step, this.y + ny * step)) return true;
        }

        if (!canTraverseWater()) {
            if (tryMoveTo(this.x + dx, this.y)) return true;
            if (tryMoveTo(this.x, this.y + dy)) return true;
            for (double frac = 0.5; frac >= 0.125; frac *= 0.5) {
                double step = len * frac;
                if (tryMoveTo(this.x + nx * step, this.y)) return true;
                if (tryMoveTo(this.x, this.y + ny * step)) return true;
            }
        }
        return false;
    }

 // Thêm hàm trừu tượng này vào Animal.java
    protected abstract void reproduce(Environment env);

    @Override
    public void update(Environment env) {
        if (!isAlive()) return;
        if (this.isGrabbed) return;
        
        boolean isBreeding = false;
        if (env.getClock() != null) {
            isBreeding = env.getClock().isBreedingSeason();
        }

        // HẾT MÙA SINH SẢN -> RESET LẠI CỜ ĐỂ MÙA SAU ĐẺ TIẾP
        if (!isBreeding) {
            this.hasBredThisSeason = false; 
        }

     // --- XỬ LÝ KHÁT NƯỚC THEO MÙA ---
        if (!isDrinking) {
            if (isBreeding) {
                this.thirst -= 0.015; // Mùa sinh sản (thời tiết tốt): Khát chậm
            } else {
                this.thirst -= 0.035; // Mùa hạn hán: Khát cực nhanh (Gấp đôi bình thường)
            }
            
            if (this.thirst <= 0) {
                this.thirst = 0;
                this.setAlive(false); 
                return; 
            }
        }

        // --- XỬ LÝ ĐÓI VÀ SINH SẢN ---
        if (this.eatingTimer <= 0) { 
            this.hunger -= 0.01;   
            
            if (this.hunger <= 0) {
                this.hunger = 0;
                this.setAlive(false);
                return; 
            }

            // CHỈ MÙA SINH SẢN VÀ CHƯA TỪNG ĐẺ/CỐ GẮNG ĐẺ MÙA NÀY
            if (isBreeding && !this.hasBredThisSeason) {
                
                if (this.hunger > 80 && this.thirst > 80 && Math.random() < 0.0015) {
                    
                    this.hasBredThisSeason = true; // Khóa lại
                    
                    // THAY ĐỔI Ở DÒNG NÀY: Dùng biến thay vì số 0.5
                    if (Math.random() < this.reproductionRate) {
                        this.reproduce(env);
                        this.birthingTimer = 60; // Đẻ thành công bị trừ thể lực
                    } else {
                        this.hunger -= 10; // Đẻ thất bại
                    }
                }
            }
            // ==========================================
            // THÊM MỚI: XỬ LÝ TRẠNG THÁI "ĐỨNG YÊN RẶN ĐẺ"
            // ==========================================
            if (this.birthingTimer > 0) {
                this.birthingTimer--; // Trừ dần thời gian mỗi frame
                
                // Khi bộ đếm về đúng 0 -> Thực sự đẻ con non ra
                if (this.birthingTimer == 0) {
                    this.reproduce(env);
                    this.hunger -= 40; // Đẻ xong tụt sức
                }
                
                // Lệnh return này CỰC KỲ QUAN TRỌNG: 
                // Nó chặn đứng toàn bộ code di chuyển và AI (updateStrategy) ở bên dưới.
                // Nhờ đó con vật bị "khóa chân" đứng im tại chỗ 1 giây!
                return; 
            }
        }
        env.applySurvivalRules(this);
        this.updateStrategy(env);

        if (this.currentStrategy instanceof ScaredStrategy) {
            if (this.targetFood instanceof Animal) {
                ((Animal) this.targetFood).setGrabbed(false);
            }
            this.eatingTimer = 0;
            this.targetFood = null;
        }

        if (this.eatingTimer > 0) {
            if (targetFood == null || !targetFood.isAlive() || !this.isCloseEnoughToEat(targetFood)) {
                if (this.targetFood instanceof Animal) {
                    ((Animal) this.targetFood).setGrabbed(false);
                }
                this.eatingTimer = 0;
                this.targetFood = null;
            } else {
                this.eatingTimer -= 30;
                if (this.eatingTimer <= 0) this.finishEating();
                return;
            }
        }

        if (currentStrategy != null) currentStrategy.executeAction(this, env);

        double half = size / 2.0;
        if (this.getX() < half) this.x = half;
        else if (this.getX() > env.getWidth() - half) this.x = env.getWidth() - half;
        if (this.getY() < half) this.y = half;
        else if (this.getY() > env.getHeight() - half) this.y = env.getHeight() - half;
    }

    public Vector2D getObstacleAvoidanceVector(double radarRadius) {
        Vector2D avoidanceVector = new Vector2D(0, 0);
        List<Entity> nearbyEntities = this.env.getEntitiesInRadius(this.x, this.y, radarRadius);
        Vector2D myPos = new Vector2D(this.x, this.y);
        
        double OBSTACLE_FORCE_MULTIPLIER = 0.85; 

        // 1. Tránh cây, đá (Và tự động lách qua các con vật khác)
        for (Entity other : nearbyEntities) {
            if (other instanceof Tree || other instanceof Stone) {
                if (other instanceof Tree && !((Tree) other).isSolidObstacle()) continue;
                Vector2D obstaclePos = new Vector2D(other.getX(), other.getY());
                Vector2D pushDir = myPos.subtract(obstaclePos);
                double distance = pushDir.length();
                
                if (distance > 0 && distance < radarRadius) {
                    double pushForce = (radarRadius - distance) / radarRadius;
                    avoidanceVector = avoidanceVector.add(pushDir.normalize().multiply(pushForce * OBSTACLE_FORCE_MULTIPLIER));
                }
            }
            // Thêm lại phần lách đồng loại để không kẹt thành 1 cục khi đi uống nước
            else if (other instanceof Animal && other != this) {
                Vector2D otherPos = new Vector2D(other.getX(), other.getY());
                Vector2D pushDir = myPos.subtract(otherPos);
                double distance = pushDir.length();
                double pushRadius = this.size * 2.0; 
                if (distance > 0 && distance < pushRadius) {
                    double pushForce = (pushRadius - distance) / pushRadius;
                    avoidanceVector = avoidanceVector.add(pushDir.normalize().multiply(pushForce * 0.5));
                }
            }
        }

        // 2. Tránh hồ (CHỈ tránh khi KHÔNG KHÁT)
        if (!canTraverseWater()) {
            boolean isThirsty = (this.currentStrategy instanceof FindWaterStrategy);
            
            // Nếu không khát -> Né hồ như bình thường
            if (!isThirsty) {
                Vector2D waterAvoid = this.env.getWaterAvoidanceVector(this.x, this.y, radarRadius);
                avoidanceVector = avoidanceVector.add(waterAvoid.multiply(LAKE_STEERING_MULTIPLIER));
            }
            // NẾU ĐANG KHÁT -> Mặc kệ hồ, cứ thế lao vào! (Không cộng lực đẩy nào cả)
        }

        // 3. Tránh viền map
        double pushX = 0, pushY = 0;
        double BORDER_RADAR = (this.size / 2.0) + 15.0; 

        if (this.x < BORDER_RADAR) pushX += ((BORDER_RADAR - this.x) / BORDER_RADAR) * OBSTACLE_FORCE_MULTIPLIER;
        double distRight = this.env.getWidth() - this.x;
        if (distRight < BORDER_RADAR) pushX -= ((BORDER_RADAR - distRight) / BORDER_RADAR) * OBSTACLE_FORCE_MULTIPLIER;

        if (this.y < BORDER_RADAR) pushY += ((BORDER_RADAR - this.y) / BORDER_RADAR) * OBSTACLE_FORCE_MULTIPLIER;
        double distBottom = this.env.getHeight() - this.y;
        if (distBottom < BORDER_RADAR) pushY -= ((BORDER_RADAR - distBottom) / BORDER_RADAR) * OBSTACLE_FORCE_MULTIPLIER;

        avoidanceVector = avoidanceVector.add(new Vector2D(pushX, pushY));
        
        // 4. CHỐT CHẶN CUỐI CÙNG
        if (avoidanceVector.length() > 0.9) {
            avoidanceVector = avoidanceVector.normalize().multiply(0.9);
        }

        return avoidanceVector;
    }
    
}
