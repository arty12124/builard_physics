package billiards;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.util.Arrays;
import java.util.function.Consumer;

final class CueGallery extends SkinGallery<CueSkin> {
    CueGallery(CueSkin selected, Consumer<CueSkin> choose, Runnable returnToTable) {
        super("Выбор кия", "кий", Arrays.stream(CueSkin.values())
                .map(skin -> new Option<>(skin, skin.detail, skin.accent, new CuePreview(skin))).toList(),
                selected, choose, returnToTable);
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
