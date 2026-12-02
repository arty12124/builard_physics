package billiards;

import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public final class ModelChecks {
    public static void main(String[] args) throws Exception {
        friction();
        collision();
        cushion();
        pockets();
        rack();
        shotGuide();
        localMatch();
        worker(args.length == 0 ? null : Path.of(args[0]));
        System.out.println("PASS: 8 groups of model checks.");
    }

    private static void localMatch() {
        var match = new LocalMatch();
        check(match.turn() == LocalMatch.Player.FIRST, "Solids start");
        playMatchShot(match, 1);
        check(match.turn() == LocalMatch.Player.FIRST, "Own ball retains turn");
        playMatchShot(match, 9);
        check(match.turn() == LocalMatch.Player.SECOND, "Opponent's ball passes turn");
        playMatchShot(match, 10, 0);
        check(match.turn() == LocalMatch.Player.FIRST, "Scratch passes turn despite scoring");
        playMatchShot(match, 2, 3, 4, 5, 6, 7);
        playMatchShot(match, 8);
        check(match.winner() == LocalMatch.Player.FIRST, "Legal eight wins");

        var earlyEight = new LocalMatch();
        playMatchShot(earlyEight, 1, 2, 3, 4, 5, 6, 7, 8);
        check(earlyEight.winner() == LocalMatch.Player.SECOND, "Eight needs a separate shot");
        var scratchedEight = new LocalMatch();
        playMatchShot(scratchedEight, 1, 2, 3, 4, 5, 6, 7);
        playMatchShot(scratchedEight, 8, 0);
        check(scratchedEight.winner() == LocalMatch.Player.SECOND, "Scratch on eight loses");
        System.out.println("PASS local match: groups, turn retention, scratches and eight-ball outcomes.");
    }

    private static void playMatchShot(LocalMatch match, int... balls) {
        match.accept(new BilliardsModel.Event(0, BilliardsModel.Kind.SHOT, 0, -1));
        for (int ball : balls) match.accept(new BilliardsModel.Event(0, BilliardsModel.Kind.POCKET, ball, 0));
        match.accept(new BilliardsModel.Event(0, BilliardsModel.Kind.STOPPED, -1, -1));
    }

    private static void friction() {
        var model = new BilliardsModel();
        model.reset(List.of(ball(0, 0.5, 0.5)));
        check(model.shoot(0, 0.32), "Friction test shot");
        check(!model.shoot(0, 1), "Cannot shoot while moving");
        for (int i = 0; i < 120; i++) model.step();
        near(model.snapshot().cue().speed(), 0.160, 1e-10, "Speed after 0.5 s");
        for (int i = 0; i < 121; i++) model.step();
        near(model.snapshot().cue().x(), 0.66, 1e-10, "Final position");
        check(!model.snapshot().moving(), "Friction stops the cue");
        System.out.println("PASS friction: v(0.5 s) = 0.160 m/s, stopping distance = 0.160 m.");
    }

    private static void collision() {
        var model = new BilliardsModel();
        model.reset(List.of(ball(0, 0.5, 0.6), ball(1, 0.560, 0.6)));
        check(model.shoot(0, 1.2), "Collision test shot");
        check(has(model.step(), BilliardsModel.Kind.BALL_CONTACT), "Head-on contact event");
        var states = model.snapshot().balls();
        near(states.get(0).speed(), 0, 1e-10, "Cue transfers its velocity");
        double incoming = 1.2 - BilliardsModel.DECELERATION * BilliardsModel.STEP;
        near(states.get(1).vx(), incoming, 1e-10, "Target speed after impact");

        model.reset(List.of(ball(0, 0.5, 0.6), ball(1, 0.550, 0.632)));
        model.shoot(0, 1.2);
        check(has(model.step(), BilliardsModel.Kind.BALL_CONTACT), "Oblique contact event");
        states = model.snapshot().balls();
        near(states.get(0).vx() + states.get(1).vx(), incoming, 1e-10, "Momentum along x / m");
        near(states.get(0).vy() + states.get(1).vy(), 0, 1e-10, "Momentum along y / m");
        near(model.snapshot().energy(), BilliardsModel.MASS * incoming * incoming / 2,
                1e-10, "Energy after oblique impact");
        check(states.get(1).vy() > 0, "Impact direction follows contact geometry");
        System.out.println("PASS collision: head-on transfer and oblique conservation of momentum and energy.");
    }

    private static void cushion() {
        var model = new BilliardsModel();
        model.reset(List.of(ball(0, 0.031, 0.49)));
        model.shoot(Math.PI * 3 / 4, 1.5);
        check(has(model.step(), BilliardsModel.Kind.CUSHION), "Cushion event");
        double expected = (1.5 - BilliardsModel.DECELERATION * BilliardsModel.STEP) / Math.sqrt(2);
        near(model.snapshot().cue().vx(), expected, 1e-10, "Reflected normal component");
        near(model.snapshot().cue().vy(), expected, 1e-10, "Preserved tangential component");
        near(model.snapshot().cue().x(), BilliardsModel.RADIUS, 1e-10, "Ball stays inside");
        System.out.println("PASS cushion: normal component reverses, tangential component is retained.");
    }

    private static void pockets() {
        var model = new BilliardsModel();
        model.reset(List.of(ball(0, 0.8, 0.5),
                new BilliardsModel.BallView(1, BilliardsModel.WIDTH / 2, 0.072, 0, -1, false)));
        check(has(model.step(), BilliardsModel.Kind.POCKET), "Middle pocket event");
        check(model.snapshot().scored() == 1 && model.snapshot().balls().get(1).pocketed(), "Score increments");
        model.reset(List.of(ball(0, 0.052, 0.052)));
        model.shoot(-3 * Math.PI / 4, 1.2);
        var events = model.step();
        check(has(events, BilliardsModel.Kind.POCKET), "Corner pocket event");
        check(has(events, BilliardsModel.Kind.CUE_RETURNED), "Cue return event");
        check(!model.snapshot().cue().pocketed() && model.snapshot().scored() == 0, "Cue return and scoring");
        System.out.println("PASS pockets: target scores in centre pocket, cue returns after corner pocket.");
    }

    private static void rack() {
        var model = new BilliardsModel();
        var balls = model.snapshot().balls();
        check(balls.size() == 16, "Starting ball count");
        for (int i = 0; i < balls.size(); i++) {
            for (int j = i + 1; j < balls.size(); j++) {
                check(Math.hypot(balls.get(i).x() - balls.get(j).x(), balls.get(i).y() - balls.get(j).y())
                        >= 2 * BilliardsModel.RADIUS, "Rack overlaps");
            }
        }
        check(!model.shoot(Double.NaN, 1) && !model.shoot(0, 4.6), "Invalid shot");
        model.shoot(0, BilliardsModel.MAX_SPEED);
        int contacts = 0;
        int limit = 3500;
        while (model.snapshot().moving() && limit-- > 0) {
            contacts += (int) model.step().stream()
                    .filter(event -> event.kind() == BilliardsModel.Kind.BALL_CONTACT).count();
        }
        check(limit > 0 && contacts > 10, "Break produces contacts and reaches rest");
        System.out.println("PASS rack: 16 balls, " + contacts + " contacts during the maximum-speed break.");
    }

    private static void shotGuide() {
        var model = new BilliardsModel();
        model.reset(List.of(ball(0, 0.5, 0.6), ball(2, 1.4, 0.6), ball(1, 1.0, 0.6)));
        var straight = ShotGuide.predict(model.snapshot(), 0, 2);
        near(straight.contact().x(), 1 - 2 * BilliardsModel.RADIUS, 1e-10, "First reachable contact");
        check(straight.cuePath() == null && straight.targetPath().to().x() > 1, "Head-on guide transfers motion");

        var weak = ShotGuide.predict(model.snapshot(), 0, 0.32);
        check(weak.contact() == null && weak.targetPath() == null, "Weak shot stops before hitting the target");
        near(weak.approach().to().x(), 0.66, 1e-10, "Weak guide uses the stopping distance");

        model.reset(List.of(ball(0, 0.5, 0.6), ball(1, 1, 0.63)));
        var cut = ShotGuide.predict(model.snapshot(), 0, 2);
        var cue = cut.cuePath();
        var target = cut.targetPath();
        check(cue.to().y() < cue.from().y() && target.to().y() > target.from().y(), "Cut shot branches split");
        near((cue.to().x() - cue.from().x()) * (target.to().x() - target.from().x())
                + (cue.to().y() - cue.from().y()) * (target.to().y() - target.from().y()),
                0, 1e-10, "Outgoing paths are perpendicular in an elastic collision of equal masses");

        model.reset(List.of(ball(0, 0.12, 0.6)));
        var rail = ShotGuide.predict(model.snapshot(), Math.PI, 3);
        near(rail.approach().to().x(), BilliardsModel.RADIUS, 1e-10, "Guide stops at the cushion");
        double center = BilliardsModel.WIDTH / 2;
        model.reset(List.of(ball(0, center, 0.3)));
        var pocket = ShotGuide.predict(model.snapshot(), -Math.PI / 2, 3);
        near(pocket.approach().to().y(), BilliardsModel.POCKET_RADIUS, 1e-10, "Guide stops at pocket capture");
        System.out.println("PASS shot guide: head-on, cut, weak shot, cushion, and pocket.");
    }

    private static void worker(Path csv) throws Exception {
        var started = new CountDownLatch(1);
        var firstFinished = new CountDownLatch(1);
        var secondFinished = new CountDownLatch(1);
        var reset = new CountDownLatch(1);
        var physicsThread = new AtomicBoolean();
        var visibleBeforeStop = new AtomicBoolean();
        Trends trends;
        try (var controller = new SimulationController()) {
            SimulationController.Listener listener = state -> {
                physicsThread.set(Thread.currentThread().getName().equals("billiards-physics"));
                if (state.moving()) {
                    if (state.shots() == 1) {
                        if (!controller.recordedShots().isEmpty()) visibleBeforeStop.set(true);
                        started.countDown();
                    }
                } else if (state.shots() == 1) firstFinished.countDown();
                else if (state.shots() == 2) secondFinished.countDown();
                else if (state.shots() == 0) reset.countDown();
            };
            controller.subscribe(listener);
            controller.shoot(0, 0.56);
            check(started.await(3, TimeUnit.SECONDS), "Controller reports beginning of shot");
            check(firstFinished.await(6, TimeUnit.SECONDS), "Controller reports end in real time");
            check(!visibleBeforeStop.get(), "In-progress shot is unavailable in history");
            var first = controller.recordedShots().getFirst();
            check(first.number() == 1, "Controller records a complete shot without a trends window");
            trends = first.trends();
            for (var metric : Trends.Metric.values()) {
                var samples = trends.samples(metric);
                check(samples.size() >= 17, "Controller records every graph parameter");
                near(samples.getFirst().time(), 0, 1e-10, "Recording starts at time zero");
            }
            controller.setTrendIntervalMillis(200);
            controller.shoot(0, 0.16);
            check(secondFinished.await(4, TimeUnit.SECONDS), "Controller records the next shot");
            var history = controller.recordedShots();
            check(history.size() == 2 && history.getFirst() == first && history.getLast().number() == 2,
                    "Completed shots remain independently available");
            var secondSpeed = history.getLast().trends().samples(Trends.Metric.SPEED);
            near(secondSpeed.getFirst().time(), 0, 1e-10, "Time is relative to each shot");
            near(secondSpeed.get(1).time(), 0.2, 1e-10, "New sampling interval starts with the next shot");
            near(secondSpeed.getLast().value(), 0, 1e-10, "Second shot includes final stop");
            controller.reset();
            check(reset.await(4, TimeUnit.SECONDS) && controller.recordedShots().isEmpty(), "New game clears history");
            controller.unsubscribe(listener);
            check(physicsThread.get(), "Callbacks run in the physics thread");
        }
        var speed = trends.samples(Trends.Metric.SPEED);
        var x = trends.samples(Trends.Metric.X);
        check(speed.size() >= 17 && speed.size() == x.size(), "Periodic samples captured");
        near(speed.getFirst().value(), 0.56, 1e-10, "Initial speed sample");
        near(speed.getLast().value(), 0, 1e-10, "Final speed sample");
        near(speed.getLast().time(), 1.75, BilliardsModel.STEP + 1e-10, "Time to stop");
        near(x.getLast().value() - x.getFirst().value(), 0.49, 1e-10, "Distance to stop");
        for (var point : speed) {
            near(point.value(), Math.max(0, 0.56 - 0.32 * point.time()), 1e-10, "Expected speed trend");
        }
        Path file = Files.createTempFile("billiards-check", ".bil");
        try {
            trends.save(file);
            var loaded = Trends.load(file);
            check(loaded.samples(Trends.Metric.SPEED).equals(speed), "Speed series round trip");
            check(loaded.samples(Trends.Metric.X).equals(x), "Position series round trip");
            Files.write(file, new byte[]{1, 2, 3});
            boolean rejected = false;
            try {
                Trends.load(file);
            } catch (java.io.IOException expected) {
                rejected = true;
            }
            check(rejected, "Corrupted file rejection");
        } finally {
            Files.deleteIfExists(file);
        }
        if (csv != null) {
            try (var out = new PrintWriter(Files.newBufferedWriter(csv, StandardCharsets.UTF_8))) {
                out.println("time_s,speed_m_s,x_m");
                for (int i = 0; i < speed.size(); i++) {
                    out.printf(Locale.ROOT, "%.9f,%.9f,%.9f%n", speed.get(i).time(), speed.get(i).value(), x.get(i).value());
                }
            }
        }
        System.out.printf(Locale.ROOT,
                "PASS controller/trends: %d samples, stop at %.4f s, distance 0.490 m, binary round trip.%n",
                speed.size(), speed.getLast().time());
    }

    private static BilliardsModel.BallView ball(int number, double x, double y) {
        return new BilliardsModel.BallView(number, x, y, 0, 0, false);
    }

    private static boolean has(List<BilliardsModel.Event> events, BilliardsModel.Kind kind) {
        return events.stream().anyMatch(event -> event.kind() == kind);
    }

    private static void near(double actual, double expected, double tolerance, String message) {
        check(Math.abs(actual - expected) <= tolerance, message + " (expected " + expected + ", got " + actual + ")");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
