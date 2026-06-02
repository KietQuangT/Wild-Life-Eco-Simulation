package wildlife.ui.tool;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.HashMap;

import javax.imageio.ImageIO;

import wildlife.entity.Entity;
import wildlife.entity.animal.Animal;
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
import wildlife.environment.Environment;
import wildlife.environment.Map;

public class StatPanel {
	private int deleteBtnX;
	private int deleteBtnY;
	private int deleteBtnW;
	private int deleteBtnH;
    public static final int SIDEBAR_WIDTH = 240;

    private static final Color BG_PANEL     = new Color(25, 28, 35, 245);
    private static final Color CARD_BG      = new Color(45, 50, 60, 180);
    private static final Color TEXT_MAIN    = new Color(240, 240, 240);
    private static final Color TEXT_SUB     = new Color(160, 165, 175);
    private static final Color BAR_BG       = new Color(30, 32, 38);

    private static final Color HP_START     = new Color(46, 213, 115);
    private static final Color HP_END       = new Color(38, 166, 91);
    private static final Color HUNGER_START = new Color(255, 165, 2);
    private static final Color HUNGER_END   = new Color(255, 127, 80);
    private static final Color THIRST_START = new Color(30, 144, 255);
    private static final Color THIRST_END   = new Color(83, 82, 237);

    private final HashMap<String, BufferedImage> iconCache = new HashMap<>();

    private BufferedImage loadIcon(String name) {
        if (iconCache.containsKey(name)) return iconCache.get(name);
        BufferedImage img = null;
        try {
            java.io.InputStream is = getClass().getResourceAsStream("/icons/" + name + ".png");
            if (is != null) { img = ImageIO.read(is); is.close(); }
            if (img == null) {
                java.io.File f = new java.io.File("bin/icons/" + name + ".png");
                if (f.exists()) img = ImageIO.read(f);
            }
            if (img == null) {
                java.io.File f = new java.io.File("icons/" + name + ".png");
                if (f.exists()) img = ImageIO.read(f);
            }
        } catch (IOException ex) { }
        iconCache.put(name, img);
        return img;
    }

    private String getIconName(Entity e) {
        if (e instanceof Wolf)         return "wolf";
        if (e instanceof Elephant)     return "elephant";
        if (e instanceof Rabbit)       return "rabbit";
        if (e instanceof Fish)         return "fish";
        if (e instanceof Stone)        return "stone";
        if (e instanceof Alga)         return "alga";
        if (e instanceof MatureTree)   return "tree";
        if (e instanceof SeedlingTree) return "seedling";
        if (e instanceof Apple)        return "apple";
        if (e instanceof Grass)        return "grass";
        if (e instanceof Carnivore)    return "wolf";
        if (e instanceof Herbivore)    return "rabbit";
        return "grass";
    }

    private String getTypeLabel(Entity e) {
        if (e instanceof Wolf)         return "Apex Predator";
        if (e instanceof Elephant)     return "Mega Herbivore";
        if (e instanceof Rabbit)       return "Herbivore";
        if (e instanceof Fish)         return "Aquatic Animal";
        if (e instanceof Stone)        return "Obstacle";
        if (e instanceof Alga)         return "Aquatic Plant";
        if (e instanceof MatureTree)   return "Mature Tree";
        if (e instanceof SeedlingTree) return "Seedling";
        if (e instanceof Apple)        return "Apple";
        if (e instanceof Grass)        return "Plant";
        if (e instanceof Carnivore)    return "Carnivore";
        if (e instanceof Herbivore)    return "Herbivore";
        return "Producer";
    }

