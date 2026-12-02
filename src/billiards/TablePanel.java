package billiards;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.HierarchyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.function.DoubleConsumer;

final class TablePanel extends JPanel {
    private static final double TURN_RADIUS = 0.42;

    private record CueDrag(int x, int y, double angle, double scale) {}

    private BilliardsModel.State state;
    private double angle;
    private double speed;
    private CueDrag drag;
    private CueSkin skin = CueSkin.CLASSIC;
    private TableSkin tableSkin = TableSkin.CLASSIC;
    private BufferedImage board;
    private long animationStart = System.nanoTime();
    private final Timer tableMotionTimer = new Timer(34, event -> repaint());
    private final ShotFeedback feedback = new ShotFeedback(this::repaint);
    private CueImpact impact;
    private final Timer impactTimer = new Timer(16, event -> animateImpact());
    private final DoubleConsumer aim;
    private boolean aimEnabled = true;

    TablePanel(BilliardsModel.State state, DoubleConsumer aim) {
        this.state = state;
        this.aim = aim;
        setBackground(new Color(0x14211b));
        setBorder(javax.swing.BorderFactory.createLineBorder(StudioTheme.BORDER));
        setPreferredSize(new Dimension(801, 428));
        setMinimumSize(new Dimension(360, 200));
        setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
        getAccessibleContext().setAccessibleDescription(
                "Перетаскивание поперёк кия меняет угол. Сила меняется на вертикальной шкале.");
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
        addHierarchyListener(event -> {
            if ((event.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0) {
                updateTableMotion();
                if (!isShowing()) feedback.clear();
            }
        });
    }

    void show(BilliardsModel.State next, double radians, double speed) {
        if (next.shots() < state.shots()) clearImpact();
        if (next.moving() && next.shots() > state.shots()) {
            clearImpact();
            if (skin != CueSkin.CLASSIC) {
                impact = new CueImpact(skin, next.cue());
                impactTimer.start();
            }
        }
        if (impact != null && next != state) impact.follow(next.cue());
        state = next;
        angle = radians;
        this.speed = speed;
        if (!canAim()) endDrag();
        repaint();
    }

    void setSkin(CueSkin skin) {
        this.skin = skin;
        repaint();
    }

    void setAimEnabled(boolean enabled) {
        if (aimEnabled == enabled) return;
        aimEnabled = enabled;
        if (!enabled) endDrag();
        repaint();
    }

    void setTableSkin(TableSkin skin) {
        tableSkin = skin;
        board = null;
        animationStart = System.nanoTime();
        setBackground(skin.backdrop);
        updateTableMotion();
        repaint();
    }

    void showShotEvent(BilliardsModel.Event event) { feedback.accept(event, isShowing()); }

    void setShotFeedbackEnabled(boolean enabled) { feedback.setEnabled(enabled); }

    private void updateTableMotion() {
        if (tableSkin != TableSkin.CLASSIC && isShowing()) tableMotionTimer.start();
        else tableMotionTimer.stop();
    }

    private void animateImpact() {
        if (impact == null || impact.finished()) clearImpact();
        repaint();
    }

    private void clearImpact() {
        impact = null;
        impactTimer.stop();
    }

    @Override
    public void removeNotify() {
        clearImpact();
        feedback.clear();
        tableMotionTimer.stop();
        super.removeNotify();
    }

    private double scale() {
        return Math.max(1, Math.min((getWidth() - 32) / 2.78, (getHeight() - 24) / 1.51));
    }

    private void beginDrag(MouseEvent event) {
        if (!canAim()) return;
        double scale = scale();
        if (Math.abs(event.getX() - getWidth() / 2.0) > BilliardsModel.WIDTH * scale / 2
                || Math.abs(event.getY() - getHeight() / 2.0) > BilliardsModel.HEIGHT * scale / 2) return;
        drag = new CueDrag(event.getX(), event.getY(), angle, scale);
        setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
        repaint();
    }

    private void dragCue(MouseEvent event) {
        if (drag == null) return;
        double dx = (event.getX() - drag.x()) / drag.scale();
        double dy = (event.getY() - drag.y()) / drag.scale();
        double cos = Math.cos(drag.angle());
        double sin = Math.sin(drag.angle());
        double across = -dx * sin + dy * cos;
        double direction = Math.IEEEremainder(drag.angle() - across / TURN_RADIUS, 2 * Math.PI);
        aim.accept(direction);
    }

    private void endDrag() {
        if (drag == null) return;
        drag = null;
        setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
        repaint();
    }

    private boolean canAim() {
        return aimEnabled && !state.moving() && !state.cue().pocketed() && state.scored() < 15;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        if (getWidth() < 1 || getHeight() < 1) return;
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        double scale = scale();
        drawBoard(g, scale);
        toTable(g, scale);
        TableMotion.paint(g, tableSkin, (System.nanoTime() - animationStart) / 1_000_000_000.0);
        if (canAim()) drawAim(g, state.cue());
        if (impact != null) {
            Graphics2D effect = (Graphics2D) g.create();
            effect.clip(TableSkin.FELT);
            impact.paint(effect);
            effect.dispose();
        }
        for (var ball : state.balls()) {
            if (!ball.pocketed()) drawBall(g, ball, scale);
        }
        g.dispose();
        feedback.paint((Graphics2D) graphics, getWidth(), getHeight());
    }

    private void drawBoard(Graphics2D g, double scale) {
        if (board == null || board.getWidth() != getWidth() || board.getHeight() != getHeight()) {
            board = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_INT_RGB);
            Graphics2D artwork = board.createGraphics();
            artwork.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            artwork.setColor(tableSkin.backdrop);
            artwork.fillRect(0, 0, getWidth(), getHeight());
            toTable(artwork, scale);
            tableSkin.paint(artwork);
            artwork.dispose();
        }
        g.drawImage(board, 0, 0, null);
    }

