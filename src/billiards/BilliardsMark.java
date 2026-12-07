package billiards;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.HierarchyEvent;
import java.awt.font.FontRenderContext;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;

final class BilliardsMark extends JPanel {
    private static final int ART_WIDTH = 320;
    private static final int ART_HEIGHT = 78;
    private static final String TITLE = "БИЛЬЯРД";
    private static final Shape[] LETTERS = lettering();
    private static final double CYCLE_SECONDS = 4.6;
    private static final double LETTER_INTERVAL = .31;
    private static final double LETTER_DURATION = .92;
    private static final double LETTER_LIFT = 4.5;
    private final String subtitle;
    private final int markWidth;
    private final int subtitleSize;
    private final Timer animation = new Timer(16, event -> repaint());
    private long animationStart;

    BilliardsMark(String subtitle, boolean compact) {
        this.subtitle = subtitle;
        markWidth = compact ? 197 : 308;
        subtitleSize = compact ? 13 : 15;
        setOpaque(false);
        setPreferredSize(new Dimension(markWidth, compact ? 72 : 100));
        getAccessibleContext().setAccessibleName("Бильярд. " + subtitle);
        addHierarchyListener(event -> {
            if ((event.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) == 0) return;
            if (isShowing() && !Boolean.getBoolean("billiards.reduceMotion")) {
                animationStart = System.nanoTime();
                animation.start();
            } else {
                animation.stop();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        var g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        double scale = Math.min(markWidth, getWidth()) / (double) ART_WIDTH;
        var art = (Graphics2D) g.create();
        art.translate(0, 2);
        art.scale(scale, scale);
        double seconds = animationStart == 0 ? 0 : (System.nanoTime() - animationStart) / 1_000_000_000.0;
        double cycle = seconds % CYCLE_SECONDS;
        drawEightBall(art, cycle);
        drawLettering(art, cycle);
        art.dispose();

        g.setFont(StudioTheme.BODY.deriveFont((float) subtitleSize));
        g.setColor(StudioTheme.MUTED);
        g.drawString(subtitle, (float) (86 * scale), (float) (2 + ART_HEIGHT * scale + subtitleSize));
        g.dispose();
    }

    private static void drawEightBall(Graphics2D g, double cycle) {
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(0x99764c));
        g.drawLine(2, 52, 25, 45);
        g.setColor(new Color(0x54685c));
        g.drawLine(9, 60, 29, 54);

        double phase = 2 * Math.PI * cycle / CYCLE_SECONDS;
        double sway = Math.sin(phase);
        var movingBall = (Graphics2D) g.create();
        movingBall.translate(1.7 * sway, -2.6 * sway);
        drawBallBody(movingBall, sway);
        movingBall.dispose();
    }

    private static void drawBallBody(Graphics2D g, double sway) {
        g.setColor(new Color(0x0b110e));
        g.fill(new Ellipse2D.Double(12, 14, 63, 63));
        var ball = new Ellipse2D.Double(12, 10, 63, 63);
        g.setPaint(new RadialGradientPaint(32, 24, 48,
                new float[]{0f, .40f, .76f, 1f},
                new Color[]{new Color(0x52635e), new Color(0x263431), new Color(0x141c1b), new Color(0x090e0d)}));
        g.fill(ball);
        g.setStroke(new BasicStroke(1.5f));
        g.setColor(new Color(0x9d8159));
        g.draw(ball);
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(0xebc585));
        g.draw(new Arc2D.Double(15, 13, 57, 57, 120, 52, Arc2D.OPEN));
        g.setColor(new Color(0x64887d));
        g.draw(new Arc2D.Double(16, 14, 55, 55, 280, 40, Arc2D.OPEN));

        var badge = (Graphics2D) g.create();
        badge.rotate(-.19 + .17 * sway, 44, 41);
        badge.setPaint(new GradientPaint(0, 27, new Color(0xfff0c3), 0, 56, new Color(0xd3b67b)));
        badge.fill(new Ellipse2D.Double(29, 25, 30, 32));
        badge.setColor(new Color(0x202a25));
        badge.setFont(StudioTheme.BODY.deriveFont(Font.BOLD, 26f));
        badge.drawString("8", 44 - badge.getFontMetrics().stringWidth("8") / 2f, 50);
        badge.dispose();
    }

    private static void drawLettering(Graphics2D g, double cycle) {
        var fill = new GradientPaint(0, 18, new Color(0xfff1cf), 0, 57, new Color(0xe2af69));
        for (int i = 0; i < LETTERS.length; i++) {
            double progress = Math.clamp((cycle - i * LETTER_INTERVAL) / LETTER_DURATION, 0, 1);
            double lift = LETTER_LIFT * (.5 - .5 * Math.cos(2 * Math.PI * progress));
            g.translate(1, 3 - lift);
            g.setColor(new Color(0x795638));
            g.fill(LETTERS[i]);
            g.translate(-1, -3);
            g.setPaint(fill);
            g.fill(LETTERS[i]);
            g.translate(0, lift);
        }

        var underline = new Path2D.Double();
        underline.moveTo(86, 68);
        underline.lineTo(301, 68);
        underline.lineTo(287, 71);
        underline.lineTo(86, 71);
        underline.closePath();
        g.setPaint(new GradientPaint(86, 0, new Color(0x87ac91), 302, 0, new Color(0x99764c)));
        g.fill(underline);
    }

    private static Shape[] lettering() {
        var font = new Font("Impact", Font.PLAIN, 58);
        if (font.canDisplayUpTo(TITLE) != -1) font = StudioTheme.BODY.deriveFont(Font.BOLD, 58f);
        var context = new FontRenderContext(null, true, true);
        var glyphs = font.createGlyphVector(context, TITLE);
        var shear = AffineTransform.getShearInstance(-.12, 0);
        var slanted = shear.createTransformedShape(glyphs.getOutline());
        var bounds = slanted.getBounds2D();
        var fit = AffineTransform.getTranslateInstance(86, 16);
        fit.scale(225 / bounds.getWidth(), 43 / bounds.getHeight());
        fit.translate(-bounds.getX(), -bounds.getY());
        fit.concatenate(shear);
        var letters = new Shape[glyphs.getNumGlyphs()];
        for (int i = 0; i < letters.length; i++) {
            letters[i] = fit.createTransformedShape(glyphs.getGlyphOutline(i));
        }
        return letters;
    }
}
