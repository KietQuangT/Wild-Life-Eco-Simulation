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

 // --- Bieu do so con song theo phut (PHIÊN BẢN CÓ TƯƠNG TÁC TẮT/BẬT) ---
    static class PopulationChartPanel extends JPanel {
        private List<PopulationSnapshot> data = List.of();
        private static final Map<String, Color> COLORS = Map.of(
                "Rabbit", new Color(240, 240, 240),
                "Wolf", new Color(220, 80, 80),
                "Elephant", new Color(160, 160, 160),
                "Fish", new Color(80, 160, 255));

        // Lưu trạng thái bật/tắt của từng loài
        private final Map<String, Boolean> visibleSpecies = new java.util.HashMap<>();
        // Lưu vùng click chuột của từng chú thích
        private final Map<String, java.awt.Rectangle> legendBounds = new java.util.HashMap<>();

        public PopulationChartPanel() {
            // Mặc định bật hiển thị tất cả
            for (String sp : EcologyStats.TRACKED_SPECIES) {
                visibleSpecies.put(sp, true);
            }

            // Xử lý sự kiện Click chuột để Tắt/Bật
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    for (Map.Entry<String, java.awt.Rectangle> entry : legendBounds.entrySet()) {
                        if (entry.getValue().contains(e.getPoint())) {
                            String sp = entry.getKey();
                            visibleSpecies.put(sp, !visibleSpecies.get(sp)); // Đảo trạng thái
                            repaint(); // Vẽ lại biểu đồ
                            break;
                        }
                    }
                }
            });

            // Đổi con trỏ chuột thành hình bàn tay khi di chuột vào chú thích
            addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
                @Override
                public void mouseMoved(java.awt.event.MouseEvent e) {
                    boolean hover = false;
                    for (java.awt.Rectangle rect : legendBounds.values()) {
                        if (rect.contains(e.getPoint())) {
                            hover = true;
                            break;
                        }
                    }
                    setCursor(hover ? java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR)
                                    : java.awt.Cursor.getDefaultCursor());
                }
            });
        }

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
            
            int padL = 48; 
            int padR = 20;
            int padT = 36;
            int padB = 65;

            g2.setColor(new Color(28, 32, 40));
            g2.fillRect(0, 0, w, h);

            g2.setColor(Color.LIGHT_GRAY);
            g2.setFont(new Font("Arial", Font.BOLD, 14));
            g2.drawString("Số lượng (CLICK vào tên loài ở dưới để Bật/Tắt)", padL, 22);

            if (data == null || data.isEmpty()) {
                g2.drawString("Chưa có dữ liệu — chơi thêm để ghi nhận...", padL, h / 2);
                return;
            }

            // 1. CHỈ TÍNH TOÁN TRỤC Y CHO NHỮNG LOÀI ĐANG ĐƯỢC BẬT HIỂN THỊ
            int maxY = 1;
            int minX = data.get(0).gameMinute();
            int maxX = data.get(data.size() - 1).gameMinute();
            for (PopulationSnapshot snap : data) {
                for (String sp : EcologyStats.TRACKED_SPECIES) {
                    if (!visibleSpecies.get(sp)) continue; // Bỏ qua loài đang tắt
                    maxY = Math.max(maxY, snap.aliveCounts().getOrDefault(sp, 0));
                    maxY = Math.max(maxY, snap.cumulativeDeaths().getOrDefault(sp, 0));
                }
            }
            if (maxX == minX) maxX = minX + 1;

            int chartW = w - padL - padR;
            int chartH = h - padT - padB;

            // 2. VẼ LƯỚI NGANG (GRID)
            g2.setFont(new Font("Arial", Font.PLAIN, 11));
            for (int i = 0; i <= 4; i++) {
                int yLine = padT + chartH - (i * chartH / 4);
                int val = i * maxY / 4;
                if (i > 0 && i < 4) {
                    g2.setColor(new Color(60, 65, 75));
                    g2.drawLine(padL, yLine, padL + chartW, yLine);
                }
                g2.setColor(new Color(140, 145, 155));
                String yLabel = String.valueOf(val);
                int labelW = g2.getFontMetrics().stringWidth(yLabel);
                g2.drawString(yLabel, padL - labelW - 8, yLine + 4); 
            }

            g2.setColor(new Color(70, 75, 85));
            g2.drawRect(padL, padT, chartW, chartH);

            // 3. VẼ ĐƯỜNG BIỂU ĐỒ (Chỉ vẽ con nào đang BẬT)
            for (String species : EcologyStats.TRACKED_SPECIES) {
                if (!visibleSpecies.get(species)) continue; // Nếu tắt thì không vẽ line

                Color c = COLORS.getOrDefault(species, Color.WHITE);
                
                // Vẽ nét đứt (chết)
                g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 120)); 
                g2.setStroke(new java.awt.BasicStroke(1.5f, java.awt.BasicStroke.CAP_ROUND,
                        java.awt.BasicStroke.JOIN_ROUND, 0, new float[] { 5, 5 }, 0));
                drawSeries(g2, data, species, false, minX, maxX, maxY, padL, padT, chartW, chartH, c);
                
                // Vẽ nét liền (sống)
                g2.setColor(c);
                g2.setStroke(new java.awt.BasicStroke(2.5f)); // Nét đậm hơn chút
                drawSeries(g2, data, species, true, minX, maxX, maxY, padL, padT, chartW, chartH, c);
            }

            g2.setColor(new Color(140, 145, 155));
            String textMinX = minX + "p";
            String textMaxX = maxX + "p";
            g2.drawString(textMinX, padL, padT + chartH + 18);
            g2.drawString(textMaxX, padL + chartW - g2.getFontMetrics().stringWidth(textMaxX), padT + chartH + 18);

            // 4. VẼ CHÚ THÍCH CÓ NÚT BẤM
            int legendY = padT + chartH + 38;
            int lx = padL;
            PopulationSnapshot lastSnap = data.get(data.size() - 1);
            legendBounds.clear(); // Reset hitbox
            
            for (String species : EcologyStats.TRACKED_SPECIES) {
                boolean isVis = visibleSpecies.get(species);
                int alive = lastSnap.aliveCounts().getOrDefault(species, 0);
                int dead = lastSnap.cumulativeDeaths().getOrDefault(species, 0);

                Color baseColor = COLORS.getOrDefault(species, Color.WHITE);
                // Nếu bị tắt, làm mờ màu đi để ngầm hiểu là đang ẩn
                g2.setColor(isVis ? baseColor : new Color(80, 85, 95));
                g2.fillRect(lx, legendY, 12, 12);
                
                g2.setColor(isVis ? Color.WHITE : new Color(120, 125, 135));
                g2.setFont(new Font("Arial", isVis ? Font.BOLD : Font.PLAIN, 12));
                
                String legendText = String.format("%s (S:%d | C:%d)", species, alive, dead);
                g2.drawString(legendText, lx + 18, legendY + 11);
                
                // Lưu lại vùng hitbox để click chuột
                int textW = g2.getFontMetrics().stringWidth(legendText);
                legendBounds.put(species, new java.awt.Rectangle(lx, legendY - 2, textW + 20, 16));
                
                lx += 150; 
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
                int px = padL + (int) ((snap.gameMinute() - minX) * (long) chartW / (Math.max(maxX - minX, 1)));
                int py = padT + chartH - (int) (count * (long) chartH / Math.max(maxY, 1)); 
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
