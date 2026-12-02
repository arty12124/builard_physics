package billiards;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

enum CueSkin {
    CLASSIC("Классика", "Орех, клён и инкрустация", 0x79502f, 0x4b3024, 0xe4bf85, 0xffe0a7),
    DRAGON("Дракон", "Золотая чешуя и огненное дыхание", 0x993527, 0x311c20, 0xe2a052, 0xffbf58),
    CYBORG("Киборг", "Плазменная пушка и разряды", 0x485d72, 0x172634, 0xa2ced8, 0x5ff3ec);

    private final String title;
    final String detail;
    final Color accent;
    private final Color body;
    private final Color dark;
    private final Color shaft;

    CueSkin(String title, String detail, int body, int dark, int shaft, int accent) {
        this.title = title;
        this.detail = detail;
        this.body = new Color(body);
        this.dark = new Color(dark);
        this.shaft = new Color(shaft);
        this.accent = new Color(accent);
    }

    @Override
    public String toString() { return title; }

    // The tip is at (0, 0) and the shaft extends towards negative X in table coordinates.
    void paint(Graphics2D graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setPaint(new GradientPaint(0, -0.018f, body.brighter(), 0, 0.018f, dark));
        var handle = new RoundRectangle2D.Double(-0.420, -0.016, 0.243, 0.032, 0.012, 0.012);
        g.fill(handle);
        g.setColor(dark);
        g.fill(new RoundRectangle2D.Double(-0.422, -0.013, 0.019, 0.026, 0.007, 0.007));
        g.setPaint(new GradientPaint(0, -0.008f, shaft.brighter(), 0, 0.008f, shaft.darker()));
        var wood = new Path2D.Double();
        wood.moveTo(-0.216, -0.009);
        wood.lineTo(-0.004, -0.004);
        wood.lineTo(-0.004, 0.004);
        wood.lineTo(-0.216, 0.009);
        wood.closePath();
        g.fill(wood);
        g.setColor(new Color(255, 244, 214, 100));
        g.setStroke(new BasicStroke(0.0015f));
        g.draw(new Line2D.Double(-0.216, -0.005, -0.006, -0.001));
        g.setColor(accent);
        g.setStroke(new BasicStroke(0.0024f));
        for (double band : new double[]{-0.405, -0.395, -0.232, -0.221}) {
            g.draw(new Line2D.Double(band, -0.014, band, 0.014));
        }
        switch (this) {
            case CLASSIC -> {
                g.draw(new Line2D.Double(-0.384, -0.009, -0.245, -0.009));
                g.draw(new Line2D.Double(-0.384, 0.009, -0.245, 0.009));
                for (int i = 0; i < 3; i++) jewel(g, -0.366 + i * 0.046, 0, 0.015, 0.007);
            }
            case DRAGON -> {
                for (int i = 0; i < 8; i++) {
                    double x = -0.388 + i * 0.017;
                    var scale = new Path2D.Double();
                    scale.moveTo(x, -0.011);
                    scale.quadTo(x + 0.013, -0.009, x + 0.013, 0);
                    scale.quadTo(x + 0.013, 0.009, x, 0.011);
                    g.draw(scale);
                    g.fill(new Ellipse2D.Double(x + 0.003, -0.0015, 0.003, 0.003));
                }
                g.setColor(new Color(0xb83024));
                jewel(g, -0.173, 0, 0.026, 0.008);
                g.setColor(accent);
                jewel(g, -0.173, 0, 0.012, 0.004);
            }
            case CYBORG -> {
                var trace = new Path2D.Double();
                trace.moveTo(-0.378, -0.008);
                for (int i = 0; i < 5; i++) {
                    double x = -0.377 + i * 0.027;
                    trace.lineTo(x, -0.008);
                    trace.lineTo(x + 0.009, 0.008);
                    trace.lineTo(x + 0.019, 0.008);
                    g.fill(new Ellipse2D.Double(x + 0.009, -0.011, 0.0035, 0.0035));
                }
                g.draw(trace);
                g.draw(new Line2D.Double(-0.204, 0.003, -0.10, 0.003));
            }
        }
        g.setColor(StudioTheme.TEXT);
        g.setStroke(new BasicStroke(0.0075f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Double(-0.012, 0, 0, 0));
        g.dispose();
    }

    private static void jewel(Graphics2D g, double x, double y, double length, double height) {
        var diamond = new Path2D.Double();
        diamond.moveTo(x - length / 2, y);
        diamond.lineTo(x, y - height);
        diamond.lineTo(x + length / 2, y);
        diamond.lineTo(x, y + height);
        diamond.closePath();
        g.fill(diamond);
    }
}
