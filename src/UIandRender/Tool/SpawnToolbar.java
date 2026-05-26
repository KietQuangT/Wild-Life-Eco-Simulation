package UIandRender.Tool;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;

/**
 * SpawnToolbar — thanh công cụ chứa 2 nút spawn mầm cây và đá.
 * Mỗi nút tự vẽ icon bằng Graphics2D (không dùng emoji để đảm bảo render đúng
 * trên mọi JDK / OS).
 *
 * Cách dùng:
 *   SpawnToolbar toolbar = new SpawnToolbar();
 *   toolbar.setBounds(180, 10, 110, 50);
 *   renderer.add(toolbar);
 *   toolbar.setOnSpawnSeedling(() -> { ... });
 *   toolbar.setOnSpawnStone(()   -> { ... });
 */
public class SpawnToolbar extends JPanel {

    // ── Màu sắc chung ────────────────────────────────────────────────────────
    private static final Color CLR_INACTIVE = new Color(50, 55, 65);
    private static final Color CLR_ACTIVE   = new Color(60, 180, 90);
    private static final Color CLR_OK       = new Color(50, 230, 80);
    private static final Color CLR_FAIL     = new Color(220, 60, 60);
    private static final Color CLR_BORDER   = new Color(90, 95, 110);

    private static final int BTN_SIZE    = 50;   // chiều rộng + cao mỗi nút
    private static final int BTN_GAP     = 8;    // khoảng cách giữa 2 nút
    private static final int PANEL_W     = BTN_SIZE * 2 + BTN_GAP;
    private static final int PANEL_H     = BTN_SIZE;
    private static final int FEEDBACK_MS = 320;  // thời gian flash màu phản hồi

    // ── Trạng thái active ────────────────────────────────────────────────────
    public enum Mode { NONE, SEEDLING, STONE }
    private Mode activeMode = Mode.NONE;

    // ── Hai nút bấm ──────────────────────────────────────────────────────────
    private final IconButton btnSeedling;
    private final IconButton btnStone;

    // ── Callback ra ngoài ────────────────────────────────────────────────────
    private Runnable onSpawnSeedling;
    private Runnable onSpawnStone;

    // ── Callback thông báo mode thay đổi (BasicRenderer lắng nghe) ───────────
    private java.util.function.Consumer<Mode> onModeChanged;

    // =========================================================================
    public SpawnToolbar() {
        setLayout(null);
        setOpaque(false);
        setPreferredSize(new Dimension(PANEL_W, PANEL_H));

        // -- Nút mầm cây --
        btnSeedling = new IconButton(IconButton.Kind.TREE);
        btnSeedling.setToolTipText("Spawn mầm cây  (click phải lên bản đồ)");
        btnSeedling.setBounds(0, 0, BTN_SIZE, BTN_SIZE);
        btnSeedling.addActionListener(e -> toggle(Mode.SEEDLING));
        add(btnSeedling);

        // -- Nút đá --
        btnStone = new IconButton(IconButton.Kind.STONE);
        btnStone.setToolTipText("Spawn đá  (click phải lên bản đồ)");
        btnStone.setBounds(BTN_SIZE + BTN_GAP, 0, BTN_SIZE, BTN_SIZE);
        btnStone.addActionListener(e -> toggle(Mode.STONE));
        add(btnStone);
    }

    // ── API công khai ─────────────────────────────────────────────────────────

    /** Gắn callback khi người dùng bấm nút mầm cây và đang ở SEEDLING mode. */
    public void setOnSpawnSeedling(Runnable r) { this.onSpawnSeedling = r; }

    /** Gắn callback khi người dùng bấm nút đá và đang ở STONE mode. */
    public void setOnSpawnStone(Runnable r) { this.onSpawnStone = r; }

    /** Lắng nghe sự kiện đổi mode (NONE / SEEDLING / STONE). */
    public void setOnModeChanged(java.util.function.Consumer<Mode> listener) {
        this.onModeChanged = listener;
    }

    /** Trả về mode hiện tại. */
    public Mode getActiveMode() { return activeMode; }

    /**
     * Gọi sau mỗi lần thực hiện spawn để flash màu phản hồi lên nút.
     * @param success true = xanh (thành công), false = đỏ (bị chặn)
     */
    public void flashFeedback(boolean success) {
        IconButton activeBtn = (activeMode == Mode.SEEDLING) ? btnSeedling : btnStone;
        activeBtn.flashColor(success ? CLR_OK : CLR_FAIL, FEEDBACK_MS,
                             CLR_ACTIVE);   // sau flash trở về màu active
    }

    /**
     * Tắt spawn mode từ bên ngoài (ví dụ khi game pause / return to menu).
     */
    public void resetMode() {
        activeMode = Mode.NONE;
        refreshButtonColors();
        fireModeChanged();
    }

    // ── Logic nội bộ ──────────────────────────────────────────────────────────

    private void toggle(Mode clicked) {
        activeMode = (activeMode == clicked) ? Mode.NONE : clicked;
        refreshButtonColors();
        fireModeChanged();
    }

    private void refreshButtonColors() {
        btnSeedling.setActiveState(activeMode == Mode.SEEDLING);
        btnStone.setActiveState(activeMode == Mode.STONE);
    }

    private void fireModeChanged() {
        if (onModeChanged != null) onModeChanged.accept(activeMode);
    }

