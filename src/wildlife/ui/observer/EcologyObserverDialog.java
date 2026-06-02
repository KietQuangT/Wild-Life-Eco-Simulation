package wildlife.ui.observer;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;

import wildlife.environment.Environment;
import wildlife.simulation.EcologyStats;
import wildlife.simulation.EcologyStats.PopulationSnapshot;

/**
 * Cửa sổ quan sát: đồ thị quần thể, chết theo chiến lược, bảng ăn/uống/chết.
 */
public class EcologyObserverDialog extends JDialog {

    private final Environment env;
    private final PopulationChartPanel populationChart = new PopulationChartPanel();
    private final StrategyDeathChartPanel strategyChart = new StrategyDeathChartPanel();
    private final DefaultTableModel tableModel;
    private final JTable statsTable;
    private Timer refreshTimer;
    private Runnable onCloseHandler;

    public EcologyObserverDialog(Window owner, Environment env) {
        super(owner, "Quan sát sinh thái", Dialog.ModalityType.MODELESS);
        this.env = env;

        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                if (onCloseHandler != null) {
                    onCloseHandler.run();
                }
            }
        });

        setSize(820, 620);
        setLocationRelativeTo(owner);
        getContentPane().setBackground(new Color(32, 36, 44));

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Arial", Font.BOLD, 13));

        tabs.addTab("Quần thể theo thời gian", populationChart);
        tabs.addTab("Chết theo chiến lược", strategyChart);

        tableModel = new DefaultTableModel(
                new String[] { "Loài", "Đang sống", "Ăn", "Uống", "Chết" }, 0);
        statsTable = new JTable(tableModel);
        statsTable.setFont(new Font("Arial", Font.PLAIN, 13));
        statsTable.setRowHeight(26);
        statsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        JScrollPane tableScroll = new JScrollPane(statsTable);
        tableScroll.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        tabs.addTab("Bảng ghi nhận", tableScroll);

        JLabel hint = new JLabel(
                "Dữ liệu cập nhật khi mở cửa sổ. Trục X = phút game.",
                SwingConstants.CENTER);
        hint.setForeground(new Color(180, 185, 195));
        hint.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));

        getContentPane().add(hint, BorderLayout.NORTH);
        getContentPane().add(tabs, BorderLayout.CENTER);

        JButton backBtn = new JButton("Quay lại Pause");
        backBtn.setFont(new Font("Arial", Font.BOLD, 13));
        backBtn.addActionListener(e -> dispose());
        JPanel south = new JPanel();
        south.setOpaque(false);
        south.setBorder(BorderFactory.createEmptyBorder(8, 8, 10, 8));
        south.add(backBtn);
        getContentPane().add(south, BorderLayout.SOUTH);

        refreshAll();
    }

    public void setOnCloseHandler(Runnable handler) {
        this.onCloseHandler = handler;
    }

    public void showObserver() {
        setVisible(true);
        toFront();
        requestFocus();
        startRefresh();
    }

    private void startRefresh() {
        if (refreshTimer != null) {
            refreshTimer.stop();
        }
        refreshTimer = new Timer(600, e -> refreshAll());
        refreshTimer.start();
    }

    @Override
    public void dispose() {
        if (refreshTimer != null) {
            refreshTimer.stop();
        }
        super.dispose();
    }

    private void refreshAll() {
        EcologyStats stats = EcologyStats.get();
        if (stats == null) {
            return;
        }
        populationChart.setData(stats.getTimeline());
        strategyChart.setData(stats.getDeathsByStrategyMap());
        refreshTable(stats);
        populationChart.repaint();
        strategyChart.repaint();
    }

    private void refreshTable(EcologyStats stats) {
        while (tableModel.getRowCount() > 0) {
            tableModel.removeRow(0);
        }
        for (String species : EcologyStats.TRACKED_SPECIES) {
            tableModel.addRow(new Object[] {
                    species,
                    stats.getAliveNow(env, species),
                    stats.getEatCount(species),
                    stats.getDrinkCount(species),
                    stats.getDeathCount(species)
            });
        }
    }

 // --- Bieu do so con song theo phut ---
    static class PopulationChartPanel extends JPanel {
        private List<PopulationSnapshot> data = List.of();
        private static final Map<String, Color> COLORS = Map.of(
                "Rabbit", new Color(240, 240, 240),
                "Wolf", new Color(220, 80, 80),
                "Elephant", new Color(160, 160, 160),
                "Fish", new Color(80, 160, 255));

        void setData(List<PopulationSnapshot> snapshots) {
            this.data = snapshots != null ? snapshots : List.of();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            
            // Tăng không gian lề để không bị đè chữ
            int padL = 48; 
            int padR = 20;
            int padT = 36;
            int padB = 65; // Đã tăng từ 40 lên 65

            g2.setColor(new Color(28, 32, 40));
            g2.fillRect(0, 0, w, h);

            g2.setColor(Color.LIGHT_GRAY);
            g2.setFont(new Font("Arial", Font.BOLD, 14));
            g2.drawString("Số lượng (nét liền = sống, nét đứt = tổng chết lũy kế)", padL, 22);

            if (data == null || data.isEmpty()) {
                g2.drawString("Chưa có dữ liệu — chơi thêm để ghi nhận...", padL, h / 2);
                return;
            }

            int maxY = 1;
            int minX = data.get(0).gameMinute();
            int maxX = data.get(data.size() - 1).gameMinute();
            for (PopulationSnapshot snap : data) {
                for (int v : snap.aliveCounts().values()) {
                    maxY = Math.max(maxY, v);
                }
                for (int v : snap.cumulativeDeaths().values()) {
                    maxY = Math.max(maxY, v);
                }
            }
            if (maxX == minX) {
                maxX = minX + 1;
            }

            int chartW = w - padL - padR;
            int chartH = h - padT - padB;

            // --- 1. VẼ LƯỚI NGANG (GRID) VÀ SỐ TRỤC Y ---
            g2.setFont(new Font("Arial", Font.PLAIN, 11));
            for (int i = 0; i <= 4; i++) {
                int yLine = padT + chartH - (i * chartH / 4);
                int val = i * maxY / 4;
                
                // Vẽ vạch kẻ ngang mờ (bỏ vạch trên cùng và dưới cùng)
                if (i > 0 && i < 4) {
                    g2.setColor(new Color(60, 65, 75));
                    g2.drawLine(padL, yLine, padL + chartW, yLine);
                }
                
                // Ghi chỉ số y-axis
                g2.setColor(new Color(140, 145, 155));
                String yLabel = String.valueOf(val);
                int labelW = g2.getFontMetrics().stringWidth(yLabel);
                g2.drawString(yLabel, padL - labelW - 8, yLine + 4); 
            }

            // Vẽ khung bọc ngoài
            g2.setColor(new Color(70, 75, 85));
            g2.drawRect(padL, padT, chartW, chartH);

            // --- 2. VẼ DATA LINE ---
            for (String species : EcologyStats.TRACKED_SPECIES) {
                Color c = COLORS.getOrDefault(species, Color.WHITE);
                
                // Vẽ nét đứt (chết) trước cho chìm xuống dưới
                g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 120)); // Làm mờ đi
                g2.setStroke(new java.awt.BasicStroke(1.5f, java.awt.BasicStroke.CAP_ROUND,
                        java.awt.BasicStroke.JOIN_ROUND, 0, new float[] { 5, 5 }, 0));
                drawSeries(g2, data, species, false, minX, maxX, maxY, padL, padT, chartW, chartH, c);
                
                // Vẽ nét liền (sống) sau đè lên cho nổi bật
                g2.setColor(c);
                g2.setStroke(new java.awt.BasicStroke(2.2f)); // Vẽ nét đậm hơn xíu
                drawSeries(g2, data, species, true, minX, maxX, maxY, padL, padT, chartW, chartH, c);
            }

            // --- 3. VẼ CHỈ SỐ TRỤC X ---
            g2.setColor(new Color(140, 145, 155));
            String textMinX = minX + "p";
            String textMaxX = maxX + "p";
            g2.drawString(textMinX, padL, padT + chartH + 18);
            g2.drawString(textMaxX, padL + chartW - g2.getFontMetrics().stringWidth(textMaxX), padT + chartH + 18);

            // --- 4. VẼ CHÚ THÍCH KÈM THEO THỐNG KÊ CHI TIẾT ---
            int legendY = padT + chartH + 38; // Đẩy hẳn xuống dưới cho thoáng
            int lx = padL;
            PopulationSnapshot lastSnap = data.get(data.size() - 1);
            
            for (String species : EcologyStats.TRACKED_SPECIES) {
                int alive = lastSnap.aliveCounts().getOrDefault(species, 0);
                int dead = lastSnap.cumulativeDeaths().getOrDefault(species, 0);

                g2.setColor(COLORS.getOrDefault(species, Color.WHITE));
                g2.fillRect(lx, legendY, 12, 12);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Arial", Font.BOLD, 12));
                
                // Ghi Tên và con số trực tiếp: "S: Sống | C: Chết"
                String legendText = String.format("%s (S:%d | C:%d)", species, alive, dead);
                g2.drawString(legendText, lx + 18, legendY + 11);
                
                lx += 150; // Dãn cách chữ để không bị đè
            }
        }

        private static void drawSeries(Graphics2D g2, List<PopulationSnapshot> data, String species,
                boolean aliveSeries, int minX, int maxX, int maxY,
                int padL, int padT, int chartW, int chartH, Color c) {
            int prevPx = -1;
            int prevPy = -1;
            for (PopulationSnapshot snap : data) {
                int count = aliveSeries
                        ? snap.aliveCounts().getOrDefault(species, 0)
                        : snap.cumulativeDeaths().getOrDefault(species, 0);
                int px = padL + (int) ((snap.gameMinute() - minX) * (long) chartW / (maxX - minX));
                int py = padT + chartH - (int) (count * (long) chartH / Math.max(maxY, 1)); // Tránh lỗi chia 0
                if (prevPx >= 0) {
                    g2.drawLine(prevPx, prevPy, px, py);
                }
                prevPx = px;
                prevPy = py;
            }
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(760, 380);
        }
    }

    // --- Bieu do cot: so lan chet khi dang dung chien luoc ---
    static class StrategyDeathChartPanel extends JPanel {
        private Map<String, Integer> data = new LinkedHashMap<>();

        void setData(Map<String, Integer> map) {
            this.data = map != null ? new LinkedHashMap<>(map) : new LinkedHashMap<>();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            int padL = 48;
            int padB = 72;
            int padT = 36;

            g2.setColor(new Color(28, 32, 40));
            g2.fillRect(0, 0, w, h);

            g2.setColor(Color.LIGHT_GRAY);
            g2.setFont(new Font("Arial", Font.BOLD, 14));
            g2.drawString("Số lần chết khi đang dùng chiến lược", padL, 22);

            if (data.isEmpty()) {
                g2.drawString("Chưa có dữ liệu chết ghi nhận...", padL, h / 2);
                return;
            }

            int max = data.values().stream().mapToInt(Integer::intValue).max().orElse(1);
            int n = data.size();
            int chartW = w - padL - 24;
            int chartH = h - padT - padB;
            int barW = Math.max(24, chartW / Math.max(n, 1) - 8);
            int i = 0;
            int x0 = padL + 8;

            for (Map.Entry<String, Integer> e : data.entrySet()) {
                int barH = (int) ((long) e.getValue() * chartH / max);
                int x = x0 + i * (barW + 8);
                int y = padT + chartH - barH;
                g2.setColor(new Color(180, 100, 100));
                g2.fillRect(x, y, barW, barH);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Arial", Font.PLAIN, 10));
                String label = e.getKey().replace("Strategy", "");
                g2.drawString(label, x, padT + chartH + 14);
                g2.drawString(String.valueOf(e.getValue()), x, y - 4);
                i++;
            }
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(760, 380);
        }
    }
}
