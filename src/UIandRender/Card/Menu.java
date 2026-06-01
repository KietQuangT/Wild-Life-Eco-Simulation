package UIandRender.Card;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import javax.swing.*;

import UIandRenderer.Sounds.SoundManager;

/**
 * Màn hình Menu chính - pixel art style khớp với manHinhChinh.png mẫu.
 * Ảnh nền: manHinhChinhkmenu.png (không có UI)
 * UI (MENU label + nút PLAY/EXIT) được vẽ hoàn toàn bằng Java2D.
 */
public class Menu extends JPanel {

    private JButton startButton;
    private JButton exitButton;
    private BufferedImage backgroundImage;

    // ── Màu pixel art lấy thẳng từ ảnh mẫu ──────────────────────────────
    // Chữ MENU / PLAY / EXIT
    private static final Color TEXT_FILL    = new Color(204, 119,  45);  // cam nâu ấm
    private static final Color TEXT_OUTLINE = new Color( 30,  18,   5);  // đen nâu
    // Nút
    private static final Color BTN_FACE     = new Color(220, 218, 208);  // xám trắng nhạt
    private static final Color BTN_LIGHT    = new Color(240, 239, 232);  // cạnh sáng (trên/trái)
    private static final Color BTN_MID      = new Color(180, 176, 162);  // viền trong giữa
    private static final Color BTN_DARK     = new Color(120, 115, 100);  // cạnh tối (dưới/phải)
    private static final Color BTN_OUTER    = new Color( 55,  50,  40);  // viền ngoài đen
    private static final Color BTN_RIVET    = new Color(200, 198, 188);  // màu đinh tán

