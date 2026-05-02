package UIandRender;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

// 1. Đổi tên class thành Menu
public class Menu extends JPanel {
    private JButton startButton;
    private JButton exitButton;
    private BufferedImage backgroundImage;

    // 2. Đổi tên hàm khởi tạo thành Menu()
    public Menu() {
        // TẢI ẢNH NỀN
        try {
            backgroundImage = ImageIO.read(new File("src/images/menu_bg.png")); 
        } catch (IOException e) {
            System.out.println("Lỗi: Không tìm thấy ảnh nền!");
        }

        // THIẾT LẬP LAYOUT
        this.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        
        Font menuFont = new Font("Aerial", Font.BOLD, 50);

        // CẤU HÌNH NÚT START
        startButton = createTransparentButton("Start", menuFont);
        
        gbc.gridx = 0; 
        gbc.gridy = 0; 
        gbc.insets = new Insets(300, 0, 10, 0); 
        this.add(startButton, gbc);

        // CẤU HÌNH NÚT THOÁT
        exitButton = createTransparentButton("Exit", menuFont);
        
        gbc.gridy = 1; 
        gbc.insets = new Insets(20, 0, 0, 0); 
        this.add(exitButton, gbc);
    }

    private JButton createTransparentButton(String text, Font font) {
        JButton btn = new JButton(text);
        btn.setFont(font);
        btn.setForeground(new Color(139, 69, 19));
        
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        return btn;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImage != null) {
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        } else {
            g.setColor(new Color(35, 35, 35));
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    public JButton getStartButton() {
        return startButton;
    }

    public JButton getExitButton() {
        return exitButton;
    }
}