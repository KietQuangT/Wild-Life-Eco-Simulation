package wildlife.ui.tool;

import wildlife.environment.Environment;

import java.awt.Graphics2D;

public class ZoomCamera {
    private double zoomScale = 1.0;
    private double panX = 0.0;
    private double panY = 0.0;
    
    public static final double ZOOM_MAX = 5.0;
    public static final double ZOOM_STEP = 1.3;

    public void applyTransform(Graphics2D g2) {
        g2.translate(panX, panY);
        g2.scale(zoomScale, zoomScale);
    }

    public void zoomAt(double sx, double sy, double factor, Environment env, int viewW, int viewH, boolean sidebarVisible) {
        if (env == null) return;

        // --- FIX LỖI ZOOM MIN ĐỘNG ---
        // Bỏ việc trừ sidebarWidth đi. Bắt buộc Map phải luôn bao trùm 100% Window (viewW)
        double minZoomX = (double) viewW / env.getWidth();
        double minZoomY = (double) viewH / env.getHeight();
        
        double dynamicZoomMin = Math.max(minZoomX, minZoomY);
        // ------------------------------------------------------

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

        // --- FIX LỖI KÉO MAP BỊ LỘ VIỀN TRẮNG ---
        // Giới hạn kéo luôn luôn là viền mép phải của ứng dụng (viewW), Sidebar chỉ là lớp đè lên!
        
        // Trục X
        if (mapW <= viewW) {
            panX = (viewW - mapW) / 2.0; 
        } else {
            double minPanX = viewW - mapW;
            double maxPanX = 0;
            panX = Math.min(maxPanX, Math.max(minPanX, panX));
        }

        // Trục Y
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