package billiards;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.event.HierarchyEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.Random;

final class WelcomeScene extends JPanel {
    private static final Color GROUND = new Color(0x0b1421);
    private static final double BREAK_AT = 1.22;
    private static final double END_AT = 4.65;
    private static final double ENTRANCE_SECONDS = .24;
    private static final double TABLE_CENTER = .842;
    private static final double TABLE_DEPTH = .53;
    private static final BufferedImage GRAIN = grain();
    private final BilliardsModel demo = new BilliardsModel();
    private BilliardsModel.State state = demo.snapshot();
    private final Timer timer = new Timer(16, event -> animate());
    private BufferedImage backdrop;
    private long started;
    private double elapsed;
    private boolean struck;
    private boolean played;
    private int steps;

    WelcomeScene() {
        super(new BorderLayout());
        setBackground(GROUND);
        addHierarchyListener(event -> {
            if ((event.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) == 0) return;
            if (isShowing()) {
                if (!played && !Boolean.getBoolean("billiards.reduceMotion")) play();
            } else {
                timer.stop();
            }
        });
    }

    private void play() {
        played = true;
        started = System.nanoTime();
        timer.start();
    }

    private void animate() {
        elapsed = Math.min(END_AT, (System.nanoTime() - started) / 1e9);
        if (elapsed >= BREAK_AT && !struck) {
            struck = demo.shoot(0, 3.65);
            state = demo.snapshot();
        }
        if (state.moving()) {
            int target = (int) ((elapsed - BREAK_AT) / BilliardsModel.STEP);
            while (steps < target) {
                demo.step();
                steps++;
            }
            state = demo.snapshot();
        }
        if (elapsed >= END_AT) timer.stop();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        int width = getWidth();
        int height = getHeight();
        if (width < 2 || height < 2) return;
        var g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        double scale = Math.max(1, Math.min(width * .36, height * .64));
        if (backdrop == null || backdrop.getWidth() != width || backdrop.getHeight() != height) {
            backdrop = makeBackdrop(width, height, scale);
        }
        g.drawImage(backdrop, 0, 0, null);
        var table = (Graphics2D) g.create();
        positionTable(table, width, height, scale);
        if (!struck) drawCue(table);
        for (var ball : state.balls()) {
            if (!ball.pocketed()) TablePanel.drawBall(table, ball, scale * TABLE_DEPTH);
        }
        table.dispose();
        g.setPaint(new GradientPaint(0, height * .55f, new Color(8, 21, 34, 178),
                0, height * .82f, new Color(8, 21, 34, 30)));
        g.fillRect(0, (int) (height * .55), width, height);
        g.setPaint(new GradientPaint(0, height * .86f, new Color(5, 14, 24, 0),
                0, height, new Color(5, 14, 24, 223)));
        g.fillRect(0, (int) (height * .86), width, height);
        if (timer.isRunning() && elapsed < ENTRANCE_SECONDS) {
            double remaining = 1 - elapsed / ENTRANCE_SECONDS;
            g.setComposite(AlphaComposite.SrcOver.derive((float) (.18 * remaining * remaining * remaining)));
            g.setColor(GROUND);
            g.fillRect(0, 0, width, height);
        }
        g.dispose();
    }

    private static BufferedImage makeBackdrop(int width, int height, double scale) {
        var image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        var g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        drawRoom(g, width, height);
        for (int y = 0; y < height; y += GRAIN.getHeight()) {
            for (int x = 0; x < width; x += GRAIN.getWidth()) g.drawImage(GRAIN, x, y, null);
        }
        float shadowX = (float) (width * .5);
        float shadowY = (float) (height * TABLE_CENTER + scale * .22);
        float radius = (float) (scale * 1.48);
        var shadow = (Graphics2D) g.create();
        shadow.translate(0, shadowY * .48);
        shadow.scale(1, .52);
        shadow.setPaint(new RadialGradientPaint(shadowX, shadowY, radius, new float[]{0, .55f, 1},
                new Color[]{new Color(0, 0, 0, 154), new Color(0, 0, 0, 94), new Color(0, 0, 0, 0)}));
        shadow.fill(new Ellipse2D.Float(shadowX - radius, shadowY - radius, radius * 2, radius * 2));
        shadow.dispose();
        positionTable(g, width, height, scale);
        TableSkin.CLASSIC.paint(g);
        g.dispose();
        return image;
    }

