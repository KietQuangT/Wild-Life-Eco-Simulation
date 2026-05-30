package UIandRenderer.Event;

import javax.swing.*;
import java.awt.*;
import java.util.Map;
import Event.EventManager;

public class DashboardPanel extends JPanel {
    private DashboardModel model;

    public DashboardPanel(DashboardModel model) {
        this.model = model;
        this.setBounds(50, 50, 300, 400);
        this.setOpaque(false); // Trong suốt để nhìn thấy game phía sau
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        
        // Vẽ nền mờ
        g2.setColor(new Color(20, 20, 20, 200));
        g2.fillRect(0, 0, getWidth(), getHeight());
        
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 14));
        
        // Vẽ dân số
        g2.drawString("POPULATION", 10, 25);
        int y = 45;
        for (Map.Entry<String, Long> entry : model.getPopulationStats().entrySet()) {
            g2.drawString(entry.getKey() + ": " + entry.getValue(), 20, y);
            y += 20;
        }

        // Vẽ sự kiện
        y += 20;
        g2.drawString("RECENT EVENTS", 10, y);
        y += 20;
        g2.setFont(new Font("Arial", Font.PLAIN, 12));
        for (var event : EventManager.getEvents()) {
            g2.drawString("- " + event.getMessage(), 20, y);
            y += 18;
            if(y > 380) break; // Tránh vẽ quá khung
        }
    }
}