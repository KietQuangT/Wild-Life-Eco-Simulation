package UIandRender.Card;

import java.awt.Graphics2D;

import Entity.Entity;
import Environment.Environment;

public interface EntityVisualRenderer {
    boolean supports(Entity entity);

    int getLayer();

    default int getLayer(Entity entity, Environment env) {
        return getLayer();
    }

    int getVisualRadius(Entity entity);

    default double getSortY(Entity entity, Environment env) {
        return entity.getY();
    }

    void draw(Graphics2D g2, Entity entity, Environment env);
}
