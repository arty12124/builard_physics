package billiards;

import billiards.BilliardsModel.Point;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.font.FontRenderContext;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

final class TableMotion {
    private static final double WIDTH = BilliardsModel.WIDTH;
    private static final double HEIGHT = BilliardsModel.HEIGHT;
    private static final Color PINK = new Color(0xffc4d9);
    private static final Color EMBER = new Color(0xea592d);
    private static final Color MOLTEN = new Color(0xffb869);
    private static final Color GOLD = new Color(0xf8cf8d);
    private static final Area LAVA_AREA = createLavaArea();
    private static final List<Vein> VEINS = List.of(
            vein(-.02, -.080, .29, -.071, .47, -.093, .78, -.057, 1.01, -.081, 1.18, -.064),
            vein(1.36, HEIGHT + .081, 1.58, HEIGHT + .057, 1.85, HEIGHT + .088,
                    2.14, HEIGHT + .063, 2.38, HEIGHT + .092, WIDTH, HEIGHT + .075),
            vein(-.083, .07, -.091, .31, -.059, .57, -.077, .87, -.065, 1.13),
            vein(WIDTH + .079, .16, WIDTH + .055, .41, WIDTH + .090, .62, WIDTH + .071, .86, WIDTH + .090, 1.14),
            vein(.06, .03, .16, .095, .26, .091, .32, .137),
            vein(WIDTH - .04, HEIGHT - .025, WIDTH - .19, HEIGHT - .12, WIDTH - .28, HEIGHT - .106,
                    WIDTH - .35, HEIGHT - .16));

    private static final class Glyphs {
        private static final List<Shape> CHARACTERS = glyphs();
    }

    private record Vein(Path2D branches, List<Point> channel, double length) {
        Point at(double distance) {
            for (int i = 1; i < channel.size(); i++) {
                Point a = channel.get(i - 1);
                Point b = channel.get(i);
                double segment = Math.hypot(b.x() - a.x(), b.y() - a.y());
                if (distance <= segment) {
                    double share = distance / segment;
                    return new Point(a.x() + (b.x() - a.x()) * share, a.y() + (b.y() - a.y()) * share);
                }
                distance -= segment;
            }
            return channel.getLast();
        }
    }

    private TableMotion() {}

    static void paint(Graphics2D graphics, TableSkin skin, double time) {
        if (skin == TableSkin.CLASSIC) return;
        Graphics2D g = (Graphics2D) graphics.create();
        if (skin == TableSkin.INFERNAL) {
            g.clip(LAVA_AREA);
            lavaFlow(g, time);
        } else {
            g.clip(TableSkin.FELT);
            if (skin == TableSkin.SAKURA) petals(g, time);
            else luckySymbols(g, time);
        }
        g.dispose();
    }

    private static void petals(Graphics2D g, double time) {
        for (int corner = 0; corner < 2; corner++) {
            for (int i = 0; i < 6; i++) {
                double phase = cycle(time * (.19 + .013 * (i % 3)) + i * .19 + corner * .33);
                double drift = .055 * Math.sin(phase * Math.PI * 2 + i * 1.8);
                double x = (corner == 0 ? .16 : WIDTH - .19)
                        + (corner == 0 ? 1 : -1) * (.38 * phase + drift + .016 * i);
                double y = (corner == 0 ? .075 : HEIGHT - .36) + .23 * phase + .012 * (i % 3);
                double radius = .011 + .003 * (i % 3);
                int alpha = (int) (147 * Math.sin(Math.PI * phase));
                Graphics2D petal = (Graphics2D) g.create();
                petal.translate(x, y);
                petal.rotate(phase * 5.0 + i);
                petal.scale(.65 + .35 * Math.abs(Math.cos(phase * 6 + i)), 1);
                var shape = new Path2D.Double();
                shape.moveTo(0, -radius);
                shape.curveTo(radius * 1.6, -radius * .46, radius * .90, radius * .62, 0, radius);
                shape.curveTo(-radius * .95, radius * .64, -radius * 1.5, -radius * .40, 0, -radius);
                petal.setColor(tint(PINK, alpha));
                petal.fill(shape);
                TableSkin.line(petal, tint(new Color(0xffe4ed), alpha * 3 / 4), .0014f);
                petal.draw(new Line2D.Double(0, -.006, 0, .005));
                petal.dispose();
            }
        }
    }

