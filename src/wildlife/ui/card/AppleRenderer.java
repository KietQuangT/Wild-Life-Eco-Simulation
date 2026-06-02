package wildlife.ui.card;

import java.awt.Graphics2D;

import wildlife.entity.Entity;
import wildlife.entity.plant.Apple;
import wildlife.environment.Environment;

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
        // Apples are still gameplay entities, but mature trees render the visible fruit
        // by count so the fruit cannot drift away from the canopy.
    }
}
