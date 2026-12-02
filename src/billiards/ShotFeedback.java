package billiards;

import javax.swing.Timer;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.font.FontRenderContext;
import java.awt.geom.AffineTransform;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;

final class ShotFeedback {
    private static final long DURATION = 1_320_000_000L;
    private static final long GROUP_WINDOW = 350_000_000L;
    private static final Shape MISS_LETTERS = missLettering();
    private final Timer timer;
    private final Runnable repaint;
    private final List<Integer> balls = new ArrayList<>();
    private boolean enabled = true;
    private boolean sunkThisShot;
    private boolean miss;
    private long started;

    ShotFeedback(Runnable repaint) {
        this.repaint = repaint;
        timer = new Timer(16, event -> {
            if (System.nanoTime() - started >= DURATION) clear();
            else repaint.run();
        });
    }

    void accept(BilliardsModel.Event event, boolean showing) {
        switch (event.kind()) {
            case SHOT, RESET -> {
                sunkThisShot = false;
                clear();
            }
            case POCKET -> {
                if (event.ball() <= 0) return;
                sunkThisShot = true;
                if (enabled && showing) {
                    if (miss || System.nanoTime() - started > GROUP_WINDOW) balls.clear();
                    balls.add(event.ball());
                    show(false);
                }
            }
            case STOPPED -> {
                if (!sunkThisShot && enabled && showing) show(true);
            }
            default -> { }
        }
    }

    void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (!enabled) clear();
    }

    void clear() {
        timer.stop();
        balls.clear();
        repaint.run();
    }

    private void show(boolean miss) {
        this.miss = miss;
        started = System.nanoTime();
        timer.start();
        repaint.run();
    }

    void paint(Graphics2D graphics, int width, int height) {
        if (!timer.isRunning()) return;
        double progress = Math.clamp((System.nanoTime() - started) / (double) DURATION, 0, 1);
        if (!miss) {
            drawPocket(graphics, progress, width, height);
            return;
        }
        double entering = Math.min(1, progress / .15);
        double scale = .86 + .14 * (1 - Math.pow(1 - entering, 3)) + .045 * Math.sin(Math.PI * entering);
        double opacity = Math.min(1, entering * 2) * Math.min(1, (1 - progress) / .28);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.translate(width / 2.0, height / 2.0 - progress * 19);
        g.scale(scale, scale);
        g.setComposite(AlphaComposite.SrcOver.derive((float) opacity));

        drawMiss(g, progress);
        g.dispose();
    }

    private void drawPocket(Graphics2D graphics, double progress, int width, int height) {
        double step = Math.min(143, (width - 12.0) / Math.max(1, balls.size()));
        double radius = step * .43;
        float fade = (float) Math.min(1, (1 - progress) / .23);
        for (int i = 0; i < balls.size(); i++) {
            double rise = Math.clamp((progress - .014 * (i % 4)) / .36, 0, 1);
            double remaining = rise - 1;
            double easing = 1 + 2.30 * remaining * remaining * remaining + 1.30 * remaining * remaining;
            double bottom = height + radius + 14;
            double x = width / 2.0 + (i - (balls.size() - 1) / 2.0) * step;
            double y = bottom + (height / 2.0 - bottom) * easing - 13 * Math.max(0, (progress - .77) / .23);
            double roll = (i % 2 == 0 ? 1 : -1) * (1 - rise) * .91;
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setComposite(AlphaComposite.SrcOver.derive(fade));
            g.translate(x, y);
            g.rotate(-roll * .32);
            PocketBall.draw(g, balls.get(i), radius * (.66 + .34 * easing), roll);
            g.dispose();
        }
    }

    private static void drawMiss(Graphics2D g, double progress) {
        g.rotate(Math.toRadians(-5 + 4 * Math.max(0, 1 - progress / .18)));
        double edge = MISS_LETTERS.getBounds2D().getMaxX();
        if (progress < .36) {
            double burst = progress / .36;
            double distance = edge + 13 + 16 * burst;
            g.setColor(new Color(255, 172, 55, (int) (188 * (1 - burst))));
            g.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(new Line2D.Double(-distance, -8, -distance - 15, -17));
            g.draw(new Line2D.Double(-distance - 2, 10, -distance - 13, 13));
            g.draw(new Line2D.Double(distance, -10, distance + 14, -18));
            g.draw(new Line2D.Double(distance + 1, 8, distance + 11, 11));
        }
        g.translate(4, 7);
        outline(g, new Color(0x263866), 14);
        g.translate(-4, -7);
        outline(g, new Color(0x141922), 13);
        outline(g, new Color(0xfff4db), 8.5f);
        g.setPaint(new GradientPaint(-64, -37, new Color(0xffcf3f),
                72, 31, new Color(0xfa4627)));
        g.fill(MISS_LETTERS);
    }

    private static void outline(Graphics2D g, Color color, float thickness) {
        g.setColor(color);
        g.setStroke(new BasicStroke(thickness, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(MISS_LETTERS);
        g.fill(MISS_LETTERS);
    }

    private static Shape missLettering() {
        var font = new Font("Arial Black", Font.BOLD, 62);
        if (font.canDisplayUpTo("МИМО") != -1) font = StudioTheme.BODY.deriveFont(Font.BOLD, 62f);
        var context = new FontRenderContext(null, true, true);
        var word = new Path2D.Double();
        int[] tilt = {-6, 3, -3, 4};
        int[] offset = {3, -2, 2, -2};
        double x = 0;
        for (int i = 0; i < tilt.length; i++) {
            var glyph = font.createGlyphVector(context, "МИМО".substring(i, i + 1));
            var shape = glyph.getOutline();
            var bounds = shape.getBounds2D();
            var transform = AffineTransform.getTranslateInstance(x - bounds.getMinX() + bounds.getWidth() / 2,
                    offset[i]);
            transform.rotate(Math.toRadians(tilt[i]));
            transform.shear(-.17, 0);
            transform.translate(-bounds.getCenterX(), -bounds.getCenterY());
            word.append(transform.createTransformedShape(shape), false);
            x += glyph.getGlyphMetrics(0).getAdvance() - 2;
        }
        var bounds = word.getBounds2D();
        return AffineTransform.getTranslateInstance(-bounds.getCenterX(), -bounds.getCenterY())
                .createTransformedShape(word);
    }

}
