package billiards;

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

    private static final int STEPS_PER_UPDATE = 4;
    private final BilliardsModel model = new BilliardsModel();
    private final List<Listener> listeners = new CopyOnWriteArrayList<>();
    private final ScheduledExecutorService worker = Executors.newSingleThreadScheduledExecutor(task -> {
        Thread thread = new Thread(task, "billiards-physics");
        thread.setDaemon(true);
        return thread;
    });
    private volatile BilliardsModel.State latest = model.snapshot();

    SimulationController() {
        worker.scheduleAtFixedRate(this::tick, 0, 1_000_000_000L / 60, TimeUnit.NANOSECONDS);
    }

    BilliardsModel.State latest() { return latest; }
    void subscribe(Listener listener) { listeners.add(listener); }
    void unsubscribe(Listener listener) { listeners.remove(listener); }

    void shoot(double radians, double speed) {
        worker.execute(() -> {
            if (model.shoot(radians, speed)) {
                publishEvent(model.event(BilliardsModel.Kind.SHOT, 0, -1));
                publishState();
            }
        });
    }

    void reset() {
        worker.execute(() -> {
            model.reset();
            publishEvent(model.event(BilliardsModel.Kind.RESET, -1, -1));
            publishState();
        });
    }

    private void tick() {
        if (!latest.moving()) return;
        for (int i = 0; i < STEPS_PER_UPDATE; i++) {
            model.step().forEach(this::publishEvent);
        }
        publishState();
    }

    private void publishState() {
        latest = model.snapshot();
        listeners.forEach(listener -> listener.onState(latest));
    }

    private void publishEvent(BilliardsModel.Event event) {
        listeners.forEach(listener -> listener.onEvent(event));
    }

    @Override
    public void close() { worker.shutdownNow(); }
}
