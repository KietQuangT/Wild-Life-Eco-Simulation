package UIandRender;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.NoninvertibleTransformException;
import java.awt.geom.Point2D;
import java.util.List;
import Environment.*;
import Entity.*;
import Entity.Animal.Animal;
import Entity.Animal.Carnivore;
import Entity.Animal.Herbivore;
import Entity.Plant.Plant;

public class BasicRenderer extends JPanel implements IRenderer {

    // ─── Dữ liệu game ────────────────────────────────────────────────────────
    private Environment currentEnv;
    private List<Entity> currentEntities;

    // ─── Zoom / Pan ───────────────────────────────────────────────────────────
    private double zoomScale   = 1.0;
    private double panX        = 0.0;   // offset (pixel) sau khi zoom
    private double panY        = 0.0;
    private static final double ZOOM_MIN  = 0.3;
    private static final double ZOOM_MAX  = 5.0;
    private static final double ZOOM_STEP = 1.15;  // mỗi bước scroll nhân/chia

    // kéo chuột phải để pan
    private Point panDragStart = null;
    private double panXAtDrag, panYAtDrag;

    // ─── Click chọn entity ────────────────────────────────────────────────────
    private Entity selectedEntity = null;   // entity đang được chọn

    // ─── UI Controls ─────────────────────────────────────────────────────────
    private JButton continueButton;
    private JButton returnButton;
    private Runnable onPause;
    private Runnable onResume;
    private Runnable onReturnToMenu;

    // Nút zoom
    private JButton btnZoomIn;
    private JButton btnZoomOut;

    // ─── Sidebar ──────────────────────────────────────────────────────────────
    private static final int SIDEBAR_WIDTH = 220;
    private boolean sidebarVisible = false;

    // ─── Màu sắc UI ──────────────────────────────────────────────────────────
    private static final Color BG_DARK       = new Color(28, 32, 38, 220);
    private static final Color BG_PANEL      = new Color(35, 40, 50, 235);
    private static final Color ACCENT_WOLF   = new Color(220, 80,  80);
    private static final Color ACCENT_RABBIT = new Color(120, 200, 255);
    private static final Color ACCENT_PLANT  = new Color(100, 210, 120);
    private static final Color BAR_BG        = new Color(60,  65,  75);
    private static final Color BAR_HP        = new Color(80,  200, 120);
    private static final Color BAR_HUNGER    = new Color(230, 160,  50);
    private static final Color BAR_THIRST    = new Color(80,  160, 230);
    private static final Color TEXT_MAIN     = Color.WHITE;
    private static final Color TEXT_SUB      = new Color(180, 185, 195);
    private static final Color HIGHLIGHT_RING = new Color(255, 220, 50, 200);

