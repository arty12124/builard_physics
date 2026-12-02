package billiards;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonModel;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JToggleButton;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;

final class TrendWindow extends JFrame {
    private static final String[] METRIC_LABELS = {"Скорость", "Энергия", "Позиция X", "Позиция Y", "Забито"};
    private final Trends empty = new Trends();
    private Trends displayed = empty;
    private List<SimulationController.RecordedShot> history = List.of();
    private Path openedFile;
    private boolean updatingHistory;
    private final Map<Trends.Metric, TrendChart> charts = new EnumMap<>(Trends.Metric.class);
    private final EnumSet<Trends.Metric> selected = EnumSet.of(Trends.Metric.SPEED, Trends.Metric.ENERGY);
    private final JPanel chartList = StudioTheme.panel(null, StudioTheme.BACKGROUND);
    private final DefaultListModel<SimulationController.RecordedShot> shotRows = new DefaultListModel<>();
    private final JList<SimulationController.RecordedShot> shotPicker = new JList<>(shotRows);
    private final JScrollPane historyScroll = new JScrollPane(shotPicker);
    private final JSpinner period = new JSpinner(new SpinnerNumberModel(0, 0, 3600, 1));
    private final JLabel source = StudioTheme.label("", 21, Font.BOLD, StudioTheme.TEXT);
    private final JLabel sourceDetail = StudioTheme.label("", 13, Font.PLAIN, StudioTheme.MUTED);
    private final JLabel historyCount = StudioTheme.label("", 12, Font.PLAIN, StudioTheme.MUTED);
    private final JLabel historyEmpty = StudioTheme.label("<html>Записи появятся здесь после остановки шаров.</html>",
            13, Font.PLAIN, StudioTheme.MUTED);
    private final JLabel duration = summaryValue(StudioTheme.TEXT);
    private final JLabel peakSpeed = summaryValue(StudioTheme.MINT);
    private final JLabel scored = summaryValue(StudioTheme.GOLD);
    private final JButton save = StudioTheme.button("Сохранить…", false);
    private final JButton resume = StudioTheme.button("К ударам", false);
    private final JScrollPane chartScroll = new JScrollPane(chartList);

