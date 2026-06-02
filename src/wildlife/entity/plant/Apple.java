package wildlife.entity.plant;

import wildlife.entity.Entity;
import wildlife.environment.Environment;
import java.awt.Color;

public class Apple extends Entity {

    public Apple(double x, double y, Environment env) {
        super(x, y, env);
        this.size = 9;
        this.color = new Color(220, 20, 60);
    }

    @Override
    public void update(Environment env) {
        if (!isAlive()) return;
    }
}
