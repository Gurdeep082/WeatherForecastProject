package ui;

import java.awt.*;

/**
 * Small class with static methods to draw common weather icons using Java2D.
 */
public class WeatherIcon {
    // Draw a sun icon
    public static void drawSun(Graphics2D g2, int x, int y, int size) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int r = size/2;
        // glow
        g2.setColor(new Color(255, 235, 150, 120));
        g2.fillOval(x - r/2, y - r/2, size + r/2, size + r/2);

        // core
        g2.setColor(new Color(255, 200, 30));
        g2.fillOval(x, y, size, size);

        // rays
        g2.setColor(new Color(255, 210, 60));
        for (int i = 0; i < 8; i++) {
            double angle = Math.toRadians(i * 45);
            int sx = x + size/2 + (int) ((size/1.6) * Math.cos(angle));
            int sy = y + size/2 + (int) ((size/1.6) * Math.sin(angle));
            g2.setStroke(new BasicStroke(3));
            g2.drawLine(x + size/2, y + size/2, sx, sy);
        }
    }

    // Draw a cloud icon
    public static void drawCloud(Graphics2D g2, int x, int y, int width, int height) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(245, 245, 250));
        g2.fillOval(x, y, width/2, height/2);
        g2.fillOval(x + width/4, y - height/6, width/2, height/2);
        g2.fillOval(x + width/3, y, width/2, height/2);
        g2.fillRoundRect(x, y + height/6, width, height/2, 20, 20);
    }

    // Draw a simple crescent moon icon
    public static void drawMoon(Graphics2D g2, int x, int y, int size) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int r = size / 2;
        // moon glow
        g2.setColor(new Color(255, 255, 210, 100));
        g2.fillOval(x - r/2, y - r/2, size + r/2, size + r/2);

        // main moon circle
        g2.setColor(new Color(250, 250, 230));
        g2.fillOval(x, y, size, size);

        // cut-out to form crescent (use background-like color)
        g2.setColor(new Color(20, 25, 30));
        int cutX = x + size/3;
        int cutY = y - size/8;
        g2.fillOval(cutX, cutY, size, size);
    }

    // Small droplet icon for humidity
    public static void drawDroplet(Graphics2D g2, int x, int y, int size) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(90, 170, 255));
        int w = size, h = size;
        int cx = x + w/2;
        int cy = y + h/2;
        // simple teardrop: circle and triangle-ish top
        g2.fillOval(x + w/6, y + h/4, w*2/3, h*2/3);
        Polygon p = new Polygon();
        p.addPoint(cx, y);
        p.addPoint(x + w - w/6, y + h/3);
        p.addPoint(x + w/6, y + h/3);
        g2.fillPolygon(p);
    }

    // Small wind icon (three curved lines)
    public static void drawWind(Graphics2D g2, int x, int y, int width, int height) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setStroke(new BasicStroke(2.4f));
        g2.setColor(new Color(120,120,140));
        int y1 = y + height/4;
        g2.drawArc(x, y1, width/2, height/3, 0, -180);
        g2.drawArc(x + width/6, y1 + height/6, width/2, height/3, 0, -180);
        g2.drawArc(x + width/3, y1 + height/3, width/2, height/3, 0, -180);
    }

    // Small AQI badge (rounded rectangle with number text)
    public static void drawAqiBadge(Graphics2D g2, int x, int y, int width, int height, int aqi) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color bg = new Color(200, 200, 200);
        if (aqi <= 50) bg = new Color(90, 200, 120);
        else if (aqi <= 100) bg = new Color(255, 210, 90);
        else if (aqi <= 200) bg = new Color(255, 140, 90);
        else bg = new Color(200, 80, 80);
        g2.setColor(bg);
        g2.fillRoundRect(x, y, width, height, 8, 8);
        g2.setColor(Color.black);
        g2.setFont(new Font("Segoe UI", Font.BOLD, Math.max(10, height-6)));
        String s = String.valueOf(aqi);
        FontMetrics fm = g2.getFontMetrics();
        int tx = x + (width - fm.stringWidth(s)) / 2;
        int ty = y + (height + fm.getAscent()) / 2 - 2;
        g2.drawString(s, tx, ty);
    }
}