    TrendWindow(JFrame parent, SimulationController controller) {
        super("Тренды модели");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        var body = StudioTheme.panel(new BorderLayout(16, 17), StudioTheme.BACKGROUND);
        body.setBorder(BorderFactory.createEmptyBorder(19, 22, 18, 22));
        setContentPane(body);
        body.add(header(controller), BorderLayout.NORTH);
        body.add(historyPanel(), BorderLayout.WEST);
        body.add(workspace(), BorderLayout.CENTER);
        setSize(1090, 790);
        setMinimumSize(new Dimension(850, 570));
        setLocationRelativeTo(parent);

        SimulationController.Listener listener = state -> {
            if (!state.moving()) SwingUtilities.invokeLater(() -> {
                if (isDisplayable()) refreshHistory(controller.recordedShots());
            });
        };
        controller.subscribe(listener);
        refreshHistory(controller.recordedShots());
        showRecordedShot();
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) { controller.unsubscribe(listener); }
        });
    }

    private JPanel header(SimulationController controller) {
        var header = StudioTheme.panel(new BorderLayout(10, 0), StudioTheme.BACKGROUND);
        var title = StudioTheme.panel(new BorderLayout(0, 4), StudioTheme.BACKGROUND);
        var heading = StudioTheme.label("Тренды", 36, Font.BOLD, StudioTheme.TEXT);
        heading.setFont(new Font("Georgia", Font.BOLD, 36));
        title.add(heading, BorderLayout.NORTH);
        title.add(StudioTheme.label("Записи ударов и движение шаров", 13, Font.PLAIN, StudioTheme.MUTED),
                BorderLayout.SOUTH);
        header.add(title, BorderLayout.WEST);
        var actions = StudioTheme.panel(new FlowLayout(FlowLayout.TRAILING, 7, 8), StudioTheme.BACKGROUND);
        var open = StudioTheme.button("Открыть файл…", false);
        open.addActionListener(event -> chooseFile(false));
        save.addActionListener(event -> chooseFile(true));
        actions.add(open);
        actions.add(save);
        actions.add(settings(controller));
        header.add(actions, BorderLayout.EAST);
        return header;
    }

    private JButton settings(SimulationController controller) {
        var button = StudioTheme.button("Настройки графиков", false);
        var settings = new JPopupMenu();
        settings.setBorder(BorderFactory.createLineBorder(StudioTheme.BORDER));
        var content = StudioTheme.panel(new GridLayout(0, 1, 0, 13), StudioTheme.SURFACE);
        content.setBorder(BorderFactory.createEmptyBorder(13, 15, 13, 15));

        var interval = new JSpinner(new SpinnerNumberModel(controller.trendIntervalMillis(), 20, 5000, 20));
        StudioTheme.spinner(interval);
        StudioTheme.spinner(period);
        interval.setPreferredSize(new Dimension(73, 29));
        period.setPreferredSize(new Dimension(73, 29));
        interval.addChangeListener(event -> controller.setTrendIntervalMillis(((Number) interval.getValue()).intValue()));
        period.addChangeListener(event -> updateRange());
        content.add(setting("Последние секунды", "0 — показать удар целиком", period));
        content.add(setting("Интервал записи, мс", "Применяется к следующим ударам", interval));
        settings.add(content);
        button.addActionListener(event -> settings.show(button, button.getWidth() - settings.getPreferredSize().width,
                button.getHeight() + 4));
        return button;
    }

    private static JPanel setting(String title, String hint, JSpinner control) {
        var panel = StudioTheme.panel(new BorderLayout(12, 0), StudioTheme.SURFACE);
        var text = StudioTheme.panel(new BorderLayout(0, 3), StudioTheme.SURFACE);
        var label = StudioTheme.label(title, 13, Font.BOLD, StudioTheme.TEXT);
        label.setLabelFor(control);
        text.add(label, BorderLayout.NORTH);
        text.add(StudioTheme.label(hint, 12, Font.PLAIN, StudioTheme.MUTED), BorderLayout.SOUTH);
        panel.add(text);
        panel.add(control, BorderLayout.EAST);
        return panel;
    }

    private JPanel historyPanel() {
        var panel = StudioTheme.panel(new BorderLayout(0, 12), StudioTheme.SURFACE);
        panel.setPreferredSize(new Dimension(202, 420));
        panel.setBorder(cardBorder(13));
        var heading = StudioTheme.panel(new BorderLayout(0, 5), StudioTheme.SURFACE);
        heading.add(StudioTheme.label("История ударов", 17, Font.BOLD, StudioTheme.TEXT), BorderLayout.NORTH);
        heading.add(historyCount, BorderLayout.SOUTH);
        panel.add(heading, BorderLayout.NORTH);
        shotPicker.setBackground(StudioTheme.SURFACE);
        shotPicker.setFixedCellHeight(56);
        shotPicker.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        shotPicker.getAccessibleContext().setAccessibleName("История записанных ударов");
        shotPicker.setCellRenderer((list, shot, index, active, focused) -> {
            var background = active ? StudioTheme.CONTROL : StudioTheme.SURFACE;
            var row = StudioTheme.panel(new BorderLayout(0, 3), background);
            row.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 3, 1, 0, active ? StudioTheme.MINT : StudioTheme.BORDER),
                    BorderFactory.createEmptyBorder(6, 9, 6, 7)));
            var name = StudioTheme.panel(new BorderLayout(4, 0), background);
            name.add(StudioTheme.label("Удар № " + shot.number(), 14, Font.BOLD, StudioTheme.TEXT));
            if (index == 0) {
                name.add(StudioTheme.label("Последний", 11, Font.PLAIN, StudioTheme.MINT), BorderLayout.EAST);
            }
            row.add(name, BorderLayout.NORTH);
            row.add(StudioTheme.label(seconds(shot.trends().duration()), 12, Font.PLAIN, StudioTheme.MUTED),
                    BorderLayout.SOUTH);
            return row;
        });
        shotPicker.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && !updatingHistory && openedFile == null) showRecordedShot();
        });
        StudioTheme.scroll(historyScroll);
        historyScroll.setBorder(BorderFactory.createEmptyBorder());
        historyScroll.getViewport().setBackground(StudioTheme.SURFACE);
        var entries = StudioTheme.panel(new BorderLayout(0, 9), StudioTheme.SURFACE);
        entries.add(historyEmpty, BorderLayout.NORTH);
        entries.add(historyScroll, BorderLayout.CENTER);
        panel.add(entries, BorderLayout.CENTER);
        resume.addActionListener(event -> {
            openedFile = null;
            shotPicker.setEnabled(!history.isEmpty());
            selectRow(shotRows.isEmpty() ? -1 : 0);
            showRecordedShot();
        });
        panel.add(resume, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel workspace() {
        var panel = StudioTheme.panel(new BorderLayout(0, 11), StudioTheme.BACKGROUND);
        var intro = StudioTheme.panel(new BorderLayout(0, 11), StudioTheme.BACKGROUND);
        var record = StudioTheme.panel(new BorderLayout(0, 3), StudioTheme.BACKGROUND);
        record.add(source, BorderLayout.NORTH);
        record.add(sourceDetail, BorderLayout.SOUTH);
        intro.add(record, BorderLayout.NORTH);

        var summary = StudioTheme.panel(new GridLayout(1, 3, 9, 0), StudioTheme.BACKGROUND);
        summary.add(summaryCard("Длительность", duration));
        summary.add(summaryCard("Макс. скорость битка", peakSpeed));
        summary.add(summaryCard("Забито за удар", scored));
        intro.add(summary, BorderLayout.CENTER);

        var tabs = StudioTheme.panel(new GridLayout(1, 5, 6, 0), StudioTheme.BACKGROUND);
        for (var metric : Trends.Metric.values()) {
            charts.put(metric, new TrendChart(metric, this::setCursorTime));
            tabs.add(metricButton(metric));
        }
        intro.add(tabs, BorderLayout.SOUTH);
        panel.add(intro, BorderLayout.NORTH);

        chartList.setLayout(new BoxLayout(chartList, BoxLayout.Y_AXIS));
        StudioTheme.scroll(chartScroll);
        chartScroll.setBorder(BorderFactory.createEmptyBorder());
        chartScroll.getViewport().setBackground(StudioTheme.BACKGROUND);
        chartScroll.getVerticalScrollBar().setUnitIncrement(20);
        panel.add(chartScroll, BorderLayout.CENTER);
        return panel;
    }

    private JToggleButton metricButton(Trends.Metric metric) {
        Color accent = TrendChart.accent(metric);
        var chip = new JToggleButton(METRIC_LABELS[metric.ordinal()], selected.contains(metric)) {
            @Override
            protected void paintComponent(Graphics graphics) {
                var g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                ButtonModel model = getModel();
                g.setColor(model.isSelected() || model.isRollover() ? StudioTheme.CONTROL : StudioTheme.SURFACE);
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 11, 11);
                g.setColor(model.isSelected() || isFocusOwner() ? accent : StudioTheme.BORDER);
                g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 11, 11);
                g.dispose();
                super.paintComponent(graphics);
            }
        };
        chip.setFont(StudioTheme.BODY.deriveFont(Font.BOLD, 12f));
        chip.setForeground(StudioTheme.TEXT);
        chip.setContentAreaFilled(false);
        chip.setFocusPainted(false);
        chip.setRolloverEnabled(true);
        chip.setBorder(BorderFactory.createEmptyBorder(8, 7, 8, 7));
        chip.setToolTipText(metric.title + ", " + metric.unit);
        chip.getAccessibleContext().setAccessibleName(metric.title);
        chip.addActionListener(event -> {
            if (chip.isSelected()) selected.add(metric);
            else selected.remove(metric);
            refreshCharts();
        });
        return chip;
    }

    private static javax.swing.border.Border cardBorder(int inset) {
        return BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(StudioTheme.BORDER),
                BorderFactory.createEmptyBorder(inset, inset, inset, inset));
    }

    private static JLabel summaryValue(Color color) {
        return StudioTheme.label("—", 20, Font.BOLD, color);
    }

    private static JPanel summaryCard(String label, JLabel value) {
        var panel = StudioTheme.panel(new BorderLayout(0, 4), StudioTheme.SURFACE);
        panel.setBorder(cardBorder(10));
        panel.add(StudioTheme.label(label, 12, Font.PLAIN, StudioTheme.MUTED), BorderLayout.NORTH);
        panel.add(value, BorderLayout.CENTER);
        return panel;
    }

    private void refreshHistory(List<SimulationController.RecordedShot> next) {
        if (next == history) return;
        var current = shotPicker.getSelectedValue();
        boolean keepSelection = current != null && !history.isEmpty() && current != history.getLast();
        history = next;
        updatingHistory = true;
        shotRows.clear();
        shotRows.addAll(history.reversed());
        updatingHistory = false;
        int index = keepSelection ? shotRows.indexOf(current) : -1;
        selectRow(history.isEmpty() ? -1 : Math.max(0, index));
        if (openedFile == null) showRecordedShot();
    }

    private void selectRow(int index) {
        updatingHistory = true;
        shotPicker.setSelectedIndex(index);
        if (index >= 0) shotPicker.ensureIndexIsVisible(index);
        updatingHistory = false;
    }

    private void showRecordedShot() {
        var shot = shotPicker.getSelectedValue();
        display(shot == null ? empty : shot.trends());
    }

    private void display(Trends data) {
        displayed = data;
        shotPicker.setEnabled(openedFile == null && !history.isEmpty());
        historyEmpty.setVisible(history.isEmpty());
        historyScroll.setVisible(!history.isEmpty());
        historyCount.setText("Записей в этой партии: " + history.size());
        resume.setVisible(openedFile != null);
        save.setEnabled(data != empty);
        var shot = shotPicker.getSelectedValue();
        source.setText(openedFile != null ? "Запись из файла" : shot != null ? "Удар № " + shot.number() : "Пока нет записи");
        sourceDetail.setText(openedFile != null ? openedFile.getFileName().toString()
                : data != empty ? "Наведи курсор на график, чтобы увидеть значение."
                : "Вернись к столу и сделай удар.");
        sourceDetail.setToolTipText(openedFile == null ? null : openedFile.toString());

        for (var metric : Trends.Metric.values()) charts.get(metric).setSamples(data.samples(metric));
        var speed = data.samples(Trends.Metric.SPEED);
        var points = data.samples(Trends.Metric.SCORED);
        duration.setText(data == empty ? "—" : seconds(data.duration()));
        peakSpeed.setText(speed.stream().mapToDouble(Trends.Sample::value).max().stream()
                .mapToObj(value -> TrendChart.format(value, 2) + " м/с").findFirst().orElse("—"));
        scored.setText(points.isEmpty() ? "—"
                : TrendChart.format(points.getLast().value() - points.getFirst().value(), 0));
        updateRange();
        refreshCharts();
        chartScroll.getVerticalScrollBar().setValue(0);
    }

    private void updateRange() {
        double end = Math.max(.1, displayed.duration());
        int requested = ((Number) period.getValue()).intValue();
        double start = requested == 0 ? 0 : Math.max(0, end - requested);
        charts.values().forEach(chart -> chart.setRange(start, end));
    }

    private void setCursorTime(double time) {
        charts.values().forEach(chart -> chart.setCursorTime(time));
    }

    private void refreshCharts() {
        chartList.removeAll();
        if (displayed == empty || selected.isEmpty()) {
            var message = StudioTheme.panel(new BorderLayout(0, 6), StudioTheme.SURFACE);
            message.setBorder(cardBorder(18));
            message.setAlignmentX(LEFT_ALIGNMENT);
            message.setMaximumSize(new Dimension(Integer.MAX_VALUE, 94));
            String title = displayed == empty ? "Графики появятся после удара" : "Выбери показатели";
            String detail = displayed == empty ? "Запись добавится в историю, когда все шары остановятся."
                    : "Нажми на любой показатель над графиками.";
            message.add(StudioTheme.label(title, 18, Font.BOLD, StudioTheme.TEXT), BorderLayout.NORTH);
            message.add(StudioTheme.label(detail, 13, Font.PLAIN, StudioTheme.MUTED), BorderLayout.CENTER);
            chartList.add(message);
        } else {
            for (var metric : selected) {
                if (chartList.getComponentCount() > 0) chartList.add(Box.createVerticalStrut(9));
                chartList.add(charts.get(metric));
            }
        }
        chartList.revalidate();
        chartList.repaint();
    }

    private static String seconds(double value) { return TrendChart.format(value, 2) + " с"; }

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
                if (Files.exists(path) && JOptionPane.showConfirmDialog(this,
                        "Заменить существующий файл?", "Сохранение", JOptionPane.YES_NO_OPTION)
                        != JOptionPane.YES_OPTION) return;
                displayed.save(path);
            } else {
                Trends imported = Trends.load(path);
                openedFile = path;
                display(imported);
            }
        } catch (IOException error) {
            JOptionPane.showMessageDialog(this, error.getMessage(), "Ошибка файла", JOptionPane.ERROR_MESSAGE);
        }
    }
}
