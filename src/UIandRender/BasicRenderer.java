package UIandRender;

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
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import Entity.Entity;
import Entity.Animal.Carnivore;
import Entity.Animal.Fish;
import Entity.Animal.Herbivore;
import Entity.Plant.Plant;
import Entity.Plant.SeedlingTree;
import Entity.Plant.Stone;
import Environment.Environment;
import Environment.Map;
import SimulationEngine.SimulationEngine;

public class BasicRenderer extends JPanel implements IRenderer {
    private Environment currentEnv;
    private List<Entity> currentEntities;

    // Các thành phần xử lý giao diện tách rời
    private ZoomCamera camera = new ZoomCamera();
    private StatPanel statPanel = new StatPanel();
    private EntityPopup popup = new EntityPopup();

    private Point panDragStart = null;
    private Entity selectedEntity = null;
    private boolean sidebarVisible = false;

    // Biến hỗ trợ xử lý chuột
    private boolean isDragging = false;
    private Entity savedSelectedEntity = null;
    private boolean savedSidebarVisible = false;

    private JButton continueButton, returnButton;
    private Runnable onPause, onResume, onReturnToMenu;
    private JButton btnZoomIn, btnZoomOut;
    private static final Color HIGHLIGHT_RING = new Color(255, 220, 50, 200);

    // --- Spawn Mode ---
    private enum SpawnMode { NONE, SEEDLING, STONE }
    private SpawnMode spawnMode = SpawnMode.NONE;
    private SimulationEngine engine; // tham chiếu để gọi spawnEntityAt
    private JButton btnSpawnSeedling, btnSpawnStone;
    // Màu nút khi active / inactive
    private static final Color BTN_ACTIVE   = new Color(80, 200, 100);
    private static final Color BTN_INACTIVE = new Color(50, 55, 65);

