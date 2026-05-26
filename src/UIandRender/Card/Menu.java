package UIandRender.Card;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JPanel;

// 1. Đổi tên class thành Menu
public class Menu extends JPanel {
    private JButton startButton;
    private JButton exitButton;
    private BufferedImage backgroundImage;

    // Màu sắc chủ đạo (Nâu gỗ để hợp với chủ đề hoang dã)
    private final Color NORMAL_COLOR = new Color(139, 69, 19);
    private final Color HOVER_COLOR = new Color(210, 105, 30);

    public Menu() {
        // 1. TẢI ẢNH NỀN (Dùng getResource để đảm bảo chạy được sau khi đóng gói)
        try {
            // Java sẽ tìm trong folder src/images
            backgroundImage = ImageIO.read(getClass().getResource("/images/menu_bg.png")); 
        } catch (Exception e) {
            System.err.println("Lỗi: Không tìm thấy ảnh nền tại src/images/menu_bg.png!");
        }

        // 2. THIẾT LẬP LAYOUT (Dùng GridBagLayout để căn giữa hoàn hảo)
        this.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        
        // Font chữ Arial chuẩn (Sửa lỗi Aerial)
        Font menuFont = new Font("Arial", Font.BOLD, 50);

        // 3. CẤU HÌNH NÚT START
        startButton = createTransparentButton("Start", menuFont);
        
        gbc.gridx = 0; 
        gbc.gridy = 0; 
        // Đẩy nút xuống để không che mất logo "Wild Life" trong ảnh AI của bạn
        gbc.insets = new Insets(300, 0, 10, 0); 
        this.add(startButton, gbc);

        // 4. CẤU HÌNH NÚT THOÁT
        exitButton = createTransparentButton("Exit", menuFont);
        
        gbc.gridy = 1; 
        gbc.insets = new Insets(20, 0, 0, 0); 
        this.add(exitButton, gbc);
    }

    /**
     * Tạo nút bấm trong suốt với hiệu ứng Hover độc đáo
     */
    private JButton createTransparentButton(String text, Font font) {
        JButton btn = new JButton(text);
        btn.setFont(font);
        btn.setForeground(NORMAL_COLOR);
        
        // Làm nút trong suốt hoàn toàn
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // HIỆU ỨNG ANIMATION KHI DI CHUỘT (Hover Effect)
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setForeground(HOVER_COLOR); // Đổi màu sáng hơn
                // Phóng to nhẹ font chữ tạo cảm giác nút đang "tiến lại gần"
                btn.setFont(font.deriveFont(font.getSize() + 4f));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setForeground(NORMAL_COLOR); // Trả về màu gốc
                btn.setFont(font); // Trả về kích cỡ gốc
            }
        });
        
        return btn;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        // Bật khử răng cưa để vẽ ảnh và chữ mịn hơn
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (backgroundImage != null) {
            // Vẽ ảnh bao phủ toàn bộ Panel (Co giãn theo kích thước cửa sổ)
            g2.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        } else {
            // Nền dự phòng nếu lỗi nạp ảnh
            g2.setColor(new Color(35, 35, 35));
            g2.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    // --- GETTERS (Để class Main có thể gán sự kiện chuyển cảnh) ---
    public JButton getStartButton() { return startButton; }
    public JButton getExitButton() { return exitButton; }
}