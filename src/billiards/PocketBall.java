package billiards;

import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;

final class PocketBall {
    private static final int SIZE = 144;
    private static final Color IVORY = new Color(0xfff4dc);
    private static final BufferedImage[] SPHERES = new BufferedImage[16];

    private PocketBall() {}

    static void draw(Graphics2D graphics, int number, double radius, double roll) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int size = Math.max(1, (int) Math.round(radius * 2));
        g.drawImage(sphere(number), -size / 2, -size / 2, size, size, null);
        if (number == 0) {
            g.dispose();
            return;
        }

        double centerX = Math.sin(roll) * radius * .62;
        double centerY = Math.sin(roll * .7) * radius * .22;
        double badge = radius * .40;
        double badgeWidth = badge * (.66 + .34 * Math.cos(roll));
        g.translate(centerX, centerY);
        g.rotate(roll * .31);
        g.setPaint(new GradientPaint(0, (float) -badge, new Color(0xfffcf0),
                0, (float) badge, new Color(0xe6d5b5)));
        g.fill(new Ellipse2D.Double(-badgeWidth, -badge, badgeWidth * 2, badge * 2));
        g.setColor(new Color(0x212724));
        g.setFont(StudioTheme.BODY.deriveFont(Font.BOLD, (float) (badge * 1.31)));
        String text = String.valueOf(number);
        var font = g.getFontMetrics();
        g.drawString(text, -font.stringWidth(text) / 2f, (font.getAscent() - font.getDescent()) / 2f);
        g.dispose();
    }

    private static BufferedImage sphere(int number) {
        if (SPHERES[number] == null) SPHERES[number] = render(number);
        return SPHERES[number];
    }

    private static BufferedImage render(int number) {
        var image = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
        Color paint = StudioTheme.ballColor(number);
        for (int row = 0; row < SIZE; row++) {
            double y = 2 * (row + .5) / SIZE - 1;
            for (int column = 0; column < SIZE; column++) {
                double x = 2 * (column + .5) / SIZE - 1;
                double surface = 1 - x * x - y * y;
                if (surface <= 0) continue;
                double z = Math.sqrt(surface);
                double light = Math.max(0, -.43 * x - .54 * y + .724 * z);
                double highlight = Math.pow(Math.max(0, -.25 * x - .31 * y + .917 * z), 30);
                double reflection = .28 + .72 * light + .075 * Math.pow(1 - z, 3);
                double stripe = number <= 8 ? 1
                        : Math.clamp((.43 - Math.abs(.93 * y + .18 * z - .31 * x)) * 80 + .5, 0, 1);
                int alpha = (int) Math.round(255 * Math.min(1, surface * SIZE * .34));
                int red = channel(paint.getRed(), IVORY.getRed(), stripe, reflection, highlight);
                int green = channel(paint.getGreen(), IVORY.getGreen(), stripe, reflection, highlight);
                int blue = channel(paint.getBlue(), IVORY.getBlue(), stripe, reflection, highlight);
                image.setRGB(column, row, alpha << 24 | red << 16 | green << 8 | blue);
            }
        }
        return image;
    }

    private static int channel(int color, int cream, double stripe, double reflection, double highlight) {
        double pigment = color * stripe + cream * (1 - stripe);
        return (int) Math.round(Math.min(255, pigment * reflection + highlight * 194));
    }
}
