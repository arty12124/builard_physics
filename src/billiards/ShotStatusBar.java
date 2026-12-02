package billiards;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.util.Objects;

final class ShotStatusBar extends JPanel {
    enum State {
        READY(StudioTheme.MINT),
        MOVING(StudioTheme.GOLD),
        WAITING(StudioTheme.MUTED),
        FINISHED(StudioTheme.GOLD);

        final Color accent;

        State(Color accent) { this.accent = accent; }
    }

    private static final Color CUE_GUIDE = StudioTheme.TEXT;
    private static final Color TARGET_GUIDE = StudioTheme.MINT;
    private static final Icon MOUSE = new Symbol(19, 25) {
        @Override
        void draw(Graphics2D g) {
            var shell = new RoundRectangle2D.Double(2, 1, 15, 22, 12, 12);
            g.setColor(StudioTheme.CONTROL);
            g.fill(shell);
            var leftButton = (Graphics2D) g.create();
            leftButton.clip(shell);
            leftButton.setPaint(new GradientPaint(2, 2, new Color(0xff9079), 10, 12, new Color(0xda4d42)));
            leftButton.fillRect(1, 0, 9, 11);
            leftButton.dispose();
            g.setColor(StudioTheme.BACKGROUND);
            g.drawLine(3, 11, 16, 11);
            g.drawLine(10, 2, 10, 11);
            g.setColor(StudioTheme.MUTED);
            g.draw(shell);
        }
    };

    private final StatePill pill = new StatePill();
    private final CardLayout detailView = new CardLayout();
    private final JPanel detail = StudioTheme.panel(detailView, StudioTheme.BACKGROUND);
    private final JLabel message = StudioTheme.label("", 13, Font.PLAIN, StudioTheme.MUTED);

    ShotStatusBar() {
        super(new BorderLayout(14, 0));
        setOpaque(false);
        var badge = StudioTheme.panel(new FlowLayout(FlowLayout.LEADING, 0, 3), StudioTheme.BACKGROUND);
        badge.add(pill);
        add(badge, BorderLayout.WEST);

        var hints = StudioTheme.panel(new FlowLayout(FlowLayout.LEADING, 0, 4), StudioTheme.BACKGROUND);
        var aim = StudioTheme.label("Зажми и тяни", 13, Font.PLAIN, StudioTheme.TEXT);
        aim.setIcon(MOUSE);
        aim.setIconTextGap(6);
        aim.setToolTipText("Зажми левую кнопку мыши на столе и потяни поперёк кия.");
        aim.getAccessibleContext().setAccessibleName(aim.getToolTipText());
        hints.add(aim);
        var legend = StudioTheme.panel(new FlowLayout(FlowLayout.LEADING, 10, 0), StudioTheme.BACKGROUND);
        legend.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createEmptyBorder(0, 11, 0, 0),
                BorderFactory.createMatteBorder(0, 1, 0, 0, StudioTheme.BORDER)));
        legend.add(guide("Биток", CUE_GUIDE, true));
        legend.add(guide("Шар", TARGET_GUIDE, false));
        hints.add(legend);
        detail.add(hints, "aim");
        detail.add(message, "message");
        add(detail, BorderLayout.CENTER);
    }

    void update(State state, String label, String tooltip, boolean showAim, String text) {
        pill.show(state, label);
        pill.setVisible(label != null);
        pill.setToolTipText(tooltip);
        if (showAim) {
            detailView.show(detail, "aim");
        } else {
            showMessage(text);
        }
    }

    void showMessage(String text) {
        message.setText(text);
        detailView.show(detail, "message");
    }

    private static JLabel guide(String label, Color color, boolean dashed) {
        var result = StudioTheme.label(label, 12, Font.PLAIN, StudioTheme.MUTED);
        result.setIcon(new Symbol(18, 14) {
            @Override
            void draw(Graphics2D g) {
                g.setColor(color);
                g.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                if (dashed) {
                    g.drawLine(2, 7, 6, 7);
                    g.drawLine(10, 7, 15, 7);
                } else {
                    g.drawLine(2, 7, 15, 7);
                }
            }
        });
        return result;
    }

    private static final class StatePill extends JLabel {
        private State state = State.WAITING;

        StatePill() {
            setFont(StudioTheme.BODY.deriveFont(Font.BOLD, 13f));
            setBorder(BorderFactory.createEmptyBorder(5, 9, 5, 11));
            setIconTextGap(7);
            setIcon(new Symbol(24, 21) {
                @Override
                void draw(Graphics2D g) {
                    g.setColor(StudioTheme.BACKGROUND);
                    g.fillRoundRect(0, 0, 24, 21, 8, 8);
                    g.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g.setColor(state.accent);
                    switch (state) {
                        case READY -> {
                            g.drawLine(4, 15, 12, 11);
                            g.setColor(StudioTheme.GOLD);
                            g.drawLine(4, 15, 8, 13);
                            g.setColor(StudioTheme.TEXT);
                            g.fillOval(14, 5, 6, 6);
                        }
                        case MOVING -> {
                            g.drawLine(4, 8, 10, 8);
                            g.drawLine(7, 13, 11, 13);
                            g.fillOval(13, 7, 7, 7);
                        }
                        case FINISHED -> {
                            g.drawLine(6, 11, 10, 15);
                            g.drawLine(10, 15, 18, 6);
                        }
                        case WAITING -> g.fillOval(10, 8, 5, 5);
                    }
                }
            });
        }

        void show(State state, String text) {
            if (this.state == state && Objects.equals(text, getText())) return;
            this.state = state;
            setForeground(state.accent);
            setText(text);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            var g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(StudioTheme.SURFACE);
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            g.setColor(new Color(state.accent.getRed(), state.accent.getGreen(), state.accent.getBlue(), 120));
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private abstract static class Symbol implements Icon {
        private final int width;
        private final int height;

        Symbol(int width, int height) {
            this.width = width;
            this.height = height;
        }

        @Override
        public int getIconWidth() { return width; }

        @Override
        public int getIconHeight() { return height; }

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            var g = (Graphics2D) graphics.create();
            g.translate(x, y);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            draw(g);
            g.dispose();
        }

        abstract void draw(Graphics2D g);
    }
}
