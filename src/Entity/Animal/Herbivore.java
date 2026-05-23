package Entity.Animal;

import Environment.Environment;
import SurvivalStrategy.HunterStrategy;
import SurvivalStrategy.PassiveStrategy;
import SurvivalStrategy.ScaredStrategy;

import java.util.List;

import Entity.Entity;
import Entity.Plant.Grass;

public abstract class Herbivore extends Animal {

    /**
     * Khi đã sợ: chỉ bình tĩnh lại khi không còn sói trong vòng vision * factor (tránh bật tắt Scared/Passive
     * liên tục khi sói lướt qua biên tầm nhìn).
     */
    private static final double PREDATOR_RELEASE_FACTOR = 1.42;

    public Herbivore(double x, double y, Environment env) {
        super(x, y, env);
        this.vision = 50;
    }

    private static boolean listHasLiveCarnivore(List<Entity> list, Entity self) {
        if (list == null || list.isEmpty()) {
            return false;
        }
        for (Entity e : list) {
            if (e != self && e instanceof Carnivore && e.isAlive()) {
                return true;
            }
        }
        return false;
    }

    private static boolean listHasLiveThreat(List<Entity> list, Entity self) {
        if (list == null || list.isEmpty()) {
            return false;
        }
        if (self instanceof Elephant) {
            return false; // Voi không sợ ai
        }
        for (Entity e : list) {
            if (e != self && e.isAlive() && e instanceof Animal && ((Animal) e).isThreat()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public double getPredatorAwarenessRadius() {
        if (getCurrentStrategy() instanceof ScaredStrategy) {
            return vision * PREDATOR_RELEASE_FACTOR;
        }
        return vision;
    }

    @Override
    public void updateStrategy(Environment env) {
        List<Entity> inStrictVision =
                env.getEntitiesInRadius(this.getX(), this.getY(), this.getVision());
        List<Entity> inLooseVision =
                env.getEntitiesInRadius(
                        this.getX(), this.getY(), this.getVision() * PREDATOR_RELEASE_FACTOR);

        boolean predatorInSight = listHasLiveCarnivore(inStrictVision, this);
        boolean predatorStillNearby = listHasLiveCarnivore(inLooseVision, this);

        boolean shouldFlee =
                predatorInSight
                        || (getCurrentStrategy() instanceof ScaredStrategy && predatorStillNearby);

        boolean seeFood = false;
        if (inStrictVision != null && !predatorInSight) {
            for (Entity e : inStrictVision) {
                if (e != this && this.canEat(e) && e.isAlive()) {
                    seeFood = true;
                    break;
                }
            }
        }

        if (shouldFlee) {
            if (!(getCurrentStrategy() instanceof ScaredStrategy)) {
                setCurrentStrategy(new ScaredStrategy());
            }
        } else if (seeFood) {
            if (!(getCurrentStrategy() instanceof HunterStrategy)) {
                setCurrentStrategy(new HunterStrategy());
            }
        } else {
            if (!(getCurrentStrategy() instanceof PassiveStrategy)) {
                setCurrentStrategy(new PassiveStrategy());
            }
        }
    }

    @Override
    public boolean eat(Entity food) {
        if (this.canEat(food) && food.isAlive() && this.isCloseEnoughToEat(food)) {
            this.targetFood = food;
            this.timeEat = 500;
            this.eatingTimer = this.timeEat;
            return true;
        }
        return false;
    }

    @Override
    public boolean canEat(Entity food) {
        return food instanceof Grass;
    }

    @Override
    public void finishEating() {
        if (targetFood != null && targetFood.isAlive() && this.isCloseEnoughToEat(targetFood)) {
            this.hunger += 30;
            targetFood.setAlive(false);
        }

        this.targetFood = null;
    }
}
