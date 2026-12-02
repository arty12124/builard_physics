package billiards;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;

final class DragonMaw {
    static final double DURATION = 0.60;
    private static final Color GOLD = new Color(0xffbd6c);
    private static final Color EMBER = new Color(0xa84833);
    private static final Color SHADOW = new Color(0x381916);
    private static final Color IVORY = new Color(0xffe5b3);

    private DragonMaw() {}

    static void paint(Graphics2D graphics, double age, double intensity) {
        double arrival = Math.clamp(age / 0.09, 0, 1);
        double fade = Math.clamp((DURATION - age) / 0.27, 0, 1);
        double openness = Math.sin(Math.PI * Math.clamp((age + 0.025) / 0.57, 0, 1));
        Graphics2D g = (Graphics2D) graphics.create();
        g.setComposite(AlphaComposite.SrcOver.derive((float) (arrival * fade)));
        g.translate(-0.25 - (1 - arrival) * 0.075, 0);
        g.scale(0.91 + 0.09 * intensity, 0.91 + 0.09 * intensity);

        g.setPaint(new RadialGradientPaint(-0.07f, 0, 0.255f, new float[]{0, 0.5f, 1},
                new Color[]{new Color(248, 100, 33, 155), new Color(202, 59, 22, 100), new Color(196, 45, 10, 0)}));
        g.fill(new Ellipse2D.Double(-0.325, -0.255, 0.51, 0.51));

        g.setPaint(new GradientPaint(-0.04f, 0.015f, new Color(0xffd888), 0.20f, 0, new Color(255, 106, 28, 0)));
        var breath = new Path2D.Double();
        double tongue = 0.155 + 0.047 * Math.sin(age * 31);
        double spread = 0.009 + 0.030 * openness;
        breath.moveTo(-0.075, 0.013);
        breath.curveTo(0.002, -spread, 0.088, 0.022 - spread, tongue, 0.008);
        breath.curveTo(0.106, 0.018 + spread, 0.010, 0.036 + spread, -0.075, 0.030);
        g.fill(breath);

        shape(g, new Color(0x5f261e), new Color(0xc26636), -0.132, -0.062, -0.218, -0.124,
                -0.190, -0.065, -0.267, -0.076, -0.203, -0.023, -0.263, 0.023,
                -0.202, 0.028, -0.225, 0.084, -0.137, 0.061);
        shape(g, SHADOW, EMBER, -0.171, -0.062, -0.083, -0.062, 0.050, -0.022,
                0.050, 0.026 + 0.067 * openness, -0.124, 0.086, -0.183, 0.034);
        lowerJaw(g, openness);
        shape(g, EMBER, GOLD, -0.186, 0.011, -0.191, -0.055, -0.144, -0.084,
                -0.089, -0.078, -0.050, -0.056, 0.045, -0.052, 0.075, -0.032,
                0.055, -0.009, -0.054, -0.008, -0.102, 0.019, -0.150, 0.039);
        shape(g, GOLD, null, -0.157, -0.077, -0.173, -0.108, -0.185, -0.138,
                -0.149, -0.110, -0.126, -0.074);
        shape(g, IVORY, null, -0.107, -0.077, -0.117, -0.110,
                -0.080, -0.072);
        shape(g, new Color(0x6d271f), null, -0.175, -0.047, -0.146, -0.055,
                -0.121, -0.034, -0.147, 0.005, -0.170, -0.015);
        shape(g, IVORY, null, 0.048, -0.010, 0.034, 0.018, 0.023, -0.009);
        shape(g, IVORY, null, -0.024, -0.008, -0.036, 0.017, -0.048, -0.007);
        shape(g, new Color(0xffffb1), null, -0.104, -0.053, -0.069, -0.042, -0.100, -0.031);
        g.setColor(SHADOW);
        g.fill(new Ellipse2D.Double(-0.093, -0.046, 0.005, 0.010));
        g.fill(new Ellipse2D.Double(0.038, -0.039, 0.016, 0.009));
        g.dispose();
    }

    private static void lowerJaw(Graphics2D graphics, double openness) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.translate(-0.117, 0.033);
        g.rotate(0.42 * openness);
        shape(g, new Color(0x763023), GOLD, -0.045, 0.005, 0.003, -0.001, 0.161, -0.006,
                0.177, 0.012, 0.147, 0.033, 0.030, 0.046, -0.020, 0.041);
        shape(g, IVORY, null, 0.095, -0.002, 0.108, -0.021, 0.121, -0.003);
        shape(g, IVORY, null, 0.137, -0.005, 0.149, -0.025, 0.161, -0.006);
        g.dispose();
    }

    private static void shape(Graphics2D g, Color fill, Color outline, double... points) {
        var path = new Path2D.Double();
        path.moveTo(points[0], points[1]);
        for (int i = 2; i < points.length; i += 2) path.lineTo(points[i], points[i + 1]);
        path.closePath();
        g.setColor(fill);
        g.fill(path);
        if (outline != null) {
            g.setColor(outline);
            g.setStroke(new BasicStroke(0.003f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(path);
        }
    }
}
