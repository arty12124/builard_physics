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
import java.util.ArrayDeque;
import java.util.SplittableRandom;

final class CueImpact {
    private static final double DURATION = 0.94;
    private static final double TRAIL_CUTOFF = 0.44;
    private static final double FLAME_DURATION = 0.55;
    private static final Color FIRE = new Color(0xf45121);
    private static final Color AMBER = new Color(0xffa02f);
    private static final Color FIRE_CORE = new Color(0xffeabb);
    private static final Color SMOKE = new Color(0xaa806e);
    private static final Color PLASMA = new Color(0x29c4de);
    private static final Color ION = new Color(0xbbfdff);

    private record TrailMark(double x, double y, double time) {}
    private record Spark(double vx, double vy, double size, double lifetime) {}

    private final CueSkin skin;
    private final double launchX;
    private final double launchY;
    private final double launchAngle;
    private final double intensity;
    private final long started = System.nanoTime();
    private final ArrayDeque<TrailMark> trail = new ArrayDeque<>();
    private final Spark[] sparks = new Spark[22];
    private BilliardsModel.BallView cue;
    private double heading;

    CueImpact(CueSkin skin, BilliardsModel.BallView cue) {
        this.skin = skin;
        this.cue = cue;
        launchX = cue.x();
        launchY = cue.y();
        heading = Math.atan2(cue.vy(), cue.vx());
        launchAngle = heading;
        intensity = 0.65 + 0.35 * cue.speed() / BilliardsModel.MAX_SPEED;
        trail.add(new TrailMark(launchX, launchY, 0));
        var random = new SplittableRandom();
        for (int i = 0; i < sparks.length; i++) {
            double bearing = heading + Math.PI + random.nextDouble(-2.1, 2.1);
            double velocity = intensity * random.nextDouble(0.21, 0.84);
            sparks[i] = new Spark(velocity * Math.cos(bearing), velocity * Math.sin(bearing),
                    random.nextDouble(0.002, 0.006), random.nextDouble(0.26, 0.68));
        }
    }

    void follow(BilliardsModel.BallView cue) {
        this.cue = cue;
        double age = elapsed();
        if (age >= TRAIL_CUTOFF || cue.pocketed() || cue.speed() < 0.025) return;
        heading = Math.atan2(cue.vy(), cue.vx());
        var last = trail.getLast();
        if (Math.hypot(cue.x() - last.x(), cue.y() - last.y()) >= 0.032) {
            trail.addLast(new TrailMark(cue.x(), cue.y(), age));
        }
    }

    boolean finished() { return elapsed() >= DURATION; }

    private double elapsed() { return (System.nanoTime() - started) / 1_000_000_000.0; }

    void paint(Graphics2D graphics) {
        double age = elapsed();
        Graphics2D g = (Graphics2D) graphics.create();
        if (skin == CueSkin.DRAGON) {
            drawFireTrail(g, age);
            pulse(g, age, FIRE, AMBER);
            if (age < DragonMaw.DURATION) {
                Graphics2D apparition = (Graphics2D) g.create();
                apparition.translate(launchX, launchY);
                apparition.rotate(launchAngle);
                DragonMaw.paint(apparition, age, intensity);
                if (age < 0.24) {
                    apparition.translate(-0.042 - 0.16 * age, 0);
                    CueSkin.DRAGON.paint(apparition);
                }
                apparition.dispose();
            }
            drawSparks(g, age, AMBER, FIRE_CORE);
            if (!cue.pocketed() && age < FLAME_DURATION) drawFlame(g, age);
        } else {
            drawChargeTrail(g, age);
            pulse(g, age, PLASMA, ION);
            if (age < CyborgCannon.DURATION) {
                Graphics2D apparition = (Graphics2D) g.create();
                apparition.translate(launchX, launchY);
                apparition.rotate(launchAngle);
                CyborgCannon.paint(apparition, age, intensity);
                apparition.dispose();
            }
            drawSparks(g, age, PLASMA, ION);
            if (!cue.pocketed() && age < 0.49) drawArcs(g, age);
        }
        g.dispose();
    }

    private void drawFireTrail(Graphics2D g, double age) {
        int index = 0;
        for (var mark : trail) {
            double lifetime = age - mark.time();
            double heat = Math.max(0, 1 - lifetime / 0.27);
            double smoke = Math.sin(Math.PI * Math.clamp(lifetime / 0.50, 0, 1));
            double drift = Math.sin(index++ * 1.9) * lifetime * 0.045;
            if (smoke > 0) glow(g, mark.x() + drift, mark.y() - lifetime * 0.13,
                    0.022 + lifetime * 0.13, SMOKE, smoke * 48);
            if (heat > 0) glow(g, mark.x(), mark.y(), 0.039 + heat * 0.03, FIRE, heat * 140);
        }
    }