    public void draw(Graphics2D g2, Entity selectedEntity, int panelWidth, int panelHeight, Environment env) {
    	
    	if (selectedEntity == null || !selectedEntity.isAlive()) return;

        int x0 = panelWidth - SIDEBAR_WIDTH;
        int pad = 20;
        int contentW = SIDEBAR_WIDTH - pad * 2;

        g2.setColor(BG_PANEL);
        g2.fillRect(x0, 0, SIDEBAR_WIDTH, panelHeight);

        g2.setPaint(new GradientPaint(x0, 0, EntityPopup.getAccentColor(selectedEntity), x0, panelHeight, new Color(0, 0, 0, 0)));
        g2.setStroke(new BasicStroke(3f));
        g2.drawLine(x0, 0, x0, panelHeight);
        g2.setStroke(new BasicStroke(1f));

        int y = 20;
        y = drawHeader(g2, selectedEntity, x0 + pad, y, contentW);
        y += 14;

        y = drawInfoCard(g2, selectedEntity, x0 + pad, y, contentW, env);
        y += 14;

        if (selectedEntity instanceof Animal) {
            Animal a = (Animal) selectedEntity;

            y = drawSurvivalCard(g2, a, x0 + pad, y, contentW);
            y += 20;

            y = drawStrategyCard(g2, a, x0 + pad, y, contentW);
            y += 20;

            y = drawReproductionCard(g2, a, x0 + pad, y, contentW);
        }
        
        // Nút xóa entity
        deleteBtnW = contentW;
        deleteBtnH = 35;
        deleteBtnX = x0 + pad;
        deleteBtnY = y + 20;

        g2.setColor(new Color(180, 50, 50));
        g2.fillRoundRect(
                deleteBtnX,
                deleteBtnY,
                deleteBtnW,
                deleteBtnH,
                10,
                10);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
        g2.drawString(
                "DELETE ENTITY",
                deleteBtnX + 35,
                deleteBtnY + 22);

        g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
        g2.setColor(new Color(255, 71, 87, 180));
        g2.drawString("X  CLICK MAP TO CLOSE", x0 + 44, panelHeight - 30);
    }

