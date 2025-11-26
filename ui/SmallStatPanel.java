package ui;

import java.awt.*;
import javax.swing.*;

/**
 * Small stat display used for humidity/wind/precipitation.
 */
public class SmallStatPanel extends JPanel {
    private String title;
    private String value;

    public SmallStatPanel(String title, String value) {
        this.title = title;
        this.value = value;
        setOpaque(false);
        setPreferredSize(new Dimension(100, 70));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        // draw a small icon area on the left
        int iconSize = 34;
        int padding = 10;
        int iconX = padding;
        int iconY = (getHeight() - iconSize) / 2;

        // choose icon by title keyword
        if (title.toLowerCase().contains("humid")) {
            WeatherIcon.drawDroplet(g2, iconX, iconY, iconSize);
        } else if (title.toLowerCase().contains("wind")) {
            WeatherIcon.drawWind(g2, iconX, iconY + 6, iconSize, iconSize/2);
        } else if (title.toLowerCase().contains("aqi") || title.toLowerCase().contains("air")) {
            // draw AQI small badge; try parse numeric value
            int aqiVal = 75;
            try {
                String digits = value.replaceAll("[^0-9]", "");
                if (!digits.isEmpty()) aqiVal = Integer.parseInt(digits);
            } catch (Exception ignored) {}
            WeatherIcon.drawAqiBadge(g2, iconX, iconY, iconSize + 6, iconSize - 6, aqiVal);
        }

        // text start after icon
        int textX = iconX + iconSize + padding;
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        g2.setColor(new Color(110, 115, 130));
        g2.drawString(title, textX, 18);

        g2.setFont(new Font("Segoe UI", Font.BOLD, 18));
        g2.setColor(new Color(40, 45, 50));
        g2.drawString(value, textX, 45);
        g2.dispose();
    }
}
