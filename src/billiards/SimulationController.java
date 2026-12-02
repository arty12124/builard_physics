package billiards;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

final class SimulationController implements AutoCloseable {
    interface Listener {
        void onState(BilliardsModel.State state);
        default void onEvent(BilliardsModel.Event event) {}
    }

    record RecordedShot(int number, Trends trends) {}

    private static final int STEPS_PER_UPDATE = 4;
    private static final int SHOT_HISTORY_LIMIT = 30;
    private static final EnumSet<Trends.Metric> METRICS = EnumSet.allOf(Trends.Metric.class);
    private final BilliardsModel model = new BilliardsModel();
    private final List<Listener> listeners = new CopyOnWriteArrayList<>();
    private final ScheduledExecutorService worker = Executors.newSingleThreadScheduledExecutor(task -> {
        Thread thread = new Thread(task, "billiards-physics");
        thread.setDaemon(true);
        return thread;
    });
    private volatile BilliardsModel.State latest = model.snapshot();
    private volatile List<RecordedShot> recordedShots = List.of();
    private volatile int trendIntervalMillis = 100;
    private Trends activeRecording;
    private double activeInterval;

    SimulationController() {
        worker.scheduleAtFixedRate(this::tick, 0, 1_000_000_000L / 60, TimeUnit.NANOSECONDS);
    }

    BilliardsModel.State latest() { return latest; }
    List<RecordedShot> recordedShots() { return recordedShots; }
    int trendIntervalMillis() { return trendIntervalMillis; }
    void setTrendIntervalMillis(int milliseconds) { trendIntervalMillis = milliseconds; }
    void subscribe(Listener listener) { listeners.add(listener); }
    void unsubscribe(Listener listener) { listeners.remove(listener); }

    void shoot(double radians, double speed) {
        worker.execute(() -> {
            if (model.shoot(radians, speed)) {
                var start = model.snapshot();
                activeRecording = new Trends(start.time());
                activeInterval = trendIntervalMillis / 1000.0;
                activeRecording.sample(start, METRICS, activeInterval, true);
                publishEvent(model.event(BilliardsModel.Kind.SHOT, 0, -1));
                publishState(start);
            }
        });
    }

    void reset() {
        worker.execute(() -> {
            model.reset();
            activeRecording = null;
            recordedShots = List.of();
            publishEvent(model.event(BilliardsModel.Kind.RESET, -1, -1));
            publishState(model.snapshot());
        });
    }

    private void tick() {
        if (!latest.moving()) return;
        for (int i = 0; i < STEPS_PER_UPDATE; i++) {
            model.step().forEach(this::publishEvent);
        }
        var state = model.snapshot();
        activeRecording.sample(state, METRICS, activeInterval, !state.moving());
        if (!state.moving()) {
            var history = new ArrayList<>(recordedShots);
            if (history.size() >= SHOT_HISTORY_LIMIT) history.removeFirst();
            history.add(new RecordedShot(state.shots(), activeRecording));
            recordedShots = List.copyOf(history);
            activeRecording = null;
        }
        publishState(state);
    }

    private void publishState(BilliardsModel.State state) {
        latest = state;
        listeners.forEach(listener -> listener.onState(state));
    }

    private void publishEvent(BilliardsModel.Event event) {
        listeners.forEach(listener -> listener.onEvent(event));
    }

    @Override
    public void close() { worker.shutdownNow(); }
}
