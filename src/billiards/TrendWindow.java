package billiards;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;

final class TrendWindow extends JFrame {
    private final Trends live = new Trends();
    private Trends displayed = live;
    private final Map<Trends.Metric, Chart> charts = new EnumMap<>(Trends.Metric.class);
    private final EnumSet<Trends.Metric> selected = EnumSet.of(Trends.Metric.SPEED, Trends.Metric.ENERGY);
    private final JPanel chartList = new JPanel();
    private final JSpinner interval = new JSpinner(new SpinnerNumberModel(100, 20, 5000, 20));
    private final JSpinner period = new JSpinner(new SpinnerNumberModel(5, 1, 3600, 1));
    private final JLabel source = StudioTheme.label("Текущая партия", 13, Font.PLAIN, StudioTheme.MUTED);
    private BilliardsModel.State previous;

    TrendWindow(JFrame parent, SimulationController controller) {
        super("Тренды модели");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        var body = StudioTheme.panel(new BorderLayout(0, 12), StudioTheme.BACKGROUND);
        body.setBorder(BorderFactory.createEmptyBorder(14, 16, 16, 16));
        setContentPane(body);
        var north = StudioTheme.panel(new BorderLayout(0, 5), StudioTheme.BACKGROUND);
        var heading = StudioTheme.panel(new BorderLayout(), StudioTheme.BACKGROUND);
        heading.add(StudioTheme.label("Тренды модели", 26, Font.BOLD, StudioTheme.TEXT), BorderLayout.WEST);
        source.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 7));
        heading.add(source, BorderLayout.EAST);
        north.add(heading, BorderLayout.NORTH);
        var metrics = StudioTheme.panel(new FlowLayout(FlowLayout.LEADING, 9, 3), StudioTheme.SURFACE);
        for (var metric : Trends.Metric.values()) {
            var checkbox = StudioTheme.checkBox(metric.title, selected.contains(metric));
            charts.put(metric, new Chart(metric));
            metrics.add(checkbox);
            checkbox.addActionListener(event -> {
                if (checkbox.isSelected()) selected.add(metric);
                else selected.remove(metric);
                refreshCharts();
            });
        }
        var settings = StudioTheme.panel(new FlowLayout(FlowLayout.LEADING, 8, 2), StudioTheme.BACKGROUND);
        StudioTheme.spinner(interval);
        StudioTheme.spinner(period);
        settings.add(toolbarLabel("Опрос, мс"));
        settings.add(interval);
        settings.add(toolbarLabel("Период, с"));
        settings.add(period);
        period.addChangeListener(event -> chartList.repaint());
        var files = StudioTheme.panel(new FlowLayout(FlowLayout.TRAILING, 8, 2), StudioTheme.BACKGROUND);
        var save = StudioTheme.button("Сохранить…", false);
        var load = StudioTheme.button("Открыть…", false);
        var resume = StudioTheme.button("Данные модели", false);
        files.add(save);
        files.add(load);
        files.add(resume);
        save.addActionListener(event -> chooseFile(true));
        load.addActionListener(event -> chooseFile(false));
        resume.addActionListener(event -> {
            displayed = live;
            source.setText("Текущая партия");
            source.setToolTipText(null);
            chartList.repaint();
        });

        north.add(metrics, BorderLayout.CENTER);
        var tools = StudioTheme.panel(new BorderLayout(), StudioTheme.BACKGROUND);
        tools.add(settings, BorderLayout.WEST);
        tools.add(files, BorderLayout.EAST);
        north.add(tools, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);
        chartList.setLayout(new BoxLayout(chartList, BoxLayout.Y_AXIS));
        chartList.setBackground(StudioTheme.SURFACE);
        var scroll = new JScrollPane(chartList);
        StudioTheme.scroll(scroll);
        add(scroll, BorderLayout.CENTER);
        refreshCharts();
        setSize(900, 560);
        setMinimumSize(new Dimension(820, 390));
        setLocationRelativeTo(parent);

        SimulationController.Listener listener = state -> SwingUtilities.invokeLater(() -> {
            if (isDisplayable()) record(state);
        });
        controller.subscribe(listener);
        record(controller.latest());
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) { controller.unsubscribe(listener); }
        });
    }

    private static JLabel toolbarLabel(String text) {
        var label = StudioTheme.label(text, 13, Font.PLAIN, StudioTheme.MUTED);
        label.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));
        return label;
    }

    private void record(BilliardsModel.State state) {
        boolean first = previous == null;
        boolean reset = !first && (state.time() < previous.time() || state.shots() < previous.shots());
        if (reset) live.clear();
        boolean force = first || reset || state.shots() != previous.shots() || !state.moving();
        live.sample(state, selected, ((Number) interval.getValue()).doubleValue() / 1000, force);
        previous = state;
        if (displayed == live) chartList.repaint();
    }

    private void refreshCharts() {
        chartList.removeAll();
        for (var metric : selected) chartList.add(charts.get(metric));
        if (selected.isEmpty()) {
            var hint = StudioTheme.label("Выберите параметры для графиков.", 14, Font.PLAIN, StudioTheme.MUTED);
            hint.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
            chartList.add(hint);
        }
        chartList.revalidate();
        chartList.repaint();
    }

    private void chooseFile(boolean saving) {
        var chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Файлы трендов (*.bil)", "bil"));
        int result = saving ? chooser.showSaveDialog(this) : chooser.showOpenDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) return;
        Path path = chooser.getSelectedFile().toPath();
        try {
            if (saving) {
                if (!path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".bil")) {
                    path = path.resolveSibling(path.getFileName() + ".bil");
                }
                if (java.nio.file.Files.exists(path) && JOptionPane.showConfirmDialog(this,
                        "Заменить существующий файл?", "Сохранение", JOptionPane.YES_NO_OPTION)
                        != JOptionPane.YES_OPTION) return;
                displayed.save(path);
            } else {
                displayed = Trends.load(path);
                source.setText("Открыт файл");
                source.setToolTipText(path.toString());
                chartList.repaint();
            }
        } catch (IOException error) {
            JOptionPane.showMessageDialog(this, error.getMessage(), "Ошибка файла", JOptionPane.ERROR_MESSAGE);
        }
    }

    private final class Chart extends JPanel {
        private final Trends.Metric metric;

        Chart(Trends.Metric metric) {
            this.metric = metric;
            setBackground(StudioTheme.SURFACE);
            setPreferredSize(new Dimension(640, 178));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 178));
            setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, StudioTheme.BORDER));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setFont(StudioTheme.BODY.deriveFont(Font.BOLD));
            g.setColor(StudioTheme.TEXT);
            g.drawString(metric.title + ", " + metric.unit, 16, 23);
            g.setFont(StudioTheme.MONO);
            List<Trends.Sample> samples = displayed.samples(metric);
            if (samples.isEmpty()) {
                g.setColor(StudioTheme.MUTED);
                g.drawString("Нет записанных значений", 16, 49);
                g.dispose();
                return;
            }
            double latest = 0;
            for (var visible : selected) {
                var points = displayed.samples(visible);
                if (!points.isEmpty()) latest = Math.max(latest, points.getLast().time());
            }
            double span = ((Number) period.getValue()).doubleValue();
            double start = Math.max(0, latest - span);
            double maximum = switch (metric) {
                case SPEED -> BilliardsModel.MAX_SPEED;
                case ENERGY -> BilliardsModel.MASS * BilliardsModel.MAX_SPEED * BilliardsModel.MAX_SPEED / 2;
                case X -> BilliardsModel.WIDTH;
                case Y -> BilliardsModel.HEIGHT;
                case SCORED -> 15;
            };
            int left = 58;
            int top = 38;
            int width = Math.max(1, getWidth() - left - 38);
            int height = Math.max(1, getHeight() - top - 28);
            for (int i = 0; i <= 4; i++) {
                int y = top + i * height / 4;
                g.setColor(StudioTheme.BORDER);
                g.drawLine(left, y, left + width, y);
                g.setColor(StudioTheme.MUTED);
                g.drawString(String.format(Locale.ROOT, "%.2f", maximum * (4 - i) / 4), 14, y + 4);
                int x = left + i * width / 4;
                g.drawString(String.format(Locale.ROOT, "%.1f", start + span * i / 4), x - 9, top + height + 17);
            }
            g.drawString("с", left + width + 23, top + height + 17);
            g.setColor(metric == Trends.Metric.ENERGY ? StudioTheme.GOLD : StudioTheme.MINT);
            g.setStroke(new java.awt.BasicStroke(2f));
            g.clipRect(left - 2, top - 2, width + 4, height + 4);
            Trends.Sample previous = null;
            for (var sample : samples) {
                int x = left + (int) Math.round((sample.time() - start) / span * width);
                int y = top + height - (int) Math.round(sample.value() / maximum * height);
                if (previous != null && sample.time() >= start) {
                    int px = left + (int) Math.round((previous.time() - start) / span * width);
                    int py = top + height - (int) Math.round(previous.value() / maximum * height);
                    g.drawLine(px, py, x, y);
                }
                if (sample.time() >= start) g.fillOval(x - 2, y - 2, 4, 4);
                previous = sample;
            }
            g.dispose();
        }
    }
}