    public BasicRenderer() {
        this.setLayout(null);

        // Nút Menu (☰)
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
        btnZoomIn.addActionListener(e -> smartZoom(ZoomCamera.ZOOM_STEP));
        this.add(btnZoomIn);

        // Nút Zoom Out (−)
        btnZoomOut = makeZoomButton("−", 120, 10);
        btnZoomOut.addActionListener(e -> smartZoom(1.0 / ZoomCamera.ZOOM_STEP));
        this.add(btnZoomOut);

        // Nút Spawn Seedling (🌱)
        btnSpawnSeedling = makeZoomButton("\uD83C\uDF31", 180, 10);
        btnSpawnSeedling.setToolTipText("Spawn mầm cây (click phải lên bản đồ)");
        btnSpawnSeedling.addActionListener(e -> toggleSpawnMode(SpawnMode.SEEDLING));
        this.add(btnSpawnSeedling);

        // Nút Spawn Stone (🪨)
        btnSpawnStone = makeZoomButton("\uD83E\uDEA8", 230, 10);
        btnSpawnStone.setToolTipText("Spawn đá (click phải lên bản đồ)");
        btnSpawnStone.addActionListener(e -> toggleSpawnMode(SpawnMode.STONE));
        this.add(btnSpawnStone);

        // Zoom bằng con lăn chuột
        this.addMouseWheelListener(e -> {
            double factor = (e.getWheelRotation() < 0) ? ZoomCamera.ZOOM_STEP : 1.0 / ZoomCamera.ZOOM_STEP;
            camera.zoomAt(e.getX(), e.getY(), factor, currentEnv, getWidth(), getHeight(), sidebarVisible);
            repaint();
        });

        // Xử lý Click và Nhấn giữ chuột
        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    panDragStart = e.getPoint();
                    isDragging = false;
                } else if (SwingUtilities.isRightMouseButton(e)) {
                    if (spawnMode != SpawnMode.NONE) {
                        // --- CHẾ ĐỘ SPAWN: đặt entity tại vị trí click phải ---
                        handleSpawnClick(e.getX(), e.getY());
                    } else {
                        // Nhấn giữ chuột phải để xem nhanh (Peek)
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

            @Override
            public void mouseReleased(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    panDragStart = null;
                    if (!isDragging) handleLeftClick(e.getX(), e.getY());
                    isDragging = false; 
                } else if (SwingUtilities.isRightMouseButton(e)) {
                    if (spawnMode == SpawnMode.NONE) {
                        // Thả chuột phải trả lại trạng thái cũ (Peek mode)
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

        // Tự động căn chỉnh khi phóng to/thu nhỏ cửa sổ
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

    // --- Các hàm Interface IRenderer ---
    @Override public void drawMap(Environment env) { this.currentEnv = env; }
    @Override public void drawEntities(List<Entity> list) { this.currentEntities = list; }
    @Override public void updateFrame() { this.repaint(); }

    public void setPauseCallbacks(Runnable pause, Runnable resume) {
        this.onPause = pause;
        this.onResume = resume;
    }
    public void setOnReturnToMenu(Runnable action) { this.onReturnToMenu = action; }

    public void setEngine(SimulationEngine engine) { this.engine = engine; }

    private Entity findEntityAt(int screenX, int screenY) {
        if (currentEntities == null) return null;
        double worldX = (screenX - camera.getPanX()) / camera.getZoomScale();
        double worldY = (screenY - camera.getPanY()) / camera.getZoomScale();
        Entity hit = null;
        double minDist = Double.MAX_VALUE;
        for (Entity e : currentEntities) {
            if (!e.isAlive()) continue;
            double dx = worldX - e.getX(), dy = worldY - e.getY();
            double dist = Math.sqrt(dx * dx + dy * dy);
            if (dist <= e.getSize() / 2.0 + 4 && dist < minDist) {
                minDist = dist; hit = e;
            }
        }
        return hit;
    }

    private void handleLeftClick(int screenX, int screenY) {
        if (sidebarVisible && screenX > getWidth() - StatPanel.SIDEBAR_WIDTH) {
            if (screenY > getHeight() - 40) { // Nút Close
                sidebarVisible = false; selectedEntity = null; repaint();
            }
            return;
        }
        Entity hit = findEntityAt(screenX, screenY);
        if (hit != null) {
            selectedEntity = hit; sidebarVisible = true;
        } else {
            selectedEntity = null; sidebarVisible = false;
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (currentEnv == null) return;
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        AffineTransform saved = g2.getTransform();
        camera.applyTransform(g2); 

        // 1. Vẽ Map
        if (currentEnv instanceof Map) {
            g2.drawImage(((Map) currentEnv).getMapImage(), 0, 0, null);
        }

        // 2. Vẽ Highlight
        if (selectedEntity != null && selectedEntity.isAlive()) {
            int sx = (int) selectedEntity.getX(), sy = (int) selectedEntity.getY();
            int sr = selectedEntity.getSize() / 2 + 5;
            g2.setColor(HIGHLIGHT_RING);
            g2.setStroke(new BasicStroke(2.5f));
            g2.drawOval(sx - sr, sy - sr, sr * 2, sr * 2);
        }

        // 3. Vẽ Sinh vật 
        if (currentEntities != null) {
            for (Entity e : currentEntities) {
                if (!e.isAlive()) continue;
                int ex = (int) e.getX(), ey = (int) e.getY(), r = e.getSize() / 2;
                g2.setColor(e.getColor());
                if (e instanceof Herbivore) g2.fillOval(ex - r, ey - r, e.getSize(), e.getSize());
                else if (e instanceof Carnivore) g2.fillRect(ex - r, ey - r, e.getSize(), e.getSize());
                else if (e instanceof Plant) g2.fillOval(ex - r, ey - r, e.getSize(), e.getSize());
                else if (e instanceof Fish) g2.fillOval(ex-r,ey-r,e.getSize(),e.getSize());
            }
        }

        g2.setTransform(saved); // Quay lại tọa độ màn hình

        // 4. Vẽ UI (Popup, Sidebar, Clock)
        popup.draw(g2, selectedEntity, camera.getZoomScale(), camera.getPanX(), camera.getPanY(), getWidth());
        
        if (sidebarVisible && selectedEntity != null) {
            statPanel.draw(g2, selectedEntity, getWidth(), getHeight());
        }

        drawClock(g2);

        // 5. Vẽ con trỏ spawn nếu đang ở spawn mode
        if (spawnMode != SpawnMode.NONE) {
            drawSpawnModeOverlay(g2);
        }
    }

    // --- Các hàm hỗ trợ vẽ và tính toán ---
    private void toggleSpawnMode(SpawnMode mode) {
        if (spawnMode == mode) {
            // Nhấn lại cùng nút → tắt spawn mode
            spawnMode = SpawnMode.NONE;
        } else {
            spawnMode = mode;
        }
        updateSpawnButtonColors();
        setCursor(spawnMode != SpawnMode.NONE
                ? Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR)
                : Cursor.getDefaultCursor());
        repaint();
    }

    private void updateSpawnButtonColors() {
        btnSpawnSeedling.setBackground(spawnMode == SpawnMode.SEEDLING ? BTN_ACTIVE : BTN_INACTIVE);
        btnSpawnStone.setBackground(spawnMode == SpawnMode.STONE ? BTN_ACTIVE : BTN_INACTIVE);
    }

    private void handleSpawnClick(int screenX, int screenY) {
        if (engine == null) return;
        // Chuyển toạ độ màn hình → toạ độ thế giới
        double worldX = (screenX - camera.getPanX()) / camera.getZoomScale();
        double worldY = (screenY - camera.getPanY()) / camera.getZoomScale();

        boolean ok;
        if (spawnMode == SpawnMode.SEEDLING) {
            ok = engine.spawnEntityAt(worldX, worldY,
                    (x, y) -> new SeedlingTree(x, y, engine.getEnvironment()), true);
        } else { // STONE
            ok = engine.spawnEntityAt(worldX, worldY,
                    (x, y) -> new Stone(x, y, engine.getEnvironment()), true);
        }

        // Nháy nút để phản hồi (xanh = thành công, đỏ = thất bại)
        JButton activeBtn = (spawnMode == SpawnMode.SEEDLING) ? btnSpawnSeedling : btnSpawnStone;
        Color feedback = ok ? new Color(50, 230, 80) : new Color(220, 60, 60);
        activeBtn.setBackground(feedback);
        javax.swing.Timer resetTimer = new javax.swing.Timer(300, e2 -> {
            activeBtn.setBackground(BTN_ACTIVE);
        });
        resetTimer.setRepeats(false);
        resetTimer.start();

        repaint();
    }

    private void drawSpawnModeOverlay(Graphics2D g2) {
        String label = (spawnMode == SpawnMode.SEEDLING)
                ? "\uD83C\uDF31  Spawn Mode: Mầm Cây  |  Click phải để đặt  |  Click nút để thoát"
                : "\uD83E\uDEA8  Spawn Mode: Đá  |  Click phải để đặt  |  Click nút để thoát";

        g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        int textW = g2.getFontMetrics().stringWidth(label);
        int barX = (getWidth() - textW) / 2 - 14;
        int barY = getHeight() - 70;
        g2.setColor(new Color(20, 20, 20, 170));
        g2.fillRoundRect(barX, barY, textW + 28, 30, 12, 12);
        g2.setColor(spawnMode == SpawnMode.SEEDLING ? new Color(100, 230, 120) : new Color(180, 180, 200));
        g2.drawString(label, barX + 14, barY + 20);
    }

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

    private void smartZoom(double factor) {
        if (selectedEntity != null && selectedEntity.isAlive()) {
            double screenX = selectedEntity.getX() * camera.getZoomScale() + camera.getPanX();
            double screenY = selectedEntity.getY() * camera.getZoomScale() + camera.getPanY();
            camera.zoomAt(screenX, screenY, factor, currentEnv, getWidth(), getHeight(), sidebarVisible);
        } else {
            camera.zoomAt(getWidth() / 2.0, getHeight() / 2.0, factor, currentEnv, getWidth(), getHeight(), sidebarVisible);
        }
        repaint();
    }

    private void showPauseMenu() {
        if (onPause != null) onPause.run();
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
        gbc.gridx = 0; gbc.fill = GridBagConstraints.HORIZONTAL;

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

        continueButton.addActionListener(e -> { pauseDialog.dispose(); if (onResume != null) onResume.run(); });
        returnButton.addActionListener(e -> { pauseDialog.dispose(); if (onReturnToMenu != null) onReturnToMenu.run(); });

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