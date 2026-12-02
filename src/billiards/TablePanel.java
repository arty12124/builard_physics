package billiards;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.util.function.BiConsumer;

final class TablePanel extends JPanel {
    private static final Color[] BALL_COLORS = {
            new Color(0xf7f4e7), new Color(0xf0bf38), new Color(0x477bd3), new Color(0xd75043),
            new Color(0x9e6fbb), new Color(0xee8a40), new Color(0x55a888), new Color(0x954842),
            new Color(0x20292a)
    };
    private static final double TURN_RADIUS = 0.42;
    private static final double FULL_POWER_DRAG = 0.50;

    private record CueDrag(int x, int y, double angle, double speed, double scale) {}

    private BilliardsModel.State state;
    private double angle;
    private double speed;
    private CueDrag drag;
    private final BiConsumer<Double, Double> aim;

    TablePanel(BilliardsModel.State state, BiConsumer<Double, Double> aim) {
        this.state = state;
        this.aim = aim;
        setBackground(new Color(0x14211b));
        setBorder(javax.swing.BorderFactory.createLineBorder(StudioTheme.BORDER));
        setPreferredSize(new Dimension(801, 428));
        setMinimumSize(new Dimension(360, 200));
        setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
        getAccessibleContext().setAccessibleDescription(
                "Перетаскивание поперёк кия меняет угол. Движение вдоль кия назад усиливает удар, вперёд ослабляет.");
        var pointer = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                if (event.getButton() == MouseEvent.BUTTON1) beginDrag(event);
            }

            @Override
            public void mouseDragged(MouseEvent event) {
                if ((event.getModifiersEx() & MouseEvent.BUTTON1_DOWN_MASK) != 0) dragCue(event);
            }