    // ─── Constructor ─────────────────────────────────────────────────────────
    public BasicRenderer() {
        this.setLayout(null);

        // Nút menu (☰)
        JButton btnGear = new JButton("\u2261");
        btnGear.setFont(new Font("Arial", Font.BOLD, 24));
        btnGear.setBounds(10, 10, 50, 50);
        btnGear.setFocusPainted(false);
        btnGear.setContentAreaFilled(false);
        btnGear.setForeground(Color.WHITE);
        btnGear.addActionListener(e -> showPauseMenu());
        this.add(btnGear);

        // Nút Zoom In (+)
        btnZoomIn = makeZoomButton("+", 70, 10);
        btnZoomIn.addActionListener(e -> zoomAtCenter(ZOOM_STEP));
        this.add(btnZoomIn);

        // Nút Zoom Out (−)
        btnZoomOut = makeZoomButton("−", 120, 10);
        btnZoomOut.addActionListener(e -> zoomAtCenter(1.0 / ZOOM_STEP));
        this.add(btnZoomOut);

        // ── Mouse wheel → zoom quanh con trỏ ──────────────────────────────
        this.addMouseWheelListener(e -> {
            double factor = (e.getWheelRotation() < 0) ? ZOOM_STEP : 1.0 / ZOOM_STEP;
            zoomAt(e.getX(), e.getY(), factor);
        });

        // ── Mouse click ───────────────────────────────────────────────────
        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    // Bắt đầu kéo pan
                    panDragStart = e.getPoint();
                    panXAtDrag   = panX;
                    panYAtDrag   = panY;
                } else if (SwingUtilities.isLeftMouseButton(e)) {
                    handleLeftClick(e.getX(), e.getY());
                }
            }
            @Override
            public void mouseReleased(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) panDragStart = null;
            }
        });

        // ── Mouse drag (chuột phải) → pan ────────────────────────────────
        this.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (panDragStart != null && SwingUtilities.isRightMouseButton(e)) {
                    panX = panXAtDrag + (e.getX() - panDragStart.x);
                    panY = panYAtDrag + (e.getY() - panDragStart.y);
                    clampPan();
                    repaint();
                }
            }
        });
    }

    // ─── Setters từ Main ─────────────────────────────────────────────────────
    public void setPauseCallbacks(Runnable pause, Runnable resume) {
        this.onPause  = pause;
        this.onResume = resume;
    }
    public void setOnReturnToMenu(Runnable action) { this.onReturnToMenu = action; }

    // ─── IRenderer ───────────────────────────────────────────────────────────
    @Override public void drawMap(Environment env)         { this.currentEnv      = env; }
    @Override public void drawEntities(List<Entity> list)  { this.currentEntities = list; }
    @Override public void updateFrame()                    { this.repaint(); }

    // ─── Zoom helpers ────────────────────────────────────────────────────────
    /** Zoom quanh điểm trung tâm panel (dùng cho nút +/-). */
    private void zoomAtCenter(double factor) {
        zoomAt(getWidth() / 2.0, getHeight() / 2.0, factor);
    }

    /**
     * Zoom quanh điểm màn hình (sx, sy).
     * Giữ nguyên điểm world dưới con trỏ sau khi zoom.
     */
    private void zoomAt(double sx, double sy, double factor) {
        double newScale = Math.min(ZOOM_MAX, Math.max(ZOOM_MIN, zoomScale * factor));
        if (newScale == zoomScale) return;

        // Điểm world trước khi zoom
        double worldX = (sx - panX) / zoomScale;
        double worldY = (sy - panY) / zoomScale;

        zoomScale = newScale;

        // Điều chỉnh pan để điểm world đó vẫn nằm tại (sx, sy)
        panX = sx - worldX * zoomScale;
        panY = sy - worldY * zoomScale;

        clampPan();
        repaint();
    }

    /** Giới hạn pan để map không bị kéo ra ngoài viewport quá nhiều. */
    private void clampPan() {
        if (currentEnv == null) return;
        double mapW = currentEnv.getWidth()  * zoomScale;
        double mapH = currentEnv.getHeight() * zoomScale;
        int    w    = getWidth();
        int    h    = getHeight();
        int sidebar = sidebarVisible ? SIDEBAR_WIDTH : 0;
        int viewW   = w - sidebar;

        // Cho phép kéo tối đa một nửa map ra ngoài
        double maxPanX =  mapW * 0.5;
        double minPanX =  viewW - mapW * 0.5;
        double maxPanY =  mapH * 0.5;
        double minPanY =  h - mapH * 0.5;

        panX = Math.min(maxPanX, Math.max(minPanX, panX));
        panY = Math.min(maxPanY, Math.max(minPanY, panY));
    }

    // ─── Click chọn entity ────────────────────────────────────────────────────
    private void handleLeftClick(int screenX, int screenY) {
        if (currentEntities == null) return;

        // Chuyển tọa độ màn hình → tọa độ world
        double worldX = (screenX - panX) / zoomScale;
        double worldY = (screenY - panY) / zoomScale;

        Entity hit = null;
        double minDist = Double.MAX_VALUE;

        for (Entity e : currentEntities) {
            if (!e.isAlive()) continue;
            double dx   = worldX - e.getX();
            double dy   = worldY - e.getY();
            double dist = Math.sqrt(dx * dx + dy * dy);
            double r    = e.getSize() / 2.0 + 4; // vùng click rộng hơn tí
            if (dist <= r && dist < minDist) {
                minDist = dist;
                hit     = e;
            }
        }

        if (hit != null) {
            selectedEntity  = hit;
            sidebarVisible  = true;
        } else {
            selectedEntity  = null;
            sidebarVisible  = false;
        }
        repaint();
    }

    // ─── paintComponent ──────────────────────────────────────────────────────
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (currentEnv == null) return;

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,    RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING,       RenderingHints.VALUE_RENDER_QUALITY);

        // ── Áp dụng transform zoom/pan ───────────────────────────────────
        AffineTransform saved = g2.getTransform();
        g2.translate(panX, panY);
        g2.scale(zoomScale, zoomScale);

        // 1. Vẽ map
        if (currentEnv instanceof Map) {
            g2.drawImage(((Map) currentEnv).getMapImage(), 0, 0, null);
        }

        // 2. Vẽ highlight vòng entity đang chọn
        if (selectedEntity != null && selectedEntity.isAlive()) {
            int sx = (int) selectedEntity.getX();
            int sy = (int) selectedEntity.getY();
            int sr = selectedEntity.getSize() / 2 + 5;
            g2.setColor(HIGHLIGHT_RING);
            g2.setStroke(new BasicStroke(2.5f));
            g2.drawOval(sx - sr, sy - sr, sr * 2, sr * 2);
            g2.setStroke(new BasicStroke(1f));
        }

        // 3. Vẽ entities
        if (currentEntities != null) {
            for (Entity e : currentEntities) {
                if (!e.isAlive()) continue;
                int ex  = (int) e.getX();
                int ey  = (int) e.getY();
                int sz  = e.getSize();
                int r   = sz / 2;

                g2.setColor(e.getColor());
                if      (e instanceof Herbivore) g2.fillOval(ex - r, ey - r, sz, sz);
                else if (e instanceof Carnivore) g2.fillRect(ex - r, ey - r, sz, sz);
                else if (e instanceof Plant)     g2.fillOval(ex - r, ey - r, sz, sz);
            }
        }

        // ── Khôi phục transform ──────────────────────────────────────────
        g2.setTransform(saved);

        // 4. Vẽ popup tooltip (tọa độ màn hình, không bị ảnh hưởng zoom)
        drawPopupTooltip(g2);

        // 5. Vẽ sidebar
        if (sidebarVisible && selectedEntity != null) drawSidebar(g2);

        // 6. Clock
        drawClock(g2);
    }

    // ─── Popup tooltip nhỏ gần entity ────────────────────────────────────────
    private void drawPopupTooltip(Graphics2D g2) {
        if (selectedEntity == null || !selectedEntity.isAlive()) return;

        // Tọa độ màn hình của entity
        double sx = selectedEntity.getX() * zoomScale + panX;
        double sy = selectedEntity.getY() * zoomScale + panY;
        int r     = (int) (selectedEntity.getSize() / 2.0 * zoomScale) + 6;

        String label = getEntityLabel(selectedEntity);

        g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
        FontMetrics fm = g2.getFontMetrics();
        int tw = fm.stringWidth(label) + 16;
        int th = fm.getHeight() + 8;

        int tx = (int) sx - tw / 2;
        int ty = (int) sy - r - th - 4;
        // Đừng để popup chạy ra ngoài màn hình
        tx = Math.max(4, Math.min(getWidth() - tw - 4, tx));
        ty = Math.max(4, ty);

        // Nền popup
        g2.setColor(BG_DARK);
        g2.fillRoundRect(tx, ty, tw, th, 10, 10);
        g2.setColor(getAccentColor(selectedEntity));
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(tx, ty, tw, th, 10, 10);
        g2.setStroke(new BasicStroke(1f));

        // Chữ
        g2.setColor(TEXT_MAIN);
        g2.drawString(label, tx + 8, ty + fm.getAscent() + 4);
    }

    // ─── Sidebar bên phải ────────────────────────────────────────────────────
    private void drawSidebar(Graphics2D g2) {
        if (selectedEntity == null || !selectedEntity.isAlive()) {
            sidebarVisible = false;
            return;
        }

        int h   = getHeight();
        int x0  = getWidth() - SIDEBAR_WIDTH;

        // Nền sidebar
        g2.setColor(BG_PANEL);
        g2.fillRoundRect(x0, 0, SIDEBAR_WIDTH, h, 0, 0);
        g2.setColor(getAccentColor(selectedEntity).darker());
        g2.setStroke(new BasicStroke(2f));
        g2.drawLine(x0, 0, x0, h);
        g2.setStroke(new BasicStroke(1f));

        int y = 20;
        int pad = 16;
        int contentW = SIDEBAR_WIDTH - pad * 2;

        // ── Loài & icon ──────────────────────────────────────────────────
        String typeName = getEntityTypeName(selectedEntity);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 17));
        g2.setColor(getAccentColor(selectedEntity));
        g2.drawString(typeName, x0 + pad, y + 20);
        y += 36;

        // Đường kẻ phân cách
        g2.setColor(new Color(80, 88, 100));
        g2.drawLine(x0 + pad, y, x0 + SIDEBAR_WIDTH - pad, y);
        y += 14;

        // ── Vị trí ───────────────────────────────────────────────────────
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        g2.setColor(TEXT_SUB);
        String pos = String.format("Position  (%.0f, %.0f)",
                selectedEntity.getX(), selectedEntity.getY());
        g2.drawString(pos, x0 + pad, y);
        y += 20;

        String sizeStr = "Size  " + selectedEntity.getSize() + " px";
        g2.drawString(sizeStr, x0 + pad, y);
        y += 26;

        // ── Thống kê Animal ──────────────────────────────────────────────
        if (selectedEntity instanceof Animal) {
            Animal a = (Animal) selectedEntity;

            // Speed
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g2.setColor(TEXT_SUB);
            g2.drawString(String.format("Speed  %.2f", a.getSpeed()), x0 + pad, y);
            y += 20;

            // Vision
            g2.drawString(String.format("Vision  %.0f px", a.getVision()), x0 + pad, y);
            y += 20;

            // Strategy
            String strat = a.getCurrentStrategy() == null ? "—"
                    : a.getCurrentStrategy().getClass().getSimpleName()
                              .replace("Strategy", "");
            g2.drawString("Strategy  " + strat, x0 + pad, y);
            y += 28;

            // ── Thanh HP ─────────────────────────────────────────────────
            y = drawStatBar(g2, x0 + pad, y, contentW, "HP",
                    a.getHp(), 100, BAR_HP);

            // ── Thanh Hunger ─────────────────────────────────────────────
            y = drawStatBar(g2, x0 + pad, y, contentW, "Hunger",
                    a.getHunger(), 100, BAR_HUNGER);

            // ── Thanh Thirst ─────────────────────────────────────────────
            y = drawStatBar(g2, x0 + pad, y, contentW, "Thirst",
                    a.getThirst(), 100, BAR_THIRST);

            y += 10;

            // Buff biome
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            g2.setColor(TEXT_SUB);
            g2.drawString(String.format("Buff Forest  ×%.2f", a.getBuffForest()), x0 + pad, y);
            y += 16;
            g2.drawString(String.format("Buff Lake    ×%.2f", a.getBuffLake()),   x0 + pad, y);
        } else {
            // Thực vật
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g2.setColor(TEXT_SUB);
            g2.drawString("Type  Plant / static", x0 + pad, y);
        }

        // ── Nút đóng (×) ─────────────────────────────────────────────────
        g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        g2.setColor(new Color(180, 80, 80));
        g2.drawString("✕  Close", x0 + pad, getHeight() - 20);

        // Vùng click đóng sidebar — dùng MouseListener đã đăng ký,
        // xử lý trong handleLeftClick: click vào vùng "✕" đóng sidebar
    }

    /**
     * Vẽ thanh stat có label + giá trị + thanh màu.
     * @return y mới sau khi vẽ xong
     */
    private int drawStatBar(Graphics2D g2, int x, int y,
                            int w, String label, int value, int maxVal, Color barColor) {
        int barH = 10;
        int labelH = 15;

        // Label + số
        g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
        g2.setColor(TEXT_MAIN);
        g2.drawString(label, x, y + labelH - 2);
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        g2.setColor(TEXT_SUB);
        g2.drawString(value + " / " + maxVal, x + w - 45, y + labelH - 2);
        y += labelH + 2;

        // Nền thanh
        g2.setColor(BAR_BG);
        g2.fillRoundRect(x, y, w, barH, barH, barH);

        // Thanh giá trị
        int filled = (int) Math.round((double) Math.max(0, Math.min(value, maxVal)) / maxVal * w);
        if (filled > 0) {
            g2.setColor(barColor);
            g2.fillRoundRect(x, y, filled, barH, barH, barH);
        }

        y += barH + 12;
        return y;
    }

    // ─── Clock UI ────────────────────────────────────────────────────────────
    private void drawClock(Graphics2D g2) {
        if (currentEnv == null || currentEnv.getClock() == null) return;
        String timeStr = currentEnv.getClock().getTimeString();
        g2.setFont(new Font("Segoe UI", Font.BOLD, 18));
        int xUI = 20, yUI = getHeight() - 30;
        g2.setColor(new Color(0, 0, 0, 110));
        g2.fillRoundRect(xUI - 10, yUI - 25, 210, 35, 15, 15);
        g2.setColor(Color.WHITE);
        g2.drawString(timeStr, xUI, yUI);
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────
    private String getEntityLabel(Entity e) {
        if (e instanceof Carnivore) return "🐺 Wolf";
        if (e instanceof Herbivore) return "🐇 Rabbit";
        return "🌿 Plant";
    }

    private String getEntityTypeName(Entity e) {
        if (e instanceof Carnivore) return "Wolf  (Carnivore)";
        if (e instanceof Herbivore) return "Rabbit  (Herbivore)";
        return "Plant";
    }

    private Color getAccentColor(Entity e) {
        if (e instanceof Carnivore) return ACCENT_WOLF;
        if (e instanceof Herbivore) return ACCENT_RABBIT;
        return ACCENT_PLANT;
    }

    private JButton makeZoomButton(String text, int x, int y) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.BOLD, 20));
        btn.setBounds(x, y, 44, 44);
        btn.setFocusPainted(false);
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(50, 55, 65));
        btn.setBorder(BorderFactory.createLineBorder(new Color(90, 95, 110), 1));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // ─── Pause menu (giữ nguyên như cũ) ──────────────────────────────────────
    private void showPauseMenu() {
        if (onPause != null) onPause.run();

        Window parentWindow = SwingUtilities.getWindowAncestor(this);
        JDialog pauseDialog = new JDialog(parentWindow, "Options", Dialog.ModalityType.APPLICATION_MODAL);
        pauseDialog.setUndecorated(true);
        pauseDialog.setSize(300, 250);
        pauseDialog.setLocationRelativeTo(this);

        JPanel bg = new JPanel();
        bg.setBackground(new Color(40, 44, 52));
        bg.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 2));
        bg.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 20, 10, 20);
        gbc.gridx = 0;
        gbc.fill  = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("GAME PAUSED", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        gbc.gridy = 0; bg.add(title, gbc);

        continueButton = new JButton("Continue");
        styleButton(continueButton, new Color(76, 175, 80));
        gbc.gridy = 1; bg.add(continueButton, gbc);

        returnButton = new JButton("Return to Menu");
        styleButton(returnButton, new Color(244, 67, 54));
        gbc.gridy = 2; bg.add(returnButton, gbc);

        continueButton.addActionListener(e -> {
            pauseDialog.dispose();
            if (onResume != null) onResume.run();
        });
        returnButton.addActionListener(e -> {
            pauseDialog.dispose();
            if (onReturnToMenu != null) onReturnToMenu.run();
        });

        pauseDialog.setContentPane(bg);
        pauseDialog.setVisible(true);
    }

    private void styleButton(JButton btn, Color bg) {
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
}