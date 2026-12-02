package billiards;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;

final class Scoreboard extends JPanel {
    private static final int BALLS = 15;
    private static final int TALLY_WIDTH = 89;
    private static final int CLOCK_WIDTH = 80;
    private static final int RACK_INSET = 13;
    private static final int BALL_Y = 48;
    private static final int EIGHT_WIDTH = 35;
    private int sunk;
    private int shots;
    private int centiseconds;
    private LocalMatch.Player turn;
    private LocalMatch.Player winner;

    Scoreboard() {
        setOpaque(false);
        setPreferredSize(new Dimension(548, 72));
        getAccessibleContext().setAccessibleName("Табло партии");
        setToolTipText("Табло партии");
        updateDescription();
    }

    void update(BilliardsModel.State state, LocalMatch match) {
        int pocketed = 0;
        for (var ball : state.balls()) {
            if (ball.number() > 0 && ball.number() <= BALLS && ball.pocketed()) {
                pocketed |= 1 << (ball.number() - 1);
            }
        }
        int nextTime = (int) Math.round(state.time() * 100);
        var nextTurn = match == null ? null : match.turn();
        var nextWinner = match == null ? null : match.winner();
        boolean changedPlayers = turn != nextTurn || winner != nextWinner;
        if (!changedPlayers && sunk == pocketed && shots == state.shots() && centiseconds == nextTime) return;
        boolean announce = changedPlayers || sunk != pocketed || shots != state.shots()
                || centiseconds / 100 != nextTime / 100;
        sunk = pocketed;
        shots = state.shots();
        centiseconds = nextTime;
        turn = nextTurn;
        winner = nextWinner;
        if (announce) updateDescription();
        repaint();
    }

    private void updateDescription() {
        var numbers = new StringBuilder();
        for (int number = 1; number <= BALLS; number++) {
            if (!isSunk(number)) continue;
            if (!numbers.isEmpty()) numbers.append(", ");
            numbers.append(number);
        }
        String matchDescription = turn == null ? "" : " Игрок 1: " + LocalMatch.Player.FIRST.score(sunk)
                + " из 7. Игрок 2: " + LocalMatch.Player.SECOND.score(sunk) + " из 7. "
                + (winner == null ? "Ходит " + turn.label + "." : "Победитель — " + winner.label + ".");
        getAccessibleContext().setAccessibleDescription(
                (numbers.isEmpty() ? "Шары в лузах: нет." : "Шары в лузах: " + numbers + ".")
                        + " Удары: " + shots + ". Время: " + clockText() + "." + matchDescription);
    }

    @Override
    public String getToolTipText(MouseEvent event) {
        int rackWidth = getWidth() - TALLY_WIDTH - CLOCK_WIDTH;
        if (event.getX() >= rackWidth + TALLY_WIDTH) return "Время движения шаров: " + clockText();
        if (event.getX() >= rackWidth) return "Выполнено ударов: " + shots;
        int x = event.getX();
        int number;
        if (turn == null) {
            number = ballAt(x, 0, rackWidth, 1, BALLS);
        } else {
            int groupWidth = groupWidth(rackWidth);
            if (x < groupWidth) number = ballAt(x, 0, groupWidth, 1, 7);
            else if (x >= groupWidth + EIGHT_WIDTH) {
                number = ballAt(x, groupWidth + EIGHT_WIDTH, groupWidth, 9, 7);
            } else return "Шар № 8 — решающий шар";
        }
        if (number < 1 || number > BALLS || Math.abs(event.getY() - BALL_Y) > 13) return "Шары в лузах";
        return "Шар № " + number + (isSunk(number) ? " забит" : " на столе");
    }

