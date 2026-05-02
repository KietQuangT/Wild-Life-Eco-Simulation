package UIandRender;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import Environment.*;
import Entity.*;

public class BasicRenderer extends JPanel implements IRenderer {
    private Environment currentEnv;
    private List<Entity> currentEntities;
    private JButton continueButton;
    private JButton returnButton;
    private Runnable onPause;
    private Runnable onResume;

    public void setPauseCallbacks(Runnable pause, Runnable resume) {
        this.onPause = pause;
        this.onResume = resume;
    }
    // --- THÊM BIẾN NÀY ĐỂ LƯU LỜI DẶN TỪ FILE MAIN ---
    private Runnable onReturnToMenu;

    // --- THÊM HÀM NÀY ĐỂ FILE MAIN TRUYỀN LỆNH VÀO ---
    public void setOnReturnToMenu(Runnable action) {
        this.onReturnToMenu = action;
    }

    // Hàm khởi tạo UI
    public BasicRenderer() {
        // 1. Tắt layout mặc định để đặt nút tự do theo tọa độ (x,y)
        this.setLayout(null); 

        // 2. Tạo nút Bánh răng (Dùng mã Unicode ⚙)
        JButton btnGear = new JButton("\u2261"); 
        btnGear.setFont(new Font("Arial", Font.BOLD, 24));
        btnGear.setBounds(10, 10, 50, 50); // Đặt ở góc trên cùng bên trái
        
        // Làm cho nút đẹp hơn (xóa viền, trong suốt...)
        btnGear.setFocusPainted(false);
        btnGear.setContentAreaFilled(false); 
        
        // 3. Sự kiện khi bấm vào Bánh răng
        btnGear.addActionListener(e -> showPauseMenu());

        this.add(btnGear);
    }

    private void showPauseMenu() {
        // LƯU Ý: Ở đây bạn cần gọi hàm dừng Game Loop (Engine) lại!
        // ví dụ: engine.setPaused(true);
    	if (onPause != null) onPause.run();
        // Tạo một hộp thoại đè lên Frame chính. Mode APPLICATION_MODAL giúp khóa màn hình game lại
        Window parentWindow = SwingUtilities.getWindowAncestor(this);
        JDialog pauseDialog = new JDialog(parentWindow, "Options", Dialog.ModalityType.APPLICATION_MODAL);
        pauseDialog.setSize(300, 150);
        pauseDialog.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 30));
        pauseDialog.setLocationRelativeTo(this); // Hiển thị ở chính giữa màn hình game

        // Tạo 2 nút
        continueButton = new JButton("Continue");
        returnButton = new JButton("Return to Menu");

        // Sự kiện nút Continue
        continueButton.addActionListener(e -> {
            pauseDialog.dispose(); // Tắt bảng
            // LƯU Ý: Gọi hàm tiếp tục Game Loop ở đây!
            // ví dụ: engine.setPaused(false);
            if (onResume != null) onResume.run();
        });
        
        // --- SỬA LẠI SỰ KIỆN NÚT RETURN Ở ĐÂY ---
        returnButton.addActionListener(e -> {
            pauseDialog.dispose(); // Tắt bảng Pause đi trước
            
            // Lôi lời dặn của file main ra chạy (đổi màn hình)
            if (onReturnToMenu != null) {
                onReturnToMenu.run(); 
            }
        });

        pauseDialog.add(continueButton);
        pauseDialog.add(returnButton);
        
        // Hiện bảng lên
        pauseDialog.setVisible(true); 
    }

    @Override
    public void drawMap(Environment env) {
        this.currentEnv = env;
    }

    @Override
    public void drawEntities(List<Entity> entities) {
        this.currentEntities = entities;
    }

    @Override
    public void updateFrame() {
        this.repaint(); // Lệnh chuẩn của Java Swing để yêu cầu vẽ lại màn hình
    }

    // ĐÂY LÀ HÀM QUAN TRỌNG NHẤT: NƠI THỰC SỰ VẼ MỌI THỨ
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g); // Lệnh bắt buộc: Xoá sạch khung hình cũ để vẽ khung mới
        
        // --- 1. VẼ NỀN (MAP) ---
        if (currentEnv != null) {
            Map mixMap = (Map) currentEnv;
            // Dán bức ảnh mapImage lên tọa độ (0,0) của màn hình. Siêu mượt!
            g.drawImage(mixMap.getMapImage(), 0, 0, null); 
        }

        // --- 2. VẼ SINH VẬT ---
        if (currentEntities != null) {
            for (Entity e : currentEntities) {
                if (!e.isAlive()) continue; // Chết rồi thì không vẽ

                // Lấy toạ độ TÂM từ BioLogic ép sang số nguyên
                int x = (int) e.getX();
                int y = (int) e.getY();
                int size = e.getSize();
                
                // --- THÊM 3 DÒNG NÀY ĐỂ DỊCH TÂM ---
                int radius = size / 2;
                int drawX = x - radius; // Lùi về góc trái
                int drawY = y - radius; // Lùi lên góc trên

                // Tính Đa hình (Polymorphism) phát huy tác dụng ở đây:
                if (e instanceof Herbivore) {
                    g.setColor(Color.WHITE); 
                    // THAY x, y BẰNG drawX, drawY
                    g.fillOval(drawX, drawY, size, size); // Động vật ăn cỏ: Hình TRÒN màu Trắng
                    
                } else if (e instanceof Carnivore) {
                    g.setColor(Color.RED); 
                    // THAY x, y BẰNG drawX, drawY
                    g.fillRect(drawX, drawY, size, size); // Ăn thịt (Sói/Hổ): Hình VUÔNG màu Đỏ
                    
                } else if (e instanceof Plant) {
                    g.setColor(Color.YELLOW); 
                    // THAY x, y BẰNG drawX, drawY
                    g.fillOval(drawX, drawY, size, size); // Thực vật: Hình TRÒN NHỎ màu Vàng
                }
            }
        }
    }
    
    // (Đã xóa hàm getReturnButton() gây lỗi đi rồi nhé)
}