package billiards;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.plaf.basic.BasicArrowButton;
import javax.swing.plaf.basic.BasicComboBoxUI;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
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
    private final Trends empty = new Trends();
    private Trends displayed = empty;
    private List<SimulationController.RecordedShot> history = List.of();
    private boolean showingFile;
    private final Map<Trends.Metric, Chart> charts = new EnumMap<>(Trends.Metric.class);
    private final EnumSet<Trends.Metric> selected = EnumSet.of(Trends.Metric.SPEED, Trends.Metric.ENERGY);
    private final JPanel chartList = new JPanel();
    private final JComboBox<Integer> shotPicker = new JComboBox<>();
    private final JSpinner period = new JSpinner(new SpinnerNumberModel(0, 0, 3600, 1));
    private final JLabel source = StudioTheme.label("Ожидание удара", 13, Font.PLAIN, StudioTheme.MUTED);

    TrendWindow(JFrame parent, SimulationController controller) {
        super("Тренды модели");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        var body = StudioTheme.panel(new BorderLayout(0, 12), StudioTheme.BACKGROUND);
        body.setBorder(BorderFactory.createEmptyBorder(14, 16, 16, 16));
        setContentPane(body);
        var north = StudioTheme.panel(new BorderLayout(0, 5), StudioTheme.BACKGROUND);
        var heading = StudioTheme.panel(new BorderLayout(), StudioTheme.BACKGROUND);
        heading.add(StudioTheme.label("Тренды модели", 26, Font.BOLD, StudioTheme.TEXT), BorderLayout.WEST);
        var playback = StudioTheme.panel(new FlowLayout(FlowLayout.TRAILING, 8, 2), StudioTheme.BACKGROUND);
        shotPicker.setUI(new BasicComboBoxUI() {
            @Override
            protected javax.swing.JButton createArrowButton() {
                return new BasicArrowButton(SwingConstants.SOUTH, StudioTheme.CONTROL, StudioTheme.BORDER,
                        StudioTheme.GOLD, StudioTheme.BORDER);
            }

            @Override
            public void paintCurrentValueBackground(Graphics graphics, Rectangle bounds, boolean focused) {
                graphics.setColor(focused ? StudioTheme.BORDER : StudioTheme.CONTROL);
                graphics.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }

            @Override
            public void paintCurrentValue(Graphics graphics, Rectangle bounds, boolean focused) {
                Object number = shotPicker.getSelectedItem();
                if (number == null) return;
                graphics.setFont(StudioTheme.MONO);
                graphics.setColor(shotPicker.isEnabled() ? StudioTheme.TEXT : StudioTheme.MUTED);
                var font = graphics.getFontMetrics();
                graphics.drawString(number.toString(), bounds.x + 8,
                        bounds.y + (bounds.height + font.getAscent() - font.getDescent()) / 2);
            }
        });
        shotPicker.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean selected, boolean focused) {
                super.getListCellRendererComponent(list, value, index, selected, focused);
                setBackground(selected ? StudioTheme.BORDER : StudioTheme.CONTROL);
                setForeground(StudioTheme.TEXT);
                return this;
            }
        });
        shotPicker.setBackground(StudioTheme.CONTROL);
        shotPicker.setForeground(StudioTheme.TEXT);
        shotPicker.setBorder(BorderFactory.createLineBorder(StudioTheme.BORDER));
        shotPicker.setPreferredSize(new Dimension(75, 28));
        shotPicker.getAccessibleContext().setAccessibleName("Номер записанного удара");
        shotPicker.setEnabled(false);
        shotPicker.addActionListener(event -> showRecordedShot());
        playback.add(toolbarLabel("Удар №"));
        playback.add(shotPicker);
        source.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 7));
        playback.add(source);
        heading.add(playback, BorderLayout.EAST);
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
        var interval = new JSpinner(new SpinnerNumberModel(controller.trendIntervalMillis(), 20, 5000, 20));
        StudioTheme.spinner(interval);
        StudioTheme.spinner(period);
        interval.setToolTipText("Интервал записи для следующих ударов.");
        period.setToolTipText("0 показывает запись от удара до остановки шаров.");
        interval.addChangeListener(event -> controller.setTrendIntervalMillis(((Number) interval.getValue()).intValue()));
        settings.add(toolbarLabel("Опрос, мс"));
        settings.add(interval);
        settings.add(toolbarLabel("Период, с (0 — весь)"));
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
            showingFile = false;
            source.setToolTipText(null);
            if (!history.isEmpty()) shotPicker.setSelectedIndex(history.size() - 1);
            showRecordedShot();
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

        SimulationController.Listener listener = state -> {
            if (!state.moving()) SwingUtilities.invokeLater(() -> {
                if (isDisplayable()) refreshHistory(controller.recordedShots());
            });
        };
        controller.subscribe(listener);
        refreshHistory(controller.recordedShots());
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

    private void refreshHistory(List<SimulationController.RecordedShot> next) {
        if (next == history) return;
        var selectedShot = (Integer) shotPicker.getSelectedItem();
        boolean keepSelection = selectedShot != null && !history.isEmpty() && selectedShot != history.getLast().number();
        history = next;
        var numbers = history.stream().map(SimulationController.RecordedShot::number).toArray(Integer[]::new);
        shotPicker.setModel(new DefaultComboBoxModel<>(numbers));
        if (!history.isEmpty()) {
            int index = keepSelection ? List.of(numbers).indexOf(selectedShot) : -1;
            shotPicker.setSelectedIndex(index >= 0 ? index : history.size() - 1);
        }
        showRecordedShot();
    }

    private void showRecordedShot() {
        shotPicker.setEnabled(!showingFile && !history.isEmpty());
        if (showingFile) return;
        int index = shotPicker.getSelectedIndex();
        displayed = index >= 0 ? history.get(index).trends() : empty;
        source.setText(index >= 0 ? "Запись завершена" : "Ожидание удара");
        chartList.repaint();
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
                showingFile = true;
                shotPicker.setEnabled(false);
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
                g.drawString(displayed == empty ? "Запись появится после остановки шаров." : "Нет записанных значений",
                        16, 49);
                g.dispose();
                return;
            }
            double latest = 0;
            for (var visible : selected) {
                var points = displayed.samples(visible);
                if (!points.isEmpty()) latest = Math.max(latest, points.getLast().time());
            }
            double requested = ((Number) period.getValue()).doubleValue();
            double span = requested > 0 ? requested : Math.max(0.1, latest);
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
