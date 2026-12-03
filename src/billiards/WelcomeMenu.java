package billiards;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.io.IOException;
import java.net.URI;

final class WelcomeMenu extends JPanel {
    private static final URI PROJECT_URL = URI.create("https://github.com/arty12124/builard_physics");
    private static final Color RAIL = new Color(0x171d19);
    private static final Color RULE = new Color(0x3f483f);
    private static final Color ACTIVE_ROW = new Color(0x27342b);
    private static final Color PRESSED_ROW = new Color(0x303f33);
    private static final Font TITLE = new Font("Georgia", Font.PLAIN, 56);

    WelcomeMenu(Runnable solo, Runnable duo) {
        super(new BorderLayout());
        add(makeRail(solo, duo), BorderLayout.WEST);
        add(new WelcomeScene(), BorderLayout.CENTER);
    }

    private JPanel makeRail(Runnable solo, Runnable duo) {
        var rail = StudioTheme.panel(new BorderLayout(), RAIL);
        rail.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, RULE),
                BorderFactory.createEmptyBorder(31, 31, 29, 31)));
        rail.setPreferredSize(new Dimension(336, 490));

        var identity = StudioTheme.panel(new BorderLayout(0, 7), RAIL);
        var title = StudioTheme.label("Бильярд", 56, Font.PLAIN, StudioTheme.TEXT);
        title.setFont(TITLE);
        identity.add(title, BorderLayout.NORTH);
        identity.add(StudioTheme.label("Добро пожаловать за стол.", 15, Font.PLAIN, StudioTheme.MUTED),
                BorderLayout.SOUTH);

        var actions = StudioTheme.panel(new GridBagLayout(), RAIL);
        var rows = StudioTheme.panel(null, RAIL);
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
        rows.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, RULE));
        rows.add(new ModeButton("Играть одному", "Свободная тренировка", true, solo));
        rows.add(new ModeButton("Играть вдвоём", "Партия за одним компьютером", false, duo));
        var choices = StudioTheme.panel(new BorderLayout(0, 29), RAIL);
        choices.add(identity, BorderLayout.NORTH);
        choices.add(rows, BorderLayout.CENTER);
        var constraints = new GridBagConstraints();
        constraints.weightx = 1;
        constraints.weighty = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        actions.add(choices, constraints);
        rail.add(actions, BorderLayout.CENTER);

        var footer = StudioTheme.panel(new FlowLayout(FlowLayout.LEADING, 0, 0), RAIL);
        var gitHub = StudioTheme.button("GitHub", false);
        gitHub.setToolTipText("Открыть репозиторий проекта в браузере");
        gitHub.getAccessibleContext().setAccessibleDescription(gitHub.getToolTipText());
        gitHub.addActionListener(event -> openProject());
        footer.add(gitHub);
        rail.add(footer, BorderLayout.SOUTH);
        return rail;
    }

    private void openProject() {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(PROJECT_URL);
                return;
            }
        } catch (IOException | UnsupportedOperationException | SecurityException unavailable) {
            // Keep the address copyable when the desktop cannot open links.
        }
        var address = new JTextField(PROJECT_URL.toString());
        address.setEditable(false);
        JOptionPane.showMessageDialog(this, new Object[]{"Открой ссылку вручную:", address},
                "GitHub проекта", JOptionPane.INFORMATION_MESSAGE);
    }

    private static final class ModeButton extends JButton {
        private final String detail;
        private final boolean primary;

        ModeButton(String label, String detail, boolean primary, Runnable action) {
            super(label);
            this.detail = detail;
            this.primary = primary;
            setPreferredSize(new Dimension(260, 74));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));
            setAlignmentX(LEFT_ALIGNMENT);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            getAccessibleContext().setAccessibleDescription(detail);
            addActionListener(event -> action.run());
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            var g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            boolean hovered = getModel().isRollover();
            boolean pressed = getModel().isArmed() && getModel().isPressed();
            if (pressed || hovered || primary) {
                g.setColor(pressed ? PRESSED_ROW : ACTIVE_ROW);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
            if (primary) {
                g.setColor(StudioTheme.GOLD);
                g.fillRect(0, 0, 2, getHeight());
            }
            g.setColor(RULE);
            g.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
            if (isFocusOwner()) {
                g.setColor(StudioTheme.MINT);
                g.drawRect(2, 2, getWidth() - 5, getHeight() - 5);
            }
            g.translate(0, pressed ? 1 : 0);
            g.setFont(StudioTheme.BODY.deriveFont(Font.BOLD, 18f));
            g.setColor(primary ? StudioTheme.GOLD : StudioTheme.TEXT);
            g.drawString(getText(), 16, 31);
            g.setFont(StudioTheme.BODY.deriveFont(13f));
            g.setColor(StudioTheme.MUTED);
            g.drawString(detail, 16, 53);
            int x = getWidth() - 23;
            g.setColor(primary ? StudioTheme.GOLD : StudioTheme.MUTED);
            g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawLine(x - 10, 36, x, 36);
            g.drawLine(x - 4, 32, x, 36);
            g.drawLine(x - 4, 40, x, 36);
            g.dispose();
        }
    }
}
