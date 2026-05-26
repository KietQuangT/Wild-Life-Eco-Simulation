package Entity.Animal.Herbivore;
import java.awt.Color;
import java.util.List;

import Entity.Entity;
import Environment.Environment;
import SurvivalStrategy.HunterStrategy;
import SurvivalStrategy.PassiveStrategy;

public class Elephant extends Herbivore {
    public Elephant(double x, double y, Environment env) {
        super(x, y, env);
        this.speed = 1.8;   
        this.vision = 90;   
        this.hunger = 10;
        this.thirst = 10;
        this.size = 40;    
        this.color = new Color(105, 105, 105); // Xám đậm
        this.buffForest = 0.8;  
        this.buffLake   = 0.3;
        this.setCurrentStrategy(new PassiveStrategy());
    }

    // Strategy: không bh sợ, gặp cỏ thì Hunt, bthuong thì Passive
    @Override
    public void updateStrategy(Environment env) {
        List<Entity> inVision =
                env.getEntitiesInRadius(this.getX(), this.getY(), this.getVision());
 
        boolean seeFood = false;
        if (inVision != null) {
            for (Entity e : inVision) {
                if (e != this && canEat(e) && e.isAlive()) {
                    seeFood = true;
                    break;
                }
            }
        }
 
        if (seeFood) {
            if (!(getCurrentStrategy() instanceof HunterStrategy)) {
                setCurrentStrategy(new HunterStrategy());
            }
        } else {
            if (!(getCurrentStrategy() instanceof PassiveStrategy)) {
                setCurrentStrategy(new PassiveStrategy());
            }
        }
    }
}