            @Override
            public void mouseReleased(MouseEvent event) {
                if (event.getButton() == MouseEvent.BUTTON1) endDrag();
            }
        };
        addMouseListener(pointer);
        addMouseMotionListener(pointer);
    }

    void show(BilliardsModel.State next, double radians, double speed) {
        state = next;
        angle = radians;
        this.speed = speed;
        if (!canAim()) endDrag();
        repaint();
    }

    private double scale() {
        return Math.max(1, Math.min((getWidth() - 32) / 2.78, (getHeight() - 24) / 1.51));
    }

    private void beginDrag(MouseEvent event) {
        if (!canAim()) return;
        double scale = scale();
        if (Math.abs(event.getX() - getWidth() / 2.0) > BilliardsModel.WIDTH * scale / 2
                || Math.abs(event.getY() - getHeight() / 2.0) > BilliardsModel.HEIGHT * scale / 2) return;
        drag = new CueDrag(event.getX(), event.getY(), angle, speed, scale);
        setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
        repaint();
    }

    private void dragCue(MouseEvent event) {
        if (drag == null) return;
        double dx = (event.getX() - drag.x()) / drag.scale();
        double dy = (event.getY() - drag.y()) / drag.scale();
        double cos = Math.cos(drag.angle());
        double sin = Math.sin(drag.angle());
        double along = dx * cos + dy * sin;
        double across = -dx * sin + dy * cos;
        double direction = Math.IEEEremainder(drag.angle() - across / TURN_RADIUS, 2 * Math.PI);
        double nextSpeed = Math.clamp(drag.speed() - along * BilliardsModel.MAX_SPEED / FULL_POWER_DRAG,
                0.1, BilliardsModel.MAX_SPEED);
        aim.accept(direction, nextSpeed);
    }

    private void endDrag() {
        if (drag == null) return;
        drag = null;
        setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
        repaint();
    }

    private boolean canAim() {
        return !state.moving() && !state.cue().pocketed() && state.scored() < 15;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        double scale = scale();
        double width = BilliardsModel.WIDTH;
        double height = BilliardsModel.HEIGHT;
        g.translate((getWidth() - width * scale) / 2, (getHeight() - height * scale) / 2);
        g.scale(scale, scale);
        g.setColor(new Color(0x0d1510));
        g.fill(new RoundRectangle2D.Double(-0.126, -0.104, width + 0.252, height + 0.255, 0.21, 0.21));
        g.setPaint(new GradientPaint(0, -0.11f, new Color(0x956849), (float) width, (float) height, new Color(0x4c3426)));
        var wood = new RoundRectangle2D.Double(-0.115, -0.115, width + 0.23, height + 0.23, 0.19, 0.19);
        g.fill(wood);
        g.setStroke(new BasicStroke(0.004f));
        g.setColor(new Color(0xb78f61));
        g.draw(new RoundRectangle2D.Double(-0.107, -0.107, width + 0.214, height + 0.214, 0.18, 0.18));
        g.setColor(new Color(0x174431));
        g.fill(new RoundRectangle2D.Double(-0.050, -0.050, width + 0.10, height + 0.10, 0.09, 0.09));
        var felt = new RoundRectangle2D.Double(0, 0, width, height, 0.035, 0.035);
        g.setPaint(new RadialGradientPaint((float) (width * .44), (float) (height * .38), 1.65f,
                new float[]{0f, .68f, 1f}, new Color[]{new Color(0x307354), new Color(0x246249), new Color(0x1d513d)}));
        g.fill(felt);
        g.setColor(new Color(0x164431));
        g.draw(felt);
        g.setColor(new Color(255, 237, 191, 55));
        g.fill(circle(width / 4, height / 2, 0.005));
        g.fill(circle(width * .68, height / 2, 0.005));
        drawMarkers(g, width, height);

        for (var pocket : BilliardsModel.POCKETS) {
            g.setColor(new Color(0x24352a));
            g.fill(circle(pocket.x(), pocket.y(), BilliardsModel.POCKET_RADIUS + 0.011));
            g.setPaint(new GradientPaint((float) pocket.x(), (float) (pocket.y() - 0.04), new Color(0x080e0b),
                    (float) pocket.x(), (float) (pocket.y() + 0.07), new Color(0x1b2b21)));
            g.fill(circle(pocket.x(), pocket.y(), BilliardsModel.POCKET_RADIUS));
        }
        if (canAim()) drawAim(g, state.cue());
        for (var ball : state.balls()) {
            if (!ball.pocketed()) drawBall(g, ball, scale);
        }
        g.dispose();
    }

    private static void drawMarkers(Graphics2D g, double width, double height) {
        g.setColor(new Color(0xc3a478));
        for (int i = 1; i < 8; i++) {
            if (i != 4) {
                g.fill(circle(width * i / 8, -0.082, 0.008));
                g.fill(circle(width * i / 8, height + 0.082, 0.008));
            }
        }
        for (int i = 1; i < 4; i++) {
            g.fill(circle(-0.082, height * i / 4, 0.008));
            g.fill(circle(width + 0.082, height * i / 4, 0.008));
        }
    }

    private void drawAim(Graphics2D g, BilliardsModel.BallView cue) {
        Graphics2D aimGraphics = (Graphics2D) g.create();
        aimGraphics.clip(new RoundRectangle2D.Double(0, 0, BilliardsModel.WIDTH, BilliardsModel.HEIGHT, 0, 0));
        aimGraphics.translate(cue.x(), cue.y());
        aimGraphics.rotate(angle);
        double power = speed / BilliardsModel.MAX_SPEED;
        double start = BilliardsModel.RADIUS + 0.017;
        double reach = Math.min(1.30, distanceToCushion(cue) - 0.018) - start;
        if (reach > 0) drawGuide(aimGraphics, start, start + reach * (0.16 + 0.84 * power));

        double tip = -BilliardsModel.RADIUS - 0.018 - 0.075 * power;
        aimGraphics.setColor(new Color(0xa67247));
        aimGraphics.setStroke(new BasicStroke(0.016f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        aimGraphics.draw(new Line2D.Double(tip - 0.40, 0, tip - 0.21, 0));
        aimGraphics.setColor(new Color(0xdfba88));
        aimGraphics.setStroke(new BasicStroke(0.010f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        aimGraphics.draw(new Line2D.Double(tip - 0.21, 0, tip, 0));
        aimGraphics.setColor(new Color(0xffedc4));
        aimGraphics.draw(new Line2D.Double(tip - 0.013, 0, tip, 0));
        aimGraphics.dispose();
    }

    private double distanceToCushion(BilliardsModel.BallView cue) {
        double dx = Math.cos(angle);
        double dy = Math.sin(angle);
        double edgeX = dx >= 0 ? BilliardsModel.WIDTH : 0;
        double edgeY = dy >= 0 ? BilliardsModel.HEIGHT : 0;
        return Math.min(Math.abs((edgeX - cue.x()) / dx), Math.abs((edgeY - cue.y()) / dy));
    }

    private void drawGuide(Graphics2D g, double start, double end) {
        var line = new Line2D.Double(start, 0, end, 0);
        g.setColor(new Color(255, 207, 123, 32));
        g.setStroke(new BasicStroke(0.023f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(line);
        g.setPaint(new GradientPaint((float) start, 0, new Color(0xfff0cc),
                (float) end, 0, StudioTheme.GOLD));
        g.setStroke(new BasicStroke(0.0065f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                1, new float[]{0.028f, 0.017f}, 0));
        g.draw(line);
        g.setStroke(new BasicStroke(0.0045f));
        g.draw(circle(end, 0, 0.011));
        g.fill(circle(end, 0, drag == null ? 0.0035 : 0.0065));
    }

    private static void drawBall(Graphics2D g, BilliardsModel.BallView ball, double scale) {
        double r = BilliardsModel.RADIUS;
        double x = ball.x();
        double y = ball.y();
        int number = ball.number();
        Color color = BALL_COLORS[number <= 8 ? number : number - 8];
        g.setColor(new Color(0, 0, 0, 75));
        g.fill(circle(x + 0.006, y + 0.009, r));
        var sphere = circle(x, y, r);
        g.setPaint(new GradientPaint((float) (x - r), (float) (y - r), color.brighter(),
                (float) (x + r), (float) (y + r), color.darker()));
        g.fill(sphere);
        if (number > 8) {
            Graphics2D stripe = (Graphics2D) g.create();
            stripe.clip(sphere);
            stripe.setColor(new Color(0xfff0d7));
            stripe.fill(new Rectangle2D.Double(x - r, y - r, 2 * r, r * 0.48));
            stripe.setColor(new Color(0xe4d5ba));
            stripe.fill(new Rectangle2D.Double(x - r, y + r * 0.52, 2 * r, r * 0.48));
            stripe.dispose();
        }
        g.setColor(new Color(255, 255, 240, 115));
        g.fill(circle(x - r * .34, y - r * .42, r * .17));
        if (number == 0 || scale * r < 6) return;
        g.setColor(new Color(0xfff9e8));
        g.fill(circle(x, y, r * 0.55));
        g.setColor(new Color(0x181b19));
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 1).deriveFont((float) (r * 0.83)));
        String label = Integer.toString(number);
        var metrics = g.getFontMetrics();
        var bounds = metrics.getStringBounds(label, g);
        g.drawString(label, (float) (x - bounds.getWidth() / 2),
                (float) (y - bounds.getCenterY()));
    }

    private static Ellipse2D circle(double x, double y, double radius) {
        return new Ellipse2D.Double(x - radius, y - radius, 2 * radius, 2 * radius);
    }
}
