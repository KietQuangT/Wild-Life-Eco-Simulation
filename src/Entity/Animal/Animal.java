package Entity.Animal;

import java.util.List;

import Entity.Entity;
import Entity.Animal.Carnivore.Wolf;
import Entity.Animal.Herbivore.Herbivore;
import Entity.Animal.Herbivore.Rabbit;
import Entity.Obtacle.Stone;
import Entity.Plant.Grass;
import Entity.Plant.Tree;
import Environment.Environment;
import SurvivalStrategy.ScaredStrategy;
import SurvivalStrategy.SurvivalStrategy;
import Vector2D.Vector2D;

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

    protected int eatingTimer = 0;
    protected int timeEat = 5000;
    protected Entity targetFood = null;
    protected boolean isGrabbed = false;
    /** Lực steering từ hồ: nhân thêm so với đóng góp tránh cây (cùng radar). Giá trị 2 = mạnh gấp đôi phần nước thuần so với một cây tương đương. */

    private static final double LAKE_STEERING_MULTIPLIER = 1.0;

    public Animal(double x, double y, Environment env) {
        super(x, y, env);
    }

    /**
     * Terrestrial animals ({@code false} by default) cannot enter lake tiles.
     * Override to {@code true} for aquatic or amphibious species.
     */
    protected boolean canTraverseWater() {
        return false;
    }
    public boolean isGrabbed() { return isGrabbed; }
    public void setGrabbed(boolean grabbed) { this.isGrabbed = grabbed; }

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

    // ── Getter mới cho StatPanel + EntityPopup ────────────────────────────────
    public int getHp()     { return hp; }
    public int getHunger() { return hunger; }
    public int getThirst() { return thirst; }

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

    private boolean collidesWithOtherEntitiesAt(double nextX, double nextY) {
        List<Entity> allEntities = this.env.getEntities();
        for (Entity other : allEntities) {
            if (this == other || !other.isAlive()) continue;
            if (this instanceof Wolf && other instanceof Rabbit) continue;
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

    @Override
    public void update(Environment env) {
        if (!isAlive()) return;
        if (this.isGrabbed) return;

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
        
        // QUAN TRỌNG: Lực đẩy tối đa phải NHỎ HƠN 1.0 để lực hút mồi (Seek) có thể thắng được!
        double OBSTACLE_FORCE_MULTIPLIER = 0.85; 

        // 1. Tránh cây (Giữ nguyên Linear Falloff)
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
        }

        // 2. Tránh hồ
        if (!canTraverseWater()) {
            Vector2D waterAvoid = this.env.getWaterAvoidanceVector(this.x, this.y, radarRadius);
            // FIX LỖI HỒ: Hàm getWaterAvoidanceVector của bạn có thể đang sinh ra lực đẩy vô hạn.
            // Ta bắt buộc phải chuẩn hóa (normalize) và ép nó về mức an toàn (0.85)
            if (waterAvoid.length() > 0) {
                waterAvoid = waterAvoid.normalize().multiply(OBSTACLE_FORCE_MULTIPLIER * LAKE_STEERING_MULTIPLIER);
                avoidanceVector = avoidanceVector.add(waterAvoid);
            }
        }

        // 3. Tránh viền map (Dùng bán kính nhỏ)
        double pushX = 0, pushY = 0;
        double BORDER_RADAR = (this.size / 2.0) + 15.0; 

        if (this.x < BORDER_RADAR) pushX += ((BORDER_RADAR - this.x) / BORDER_RADAR) * OBSTACLE_FORCE_MULTIPLIER;
        double distRight = this.env.getWidth() - this.x;
        if (distRight < BORDER_RADAR) pushX -= ((BORDER_RADAR - distRight) / BORDER_RADAR) * OBSTACLE_FORCE_MULTIPLIER;

        if (this.y < BORDER_RADAR) pushY += ((BORDER_RADAR - this.y) / BORDER_RADAR) * OBSTACLE_FORCE_MULTIPLIER;
        double distBottom = this.env.getHeight() - this.y;
        if (distBottom < BORDER_RADAR) pushY -= ((BORDER_RADAR - distBottom) / BORDER_RADAR) * OBSTACLE_FORCE_MULTIPLIER;

        avoidanceVector = avoidanceVector.add(new Vector2D(pushX, pushY));
        
        // 4. CHỐT CHẶN CUỐI CÙNG (CLAMP TỔNG)
        // Dù bị ép góc giữa hồ, cây và tường cùng lúc, tổng lực đẩy KHÔNG BAO GIỜ được vượt quá 0.9.
        // Điều này đảm bảo thú bị làm chậm lại, trượt men theo viền, nhưng luôn có thể tiến tới đích.
        if (avoidanceVector.length() > 0.9) {
            avoidanceVector = avoidanceVector.normalize().multiply(0.9);
        }

        return avoidanceVector;
    }}
