package billiards;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.text.ParseException;
import java.util.Locale;

public final class BilliardsApp extends JFrame {
    private static final Locale RUSSIAN = Locale.forLanguageTag("ru-RU");
    private final SimulationController controller = new SimulationController();
    private final JSpinner angle = new JSpinner(new SpinnerNumberModel(0.0, -180.0, 180.0, 1.0));
    private final JSlider speed = new JSlider(JSlider.VERTICAL, 1, 45, 32);
    private final JLabel speedLabel = StudioTheme.label("", 23, Font.BOLD, StudioTheme.GOLD);
    private final JLabel shots = StudioTheme.label("", 23, Font.BOLD, StudioTheme.TEXT);
    private final JLabel score = StudioTheme.label("", 23, Font.BOLD, StudioTheme.TEXT);
    private final JLabel time = StudioTheme.label("", 23, Font.BOLD, StudioTheme.TEXT);
    private final JLabel stateLabel = StudioTheme.label("", 13, Font.BOLD, StudioTheme.MINT);
    private final JLabel status = StudioTheme.label("", 13, Font.PLAIN, StudioTheme.MUTED);
    private final JButton shoot = StudioTheme.button("Удар", true);
    private final TablePanel table = new TablePanel(controller.latest(),
            radians -> angle.setValue(Math.toDegrees(radians)));
    private BilliardsModel.State shown = controller.latest();

