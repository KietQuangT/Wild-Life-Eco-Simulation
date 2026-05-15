package Entity.Animal;
import java.awt.Color;

import Entity.Entity;
import Environment.Environment;
import SurvivalStrategy.PassiveStrategy;
import Vector2D.Vector2D;



public class Fish extends Animal {

    private static final double LAND_REPULSION_MULTIPLIER = 6.0; // đẩy khỏi đất liền

    public Fish (double x, double y, Environment env) {
        super(x,y,env);	

        this.speed  = 1.2;   // Bơi chậm trong nước
        this.vision = 60;    // Tầm nhìn vừa phải dưới nước
        this.hunger = 5;
        this.thirst = 0;     // Cá không cần uống nước
        this.size   = 12;
        this.color  = new Color(0, 150, 255); // Xanh biển

        this.buffLake   = 1.0;
        this.buffForest = 0.1;

        this.setCurrentStrategy(new PassiveStrategy());
    }

     @Override
    protected boolean canTraverseWater() {
        return true; // Cá vào ô nước
    }

    private boolean isAquaticTerrainAt(double worldX, double worldY) {
        return !this.env.isTerrestrialTerrainAt(worldX, worldY);
    }

    @Override
    public boolean move(double dx, double dy) {
        if (dx == 0 && dy == 0) return true;
 
        double len = Math.hypot(dx, dy);
        if (len < 1e-9) return true;
 
        double nx = dx / len;
        double ny = dy / len;

        // Thử bước đầy đủ
        if (tryAquaticMoveTo(this.x + dx, this.y + dy)) return true;
 
        // Thử bước rút dần (0.5x, 0.25x, 0.125x)
        for (double frac = 0.5; frac >= 0.125; frac *= 0.5) {
            double step = len * frac;
            if (tryAquaticMoveTo(this.x + nx * step, this.y + ny * step)) return true;
        }
 
        // Trượt theo từng trục (đối xứng với đoạn slide của thỏ/sói)
        if (tryAquaticMoveTo(this.x + dx, this.y))       return true;
        if (tryAquaticMoveTo(this.x,       this.y + dy)) return true;
        for (double frac = 0.5; frac >= 0.125; frac *= 0.5) {
            double step = len * frac;
            if (tryAquaticMoveTo(this.x + nx * step, this.y))       return true;
            if (tryAquaticMoveTo(this.x,              this.y + ny * step)) return true;
        }
 
        return false;

    }


    private boolean tryAquaticMoveTo(double nextX, double nextY) {
        if (!isAquaticTerrainAt(nextX, nextY)) return false;
        this.x = nextX;
        this.y = nextY;
        return true;
    }


    @Override
    public void updateStrategy(Environment env) {
    }

    @Override public boolean canEat(Entity food)  { return false; }
    @Override public boolean eat(Entity food)      { return false; }
    @Override public void    finishEating()        {}

    
 
}
