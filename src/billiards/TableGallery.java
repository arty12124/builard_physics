package billiards;

import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Arrays;
import java.util.function.Consumer;

final class TableGallery extends SkinGallery<TableSkin> {
    TableGallery(TableSkin selected, Consumer<TableSkin> choose, Runnable returnToTable) {
        super("Выбор стола", "стол", Arrays.stream(TableSkin.values())
                .map(skin -> new Option<>(skin, skin.detail, skin.accent, new TablePreview(skin))).toList(),
                selected, choose, returnToTable);
    }

    private static final class TablePreview extends JPanel {
        private final TableSkin skin;

        TablePreview(TableSkin skin) {
            this.skin = skin;
            setPreferredSize(new Dimension(140, 110));
            getAccessibleContext().setAccessibleName("Внешний вид стола «" + skin + "»");
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            if (getWidth() <= 16 || getHeight() <= 16) return;
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(skin.backdrop);
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 9, 9);
            double scale = Math.min((getWidth() - 16) / 2.78, (getHeight() - 16) / 1.52);
            g.translate((getWidth() - BilliardsModel.WIDTH * scale) / 2,
                    (getHeight() - BilliardsModel.HEIGHT * scale) / 2);
            g.scale(scale, scale);
            skin.paint(g);
            g.dispose();
        }
    }
}