    private void drawFlame(Graphics2D graphics, double age) {
        double heat = Math.pow(1 - age / FLAME_DURATION, 0.65);
        glow(graphics, cue.x(), cue.y(), 0.085 + 0.039 * intensity, AMBER, heat * 135);
        Graphics2D g = (Graphics2D) graphics.create();
        g.translate(cue.x(), cue.y());
        g.rotate(heading);
        double length = (0.112 + 0.16 * intensity) * (0.54 + 0.46 * heat);
        for (int i = 0; i < 4; i++) {
            double lane = (i - 1.5) * 0.024;
            double bend = 0.027 * Math.sin(age * 37 + 1.7 * i);
            double reach = length * (0.68 + 0.24 * Math.sin(age * 27 + i * 2));
            var flame = new Path2D.Double();
            flame.moveTo(-0.008, lane * 0.34);
            flame.curveTo(-0.040, lane - 0.029, -reach * 0.76, lane + bend + 0.012, -reach, lane + bend);
            flame.curveTo(-reach * 0.49, lane + bend - 0.025, -0.048, lane + 0.043, -0.008, lane * 0.34);
            g.setPaint(new GradientPaint(-0.01f, 0, opacity(i == 1 ? FIRE_CORE : AMBER, 250 * heat),
                    (float) -reach, 0, opacity(FIRE, 62 * heat)));
            g.fill(flame);
        }
        double spine = length * 0.68;
        var core = new Path2D.Double();
        core.moveTo(-0.011, 0);
        core.quadTo(-spine * 0.49, -0.034, -spine, 0.018 * Math.sin(age * 33));
        core.quadTo(-spine * 0.60, -0.002, -spine * 0.34, 0.019);
        core.quadTo(-0.022, 0.013, -0.011, 0);
        g.setPaint(new GradientPaint(-0.026f, 0, opacity(FIRE_CORE, 231 * heat),
                (float) -spine, 0, opacity(AMBER, 64 * heat)));
        g.fill(core);
        g.dispose();
    }

    private void drawChargeTrail(Graphics2D g, double age) {
        TrailMark previous = null;
        for (var mark : trail) {
            double intensity = 1 - (age - mark.time()) / 0.28;
            if (previous != null && intensity > 0) {
                var trace = new Line2D.Double(previous.x(), previous.y(), mark.x(), mark.y());
                stroke(g, trace, PLASMA, 93 * intensity, 0.026f);
                stroke(g, trace, ION, 167 * intensity, 0.004f);
            }
            previous = mark;
        }
    }

    private void drawArcs(Graphics2D graphics, double age) {
        double charge = 1 - age / 0.49;
        glow(graphics, cue.x(), cue.y(), 0.092, PLASMA, charge * 130);
        Graphics2D g = (Graphics2D) graphics.create();
        g.translate(cue.x(), cue.y());
        double radius = BilliardsModel.RADIUS + 0.012;
        for (int i = 0; i < 2; i++) {
            var halo = new Arc2D.Double(-radius, -radius, radius * 2, radius * 2,
                    age * 530 + i * 180, 76, Arc2D.OPEN);
            stroke(g, halo, PLASMA, 175 * charge, 0.011f);
            stroke(g, halo, ION, 235 * charge, 0.0035f);
        }
        for (int i = 0; i < 5; i++) {
            double angle = i * Math.PI * 2 / 5 + age * 2.1;
            double reach = (0.080 + intensity * 0.065) * (0.85 + 0.17 * Math.sin(age * 23 + i));
            Path2D arc = lightning(angle, radius * 0.74, reach, age, i);
            stroke(g, arc, PLASMA, 125 * charge, 0.015f);
            stroke(g, arc, ION, 245 * charge, 0.004f);
        }
        g.dispose();
    }

    private static Path2D lightning(double angle, double start, double reach, double age, int branch) {
        double dx = Math.cos(angle);
        double dy = Math.sin(angle);
        var path = new Path2D.Double();
        path.moveTo(dx * start, dy * start);
        double forkX = 0;
        double forkY = 0;
        for (int joint = 1; joint <= 5; joint++) {
            double length = start + joint * (reach - start) / 5;
            double jitter = 0.018 * Math.sin(age * 36 + joint * 2.7 + branch * 3.1);
            double x = dx * length - dy * jitter;
            double y = dy * length + dx * jitter;
            path.lineTo(x, y);
            if (joint == 3) {
                forkX = x;
                forkY = y;
            }
        }
        path.moveTo(forkX, forkY);
        path.lineTo(forkX + dx * 0.018 - dy * 0.016, forkY + dy * 0.018 + dx * 0.016);
        path.lineTo(forkX + dx * 0.035 - dy * 0.012, forkY + dy * 0.035 + dx * 0.012);
        return path;
    }

    private void pulse(Graphics2D g, double age, Color glow, Color edge) {
        double strength = Math.max(0, 1 - age / 0.30);
        if (strength == 0) return;
        double radius = 0.028 + age * 0.43 * intensity;
        glow(g, launchX, launchY, radius * 1.35, glow, strength * strength * 165);
        var ring = circle(launchX, launchY, radius);
        stroke(g, ring, glow, strength * 115, 0.016f);
        stroke(g, ring, edge, strength * 205, 0.004f);
    }

    private void drawSparks(Graphics2D g, double age, Color glow, Color core) {
        for (var spark : sparks) {
            double clarity = 1 - age / spark.lifetime();
            if (clarity <= 0) continue;
            double travel = age * (1 - 0.65 * age);
            double x = launchX + spark.vx() * travel;
            double y = launchY + spark.vy() * travel;
            var streak = new Line2D.Double(x - spark.vx() * 0.031, y - spark.vy() * 0.031, x, y);
            stroke(g, streak, glow, 175 * clarity, (float) spark.size());
            g.setColor(opacity(core, 235 * clarity));
            g.fill(circle(x, y, spark.size() * 0.49));
        }
    }

    private static void glow(Graphics2D g, double x, double y, double radius, Color tint, double strength) {
        g.setPaint(new RadialGradientPaint((float) x, (float) y, (float) radius,
                new float[]{0, 0.40f, 1}, new Color[]{opacity(tint, strength), opacity(tint, strength * 0.47), opacity(tint, 0)}));
        g.fill(circle(x, y, radius));
    }

    private static void stroke(Graphics2D g, java.awt.Shape path, Color color, double opacity, float width) {
        g.setColor(opacity(color, opacity));
        g.setStroke(new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(path);
    }

    private static Color opacity(Color color, double alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), (int) alpha);
    }

    private static Ellipse2D circle(double x, double y, double radius) {
        return new Ellipse2D.Double(x - radius, y - radius, radius * 2, radius * 2);
    }
}