    static void paintLavaChannels(Graphics2D g) {
        for (Vein vein : VEINS) {
            TableSkin.line(g, new Color(67, 24, 23, 235), .022f);
            g.draw(vein.branches());
            TableSkin.line(g, tint(EMBER, 160), .013f);
            g.draw(vein.branches());
            TableSkin.line(g, tint(MOLTEN, 200), .0045f);
            g.draw(vein.branches());
        }
    }

    private static void lavaFlow(Graphics2D g, double time) {
        for (int i = 0; i < VEINS.size(); i++) {
            Vein vein = VEINS.get(i);
            double phase = cycle(time * .26 + i * .237);
            double length = Math.min(.15, vein.length() * .32);
            double strength = Math.sin(Math.PI * phase);
            double front = phase * vein.length();
            Point previous = vein.at(Math.max(0, front - length));
            for (int j = 1; j <= 7; j++) {
                Point current = vein.at(Math.max(0, front - length + j * length / 7));
                var streak = new Line2D.Double(previous.x(), previous.y(), current.x(), current.y());
                TableSkin.line(g, tint(EMBER, (int) (strength * j * 21)), .027f);
                g.draw(streak);
                TableSkin.line(g, tint(new Color(0xffe19a), (int) (strength * j * 31)), .007f);
                g.draw(streak);
                previous = current;
            }
        }
    }

    private static Vein vein(double... coords) {
        var crack = new Path2D.Double();
        var center = new ArrayList<Point>();
        var first = new Point(coords[0], coords[1]);
        center.add(first);
        crack.moveTo(first.x(), first.y());
        double length = 0;
        for (int i = 2; i < coords.length; i += 2) {
            double x = coords[i], y = coords[i + 1];
            double midX = (x + coords[i - 2]) / 2;
            double midY = (y + coords[i - 1]) / 2 + (i % 4 == 0 ? -.018 : .014);
            length += Math.hypot(midX - coords[i - 2], midY - coords[i - 1]) + Math.hypot(x - midX, y - midY);
            center.add(new Point(midX, midY));
            center.add(new Point(x, y));
            crack.lineTo(midX, midY);
            crack.lineTo(x, y);
            if (i % 4 == 0) {
                crack.lineTo(x + .047, y + .032);
                crack.lineTo(x + .07, y + .017);
                crack.moveTo(x, y);
            }
        }
        return new Vein(crack, List.copyOf(center), length);
    }

    private static Area createLavaArea() {
        var visible = new Area(new RoundRectangle2D.Double(-.115, -.115, WIDTH + .23, HEIGHT + .23, .19, .19));
        double r = BilliardsModel.POCKET_RADIUS + .004;
        for (var pocket : BilliardsModel.POCKETS) {
            visible.subtract(new Area(new Ellipse2D.Double(pocket.x() - r, pocket.y() - r, r * 2, r * 2)));
        }
        return visible;
    }

    private static void luckySymbols(Graphics2D g, double time) {
        var glyphs = Glyphs.CHARACTERS;
        if (glyphs.isEmpty()) return;
        for (int i = 0; i < 6; i++) {
            double phase = cycle(time * .14 + i * .213);
            boolean right = i < 3;
            double x = (right ? WIDTH - .16 : .14) + (right ? -1 : 1) * (phase * .36 + i % 3 * .082);
            double y = (right ? .20 : HEIGHT - .18) + .052 * Math.sin(phase * Math.PI * 2 + i * .7);
            double size = .049 + .009 * (i % 3);
            int alpha = (int) (141 * Math.sin(Math.PI * phase));
            Graphics2D token = (Graphics2D) g.create();
            token.translate(x, y);
            token.rotate(.10 * Math.sin(time * .85 + i));
            token.scale(size, size);
            token.setColor(tint(GOLD, alpha));
            token.fill(glyphs.get(i % glyphs.size()));
            token.dispose();
        }
    }

    private static List<Shape> glyphs() {
        var context = new FontRenderContext(null, true, true);
        for (String family : List.of("Microsoft YaHei", "SimSun", "Noto Serif CJK SC", "Noto Sans CJK SC", Font.DIALOG)) {
            Font font = new Font(family, Font.PLAIN, 100);
            if (font.canDisplayUpTo("福吉祥") != -1) continue;
            return List.of("福", "吉", "祥").stream().map(character -> {
                Shape shape = font.createGlyphVector(context, character).getOutline();
                var bounds = shape.getBounds2D();
                var transform = AffineTransform.getScaleInstance(.01, .01);
                transform.translate(-bounds.getCenterX(), -bounds.getCenterY());
                return transform.createTransformedShape(shape);
            }).toList();
        }
        return List.of();
    }

    private static Color tint(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }

    private static double cycle(double value) { return value - Math.floor(value); }
}