    private boolean isSunk(int number) {
        return (sunk & (1 << (number - 1))) != 0;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(StudioTheme.SURFACE);
        g.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
        g.setColor(StudioTheme.BORDER);
        g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
        int rackWidth = getWidth() - CLOCK_WIDTH - TALLY_WIDTH;
        int clockX = rackWidth + TALLY_WIDTH;
        g.drawLine(rackWidth, 13, rackWidth, getHeight() - 13);
        g.drawLine(clockX, 13, clockX, getHeight() - 13);
        if (turn == null) {
            g.setFont(StudioTheme.BODY.deriveFont(12f));
            g.setColor(StudioTheme.MUTED);
            g.drawString("Шары в лузах", RACK_INSET, 22);
            drawBalls(g, 0, rackWidth, 1, BALLS);
        } else {
            drawMatch(g, rackWidth);
        }
        drawTally(g, rackWidth);
        drawClock(g, clockX + CLOCK_WIDTH / 2.0);
        g.dispose();
    }

    private static int groupWidth(int width) { return (width - EIGHT_WIDTH) / 2; }

    private static double rackStep(int width, int count) {
        return (width - 2.0 * RACK_INSET) / count;
    }

    private static int ballAt(int x, int left, int width, int first, int count) {
        int offset = (int) Math.floor((x - left - RACK_INSET) / rackStep(width, count));
        return offset >= 0 && offset < count ? first + offset : -1;
    }

    private void drawMatch(Graphics2D g, int width) {
        int group = groupWidth(width);
        drawPlayer(g, LocalMatch.Player.FIRST, 0, group);
        drawPlayer(g, LocalMatch.Player.SECOND, group + EIGHT_WIDTH, group);
        g.setColor(StudioTheme.BORDER);
        g.drawLine(group, 14, group, 58);
        g.drawLine(group + EIGHT_WIDTH, 14, group + EIGHT_WIDTH, 58);
        double center = group + EIGHT_WIDTH / 2.0;
        g.setColor(StudioTheme.MUTED);
        g.setFont(StudioTheme.BODY.deriveFont(10f));
        centered(g, "Финал", center, 22);
        g.setFont(StudioTheme.BODY.deriveFont(Font.BOLD, 10f));
        drawBall(g, 8, center, 9.3);
    }

    private void drawPlayer(Graphics2D g, LocalMatch.Player player, int left, int width) {
        boolean active = player == (winner == null ? turn : winner);
        g.setColor(active ? StudioTheme.GOLD : StudioTheme.MUTED);
        g.setFont(StudioTheme.BODY.deriveFont(Font.BOLD, 12f));
        String label = player.label + " · " + player.score(sunk) + "/7";
        g.drawString(label, left + RACK_INSET, 22);
        if (active) g.fillRoundRect(left + RACK_INSET, 27, g.getFontMetrics().stringWidth(label), 2, 2, 2);
        drawBalls(g, left, width, player.firstBall, 7);
        g.setColor(StudioTheme.MUTED);
        g.setFont(StudioTheme.BODY.deriveFont(10f));
        g.drawString(player.group, left + RACK_INSET, 66);
    }

    private void drawBalls(Graphics2D g, int left, int width, int first, int count) {
        double step = rackStep(width, count);
        double radius = Math.min(9.3, step / 2 - 1.6);
        g.setFont(StudioTheme.BODY.deriveFont(Font.BOLD, 10f));
        for (int offset = 0; offset < count; offset++) {
            drawBall(g, first + offset, left + RACK_INSET + (offset + .5) * step, radius);
        }
    }

