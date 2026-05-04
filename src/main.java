import java.awt.CardLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JFrame;
import javax.swing.JPanel;

import SimulationEngine.SimulationEngine;
import UIandRender.BasicRenderer;
import UIandRender.Menu;
import UIandRender.Setup;

public class main {
    private JFrame frame;
    private JPanel cardPanel; // Panel chính dùng để chứa các màn hình
    private CardLayout cardLayout; // Bộ điều khiển chuyển màn hình

    private Menu menuScreen;
    private BasicRenderer gameScreen;
    private Setup setupScreen;
    private SimulationEngine engine;
    public main(int width, int height) {
        // 1. Tạo Cửa sổ duy nhất
        frame = new JFrame("Hệ Sinh Thái Hoang Dã");
        frame.setSize(width, height);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null); // Hiện cửa sổ ở chính giữa màn hình

        // 2. Khởi tạo CardLayout (Công cụ tráo màn hình)
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);

        // 3. Tạo 2 màn hình
        menuScreen = new Menu();
        gameScreen = new BasicRenderer();
        setupScreen=new Setup();
        // 4. Nhét 2 màn hình vào CardPanel, đặt tên cho dễ gọi
        cardPanel.add(menuScreen, "MENU");
        cardPanel.add(gameScreen, "GAME");
        cardPanel.add(setupScreen,"SETUP");
        // Gắn CardPanel vào cửa sổ
        frame.add(cardPanel);

        // 5. GẮN SỰ KIỆN CHO CÁC NÚT BẤM (Logic quan trọng nhất)
        
        // --- NÚT BẮT ĐẦU ---
        menuScreen.getStartButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(cardPanel, "SETUP"); 
            }
        });
        setupScreen.getEnterButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Lấy toàn bộ thông số người dùng vừa kéo/nhập
                double forestRatio = setupScreen.getForestRatio();
                double lakeRatio = setupScreen.getLakeRatio();
                int rabbits = setupScreen.getRabbitCount();
                int wolves = setupScreen.getWolfCount();
                int trees = setupScreen.getTreeCount();
                int glass=setupScreen.getGlassCount();
                // Truyền thông số đó vào hàm startGame
                startGame(forestRatio, lakeRatio, rabbits, wolves, trees,glass);
            }
        });
        setupScreen.getReturnButton().addActionListener(new ActionListener(){
            @Override
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(cardPanel, "MENU"); 
            }
        });

        // --- NÚT THOÁT (THÊM MỚI Ở ĐÂY) ---
        menuScreen.getExitButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.out.println("Đang thoát chương trình...");
                System.exit(0); // Lệnh ngắt toàn bộ chương trình Java
            }
        });
        gameScreen.setOnReturnToMenu(new Runnable() {
            @Override
            public void run() {
                cardLayout.show(cardPanel, "MENU");
                if (engine != null) {
                    engine.stopEngine();
                    engine = null; // Dọn rác
                }
            }
        });
        // Mặc định lúc mớ	i mở app là hiện MENU
        cardLayout.show(cardPanel, "MENU");
        frame.setVisible(true);
        gameScreen.setPauseCallbacks(
                () -> { if (engine != null) engine.setPaused(true); },
                () -> { if (engine != null) engine.setPaused(false); }
        );
    }

    private void startGame(double forest, double lake, int rabbits, int wolves, int trees,int glass) {
    	if (engine != null) {
            engine.stopEngine();
            engine = null; // Dọn rác
        }
        cardLayout.show(cardPanel, "GAME");
        
        new Thread(new Runnable() {
            @Override
            public void run() {
                // TẠI ĐÂY: Bạn truyền các thông số vào SimulationEngine của bạn
            	engine = new SimulationEngine(gameScreen, forest, lake, rabbits, wolves, trees,glass);
                engine.gameLoop();
            }
        }).start(); 
    }

    // Hàm main để chạy nguyên cái app
    public static void main(String[] args) {
        new main(800, 600);
    }
}