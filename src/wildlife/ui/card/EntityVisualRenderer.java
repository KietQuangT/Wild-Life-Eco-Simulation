package wildlife.ui.card;

import java.awt.Graphics2D;

import wildlife.entity.Entity;
import wildlife.environment.Environment;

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