    private void drawBall(Graphics2D g, int number, double x, double radius) {
        if (isSunk(number)) {
            Color color = StudioTheme.ballColor(number);
            g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 75));
            g.fill(circle(x, BALL_Y, radius + 1.9));
            g.setPaint(new GradientPaint((float) x, BALL_Y - (float) radius, color.brighter(),
                    (float) x, BALL_Y + (float) radius, color));
            g.fill(circle(x, BALL_Y, radius));
            if (number > 8) {
                Graphics2D stripe = (Graphics2D) g.create();
                stripe.clip(circle(x, BALL_Y, radius));
                stripe.setColor(StudioTheme.TEXT);
                stripe.fillRect((int) (x - radius), BALL_Y - (int) radius - 1, (int) (radius * 2 + 2), 4);
                stripe.fillRect((int) (x - radius), BALL_Y + (int) radius - 2, (int) (radius * 2 + 2), 4);
                stripe.dispose();
            }
            g.setColor(StudioTheme.TEXT);
            g.fill(circle(x, BALL_Y, radius * 0.69));
            g.setColor(number == 8 ? StudioTheme.MUTED : color.brighter());
            g.draw(circle(x, BALL_Y, radius));
            g.setColor(StudioTheme.BACKGROUND);
        } else {
            g.setColor(StudioTheme.BACKGROUND);
            g.fill(circle(x, BALL_Y, radius));
            g.setColor(StudioTheme.BORDER);
            g.draw(circle(x, BALL_Y, radius));
            g.setColor(StudioTheme.MUTED);
        }
        centered(g, String.valueOf(number), x, BALL_Y + 3.5);
    }

    private void drawTally(Graphics2D g, int left) {
        double center = left + TALLY_WIDTH / 2.0;
        g.setFont(StudioTheme.BODY.deriveFont(12f));
        g.setColor(StudioTheme.MUTED);
        centered(g, "Удары", center, 20);
        g.setFont(StudioTheme.BODY.deriveFont(Font.BOLD, 20f));
        g.setColor(StudioTheme.TEXT);
        centered(g, String.valueOf(shots), center, 42);
        int marks = shots == 0 ? 0 : (shots - 1) % 5 + 1;
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < 4; i++) {
            double x = center - 12 + i * 8;
            g.setColor(i < marks ? StudioTheme.GOLD : StudioTheme.BORDER);
            g.draw(new Line2D.Double(x, 52, x, 61));
        }
        if (marks == 5) {
            g.setColor(StudioTheme.GOLD);
            g.draw(new Line2D.Double(center - 16, 60, center + 16, 53));
        }
    }

    private void drawClock(Graphics2D g, double x) {
        int y = 41;
        int radius = 25;
        g.setColor(StudioTheme.BORDER);
        g.fillRoundRect((int) x - 5, 9, 10, 5, 3, 3);
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Double(x, 14, x, 16));
        g.draw(new Line2D.Double(x + 18, 21, x + 21, 18));
        g.setColor(StudioTheme.BACKGROUND);
        g.fill(circle(x, y, radius));
        g.setColor(StudioTheme.BORDER);
        g.draw(circle(x, y, radius));
        double rotation = (centiseconds % 6000) / 6000.0 * 360;
        g.setColor(StudioTheme.GOLD);
        g.draw(new Arc2D.Double(x - radius, y - radius, 2 * radius, 2 * radius, 90, -rotation, Arc2D.OPEN));
        for (int tick = 0; tick < 12; tick++) {
            double radians = tick * Math.PI / 6;
            double inner = tick % 3 == 0 ? 20 : 21;
            g.setStroke(new BasicStroke(1f));
            g.setColor(StudioTheme.BORDER);
            g.draw(new Line2D.Double(x + inner * Math.sin(radians), y - inner * Math.cos(radians),
                    x + 23 * Math.sin(radians), y - 23 * Math.cos(radians)));
        }
        g.setFont(StudioTheme.MONO.deriveFont(Font.BOLD, 13f));
        g.setColor(StudioTheme.TEXT);
        centered(g, clockText(), x, y + 2);
        g.setFont(StudioTheme.MONO.deriveFont(10f));
        g.setColor(StudioTheme.GOLD);
        centered(g, "," + twoDigits(centiseconds % 100), x, y + 13);
    }

    private String clockText() { return centiseconds / 6000 + ":" + twoDigits(centiseconds / 100 % 60); }

    private static String twoDigits(int number) { return number < 10 ? "0" + number : String.valueOf(number); }

    private static Ellipse2D circle(double x, double y, double radius) {
        return new Ellipse2D.Double(x - radius, y - radius, radius * 2, radius * 2);
    }

    private static void centered(Graphics2D g, String text, double x, double baseline) {
        g.drawString(text, (float) (x - g.getFontMetrics().stringWidth(text) / 2.0), (float) baseline);
    }
}
