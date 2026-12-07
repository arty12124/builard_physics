package billiards;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.util.Comparator;

final class LobbyTable {
    private static final double WIDTH = BilliardsModel.WIDTH;
    private static final double HEIGHT = BilliardsModel.HEIGHT;
    private static final double RADIUS = BilliardsModel.RADIUS;
    private static final double RAIL = .125;
    private static final double RAIL_TOP = .046;
    private static final double CAMERA_DISTANCE = 4.25;
    private static final double SIN_YAW = Math.sin(-.20);
    private static final double COS_YAW = Math.cos(-.20);
    private static final double SIN_ELEVATION = Math.sin(.44);
    private static final double COS_ELEVATION = Math.cos(.44);
    private static final double CAMERA_X = WIDTH / 2 + CAMERA_DISTANCE * COS_ELEVATION * SIN_YAW;
    private static final double CAMERA_Y = HEIGHT / 2 + CAMERA_DISTANCE * COS_ELEVATION * COS_YAW;
    private static final Color WOOD_LIGHT = new Color(0x926946);
    private static final Color WOOD_DARK = new Color(0x402c28);
    private static final Color INLAY = new Color(0xb98d5b);

    private final double centerX;
    private final double centerY;
    private final double focalLength;
    private final Path2D felt;

    LobbyTable(int width, int height) {
        centerX = width * .50;
        centerY = height * .755;
        focalLength = Math.min(width * .285, height * .505) * CAMERA_DISTANCE;
        felt = face(project(0, 0, 0), project(WIDTH, 0, 0), project(WIDTH, HEIGHT, 0), project(0, HEIGHT, 0));
    }

    void paint(Graphics2D g) {
        paintFeet(g);
        var rim = octagon(RAIL, .081);
        paintSides(g, rim, RAIL_TOP - .019, -.154, new Color(0x5b3e31), new Color(0x1d1920));
        paintSides(g, rim, RAIL_TOP, RAIL_TOP - .019, new Color(0xa7764b), new Color(0x64422f));
        var wood = faceAtHeight(rim, RAIL_TOP);
        fill(g, wood, WOOD_LIGHT, WOOD_DARK);
        g.setColor(new Color(0xcb9b5b));
        g.setStroke(new BasicStroke(1f));
        g.draw(wood);

        var light = project(.95, .53, 0);
        g.setPaint(new RadialGradientPaint(light, (float) (focalLength * .26), new float[]{0, .66f, 1},
                new Color[]{new Color(0x3c9471), new Color(0x257354), new Color(0x174d40)}));
        g.fill(felt);
        paintSpots(g);

        for (double y : new double[]{0, HEIGHT}) {
            double outward = y == 0 ? -1 : 1;
            paintCushion(g, .105, y, WIDTH / 2 - .104, y, 0, outward);
            paintCushion(g, WIDTH / 2 + .104, y, WIDTH - .105, y, 0, outward);
            for (int i = 1; i < 8; i++) {
                if (i != 4) paintDiamond(g, WIDTH * i / 8, y + outward * .082, .016, .011);
            }
        }
        for (double x : new double[]{0, WIDTH}) {
            double outward = x == 0 ? -1 : 1;
            paintCushion(g, x, .105, x, HEIGHT - .105, outward, 0);
            for (int i = 1; i <= 3; i++) paintDiamond(g, x + outward * .082, HEIGHT * i / 4, .011, .016);
        }
        for (var pocket : BilliardsModel.POCKETS) paintPocket(g, pocket);
    }

    void paintShot(Graphics2D g, BilliardsModel.State state, boolean aiming, double pull) {
        var balls = state.balls().stream().filter(ball -> !ball.pocketed()).sorted(Comparator.comparingDouble(
                ball -> -depth(ball.x(), ball.y(), RADIUS))).toList();
        var surface = (Graphics2D) g.create();
        surface.clip(felt);
        if (aiming) paintCue(surface, state.cue(), pull);
        surface.setColor(new Color(5, 23, 18, 110));
        for (var ball : balls) surface.fill(circle(ball.x() + .009, ball.y() + .016, 0, RADIUS * 1.10));
        surface.dispose();

        for (var ball : balls) {
            var center = project(ball.x(), ball.y(), RADIUS);
            double size = RADIUS * focalLength / depth(ball.x(), ball.y(), RADIUS);
            var sphere = (Graphics2D) g.create();
            sphere.translate(center.x, center.y);
            PocketBall.draw(sphere, ball.number(), size, -.22);
            sphere.dispose();
        }
    }

