package billiards;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;

final class CyborgCannon {
    static final double DURATION = 0.61;
    private static final Color ARMOR = new Color(0x375564);
    private static final Color EDGE = new Color(0x89b4c2);
    private static final Color DARK = new Color(0x10232f);
    private static final Color STEEL = new Color(0x5b7f8b);
    private static final Color CYAN = new Color(0x72f6ee);
    private static final Color LIGHT = new Color(0xe4fffc);

    private CyborgCannon() {}

    static void paint(Graphics2D graphics, double age, double intensity) {
        double arrival = Math.clamp(age / 0.074, 0, 1);
        double fade = Math.clamp((DURATION - age) / 0.26, 0, 1);
        double firing = Math.clamp((age - 0.075) / 0.24, 0, 1);
        double recoil = 0.033 * Math.sin(Math.PI * firing) * (1 - firing) * intensity;
        Graphics2D g = (Graphics2D) graphics.create();
        g.setComposite(AlphaComposite.SrcOver.derive((float) (arrival * fade)));
        g.translate(-0.285 - (1 - arrival) * 0.045, 0);
        g.setPaint(new RadialGradientPaint(-0.08f, -0.023f, 0.24f, new float[]{0, 0.48f, 1},
                new Color[]{new Color(48, 169, 177, 120), new Color(25, 99, 143, 80), new Color(18, 58, 90, 0)}));
        g.fill(new Ellipse2D.Double(-0.32, -0.263, 0.48, 0.48));
        drawRobot(g);
        g.translate(-recoil, 0);
        drawEmitter(g, firing);
        g.dispose();
    }

    private static void drawRobot(Graphics2D g) {
        armor(g, DARK, -0.225, 0.084, -0.216, -0.026, -0.150, -0.066, -0.093, -0.034,
                -0.081, 0.066, -0.123, 0.098);
        armor(g, ARMOR, -0.200, -0.030, -0.150, -0.049, -0.112, -0.020, -0.124, 0.045,
                -0.180, 0.064, -0.211, 0.024);
        armor(g, STEEL, -0.205, -0.109, -0.164, -0.148, -0.098, -0.128, -0.064, -0.095,
                -0.070, -0.045, -0.119, -0.023, -0.178, -0.048);
        armor(g, DARK, -0.173, -0.098, -0.108, -0.104, -0.072, -0.086, -0.084, -0.065, -0.164, -0.074);
        g.setColor(CYAN);
        g.setStroke(new BasicStroke(0.005f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Double(-0.154, -0.089, -0.092, -0.084));
        g.setStroke(new BasicStroke(0.0025f));
        g.draw(new Line2D.Double(-0.182, -0.115, -0.209, -0.165));
        g.fill(new Ellipse2D.Double(-0.214, -0.172, 0.009, 0.009));
        for (int i = 0; i < 3; i++) {
            double x = -0.196 + i * 0.017;
            g.draw(new Line2D.Double(x, 0.048, x + 0.008, 0.039));
        }
    }

    private static void drawEmitter(Graphics2D g, double firing) {
        armor(g, DARK, -0.145, -0.022, -0.099, -0.049, 0.029, -0.050, 0.069, -0.033,
                0.166, -0.033, 0.182, -0.016, 0.182, 0.016, 0.160, 0.030, 0.052, 0.030,
                0.014, 0.048, -0.096, 0.049, -0.145, 0.023);
        armor(g, ARMOR, -0.112, -0.032, -0.063, -0.041, 0.021, -0.037, 0.047, -0.020,
                0.040, 0.022, -0.019, 0.035, -0.089, 0.029, -0.120, 0.014);
        armor(g, STEEL, 0.055, -0.024, 0.139, -0.024, 0.139, 0.022, 0.052, 0.022);
        armor(g, DARK, 0.139, -0.032, 0.173, -0.028, 0.186, -0.015, 0.186, 0.015,
                0.173, 0.027, 0.139, 0.032);
        g.setColor(CYAN);
        g.setStroke(new BasicStroke(0.004f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Double(0.049, -0.014, 0.159, -0.014));
        g.draw(new Line2D.Double(0.063, 0.012, 0.155, 0.012));
        for (int i = 0; i < 4; i++) {
            double x = -0.067 + i * 0.020;
            g.draw(new Line2D.Double(x, -0.015, x + 0.008, -0.004));
        }
        g.setColor(LIGHT);
        g.fill(new Ellipse2D.Double(0.177, -0.013, 0.013, 0.026));
        double pulse = Math.sin(Math.PI * firing);
        if (pulse > 0.01) {
            double beamEnd = 0.22 + 0.22 * firing;
            g.setPaint(new GradientPaint(0.18f, 0, LIGHT, (float) beamEnd, 0, new Color(73, 255, 226, 0)));
            g.setStroke(new BasicStroke((float) (0.006 + pulse * 0.025), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(new Line2D.Double(0.179, 0, beamEnd, 0));
            g.setColor(new Color(109, 247, 247, (int) (pulse * 180)));
            g.setStroke(new BasicStroke(0.0035f));
            g.draw(new Ellipse2D.Double(0.178, -0.03 - 0.025 * firing, 0.018 + 0.026 * firing, 0.06 + 0.05 * firing));
        }
    }

    private static void armor(Graphics2D g, Color fill, double... points) {
        var outline = new Path2D.Double();
        outline.moveTo(points[0], points[1]);
        for (int i = 2; i < points.length; i += 2) outline.lineTo(points[i], points[i + 1]);
        outline.closePath();
        g.setColor(fill);
        g.fill(outline);
        g.setColor(EDGE);
        g.setStroke(new BasicStroke(0.003f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(outline);
    }
}