    private BilliardsApp() {
        super("Бильярд — цифровая модель");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JPanel content = StudioTheme.panel(new BorderLayout(0, 16), StudioTheme.BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(22, 24, 16, 24));
        setContentPane(content);

        content.add(header(), BorderLayout.NORTH);
        angle.setEditor(new JSpinner.NumberEditor(angle, "0.##"));
        StudioTheme.spinner(angle);
        StudioTheme.cuePower(speed);
        angle.getAccessibleContext().setAccessibleName("Угол удара, градусы");
        speed.getAccessibleContext().setAccessibleName("Вертикальная шкала силы удара, м/с");
        speed.setToolTipText("Потяните кий вниз, чтобы усилить удар.");
        var reset = StudioTheme.button("Новая партия", false);
        var trend = StudioTheme.button("Тренды", false);
        var events = StudioTheme.button("События", false);
        speed.addChangeListener(event -> updateSpeed());
        angle.addChangeListener(event -> refreshAim());
        shoot.addActionListener(event -> {
            try {
                angle.commitEdit();
                controller.shoot(currentAngle(), shotSpeed());
            } catch (ParseException error) {
                status.setText("Введите угол от −180 до 180°.");
            }
        });
        reset.addActionListener(event -> {
            angle.setValue(0.0);
            controller.reset();
        });
        trend.addActionListener(event -> new TrendWindow(this, controller).setVisible(true));
        events.addActionListener(event -> showEvents());
        var play = StudioTheme.panel(new BorderLayout(16, 0), StudioTheme.BACKGROUND);
        play.add(table, BorderLayout.CENTER);
        play.add(controls(reset, trend, events), BorderLayout.EAST);
        content.add(play, BorderLayout.CENTER);

        var footer = StudioTheme.panel(new BorderLayout(18, 0), StudioTheme.BACKGROUND);
        footer.setBorder(BorderFactory.createEmptyBorder(2, 1, 0, 1));
        footer.add(stateLabel, BorderLayout.WEST);
        footer.add(status, BorderLayout.CENTER);
        content.add(footer, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(shoot);

        SimulationController.Listener listener = state -> SwingUtilities.invokeLater(() -> display(state));
        controller.subscribe(listener);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                controller.unsubscribe(listener);
                controller.close();
            }
        });
        updateSpeed();
        display(shown);
        pack();
        setMinimumSize(new Dimension(820, 540));
        setLocationRelativeTo(null);
    }

    private JPanel header() {
        var title = StudioTheme.label("Бильярд", 42, Font.PLAIN, StudioTheme.TEXT);
        title.setFont(new Font("Georgia", Font.PLAIN, 42));
        var identity = StudioTheme.panel(new BorderLayout(), StudioTheme.BACKGROUND);
        identity.add(title, BorderLayout.CENTER);
        identity.add(StudioTheme.label("Цифровая модель", 13, Font.PLAIN, StudioTheme.MUTED), BorderLayout.SOUTH);
        var dashboard = StudioTheme.panel(new GridLayout(1, 3, 10, 0), StudioTheme.BACKGROUND);
        dashboard.add(stat("Забито", score));
        dashboard.add(stat("Удары", shots));
        dashboard.add(stat("Время", time));
        var header = StudioTheme.panel(new BorderLayout(24, 0), StudioTheme.BACKGROUND);
        header.add(identity, BorderLayout.WEST);
        header.add(dashboard, BorderLayout.EAST);
        return header;
    }

    private static JPanel stat(String caption, JLabel value) {
        var tile = StudioTheme.panel(new BorderLayout(0, 2), StudioTheme.SURFACE);
        tile.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(StudioTheme.BORDER),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        tile.setPreferredSize(new Dimension(118, 63));
        tile.add(StudioTheme.label(caption, 12, Font.PLAIN, StudioTheme.MUTED), BorderLayout.NORTH);
        tile.add(value, BorderLayout.CENTER);
        return tile;
    }

    private JPanel controls(JButton reset, JButton trend, JButton events) {
        var rail = StudioTheme.panel(new GridBagLayout(), StudioTheme.SURFACE);
        rail.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(StudioTheme.BORDER),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)));
        rail.setPreferredSize(new Dimension(246, 400));
        var field = StudioTheme.panel(new BorderLayout(0, 6), StudioTheme.SURFACE);
        field.add(StudioTheme.label("Угол удара, °", 13, Font.PLAIN, StudioTheme.MUTED), BorderLayout.NORTH);
        field.add(angle, BorderLayout.CENTER);
        var velocity = StudioTheme.panel(new BorderLayout(0, 2), StudioTheme.SURFACE);
        velocity.add(StudioTheme.label("Сила удара", 13, Font.PLAIN, StudioTheme.MUTED), BorderLayout.NORTH);
        velocity.add(speedLabel, BorderLayout.CENTER);
        velocity.add(StudioTheme.label("Потяните вниз", 12, Font.PLAIN, StudioTheme.MUTED), BorderLayout.SOUTH);
        var fields = StudioTheme.panel(new BorderLayout(0, 10), StudioTheme.SURFACE);
        fields.add(field, BorderLayout.NORTH);
        fields.add(velocity, BorderLayout.CENTER);
        var settings = StudioTheme.panel(new BorderLayout(10, 0), StudioTheme.SURFACE);
        settings.add(fields, BorderLayout.CENTER);
        settings.add(speed, BorderLayout.EAST);

        var tools = StudioTheme.panel(new GridLayout(1, 2, 8, 0), StudioTheme.SURFACE);
        tools.add(trend);
        tools.add(events);
        var constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = GridBagConstraints.RELATIVE;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.insets = new Insets(0, 0, 8, 0);
        rail.add(StudioTheme.label("Настройка удара", 19, Font.BOLD, StudioTheme.TEXT), constraints);
        rail.add(settings, constraints);
        rail.add(shoot, constraints);
        var gap = new GridBagConstraints();
        gap.gridx = 0;
        gap.gridy = GridBagConstraints.RELATIVE;
        gap.weighty = 1;
        rail.add(Box.createVerticalGlue(), gap);
        rail.add(reset, constraints);
        constraints.insets = new Insets(0, 0, 0, 0);
        rail.add(tools, constraints);
        return rail;
    }

    private double currentAngle() { return Math.toRadians(((Number) angle.getValue()).doubleValue()); }

    private double shotSpeed() { return speed.getValue() / 10.0; }

    private void refreshAim() { table.show(shown, currentAngle(), shotSpeed()); }

    private void updateSpeed() {
        speedLabel.setText(String.format(RUSSIAN, "%.1f м/с", shotSpeed()));
        refreshAim();
    }

    private void display(BilliardsModel.State state) {
        shown = state;
        refreshAim();
        shots.setText(String.valueOf(state.shots()));
        score.setText(state.scored() + " / 15");
        time.setText(String.format(RUSSIAN, "%.2f с", state.time()));
        boolean finished = state.scored() == 15 && !state.moving();
        shoot.setEnabled(!state.moving() && !finished);
        angle.setEnabled(shoot.isEnabled());
        speed.setEnabled(shoot.isEnabled());
        stateLabel.setForeground(state.moving() ? StudioTheme.GOLD : StudioTheme.MINT);
        stateLabel.setText(state.moving() ? "Шары движутся" : finished ? "Партия завершена" : "Готов к удару");
        status.setText(state.moving() ? "Следующий удар доступен после остановки."
                : finished ? "Все прицельные шары забиты." : "Перетаскивайте кий для прицела. Белый пунктир — биток, мятная линия — прицельный шар.");
    }

    private void showEvents() {
        var window = new JFrame("События модели");
        window.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        var list = new DefaultListModel<String>();
        var view = new JList<>(list);
        view.setBackground(StudioTheme.SURFACE);
        view.setForeground(StudioTheme.TEXT);
        view.setSelectionBackground(StudioTheme.BORDER);
        view.setSelectionForeground(StudioTheme.TEXT);
        view.setFont(StudioTheme.MONO);
        view.setFixedCellHeight(27);
        var contacts = StudioTheme.checkBox("Показывать столкновения шаров", true);
        var clear = StudioTheme.button("Очистить", false);
        clear.addActionListener(event -> list.clear());
        var body = StudioTheme.panel(new BorderLayout(0, 8), StudioTheme.BACKGROUND);
        body.setBorder(BorderFactory.createEmptyBorder(14, 16, 16, 16));
        window.setContentPane(body);
        var toolbar = StudioTheme.panel(new FlowLayout(FlowLayout.LEADING, 8, 2), StudioTheme.BACKGROUND);
        toolbar.add(contacts);
        toolbar.add(clear);
        window.add(toolbar, BorderLayout.NORTH);
        var log = new JScrollPane(view);
        StudioTheme.scroll(log);
        window.add(log, BorderLayout.CENTER);
        SimulationController.Listener listener = new SimulationController.Listener() {
            @Override
            public void onState(BilliardsModel.State state) {}

            @Override
            public void onEvent(BilliardsModel.Event event) {
                SwingUtilities.invokeLater(() -> {
                    if (!window.isDisplayable()) return;
                    if (event.kind() == BilliardsModel.Kind.BALL_CONTACT && !contacts.isSelected()) return;
                    if (list.size() == 500) list.remove(0);
                    list.addElement(String.format(RUSSIAN, "%7.3f с   %s", event.time(), describe(event)));
                    view.ensureIndexIsVisible(list.size() - 1);
                });
            }
        };
        controller.subscribe(listener);
        window.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) { controller.unsubscribe(listener); }
        });
        window.setSize(530, 370);
        window.setLocationRelativeTo(this);
        window.setVisible(true);
    }

    private static String describe(BilliardsModel.Event event) {
        String ball = event.ball() == 0 ? "биток" : "шар № " + event.ball();
        return switch (event.kind()) {
            case RESET -> "Новая партия";
            case SHOT -> "Удар по битку";
            case BALL_CONTACT -> "Столкновение — " + ball + " и шар № " + event.other();
            case CUSHION -> "Удар о борт — " + ball;
            case POCKET -> "Попадание в лузу № " + (event.other() + 1) + " — " + ball;
            case CUE_RETURNED -> "Биток возвращён на стол";
            case STOPPED -> "Шары остановились";
        };
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BilliardsApp().setVisible(true));
    }
}
