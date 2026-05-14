package Entity.Plant;

import java.awt.Color;
import Environment.Environment;

public class Tree extends Plant {

    public Tree(double x, double y, Environment env) {
        super(x, y, env);
        this.size           = 20;
        this.growthRate     = 15;
        this.color          = Color.YELLOW;
        this.maxAge         = 50000;   // cây sống rất lâu
        this.isEdible       = false;   // không ăn được, chỉ là obstacle
        this.nutritionValue = 0;
        this.spreadRadius   = 80;      // hạt rơi xa hơn cỏ
        this.spreadCooldown = 0;
    }

    @Override
    public void update(Environment env) {
        if (!isAlive()) return;
        ageTick();
    }
}