package wildlife.ui.card;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.util.ArrayList;
import java.util.List;

import wildlife.config.SimulationBalance;

public class Setup extends JPanel {

    // ── Màu đồng bộ Menu.java ────────────────────────────────────────────
    private static final Color TEXT_FILL    = new Color(189, 127,  73);
    private static final Color TEXT_HOVER   = new Color(215, 155,  95);
    private static final Color TEXT_OUTLINE = new Color(  0,   0,   0);
    private static final Color MEADOW_COLOR = new Color(116, 195, 101);

    private static final Color BTN_FACE  = new Color(218, 215, 203);
    private static final Color BTN_LIGHT = new Color(242, 240, 233);
    private static final Color BTN_MID   = new Color(175, 170, 155);
    private static final Color BTN_DARK  = new Color(110, 105,  90);
    private static final Color BTN_OUTER = new Color( 45,  38,  28);
    private static final Color BTN_RIVET = new Color(195, 192, 180);

    // Màu nút xám (bottom buttons + spinner −/+) theo ảnh mẫu
    private static final Color GRAY_FACE  = new Color(190, 190, 190);
    private static final Color GRAY_LIGHT = new Color(220, 220, 220);
    private static final Color GRAY_MID   = new Color(140, 140, 140);
    private static final Color GRAY_DARK  = new Color( 80,  80,  80);
    private static final Color GRAY_OUTER = new Color( 30,  30,  30);
    private static final Color WHITE_TEXT = Color.WHITE;

    // ── Fields ───────────────────────────────────────────────────────────
    private Font pixelFont;
    private BufferedImage backgroundImage;

    // Data
    private int forestVal   = SimulationBalance.DEFAULT_FOREST_PERCENT;
    private int lakeVal     = SimulationBalance.DEFAULT_LAKE_PERCENT;
    private int rabbitVal   = SimulationBalance.DEFAULT_RABBITS;
    private int wolfVal     = SimulationBalance.DEFAULT_WOLVES;
    private int treeVal     = SimulationBalance.DEFAULT_TREES;
    private int grassVal    = SimulationBalance.DEFAULT_GRASS;
    private int fishVal     = SimulationBalance.DEFAULT_FISH;
    private int algaVal     = SimulationBalance.DEFAULT_ALGA;
    private int elephantVal = SimulationBalance.DEFAULT_ELEPHANTS;
    private int stoneVal    = SimulationBalance.DEFAULT_STONES;

    // Controls
    private PixelSlider forestSlider;
    private PixelSlider lakeSlider;
    private JButton[] minusBtns = new JButton[8];
    private JButton[] plusBtns  = new JButton[8];
    private JButton defaultButton, enterButton, returnButton;

    // Label row configs: {label, minVal, maxVal}
    private static final String[] SPINNER_LABELS = {
        "RABBIT COUNT:", "WOLF COUNT:", "TREE COUNT:", "GRASS COUNT:",
        "FISH COUNT:", "ALGA COUNT:", "ELEPHANT COUNT:", "STONE COUNT:"
    };
    private static final int[] SPINNER_MAX = {200, 100, 200, 500, 100, 200, 50, 200};

