package Entity.Animal;

import java.util.List;

import Entity.Entity;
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

    public boolean isGrabbed() {
        return isGrabbed;
    }

    public void setGrabbed(boolean grabbed) {
        this.isGrabbed = grabbed;
    }

    public int getLastBiomeColor() {
        return lastBiomeColor;
    }

    public void setLastBiomeColor(int color) {
        this.lastBiomeColor = color;
    }

    public double getVision() {
        return vision;
    }

    /**
     * Radius for spotting predators while fleeing (may be larger than {@link #getVision()} for hysteresis).
     */
    public double getPredatorAwarenessRadius() {
        return vision;
    }

    public double getSpeed() {
        return speed;
    }

    public void setSpeed(double speed) {
        this.speed = speed;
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

    public abstract void updateStrategy(Environment env);

    public abstract boolean eat(Entity food);

    public abstract boolean canEat(Entity food);

    public abstract void finishEating();

    /** True while chew/kill timer is running and food is still valid (used by AI / strategies). */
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
            if (this == other || !other.isAlive()) {
                continue;
            }

            if (this instanceof Carnivore && other instanceof Herbivore) {
                continue;
            }
            if (this instanceof Herbivore && other instanceof Grass) {
                continue;
            }
            
            if (this.getClass() == other.getClass()) {
                continue;
            }
            if (other instanceof Grass) {
                continue;
            }

            double distanceX = nextX - other.getX();
            double distanceY = nextY - other.getY();
            double distance = Math.sqrt(distanceX * distanceX + distanceY * distanceY);

            if (2 * distance <= (this.getSize() + other.getSize())) {
                return true;
            }
        }
        return false;
    }

    private boolean isTerrainStepAllowed(double nextX, double nextY) {
        if (canTraverseWater()) {
            return true;
        }
        return this.env.isTerrestrialTerrainAt(nextX, nextY);
    }

    private boolean tryMoveTo(double nextX, double nextY) {
        if (!isTerrainStepAllowed(nextX, nextY)) {
            return false;
        }
        if (collidesWithOtherEntitiesAt(nextX, nextY)) {
            return false;
        }
        this.x = nextX;
        this.y = nextY;
        return true;
    }

    public boolean move(double dx, double dy) {
        if (dx == 0 && dy == 0) {
            return true;
        }
        double len = Math.hypot(dx, dy);
        if (len < 1e-9) {
            return true;
        }
        double nx = dx / len;
        double ny = dy / len;

        if (tryMoveTo(this.x + dx, this.y + dy)) {
            return true;
        }

        for (double frac = 0.5; frac >= 0.125; frac *= 0.5) {
            double step = len * frac;
            if (tryMoveTo(this.x + nx * step, this.y + ny * step)) {
                return true;
            }
        }

        if (!canTraverseWater()) {
            if (tryMoveTo(this.x + dx, this.y)) {
                return true;
            }
            if (tryMoveTo(this.x, this.y + dy)) {
                return true;
            }
            for (double frac = 0.5; frac >= 0.125; frac *= 0.5) {
                double step = len * frac;
                if (tryMoveTo(this.x + nx * step, this.y)) {
                    return true;
                }
                if (tryMoveTo(this.x, this.y + ny * step)) {
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public void update(Environment env) {
        if (!isAlive()) {
            return;
        }

        if (this.isGrabbed) {
            return;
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
                if (this.eatingTimer <= 0) {
                    this.finishEating();
                }
                return;
            }
        }

        if (currentStrategy != null) {
            currentStrategy.executeAction(this, env);
        }

        double half = size / 2.0;
        if (this.getX() < half) {
            this.x = half;
        } else if (this.getX() > env.getWidth() - half) {
            this.x = env.getWidth() - half;
        }

        if (this.getY() < half) {
            this.y = half;
        } else if (this.getY() > env.getHeight() - half) {
            this.y = env.getHeight() - half;
        }
    }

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

        if (!canTraverseWater()) {
            Vector2D waterAvoid =
                    this.env.getWaterAvoidanceVector(this.x, this.y, radarRadius);
            avoidanceVector = avoidanceVector.add(waterAvoid.multiply(LAKE_STEERING_MULTIPLIER));
        }

        double pushX = 0;
        double pushY = 0;
        double minSafeDist = 0.1;

        if (this.x < radarRadius) {
            double dist = Math.max(this.x, minSafeDist);
            pushX += radarRadius / dist;
        }
        double distRight = this.env.getWidth() - this.x;
        if (distRight < radarRadius) {
            double dist = Math.max(distRight, minSafeDist);
            pushX -= radarRadius / dist;
        }

        if (this.y < radarRadius) {
            double dist = Math.max(this.y, minSafeDist);
            pushY += radarRadius / dist;
        }
        double distBottom = this.env.getHeight() - this.y;
        if (distBottom < radarRadius) {
            double dist = Math.max(distBottom, minSafeDist);
            pushY -= radarRadius / dist;
        }

        avoidanceVector = avoidanceVector.add(new Vector2D(pushX, pushY));
        return avoidanceVector;
    }
}
