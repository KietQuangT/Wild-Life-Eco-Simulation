package wildlife.ui.tool;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

import wildlife.entity.Entity;
import wildlife.entity.animal.carnivore.Carnivore;
import wildlife.entity.animal.carnivore.Wolf;
import wildlife.entity.animal.herbivore.Elephant;
import wildlife.entity.animal.Fish;
import wildlife.entity.animal.herbivore.Herbivore;
import wildlife.entity.animal.herbivore.Rabbit;
import wildlife.entity.obstacle.Stone;
import wildlife.entity.plant.Alga;
import wildlife.entity.plant.Apple;
import wildlife.entity.plant.Grass;
import wildlife.entity.plant.MatureTree;
import wildlife.entity.plant.SeedlingTree;
import wildlife.entity.plant.Tree;

public class EntityPopup {
    private static final Color BG_DARK = new Color(28, 32, 38, 220);
    private static final Color TEXT_MAIN = Color.WHITE;
    public static final Color ACCENT_WOLF = new Color(220, 80, 80);
    public static final Color ACCENT_RABBIT = new Color(120, 200, 255);
    public static final Color ACCENT_ELEPHANT = new Color(170, 180, 190);
    public static final Color ACCENT_FISH = new Color(80, 210, 240);
    public static final Color ACCENT_PLANT = new Color(100, 210, 120);
    public static final Color ACCENT_STONE = new Color(150, 150, 160);

    public void draw(Graphics2D g2, Entity selectedEntity, double zoomScale, double panX, double panY, int panelWidth) {
        if (selectedEntity == null || !selectedEntity.isAlive()) return;

        double sx = selectedEntity.getX() * zoomScale + panX;
        double sy = selectedEntity.getY() * zoomScale + panY;
        int r = (int) (selectedEntity.getSize() / 2.0 * zoomScale) + 6;

        String label = getEntityLabel(selectedEntity);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
        FontMetrics fm = g2.getFontMetrics();
        int tw = fm.stringWidth(label) + 16;
        int th = fm.getHeight() + 8;

        int tx = (int) sx - tw / 2;
        int ty = (int) sy - r - th - 4;
        tx = Math.max(4, Math.min(panelWidth - tw - 4, tx));
        ty = Math.max(4, ty);

        g2.setColor(BG_DARK);
        g2.fillRoundRect(tx, ty, tw, th, 10, 10);
        g2.setColor(getAccentColor(selectedEntity));
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(tx, ty, tw, th, 10, 10);
        g2.setStroke(new BasicStroke(1f));

        g2.setColor(TEXT_MAIN);
        g2.drawString(label, tx + 8, ty + fm.getAscent() + 4);
    }

    private String getEntityLabel(Entity e) {
        if (e instanceof Wolf || e instanceof Carnivore) return "Wolf";
        if (e instanceof Elephant) return "Elephant";
        if (e instanceof Fish) return "Fish";
        if (e instanceof Rabbit || e instanceof Herbivore) return "Rabbit";
        if (e instanceof Apple) return "Apple";
        if (e instanceof Alga) return "Alga";
        if (e instanceof Grass) return "Grass";
        if (e instanceof SeedlingTree) return "Seedling Tree";
        if (e instanceof MatureTree || e instanceof Tree) return "Tree";
        if (e instanceof Stone) return "Stone";
        return e.getClass().getSimpleName();
    }

    public static Color getAccentColor(Entity e) {
        if (e instanceof Wolf || e instanceof Carnivore) return ACCENT_WOLF;
        if (e instanceof Elephant) return ACCENT_ELEPHANT;
        if (e instanceof Fish) return ACCENT_FISH;
        if (e instanceof Rabbit || e instanceof Herbivore) return ACCENT_RABBIT;
        if (e instanceof Stone) return ACCENT_STONE;
        return ACCENT_PLANT;
    }
}
