package UIandRender;

import javax.swing.*;

import java.awt.*;
import java.util.List;
import Environment.*;
import Entity.*;
import Entity.Animal.Carnivore;
import Entity.Animal.Fish;
import Entity.Animal.Herbivore;
import Entity.Plant.Plant;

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
        if (onPause != null) onPause.run();

        Window parentWindow = SwingUtilities.getWindowAncestor(this);
        JDialog pauseDialog = new JDialog(parentWindow, "Options", Dialog.ModalityType.APPLICATION_MODAL);
        pauseDialog.setUndecorated(true); 
        pauseDialog.setSize(300, 250); // Cho bảng cao lên một chút
        pauseDialog.setLocationRelativeTo(this);

        // 1. TẠO TẤM NỀN CHÍNH (Đen nhạt, có viền trắng)
        JPanel backgroundPanel = new JPanel();
        backgroundPanel.setBackground(new Color(40, 44, 52)); // Màu xám đen hiện đại
        backgroundPanel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 2)); // Viền trắng
        backgroundPanel.setLayout(new GridBagLayout()); // Căn giữa hoàn hảo

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 20, 10, 20); // Khoảng cách giữa các phần tử
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 2. THÊM TIÊU ĐỀ
        JLabel titleLabel = new JLabel("GAME PAUSED", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE); // Chữ trắng
        gbc.gridy = 0;
        backgroundPanel.add(titleLabel, gbc);

        // 3. TẠO VÀ TRANG TRÍ NÚT CONTINUE
        continueButton = new JButton("Continue");
        styleButton(continueButton, new Color(76, 175, 80)); // Nút màu xanh lá
        gbc.gridy = 1;
        backgroundPanel.add(continueButton, gbc);

        // 4. TẠO VÀ TRANG TRÍ NÚT RETURN
        returnButton = new JButton("Return to Menu");
        styleButton(returnButton, new Color(244, 67, 54)); // Nút màu đỏ
        gbc.gridy = 2;
        backgroundPanel.add(returnButton, gbc);

        // Sự kiện nút
        continueButton.addActionListener(e -> {
            pauseDialog.dispose();
            if (onResume != null) onResume.run();
        });

        returnButton.addActionListener(e -> {
            pauseDialog.dispose();
            if (onReturnToMenu != null) onReturnToMenu.run();
        });

        // Gắn tấm nền vào hộp thoại và hiển thị
        pauseDialog.setContentPane(backgroundPanel);
        pauseDialog.setVisible(true);
    }

    // =======================================================
    // HÀM PHỤ ĐỂ "ĐỘ" LẠI GIAO DIỆN NÚT BẤM
    // (Bạn viết hàm này ra ngoài, nằm ngang hàng với hàm showPauseMenu nhé)
    private void styleButton(JButton btn, Color bgColor) {
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false); // Bỏ cái viền chấm chấm xấu xí khi click
        btn.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15)); // Bơm cho nút to ra
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR)); // Trỏ chuột biến thành bàn tay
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
        if (this.currentEnv == null) {
            return; // Nếu chưa có môi trường thì thoát luôn, không vẽ gì hết để tránh lỗi
        }
        Graphics2D g2 = (Graphics2D) g;
        // --- 1. VẼ NỀN (MAP) ---
        if (currentEnv != null) {
            Map mixMap = (Map) currentEnv;
            // Dán bức ảnh mapImage lên tọa độ (0,0) của màn hình. Siêu mượt!
            g.drawImage(mixMap.getMapImage(), 0, 0, null); 
         
        }

        // --- 2. VẼ SINH VẬT ---
        if (currentEntities != null) {
        	g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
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
                    g.setColor(e.getColor()); 
                    // THAY x, y BẰNG drawX, drawY
                    g.fillOval(drawX, drawY, size, size); // Động vật ăn cỏ: Hình TRÒN màu Trắng
                    
                } else if (e instanceof Carnivore) {
                    g.setColor(e.getColor()); 
                    // THAY x, y BẰNG drawX, drawY
                    g.fillRect(drawX, drawY, size, size); // Ăn thịt (Sói/Hổ): Hình VUÔNG màu Đỏ
                    
                } else if (e instanceof Plant) {
                    g.setColor(e.getColor()); 
                    // THAY x, y BẰNG drawX, drawY
                    g.fillOval(drawX, drawY, size, size); // Thực vật: Hình TRÒN NHỎ màu Vàng
                }
                else if (e instanceof Fish) {
                    // Cá: Hình THOI màu Xanh Biển
                    g.setColor(e.getColor());
                    int half = size / 2;
                    int[] fishX = { x,        x + half, x,        x - half };
                    int[] fishY = { y - half, y,        y + half, y        };
                    g.fillPolygon(fishX, fishY, 4);
                }
            }
        }
        if (currentEnv.getClock() != null) {
            String timeStr = currentEnv.getClock().getTimeString();
            g2.setFont(new Font("Segoe UI", Font.BOLD, 18));

            int xUI = 20;
            int yUI = getHeight() - 30; 

            // Vẽ nền mờ (Alpha = 110 cho mờ hơn tý nữa theo ý ông)
            g2.setColor(new Color(0, 0, 0, 110)); 
            g2.fillRoundRect(xUI - 10, yUI - 25, 210, 35, 15, 15);

            // Chữ trắng
            g2.setColor(Color.WHITE);
            g2.drawString(timeStr, xUI, yUI);
        }
    }}