    private static void drawRoom(Graphics2D g, int width, int height) {
        g.setPaint(new RadialGradientPaint(new Point2D.Double(width * .5, height * .61), Math.max(width, height) * .64f,
                new float[]{0, .49f, 1}, new Color[]{new Color(0x24465f), new Color(0x172b42), GROUND}));
        g.fillRect(0, 0, width, height);

        double horizon = height * .66;
        g.setColor(new Color(100, 147, 177, 24));
        for (int panel = -1; panel <= 5; panel++) {
            double x = width * (.05 + panel * .225);
            g.fill(new Rectangle2D.Double(x, height * .16, 5, height * .5));
            g.draw(new Line2D.Double(x + 14, height * .19, x + width * .20, height * .19));
            g.draw(new Line2D.Double(x + 14, horizon - 14, x + width * .20, horizon - 14));
        }
        g.setPaint(new GradientPaint(0, (float) horizon, new Color(0x172a3d), 0, height, GROUND));
        g.fillRect(0, (int) horizon, width, height);
        g.setColor(new Color(105, 163, 180, 34));
        for (int board = -4; board <= 4; board++) {
            g.draw(new Line2D.Double(width * (.5 + board * .081), horizon,
                    width * (.5 + board * .24), height));
        }
        g.draw(new Line2D.Double(0, horizon, width, horizon));

        drawLamp(g, width * .13, height * .215, width * .135, height * .32);
        drawLamp(g, width * .87, height * .215, width * .135, height * .32);
    }

    private static void drawLamp(Graphics2D g, double x, double y, double radius, double reach) {
        var light = (Graphics2D) g.create();
        light.translate(x, y);
        light.scale(1, reach / radius);
        light.setPaint(new RadialGradientPaint(0, 0, (float) radius, new float[]{0, .28f, 1},
                new Color[]{new Color(125, 188, 219, 100), new Color(91, 157, 189, 53), new Color(91, 157, 189, 0)}));
        light.fill(new Ellipse2D.Double(-radius, -radius, radius * 2, radius * 2));
        light.dispose();

        g.setColor(new Color(0x142232));
        g.setStroke(new BasicStroke(2));
        g.draw(new Line2D.Double(x, y - 47, x, y - 9));
        var shade = new Path2D.Double();
        shade.moveTo(x - 20, y - 2);
        shade.lineTo(x - 11, y - 11);
        shade.lineTo(x + 11, y - 11);
        shade.lineTo(x + 20, y - 2);
        shade.closePath();
        g.fill(shade);
        g.setColor(new Color(0x97bccc));
        g.draw(new Line2D.Double(x - 17, y, x + 17, y));
    }

    private static void positionTable(Graphics2D g, int width, int height, double scale) {
        g.translate(width * .5, height * TABLE_CENTER);
        g.rotate(-.034);
        g.shear(.15, 0);
        g.scale(scale, scale * TABLE_DEPTH);
        g.translate(-BilliardsModel.WIDTH / 2, -BilliardsModel.HEIGHT / 2);
    }

    private void drawCue(Graphics2D g) {
        var aim = (Graphics2D) g.create();
        aim.clip(TableSkin.FELT);
        var cue = state.cue();
        aim.setColor(new Color(245, 220, 165, 125));
        aim.setStroke(new BasicStroke(.0035f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1,
                new float[]{.018f, .015f}, 0));
        aim.draw(new Line2D.Double(cue.x() + .04, cue.y(), BilliardsModel.WIDTH * .68 - .06, cue.y()));
        double pull = Math.sin(Math.PI * Math.clamp(elapsed / BREAK_AT, 0, 1));
        aim.translate(cue.x() - .031 - .105 * pull, cue.y());
        CueSkin.CLASSIC.paint(aim);
        aim.dispose();
    }

    private static BufferedImage grain() {
        var tile = new BufferedImage(192, 192, BufferedImage.TYPE_INT_ARGB);
        var random = new Random(21);
        for (int y = 0; y < tile.getHeight(); y++) {
            for (int x = 0; x < tile.getWidth(); x++) {
                int shade = random.nextBoolean() ? 255 : 0;
                tile.setRGB(x, y, (random.nextInt(10) << 24) | (shade * 0x010101));
            }
        }
        return tile;
    }
}
