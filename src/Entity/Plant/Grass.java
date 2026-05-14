package Entity.Plant;

import java.awt.Color;
import Environment.Environment;

public class Grass extends Plant {

    public Grass(double x, double y, Environment env) {
        super(x, y, env);
        this.size           = 7;
        this.growthRate     = 15;
        this.color          = Color.GREEN;
        this.maxAge         = 15000;       // sống lâu hơn cây
        this.isEdible       = true;
        this.nutritionValue = 30;          // khớp với Herbivore.finishEating()
        this.spreadRadius   = 60;          // lan giống trong vòng 60px
        this.spreadCooldown = 0;
    }

    @Override
    public void update(Environment env) {
        if (!isAlive()) return;
        ageTick();
    }
}