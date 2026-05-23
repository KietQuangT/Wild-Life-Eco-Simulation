package Entity.Animal;

import Environment.Environment;
import SurvivalStrategy.HunterStrategy;
import SurvivalStrategy.PassiveStrategy;

import java.util.List;

import Entity.Entity;

public abstract class Carnivore extends Animal {

    public Carnivore(double x, double y, Environment env) {
        super(x, y, env);
        this.vision = 120;
    }
    @Override
    public boolean eat(Entity food) {
        if (this.canEat(food) && food.isAlive() && this.isCloseEnoughToEat(food)) {
            this.targetFood = food;
            this.timeEat = 5000 + (int) (Math.random() * 1000);
            this.eatingTimer = this.timeEat;

            if (food instanceof Animal) {
                ((Animal) food).setGrabbed(true);
            }

            return true;
        }
        return false;
    }

    @Override
    public void finishEating() {
        if (targetFood != null && targetFood.isAlive() && this.isCloseEnoughToEat(targetFood)) {
            this.hunger += 50;
            targetFood.setAlive(false);
        }

        this.targetFood = null;
    }

    @Override
    public void updateStrategy(Environment env) {
        List<Entity> inVision = env.getEntitiesInRadius(this.getX(), this.getY(), this.getVision());
        boolean seePrey = false;

        if (inVision != null && !inVision.isEmpty()) {
            for (Entity e : inVision) {
                if (e != this && e instanceof Herbivore && !(e instanceof Elephant) && e.isAlive()) {
                    seePrey = true;
                    break;
                }
            }
        }

        if (seePrey) {
            if (!(this.currentStrategy instanceof HunterStrategy)) {
                this.setCurrentStrategy(new HunterStrategy());
            }
        } else {
            if (!(this.currentStrategy instanceof PassiveStrategy)) {
                this.setCurrentStrategy(new PassiveStrategy());
            }
        }
    }

    @Override
    public boolean canEat(Entity food) {
        return food instanceof Herbivore && !(food instanceof Elephant);
    }
    @Override
    public boolean isThreat() {
        return true;
    }
}

