package wildlife.ui.card;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dialog;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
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
import javax.swing.JSlider;

import wildlife.entity.Entity;
import wildlife.entity.animal.Animal;
import wildlife.entity.animal.carnivore.Carnivore;
import wildlife.entity.animal.Fish;
import wildlife.entity.animal.herbivore.Herbivore;
import wildlife.entity.obstacle.Stone;
import wildlife.entity.plant.Apple;
import wildlife.entity.plant.Plant;
import wildlife.entity.plant.SeedlingTree;
import wildlife.environment.Environment;
import wildlife.environment.Map;
import wildlife.simulation.SimulationEngine;
import wildlife.ui.tool.EntityPopup;
import wildlife.ui.tool.SpawnToolbar;
import wildlife.ui.tool.SpawnToolbar.Mode;
import wildlife.ui.tool.StatPanel;
import wildlife.ui.tool.ZoomCamera;
import wildlife.ui.observer.EcologyObserverDialog;
import wildlife.ui.sound.SoundManager;


public class BasicRenderer extends JPanel implements IRenderer {
    private Environment currentEnv;
    private List<Entity> currentEntities;
    private boolean showVision = true; // Đã đổi thành true để tự động kích hoạt tầm nhìn khi click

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

    // --- Spawn Toolbar ---
    private SpawnToolbar spawnToolbar;
    private SimulationEngine engine;
 // Thêm dòng này ngay dưới các biến onPause, onResume...
    private Runnable onSwitchRenderer;

    // Thêm hàm Setter để bên ngoài truyền lệnh vào
    public void setOnSwitchRenderer(Runnable action) { this.onSwitchRenderer = action; }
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

     // Khoảng cách chuẩn
        int startX = 10;
        int btnSize = 50;
        int gap = 8;
        // Nút Zoom In (+)
        startX += btnSize + gap; // X = 68
        btnZoomIn = makeToolbarButton("+", startX, 10);
        btnZoomIn.addActionListener(e -> smartZoom(ZoomCamera.ZOOM_STEP));
        this.add(btnZoomIn);

        // Nút Zoom Out (−)
        startX += btnSize + gap; // X = 126
        btnZoomOut = makeToolbarButton("−", startX, 10); 
        btnZoomOut.addActionListener(e -> smartZoom(1.0 / ZoomCamera.ZOOM_STEP));
        this.add(btnZoomOut);

