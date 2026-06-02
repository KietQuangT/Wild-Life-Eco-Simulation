package UIandRender.Card;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import javax.swing.*;

import UIandRenderer.Sounds.SoundManager;

/**
 * Màn hình Menu chính - pixel art style khớp với manHinhChinh.png mẫu.
 * Ảnh nền: menu_bg.png (không có UI)
 * UI (MENU label + nút PLAY/EXIT) được vẽ hoàn toàn bằng Java2D.
 */
public class Menu extends JPanel {

    private JButton startButton;
    private JButton exitButton;
    private BufferedImage backgroundImage;
    private JPanel volumeContainer; // Container cho thanh volume
    private BufferedImage volumeBgImage; 

    // ── Màu pixel art lấy thẳng từ ảnh mẫu ──────────────────────────────
    private static final Color TEXT_FILL    = new Color(204, 119,  45);  // cam nâu ấm
    private static final Color TEXT_OUTLINE = new Color( 30,  18,   5);  // đen nâu
    private static final Color BTN_FACE     = new Color(220, 218, 208);  // xám trắng nhạt
    private static final Color BTN_LIGHT    = new Color(240, 239, 232);  // cạnh sáng (trên/trái)
    private static final Color BTN_MID      = new Color(180, 176, 162);  // viền trong giữa
    private static final Color BTN_DARK     = new Color(120, 115, 100);  // cạnh tối (dưới/phải)
    private static final Color BTN_OUTER    = new Color( 55,  50,  40);  // viền ngoài đen
    private static final Color BTN_RIVET    = new Color(200, 198, 188);  // màu đinh tán

