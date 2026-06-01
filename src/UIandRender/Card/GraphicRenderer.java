package UIandRender.Card;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dialog;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.AffineTransform;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import Entity.Entity;
import Entity.Animal.Animal;
import Entity.Obtacle.Stone;
import Entity.Plant.SeedlingTree;
import Environment.Environment;
import Environment.Map;
import SimulationEngine.SimulationEngine;
import UIandRender.Tool.EntityPopup;
import UIandRender.Tool.SpawnToolbar;
import UIandRender.Tool.SpawnToolbar.Mode;
import UIandRender.Tool.StatPanel;
import UIandRender.Tool.ZoomCamera;

public class GraphicRenderer extends JPanel implements IRenderer {
    private static final Color HIGHLIGHT_RING = new Color(255, 220, 50, 200);
 // Kích thước chuẩn cho game Retro (16x16 pixel)
    private Environment currentEnv;
    private List<Entity> currentEntities;
    private boolean showVision = true;

    private final ZoomCamera camera = new ZoomCamera();
    private final StatPanel statPanel = new StatPanel();
    private final EntityPopup popup = new EntityPopup();
    private final List<EntityVisualRenderer> entityRenderers = createEntityRenderers();

    private Point panDragStart = null;
    private Entity selectedEntity = null;
    private boolean sidebarVisible = false;

    private boolean isDragging = false;
    private Entity savedSelectedEntity = null;
    private boolean savedSidebarVisible = false;

    private JButton continueButton;
    private JButton returnButton;
    private Runnable onPause;
    private Runnable onResume;
    private Runnable onReturnToMenu;
    private JButton btnZoomIn;
    private JButton btnZoomOut;

    private SpawnToolbar spawnToolbar;
    private SimulationEngine engine;
    private Runnable onSwitchRenderer;
 // ==========================================
    // KHAI BÁO BIẾN DÙNG CHO MAP TEXTURE
    // ==========================================
    private java.awt.image.BufferedImage texturedMap = null; // Bản đồ sau khi đã lót gạch
    private static final int TILE_SIZE = 16; // Kích thước 1 ô gạch (Bá	c có thể chỉnh 32 hoặc 64 tùy ý)
    // Hằng số định danh địa hình
    private static final int TERRAIN_WATER = 0;
    private static final int TERRAIN_LAND = 1;
    private static final int TERRAIN_FOREST = 2; 
    
    private java.awt.image.BufferedImage[] forestTiles = new java.awt.image.BufferedImage[6];
    private java.awt.image.BufferedImage[] landTiles = new java.awt.image.BufferedImage[6];
    private java.awt.image.BufferedImage[] waterTiles = new java.awt.image.BufferedImage[4];
    
    private java.awt.image.BufferedImage[] forestLandTiles = new java.awt.image.BufferedImage[12];
    private java.awt.image.BufferedImage[] lakeLandTiles = new java.awt.image.BufferedImage[12];
    private java.awt.image.BufferedImage[] forestLakeTiles = new java.awt.image.BufferedImage[12];
    public void setOnSwitchRenderer(Runnable action) { 
        this.onSwitchRenderer = action; 
    }
    public GraphicRenderer() {
        this.setLayout(null);
        initTiles();
        // Nút Menu (☰)
        JButton btnGear = new JButton("\u2261");
        btnGear.setFont(new Font("Arial", Font.BOLD, 24));
        btnGear.setBounds(10, 10, 50, 50);
        btnGear.setFocusPainted(false);
        btnGear.setContentAreaFilled(false);
        btnGear.setForeground(Color.WHITE);
        btnGear.addActionListener(e -> showPauseMenu());
        this.add(btnGear);
        int startX = 10;
        int btnSize = 50;
        int gap = 8;
        // 2. Nút Zoom In (+)
        startX += btnSize + gap; // X = 68
        btnZoomIn = makeToolbarButton("+", startX, 10);
        btnZoomIn.addActionListener(e -> smartZoom(ZoomCamera.ZOOM_STEP));
        this.add(btnZoomIn);

        // 3. Nút Zoom Out (−)
        startX += btnSize + gap; // X = 126
        btnZoomOut = makeToolbarButton("−", startX, 10);
        btnZoomOut.addActionListener(e -> smartZoom(1.0 / ZoomCamera.ZOOM_STEP));
        this.add(btnZoomOut);

        // 4. Spawn Toolbar (mầm cây + đá)
        startX += btnSize + gap; // X = 184
        spawnToolbar = new SpawnToolbar();
        spawnToolbar.setBounds(startX, 8, 108, 50); // Chiều rộng 108
        spawnToolbar.setOnModeChanged(mode -> {
            setCursor(mode != Mode.NONE
                    ? Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR)
                    : Cursor.getDefaultCursor());
            repaint();
        });
        this.add(spawnToolbar);

