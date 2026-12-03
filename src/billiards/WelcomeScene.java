package billiards;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.FlowLayout;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.event.HierarchyEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.Random;

final class WelcomeScene extends JPanel {
    private static final Color GROUND = new Color(0x101915);
    private static final Color LIGHT = new Color(0x3e5545);
    private static final Color MIDTONE = new Color(0x25372c);
    private static final double BREAK_AT = 1.22;
    private static final double END_AT = 4.65;
    private static final double ENTRANCE_SECONDS = .24;
    private static final BufferedImage GRAIN = grain();
    private final BilliardsModel demo = new BilliardsModel();
    private BilliardsModel.State state = demo.snapshot();
    private final Timer timer = new Timer(16, event -> animate());
    private final JButton playback = StudioTheme.button("Повторить разбой", false);
    private BufferedImage backdrop;
    private long started;
    private double elapsed;
    private boolean struck;
    private boolean played;
    private int steps;

    WelcomeScene() {
        super(new BorderLayout());
        setBackground(GROUND);
        var controls = new JPanel(new FlowLayout(FlowLayout.TRAILING, 0, 0));
        controls.setOpaque(false);
        controls.setBorder(BorderFactory.createEmptyBorder(0, 26, 26, 26));
        playback.addActionListener(event -> {
            if (timer.isRunning()) stop();
            else play();
        });
        controls.add(playback);
        add(controls, BorderLayout.SOUTH);
        addHierarchyListener(event -> {
            if ((event.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) == 0) return;
            if (isShowing()) {
                if (!played && !Boolean.getBoolean("billiards.reduceMotion")) play();
            } else {
                stop();
            }
        });
    }

    private void play() {
        demo.reset();
        state = demo.snapshot();
        elapsed = 0;
        struck = false;
        steps = 0;
        played = true;
        started = System.nanoTime();
        timer.start();
        playback.setText("Остановить разбой");
        repaint();
    }

    private void stop() {
        timer.stop();
        playback.setText("Повторить разбой");
        repaint();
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
        if (elapsed >= END_AT) stop();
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
        double scale = Math.max(1, Math.min((width - 65.0) / 2.85, (height - 135.0) / 1.91));
        if (backdrop == null || backdrop.getWidth() != width || backdrop.getHeight() != height) {
            backdrop = makeBackdrop(width, height, scale);
        }
        g.drawImage(backdrop, 0, 0, null);
        var table = (Graphics2D) g.create();
        positionTable(table, width, height, scale);
        if (!struck) drawCue(table);
        for (var ball : state.balls()) {
            if (!ball.pocketed()) TablePanel.drawBall(table, ball, scale);
        }
        table.dispose();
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
        g.setPaint(new RadialGradientPaint(new Point2D.Double(width * .48, height * .42), Math.max(width, height) * .63f,
                new float[]{0, .47f, 1}, new Color[]{LIGHT, MIDTONE, GROUND}));
        g.fillRect(0, 0, width, height);
        var grain = (Graphics2D) g.create();
        for (int y = 0; y < height; y += GRAIN.getHeight()) {
            for (int x = 0; x < width; x += GRAIN.getWidth()) grain.drawImage(GRAIN, x, y, null);
        }
        grain.dispose();
        float shadowX = (float) (width * .5);
        float shadowY = (float) (height * .52 + scale * .17);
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

    private static void positionTable(Graphics2D g, int width, int height, double scale) {
        g.translate(width * .5, height * .48);
        g.rotate(-.14);
        g.shear(.105, 0);
        g.scale(scale, scale * .94);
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