    private void paintFeet(Graphics2D g) {
        var floor = face(project(-.24, .20, -.43), project(WIDTH + .19, .20, -.43),
                project(WIDTH + .24, HEIGHT + .21, -.43), project(-.22, HEIGHT + .21, -.43)).getBounds2D();
        var shadow = (Graphics2D) g.create();
        shadow.translate(floor.getCenterX(), floor.getCenterY());
        shadow.scale(floor.getWidth() / 2, floor.getHeight() / 2);
        shadow.setPaint(new RadialGradientPaint(0, 0, 1, new float[]{0, .60f, 1},
                new Color[]{new Color(0, 8, 15, 165), new Color(0, 8, 15, 99), new Color(0, 8, 15, 0)}));
        shadow.fill(new Ellipse2D.Double(-1, -1, 2, 2));
        shadow.dispose();
        for (double y : new double[]{.09, HEIGHT - .10}) {
            for (double x : new double[]{WIDTH - .16, .16}) {
                var leg = new double[][]{{x - .066, y - .074}, {x + .066, y - .074},
                        {x + .066, y + .074}, {x - .066, y + .074}};
                paintSides(g, leg, -.14, -.44, new Color(0x503b30), new Color(0x171b22));
                paintSides(g, leg, -.412, -.44, new Color(0x745a42), new Color(0x252229));
            }
        }
    }

    private void paintSides(Graphics2D g, double[][] perimeter, double top, double bottom, Color lit, Color dark) {
        for (int i = 0; i < perimeter.length; i++) {
            var a = perimeter[i];
            var b = perimeter[(i + 1) % perimeter.length];
            double facing = (CAMERA_X - a[0]) * (b[1] - a[1]) - (CAMERA_Y - a[1]) * (b[0] - a[0]);
            if (facing <= 0) continue;
            var p = project(a[0], a[1], top);
            var q = project(b[0], b[1], top);
            var side = face(p, q, project(b[0], b[1], bottom), project(a[0], a[1], bottom));
            boolean end = Math.abs(b[0] - a[0]) < Math.abs(b[1] - a[1]);
            fill(g, side, end ? lit.darker() : lit, dark);
            g.setColor(new Color(218, 172, 117, 65));
            g.draw(new Line2D.Double(p, q));
        }
    }

    private void paintCushion(Graphics2D g, double x1, double y1, double x2, double y2, double nx, double ny) {
        var p = project(x1, y1, .010);
        var q = project(x2, y2, .010);
        var r = project(x2 + nx * .045, y2 + ny * .045, RAIL_TOP);
        var s = project(x1 + nx * .045, y1 + ny * .045, RAIL_TOP);
        fill(g, face(p, q, r, s), new Color(0x376d56), new Color(0x0d322c));
        g.setColor(new Color(170, 214, 161, 67));
        g.draw(new Line2D.Double(p, q));
    }

    private void paintDiamond(Graphics2D g, double x, double y, double halfWidth, double halfHeight) {
        var inlay = face(project(x - halfWidth, y, RAIL_TOP), project(x, y - halfHeight, RAIL_TOP),
                project(x + halfWidth, y, RAIL_TOP), project(x, y + halfHeight, RAIL_TOP));
        g.setColor(INLAY);
        g.fill(inlay);
    }