    public Setup() {
        setLayout(null);
        setOpaque(false);

        // Background: dùng BackGroundMenu.png (ảnh đã mờ sẵn)
        try {
            backgroundImage = ImageIO.read(getClass().getResource("/images/BackGroundMenu.png"));
        } catch (Exception e) {
            try {
                backgroundImage = ImageIO.read(getClass().getResource("/images/menu_bg.png"));
            } catch (Exception e2) {
                System.err.println("Setup: không tìm thấy background");
            }
        }

        // Font
        try (InputStream is = getClass().getResourceAsStream("/fonts/PressStart2P.ttf")) {
            pixelFont = Font.createFont(Font.TRUETYPE_FONT, is);
            GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(pixelFont);
        } catch (Exception e) {
            pixelFont = new Font("Monospaced", Font.BOLD, 12);
        }

        // Sliders
        forestSlider = new PixelSlider(0, 100, forestVal);
        forestSlider.addChangeListener(e -> {
            forestVal = forestSlider.getValue();
            if (forestVal + lakeVal > 100) { lakeVal = 100 - forestVal; lakeSlider.setValue(lakeVal); }
            repaint();
        });
        lakeSlider = new PixelSlider(0, 100, lakeVal);
        lakeSlider.addChangeListener(e -> {
            lakeVal = lakeSlider.getValue();
            if (forestVal + lakeVal > 100) { forestVal = 100 - lakeVal; forestSlider.setValue(forestVal); }
            repaint();
        });
        add(forestSlider);
        add(lakeSlider);

        // Spinner −/+ buttons
        for (int i = 0; i < 8; i++) {
            final int idx = i;
            minusBtns[i] = buildSmallButton("−");
            plusBtns[i]  = buildSmallButton("+");
            minusBtns[i].addActionListener(e -> { if (getVal(idx) > 0) { setVal(idx, getVal(idx)-1); repaint(); }});
            plusBtns[i] .addActionListener(e -> { if (getVal(idx) < SPINNER_MAX[idx]) { setVal(idx, getVal(idx)+1); repaint(); }});
            add(minusBtns[i]);
            add(plusBtns[i]);
        }

        // Bottom buttons
        defaultButton = buildButton("AS DEFAULT");
        enterButton   = buildButton("ENTER");
        returnButton  = buildButton("RETURN");
        defaultButton.addActionListener(e -> resetDefaults());
        add(defaultButton); add(enterButton); add(returnButton);

        addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) { layoutAll(); }
            @Override public void componentShown  (ComponentEvent e) { layoutAll(); }
        });
    }

    // ── Layout: căn giữa tất cả như ảnh mẫu ─────────────────────────────
    private void layoutAll() {
        int W = getWidth(), H = getHeight();
        if (W == 0 || H == 0) return;

        int rowH   = (int)(H * 0.068);
        int startY = (int)(H * 0.06);
        int gap    = (int)(H * 0.005);
        int sldH   = (int)(rowH * 0.75);

        // Bottom buttons — 3 nut BANG NHAU, tinh truoc de lay totalBtnW lam chuan can giua
        int btnH      = (int)(H * 0.10);
        int btnW      = (int)(W * 0.17);
        int btnGap    = (int)(W * 0.03);
        int totalBtnW = btnW * 3 + btnGap * 2;
        int bx = (W - totalBtnW) / 2;
        int by = H - btnH - (int)(H * 0.03);
        defaultButton.setBounds(bx,                   by, btnW, btnH);
        enterButton  .setBounds(bx + btnW + btnGap,   by, btnW, btnH);
        returnButton .setBounds(bx + (btnW+btnGap)*2, by, btnW, btnH);

        // Nut -/+ va o so
        int btnSz = (int)(rowH * 0.72);
        int numW  = (int)(W * 0.075);
        int spinW = btnSz + numW + btnSz;  // chieu rong phan controls

        // Can cum row theo totalBtnW:
        // - nut + ket thuc o bx + totalBtnW  (le phai)
        // - nut - bat dau o bx + totalBtnW - spinW  (ctrlX)
        // => label ket thuc o ctrlX - labelToBtn, bat dau o ctrlX - labelToBtn - labelW
        // => blockStartX = bx (can trai voi le trai 3 nut)
        int ctrlX = bx + totalBtnW - spinW;
        int ctrlW = spinW;

        // Font size de tinh labelW
        int fs = Math.max(9, (int)(H * 0.021));
        // Khoang cach label <-> nut -: phan con lai giua bx va ctrlX
        // => labelToBtn = (ctrlX - bx) - labelW; ta muon no hop ly ~20-30% khoang do
        int availLabel = ctrlX - bx;
        int approxLabelW = (int)(15 * fs * 0.65);
        // Khoang cach = phan con lai sau label
        // De can dep: dat labelToBtn = availLabel - approxLabelW
        // nhung min 8px, max 40% availLabel
        int labelToBtn = Math.max(8, availLabel - approxLabelW);

        // Slider
        forestSlider.setBounds(ctrlX, startY + (rowH+gap)*0 + (rowH-sldH)/2, ctrlW, sldH);
        lakeSlider  .setBounds(ctrlX, startY + (rowH+gap)*1 + (rowH-sldH)/2, ctrlW, sldH);

        // Spinner buttons
        for (int i = 0; i < 8; i++) {
            int row = i + 3;
            int y = startY + (rowH+gap)*row + (rowH-btnSz)/2;
            minusBtns[i].setBounds(ctrlX,            y, btnSz, btnSz);
            plusBtns [i].setBounds(ctrlX+btnSz+numW, y, btnSz, btnSz);
        }
    }

    // ── Paint: background + text labels + số spinner ─────────────────────
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        int W = getWidth(), H = getHeight();

        // Background (đã mờ sẵn trong file)
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        if (backgroundImage != null)
            g2.drawImage(backgroundImage, 0, 0, W, H, this);
        else { g2.setColor(new Color(30,50,30)); g2.fillRect(0,0,W,H); }

        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_OFF);

        int rowH   = (int)(H * 0.068);
        int startY = (int)(H * 0.06);
        int gap    = (int)(H * 0.005);

        // Dong bo voi layoutAll() — can theo totalBtnW cua 3 nut duoi
        int btnW_p   = (int)(W * 0.17);
        int btnGap_p = (int)(W * 0.03);
        int totalBtnW_p = btnW_p * 3 + btnGap_p * 2;
        int bx_p = (W - totalBtnW_p) / 2;
        int btnSz  = (int)(rowH * 0.72);
        int numW   = (int)(W * 0.075);
        int spinW_p = btnSz + numW + btnSz;
        int ctrlX  = bx_p + totalBtnW_p - spinW_p;
        int labelX = bx_p;  // can trai = le trai AS DEFAULT
        int spinX  = ctrlX;

        // Font size tự động theo chiều cao
        int fs = Math.max(9, (int)(H * 0.021));
        g2.setFont(pixelFont.deriveFont(Font.PLAIN, (float) fs));
        FontMetrics fm = g2.getFontMetrics();

        // All row labels (Forest, Lake, + 8 spinners)
        String[] allLabels = {"FOREST RATIO:", "LAKE RATIO:",
            "RABBIT COUNT:", "WOLF COUNT:", "TREE COUNT:", "GRASS COUNT:",
            "FISH COUNT:", "ALGA COUNT:", "ELEPHANT COUNT:", "STONE COUNT:"};

        // Rows 0,1,3-10 có label
        int[] labelRows = {0, 1, 3, 4, 5, 6, 7, 8, 9, 10};
        for (int i = 0; i < allLabels.length; i++) {
            int row = labelRows[i];
            int cy  = startY + (rowH+gap)*row + rowH/2 + fm.getAscent()/2 - 2;
            // Căn trái label vào labelX (le trai AS DEFAULT)
            int lx  = labelX;
            drawOutlineText(g2, allLabels[i], lx, cy, TEXT_FILL, TEXT_OUTLINE, 2);
        }

        // Row 2: Meadow
        int meadow = Math.max(0, 100 - forestVal - lakeVal);
        int mfs = Math.max(7, (int)(H * 0.016));
        g2.setFont(pixelFont.deriveFont(Font.PLAIN, (float) mfs));
        FontMetrics mfm = g2.getFontMetrics();
        String mStr = "MEADOW: " + meadow + "%";
        int mRow = 2;
        int mcy = startY + (rowH+gap)*mRow + rowH/2 + mfm.getAscent()/2 - 2;
        int mlx = labelX;
        drawOutlineText(g2, mStr, mlx, mcy, MEADOW_COLOR, TEXT_OUTLINE, 1);

        // Số spinner (giữa nút − và +)
        g2.setFont(pixelFont.deriveFont(Font.PLAIN, (float) fs));
        fm = g2.getFontMetrics();
        int[] vals = {rabbitVal, wolfVal, treeVal, grassVal, fishVal, algaVal, elephantVal, stoneVal};
        for (int i = 0; i < 8; i++) {
            int row = i + 3;
            int btnY = startY + (rowH+gap)*row + (rowH-btnSz)/2;
            int cy   = btnY + btnSz/2 + fm.getAscent()/2 - 2;
            String sv = String.valueOf(vals[i]);
            int nx = spinX + btnSz + (numW - fm.stringWidth(sv)) / 2;
            drawOutlineText(g2, sv, nx, cy, WHITE_TEXT, TEXT_OUTLINE, 2);
        }

        g2.dispose();
    }

    private void drawOutlineText(Graphics2D g2, String text, int x, int y,
                                  Color fill, Color outline, int thick) {
        g2.setColor(outline);
        for (int dx = -thick; dx <= thick; dx++)
            for (int dy = -thick; dy <= thick; dy++)
                if (dx != 0 || dy != 0)
                    g2.drawString(text, x+dx, y+dy);
        g2.setColor(fill);
        g2.drawString(text, x, y);
    }

    // ── Button builders ──────────────────────────────────────────────────
    private JButton buildButton(final String label) {
        JButton btn = new JButton() {
            private boolean hovered=false, pressed=false;
            { addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered (MouseEvent e){hovered=true; repaint();}
                @Override public void mouseExited  (MouseEvent e){hovered=false;pressed=false;repaint();}
                @Override public void mousePressed (MouseEvent e){pressed=true; repaint();}
                @Override public void mouseReleased(MouseEvent e){pressed=false;repaint();}
            });}
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_OFF);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
                int W=getWidth(),H=getHeight(),b1=2,b2=4;
                g2.setColor(GRAY_OUTER);g2.fillRect(0,0,W,H);
                if(!pressed){g2.setColor(GRAY_LIGHT);g2.fillRect(b1,b1,W-b1*2,b2);g2.fillRect(b1,b1,b2,H-b1*2);g2.setColor(GRAY_DARK);g2.fillRect(b1,H-b1-b2,W-b1*2,b2);g2.fillRect(W-b1-b2,b1,b2,H-b1*2);}
                else{g2.setColor(GRAY_DARK);g2.fillRect(b1,b1,W-b1*2,b2);g2.fillRect(b1,b1,b2,H-b1*2);g2.setColor(GRAY_LIGHT);g2.fillRect(b1,H-b1-b2,W-b1*2,b2);g2.fillRect(W-b1-b2,b1,b2,H-b1*2);}
                g2.setColor(GRAY_MID);g2.drawRect(b1+b2,b1+b2,W-(b1+b2)*2-1,H-(b1+b2)*2-1);
                g2.setColor(pressed?new Color(160,160,160):hovered?new Color(210,210,210):GRAY_FACE);
                int fi=b1+b2+1;g2.fillRect(fi,fi,W-fi*2,H-fi*2);
                int rv=Math.max(3,H/9),rm=b1+b2+3;
                for(int[]p:new int[][]{{rm,rm},{W-rm-rv,rm},{rm,H-rm-rv},{W-rm-rv,H-rm-rv}}){g2.setColor(GRAY_MID);g2.fillRect(p[0],p[1],rv,rv);g2.setColor(GRAY_DARK);g2.drawRect(p[0],p[1],rv-1,rv-1);}
                // Font tu dong thu nho de vua chieu rong nut; neu label co space thi xuong dong
                int fz=Math.max(7,(int)(H*0.26));
                g2.setFont(pixelFont.deriveFont(Font.PLAIN,(float)fz));
                FontMetrics fm=g2.getFontMetrics();
                int inner = W - (b1+b2+4)*2;
                // Giam font neu can
                while(fz > 7 && fm.stringWidth(label) > inner) {
                    fz--; g2.setFont(pixelFont.deriveFont(Font.PLAIN,(float)fz));
                    fm = g2.getFontMetrics();
                }
                // Xuong dong neu label co space va van khong vua
                String[] lines = (label.contains(" ") && fm.stringWidth(label) > inner)
                    ? label.split(" ", 2) : new String[]{label};
                int lineH = fm.getHeight();
                int totalTextH = lineH * lines.length;
                int startTy = (H - totalTextH) / 2 + fm.getAscent() + (pressed?1:0);
                for (int li = 0; li < lines.length; li++) {
                    int tx=(W-fm.stringWidth(lines[li]))/2+(pressed?1:0);
                    int ty=startTy + li*lineH;
                    g2.setColor(GRAY_OUTER);
                    for(int[]o:new int[][]{{-1,-1},{0,-1},{1,-1},{-1,0},{1,0},{-1,1},{0,1},{1,1}})g2.drawString(lines[li],tx+o[0],ty+o[1]);
                    g2.setColor(WHITE_TEXT);g2.drawString(lines[li],tx,ty);
                }
                g2.dispose();
            }
        };
        btn.setContentAreaFilled(false);btn.setBorderPainted(false);btn.setFocusPainted(false);btn.setOpaque(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JButton buildSmallButton(final String symbol) {
        JButton btn = new JButton() {
            private boolean hovered=false, pressed=false;
            { addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered (MouseEvent e){hovered=true; repaint();}
                @Override public void mouseExited  (MouseEvent e){hovered=false;pressed=false;repaint();}
                @Override public void mousePressed (MouseEvent e){pressed=true; repaint();}
                @Override public void mouseReleased(MouseEvent e){pressed=false;repaint();}
            });}
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_OFF);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
                int W=getWidth(),H=getHeight(),b1=1,b2=3;
                g2.setColor(GRAY_OUTER);g2.fillRect(0,0,W,H);
                if(!pressed){g2.setColor(GRAY_LIGHT);g2.fillRect(b1,b1,W-b1*2,b2);g2.fillRect(b1,b1,b2,H-b1*2);g2.setColor(GRAY_DARK);g2.fillRect(b1,H-b1-b2,W-b1*2,b2);g2.fillRect(W-b1-b2,b1,b2,H-b1*2);}
                else{g2.setColor(GRAY_DARK);g2.fillRect(b1,b1,W-b1*2,b2);g2.fillRect(b1,b1,b2,H-b1*2);g2.setColor(GRAY_LIGHT);g2.fillRect(b1,H-b1-b2,W-b1*2,b2);g2.fillRect(W-b1-b2,b1,b2,H-b1*2);}
                g2.setColor(GRAY_MID);g2.drawRect(b1+b2,b1+b2,W-(b1+b2)*2-1,H-(b1+b2)*2-1);
                g2.setColor(pressed?new Color(160,160,160):hovered?new Color(210,210,210):GRAY_FACE);
                int fi=b1+b2+1;g2.fillRect(fi,fi,W-fi*2,H-fi*2);
                // Symbol căn giữa
                int fz=Math.max(9,(int)(H*0.52));
                g2.setFont(new Font("Monospaced",Font.BOLD,fz));
                FontMetrics fm=g2.getFontMetrics();
                int tx=(W-fm.stringWidth(symbol))/2+(pressed?1:0);
                int ty=(H-fm.getHeight())/2+fm.getAscent()+(pressed?1:0);
                g2.setColor(GRAY_OUTER);g2.drawString(symbol,tx,ty);
                g2.dispose();
            }
        };
        btn.setContentAreaFilled(false);btn.setBorderPainted(false);btn.setFocusPainted(false);btn.setOpaque(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // ── Helpers ───────────────────────────────────────────────────────────
    private int  getVal(int i){switch(i){case 0:return rabbitVal;case 1:return wolfVal;case 2:return treeVal;case 3:return grassVal;case 4:return fishVal;case 5:return algaVal;case 6:return elephantVal;default:return stoneVal;}}
    private void setVal(int i,int v){switch(i){case 0:rabbitVal=v;break;case 1:wolfVal=v;break;case 2:treeVal=v;break;case 3:grassVal=v;break;case 4:fishVal=v;break;case 5:algaVal=v;break;case 6:elephantVal=v;break;default:stoneVal=v;}}
    private void resetDefaults() {
        forestVal = SimulationBalance.DEFAULT_FOREST_PERCENT;
        lakeVal = SimulationBalance.DEFAULT_LAKE_PERCENT;
        forestSlider.setValue(forestVal);
        lakeSlider.setValue(lakeVal);
        rabbitVal = SimulationBalance.DEFAULT_RABBITS;
        wolfVal = SimulationBalance.DEFAULT_WOLVES;
        treeVal = SimulationBalance.DEFAULT_TREES;
        grassVal = SimulationBalance.DEFAULT_GRASS;
        fishVal = SimulationBalance.DEFAULT_FISH;
        algaVal = SimulationBalance.DEFAULT_ALGA;
        elephantVal = SimulationBalance.DEFAULT_ELEPHANTS;
        stoneVal = SimulationBalance.DEFAULT_STONES;
        repaint();
    }

    // ── Public API (giữ nguyên signature) ────────────────────────────────
    public JButton getReturnButton() { return returnButton; }
    public JButton getEnterButton()  { return enterButton; }
    public double getForestRatio()   { return forestVal; }
    public double getLakeRatio()     { return lakeVal; }
    public int getRabbitCount()      { return rabbitVal; }
    public int getWolfCount()        { return wolfVal; }
    public int getTreeCount()        { return treeVal; }
    @Deprecated
    public int getGlassCount()       { return grassVal; }
    public int getGrassCount()       { return grassVal; }
    public int getFishCount()        { return fishVal; }
    public int getAlgaCount()        { return algaVal; }
    public int getElephantCount()    { return elephantVal; }
    public int getStoneCount()       { return stoneVal; }

    // ════════════════════════════════════════════════════════════════════
    // PixelSlider: vẽ dạng mũi tên >>> như trong Menu.png
    // ════════════════════════════════════════════════════════════════════
    private static class PixelSlider extends JComponent {
        private int min, max, value;
        private final List<ChangeListener> listeners = new ArrayList<>();

        private static final Color SBG    = new Color(218, 215, 203);
        private static final Color SFILL  = new Color(189, 127,  73);
        private static final Color SOUT   = new Color( 45,  38,  28);
        private static final Color SLIGHT = new Color(242, 240, 233);
        private static final Color SDARK  = new Color(110, 105,  90);
        private static final Color SMID   = new Color(175, 170, 155);

        PixelSlider(int min, int max, int value) {
            this.min=min; this.max=max; this.value=value;
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setOpaque(false);
            MouseAdapter ma = new MouseAdapter() {
                @Override public void mousePressed (MouseEvent e) { update(e.getX()); }
                @Override public void mouseDragged (MouseEvent e) { update(e.getX()); }
            };
            addMouseListener(ma);
            addMouseMotionListener(ma);
        }

        private void update(int mx) {
            int trackX=2, trackW=getWidth()-4;
            double r = Math.max(0,Math.min(1,(double)(mx-trackX)/trackW));
            int nv = (int)Math.round(min + r*(max-min));
            if(nv!=value){value=nv;repaint();for(ChangeListener cl:listeners)cl.stateChanged(new ChangeEvent(this));}
        }

        void addChangeListener(ChangeListener cl){listeners.add(cl);}
        int  getValue(){return value;}
        void setValue(int v){value=Math.max(min,Math.min(max,v));repaint();}

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2=(Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_OFF);
            int W=getWidth(), H=getHeight();

            // Track: viền đen, nền sáng
            int trackH = (int)(H * 0.55);
            int trackY = (H - trackH) / 2;
            g2.setColor(SOUT);  g2.fillRect(0, trackY, W, trackH);
            g2.setColor(SBG);   g2.fillRect(1, trackY+1, W-2, trackH-2);

            // Fill cam theo giá trị
            double ratio = (double)(value-min)/(max-min);
            int fillW = (int)((W-2)*ratio);
            g2.setColor(SFILL); g2.fillRect(1, trackY+1, fillW, trackH-2);

            // Vẽ các mũi tên >>> trên track
            int arrowW = Math.max(12, W/8);
            int arrowH = trackH - 2;
            int count  = W / arrowW;
            int filledCount = (int)(count * ratio);
            for (int i = 0; i < count; i++) {
                int ax = 1 + i * arrowW;
                boolean filled = i < filledCount;
                // Vẽ hình mũi tên: hình thang nghiêng (>)
                int[] xp = {ax, ax+arrowW-2, ax+arrowW-2, ax, ax + arrowW/3};
                int[] yp = {trackY+1, trackY+1, trackY+trackH-1, trackY+trackH-1, trackY+trackH/2};
                g2.setColor(filled ? SFILL : SBG);
                g2.fillPolygon(xp, yp, 5);
                g2.setColor(SOUT);
                g2.drawPolyline(new int[]{ax+arrowW/3, ax, ax+arrowW-2},
                                new int[]{trackY+trackH/2, trackY+1, trackY+1}, 3);
                g2.drawPolyline(new int[]{ax+arrowW/3, ax, ax+arrowW-2},
                                new int[]{trackY+trackH/2, trackY+trackH-1, trackY+trackH-1}, 3);
            }

            // Outer border lại
            g2.setColor(SOUT);
            g2.drawRect(0, trackY, W-1, trackH-1);

            // Thumb: hình chữ nhật pixel nổi trên track
            int tx = (int)((W-4)*ratio) + 1;
            int tw = Math.max(10, W/9);
            int th = H - 2;
            int thx = Math.max(1, Math.min(W-tw-1, tx - tw/2));

            int b1=1,b2=2;
            g2.setColor(SOUT);  g2.fillRect(thx, 0, tw, th);
            if(true){
                g2.setColor(SLIGHT);g2.fillRect(thx+b1,b1,tw-b1*2,b2);g2.fillRect(thx+b1,b1,b2,th-b1*2);
                g2.setColor(SDARK); g2.fillRect(thx+b1,th-b1-b2,tw-b1*2,b2);g2.fillRect(thx+tw-b1-b2,b1,b2,th-b1*2);
            }
            g2.setColor(SMID); g2.drawRect(thx+b1+b2,b1+b2,tw-(b1+b2)*2-1,th-(b1+b2)*2-1);
            g2.setColor(SBG);  g2.fillRect(thx+b1+b2+1,b1+b2+1,tw-(b1+b2)*2-2,th-(b1+b2)*2-2);

            // Tick labels
            g2.setFont(new Font("Monospaced", Font.PLAIN, Math.max(7, H/4)));
            FontMetrics fm = g2.getFontMetrics();
            int[] ticks = {0,20,40,60,80,100};
            for(int t:ticks){
                int lx = (int)((double)(t-min)/(max-min)*(W-4))+1;
                g2.setColor(SOUT); g2.fillRect(lx, trackY+trackH, 1, 3);
                String ts = String.valueOf(t);
                int ltx = lx - fm.stringWidth(ts)/2;
                g2.setColor(SBG);   g2.drawString(ts, ltx+1, H);
                g2.setColor(SOUT);  g2.drawString(ts, ltx,   H-1);
            }

            g2.dispose();
        }
    }
}