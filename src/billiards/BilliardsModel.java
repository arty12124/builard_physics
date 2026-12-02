package billiards;

import java.util.ArrayList;
import java.util.List;

final class BilliardsModel {
    static final double WIDTH = 2.54;
    static final double HEIGHT = 1.27;
    static final double RADIUS = 0.028575;
    static final double POCKET_RADIUS = 0.070;
    static final double MASS = 0.170;
    static final double DECELERATION = 0.32;
    static final double MAX_SPEED = 4.5;
    static final double STEP = 1.0 / 240;
    static final List<Point> POCKETS = List.of(
            new Point(0, 0), new Point(WIDTH / 2, 0), new Point(WIDTH, 0),
            new Point(0, HEIGHT), new Point(WIDTH / 2, HEIGHT), new Point(WIDTH, HEIGHT));

    record Point(double x, double y) {}
    record BallView(int number, double x, double y, double vx, double vy, boolean pocketed) {
        double speed() { return Math.hypot(vx, vy); }
    }
    record State(double time, List<BallView> balls, int shots, int scored, boolean moving) {
        BallView cue() { return balls.get(0); }

        double energy() {
            return balls.stream().mapToDouble(b -> MASS * (b.vx * b.vx + b.vy * b.vy) / 2).sum();
        }
    }
    enum Kind { RESET, SHOT, BALL_CONTACT, CUSHION, POCKET, CUE_RETURNED, STOPPED }
    record Event(double time, Kind kind, int ball, int other) {}

    private static final class Ball {
        final int number;
        double x, y, vx, vy;
        boolean pocketed;

        Ball(BallView initial) {
            number = initial.number;
            x = initial.x;
            y = initial.y;
            vx = initial.vx;
            vy = initial.vy;
            pocketed = initial.pocketed;
        }

        BallView view() { return new BallView(number, x, y, vx, vy, pocketed); }
        boolean moving() { return vx != 0 || vy != 0; }
    }

    private final List<Ball> balls = new ArrayList<>();
    private long ticks;
    private int shots;

    BilliardsModel() { reset(); }

    void reset() {
        List<BallView> rack = new ArrayList<>();
        rack.add(new BallView(0, WIDTH / 4, HEIGHT / 2, 0, 0, false));
        double spacing = 2 * RADIUS + 0.0004;
        for (int row = 0; row < 5; row++) {
            for (int column = 0; column <= row; column++) {
                double x = WIDTH * 0.68 + row * spacing * Math.sqrt(3) / 2;
                double y = HEIGHT / 2 + (column - row / 2.0) * spacing;
                rack.add(new BallView(rack.size(), x, y, 0, 0, false));
            }
        }
        reset(rack);
    }

    void reset(List<BallView> initial) {
        balls.clear();
        initial.forEach(view -> balls.add(new Ball(view)));
        ticks = 0;
        shots = 0;
    }

    boolean shoot(double radians, double speed) {
        Ball cue = balls.get(0);
        if (cue.pocketed || isMoving() || !Double.isFinite(radians)
                || !(speed > 0 && speed <= MAX_SPEED)) {
            return false;
        }
        cue.vx = Math.cos(radians) * speed;
        cue.vy = Math.sin(radians) * speed;
        shots++;
        return true;
    }

    State snapshot() {
        int scored = (int) balls.stream().skip(1).filter(b -> b.pocketed).count();
        return new State(ticks * STEP, balls.stream().map(Ball::view).toList(), shots, scored, isMoving());
    }

    Event event(Kind kind, int ball, int other) { return new Event(ticks * STEP, kind, ball, other); }

    private boolean isMoving() { return balls.stream().anyMatch(Ball::moving); }

