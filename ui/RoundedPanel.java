package ui;

import java.awt.*;
import javax.swing.*;

/**
 * Simple rounded panel that paints a background with an optional drop shadow approximation.
 */
public class RoundedPanel extends JPanel {
    private int arc = 24;
    private Color backgroundColor;

    public RoundedPanel(Color bg, int arc) {
        this.backgroundColor = bg;
        this.arc = arc;
        setOpaque(false);
    }

    public RoundedPanel(Color bg) {
        this(bg, 24);
    }

    @Override
    protected void paintComponent(Graphics g) {
        int w = getWidth();
        int h = getHeight();
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // subtle inner gradient
        Color c1 = backgroundColor;
        Color c2 = backgroundColor.brighter();
        GradientPaint gp = new GradientPaint(0, 0, c2, 0, h, c1);
        g2.setPaint(gp);

        g2.fillRoundRect(0, 0, w, h, arc, arc);
        g2.dispose();
        super.paintComponent(g);
    }
}
