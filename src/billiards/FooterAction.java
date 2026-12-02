package billiards;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.SwingConstants;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

enum FooterAction implements Icon {
    MODE("Режим игры", StudioTheme.GOLD),
    SETTINGS("Настройки", StudioTheme.MINT);

    private final String label;
    private final Color accent;

    FooterAction(String label, Color accent) {
        this.label = label;
        this.accent = accent;
    }

    JButton button() {
        var button = StudioTheme.button(label, false);
        button.setFont(StudioTheme.BODY.deriveFont(Font.BOLD, 13f));
        button.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 12));
        button.setHorizontalAlignment(SwingConstants.LEADING);
        button.setIcon(this);
        button.setIconTextGap(8);
        return button;
    }

    @Override
    public int getIconWidth() { return 25; }

    @Override
    public int getIconHeight() { return 24; }

    @Override
    public void paintIcon(Component component, Graphics graphics, int x, int y) {
        var g = (Graphics2D) graphics.create();
        g.translate(x, y);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setPaint(new GradientPaint(0, 0, tint(40), 0, 24, tint(12)));
        g.fillRoundRect(0, 0, 25, 24, 8, 8);
        g.setColor(tint(90));
        g.drawRoundRect(0, 0, 24, 23, 8, 8);
        g.setColor(accent);
        if (this == MODE) {
            g.fillOval(5, 8, 10, 10);
            g.setColor(StudioTheme.BACKGROUND);
            g.fillOval(8, 11, 4, 4);
            g.setColor(StudioTheme.TEXT);
            g.fillOval(14, 5, 6, 6);
        } else {
            g.setStroke(new BasicStroke(1.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawLine(6, 8, 18, 8);
            g.drawLine(6, 16, 18, 16);
            g.setColor(StudioTheme.BACKGROUND);
            g.fillOval(8, 5, 6, 6);
            g.fillOval(12, 13, 6, 6);
            g.setColor(accent);
            g.drawOval(8, 5, 6, 6);
            g.drawOval(12, 13, 6, 6);
        }
        g.dispose();
    }

    private Color tint(int alpha) { return new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), alpha); }
}
