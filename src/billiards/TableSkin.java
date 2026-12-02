package billiards;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

enum TableSkin {
    CLASSIC("Классика", "Дерево и зелёное сукно",
            0x14211b, 0x956849, 0x4c3426, 0xb78f61, 0x174431, 0x307354, 0x1d513d, 0x24352a, 0x080e0b),
    SAKURA("Сакура", "Цветы и розовый лак",
            0x251b26, 0xa24f71, 0x532941, 0xf2a9c0, 0x79405f, 0x995a7b, 0x563452, 0xe6a2bb, 0x20101e),
    INFERNAL("Адский", "Камень и лавовые жилы",
            0x211a1a, 0x63332b, 0x251819, 0xff9a51, 0x572423, 0x74332f, 0x361f23, 0x513132, 0x170d11),
    CHINA("Китай", "Красный лак и золото",
            0x291c19, 0xb64136, 0x582124, 0xf5c67a, 0x8d3026, 0x9e423b, 0x59272d, 0xd6a454, 0x211115);

    private static final double WIDTH = BilliardsModel.WIDTH;
    private static final double HEIGHT = BilliardsModel.HEIGHT;
    private static final double RAIL = 0.115;
    static final RoundRectangle2D FELT = new RoundRectangle2D.Double(0, 0, WIDTH, HEIGHT, 0.035, 0.035);
    private final String title;
    final String detail;
    final Color backdrop;
    final Color accent;
    private final Color frameLight;
    private final Color frameDark;
    private final Color cushion;
    private final Color clothLight;
    private final Color clothDark;
    private final Color pocketEdge;
    private final Color pocketWell;

    TableSkin(String title, String detail, int backdrop, int frameLight, int frameDark, int accent,
            int cushion, int clothLight, int clothDark, int pocketEdge, int pocketWell) {
        this.title = title;
        this.detail = detail;
        this.backdrop = new Color(backdrop);
        this.frameLight = new Color(frameLight);
        this.frameDark = new Color(frameDark);
        this.accent = new Color(accent);
        this.cushion = new Color(cushion);
        this.clothLight = new Color(clothLight);
        this.clothDark = new Color(clothDark);
        this.pocketEdge = new Color(pocketEdge);
        this.pocketWell = new Color(pocketWell);
    }

    @Override
    public String toString() { return title; }

