package UIandRender.Card;

import java.awt.Color;
import java.awt.Graphics2D;

import Entity.Entity;
import Entity.Plant.Apple;
import Environment.Environment;

public class AppleRenderer implements EntityVisualRenderer {
    @Override
    public boolean supports(Entity entity) {
        return entity instanceof Apple;
    }

    @Override
    public int getLayer() {
        return 20;
    }

    @Override
    public int getLayer(Entity entity, Environment env) {
        return 30;
    }

    @Override
    public int getVisualRadius(Entity entity) {
        Apple apple = (Apple) entity;
        return Math.max(6, apple.getSize() / 2);
    }

    @Override
    public void draw(Graphics2D g2, Entity entity, Environment env) {
        Apple apple = (Apple) entity;
        int ex = (int) Math.round(apple.getX());
        int ey = (int) Math.round(apple.getY());
        int diameter = Math.max(8, apple.getSize());
        int radius = diameter / 2;

        Color oldColor = g2.getColor();
        g2.setColor(new Color(220, 20, 60));
        g2.fillOval(ex - radius, ey - radius, diameter, diameter);
        g2.setColor(new Color(105, 10, 30));
        g2.drawOval(ex - radius, ey - radius, diameter, diameter);

        g2.setColor(new Color(70, 120, 40));
        g2.fillRect(ex - 1, ey - radius - 3, 2, 4);
        g2.setColor(oldColor);
    }
}
