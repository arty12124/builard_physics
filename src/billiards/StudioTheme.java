package billiards;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicSliderUI;
import javax.swing.plaf.basic.BasicSpinnerUI;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;

final class StudioTheme {
    static final Color BACKGROUND = new Color(0x101915);
    static final Color SURFACE = new Color(0x18251f);
    static final Color CONTROL = new Color(0x22332a);
    static final Color BORDER = new Color(0x394b40);
    static final Color TEXT = new Color(0xf4efe2);
    static final Color MUTED = new Color(0xa6b7a9);
    static final Color GOLD = new Color(0xe4ba76);
    static final Color MINT = new Color(0x8dd3ad);
    static final Font BODY = new Font("Segoe UI", Font.PLAIN, 14);
    static final Font MONO = new Font(Font.MONOSPACED, Font.PLAIN, 13);

    private StudioTheme() {}

    static JPanel panel(LayoutManager layout, Color color) {
        var panel = new JPanel(layout);
        panel.setBackground(color);
        return panel;
    }

    static JLabel label(String text, int size, int weight, Color color) {
        var label = new JLabel(text);
        label.setForeground(color);
        label.setFont(BODY.deriveFont(weight, (float) size));
        return label;
    }

    static JButton button(String text, boolean primary) {
        var button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean active = isEnabled();
                Color base = primary && active ? GOLD : CONTROL;
                if (active && getModel().isPressed()) base = base.darker();
                else if (active && getModel().isRollover()) base = primary ? new Color(0xf1cd92) : new Color(0x32473b);
                g.setColor(base);
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g.setColor(isFocusOwner() ? MINT : primary && active ? base : BORDER);
                g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g.dispose();
                super.paintComponent(graphics);
            }
        };
        button.setForeground(primary ? BACKGROUND : TEXT);
        button.setFont(BODY.deriveFont(Font.BOLD));
        button.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setRolloverEnabled(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    static JCheckBox checkBox(String text, boolean selected) {
        var box = new JCheckBox(text, selected);
        box.setOpaque(false);
        box.setForeground(TEXT);
        box.setFont(BODY);
        return box;
    }

    static void spinner(JSpinner spinner) {
        spinner.setBackground(CONTROL);
        spinner.setForeground(TEXT);
        spinner.setBorder(BorderFactory.createLineBorder(BORDER));
        spinner.setUI(new BasicSpinnerUI() {
            @Override
            protected java.awt.Component createNextButton() {
                var button = arrow(true);
                button.setName("Spinner.nextButton");
                installNextButtonListeners(button);
                return button;
            }

            @Override
            protected java.awt.Component createPreviousButton() {
                var button = arrow(false);
                button.setName("Spinner.previousButton");
                installPreviousButtonListeners(button);
                return button;
            }

            private JButton arrow(boolean up) {
                var button = new JButton() {
                    @Override
                    protected void paintComponent(Graphics graphics) {
                        Graphics2D g = (Graphics2D) graphics.create();
                        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g.setColor(getModel().isRollover() && isEnabled() ? BORDER : CONTROL);
                        g.fillRect(0, 0, getWidth(), getHeight());
                        g.setColor(isEnabled() ? GOLD : MUTED);
                        int x = getWidth() / 2;
                        int y = getHeight() / 2;
                        int offset = up ? 2 : -2;
                        g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        g.drawPolyline(new int[]{x - 3, x, x + 3}, new int[]{y + offset, y - offset, y + offset}, 3);
                        g.dispose();
                    }
                };
                button.setPreferredSize(new Dimension(25, 16));
                button.setBorderPainted(false);
                button.setRolloverEnabled(true);
                button.setFocusable(false);
                return button;
            }
        });
        if (spinner.getEditor() instanceof JSpinner.DefaultEditor editor) {
            var field = editor.getTextField();
            field.setBackground(CONTROL);
            field.setForeground(TEXT);
            field.setDisabledTextColor(MUTED);
            field.setCaretColor(GOLD);
            field.setSelectionColor(BORDER);
            field.setFont(MONO);
            field.setMargin(new Insets(4, 6, 4, 6));
            field.setColumns(6);
        }
        spinner.setPreferredSize(new Dimension(spinner.getPreferredSize().width, 33));
    }

    static void cuePower(JSlider slider) {
        slider.setOpaque(false);
        slider.setInverted(true);
        slider.setPreferredSize(new Dimension(60, 142));
        slider.setCursor(Cursor.getPredefinedCursor(Cursor.N_RESIZE_CURSOR));
        slider.setUI(new BasicSliderUI(slider) {
            @Override
            protected Dimension getThumbSize() { return new Dimension(38, 42); }

            @Override
            protected TrackListener createTrackListener(JSlider slider) {
                return new TrackListener() {
                    private int grabOffset;

                    @Override
                    public void mousePressed(MouseEvent event) {
                        if (!slider.isEnabled() || event.getButton() != MouseEvent.BUTTON1) return;
                        slider.requestFocusInWindow();
                        grabOffset = thumbRect.contains(event.getPoint()) ? event.getY() - thumbCenter() : 0;
                        slider.setValueIsAdjusting(true);
                        slider.setValue(valueForYPosition(event.getY() - grabOffset));
                    }

                    @Override
                    public void mouseDragged(MouseEvent event) {
                        if (slider.isEnabled() && slider.getValueIsAdjusting()) {
                            slider.setValue(valueForYPosition(event.getY() - grabOffset));
                        }
                    }

                    @Override
                    public void mouseReleased(MouseEvent event) {
                        if (event.getButton() == MouseEvent.BUTTON1) slider.setValueIsAdjusting(false);
                    }
                };
            }

            @Override
            public void paintTrack(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int x = thumbRect.x + thumbRect.width / 2;
                int top = trackRect.y - 15;
                int height = trackRect.height + 30;
                g.setColor(BACKGROUND);
                g.fillRoundRect(x - 24, top, 48, height, 15, 15);
                g.setColor(slider.hasFocus() ? MINT : BORDER);
                g.drawRoundRect(x - 24, top, 48, height, 15, 15);
                g.setColor(BORDER);
                g.fillRoundRect(x - 15, trackRect.y, 3, trackRect.height, 3, 3);
                for (int tick = 0; tick <= 8; tick++) {
                    int y = trackRect.y + tick * (trackRect.height - 1) / 8;
                    g.drawLine(x + 13, y, x + (tick % 2 == 0 ? 20 : 16), y);
                }
                g.setColor(slider.isEnabled() ? GOLD : MUTED);
                g.fillRoundRect(x - 15, trackRect.y, 3, Math.max(1, thumbCenter() - trackRect.y + 1), 3, 3);
                g.dispose();
            }

            @Override
            public void paintThumb(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int x = thumbRect.x + thumbRect.width / 2;
                int top = thumbRect.y + 3;
                g.setColor(slider.isEnabled() ? GOLD : MUTED);
                g.fillRoundRect(x - 2, top, 4, 28, 4, 4);
                g.setColor(CONTROL);
                g.fillRoundRect(x - 4, top + 20, 8, 16, 5, 5);
                g.setColor(slider.isEnabled() ? GOLD : MUTED);
                g.drawRoundRect(x - 4, top + 20, 8, 16, 5, 5);
                g.fillRoundRect(x - 8, top + 31, 16, 4, 4, 4);
                g.dispose();
            }

            @Override
            public void paintFocus(Graphics graphics) {}

            private int thumbCenter() { return thumbRect.y + thumbRect.height / 2; }
        });
    }

    static void scroll(JScrollPane scroll) {
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));
        scroll.getViewport().setBackground(SURFACE);
        var bar = scroll.getVerticalScrollBar();
        bar.setUnitIncrement(20);
        bar.setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                trackColor = BACKGROUND;
            }

            @Override
            protected void paintThumb(Graphics graphics, javax.swing.JComponent component, Rectangle bounds) {
                if (bounds.isEmpty() || !component.isEnabled()) return;
                graphics.setColor(isThumbRollover() ? MUTED : BORDER);
                graphics.fillRoundRect(bounds.x + 3, bounds.y + 2, bounds.width - 6, bounds.height - 4, 6, 6);
            }

            @Override
            protected JButton createIncreaseButton(int orientation) { return spacer(); }

            @Override
            protected JButton createDecreaseButton(int orientation) { return spacer(); }

            private JButton spacer() {
                var button = new JButton();
                button.setPreferredSize(new Dimension(0, 0));
                button.setFocusable(false);
                return button;
            }
        });
        bar.setPreferredSize(new Dimension(12, 0));
    }
}