    public Menu() {
        setLayout(null);
        
        // Khởi tạo thanh volume
        initVolume();
        
        try {
            backgroundImage = ImageIO.read(getClass().getResource("/images/menu_bg.png"));
        } catch (Exception e) {
            System.err.println("Lỗi: Không tìm thấy /images/menu_bg.png");
        }
        
        try {
            // Nhớ đổi đuôi .jpg hoặc .png cho đúng với file bạn lưu nhé
            volumeBgImage = ImageIO.read(getClass().getResource("/images/volume.png"));
        } catch (Exception e) {
            System.err.println("Lỗi: Không tìm thấy /images/volume.png");
        }

        // Tạo nút
        startButton = buildButton("PLAY");
        exitButton  = buildButton("EXIT");
        
        startButton.addActionListener(e -> SoundManager.playMusic("game_music.wav"));
        exitButton.addActionListener(e -> {
            SoundManager.stopMusic(); 
            System.exit(0);
        });
        
        add(startButton);
        add(exitButton);

        addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) { layoutButtons(); }
            @Override public void componentShown  (ComponentEvent e) { layoutButtons(); }
        });
    }

    private void initVolume() {
        volumeContainer = new JPanel(null);
        volumeContainer.setOpaque(false);
        
        JSlider volumeSlider = new JSlider(0, 100, (int)(SoundManager.getCurrentVolume() * 100));
        volumeSlider.setOpaque(false); // Làm trong suốt slider để nhìn thấy nền bên dưới
        volumeSlider.addChangeListener(e -> SoundManager.setVolume(volumeSlider.getValue() / 100.0f));

        // 3. SỬA LẠI CÁCH VẼ PANEL NỀN
        JPanel borderPanel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (volumeBgImage != null) {
                    // Nếu load được ảnh -> vẽ ảnh ép theo kích thước của thanh volume
                    g.drawImage(volumeBgImage, 0, 0, getWidth(), getHeight(), null);
                } else {
                    // Nếu lỗi không load được ảnh -> vẽ nền pixel cũ để backup
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setColor(BTN_OUTER); g2.fillRect(0, 0, getWidth(), getHeight());
                    g2.setColor(BTN_FACE); g2.fillRect(2, 2, getWidth() - 4, getHeight() - 4);
                }
            }
        };
        borderPanel.setOpaque(false); 
        
        volumeContainer.add(volumeSlider); // Thứ tự add rất quan trọng
        volumeContainer.add(borderPanel);  // Slider add trước sẽ nổi lên trên borderPanel
        add(volumeContainer);
    };
        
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
        
        // Vị trí volume: ngay dưới nút EXIT
        volumeContainer.setBounds(cx - btnW/2, exitY + btnH + 10, btnW, btnH);
        for(Component c : volumeContainer.getComponents()) {
            c.setBounds(0, 0, volumeContainer.getWidth(), volumeContainer.getHeight());
        }
    }

    private JButton buildButton(String label) {
        JButton btn = new JButton() {
            private boolean hovered = false;
            private boolean pressed = false;

            {
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered (MouseEvent e) { hovered = true; repaint(); }
                    @Override public void mouseExited  (MouseEvent e) { hovered = false; pressed = false; repaint(); }
                    @Override public void mousePressed (MouseEvent e) { pressed = true; repaint(); }
                    @Override public void mouseReleased(MouseEvent e) { 
                        pressed = false; repaint(); 
                        SoundManager.playClickSound("click.wav"); 
                    } 
                }); 
            } 

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
                int W = getWidth(), H = getHeight();

                g2.setColor(BTN_OUTER); g2.fillRect(0, 0, W, H);
                int b1 = 2, b2 = 4;
                if (!pressed) {
                    g2.setColor(BTN_LIGHT); g2.fillRect(b1, b1, W - b1*2, b2); g2.fillRect(b1, b1, b2, H - b1*2);
                    g2.setColor(BTN_DARK); g2.fillRect(b1, H - b1 - b2, W - b1*2, b2); g2.fillRect(W - b1 - b2, b1, b2, H - b1*2);
                } else {
                    g2.setColor(BTN_DARK); g2.fillRect(b1, b1, W - b1*2, b2); g2.fillRect(b1, b1, b2, H - b1*2);
                    g2.setColor(BTN_LIGHT); g2.fillRect(b1, H - b1 - b2, W - b1*2, b2); g2.fillRect(W - b1 - b2, b1, b2, H - b1*2);
                }
                g2.setColor(BTN_MID); g2.drawRect(b2+b1, b2+b1, W - (b2+b1)*2 - 1, H - (b2+b1)*2 - 1);
                Color face = hovered ? new Color(235, 232, 218) : (pressed ? new Color(200, 197, 186) : BTN_FACE);
                int fi = b2 + b1 + 1;
                g2.setColor(face); g2.fillRect(fi, fi, W - fi*2, H - fi*2);
                
                // Đinh tán
                int rv = Math.max(3, H/8); int rm = b2 + b1 + 2;
                g2.setColor(BTN_RIVET);
                g2.fillRect(rm, rm, rv, rv); g2.fillRect(W - rm - rv, rm, rv, rv);
                g2.fillRect(rm, H - rm - rv, rv, rv); g2.fillRect(W - rm - rv, H - rm - rv, rv, rv);
                g2.setColor(BTN_DARK);
                g2.drawRect(rm, rm, rv-1, rv-1); g2.drawRect(W - rm - rv, rm, rv-1, rv-1);
                g2.drawRect(rm, H - rm - rv, rv-1, rv-1); g2.drawRect(W - rm - rv, H - rm - rv, rv-1, rv-1);

                // Text
                int fontSize = Math.max(10, (int)(H * 0.42));
                g2.setFont(new Font("Monospaced", Font.BOLD, fontSize));
                FontMetrics fm = g2.getFontMetrics();
                int tx = (W - fm.stringWidth(label)) / 2 + (pressed ? 1 : 0);
                int ty = (H - fm.getHeight()) / 2 + fm.getAscent() + (pressed ? 1 : 0);
                g2.setColor(TEXT_OUTLINE);
                for (int dx = -2; dx <= 2; dx++) for (int dy = -2; dy <= 2; dy++) if (dx != 0 || dy != 0) g2.drawString(label, tx + dx, ty + dy);
                g2.setColor(hovered ? new Color(230, 150, 60) : TEXT_FILL);
                g2.drawString(label, tx, ty);
                g2.dispose();
            }
        };
        btn.setContentAreaFilled(false); btn.setBorderPainted(false); btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR)); btn.setOpaque(false);
        return btn;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        if (backgroundImage != null) g2.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        else { g2.setColor(new Color(30, 55, 30)); g2.fillRect(0, 0, getWidth(), getHeight()); }

        int W = getWidth(), H = getHeight();
        g2.setFont(new Font("Monospaced", Font.BOLD, (int)(H * 0.052)));
        String title = "MENU";
        int tx = (W - g2.getFontMetrics().stringWidth(title)) / 2;
        int ty = (int)(H * 0.588);
        g2.setColor(TEXT_OUTLINE);
        for (int dx = -3; dx <= 3; dx++) for (int dy = -3; dy <= 3; dy++) if (dx != 0 || dy != 0) g2.drawString(title, tx + dx, ty + dy);
        g2.setColor(TEXT_FILL); g2.drawString(title, tx, ty);
    }
    public JButton getStartButton() { return startButton; }
    public JButton getExitButton()  { return exitButton;  }
}