    // =========================================================================
    // Inner class: nút bấm với icon tự vẽ
    // =========================================================================
    static class IconButton extends JButton {

        enum Kind { TREE, STONE }

        private final Kind kind;
        private boolean isActive = false;

        IconButton(Kind kind) {
            this.kind = kind;
            setFocusPainted(false);
            setContentAreaFilled(false);  // tự vẽ nền
            setBorderPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        void setActiveState(boolean active) {
            this.isActive = active;
            repaint();
        }

        /** Flash màu temporaly rồi trở lại màu `restoreColor`. */
        void flashColor(Color flash, int durationMs, Color restore) {
            // Dùng cờ tạm — vẽ bằng flashColor trong paint, reset sau timer
            this.flashClr = flash;
            this.flashing = true;
            repaint();
            javax.swing.Timer t = new javax.swing.Timer(durationMs, e -> {
                flashing = false;
                repaint();
            });
            t.setRepeats(false);
            t.start();
        }

        private Color flashClr = CLR_OK;
        private boolean flashing = false;

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth(), h = getHeight();

            // ── Nền nút ──────────────────────────────────────────────────────
            Color bg = flashing ? flashClr
                     : isActive ? CLR_ACTIVE
                                : CLR_INACTIVE;
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, w, h, 10, 10);

            // ── Viền ─────────────────────────────────────────────────────────
            g2.setColor(isActive ? CLR_ACTIVE.brighter() : CLR_BORDER);
            g2.setStroke(new BasicStroke(1.4f));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);

            // ── Icon ─────────────────────────────────────────────────────────
            if (kind == Kind.TREE) drawTreeIcon(g2, w, h);
            else                   drawStoneIcon(g2, w, h);

            g2.dispose();
        }

        // ── Vẽ icon cây (tán tròn + thân) ────────────────────────────────────
        private void drawTreeIcon(Graphics2D g2, int w, int h) {
            int cx = w / 2;

            // Tán lá — 3 lớp oval chồng nhau để có độ sâu
            int[] crownY  = { h / 2 - 6,  h / 2 - 12, h / 2 - 18 };
            int[] crownW  = { 28, 22, 16 };
            int[] crownH  = { 14, 13, 12 };
            Color[] leafClr = {
                new Color(34, 139, 34),
                new Color(50, 170, 50),
                new Color(80, 200, 80)
            };
            for (int i = 0; i < 3; i++) {
                g2.setColor(leafClr[i]);
                g2.fillOval(cx - crownW[i] / 2, crownY[i] - crownH[i] / 2,
                            crownW[i], crownH[i]);
            }
            // Đường viền tán
            g2.setColor(new Color(20, 100, 20, 160));
            g2.setStroke(new BasicStroke(1f));
            g2.drawOval(cx - crownW[0] / 2, crownY[0] - crownH[0] / 2,
                        crownW[0], crownH[0]);

            // Thân cây
            int trunkX = cx - 3, trunkY = h / 2 + 2, trunkW = 6, trunkH = 12;
            g2.setColor(new Color(101, 67, 33));
            g2.fillRoundRect(trunkX, trunkY, trunkW, trunkH, 3, 3);
            g2.setColor(new Color(70, 40, 10, 180));
            g2.setStroke(new BasicStroke(0.8f));
            g2.drawRoundRect(trunkX, trunkY, trunkW, trunkH, 3, 3);

            // Bóng đổ nhỏ dưới gốc
            g2.setColor(new Color(0, 0, 0, 40));
            g2.fillOval(cx - 6, trunkY + trunkH - 1, 12, 4);
        }

        // ── Vẽ icon đá (khối polygon có góc cạnh) ────────────────────────────
        private void drawStoneIcon(Graphics2D g2, int w, int h) {
            int cx = w / 2, cy = h / 2 + 2;

            // Hình đa giác chính (giống tảng đá)
            int[] xs = { cx - 14, cx - 10, cx - 4,  cx + 6,  cx + 14, cx + 10, cx - 8  };
            int[] ys = { cy + 6,  cy - 8,  cy - 14, cy - 12, cy + 0,  cy + 8,  cy + 8  };

            // Bóng (dịch xuống 2px)
            int[] sxs = new int[xs.length], sys = new int[ys.length];
            for (int i = 0; i < xs.length; i++) { sxs[i] = xs[i] + 2; sys[i] = ys[i] + 2; }
            g2.setColor(new Color(0, 0, 0, 50));
            g2.fillPolygon(sxs, sys, xs.length);

            // Nền đá
            g2.setColor(new Color(130, 130, 140));
            g2.fillPolygon(xs, ys, xs.length);

            // Sáng phía trên trái
            int[] hxs = { cx - 10, cx - 6, cx + 2,  cx - 4  };
            int[] hys = { cy - 5,  cy - 12, cy - 10, cy - 1  };
            g2.setColor(new Color(200, 200, 210, 180));
            g2.fillPolygon(hxs, hys, hxs.length);

            // Viền đá
            g2.setColor(new Color(70, 70, 80));
            g2.setStroke(new BasicStroke(1.4f));
            g2.drawPolygon(xs, ys, xs.length);

            // Vết nứt nhỏ cho chân thực
            g2.setColor(new Color(80, 80, 90, 200));
            g2.setStroke(new BasicStroke(0.9f));
            g2.drawLine(cx, cy - 4, cx + 5, cy + 3);
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(BTN_SIZE, BTN_SIZE);
        }
    }
}