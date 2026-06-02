package wildlife.entity.plant;
import java.awt.Color;

import wildlife.environment.Environment;
public class Alga extends Plant {
    public Alga(double x, double y, Environment env) {
        super(x, y, env);
        this.size       = 9;
        this.growthRate = 10;
        this.color      = new Color(0, 180, 100); 
    }

    @Override
    public void update(Environment env) {
        // Tảo không di chuyển, không làm gì thêm
        if (!isAlive()) return;
    }

}
