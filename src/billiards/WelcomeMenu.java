package billiards;

import javax.swing.BorderFactory;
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
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URI;

final class WelcomeMenu extends JPanel {
    private static final URI PROJECT_URL = URI.create("https://github.com/arty12124/builard_physics");
    private static final Color TEXT = new Color(0xfff3df);
    private static final Color SECONDARY_TEXT = new Color(0xb7c9d2);

    WelcomeMenu(Runnable solo, Runnable duo) {
        super(new BorderLayout());
        var lobby = new WelcomeScene();
        lobby.add(makeHeader(), BorderLayout.NORTH);
        lobby.add(makeModes(solo, duo), BorderLayout.CENTER);
        add(lobby);
    }

    private JPanel makeHeader() {
        var header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(19, 30, 0, 30));
        header.add(new BilliardsMark("Цифровая модель", true), BorderLayout.WEST);
        var links = new JPanel(new GridBagLayout());
        links.setOpaque(false);
        var gitHub = lobbyButton("GitHub");
        gitHub.setToolTipText("Открыть репозиторий проекта в браузере");
        gitHub.getAccessibleContext().setAccessibleDescription(gitHub.getToolTipText());
        gitHub.addActionListener(event -> openProject());
        links.add(gitHub);
        header.add(links, BorderLayout.EAST);
        return header;
    }

    private static JPanel makeModes(Runnable solo, Runnable duo) {
        var center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        var title = StudioTheme.label("Выбери режим игры", 32, Font.BOLD, TEXT);
        var cards = new JPanel(new GridLayout(1, 2, 24, 0));
        cards.setOpaque(false);
        cards.add(new ModeButton("Играть одному", "Свободная тренировка", true, solo));
        cards.add(new ModeButton("Играть вдвоём", "Партия за одним компьютером", false, duo));

        var row = new GridBagConstraints();
        row.gridx = 0;
        row.gridy = 0;
        row.insets = new Insets(0, 0, 18, 0);
        center.add(title, row);
        row.gridy = 1;
        row.insets = new Insets(0, 0, 54, 0);
        center.add(cards, row);
        return center;
    }

    private static JButton lobbyButton(String text) {
        var button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics graphics) {
                var g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean active = getModel().isRollover() || isFocusOwner();
                g.setColor(new Color(active ? 0x233d50 : 0x132331));
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g.setColor(new Color(active ? 0x9ebdce : 0x41586b));
                g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g.dispose();
                super.paintComponent(graphics);
            }
        };
        button.setFont(StudioTheme.BODY.deriveFont(Font.BOLD, 13f));
        button.setForeground(SECONDARY_TEXT);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setOpaque(false);
        button.setBorder(BorderFactory.createEmptyBorder(9, 15, 9, 15));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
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
        private static final int WIDTH = 314;
        private static final int ART_HEIGHT = 207;
        private static final int HEIGHT = ART_HEIGHT + 77;
        private static final Color GOLD = new Color(0xffd18a);
        private static final Color JADE = new Color(0x88ebd3);
        private final String detail;
        private final Color accent;
        private final BufferedImage art;

        ModeButton(String label, String detail, boolean primary, Runnable action) {
            super(label);
            this.detail = detail;
            accent = primary ? GOLD : JADE;
            art = makeArt(primary);
            setPreferredSize(new Dimension(WIDTH + 12, HEIGHT + 16));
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
            boolean highlighted = getModel().isRollover() || isFocusOwner();
            boolean pressed = getModel().isArmed() && getModel().isPressed();
            g.translate(6, pressed ? 7 : 3);
            g.setColor(new Color(0, 4, 9, 122));
            g.fillRoundRect(-3, 5, WIDTH + 6, HEIGHT + 4, 18, 18);

            var face = (Graphics2D) g.create();
            face.clip(new RoundRectangle2D.Double(0, 0, WIDTH, HEIGHT, 14, 14));
            face.drawImage(art, 0, 0, null);
            face.setPaint(new GradientPaint(0, ART_HEIGHT, new Color(0x1b2c39), 0, HEIGHT,
                    new Color(highlighted ? 0x203847 : 0x101c27)));
            face.fillRect(0, ART_HEIGHT, WIDTH, HEIGHT - ART_HEIGHT);
            face.setColor(accent);
            face.fillRect(0, ART_HEIGHT, WIDTH, 2);
            face.dispose();

            g.setColor(highlighted ? accent : new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 124));
            g.drawRoundRect(0, 0, WIDTH - 1, HEIGHT - 1, 14, 14);
            if (isFocusOwner()) {
                g.setStroke(new BasicStroke(1.7f));
                g.drawRoundRect(-3, -3, WIDTH + 5, HEIGHT + 5, 18, 18);
            }
            g.setFont(StudioTheme.BODY.deriveFont(Font.BOLD, 22f));
            g.setColor(TEXT);
            g.drawString(getText(), 18, ART_HEIGHT + 31);
            g.setFont(StudioTheme.BODY.deriveFont(13f));
            g.setColor(SECONDARY_TEXT);
            g.drawString(detail, 19, ART_HEIGHT + 54);
            int x = WIDTH - 35;
            int y = ART_HEIGHT + 38;
            g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), highlighted ? 78 : 32));
            g.fillOval(x - 16, y - 16, 32, 32);
            g.setColor(accent);
            g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawLine(x - 6, y, x + 5, y);
            g.drawLine(x + 1, y - 4, x + 5, y);
            g.drawLine(x + 1, y + 4, x + 5, y);
            g.dispose();
        }

        private static BufferedImage makeArt(boolean solo) {
            var image = new BufferedImage(WIDTH, ART_HEIGHT, BufferedImage.TYPE_INT_RGB);
            var g = image.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setPaint(new RadialGradientPaint(150, 88, 192, new float[]{0f, .56f, 1f}, solo
                    ? new Color[]{new Color(0xcc8945), new Color(0x8e482c), new Color(0x3d292d)}
                    : new Color[]{new Color(0x3a9d8c), new Color(0x175e63), new Color(0x12313e)}));
            g.fillRect(0, 0, WIDTH, ART_HEIGHT);

            g.setColor(new Color(255, 242, 207, 32));
            g.setStroke(new BasicStroke(1.2f));
            var felt = (Graphics2D) g.create();
            felt.translate(157, 125);
            felt.scale(1, .61);
            felt.draw(new Ellipse2D.Double(-115, -115, 230, 230));
            felt.draw(new Ellipse2D.Double(-85, -85, 170, 170));
            felt.dispose();

            if (solo) {
                var cue = (Graphics2D) g.create();
                cue.translate(97, 114);
                cue.rotate(-.30);
                cue.scale(284, 284);
                CueSkin.CLASSIC.paint(cue);
                cue.dispose();
                drawBall(g, 1, 204, 76, 35, .73);
                drawBall(g, 5, 231, 125, 36, -.48);
                drawBall(g, 8, 151, 110, 53, -.16);
            } else {
                var divider = new Path2D.Double();
                divider.moveTo(177, 24);
                divider.lineTo(198, 24);
                divider.lineTo(139, 182);
                divider.lineTo(130, 182);
                divider.closePath();
                g.setColor(new Color(180, 246, 232, 44));
                g.fill(divider);
                drawBall(g, 4, 101, 69, 32, -.53);
                drawBall(g, 2, 110, 128, 46, -.24);
                drawBall(g, 12, 208, 122, 34, .51);
                drawBall(g, 9, 225, 85, 45, .22);
            }
            g.dispose();
            return image;
        }

        private static void drawBall(Graphics2D g, int number, int x, int y, int radius, double roll) {
            var ball = (Graphics2D) g.create();
            ball.translate(x, y);
            var shadow = (Graphics2D) ball.create();
            shadow.translate(4, radius * .78);
            shadow.scale(1, .35);
            shadow.setPaint(new RadialGradientPaint(0, 0, radius * 1.18f, new float[]{0, .52f, 1},
                    new Color[]{new Color(9, 10, 15, 202), new Color(9, 10, 15, 112), new Color(9, 10, 15, 0)}));
            shadow.fill(new Ellipse2D.Double(-radius * 1.18, -radius * 1.18, radius * 2.36, radius * 2.36));
            shadow.dispose();
            PocketBall.draw(ball, number, radius, roll);
            ball.dispose();
        }
    }
}