    List<Event> step() {
        if (!isMoving()) return List.of();
        ticks++;
        List<Event> events = new ArrayList<>();
        for (Ball ball : balls) {
            if (ball.moving()) advance(ball);
        }
        // Several passes resolve simultaneous contacts in the rack and near cushions.
        for (int pass = 0; pass < 4; pass++) {
            for (Ball ball : balls) {
                if (!ball.pocketed) checkBoundary(ball, events);
            }
            for (int i = 0; i < balls.size(); i++) {
                Ball a = balls.get(i);
                if (a.pocketed) continue;
                for (int j = i + 1; j < balls.size(); j++) {
                    Ball b = balls.get(j);
                    if (!b.pocketed) collide(a, b, events);
                }
            }
        }
        for (Ball ball : balls) {
            if (!ball.pocketed) checkBoundary(ball, events);
        }
        if (!isMoving()) {
            if (balls.get(0).pocketed) returnCue(events);
            events.add(event(Kind.STOPPED, -1, -1));
        }
        return events;
    }

    private static void advance(Ball ball) {
        double speed = Math.hypot(ball.vx, ball.vy);
        double duration = Math.min(STEP, speed / DECELERATION);
        double nextSpeed = Math.max(0, speed - DECELERATION * STEP);
        double distance = duration * (speed + nextSpeed) / 2;
        double dx = ball.vx / speed;
        double dy = ball.vy / speed;
        ball.x += dx * distance;
        ball.y += dy * distance;
        ball.vx = dx * nextSpeed;
        ball.vy = dy * nextSpeed;
    }

    private void checkBoundary(Ball ball, List<Event> events) {
        for (int i = 0; i < POCKETS.size(); i++) {
            Point pocket = POCKETS.get(i);
            if (Math.hypot(ball.x - pocket.x, ball.y - pocket.y) <= POCKET_RADIUS) {
                ball.pocketed = true;
                ball.vx = ball.vy = 0;
                events.add(event(Kind.POCKET, ball.number, i));
                return;
            }
        }
        double x = Math.clamp(ball.x, RADIUS, WIDTH - RADIUS);
        double y = Math.clamp(ball.y, RADIUS, HEIGHT - RADIUS);
        if (x != ball.x && (ball.x - x) * ball.vx > 0) {
            ball.vx = -ball.vx;
            events.add(event(Kind.CUSHION, ball.number, x == RADIUS ? 0 : 1));
        }
        if (y != ball.y && (ball.y - y) * ball.vy > 0) {
            ball.vy = -ball.vy;
            events.add(event(Kind.CUSHION, ball.number, y == RADIUS ? 2 : 3));
        }
        ball.x = x;
        ball.y = y;
    }

    private void collide(Ball a, Ball b, List<Event> events) {
        double dx = b.x - a.x;
        double dy = b.y - a.y;
        double distance = Math.hypot(dx, dy);
        double overlap = 2 * RADIUS - distance;
        if (overlap <= 0) return;

        double nx = distance == 0 ? 1 : dx / distance;
        double ny = distance == 0 ? 0 : dy / distance;
        a.x -= overlap / 2 * nx;
        a.y -= overlap / 2 * ny;
        b.x += overlap / 2 * nx;
        b.y += overlap / 2 * ny;

        double closing = (a.vx - b.vx) * nx + (a.vy - b.vy) * ny;
        if (closing <= 0) return;
        a.vx -= closing * nx;
        a.vy -= closing * ny;
        b.vx += closing * nx;
        b.vy += closing * ny;
        events.add(event(Kind.BALL_CONTACT, a.number, b.number));
    }

    private void returnCue(List<Event> events) {
        Ball cue = balls.get(0);
        for (int row = -3; row <= 3; row++) {
            double y = HEIGHT / 2 + row * 0.12;
            for (int column = 0; column < 7; column++) {
                double x = WIDTH / 4 + column * 0.12;
                boolean free = balls.stream().noneMatch(b ->
                        !b.pocketed && Math.hypot(x - b.x, y - b.y) <= 2 * RADIUS);
                if (free) {
                    cue.x = x;
                    cue.y = y;
                    cue.pocketed = false;
                    events.add(event(Kind.CUE_RETURNED, 0, -1));
                    return;
                }
            }
        }
    }
}
