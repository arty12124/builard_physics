package billiards;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayDeque;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class Trends {
    enum Metric {
        SPEED("Скорость битка", "м/с"),
        ENERGY("Энергия шаров", "Дж"),
        X("Координата X битка", "м"),
        Y("Координата Y битка", "м"),
        SCORED("Забитые шары", "шт.");

        final String title;
        final String unit;

        Metric(String title, String unit) {
            this.title = title;
            this.unit = unit;
        }

        double measure(BilliardsModel.State state) {
            return switch (this) {
                case SPEED -> state.cue().speed();
                case ENERGY -> state.energy();
                case X -> state.cue().x();
                case Y -> state.cue().y();
                case SCORED -> state.scored();
            };
        }
    }

    record Sample(double time, double value) {}

    private static final int MAGIC = 0x42494C31;
    private static final int LIMIT = 20_000;
    private final Map<Metric, ArrayDeque<Sample>> data = new EnumMap<>(Metric.class);
    private final double startTime;
    private double lastTime = Double.NEGATIVE_INFINITY;

    Trends() { this(0); }

    Trends(double startTime) { this.startTime = startTime; }

    void clear() {
        data.clear();
        lastTime = Double.NEGATIVE_INFINITY;
    }

    void sample(BilliardsModel.State state, Set<Metric> metrics, double interval, boolean force) {
        double elapsed = state.time() - startTime;
        if (elapsed < lastTime) clear();
        if (!force && elapsed + 1e-9 < lastTime + interval) return;
        for (Metric metric : metrics) {
            ArrayDeque<Sample> series = data.computeIfAbsent(metric, ignored -> new ArrayDeque<>());
            if (!series.isEmpty() && series.getLast().time() == elapsed) series.removeLast();
            series.addLast(new Sample(elapsed, metric.measure(state)));
            if (series.size() > LIMIT) series.removeFirst();
        }
        lastTime = elapsed;
    }

    List<Sample> samples(Metric metric) {
        var series = data.get(metric);
        return series == null ? List.of() : List.copyOf(series);
    }

    double duration() {
        double end = 0;
        for (var series : data.values()) {
            if (!series.isEmpty()) end = Math.max(end, series.getLast().time());
        }
        return end;
    }

    void save(Path path) throws IOException {
        Path temporary = Files.createTempFile(path.toAbsolutePath().getParent(), ".billiards-", ".tmp");
        try {
            try (var out = new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(temporary)))) {
                out.writeInt(MAGIC);
                out.writeInt(data.size());
                for (var entry : data.entrySet()) {
                    out.writeUTF(entry.getKey().name());
                    out.writeInt(entry.getValue().size());
                    for (Sample sample : entry.getValue()) {
                        out.writeDouble(sample.time());
                        out.writeDouble(sample.value());
                    }
                }
            }
            try {
                Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException error) {
                Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    static Trends load(Path path) throws IOException {
        Trends result = new Trends();
        try (var in = new DataInputStream(new BufferedInputStream(Files.newInputStream(path)))) {
            if (in.readInt() != MAGIC) throw new IOException("Неизвестный формат файла.");
            int count = in.readInt();
            if (count < 0 || count > Metric.values().length) throw new IOException("Некорректное число рядов.");
            for (int i = 0; i < count; i++) {
                Metric metric = Metric.valueOf(in.readUTF());
                int length = in.readInt();
                if (length < 0 || length > LIMIT || result.data.containsKey(metric)) {
                    throw new IOException("Некорректный ряд.");
                }
                var series = new ArrayDeque<Sample>();
                double previous = -1;
                for (int j = 0; j < length; j++) {
                    double time = in.readDouble();
                    double value = in.readDouble();
                    if (!Double.isFinite(time) || time < 0 || time <= previous || !Double.isFinite(value)) {
                        throw new IOException("Некорректный отсчёт.");
                    }
                    series.add(new Sample(time, value));
                    previous = time;
                }
                result.data.put(metric, series);
            }
            if (in.read() != -1) throw new IOException("Лишние данные в конце файла.");
        } catch (IllegalArgumentException error) {
            throw new IOException("Неизвестный параметр ряда.", error);
        }
        return result;
    }
}