        // 5. THÊM NÚT ĐỔI RENDERER (🎨) VỀ BASIC
        startX += 108 + gap; // X = 300
        JButton btnSwitch = makeToolbarButton("🎨", startX, 10);
        btnSwitch.setToolTipText("Chuyển về Basic Renderer");
        btnSwitch.addActionListener(e -> {
            if (onSwitchRenderer != null) {
                onSwitchRenderer.run();
            }
        });
        this.add(btnSwitch);

        // Xử lý Zoom bằng con lăn chuột
        this.addMouseWheelListener(e -> {
            double factor = (e.getWheelRotation() < 0) ? ZoomCamera.ZOOM_STEP : 1.0 / ZoomCamera.ZOOM_STEP;
            camera.zoomAt(e.getX(), e.getY(), factor, currentEnv, getWidth(), getHeight(), sidebarVisible);
            repaint();
        });

        // Xử lý Click và Nhấn giữ chuột
     // Xử lý Click và Nhấn giữ chuột
        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                
                // =======================================================
                // THÊM ĐOẠN NÀY ĐỂ BẮT SỰ KIỆN NÚT DELETE BÊN GRAPHIC 👇
                // =======================================================
                if (SwingUtilities.isLeftMouseButton(e)
                        && sidebarVisible
                        && selectedEntity != null) {

                    if (statPanel.handleMouseClick(e, selectedEntity)) {
                        selectedEntity = null;
                        sidebarVisible = false;
                        repaint();
                        return; // Bấm trúng thì thoát luôn, không chạy xuống dưới nữa
                    }
                }
                // =======================================================

