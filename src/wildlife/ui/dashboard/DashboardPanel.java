package wildlife.ui.dashboard;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.util.Map;
import wildlife.event.EventManager;

public class DashboardPanel extends JPanel {
    private DashboardModel model;
    private int scrollOffset = 0; // Lưu vị trí cuộn hiện tại
    private final int lineHeight = 20; // Khoảng cách giữa các dòng

    public DashboardPanel(DashboardModel model) {
        this.model = model;
        this.setBounds(50, 50, 300, 650);
        this.setOpaque(false); // Trong suốt
        this.setFocusable(true);

        // Lắng nghe sự kiện lăn chuột
        this.addMouseWheelListener(new MouseWheelListener() {
            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                // Tốc độ cuộn: 20 pixels mỗi nấc lăn
                scrollOffset += e.getWheelRotation() * 20;
                
                // Giới hạn không cho cuộn lên trên đỉnh
                if (scrollOffset < 0) scrollOffset = 0;
                
                // Giới hạn cuộn xuống đáy (tạm tính dựa trên số lượng sự kiện)
                int maxScroll = Math.max(0, (EventManager.getEvents().size() * lineHeight) - 300);
                if (scrollOffset > maxScroll) scrollOffset = maxScroll;
                
                repaint(); // Vẽ lại bảng khi cuộn
            }
        });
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
        
        // Vẽ phần thống kê (Population) - Cố định ở trên
        g2.drawString("POPULATION", 10, 25);
        g2.setFont(new Font("Arial", Font.PLAIN, 12));
        int y = 45;
        for (Map.Entry<String, Long> entry : model.getPopulationStats().entrySet()) {
            g2.drawString(entry.getKey() + ": " + entry.getValue(), 20, y);
            y += 20;
        }

        // Vẽ phần sự kiện (Recent Events) - Có cuộn
        g2.setFont(new Font("Arial", Font.BOLD, 14));
        g2.drawString("RECENT EVENTS (Scroll)", 10, y + 20);
        
        // Tạo một vùng cắt (Clip) để không vẽ tràn ra ngoài bảng khi cuộn
        g2.setClip(0, y + 30, getWidth(), 300); 
        
        g2.setFont(new Font("Arial", Font.PLAIN, 12));
        int startY = y + 50 - scrollOffset; // Áp dụng offset vào tọa độ Y
        
        int drawY = startY;
        for (var event : EventManager.getEvents()) {
            g2.drawString("- " + event.getMessage(), 20, drawY);
            drawY += lineHeight;
        }
        
        g2.setClip(null); // Giải phóng vùng cắt sau khi vẽ xong
    }
}