package Entity.Plant;

import Entity.Entity;
import Environment.Environment;
import java.awt.Color;

public class Apple extends Entity {

    public Apple(double x, double y, Environment env) {
        super(x, y, env);
        this.size = 9; // Kích thước táo nhỏ
        this.color = new Color(220, 20, 60); // Màu đỏ Crimson cho đẹp mắt
    }

    @Override
    public void update(Environment env) {
        // Táo rụng dưới gốc cây, nằm im không làm gì cả
    }
}