                if (SwingUtilities.isLeftMouseButton(e)) {
                    panDragStart = e.getPoint();
                    isDragging = false;
                } else if (SwingUtilities.isRightMouseButton(e)) {
                    if (spawnToolbar.getActiveMode() != Mode.NONE) {
                        handleSpawnClick(e.getX(), e.getY());
                    } else {
                        savedSelectedEntity = selectedEntity;
                        savedSidebarVisible = sidebarVisible;
                        Entity hit = findEntityAt(e.getX(), e.getY());
                        if (hit != null) {
                            selectedEntity = hit;
                            sidebarVisible = true;
                            repaint();
                        }
                    }
                }
            }

            // ... (Phần mouseReleased bên dưới giữ nguyên) ...

            @Override
            public void mouseReleased(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    panDragStart = null;
                    if (!isDragging) {
                        handleLeftClick(e.getX(), e.getY());
                    }
                    isDragging = false;
                } else if (SwingUtilities.isRightMouseButton(e)) {
                    if (spawnToolbar.getActiveMode() == Mode.NONE) {
                        selectedEntity = savedSelectedEntity;
                        sidebarVisible = savedSidebarVisible;
                        repaint();
                    }
                }
            }
        });

        // Xử lý kéo Map
        this.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (panDragStart != null && SwingUtilities.isLeftMouseButton(e)) {
                    isDragging = true;
                    double dx = e.getX() - panDragStart.x;
                    double dy = e.getY() - panDragStart.y;
                    camera.panBy(dx, dy, currentEnv, getWidth(), getHeight(), sidebarVisible);
                    panDragStart = e.getPoint();
                    repaint();
                }
            }
        });

        this.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                if (currentEnv != null) {
                    camera.clampPan(currentEnv, getWidth(), getHeight(), sidebarVisible);
                    repaint();
                }
            }
        });
    }

    @Override
    public void drawMap(Environment env) {
    	if (this.currentEnv != env && env instanceof Map) {
            buildTexturedMap((Map) env);
        }
        this.currentEnv = env;
    }

    @Override
    public void drawEntities(List<Entity> list) {
        this.currentEntities = list;
    }

    @Override
    public void updateFrame() {
        this.repaint();
    }

    public void setPauseCallbacks(Runnable pause, Runnable resume) {
        this.onPause = pause;
        this.onResume = resume;
    }

    public void setOnReturnToMenu(Runnable action) {
        this.onReturnToMenu = action;
    }

    public void setEngine(SimulationEngine engine) {
        this.engine = engine;
    }

    private List<EntityVisualRenderer> createEntityRenderers() {
        List<EntityVisualRenderer> renderers = new ArrayList<>();
        renderers.add(new PlantSpriteRenderer());
        renderers.add(new AppleRenderer());
        renderers.add(new AnimalSpriteRenderer());
        renderers.sort(Comparator.comparingInt(EntityVisualRenderer::getLayer));
        return renderers;
    }

    private EntityVisualRenderer findRenderer(Entity entity) {
        for (EntityVisualRenderer renderer : entityRenderers) {
            if (renderer.supports(entity)) {
                return renderer;
            }
        }
        return null;
    }

    private Entity findEntityAt(int screenX, int screenY) {
        if (currentEntities == null) {
            return null;
        }

        double worldX = (screenX - camera.getPanX()) / camera.getZoomScale();
        double worldY = (screenY - camera.getPanY()) / camera.getZoomScale();
        Entity hit = null;
        double minDist = Double.MAX_VALUE;

        for (Entity entity : currentEntities) {
            if (!entity.isAlive()) {
                continue;
            }

            double dx = worldX - entity.getX();
            double dy = worldY - entity.getY();
            double dist = Math.sqrt(dx * dx + dy * dy);
            if (dist <= getEntityVisualRadius(entity) + 4 && dist < minDist) {
                minDist = dist;
                hit = entity;
            }
        }
        return hit;
    }

    private int getEntityVisualRadius(Entity entity) {
        EntityVisualRenderer renderer = findRenderer(entity);
        if (renderer != null) {
            return renderer.getVisualRadius(entity);
        }
        return entity.getSize() / 2;
    }

    private void handleLeftClick(int screenX, int screenY) {
        if (sidebarVisible && screenX > getWidth() - StatPanel.SIDEBAR_WIDTH) {
            if (screenY > getHeight() - 40) {
                sidebarVisible = false;
                selectedEntity = null;
                repaint();
            }
            return;
        }

        Entity hit = findEntityAt(screenX, screenY);
        if (hit != null) {
            selectedEntity = hit;
            sidebarVisible = true;
        } else {
            selectedEntity = null;
            sidebarVisible = false;
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (currentEnv == null) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        AffineTransform saved = g2.getTransform();
        camera.applyTransform(g2);

        // =======================================
        // ĐỔI ĐOẠN VẼ MAP THÀNH THẾ NÀY 👇
        // =======================================
        
        if (texturedMap != null) {
            // Lệnh chuẩn: Chỉ vẽ thẳng ra, không co giãn
            g2.drawImage(texturedMap, 0, 0, null);
        } else if (currentEnv instanceof Map) {
            g2.drawImage(((Map) currentEnv).getMapImage(), 0, 0, null);
        }
        
        // ... (drawSelectedHighlight...)
        // =======================================

        drawSelectedHighlight(g2);
        // ... (Đoạn dưới giữ nguyên)
        drawEntityLayers(g2);

        g2.setTransform(saved);

        popup.draw(g2, selectedEntity, camera.getZoomScale(), camera.getPanX(), camera.getPanY(), getWidth());

        if (sidebarVisible && selectedEntity != null) {
            statPanel.draw(g2, selectedEntity, getWidth(), getHeight(), currentEnv);
        }

        drawClock(g2);

        if (spawnToolbar.getActiveMode() != Mode.NONE) {
            drawSpawnModeOverlay(g2);
        }
    }

    private void drawEntityLayers(Graphics2D g2) {
        if (currentEntities == null) {
            return;
        }

        List<RenderEntry> entries = new ArrayList<>();
        for (Entity entity : currentEntities) {
            if (!entity.isAlive()) {
                continue;
            }
            EntityVisualRenderer renderer = findRenderer(entity);
            if (renderer == null) {
                continue;
            }
            entries.add(new RenderEntry(entity, renderer, renderer.getLayer(entity, currentEnv),
                    renderer.getSortY(entity, currentEnv)));
        }

        entries.sort(Comparator
                .comparingInt((RenderEntry entry) -> entry.layer)
                .thenComparingDouble(entry -> entry.sortY));

        for (RenderEntry entry : entries) {
            if (showVision && entry.entity == selectedEntity && entry.entity instanceof Animal) {
                drawVisionOverlay(g2, (Animal) entry.entity);
            }

            entry.renderer.draw(g2, entry.entity, currentEnv);

            if (entry.entity instanceof Animal) {
                drawBirthingIndicator(g2, (Animal) entry.entity);
            }
        }
    }

    private void drawSelectedHighlight(Graphics2D g2) {
        if (selectedEntity == null || !selectedEntity.isAlive()) {
            return;
        }

        int sx = (int) Math.round(selectedEntity.getX());
        int sy = (int) Math.round(selectedEntity.getY());
        int sr = getEntityVisualRadius(selectedEntity) + 5;
        g2.setColor(HIGHLIGHT_RING);
        g2.setStroke(new BasicStroke(2.5f));
        g2.drawOval(sx - sr, sy - sr, sr * 2, sr * 2);
        g2.setStroke(new BasicStroke(1.0f));
    }

    private void drawVisionOverlay(Graphics2D g2, Animal animal) {
        int ex = (int) Math.round(animal.getX());
        int ey = (int) Math.round(animal.getY());
        int visionRadius = (int) animal.getVision();

        g2.setColor(new Color(0, 255, 255, 35));
        g2.fillOval(ex - visionRadius, ey - visionRadius, visionRadius * 2, visionRadius * 2);

        g2.setColor(new Color(0, 255, 255, 160));
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawOval(ex - visionRadius, ey - visionRadius, visionRadius * 2, visionRadius * 2);
        g2.setStroke(new BasicStroke(1.0f));
    }

    private void drawBirthingIndicator(Graphics2D g2, Animal animal) {
        if (!animal.isBirthing()) {
            return;
        }

        int ex = (int) Math.round(animal.getX());
        int ey = (int) Math.round(animal.getY());
        int visualRadius = getEntityVisualRadius(animal);
        
        g2.setFont(new Font("Segoe UI Emoji", Font.BOLD, 16));
        g2.setColor(new Color(255, 105, 180)); 
        
        String text = "+1 \uD83D\uDC96"; 
        
        java.awt.FontMetrics fm = g2.getFontMetrics();
        int textWidth = fm.stringWidth(text);
        
        // CHỖ NÀY ĐÂY: Thay - 10 thành - 30 (hoặc - 40) để đẩy nó lên cao hẳn trên đầu
        g2.drawString(text, ex - (textWidth / 2), ey - visualRadius - 30);
    }

    private void handleSpawnClick(int screenX, int screenY) {
        if (engine == null) {
            return;
        }

        double worldX = (screenX - camera.getPanX()) / camera.getZoomScale();
        double worldY = (screenY - camera.getPanY()) / camera.getZoomScale();

        Mode mode = spawnToolbar.getActiveMode();
        boolean ok;
        if (mode == Mode.SEEDLING) {
            ok = engine.spawnEntityAt(worldX, worldY,
                    (x, y) -> new SeedlingTree(x, y, engine.getEnvironment()), true);
        } else {
            ok = engine.spawnEntityAt(worldX, worldY,
                    (x, y) -> new Stone(x, y, engine.getEnvironment()), true);
        }
        spawnToolbar.flashFeedback(ok);
        repaint();
    }

    private void drawSpawnModeOverlay(Graphics2D g2) {
        Mode mode = spawnToolbar.getActiveMode();
        String label = (mode == Mode.SEEDLING)
                ? "\uD83C\uDF31  Spawn Mode: Mam Cay  |  Click phai de dat  |  Click nut de thoat"
                : "\uD83E\uDEA8  Spawn Mode: Da  |  Click phai de dat  |  Click nut de thoat";

        g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        int textW = g2.getFontMetrics().stringWidth(label);
        int barX = (getWidth() - textW) / 2 - 14;
        int barY = getHeight() - 70;
        g2.setColor(new Color(20, 20, 20, 170));
        g2.fillRoundRect(barX, barY, textW + 28, 30, 12, 12);
        g2.setColor(mode == Mode.SEEDLING ? new Color(100, 230, 120) : new Color(180, 180, 200));
        g2.drawString(label, barX + 14, barY + 20);
    }

    private void drawClock(Graphics2D g2) {
        if (currentEnv == null || currentEnv.getClock() == null) return;
        
        String timeStr = currentEnv.getClock().getTimeString();
        String seasonStr = "Season: " + currentEnv.getClock().getSeasonName(); // Gộp chuỗi để đo
        boolean isBreeding = currentEnv.getClock().isBreedingSeason();

        g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        // --- 1. DÙNG FONTMETRICS ĐỂ ĐO CHIỀU DÀI CHỮ ---
        java.awt.FontMetrics fm = g2.getFontMetrics();
        int timeWidth = fm.stringWidth(timeStr);
        int seasonWidth = fm.stringWidth(seasonStr);
        int maxTextWidth = Math.max(timeWidth, seasonWidth); // Lấy độ dài của dòng dài hơn

        // --- 2. TÍNH TOÁN KÍCH THƯỚC KHUNG BO KHÍT ---
        int paddingX = 12; // Căn lề trái/phải 12 pixel
        int boxWidth = maxTextWidth + paddingX * 2; // Khung tự động giãn theo chữ
        int boxHeight = 42; // Chiều cao cố định vừa khít 2 dòng cỡ 14

        int xUI = 20; 
        int yUI = getHeight() - 25; 

        // --- 3. VẼ KHUNG NỀN ÔM SÁT ---
        g2.setColor(new Color(0, 0, 0, 110));
        g2.fillRoundRect(xUI - paddingX, yUI - 34, boxWidth, boxHeight, 12, 12);

        // --- 4. VẼ CHỮ ---
        g2.setColor(Color.WHITE);
        g2.drawString(timeStr, xUI, yUI - 18);

        if (isBreeding) {
            g2.setColor(new Color(255, 130, 180)); // Mùa sinh sản (Hồng)
        } else {
            g2.setColor(new Color(135, 206, 235)); // Mùa bình thường (Xanh)
        }
        g2.drawString(seasonStr, xUI, yUI + 2);
    }


    private JButton makeToolbarButton(String text, int x, int y) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if (getModel().isPressed()) {
                    g2.setColor(new Color(70, 75, 85));
                } else {
                    g2.setColor(new Color(50, 55, 65));
                }

                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);

                g2.setColor(new Color(90, 95, 110));
                g2.setStroke(new BasicStroke(1.4f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);

                g2.setColor(Color.WHITE);
                g2.setFont(getFont());
                java.awt.FontMetrics fm = g2.getFontMetrics();
                int textX = (getWidth() - fm.stringWidth(text)) / 2;
                int textY = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();

                if (text.equals("\u2261")) {
                    textY -= 2;
                }

                g2.drawString(text, textX, textY);
                g2.dispose();
            }
        };

        btn.setFont(new Font("Segoe UI Emoji", Font.BOLD, 22));
        btn.setBounds(x, y, 50, 50);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void smartZoom(double factor) {
        if (selectedEntity != null && selectedEntity.isAlive()) {
            double screenX = selectedEntity.getX() * camera.getZoomScale() + camera.getPanX();
            double screenY = selectedEntity.getY() * camera.getZoomScale() + camera.getPanY();
            camera.zoomAt(screenX, screenY, factor, currentEnv, getWidth(), getHeight(), sidebarVisible);
        } else {
            camera.zoomAt(getWidth() / 2.0, getHeight() / 2.0, factor, currentEnv, getWidth(), getHeight(),
                    sidebarVisible);
        }
        repaint();
    }

    private void showPauseMenu() {
        if (onPause != null) {
            onPause.run();
        }

        Window parentWindow = SwingUtilities.getWindowAncestor(this);
        JDialog pauseDialog = new JDialog(parentWindow, "Options", Dialog.ModalityType.APPLICATION_MODAL);
        pauseDialog.setUndecorated(true);
        pauseDialog.setSize(300, 250);
        pauseDialog.setLocationRelativeTo(this);

        JPanel bg = new JPanel(new GridBagLayout());
        bg.setBackground(new Color(40, 44, 52));
        bg.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 2));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 20, 10, 20);
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("GAME PAUSED", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        gbc.gridy = 0;
        bg.add(title, gbc);

        continueButton = new JButton("Continue");
        styleButton(continueButton, new Color(76, 175, 80));
        gbc.gridy = 1;
        bg.add(continueButton, gbc);

        returnButton = new JButton("Return to Menu");
        styleButton(returnButton, new Color(244, 67, 54));
        gbc.gridy = 2;
        bg.add(returnButton, gbc);

        continueButton.addActionListener(e -> {
            pauseDialog.dispose();
            if (onResume != null) {
                onResume.run();
            }
        });
        returnButton.addActionListener(e -> {
            pauseDialog.dispose();
            if (onReturnToMenu != null) {
                onReturnToMenu.run();
            }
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

    private static class RenderEntry {
        private final Entity entity;
        private final EntityVisualRenderer renderer;
        private final int layer;
        private final double sortY;

        private RenderEntry(Entity entity, EntityVisualRenderer renderer, int layer, double sortY) {
            this.entity = entity;
            this.renderer = renderer;
            this.layer = layer;
            this.sortY = sortY;
        }
    }
 // Hàm 1: Đọc ảnh an toàn (giống hệt bên StatPanel của bác)
 // Hàm Đọc ảnh và Tự động thu phóng (Resize) về 16x16
    private java.awt.image.BufferedImage loadTileIcon(String name) {
        java.awt.image.BufferedImage img = null;
        try {
            java.io.InputStream is = getClass().getResourceAsStream("/map/" + name + ".png");
            if (is != null) { img = javax.imageio.ImageIO.read(is); is.close(); }
            if (img == null) {
                java.io.File f = new java.io.File("bin/map/" + name + ".png");
                if (f.exists()) img = javax.imageio.ImageIO.read(f);
            }
            if (img == null) {
                java.io.File f = new java.io.File("map/" + name + ".png");
                if (f.exists()) img = javax.imageio.ImageIO.read(f);
            }
        } catch (Exception ex) {}

        if (img == null) {
            System.err.println("❌ LỖI: Không tìm thấy ảnh " + name + ".png");
        }
        // Chỉ trả về ảnh gốc, không dùng getScaledInstance nữa!
        return img; 
    }

    // Hàm 2: Tải 9 tấm ảnh vào bộ nhớ RAM
    private void initTiles() {
        // Load Base Tiles
        for (int i = 0; i < forestTiles.length; i++) forestTiles[i] = loadTileIcon("FOREST" + (i + 1));
        for (int i = 0; i < landTiles.length; i++) landTiles[i] = loadTileIcon("LAND" + (i + 1));
        for (int i = 0; i < waterTiles.length; i++) waterTiles[i] = loadTileIcon("WATER" + (i + 1));

        // Load Connection Tiles (Giả sử bạn để trong thư mục map/connection/...)
        for (int i = 0; i < 12; i++) {
            forestLandTiles[i] = loadTileIcon("connection/FORESTLAND" + (i + 1));
            lakeLandTiles[i] = loadTileIcon("connection/LAKELAND" + (i + 1));
            forestLakeTiles[i] = loadTileIcon("connection/FORESTLAKE" + (i + 1));
        }
    }
    private void buildTexturedMap(Map map) {
        java.awt.image.BufferedImage baseMap = map.getMapImage();
        int w = baseMap.getWidth();
        int h = baseMap.getHeight();
        
        texturedMap = new java.awt.image.BufferedImage(w, h, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = texturedMap.createGraphics();

        int cols = w / TILE_SIZE;
        int rows = h / TILE_SIZE;
        int[][] terrainGrid = new int[cols][rows];

        // =========================================================
        // LỚP 1: XÁC ĐỊNH LOẠI ĐỊA HÌNH VÀ VẼ NỀN (BASE TILES)
        // =========================================================
        for (int cy = 0; cy < rows; cy++) {
            for (int cx = 0; cx < cols; cx++) { 
                int px = cx * TILE_SIZE;
                int py = cy * TILE_SIZE;
                
                // Lấy màu tâm ô để xác định địa hình
                Color c = new Color(baseMap.getRGB(Math.min(px + TILE_SIZE / 2, w - 1), Math.min(py + TILE_SIZE / 2, h - 1)));
                int terrainType = getTerrainType(c);
                terrainGrid[cx][cy] = terrainType; // Lưu vào ma trận để lát nữa check viền

                java.awt.image.BufferedImage selectedTile = null;
                
                if (terrainType == TERRAIN_WATER) {
                    selectedTile = (Math.random() < 0.8) ? waterTiles[2] : waterTiles[(int) (Math.random() * waterTiles.length)];
                } else if (terrainType == TERRAIN_FOREST) {
                    selectedTile = (Math.random() < 0.8) ? forestTiles[2] : forestTiles[(int) (Math.random() * forestTiles.length)];
                } else {
                    selectedTile = landTiles[(int) (Math.random() * landTiles.length)];
                }

                if (selectedTile != null) g2.drawImage(selectedTile, px, py, TILE_SIZE, TILE_SIZE, null);
            }
        }

        // =========================================================
        // LỚP 2: VẼ VIỀN AUTO-TILE (OVERLAYS) DỰA VÀO NEIGHBORS
        // =========================================================
        // Trật tự đè: Rừng (Cao nhất) > Đất (Vừa) > Nước (Thấp nhất)
        for (int cy = 0; cy < rows; cy++) {
            for (int cx = 0; cx < cols; cx++) {
                int currentType = terrainGrid[cx][cy];
                
                if (currentType == TERRAIN_WATER) {
                    // Nếu là Nước, vẽ viền Đất đè lên (nếu có Đất quanh đó)
                    drawAutoTileTransitions(g2, cx, cy, terrainGrid, TERRAIN_LAND, lakeLandTiles);
                    // Sau đó vẽ viền Rừng đè lên (nếu có Rừng quanh đó)
                    drawAutoTileTransitions(g2, cx, cy, terrainGrid, TERRAIN_FOREST, forestLakeTiles);
                } 
                else if (currentType == TERRAIN_LAND) {
                    // Nếu là Đất, chỉ bị Rừng đè lên
                    drawAutoTileTransitions(g2, cx, cy, terrainGrid, TERRAIN_FOREST, forestLandTiles);
                }
            }
        }
        
        g2.dispose();
    }

    // Hàm phụ trợ 1: Phân loại màu thành Enum địa hình
    private int getTerrainType(Color c) {
        if (c.getBlue() > c.getGreen() && c.getBlue() > c.getRed()) return TERRAIN_WATER;
        if (c.getGreen() < 160) return TERRAIN_FOREST;
        return TERRAIN_LAND;
    }

    // Hàm phụ trợ 2: Check xem ô ở vị trí (x,y) có phải là loại địa hình cần tìm không
    private boolean hasTerrain(int[][] grid, int x, int y, int targetType) {
        if (x < 0 || x >= grid.length || y < 0 || y >= grid[0].length) return false;
        return grid[x][y] == targetType;
    }

    // Hàm phụ trợ 3: Bộ não của Auto-Tile - Quét 8 hướng và vẽ file PNG tương ứng
    private void drawAutoTileTransitions(Graphics2D g2, int cx, int cy, int[][] grid, int targetType, java.awt.image.BufferedImage[] tiles) {
        boolean n  = hasTerrain(grid, cx, cy - 1, targetType); // North (Trên)
        boolean s  = hasTerrain(grid, cx, cy + 1, targetType); // South (Dưới)
        boolean w  = hasTerrain(grid, cx - 1, cy, targetType); // West (Trái)
        boolean e  = hasTerrain(grid, cx + 1, cy, targetType); // East (Phải)
        
        boolean nw = hasTerrain(grid, cx - 1, cy - 1, targetType); // North-West
        boolean ne = hasTerrain(grid, cx + 1, cy - 1, targetType); // North-East
        boolean sw = hasTerrain(grid, cx - 1, cy + 1, targetType); // South-West
        boolean se = hasTerrain(grid, cx + 1, cy + 1, targetType); // South-East

        int px = cx * TILE_SIZE;
        int py = cy * TILE_SIZE;

        // Lưu ý: Index mảng bắt đầu từ 0, nên tiles[0] tương đương với file "...1.png"
        // Mapping này được xây dựng dựa trên sơ đồ đánh số 1-12 chuẩn mà bạn đã biết

        // --- NHÓM GÓC LỒI (OUTER CORNERS) ---
        if (n && w) drawSafe(g2, tiles[4], px, py); // File 5: Góc lồi Tây-Bắc (NW)
        if (n && e) drawSafe(g2, tiles[6], px, py); // File 7: Góc lồi Đông-Bắc (NE)
        if (s && w) drawSafe(g2, tiles[9], px, py); // File 10: Góc lồi Tây-Nam (SW)
        if (s && e) drawSafe(g2, tiles[11], px, py); // File 12: Góc lồi Đông-Nam (SE)

        // --- NHÓM VIỀN THẲNG (EDGES) ---
        // Chỉ vẽ viền thẳng nếu nó không bị đè bởi góc lồi tương ứng
        if (n && !w && !e) drawSafe(g2, tiles[5], px, py); // File 6: Viền Trên
        if (s && !w && !e) drawSafe(g2, tiles[10], px, py); // File 11: Viền Dưới
        if (w && !n && !s) drawSafe(g2, tiles[7], px, py); // File 8: Viền Trái
        if (e && !n && !s) drawSafe(g2, tiles[8], px, py); // File 9: Viền Phải

        // --- NHÓM GÓC LÕM (INNER CORNERS) ---
        // Chỉ vẽ góc lõm nếu phần thẳng (N/S/E/W) không có
        if (tiles != forestLandTiles) {
            if (nw && !n && !w) drawSafe(g2, tiles[2], px, py); // File 3: Góc lõm Tây-Bắc
            if (ne && !n && !e) drawSafe(g2, tiles[1], px, py); // File 2: Góc lõm Đông-Bắc
            if (sw && !s && !w) drawSafe(g2, tiles[3], px, py); // File 4: Góc lõm Tây-Nam
            if (se && !s && !e) drawSafe(g2, tiles[0], px, py); // File 1: Góc lõm Đông-Nam
        }
    }

    // Hàm phụ trợ để tránh lỗi NullPointerException nếu thiếu file
    private void drawSafe(Graphics2D g2, java.awt.image.BufferedImage img, int x, int y) {
        if (img != null) {
            g2.drawImage(img, x, y, TILE_SIZE, TILE_SIZE, null);
        }
    }
}
