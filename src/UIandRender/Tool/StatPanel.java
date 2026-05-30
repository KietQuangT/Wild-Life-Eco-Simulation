package UIandRender.Tool;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;

import Entity.Entity;
import Entity.Animal.Animal;
import Entity.Animal.Carnivore.Carnivore;
import Entity.Animal.Herbivore.Herbivore;
import Environment.Environment; 
import Environment.Map; 
import java.awt.event.MouseEvent;



public class StatPanel {
	private int deleteBtnX;
	private int deleteBtnY;
	private int deleteBtnW;
	private int deleteBtnH;
	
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

    public void draw(Graphics2D g2, Entity selectedEntity, int panelWidth, int panelHeight, Environment env) {
    	
    	if (selectedEntity == null || !selectedEntity.isAlive()) return;

        int x0 = panelWidth - SIDEBAR_WIDTH;
        int pad = 20;
        int contentW = SIDEBAR_WIDTH - pad * 2;

        // Vẽ nền
        g2.setColor(BG_PANEL);
        g2.fillRect(x0, 0, SIDEBAR_WIDTH, panelHeight);
        
        // Vẽ viền trái gradient
        g2.setPaint(new GradientPaint(x0, 0, EntityPopup.getAccentColor(selectedEntity), x0, panelHeight, new Color(0,0,0,0)));
        g2.setStroke(new BasicStroke(3f));
        g2.drawLine(x0, 0, x0, panelHeight);

        // Quản lý trục Y để xếp các thẻ từ trên xuống
        int y = 30;
        drawHeader(g2, selectedEntity, x0 + pad, y, contentW);
        y += 85;

        // Thẻ Info (Vị trí, Kích thước, Môi trường)
        y = drawInfoCard(g2, selectedEntity, x0 + pad, y, contentW, env);
        y += 20;

        // CÁC THẺ DÀNH RIÊNG CHO ĐỘNG VẬT (Thanh sinh tồn & Chiến thuật)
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

        // Nút tắt
        g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
        g2.setColor(new Color(255, 71, 87, 180));
        g2.drawString("X  CLICK MAP TO CLOSE", x0 + 44, panelHeight - 30); 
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

    private int drawInfoCard(Graphics2D g2, Entity e, int x, int y, int w, Environment env) {
        int cardH = 110; 
        g2.setColor(CARD_BG);
        g2.fillRoundRect(x, y, w, cardH, 15, 15);

        Font textFont = new Font("Segoe UI", Font.PLAIN, 12);
        Font iconFont = new Font("Segoe UI Emoji", Font.PLAIN, 13);
        
        drawIconLabel(g2, "📍", "Pos: (" + (int)e.getX() + "," + (int)e.getY() + ")", x + 12, y + 30, iconFont, textFont);
        drawIconLabel(g2, "📐", "Size: " + e.getSize() + " px", x + 12, y + 55, iconFont, textFont);
        
        if (e instanceof Animal) {
            Animal a = (Animal) e;
            drawIconLabel(g2, "⚡", "Spd: " + String.format("%.1f", a.getSpeed()), x + 115, y + 30, iconFont, textFont);
            drawIconLabel(g2, "👁", "Vis: " + (int)a.getVision(), x + 115, y + 55, iconFont, textFont);
        }
        
        String biomeName = "Đồng cỏ"; 
        if (env instanceof Map) {
            Map map = (Map) env;
            java.awt.image.BufferedImage img = map.getMapImage();
            int ex = (int) e.getX();
            int ey = (int) e.getY();
            
            if (ex >= 0 && ex < img.getWidth() && ey >= 0 && ey < img.getHeight()) {
                int rgb = img.getRGB(ex, ey);
                Color c = new Color(rgb);
                
                if (c.getBlue() > c.getGreen() && c.getBlue() > 150) {
                    biomeName = "Lake";     
                } else if (c.getGreen() > c.getBlue() && c.getGreen() < 120) {
                    biomeName = "Forest";   
                } else {
                    biomeName = "Meadow";  
                }
            }
        }
        drawIconLabel(g2, "🌍", "Env: " + biomeName, x + 12, y + 82, iconFont, textFont);
        
        return y + cardH;
    }

    // CẬP NHẬT: Trả về int thay vì void để tính tọa độ y cho thẻ tiếp theo
    private int drawSurvivalCard(Graphics2D g2, Animal a, int x, int y, int w) {
        int cardH = 190;
        g2.setColor(CARD_BG);
        g2.fillRoundRect(x, y, w, cardH, 15, 15);

        int barY = y + 35;
        drawModernBar(g2, x + 15, barY, w - 30, "HEALTH", "❤️", a.getHp(), 100, HP_START, HP_END);
        drawModernBar(g2, x + 15, barY + 55, w - 30, "HUNGER", "🍖", a.getHunger(), 100, HUNGER_START, HUNGER_END);
        drawModernBar(g2, x + 15, barY + 110, w - 30, "THIRST", "💧", a.getThirst(), 100, THIRST_START, THIRST_END);
        
        return y + cardH; 
    }

    // THÊM MỚI: Bảng hiển thị Strategy hiện tại
    private int drawStrategyCard(Graphics2D g2, Animal a, int x, int y, int w) {
        int cardH = 75;
        g2.setColor(CARD_BG);
        g2.fillRoundRect(x, y, w, cardH, 15, 15);

        // Tiêu đề thẻ
        g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
        g2.setColor(TEXT_SUB);
        g2.drawString("CURRENT BEHAVIOR", x + 15, y + 25);

        // Lấy tên Strategy hiện tại (vd: "FindWaterStrategy" -> Cắt chữ "Strategy" đi cho gọn)
        String strategyName = "Idle";
        String icon = "💤";
        Color strColor = new Color(200, 200, 200);

        if (a.getCurrentStrategy() != null) {
            String fullName = a.getCurrentStrategy().getClass().getSimpleName();
            strategyName = fullName.replace("Strategy", ""); 
            
            // Gắn icon và màu sắc cho các trạng thái quen thuộc
            switch (strategyName) {
                case "Hunter":
                    icon = "⚔️"; strColor = new Color(255, 100, 100); break;
                case "FindWater":
                    icon = "💧"; strColor = THIRST_START; break;
                case "Scared":
                    icon = "⚠️"; strColor = new Color(255, 200, 50); break;
                case "Passive":
                    icon = "🌿"; strColor = HP_START; break;
                default:
                    icon = "🧠"; strColor = TEXT_MAIN; break;
            }
        }

        // In icon và tên Strategy
        g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        g2.setColor(strColor);
        g2.drawString(icon, x + 15, y + 55);

        g2.setFont(new Font("Segoe UI", Font.BOLD, 18));
        g2.drawString(strategyName.toUpperCase(), x + 42, y + 53);

        return y + cardH;
    }

    private void drawIconLabel(Graphics2D g2, String icon, String label, int x, int y, Font iFont, Font tFont) {
        g2.setFont(iFont);
        g2.setColor(TEXT_MAIN);
        g2.drawString(icon, x, y);
        
        g2.setFont(tFont);
        g2.setColor(TEXT_SUB);
        g2.drawString(label, x + 24, y); 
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