    private void toTable(Graphics2D g, double scale) {
        g.translate((getWidth() - BilliardsModel.WIDTH * scale) / 2, (getHeight() - BilliardsModel.HEIGHT * scale) / 2);
        g.scale(scale, scale);
    }

    private void drawAim(Graphics2D g, BilliardsModel.BallView cue) {
        Graphics2D aimGraphics = (Graphics2D) g.create();
        aimGraphics.clip(new RoundRectangle2D.Double(0, 0, BilliardsModel.WIDTH, BilliardsModel.HEIGHT, 0, 0));
        var preview = ShotGuide.predict(state, angle, speed);
        drawGuide(aimGraphics, preview.approach(), StudioTheme.GOLD, false);
        if (preview.contact() != null) {
            var contact = preview.contact();
            aimGraphics.setColor(new Color(244, 239, 226, 130));
            aimGraphics.setStroke(new BasicStroke(0.003f));
            aimGraphics.draw(circle(contact.x(), contact.y(), BilliardsModel.RADIUS));
            drawGuide(aimGraphics, preview.cuePath(), StudioTheme.TEXT, true);
            drawGuide(aimGraphics, preview.targetPath(), StudioTheme.MINT, false);
        }
        aimGraphics.translate(cue.x(), cue.y());
        aimGraphics.rotate(angle);
        double power = speed / BilliardsModel.MAX_SPEED;

        double tip = -BilliardsModel.RADIUS - 0.018 - 0.075 * power;
        aimGraphics.translate(tip, 0);
        skin.paint(aimGraphics);
        aimGraphics.dispose();
    }

    private static void drawGuide(Graphics2D g, ShotGuide.Path path, Color color, boolean dashed) {
        if (path == null) return;
        var from = path.from();
        var end = path.to();
        if (Math.hypot(end.x() - from.x(), end.y() - from.y()) < 0.006) return;
        var line = new Line2D.Double(from.x(), from.y(), end.x(), end.y());
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 42));
        g.setStroke(new BasicStroke(0.018f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(line);
        g.setColor(color);
        g.setStroke(dashed
                ? new BasicStroke(0.006f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1, new float[]{0.019f, 0.013f}, 0)
                : new BasicStroke(0.006f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(line);
        g.setStroke(new BasicStroke(0.0045f));
        g.draw(circle(end.x(), end.y(), 0.010));
    }

    private static void drawBall(Graphics2D g, BilliardsModel.BallView ball, double scale) {
        double r = BilliardsModel.RADIUS;
        double x = ball.x();
        double y = ball.y();
        int number = ball.number();
        Color color = StudioTheme.ballColor(number);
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
