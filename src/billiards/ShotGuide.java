package billiards;

import billiards.BilliardsModel.BallView;
import billiards.BilliardsModel.Point;

final class ShotGuide {
    record Path(Point from, Point to) {}
    record Preview(Path approach, Point contact, Path cuePath, Path targetPath) {}

    private static final double EPSILON = 1e-8;
    private static final double BRANCH_LENGTH = 0.62;

    private ShotGuide() {}

    static Preview predict(BilliardsModel.State state, double angle, double speed) {
        var cue = state.cue();
        var start = point(cue);
        double dx = Math.cos(angle);
        double dy = Math.sin(angle);
        double limit = Math.min(stoppingDistance(speed), boundaryDistance(start, dx, dy));

        BallView target = null;
        double distance = limit;
        for (var ball : state.balls()) {
            if (ball.number() == cue.number() || ball.pocketed()) continue;
            double entry = circleEntry(start, dx, dy, point(ball), 2 * BilliardsModel.RADIUS);
            if (entry < distance) {
                target = ball;
                distance = entry;
            }
        }
        if (target == null) {
            return new Preview(new Path(start, advance(start, dx, dy, Math.min(1.30, limit))), null, null, null);
        }

        Point contact = advance(start, dx, dy, distance);
        Point targetStart = point(target);
        double nx = targetStart.x() - contact.x();
        double ny = targetStart.y() - contact.y();
        double separation = Math.hypot(nx, ny);
        nx /= separation;
        ny /= separation;
        double impactSpeed = Math.sqrt(Math.max(0, speed * speed - 2 * BilliardsModel.DECELERATION * distance));
        double normalSpeed = Math.max(0, impactSpeed * (dx * nx + dy * ny));
        double previewLength = BRANCH_LENGTH * (0.30 + 0.70 * speed / BilliardsModel.MAX_SPEED);
        Path cuePath = branch(contact, impactSpeed * dx - normalSpeed * nx, impactSpeed * dy - normalSpeed * ny,
                previewLength);
        Path targetPath = branch(targetStart, normalSpeed * nx, normalSpeed * ny, previewLength);
        return new Preview(new Path(start, contact), contact, cuePath, targetPath);
    }

    private static Path branch(Point start, double vx, double vy, double previewLength) {
        double speed = Math.hypot(vx, vy);
        if (speed < EPSILON) return null;
        double dx = vx / speed;
        double dy = vy / speed;
        double length = Math.min(previewLength, Math.min(stoppingDistance(speed), boundaryDistance(start, dx, dy)));
        return new Path(start, advance(start, dx, dy, length));
    }

    private static double stoppingDistance(double speed) {
        return speed * speed / (2 * BilliardsModel.DECELERATION);
    }

    private static double boundaryDistance(Point start, double dx, double dy) {
        double radius = BilliardsModel.RADIUS;
        double limit = Math.min(axisDistance(start.x(), dx, BilliardsModel.WIDTH, radius),
                axisDistance(start.y(), dy, BilliardsModel.HEIGHT, radius));
        for (Point pocket : BilliardsModel.POCKETS) {
            limit = Math.min(limit, circleEntry(start, dx, dy, pocket, BilliardsModel.POCKET_RADIUS));
        }
        return limit;
    }

    private static double axisDistance(double position, double direction, double extent, double radius) {
        if (Math.abs(direction) < EPSILON) return Double.POSITIVE_INFINITY;
        double edge = direction > 0 ? extent - radius : radius;
        return Math.max(0, (edge - position) / direction);
    }

    private static double circleEntry(Point start, double dx, double dy, Point center, double radius) {
        double offsetX = center.x() - start.x();
        double offsetY = center.y() - start.y();
        double along = offsetX * dx + offsetY * dy;
        double across = offsetX * dy - offsetY * dx;
        double discriminant = radius * radius - across * across;
        if (along <= 0 || discriminant <= 0) return Double.POSITIVE_INFINITY;
        return Math.max(0, along - Math.sqrt(discriminant));
    }

    private static Point point(BallView ball) { return new Point(ball.x(), ball.y()); }

    private static Point advance(Point from, double dx, double dy, double length) {
        return new Point(from.x() + dx * length, from.y() + dy * length);
    }
}