    void paint(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 76));
        g.fill(new RoundRectangle2D.Double(-0.126, -0.104, WIDTH + 0.252, HEIGHT + 0.255, 0.21, 0.21));
        g.setPaint(new GradientPaint(0, -0.11f, frameLight, (float) WIDTH, (float) HEIGHT, frameDark));
        g.fill(frame(RAIL, 0.19));
        g.setColor(cushion);
        g.fill(frame(0.053, 0.09));
        g.setPaint(new RadialGradientPaint((float) (WIDTH * .44), (float) (HEIGHT * .38), 1.58f,
                new float[]{0f, .70f, 1f}, new Color[]{clothLight, clothDark.brighter(), clothDark}));
        g.fill(FELT);
        paintOrnaments(g);
        line(g, opacity(accent, 156), .004f);
        g.draw(frame(.106, .175));
        line(g, opacity(frameDark, 220), .004f);
        g.draw(FELT);
        paintMarkers(g);
        for (var pocket : BilliardsModel.POCKETS) paintPocket(g, pocket);
    }

    private void paintOrnaments(Graphics2D graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.clip(frame(RAIL, .19));
        switch (this) {
            case CLASSIC -> { }
            case SAKURA -> {
                sakuraBranch(g, .10, .16, 1);
                sakuraBranch(g, WIDTH - .10, HEIGHT - .13, -1);
                sakuraSprig(g, .42, -.076);
                sakuraSprig(g, WIDTH - .53, HEIGHT + .08);
            }
            case INFERNAL -> {
                TableMotion.paintLavaChannels(g);
                embers(g, .105, .063, 1);
                embers(g, WIDTH - .105, HEIGHT - .061, -1);
            }
            case CHINA -> {
                fret(g, .11, -.075, 29);
                fret(g, .11, HEIGHT + .077, 29);
                clouds(g, .10, .14, 1);
                clouds(g, WIDTH - .10, HEIGHT - .12, -1);
                g.rotate(Math.PI / 2);
                fret(g, .12, .078, 13);
                fret(g, .12, -WIDTH - .078, 13);
            }
        }
        g.dispose();
    }

    private void sakuraBranch(Graphics2D graphics, double x, double y, int direction) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.translate(x, y);
        g.scale(direction, direction);
        line(g, new Color(0x5f3b51), .009f);
        var branch = new Path2D.Double();
        branch.moveTo(-.1, .18);
        branch.curveTo(.071, .19, .154, .044, .42, -.032);
        branch.moveTo(.064, .144);
        branch.quadTo(.145, .094, .131, -.021);
        branch.moveTo(.212, .064);
        branch.quadTo(.265, .063, .316, .103);
        g.draw(branch);
        flower(g, .13, -.017, .042, 215);
        flower(g, .27, .039, .035, 175);
        flower(g, .40, -.027, .044, 225);
        flower(g, .324, .107, .030, 158);
        flower(g, .034, .166, .026, 160);
        g.dispose();
    }

    private void sakuraSprig(Graphics2D g, double x, double y) {
        line(g, opacity(accent, 200), .003f);
        g.draw(new Line2D.Double(x - .125, y + .006, x + .18, y - .007));
        for (int i = 0; i < 3; i++) flower(g, x + i * .072, y, .019, 220);
    }

    private void flower(Graphics2D graphics, double x, double y, double radius, int alpha) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.translate(x, y);
        g.setColor(opacity(accent, alpha));
        for (int i = 0; i < 5; i++) {
            g.fill(new Ellipse2D.Double(-radius * .35, -radius, radius * .70, radius * .91));
            g.rotate(2 * Math.PI / 5);
        }
        g.setColor(new Color(0xffdfeb));
        g.fill(circle(0, 0, radius * .16));
        g.dispose();
    }

    private static void embers(Graphics2D g, double x, double y, int direction) {
        for (int i = 0; i < 12; i++) {
            double dx = (i * 7 % 13) * .021;
            double dy = (i * 11 % 17) * .008;
            double radius = .002 + (i % 4) * .0009;
            double px = x + direction * dx, py = y + direction * dy;
            g.setColor(new Color(241, 74, 39, 73));
            g.fill(circle(px, py, radius * 2.25));
            g.setColor(new Color(255, 160, 74, 156));
            g.fill(circle(px, py, radius));
        }
    }

    private void fret(Graphics2D g, double x, double y, int repeats) {
        line(g, opacity(accent, 174), .0028f);
        for (int i = 0; i < repeats; i++) {
            double start = x + i * .079;
            var key = new Path2D.Double();
            key.moveTo(start, y + .014);
            key.lineTo(start, y - .016);
            key.lineTo(start + .056, y - .016);
            key.lineTo(start + .056, y + .016);
            key.lineTo(start + .016, y + .016);
            key.lineTo(start + .016, y - .003);
            key.lineTo(start + .041, y - .003);
            key.lineTo(start + .041, y + .006);
            g.draw(key);
        }
    }

    private void clouds(Graphics2D graphics, double x, double y, int direction) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.translate(x, y);
        g.scale(direction, direction);
        for (int i = 0; i < 3; i++) {
            double ox = i * .135, oy = i * -.043;
            var scroll = new Path2D.Double();
            scroll.moveTo(ox, oy + .065);
            scroll.curveTo(ox + .09, oy + .065, ox + .127, oy - .025, ox + .181, oy - .015);
            scroll.curveTo(ox + .237, oy - .007, ox + .224, oy + .055, ox + .18, oy + .043);
            scroll.quadTo(ox + .16, oy + .037, ox + .181, oy + .017);
            line(g, opacity(accent, 133), .0045f);
            g.draw(scroll);
            line(g, opacity(accent, 95), .003f);
            g.draw(new Line2D.Double(ox + .09, oy + .092, ox + .235, oy + .092));
        }
        g.dispose();
    }

    private void paintMarkers(Graphics2D g) {
        g.setColor(opacity(accent, 140));
        g.fill(circle(WIDTH / 4, HEIGHT / 2, .005));
        g.fill(circle(WIDTH * .68, HEIGHT / 2, .005));
        for (int i = 1; i < 8; i++) {
            if (i != 4) {
                marker(g, WIDTH * i / 8, -.083);
                marker(g, WIDTH * i / 8, HEIGHT + .083);
            }
        }
        for (int i = 1; i < 4; i++) {
            marker(g, -.082, HEIGHT * i / 4);
            marker(g, WIDTH + .082, HEIGHT * i / 4);
        }
    }

    private void marker(Graphics2D g, double x, double y) {
        g.setColor(opacity(accent, this == CHINA ? 135 : 215));
        if (this == CLASSIC) g.fill(circle(x, y, .007));
        else {
            var diamond = new Path2D.Double();
            diamond.moveTo(x - .010, y);
            diamond.lineTo(x, y - .006);
            diamond.lineTo(x + .010, y);
            diamond.lineTo(x, y + .006);
            diamond.closePath();
            g.fill(diamond);
        }
    }

    private void paintPocket(Graphics2D graphics, BilliardsModel.Point pocket) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.translate(pocket.x(), pocket.y());
        double radius = BilliardsModel.POCKET_RADIUS;
        switch (this) {
            case CLASSIC -> {
                g.setColor(pocketEdge);
                g.fill(circle(0, 0, radius + .011));
            }
            case SAKURA -> {
                for (int i = 0; i < 5; i++) {
                    g.setColor(pocketEdge);
                    g.fill(new Ellipse2D.Double(-.036, -.101, .072, .081));
                    g.setColor(opacity(frameDark, 140));
                    g.draw(new Ellipse2D.Double(-.029, -.096, .058, .075));
                    g.rotate(2 * Math.PI / 5);
                }
            }
            case INFERNAL, CHINA -> {
                var shell = new Path2D.Double();
                for (int i = 0; i < 8; i++) {
                    double angle = (i + .5) * Math.PI / 4;
                    double edge = radius + (this == INFERNAL && i % 2 == 0 ? .025 : .017);
                    double x = Math.cos(angle) * edge, y = Math.sin(angle) * edge;
                    if (i == 0) shell.moveTo(x, y);
                    else shell.lineTo(x, y);
                }
                shell.closePath();
                g.setPaint(new GradientPaint(-.05f, -.075f, pocketEdge.brighter(), .06f, .075f, pocketEdge.darker()));
                g.fill(shell);
                line(g, opacity(accent, 195), .004f);
                g.draw(shell);
                for (int i = 0; i < 4; i++) {
                    if (this == CHINA) {
                        line(g, frameDark, .0022f);
                        g.draw(new Arc2D.Double(-.016, -.083, .032, .008, 0, 180, Arc2D.OPEN));
                        g.setColor(accent);
                        g.fill(circle(0, -.077, .0028));
                    } else {
                        line(g, new Color(0x23191d), .0035f);
                        g.draw(new Line2D.Double(-.032, -.083, -.025, -.072));
                        line(g, accent, .002f);
                        g.draw(new Line2D.Double(-.029, -.084, -.022, -.073));
                    }
                    g.rotate(Math.PI / 2);
                }
            }
        }
        g.setPaint(new GradientPaint(0, -.040f, pocketWell, 0, .070f, frameDark.darker()));
        g.fill(circle(0, 0, radius));
        line(g, opacity(accent, this == CLASSIC ? 71 : 215), .004f);
        g.draw(new Arc2D.Double(-radius, -radius, 2 * radius, 2 * radius, 28, 272, Arc2D.OPEN));
        g.dispose();
    }

    static void line(Graphics2D g, Color color, float width) {
        g.setColor(color);
        g.setStroke(new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
    }

    private static RoundRectangle2D frame(double inset, double arc) {
        return new RoundRectangle2D.Double(-inset, -inset, WIDTH + inset * 2, HEIGHT + inset * 2, arc, arc);
    }

    private static Ellipse2D circle(double x, double y, double radius) {
        return new Ellipse2D.Double(x - radius, y - radius, 2 * radius, 2 * radius);
    }

    private static Color opacity(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }
}
