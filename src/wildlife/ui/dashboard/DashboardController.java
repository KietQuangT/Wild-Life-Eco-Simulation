package wildlife.ui.dashboard;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class DashboardController {
    private DashboardPanel panel;
    private Point mouseOffset;

    public DashboardController(DashboardPanel panel, JFrame frame) {
        this.panel = panel;
        this.panel.setFocusable(true); // Đảm bảo bảng có thể nhận sự kiện

        // KeyBindings: Bắt phím F ổn định nhất
        JRootPane rootPane = frame.getRootPane();
        rootPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("F"), "toggleDash");
        rootPane.getActionMap().put("toggleDash", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                panel.setVisible(!panel.isVisible());
            }
        });

        // Kéo thả chuột
        panel.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) { mouseOffset = e.getPoint(); }
        });
        panel.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                panel.setLocation(panel.getX() + e.getX() - mouseOffset.x, 
                                  panel.getY() + e.getY() - mouseOffset.y);
            }
        });
     // Trong DashboardPanel constructor
    }
}