import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Toolkit;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import SimulationEngine.SimulationEngine;
import UIandRender.Card.BasicRenderer;
import UIandRender.Card.Menu;
import UIandRender.Card.Setup;

public class Main {

    private JFrame frame;
    private JPanel cardPanel;
    private CardLayout cardLayout;

    private Menu menuScreen;
    private BasicRenderer gameScreen;
    private Setup setupScreen;
    private SimulationEngine engine;

    public Main(int width, int height) {
        frame = new JFrame("Hệ Sinh Thái Hoang Dã");
        frame.setUndecorated(true); 
        
        // 2. PHÓNG TO KÍN MÀN HÌNH
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        
        // Cho phép phóng to tối đa cửa sổ khi khởi chạy
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);

        menuScreen = new Menu();
        gameScreen = new BasicRenderer();
        setupScreen = new Setup();

        cardPanel.add(menuScreen, "MENU");
        cardPanel.add(gameScreen, "GAME");
        cardPanel.add(setupScreen, "SETUP");
        frame.add(cardPanel);

        // Sự kiện chuyển từ Menu sang Setup
        menuScreen.getStartButton().addActionListener(e -> cardLayout.show(cardPanel, "SETUP"));

        // Sự kiện khi nhấn Enter từ màn hình Setup
        setupScreen.getEnterButton().addActionListener(e -> {
            double forest = setupScreen.getForestRatio();
            double lake = setupScreen.getLakeRatio();
            int rabbits = setupScreen.getRabbitCount();
            int wolves = setupScreen.getWolfCount();
            int trees = setupScreen.getTreeCount();
            int grass = setupScreen.getGlassCount();
            int fish=setupScreen.getFishCount();
            int alga=setupScreen.getAlgaCount();
            int elephant=setupScreen.getElephantCount();
            int stones=setupScreen.getStoneCount();
            startGame(forest, lake, rabbits, wolves, trees, grass,fish,alga,elephant,stones);
        });

        setupScreen.getReturnButton().addActionListener(e -> cardLayout.show(cardPanel, "MENU"));
        menuScreen.getExitButton().addActionListener(e -> System.exit(0));

        gameScreen.setOnReturnToMenu(() -> {
            cardLayout.show(cardPanel, "MENU");
            stopEngine();
        });

        cardLayout.show(cardPanel, "MENU");
        frame.setVisible(true);

        // Callback cho việc tạm dừng game
        gameScreen.setPauseCallbacks(
            () -> { if (engine != null) engine.setPaused(true); },
            () -> { if (engine != null) engine.setPaused(false); }
        );
    }

    private void startGame(double forest, double lake, int rabbits, int wolves, int trees, int grass,int fish,int alga, int elephant,int stones) {
        stopEngine();
        cardLayout.show(cardPanel, "GAME");

        // ĐỌC KÍCH THƯỚC MÀN HÌNH HỆ THỐNG (Window Screen Size)
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        final int winW = screenSize.width;
        final int winH = screenSize.height;

        System.out.println("Bắt đầu Game với Map hệ thống: " + winW + "x" + winH);

        // Khởi tạo luồng Engine mới
        new Thread(() -> {
            engine = new SimulationEngine(gameScreen, winW, winH, forest, lake, rabbits, wolves, trees, grass, fish,alga, elephant,stones);
            gameScreen.setEngine(engine);
            engine.gameLoop();
        }).start();
    }

    private void stopEngine() {
        if (engine != null) {
            engine.stopEngine();
            engine = null;
            gameScreen.setEngine(null);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main(1280, 720));
    }
}