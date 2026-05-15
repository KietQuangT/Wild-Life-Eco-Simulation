
import java.awt.CardLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JFrame;
import javax.swing.JPanel;

import SimulationEngine.SimulationEngine;
import UIandRender.BasicRenderer;
import UIandRender.Menu;
import UIandRender.Setup;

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
        frame.setSize(width, height);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);

        menuScreen = new Menu();
        gameScreen = new BasicRenderer();
        setupScreen = new Setup();

        cardPanel.add(menuScreen, "MENU");
        cardPanel.add(gameScreen, "GAME");
        cardPanel.add(setupScreen, "SETUP");
        frame.add(cardPanel);

        menuScreen.getStartButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(cardPanel, "SETUP");
            }
        });

        setupScreen.getEnterButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                double forestRatio = setupScreen.getForestRatio();
                double lakeRatio = setupScreen.getLakeRatio();
                int rabbits = setupScreen.getRabbitCount();
                int wolves = setupScreen.getWolfCount();
                int trees = setupScreen.getTreeCount();
                int grass = setupScreen.getGlassCount();
                int fish  = setupScreen.getFishCount();
                int alga  = setupScreen.getAlgaCount();
                startGame(forestRatio, lakeRatio, rabbits, wolves, trees, grass, fish, alga);
            }
        });

        setupScreen.getReturnButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(cardPanel, "MENU");
            }
        });

        menuScreen.getExitButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });

        gameScreen.setOnReturnToMenu(new Runnable() {
            @Override
            public void run() {
                cardLayout.show(cardPanel, "MENU");
                if (engine != null) {
                    engine.stopEngine();
                    engine = null;
                }
            }
        });

        cardLayout.show(cardPanel, "MENU");
        frame.setVisible(true);
        gameScreen.setPauseCallbacks(
                () -> {
                    if (engine != null) {
                        engine.setPaused(true);
                    }
                },
                () -> {
                    if (engine != null) {
                        engine.setPaused(false);
                    }
                });
    }

    private void startGame(double forest, double lake, int rabbits, int wolves, int trees, int grass, int fish, int alga) {
        if (engine != null) {
            engine.stopEngine();
            engine = null;
        }
        cardLayout.show(cardPanel, "GAME");

        new Thread(new Runnable() {
            @Override
            public void run() {
                engine = new SimulationEngine(gameScreen, forest, lake, rabbits, wolves, trees, grass, fish, alga);
                engine.gameLoop();
            }
        }).start();
    }

    public static void main(String[] args) {
        new Main(800, 600);
    }
}
