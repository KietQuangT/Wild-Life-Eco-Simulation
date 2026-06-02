package wildlife;

import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Toolkit;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import wildlife.simulation.SimulationEngine;
import wildlife.ui.card.BasicRenderer;
import wildlife.ui.card.GraphicRenderer;
import wildlife.ui.card.Menu;
import wildlife.ui.card.Setup;
import wildlife.ui.dashboard.DashboardController;
// Import các class mới thuộc package UIandRenderer.Event
import wildlife.ui.dashboard.DashboardModel;
import wildlife.ui.dashboard.DashboardPanel;
import wildlife.ui.sound.SoundManager;


public class Main {
	
	private JFrame frame;
    private JPanel cardPanel;
    private CardLayout cardLayout;

    private Menu menuScreen;
    private Setup setupScreen;
    
    // Khai báo cả 2 loại Renderer
    private BasicRenderer basicRenderer;
    private GraphicRenderer graphicRenderer;
    
    private SimulationEngine engine;
    
    // Khai báo biến global để quản lý Dashboard
    private DashboardPanel dashboard; 

    public Main(int width, int height) {
        frame = new JFrame("Hệ Sinh Thái Hoang Dã");
        frame.setUndecorated(true); 
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);

        menuScreen = new Menu();
        setupScreen = new Setup();
        
        // Khởi tạo 2 màn hình render
        basicRenderer = new BasicRenderer();
        graphicRenderer = new GraphicRenderer();

        // Thêm các thẻ vào CardLayout
        cardPanel.add(menuScreen, "MENU");
        cardPanel.add(setupScreen, "SETUP");
        cardPanel.add(basicRenderer, "GAME_BASIC");
        cardPanel.add(graphicRenderer, "GAME_GRAPHIC");
        
        frame.add(cardPanel);

        // --- CÁC SỰ KIỆN MENU ---
        menuScreen.getStartButton().addActionListener(e -> {
            SoundManager.stopMusic();
            cardLayout.show(cardPanel, "SETUP");
        });
        menuScreen.getExitButton().addActionListener(e -> System.exit(0));
        setupScreen.getReturnButton().addActionListener(e -> {
            cardLayout.show(cardPanel, "MENU");
            SoundManager.playMusic("Backgr.wav");
        });

        setupScreen.getEnterButton().addActionListener(e -> {
            double forest = setupScreen.getForestRatio();
            double lake = setupScreen.getLakeRatio();
            int rabbits = setupScreen.getRabbitCount();
            int wolves = setupScreen.getWolfCount();
            int trees = setupScreen.getTreeCount();
            int grass = setupScreen.getGlassCount();
            int fish = setupScreen.getFishCount();
            int alga = setupScreen.getAlgaCount();
            int elephant = setupScreen.getElephantCount();
            int stones = setupScreen.getStoneCount();
            startGame(forest, lake, rabbits, wolves, trees, grass, fish, alga, elephant, stones);
        });

        // --- CÁC SỰ KIỆN CỦA GAME (Gắn cho cả 2 Renderer) ---
        Runnable onPause = () -> { if (engine != null) engine.setPaused(true); };
        Runnable onResume = () -> { if (engine != null) engine.setPaused(false); };
        Runnable onReturnToMenu = () -> {
            cardLayout.show(cardPanel, "MENU");
            stopEngine();
        };

        basicRenderer.setPauseCallbacks(onPause, onResume);
        graphicRenderer.setPauseCallbacks(onPause, onResume);
        
        basicRenderer.setOnReturnToMenu(onReturnToMenu);
        graphicRenderer.setOnReturnToMenu(onReturnToMenu);
        graphicRenderer.setBasicRenderer(basicRenderer);

        // ==========================================
        // SỰ KIỆN ĐỔI GIAO DIỆN KHI BẤM NÚT 🎨
        // ==========================================
        basicRenderer.setOnSwitchRenderer(() -> {
            cardLayout.show(cardPanel, "GAME_GRAPHIC"); // Lật sang Graphic
            if (engine != null) engine.setRenderer(graphicRenderer); // Báo Engine vẽ lên Graphic
        });

        graphicRenderer.setOnSwitchRenderer(() -> {
            cardLayout.show(cardPanel, "GAME_BASIC"); // Lật sang Basic
            if (engine != null) engine.setRenderer(basicRenderer); // Báo Engine vẽ lên Basic
        });

        // Khởi động vào thẳng Menu
        cardLayout.show(cardPanel, "MENU");
        frame.setVisible(true);
    }

    private void startGame(double forest, double lake, int rabbits, int wolves, int trees, int grass, int fish, int alga, int elephant, int stones) {
        stopEngine();
        SoundManager.playMusic("game_music.wav");

        // Mặc định chạy Basic Renderer trước
        cardLayout.show(cardPanel, "GAME_BASIC");

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        final int winW = screenSize.width;
        final int winH = screenSize.height;

        new Thread(() -> {
            engine = new SimulationEngine(basicRenderer, winW, winH, forest, lake, rabbits, wolves, trees, grass, fish, alga, elephant, stones);
         // Cập nhật tham chiếu engine cho cả 2 UI
            basicRenderer.setEngine(engine);
            graphicRenderer.setEngine(engine);
            // --- TÍCH HỢP DASHBOARD AN TOÀN TRÊN LUỒNG UI ---
            // --- TÍCH HỢP DASHBOARD AN TOÀN TRÊN LUỒNG UI ---
            SwingUtilities.invokeLater(() -> {
                DashboardModel model = new DashboardModel(engine.getEnvironment());
                this.dashboard = new DashboardPanel(model);
                
                // Truyền dashboard vào engine
                engine.setDashboard(this.dashboard);
                
                new DashboardController(this.dashboard, frame);

                // MẸO PRO: Add thẳng vào LayeredPane của JFrame ở Layer 100
                // Dashboard sẽ luôn lơ lửng trên cùng, không bị màn hình game nào đè lên!
                frame.getLayeredPane().add(this.dashboard, Integer.valueOf(100));
                this.dashboard.setVisible(false);
            });

            engine.gameLoop();
        }).start();
    }

    private void stopEngine() {
        if (engine != null) {
            engine.stopEngine();
            engine = null;
            basicRenderer.setEngine(null);
            graphicRenderer.setEngine(null);
            
            // --- XỬ LÝ DỌN DẸP DASHBOARD CŨ ---
            if (this.dashboard != null) {
                // Xóa khỏi LayeredPane của Frame
                frame.getLayeredPane().remove(this.dashboard);
                this.dashboard = null;
                // Cập nhật lại giao diện để dọn sạch rác
                frame.repaint();
            }
        }
    }

    public static void main(String[] args) {
    	SoundManager.playMusic("Backgr.wav");
        SwingUtilities.invokeLater(() -> new Main(1280, 720));
    }
    
    
}