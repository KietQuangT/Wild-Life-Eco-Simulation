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

    private static final double LAKE_STEERING_MULTIPLIER = 1.0;

    public Animal(double x, double y, Environment env) {
        super(x, y, env);
    }

    protected boolean canTraverseWater() { return false; }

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

    // ── Getters cho bảng stat ─────────────────────────────────────────────
    public int getHp()     { return hp; }
    public int getHunger() { return hunger; }
    public int getThirst() { return thirst; }
    // ─────────────────────────────────────────────────────────────────────

    public abstract void updateStrategy(Environment env);
    public abstract boolean eat(Entity food);
    public abstract boolean canEat(Entity food);
    public abstract void finishEating();

    public boolean isEatingInProgress() {
        return eatingTimer > 0 && targetFood != null
                && targetFood.isAlive() && isCloseEnoughToEat(targetFood);
    }

    public boolean isCloseEnoughToEat(Entity food) {
        double dx = this.x - food.getX(), dy = this.y - food.getY();
        double dist = Math.sqrt(dx * dx + dy * dy);
        double biteRange = (this.size / 2.0) + (food.getSize() / 2.0) + 2;
        return dist <= biteRange;
    }

    private boolean collidesWithOtherEntitiesAt(double nx, double ny) {
        for (Entity other : this.env.getEntities()) {
            if (this == other || !other.isAlive()) continue;
            if (this instanceof Carnivore && other instanceof Herbivore) continue;
            if (this instanceof Herbivore && other instanceof Grass) continue;
            if (this.getClass() == other.getClass()) continue;
            if (other instanceof Grass) continue;
            double dx = nx - other.getX(), dy = ny - other.getY();
            if (2 * Math.sqrt(dx * dx + dy * dy) <= (this.getSize() + other.getSize())) return true;
        }
        return false;
    }

    private boolean isTerrainStepAllowed(double nx, double ny) {
        return canTraverseWater() || this.env.isTerrestrialTerrainAt(nx, ny);
    }

    private boolean tryMoveTo(double nx, double ny) {
        if (!isTerrainStepAllowed(nx, ny)) return false;
        if (collidesWithOtherEntitiesAt(nx, ny)) return false;
        this.x = nx; this.y = ny;
        return true;
    }

    public boolean move(double dx, double dy) {
        if (dx == 0 && dy == 0) return true;
        double len = Math.hypot(dx, dy);
        if (len < 1e-9) return true;
        double nx = dx / len, ny = dy / len;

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
        if (!isAlive() || this.isGrabbed) return;

        env.applySurvivalRules(this);
        this.updateStrategy(env);

        if (this.currentStrategy instanceof ScaredStrategy) {
            if (this.targetFood instanceof Animal) ((Animal) this.targetFood).setGrabbed(false);
            this.eatingTimer = 0; this.targetFood = null;
        }

        if (this.eatingTimer > 0) {
            if (targetFood == null || !targetFood.isAlive() || !this.isCloseEnoughToEat(targetFood)) {
                if (this.targetFood instanceof Animal) ((Animal) this.targetFood).setGrabbed(false);
                this.eatingTimer = 0; this.targetFood = null;
            } else {
                this.eatingTimer -= 30;
                if (this.eatingTimer <= 0) this.finishEating();
                return;
            }
        }

        if (currentStrategy != null) currentStrategy.executeAction(this, env);

        double half = size / 2.0;
        if (this.x < half) this.x = half;
        else if (this.x > env.getWidth() - half) this.x = env.getWidth() - half;
        if (this.y < half) this.y = half;
        else if (this.y > env.getHeight() - half) this.y = env.getHeight() - half;
    }

    public Vector2D getObstacleAvoidanceVector(double radarRadius) {
        Vector2D avoid = new Vector2D(0, 0);
        Vector2D myPos = new Vector2D(this.x, this.y);

        for (Entity other : this.env.getEntitiesInRadius(this.x, this.y, radarRadius)) {
            if (other instanceof Tree) {
                Vector2D push = myPos.subtract(new Vector2D(other.getX(), other.getY()));
                double d = push.length();
                if (d > 0) avoid = avoid.add(push.normalize().multiply(radarRadius / d));
            }
        }

        if (!canTraverseWater())
            avoid = avoid.add(this.env.getWaterAvoidanceVector(this.x, this.y, radarRadius)
                                      .multiply(LAKE_STEERING_MULTIPLIER));

        double pushX = 0, pushY = 0, minD = 0.1;
        if (this.x < radarRadius)                            pushX += radarRadius / Math.max(this.x, minD);
        double dr = this.env.getWidth() - this.x;
        if (dr < radarRadius)                                pushX -= radarRadius / Math.max(dr, minD);
        if (this.y < radarRadius)                            pushY += radarRadius / Math.max(this.y, minD);
        double db = this.env.getHeight() - this.y;
        if (db < radarRadius)                                pushY -= radarRadius / Math.max(db, minD);

        return avoid.add(new Vector2D(pushX, pushY));
    }
}