    public Menu() {
        try {
            backgroundImage = ImageIO.read(getClass().getResource("/images/menu_bg.png"));
        } catch (Exception e) {
            System.err.println("Lỗi: Không tìm thấy /images/menu_bg.png");
        }

        setLayout(null); // absolute layout – vẽ theo tỷ lệ màn hình

        // Tạo nút (sẽ được đặt vị trí trong componentResized)
        startButton = buildButton("PLAY");
        exitButton  = buildButton("EXIT");
        
        // [SỬA]: Thêm sự kiện khi nhấn PLAY để chuyển nhạc sang nhạc game
        startButton.addActionListener(e -> {
            SoundManager.playMusic("game_music.wav");
        });

        // [SỬA]: Thêm sự kiện tắt nhạc khi nhấn EXIT
        exitButton.addActionListener(e -> {
            SoundManager.stopMusic(); 
            System.exit(0);
        });
        
        add(startButton);
        add(exitButton);

        // Cập nhật vị trí khi resize
        addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) { layoutButtons(); }
            @Override public void componentShown  (ComponentEvent e) { layoutButtons(); }
        });
    }

    /** Đặt vị trí nút theo tỷ lệ màn hình (khớp với ảnh mẫu 1920×1080) */
    private void layoutButtons() {
        int W = getWidth();
        int H = getHeight();
        if (W == 0 || H == 0) return;

        int btnW = (int)(W * 0.115);
        int btnH = (int)(H * 0.058);
        int cx   = W / 2;

        int playY = (int)(H * 0.610);
        int exitY = (int)(H * 0.672);

        startButton.setBounds(cx - btnW/2, playY, btnW, btnH);
        exitButton .setBounds(cx - btnW/2, exitY, btnW, btnH);
    }

    // ────────────────────────────────────────────────────────────────────
    //  Tạo JButton vẽ hoàn toàn bằng Java2D – pixel art style
    // ────────────────────────────────────────────────────────────────────
    private JButton buildButton(String label) {
        JButton btn = new JButton() {
            private boolean hovered = false;
            private boolean pressed = false;

            {
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered (MouseEvent e) { hovered = true;  repaint(); }
                    @Override public void mouseExited  (MouseEvent e) { hovered = false; pressed = false; repaint(); }
                    @Override public void mousePressed (MouseEvent e) { pressed = true;  repaint(); }
                    @Override public void mouseReleased(MouseEvent e) { 
                        pressed = false; 
                        repaint(); 
                        SoundManager.playClickSound("click.wav"); 
                    } 
                }); 
            } 

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_OFF);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                                    RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);

                int W = getWidth(), H = getHeight();

                // ── 1. Viền ngoài đen 2px ─────────────────────────────
                g2.setColor(BTN_OUTER);
                g2.fillRect(0, 0, W, H);

                // ── 2. Bevel 3D ────────────────────────────────────────
                int b1 = 2, b2 = 4; // outer border, bevel thickness
                if (!pressed) {
                    // Sáng trên/trái
                    g2.setColor(BTN_LIGHT);
                    g2.fillRect(b1, b1, W - b1*2, b2);
                    g2.fillRect(b1, b1, b2, H - b1*2);
                    // Tối dưới/phải
                    g2.setColor(BTN_DARK);
                    g2.fillRect(b1, H - b1 - b2, W - b1*2, b2);
                    g2.fillRect(W - b1 - b2, b1, b2, H - b1*2);
                } else {
                    // Nhấn: đảo bevel
                    g2.setColor(BTN_DARK);
                    g2.fillRect(b1, b1, W - b1*2, b2);
                    g2.fillRect(b1, b1, b2, H - b1*2);
                    g2.setColor(BTN_LIGHT);
                    g2.fillRect(b1, H - b1 - b2, W - b1*2, b2);
                    g2.fillRect(W - b1 - b2, b1, b2, H - b1*2);
                }

                // ── 3. Viền giữa (đường kẻ xám) ─────────────────────
                g2.setColor(BTN_MID);
                g2.drawRect(b2+b1, b2+b1, W - (b2+b1)*2 - 1, H - (b2+b1)*2 - 1);

                // ── 4. Mặt nút ────────────────────────────────────────
                Color face = hovered
                    ? new Color(235, 232, 218)
                    : (pressed ? new Color(200, 197, 186) : BTN_FACE);
                int fi = b2 + b1 + 1;
                g2.setColor(face);
                g2.fillRect(fi, fi, W - fi*2, H - fi*2);

                // ── 5. Đinh tán 4 góc ─────────────────────────────────
                int rv = Math.max(3, H/8);   // kích thước đinh tán theo chiều cao nút
                int rm = b2 + b1 + 2;
                g2.setColor(BTN_RIVET);
                g2.fillRect(rm, rm, rv, rv);
                g2.fillRect(W - rm - rv, rm, rv, rv);
                g2.fillRect(rm, H - rm - rv, rv, rv);
                g2.fillRect(W - rm - rv, H - rm - rv, rv, rv);
                // Viền đinh tán
                g2.setColor(BTN_DARK);
                g2.drawRect(rm, rm, rv-1, rv-1);
                g2.drawRect(W - rm - rv, rm, rv-1, rv-1);
                g2.drawRect(rm, H - rm - rv, rv-1, rv-1);
                g2.drawRect(W - rm - rv, H - rm - rv, rv-1, rv-1);

                // ── 6. Chữ pixel art ──────────────────────────────────
                int fontSize = Math.max(10, (int)(H * 0.42));
                Font pixelFont = new Font("Monospaced", Font.BOLD, fontSize);
                g2.setFont(pixelFont);
                FontMetrics fm = g2.getFontMetrics();
                int tx = (W - fm.stringWidth(label)) / 2 + (pressed ? 1 : 0);
                int ty = (H - fm.getHeight()) / 2 + fm.getAscent() + (pressed ? 1 : 0);

                // Outline đen (vẽ 8 hướng)
                g2.setColor(TEXT_OUTLINE);
                for (int dx = -2; dx <= 2; dx++)
                    for (int dy = -2; dy <= 2; dy++)
                        if (dx != 0 || dy != 0)
                            g2.drawString(label, tx + dx, ty + dy);
                // Fill cam nâu
                Color fill = hovered ? new Color(230, 150, 60) : TEXT_FILL;
                g2.setColor(fill);
                g2.drawString(label, tx, ty);

                g2.dispose();
            }
        };

        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setOpaque(false);
        return btn;
    }

    // ────────────────────────────────────────────────────────────────────
    //  Vẽ ảnh nền + chữ "MENU" pixel art lên panel
    // ────────────────────────────────────────────────────────────────────
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        // Ảnh nền
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                            RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        if (backgroundImage != null) {
            g2.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        } else {
            g2.setColor(new Color(30, 55, 30));
            g2.fillRect(0, 0, getWidth(), getHeight());
        }

        // ── Chữ "MENU" pixel art ──────────────────────────────────────
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                            RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);

        int W = getWidth(), H = getHeight();
        int fontSize   = (int)(H * 0.052);
        Font pixelFont = new Font("Monospaced", Font.BOLD, fontSize);
        g2.setFont(pixelFont);
        FontMetrics fm = g2.getFontMetrics();
        String title   = "MENU";
        int tx = (W - fm.stringWidth(title)) / 2;
        int ty = (int)(H * 0.588);

        g2.setColor(TEXT_OUTLINE);
        for (int dx = -3; dx <= 3; dx++)
            for (int dy = -3; dy <= 3; dy++)
                if (dx != 0 || dy != 0)
                    g2.drawString(title, tx + dx, ty + dy);

        g2.setColor(TEXT_FILL);
        g2.drawString(title, tx, ty);
    }

    public JButton getStartButton() { return startButton; }
    public JButton getExitButton()  { return exitButton;  }
}