    private void paintPocket(Graphics2D g, BilliardsModel.Point pocket) {
        double x = pocket.x();
        double y = pocket.y() + (pocket.y() == 0 ? -.021 : .021);
        if (x != WIDTH / 2) x += x == 0 ? -.022 : .022;
        var collar = circle(x, y, .031, .098);
        fill(g, collar, new Color(0x7d6250), new Color(0x291e1a));
        var opening = circle(x, y, .032, .080);
        fill(g, opening, new Color(0x060b10), new Color(0x302725));
        var well = (Graphics2D) g.create();
        well.clip(opening);
        well.setColor(new Color(0x080c10));
        well.fill(circle(x, y, -.022, .066));
        well.dispose();
        g.setColor(new Color(255, 215, 165, 64));
        g.draw(collar);
    }

    private void paintSpots(Graphics2D g) {
        g.setColor(new Color(250, 216, 152, 95));
        g.fill(circle(WIDTH / 4, HEIGHT / 2, 0, .005));
        g.fill(circle(3 * WIDTH / 4, HEIGHT / 2, 0, .005));
    }

    private void paintCue(Graphics2D g, BilliardsModel.BallView cue, double pull) {
        g.setColor(new Color(245, 220, 165, 125));
        g.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f,
                new float[]{6f, 6f}, 0));
        g.draw(new Line2D.Double(project(cue.x() + .04, cue.y(), .009),
                project(WIDTH * .68 - .06, cue.y(), .009)));

        double x = cue.x() - RADIUS - .007 - .105 * pull;
        var tip = project(x, cue.y(), RADIUS);
        var butt = project(x - .42, cue.y(), RADIUS + .018);
        double axisX = (tip.x - butt.x) / .42;
        double axisY = (tip.y - butt.y) / .42;
        var stick = (Graphics2D) g.create();
        stick.transform(new AffineTransform(axisX, axisY, -axisY, axisX, tip.x, tip.y));
        CueSkin.CLASSIC.paint(stick);
        stick.dispose();
    }

    private Path2D circle(double x, double y, double z, double radius) {
        var outline = new Path2D.Double();
        for (int i = 0; i < 28; i++) {
            double angle = i * Math.PI / 14;
            var p = project(x + radius * Math.cos(angle), y + radius * Math.sin(angle), z);
            if (i == 0) outline.moveTo(p.x, p.y);
            else outline.lineTo(p.x, p.y);
        }
        outline.closePath();
        return outline;
    }

    private static double[][] octagon(double rim, double cut) {
        double left = -rim;
        double right = WIDTH + rim;
        double far = -rim;
        double near = HEIGHT + rim;
        return new double[][]{{left + cut, far}, {right - cut, far}, {right, far + cut}, {right, near - cut},
                {right - cut, near}, {left + cut, near}, {left, near - cut}, {left, far + cut}};
    }

    private Path2D faceAtHeight(double[][] outline, double z) {
        var points = new Point2D.Double[outline.length];
        for (int i = 0; i < outline.length; i++) points[i] = project(outline[i][0], outline[i][1], z);
        return face(points);
    }

    private static Path2D face(Point2D.Double... points) {
        var outline = new Path2D.Double();
        outline.moveTo(points[0].x, points[0].y);
        for (int i = 1; i < points.length; i++) outline.lineTo(points[i].x, points[i].y);
        outline.closePath();
        return outline;
    }

    private static void fill(Graphics2D g, Path2D face, Color top, Color bottom) {
        var bounds = face.getBounds2D();
        g.setPaint(new GradientPaint(0f, (float) bounds.getMinY(), top, 0f, (float) bounds.getMaxY(), bottom));
        g.fill(face);
    }

    private Point2D.Double project(double x, double y, double z) {
        double lateral = (x - WIDTH / 2) * COS_YAW - (y - HEIGHT / 2) * SIN_YAW;
        double towardCamera = towardCamera(x, y);
        double up = z * COS_ELEVATION - towardCamera * SIN_ELEVATION;
        double scale = focalLength / depth(x, y, z);
        return new Point2D.Double(centerX + lateral * scale, centerY - up * scale);
    }

    private static double depth(double x, double y, double z) {
        return CAMERA_DISTANCE - towardCamera(x, y) * COS_ELEVATION - z * SIN_ELEVATION;
    }

    private static double towardCamera(double x, double y) {
        return (x - WIDTH / 2) * SIN_YAW + (y - HEIGHT / 2) * COS_YAW;
    }
}
