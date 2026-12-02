package billiards;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.text.ParseException;
import java.util.Locale;

public final class BilliardsApp extends JFrame {
    private static final Locale RUSSIAN = Locale.forLanguageTag("ru-RU");
    private final SimulationController controller = new SimulationController();
    private final JSpinner angle = new JSpinner(new SpinnerNumberModel(0.0, -180.0, 180.0, 1.0));
    private final JSlider speed = new JSlider(1, 45, 32);
    private final JLabel speedLabel = new JLabel();
    private final JLabel shots = new JLabel();
    private final JLabel score = new JLabel();
    private final JLabel time = new JLabel();
    private final JLabel status = new JLabel();
    private final JButton shoot = new JButton("Удар");
    private final TablePanel table = new TablePanel(controller.latest(),
            radians -> angle.setValue(Math.toDegrees(radians)));
    private BilliardsModel.State shown = controller.latest();

    private BilliardsApp() {
        super("Бильярд — цифровая модель");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JPanel content = new JPanel(new BorderLayout(0, 9));
        content.setBorder(BorderFactory.createEmptyBorder(14, 16, 12, 16));
        content.setBackground(new Color(0xecf2ee));
        setContentPane(content);

        var heading = new JLabel("Бильярд");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 28f));
        heading.setForeground(new Color(0x163a30));
        var counters = flow(FlowLayout.RIGHT);
        counters.add(score);
        counters.add(shots);
        counters.add(time);
        var top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(heading, BorderLayout.WEST);
        top.add(counters, BorderLayout.EAST);
        content.add(top, BorderLayout.NORTH);
        content.add(table, BorderLayout.CENTER);

        var controls = flow(FlowLayout.LEFT);
        controls.add(new JLabel("Угол, °"));
        angle.setEditor(new JSpinner.NumberEditor(angle, "0.##"));
        angle.setPreferredSize(new Dimension(75, 27));
        controls.add(angle);
        controls.add(speedLabel);
        speed.setOpaque(false);
        speed.setPreferredSize(new Dimension(135, 25));
        controls.add(speed);
        controls.add(shoot);
        var reset = new JButton("Новая партия");
        var trend = new JButton("Тренды");
        var events = new JButton("События");
        controls.add(reset);
        controls.add(trend);
        controls.add(events);
        speed.addChangeListener(event -> updateSpeed());
        angle.addChangeListener(event -> table.show(shown, currentAngle()));
        shoot.addActionListener(event -> {
            try {
                angle.commitEdit();
                controller.shoot(currentAngle(), speed.getValue() / 10.0);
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
        var bottom = new JPanel(new GridLayout(2, 1));
        bottom.setOpaque(false);
        bottom.add(controls);
        var hintRow = flow(FlowLayout.LEFT);
        hintRow.add(status);
        bottom.add(hintRow);
        content.add(bottom, BorderLayout.SOUTH);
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
        setMinimumSize(new Dimension(800, 470));
        setLocationRelativeTo(null);
    }

    private static JPanel flow(int align) {
        JPanel panel = new JPanel(new FlowLayout(align, 10, 2));
        panel.setOpaque(false);
        return panel;
    }

    private double currentAngle() { return Math.toRadians(((Number) angle.getValue()).doubleValue()); }

    private void updateSpeed() {
        speedLabel.setText(String.format(RUSSIAN, "Скорость %.1f м/с", speed.getValue() / 10.0));
    }

    private void display(BilliardsModel.State state) {
        shown = state;
        table.show(state, currentAngle());
        shots.setText("Удары  " + state.shots());
        score.setText("Забито  " + state.scored() + " / 15");
        time.setText(String.format(RUSSIAN, "Время  %.2f с", state.time()));
        boolean finished = state.scored() == 15 && !state.moving();
        shoot.setEnabled(!state.moving() && !finished);
        angle.setEnabled(shoot.isEnabled());
        speed.setEnabled(shoot.isEnabled());
        status.setText(state.moving() ? "Шары движутся."
                : finished ? "Все прицельные шары забиты." : "Щёлкните по столу, чтобы прицелиться, или введите угол.");
    }

    private void showEvents() {
        var window = new JFrame("События модели");
        window.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        var list = new DefaultListModel<String>();
        var view = new JList<>(list);
        var contacts = new JCheckBox("Показывать столкновения шаров", true);
        var clear = new JButton("Очистить");
        clear.addActionListener(event -> list.clear());
        var toolbar = flow(FlowLayout.LEFT);
        toolbar.add(contacts);
        toolbar.add(clear);
        window.add(toolbar, BorderLayout.NORTH);
        window.add(new JScrollPane(view), BorderLayout.CENTER);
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
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ignored) {
                // Swing's default look and feel is available on every supported JDK.
            }
            new BilliardsApp().setVisible(true);
        });
    }
}