        // --- Spawn Toolbar (mầm cây + đá) ---
        startX += btnSize + gap; // X = 184
        spawnToolbar = new SpawnToolbar();
        spawnToolbar.setBounds(startX, 10, 108, 50); // Căn chuẩn Y = 10 và chiều rộng = 108
        spawnToolbar.setOnModeChanged(mode -> {
            setCursor(mode != Mode.NONE
                    ? Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR)
                    : Cursor.getDefaultCursor());
            repaint();
        });
        this.add(spawnToolbar);
     // 5. THÊM NÚT ĐỔI RENDERER (🎨)
        startX += 108 + gap; // X = 300
        JButton btnSwitch = makeToolbarButton("🎨", startX, 10);
        btnSwitch.setToolTipText("Chuyển sang Graphic Renderer");
        btnSwitch.addActionListener(e -> {
            if (onSwitchRenderer != null) onSwitchRenderer.run();
        });
        this.add(btnSwitch);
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
            	
            	if (SwingUtilities.isLeftMouseButton(e)
            	        && sidebarVisible
            	        && selectedEntity != null) {

            	    if (statPanel.handleMouseClick(e, selectedEntity)) {

            	        selectedEntity = null;
            	        sidebarVisible = false;

            	        repaint();
            	        return;
            	    }
            	}
                if (SwingUtilities.isLeftMouseButton(e)) {
                    panDragStart = e.getPoint();
                    isDragging = false;
                } else if (SwingUtilities.isRightMouseButton(e)) {
                    if (spawnToolbar.getActiveMode() != Mode.NONE) {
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
                    if (spawnToolbar.getActiveMode() == Mode.NONE) {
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
                
                // === TỰ ĐỘNG KÍCH HOẠT VISION KHI CLICK CHỌN SINH VẬT ===
                if (showVision && e instanceof Animal && e == selectedEntity) {
                    Animal animal = (Animal) e;
                    int visionRadius = (int) animal.getVision(); 
                    
                    // 1. Vẽ lớp màu xanh trong suốt phủ toàn bộ tầm nhìn (Màu Cyan trong suốt)
                    g2.setColor(new Color(0, 255, 255, 35)); 
                    g2.fillOval(ex - visionRadius, ey - visionRadius, visionRadius * 2, visionRadius * 2);
                    
                    // 2. Vẽ đường viền liền bao quanh trùng màu (Màu Cyan đậm nét hơn)
                    g2.setColor(new Color(0, 255, 255, 160));
                    g2.setStroke(new BasicStroke(1.5f)); // Viền liền mượt mà chuẩn MOBA
                    g2.drawOval(ex - visionRadius, ey - visionRadius, visionRadius * 2, visionRadius * 2);
                    
                    // Trả về nét mặc định liền
                    g2.setStroke(new BasicStroke(1.0f));
                }

                // Vẽ hình dáng các sinh vật theo từng class cụ thể
                g2.setColor(e.getColor());
             // Vẽ hình dáng các sinh vật theo từng class cụ thể
                g2.setColor(e.getColor());
                
                if (e instanceof Herbivore) {
                    g2.fillOval(ex - r, ey - r, e.getSize(), e.getSize());
                } 
               else if (e instanceof Carnivore) {
                    g2.fillOval(ex - r, ey - r, e.getSize(), e.getSize());
                }
                // === THÊM QUẢ TÁO VÀO ĐÂY (PHẢI NẰM TRƯỚC PLANT) ===
             // === VẼ QUẢ TÁO ===
                else if (e instanceof Apple) {
                    // Vẽ hình tròn vo màu đỏ
                    g2.fillOval(ex - r, ey - r, e.getSize(), e.getSize());
                    
                    // Vẽ thêm viền đen sẫm cho trái táo nổi bật trên nền cỏ
                    g2.setColor(new Color(100, 0, 0));
                    g2.drawOval(ex - r, ey - r, e.getSize(), e.getSize());
                } 
                // ==================
                else if (e instanceof Plant) {
                    g2.fillOval(ex - r, ey - r, e.getSize(), e.getSize());
                }
                else if (e instanceof Fish) {
                    g2.fillOval(ex - r, ey - r, e.getSize(), e.getSize());
                }
                
                // ==========================================
                // THÊM MỚI: VẼ DẤU HIỆU ĐANG ĐẺ CON
                // ==========================================
                if (e instanceof Animal) {
                    Animal a = (Animal) e;
                    if (a.isBirthing()) {
                        g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
                        // Vẽ trái tim ở vị trí cao hơn đỉnh đầu con vật 10 pixel
                        g2.drawString("💖", ex - 8, ey - r - 10); 
                    }
                }
            }
        }

        g2.setTransform(saved); // Quay lại tọa độ màn hình

        // 4. Vẽ UI (Popup, Sidebar, Clock)
        popup.draw(g2, selectedEntity, camera.getZoomScale(), camera.getPanX(), camera.getPanY(), getWidth());
        
        if (sidebarVisible && selectedEntity != null) {
            statPanel.draw(g2, selectedEntity, getWidth(), getHeight(),currentEnv );
        }

        drawClock(g2);

        // 5. Vẽ thanh hướng dẫn nếu đang ở spawn mode
        if (spawnToolbar.getActiveMode() != Mode.NONE) {
            drawSpawnModeOverlay(g2);
        }
    }

    // --- Các hàm hỗ trợ vẽ và tính toán ---

    private void handleSpawnClick(int screenX, int screenY) {
        if (engine == null) return;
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
                ? "🌱  Spawn Mode: Mầm Cây  |  Click phải để đặt  |  Click nút để thoát"
                : "🪨  Spawn Mode: Đá  |  Click phải để đặt  |  Click nút để thoát";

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

 // Hàm tạo nút bấm dùng chung cho Menu, Zoom In, Zoom Out
    // Đảm bảo 100% giống thiết kế của SpawnToolbar
    private JButton makeToolbarButton(String text, int x, int y) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) g2.setColor(new Color(70, 75, 85));
                else g2.setColor(new Color(50, 55, 65));
                
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(new Color(90, 95, 110));
                g2.setStroke(new BasicStroke(1.4f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);

                g2.setColor(Color.WHITE);
                g2.setFont(getFont());
                java.awt.FontMetrics fm = g2.getFontMetrics();
                int textX = (getWidth() - fm.stringWidth(text)) / 2;
                int textY = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                if (text.equals("\u2261")) textY -= 2; // Chỉnh tâm chữ Menu
                
                g2.drawString(text, textX, textY);
                g2.dispose();
            }
        };

        // Dùng font Segoe UI Emoji để vẽ được icon bảng màu 🎨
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
            camera.zoomAt(getWidth() / 2.0, getHeight() / 2.0, factor, currentEnv, getWidth(), getHeight(), sidebarVisible);
        }
        repaint();
    }

    public void showPauseMenu() {
        try {
            SoundManager.pauseAll();
            if (onPause != null) onPause.run();

            Window parentWindow = SwingUtilities.getWindowAncestor(this);
            JDialog pauseDialog = new JDialog(parentWindow, "Options", Dialog.ModalityType.APPLICATION_MODAL);
            pauseDialog.setUndecorated(true);
            pauseDialog.setSize(380, 420);
            pauseDialog.setLocationRelativeTo(this);

            JPanel bg = new JPanel(new GridBagLayout());
            bg.setBackground(new Color(40, 44, 52));
            bg.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 2));

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(6, 16, 6, 16);
            gbc.gridx = 0;
            gbc.fill = GridBagConstraints.HORIZONTAL;

            JLabel title = new JLabel("GAME PAUSED", SwingConstants.CENTER);
            title.setFont(new Font("Arial", Font.BOLD, 22));
            title.setForeground(Color.WHITE);
            gbc.gridy = 0;
            bg.add(title, gbc);

            JLabel speedLabel = new JLabel("Tốc độ game", SwingConstants.CENTER);
            speedLabel.setForeground(Color.WHITE);
            gbc.gridy = 1;
            bg.add(speedLabel, gbc);

            JPanel speedRow = new JPanel(new GridLayout(1, 4, 8, 0));
            speedRow.setOpaque(false);
            int currentSpeed = engine != null ? engine.getSpeedMultiplier() : 1;
            JButton[] speedBtns = new JButton[4];
            for (int i = 0; i < 4; i++) {
                final int mult = i + 1;
                JButton b = new JButton(mult + "x");
                speedBtns[i] = b;
                styleButton(b, mult == currentSpeed ? new Color(33, 150, 243) : new Color(70, 75, 85));
                b.addActionListener(ev -> {
                    if (engine != null) {
                        engine.setSpeedMultiplier(mult);
                    }
                    for (int j = 0; j < 4; j++) {
                        styleButton(speedBtns[j], (j + 1) == mult ? new Color(33, 150, 243) : new Color(70, 75, 85));
                    }
                });
                speedRow.add(b);
            }
            gbc.gridy = 2;
            bg.add(speedRow, gbc);

            continueButton = new JButton("Continue");
            styleButton(continueButton, new Color(76, 175, 80));
            gbc.gridy = 3;
            bg.add(continueButton, gbc);

            JButton statsButton = new JButton("Đồ thị & Thống kê");
            styleButton(statsButton, new Color(121, 134, 203));
            gbc.gridy = 4;
            bg.add(statsButton, gbc);

            returnButton = new JButton("Return to Menu");
            styleButton(returnButton, new Color(244, 67, 54));
            gbc.gridy = 5;
            bg.add(returnButton, gbc);

            JLabel volLabel = new JLabel("Volume", SwingConstants.CENTER);
            volLabel.setForeground(Color.WHITE);
            gbc.gridy = 6;
            bg.add(volLabel, gbc);

            JSlider volumeSlider = new JSlider(0, 100, (int) (SoundManager.getCurrentVolume() * 100));
            volumeSlider.setBackground(new Color(40, 44, 52));
            volumeSlider.addChangeListener(e -> SoundManager.setVolume(volumeSlider.getValue() / 100.0f));
            gbc.gridy = 7;
            bg.add(volumeSlider, gbc);

            final EcologyObserverDialog[] observerRef = new EcologyObserverDialog[1];

            continueButton.addActionListener(e -> {
                pauseDialog.dispose();
                if (observerRef[0] != null) {
                    observerRef[0].dispose();
                }
                SoundManager.resumeAll();
                if (onResume != null) onResume.run();
            });

            statsButton.addActionListener(e -> {
                if (engine == null) {
                    return;
                }
                pauseDialog.setVisible(false);
                if (observerRef[0] == null || !observerRef[0].isDisplayable()) {
                    observerRef[0] = new EcologyObserverDialog(parentWindow, engine.getEnvironment());
                    observerRef[0].setOnCloseHandler(() -> SwingUtilities.invokeLater(() -> {
                        if (pauseDialog.isDisplayable()) {
                            pauseDialog.setVisible(true);
                            pauseDialog.toFront();
                        }
                    }));
                }
                observerRef[0].showObserver();
            });

            returnButton.addActionListener(e -> {
                pauseDialog.dispose();
                if (observerRef[0] != null) {
                    observerRef[0].dispose();
                }
                SoundManager.stopMusic();
                SoundManager.playMusic("Backgr.wav");
                if (onReturnToMenu != null) onReturnToMenu.run();
            });

            pauseDialog.setContentPane(bg);
            pauseDialog.setVisible(true);

        } catch (Exception e) {
            System.err.println("Loi hien thi Pause Menu: " + e.getMessage());
            e.printStackTrace();
        }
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
