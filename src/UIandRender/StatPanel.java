package UIandRender;

import java.awt.*;
import Entity.Entity;
import Entity.Animal.Animal;
import Entity.Animal.Carnivore;
import Entity.Animal.Herbivore;
import Entity.Plant.Tree;
import Entity.Plant.Grass;

public class StatPanel {
    public static final int SIDEBAR_WIDTH = 240; 
    
    private static final Color BG_PANEL      = new Color(25, 28, 35, 245); 
    private static final Color CARD_BG       = new Color(45, 50, 60, 180); 
    private static final Color TEXT_MAIN     = new Color(240, 240, 240);
    private static final Color TEXT_SUB      = new Color(160, 165, 175);
    private static final Color BAR_BG        = new Color(30, 32, 38);
    
    private static final Color HP_START      = new Color(46, 213, 115);
    private static final Color HP_END        = new Color(38, 166, 91);
    private static final Color HUNGER_START  = new Color(255, 165, 2);
    private static final Color HUNGER_END    = new Color(255, 127, 80);
    private static final Color THIRST_START  = new Color(30, 144, 255);
    private static final Color THIRST_END    = new Color(83, 82, 237);

    public void draw(Graphics2D g2, Entity selectedEntity, int panelWidth, int panelHeight) {
        if (selectedEntity == null || !selectedEntity.isAlive()) return;

        int x0 = panelWidth - SIDEBAR_WIDTH;
        int pad = 20;
        int contentW = SIDEBAR_WIDTH - pad * 2;

        g2.setColor(BG_PANEL);
        g2.fillRect(x0, 0, SIDEBAR_WIDTH, panelHeight);
        
        g2.setPaint(new GradientPaint(x0, 0, EntityPopup.getAccentColor(selectedEntity), x0, panelHeight, new Color(0,0,0,0)));
        g2.setStroke(new BasicStroke(3f));
        g2.drawLine(x0, 0, x0, panelHeight);

        int y = 30;
        drawHeader(g2, selectedEntity, x0 + pad, y, contentW);
        y += 85;

        y = drawInfoCard(g2, selectedEntity, x0 + pad, y, contentW);
        y += 20;

        if (selectedEntity instanceof Animal) {
            drawSurvivalCard(g2, (Animal) selectedEntity, x0 + pad, y, contentW);
        }

        g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
        g2.setColor(new Color(255, 71, 87, 180));
        g2.drawString("✕  CLICK MAP TO CLOSE", x0 + 45, panelHeight - 30);
    }

    private void drawHeader(Graphics2D g2, Entity e, int x, int y, int w) {
        Color accent = EntityPopup.getAccentColor(e);
        g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 50));
        g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 40));
        String icon = (e instanceof Carnivore) ? "🐺" : (e instanceof Herbivore) ? "🐇" : "🌿";
        g2.drawString(icon, x + w - 60, y + 50);

        g2.setFont(new Font("Segoe UI", Font.BOLD, 24));
        g2.setColor(Color.WHITE);
        g2.drawString(e.getClass().getSimpleName().toUpperCase(), x, y + 25);
        
        g2.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        g2.setColor(accent);
        String type = (e instanceof Carnivore) ? "Apex Predator" : (e instanceof Herbivore) ? "Herbivore" : "Producer";
        g2.drawString(type, x, y + 45);
    }

    private int drawInfoCard(Graphics2D g2, Entity e, int x, int y, int w) {
        int cardH = 85;
        g2.setColor(CARD_BG);
        g2.fillRoundRect(x, y, w, cardH, 15, 15);

        Font textFont = new Font("Segoe UI", Font.PLAIN, 12);
        Font iconFont = new Font("Segoe UI Emoji", Font.PLAIN, 13);
        
        // --- Cột 1: Dịch nhẹ sang trái ---
        drawIconLabel(g2, "📍", "Pos: (" + (int)e.getX() + "," + (int)e.getY() + ")", x + 12, y + 30, iconFont, textFont);
        drawIconLabel(g2, "📐", "Size: " + e.getSize() + " px", x + 12, y + 55, iconFont, textFont);
        
        // --- Cột 2: Đẩy hẳn sang phải (x + 115) để không bị đè ---
        if (e instanceof Animal) {
            Animal a = (Animal) e;
            drawIconLabel(g2, "⚡", "Spd: " + String.format("%.1f", a.getSpeed()), x + 115, y + 30, iconFont, textFont);
            drawIconLabel(g2, "👁", "Vis: " + (int)a.getVision(), x + 115, y + 55, iconFont, textFont);
        }
        
        return y + cardH;
    }

    private void drawIconLabel(Graphics2D g2, String icon, String label, int x, int y, Font iFont, Font tFont) {
        g2.setFont(iFont);
        g2.setColor(TEXT_MAIN);
        g2.drawString(icon, x, y);
        
        g2.setFont(tFont);
        g2.setColor(TEXT_SUB);
        g2.drawString(label, x + 24, y); // Khoảng cách 24px là vừa đẹp
    }

    private void drawSurvivalCard(Graphics2D g2, Animal a, int x, int y, int w) {
        int cardH = 190;
        g2.setColor(CARD_BG);
        g2.fillRoundRect(x, y, w, cardH, 15, 15);

        int barY = y + 35;
        drawModernBar(g2, x + 15, barY, w - 30, "HEALTH", "❤️", a.getHp(), 100, HP_START, HP_END);
        drawModernBar(g2, x + 15, barY + 55, w - 30, "HUNGER", "🍖", a.getHunger(), 100, HUNGER_START, HUNGER_END);
        drawModernBar(g2, x + 15, barY + 110, w - 30, "THIRST", "💧", a.getThirst(), 100, THIRST_START, THIRST_END);
    }

    private void drawModernBar(Graphics2D g2, int x, int y, int w, String label, String icon, int val, int max, Color start, Color end) {
        g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        g2.setColor(Color.WHITE);
        g2.drawString(icon, x, y - 8);
        
        g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
        g2.setColor(TEXT_MAIN);
        g2.drawString(label, x + 24, y - 8); 
        
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        g2.setColor(TEXT_SUB);
        g2.drawString(val + "%", x + w - 25, y - 8);

        g2.setColor(BAR_BG);
        g2.fillRoundRect(x, y, w, 8, 4, 4);

        if (val > 0) {
            int filledW = (int) (w * (Math.max(0, Math.min(val, 100)) / 100.0));
            GradientPaint gp = new GradientPaint(x, y, start, x + filledW, y, end);
            g2.setPaint(gp);
            g2.fillRoundRect(x, y, filledW, 8, 4, 4);
            g2.setColor(new Color(255, 255, 255, 40));
            g2.fillRect(x, y, filledW, 2);
        }
    }
}