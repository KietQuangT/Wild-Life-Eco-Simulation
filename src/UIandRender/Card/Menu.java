package UIandRender.Card;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import javax.imageio.ImageIO;
import javax.swing.*;

public class Menu extends JPanel {

    private JButton startButton;
    private JButton exitButton;
    private BufferedImage backgroundImage;
    private Font pixelFont;

    // ── Màu chính xác từ ảnh mẫu (đo bằng Python) ──────────────────────
    private static final Color TEXT_FILL    = new Color(189, 127,  73);   // nâu nhạt ấm
    private static final Color TEXT_HOVER   = new Color(215, 155,  95);
    private static final Color TEXT_OUTLINE = new Color(  0,   0,   0);

    private static final Color BTN_FACE  = new Color(218, 215, 203);
    private static final Color BTN_LIGHT = new Color(242, 240, 233);
    private static final Color BTN_MID   = new Color(175, 170, 155);
    private static final Color BTN_DARK  = new Color(110, 105,  90);
    private static final Color BTN_OUTER = new Color( 45,  38,  28);
    private static final Color BTN_RIVET = new Color(195, 192, 180);

    // ── Tỷ lệ vị trí (so với chiều cao màn hình) ──────────────────────────
    // Mặt nước ảnh nền bắt đầu ở ~64% chiều cao
    // MENU baseline : 59%   → ngay dưới chữ WILDLIFE ECO SIMULATION
    // PLAY top      : 62%   → trên mặt nước (bờ cỏ)
    // EXIT top      : 70%   → dưới mặt nước (trong hồ)
    private static final double MENU_BASELINE_RATIO = 0.640;
    private static final double PLAY_TOP_RATIO       = 0.670;
    private static final double EXIT_TOP_RATIO       = 0.760;
    private static final double BTN_W_RATIO          = 0.115;
    private static final double BTN_H_RATIO          = 0.058;

    public Menu() {
        try {
            backgroundImage = ImageIO.read(getClass().getResource("/images/menu_bg.png"));
        } catch (Exception e) {
            System.err.println("Lỗi: Không tìm thấy /images/menu_bg.png");
        }

        try (InputStream is = getClass().getResourceAsStream("/fonts/PressStart2P.ttf")) {
            pixelFont = Font.createFont(Font.TRUETYPE_FONT, is);
            GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(pixelFont);
        } catch (Exception e) {
            pixelFont = new Font("Monospaced", Font.BOLD, 12);
        }

        setLayout(null);
        startButton = buildButton("PLAY");
        exitButton  = buildButton("EXIT");
        add(startButton);
        add(exitButton);

        addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) { layoutButtons(); }
            @Override public void componentShown  (ComponentEvent e) { layoutButtons(); }
        });
    }

    private void layoutButtons() {
        int W = getWidth(), H = getHeight();
        if (W == 0 || H == 0) return;

        int btnW = (int)(W * BTN_W_RATIO);
        int btnH = (int)(H * BTN_H_RATIO);
        int cx   = W / 2;

        startButton.setBounds(cx - btnW/2, (int)(H * PLAY_TOP_RATIO), btnW, btnH);
        exitButton .setBounds(cx - btnW/2, (int)(H * EXIT_TOP_RATIO), btnW, btnH);
    }

    private JButton buildButton(final String label) {
        JButton btn = new JButton() {
            private boolean hovered = false;
            private boolean pressed = false;
            {
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered (MouseEvent e) { hovered = true;  repaint(); }
                    @Override public void mouseExited  (MouseEvent e) { hovered = false; pressed = false; repaint(); }
                    @Override public void mousePressed (MouseEvent e) { pressed = true;  repaint(); }
                    @Override public void mouseReleased(MouseEvent e) { pressed = false; repaint(); }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_OFF);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);

                int W = getWidth(), H = getHeight();
                int b1 = 2, b2 = 4;

                // Viền ngoài đen
                g2.setColor(BTN_OUTER);
                g2.fillRect(0, 0, W, H);

                // Bevel 3D
                if (!pressed) {
                    g2.setColor(BTN_LIGHT); g2.fillRect(b1, b1, W-b1*2, b2); g2.fillRect(b1, b1, b2, H-b1*2);
                    g2.setColor(BTN_DARK);  g2.fillRect(b1, H-b1-b2, W-b1*2, b2); g2.fillRect(W-b1-b2, b1, b2, H-b1*2);
                } else {
                    g2.setColor(BTN_DARK);  g2.fillRect(b1, b1, W-b1*2, b2); g2.fillRect(b1, b1, b2, H-b1*2);
                    g2.setColor(BTN_LIGHT); g2.fillRect(b1, H-b1-b2, W-b1*2, b2); g2.fillRect(W-b1-b2, b1, b2, H-b1*2);
                }

                // Viền trong
                g2.setColor(BTN_MID);
                g2.drawRect(b1+b2, b1+b2, W-(b1+b2)*2-1, H-(b1+b2)*2-1);

                // Mặt nút
                g2.setColor(pressed ? new Color(198,195,183) : hovered ? new Color(232,229,215) : BTN_FACE);
                int fi = b1+b2+1;
                g2.fillRect(fi, fi, W-fi*2, H-fi*2);

                // Đinh tán 4 góc
                int rv = Math.max(3, H/9), rm = b1+b2+3;
                for (int[] p : new int[][]{{rm,rm},{W-rm-rv,rm},{rm,H-rm-rv},{W-rm-rv,H-rm-rv}}) {
                    g2.setColor(BTN_RIVET); g2.fillRect(p[0], p[1], rv, rv);
                    g2.setColor(BTN_DARK);  g2.drawRect(p[0], p[1], rv-1, rv-1);
                }

                // Chữ
                int fontSize = Math.max(8, (int)(H * 0.36));
                g2.setFont(pixelFont.deriveFont(Font.PLAIN, (float) fontSize));
                FontMetrics fm = g2.getFontMetrics();
                int tx = (W - fm.stringWidth(label)) / 2 + (pressed ? 1 : 0);
                int ty = (H - fm.getHeight()) / 2 + fm.getAscent() + (pressed ? 1 : 0);

                g2.setColor(TEXT_OUTLINE);
                for (int[] o : new int[][]{{-1,-1},{0,-1},{1,-1},{-1,0},{1,0},{-1,1},{0,1},{1,1}})
                    g2.drawString(label, tx+o[0], ty+o[1]);

                g2.setColor(hovered ? TEXT_HOVER : TEXT_FILL);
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

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        if (backgroundImage != null) {
            g2.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        } else {
            g2.setColor(new Color(30, 55, 30));
            g2.fillRect(0, 0, getWidth(), getHeight());
        }

        // ── Chữ "MENU" ────────────────────────────────────────────────────
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_OFF);

        int W = getWidth(), H = getHeight();
        int fontSize = (int)(H * 0.055);
        g2.setFont(pixelFont.deriveFont(Font.PLAIN, (float) fontSize));
        FontMetrics fm = g2.getFontMetrics();
        String title = "MENU";
        int tx = (W - fm.stringWidth(title)) / 2;
        int ty = (int)(H * MENU_BASELINE_RATIO);

        // Outline đen dày
        g2.setColor(TEXT_OUTLINE);
        for (int dx = -3; dx <= 3; dx++)
            for (int dy = -3; dy <= 3; dy++)
                if (dx != 0 || dy != 0)
                    g2.drawString(title, tx+dx, ty+dy);

        g2.setColor(TEXT_FILL);
        g2.drawString(title, tx, ty);
    }

    public JButton getStartButton() { return startButton; }
    public JButton getExitButton()  { return exitButton;  }
}