    private int drawHeader(Graphics2D g2, Entity e, int x, int y, int w) {
        Color accent = EntityPopup.getAccentColor(e);
        int headerH = 80;

        g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 25));
        g2.fillRoundRect(x, y, w, headerH, 14, 14);

        BufferedImage icon = loadIcon(getIconName(e));
        int iconSize = 54;
        int iconX = x + w - iconSize - 4;
        int iconY = y + (headerH - iconSize) / 2;

        if (icon != null) {
            g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 50));
            g2.fillOval(iconX - 3, iconY - 3, iconSize + 6, iconSize + 6);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.drawImage(icon, iconX, iconY, iconSize, iconSize, null);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        }

        g2.setFont(new Font("Segoe UI", Font.BOLD, 22));
        g2.setColor(Color.WHITE);
        g2.drawString(e.getClass().getSimpleName().toUpperCase(), x + 8, y + 30);

        g2.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        g2.setColor(accent);
        g2.drawString(getTypeLabel(e), x + 8, y + 50);

        return y + headerH;
    }

    private int drawInfoCard(Graphics2D g2, Entity e, int x, int y, int w, Environment env) {
        boolean isAnimal = (e instanceof Animal);
        int cardH = isAnimal ? 115 : 90;
        g2.setColor(CARD_BG);
        g2.fillRoundRect(x, y, w, cardH, 15, 15);

        Font plain = new Font("Segoe UI", Font.PLAIN, 12);

        drawLabel(g2, "Pos: (" + (int) e.getX() + ", " + (int) e.getY() + ")", x + 12, y + 28, plain);
        drawLabel(g2, "Size: " + e.getSize() + " px",                           x + 12, y + 52, plain);

        if (isAnimal) {
            Animal a = (Animal) e;
            drawLabel(g2, "Spd: " + String.format("%.1f", a.getSpeed()), x + 115, y + 28, plain);
            drawLabel(g2, "Vis: " + (int) a.getVision(),                  x + 115, y + 52, plain);
        }

        String biomeName = "Meadow";
        if (env instanceof Map) {
            Map map = (Map) env;
            BufferedImage img = map.getMapImage();
            int ex = (int) e.getX(), ey = (int) e.getY();
            if (ex >= 0 && ex < img.getWidth() && ey >= 0 && ey < img.getHeight()) {
                Color c = new Color(img.getRGB(ex, ey));
                if (c.getBlue() > c.getGreen() && c.getBlue() > 150)       biomeName = "Lake";
                else if (c.getGreen() > c.getBlue() && c.getGreen() < 120) biomeName = "Forest";
                else                                                          biomeName = "Meadow";
            }
        }
     // Pos ở y + 28, Size ở y + 52 (cách nhau 24px). 
        // Đặt envY ở y + 76 để cách đều Size 24px.
        int envY = y + 76; 
        drawLabel(g2, "Env: " + biomeName, x + 12, envY, plain);

        return y + cardH;
    }

    private void drawLabel(Graphics2D g2, String text, int x, int y, Font font) {
        g2.setFont(font);
        g2.setColor(TEXT_SUB);
        g2.drawString(text, x, y);
    }

    private int drawSurvivalCard(Graphics2D g2, Animal a, int x, int y, int w) {
        int cardH = 155;
        g2.setColor(CARD_BG);
        g2.fillRoundRect(x, y, w, cardH, 15, 15);

        g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
        g2.setColor(TEXT_SUB);
        g2.drawString("SURVIVAL STATS", x + 15, y + 20);

        int barY = y + 32;
        drawModernBar(g2, x + 12, barY,      w - 24, "HP",     a.getHp(),     HP_START,     HP_END);
        drawModernBar(g2, x + 12, barY + 42, w - 24, "HUNGER", a.getHunger(), HUNGER_START, HUNGER_END);
        drawModernBar(g2, x + 12, barY + 84, w - 24, "THIRST", a.getThirst(), THIRST_START, THIRST_END);

        return y + cardH;
    }

    private int drawStrategyCard(Graphics2D g2, Animal a, int x, int y, int w) {
        int cardH = 65;
        g2.setColor(CARD_BG);
        g2.fillRoundRect(x, y, w, cardH, 15, 15);

        g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
        g2.setColor(TEXT_SUB);
        g2.drawString("CURRENT BEHAVIOR", x + 15, y + 22);

        String strategyName = "Idle";
        Color strColor = new Color(200, 200, 200);

        if (a.getCurrentStrategy() != null) {
            strategyName = a.getCurrentStrategy().getClass().getSimpleName().replace("Strategy", "");
            switch (strategyName) {
                case "Hunter":    strColor = new Color(255, 100, 100); break;
                case "FindWater": strColor = THIRST_START;             break;
                case "Scared":    strColor = new Color(255, 200, 50);  break;
                case "Passive":   strColor = HP_START;                 break;
                case "Agsreessive": strColor = new Color(17,7,2006); break;
                default:          strColor = TEXT_MAIN;                break;
            }
        }

        g2.setFont(new Font("Segoe UI", Font.BOLD, 17));
        g2.setColor(strColor);
        g2.drawString(strategyName.toUpperCase(), x + 15, y + 48);

        return y + cardH;
    }

    private void drawModernBar(Graphics2D g2, int x, int y, int w, String label, int val, Color start, Color end) {
        g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
        g2.setColor(TEXT_MAIN);
        g2.drawString(label, x, y + 11);

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        g2.setColor(TEXT_SUB);
        String pct = val + "%";
        int pctW = g2.getFontMetrics().stringWidth(pct);
        g2.drawString(pct, x + w - pctW, y + 11);

        int barX = x + 52;
        int barW = w - 52 - pctW - 6;
        int barY = y + 4;
        int barH = 7;

        g2.setColor(BAR_BG);
        g2.fillRoundRect(barX, barY, barW, barH, 4, 4);

        if (val > 0) {
            int filled = (int) (barW * (Math.max(0, Math.min(val, 100)) / 100.0));
            g2.setPaint(new GradientPaint(barX, barY, start, barX + filled, barY, end));
            g2.fillRoundRect(barX, barY, filled, barH, 4, 4);
            g2.setColor(new Color(255, 255, 255, 45));
            g2.fillRect(barX, barY, filled, 2);
        }
    }
    private int drawReproductionCard(Graphics2D g2, Animal a, int x, int y, int w) {
        int cardH = 70;

        g2.setColor(CARD_BG);
        g2.fillRoundRect(x, y, w, cardH, 15, 15);

        // Tiêu đề
        g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
        g2.setColor(TEXT_SUB);
        g2.drawString("REPRODUCTION", x + 15, y + 22);

        // Icon ADN
        g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        g2.setColor(Color.WHITE);
        g2.drawString("🧬", x + 15, y + 46);

        // Trạng thái sinh sản
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        if (a.hasBredThisSeason()) {
            g2.setColor(new Color(46, 213, 115));
            g2.drawString("Bred This Season: YES", x + 40, y + 45);
        } else {
            g2.setColor(TEXT_MAIN);
            g2.drawString("Bred This Season: NO", x + 40, y + 45);
        }

        // Đang sinh con
        if (a.isBirthing()) {
            g2.setColor(new Color(255, 200, 50));
            g2.drawString("Status: Giving Birth...", x + 40, y + 62);
        }

        return y + cardH;
    }
    public boolean handleMouseClick(MouseEvent e, Entity selectedEntity) {

        if (selectedEntity == null || !selectedEntity.isAlive()) {
            return false;
        }

        int mx = e.getX();
        int my = e.getY();

        if (mx >= deleteBtnX &&
            mx <= deleteBtnX + deleteBtnW &&
            my >= deleteBtnY &&
            my <= deleteBtnY + deleteBtnH) {

            selectedEntity.setAlive(false);
            return true;
        }

        return false;
    }
}
