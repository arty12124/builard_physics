package billiards;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.util.function.Consumer;

final class CueGallery extends JPanel {
    private final javax.swing.JButton back = StudioTheme.button("К столу", false);

    CueGallery(CueSkin selected, Consumer<CueSkin> choose, Runnable returnToTable) {
        super(new BorderLayout(0, 18));
        setBackground(StudioTheme.BACKGROUND);
        var header = StudioTheme.panel(new BorderLayout(14, 0), StudioTheme.BACKGROUND);
        header.add(StudioTheme.label("Выбор кия", 28, Font.BOLD, StudioTheme.TEXT), BorderLayout.WEST);
        back.addActionListener(event -> returnToTable.run());
        header.add(back, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);
        var cards = StudioTheme.panel(new GridLayout(1, CueSkin.values().length, 12, 0), StudioTheme.BACKGROUND);
        for (CueSkin skin : CueSkin.values()) cards.add(card(skin, skin == selected, choose));
        add(cards, BorderLayout.CENTER);
    }

    void focusBack() { back.requestFocusInWindow(); }

    private JPanel card(CueSkin skin, boolean selected, Consumer<CueSkin> choose) {
        var card = StudioTheme.panel(new BorderLayout(0, 12), StudioTheme.SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(selected ? skin.accent : StudioTheme.BORDER),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        var details = StudioTheme.panel(new BorderLayout(0, 4), StudioTheme.SURFACE);
        details.add(StudioTheme.label(skin.toString(), 20, Font.BOLD, StudioTheme.TEXT), BorderLayout.NORTH);
        details.add(StudioTheme.label("<html>" + skin.detail + "</html>", 12, Font.PLAIN, StudioTheme.MUTED),
                BorderLayout.CENTER);
        card.add(details, BorderLayout.NORTH);
        card.add(new CuePreview(skin), BorderLayout.CENTER);
        var button = StudioTheme.button(selected ? "Выбран" : "Выбрать", !selected);
        button.setEnabled(!selected);
        button.getAccessibleContext().setAccessibleName("Выбрать кий «" + skin + "»");
        button.addActionListener(event -> choose.accept(skin));
        card.add(button, BorderLayout.SOUTH);
        return card;
    }

    private static final class CuePreview extends JPanel {
        private final CueSkin skin;

        CuePreview(CueSkin skin) {
            this.skin = skin;
            setPreferredSize(new Dimension(205, 118));
            getAccessibleContext().setAccessibleName("Внешний вид кия «" + skin + "»");
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color accent = skin.accent;
            g.setPaint(new RadialGradientPaint(getWidth() * 0.46f, getHeight() * 0.51f, getWidth() * 0.66f,
                    new float[]{0, 1}, new Color[]{new Color(accent.getRed() / 4, accent.getGreen() / 4,
                        accent.getBlue() / 4), StudioTheme.BACKGROUND}));
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 9, 9);
            double displayWidth = Math.min(315, getWidth());
            g.translate(getWidth() / 2.0 + displayWidth * 0.41, getHeight() * 0.42);
            g.rotate(-0.18);
            g.scale(displayWidth * 1.98, displayWidth * 3.30);
            skin.paint(g);
            g.dispose();
        }
    }
}
