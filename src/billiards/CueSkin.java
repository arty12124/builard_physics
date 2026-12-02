package billiards;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

enum CueSkin {
    CLASSIC("Классика", "Орех и клён", 0x79502f, 0x4b3024, 0xe4bf85, 0xffe0a7),
    DRAGON("Дракон", "Огненная вспышка при ударе", 0x993527, 0x311c20, 0xe2a052, 0xffbf58),
    CYBORG("Киборг", "Электрические разряды при ударе", 0x485d72, 0x172634, 0xa2ced8, 0x5ff3ec);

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
        g.setPaint(new GradientPaint(0, -0.012f, body.brighter(), 0, 0.013f, dark));
        g.fill(new RoundRectangle2D.Double(-0.414, -0.012, 0.235, 0.024, 0.009, 0.009));
        g.setPaint(new GradientPaint(0, -0.008f, shaft.brighter(), 0, 0.008f, shaft.darker()));
        var wood = new Path2D.Double();
        wood.moveTo(-0.216, -0.009);
        wood.lineTo(-0.004, -0.004);
        wood.lineTo(-0.004, 0.004);
        wood.lineTo(-0.216, 0.009);
        wood.closePath();
        g.fill(wood);
        g.setColor(accent);
        g.setStroke(new BasicStroke(0.0028f));
        for (double band : new double[]{-0.403, -0.384, -0.228, -0.203}) {
            g.draw(new Line2D.Double(band, -0.011, band, 0.011));
        }
        switch (this) {
            case CLASSIC -> g.draw(new Line2D.Double(-0.369, 0, -0.246, 0));
            case DRAGON -> {
                for (int i = 0; i < 7; i++) {
                    double x = -0.371 + i * 0.019;
                    var scale = new Path2D.Double();
                    scale.moveTo(x, -0.0075);
                    scale.lineTo(x + 0.008, 0);
                    scale.lineTo(x, 0.0075);
                    g.draw(scale);
                }
            }
            case CYBORG -> {
                var trace = new Path2D.Double();
                trace.moveTo(-0.371, -0.006);
                for (int i = 0; i < 5; i++) {
                    double x = -0.366 + i * 0.027;
                    trace.lineTo(x, -0.006);
                    trace.lineTo(x + 0.009, 0.006);
                    trace.lineTo(x + 0.018, 0.006);
                }
                g.draw(trace);
            }
        }
        g.setColor(StudioTheme.TEXT);
        g.setStroke(new BasicStroke(0.0075f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Double(-0.012, 0, 0, 0));
        g.dispose();
    }
}
