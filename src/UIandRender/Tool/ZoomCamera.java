package UIandRender.Tool;

import Environment.Environment;

import java.awt.Graphics2D;

public class ZoomCamera {
    private double zoomScale = 1.0;
    private double panX = 0.0;
    private double panY = 0.0;
    
    // Đã xóa ZOOM_MIN tĩnh, chỉ giữ lại Max và Step
    public static final double ZOOM_MAX = 5.0;
    public static final double ZOOM_STEP = 1.3;

    public void applyTransform(Graphics2D g2) {
        g2.translate(panX, panY);
        g2.scale(zoomScale, zoomScale);
    }

    public void zoomAt(double sx, double sy, double factor, Environment env, int viewW, int viewH, boolean sidebarVisible) {
        if (env == null) return;

        // --- BẮT ĐẦU TÍNH TOÁN ZOOM MIN ĐỘNG KHÔNG LỘ VIỀN ---
        int sidebarWidth = sidebarVisible ? StatPanel.SIDEBAR_WIDTH : 0;
        int viewWidth = viewW - sidebarWidth;

        // Tính tỷ lệ thu nhỏ tối đa cho cả chiều ngang và chiều dọc
        double minZoomX = (double) viewWidth / env.getWidth();
        double minZoomY = (double) viewH / env.getHeight();
        
        // Lấy giá trị MAX giữa 2 chiều để đảm bảo map luôn phủ kín toàn bộ màn hình (không bao giờ hở viền xám)
        double dynamicZoomMin = Math.max(minZoomX, minZoomY);
        // ------------------------------------------------------

        // Áp dụng giới hạn: Nằm trong khoảng [dynamicZoomMin ... ZOOM_MAX]
        double newScale = zoomScale * factor;
        newScale = Math.max(dynamicZoomMin, Math.min(ZOOM_MAX, newScale));

        if (newScale == zoomScale) return;

        double worldX = (sx - panX) / zoomScale;
        double worldY = (sy - panY) / zoomScale;

        zoomScale = newScale;
        panX = sx - worldX * zoomScale;
        panY = sy - worldY * zoomScale;

        clampPan(env, viewW, viewH, sidebarVisible);
    }

    public void panBy(double dx, double dy, Environment env, int viewW, int viewH, boolean sidebarVisible) {
        panX += dx;
        panY += dy;
        clampPan(env, viewW, viewH, sidebarVisible);
    }

    public void clampPan(Environment env, int viewW, int viewH, boolean sidebarVisible) {
        if (env == null) return;
        
        double mapW = env.getWidth() * zoomScale;
        double mapH = env.getHeight() * zoomScale;
        int sidebarWidth = sidebarVisible ? StatPanel.SIDEBAR_WIDTH : 0;
        int viewWidth = viewW - sidebarWidth;

        // Xử lý trục X (Chiều ngang)
        if (mapW <= viewWidth) {
            panX = (viewWidth - mapW) / 2.0; 
        } else {
            double minPanX = viewWidth - mapW;
            double maxPanX = 0;
            panX = Math.min(maxPanX, Math.max(minPanX, panX));
        }

        // Xử lý trục Y (Chiều dọc)
        if (mapH <= viewH) {
            panY = (viewH - mapH) / 2.0; 
        } else {
            double minPanY = viewH - mapH;
            double maxPanY = 0;
            panY = Math.min(maxPanY, Math.max(minPanY, panY));
        }
    }

    public double getZoomScale() { return zoomScale; }
    public double getPanX() { return panX; }
    public double getPanY() { return panY; }
}