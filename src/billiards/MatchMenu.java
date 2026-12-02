package billiards;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.function.Consumer;

final class MatchMenu extends JPanel {
    private final Consumer<LocalMatch.Setup> start;
    private CueSkin firstCue = CueSkin.CLASSIC;
    private CueSkin secondCue = CueSkin.CLASSIC;
    private TableSkin table = TableSkin.CLASSIC;

    MatchMenu(Consumer<LocalMatch.Setup> start) {
        super(new BorderLayout());
        this.start = start;
        setBackground(StudioTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(22, 24, 16, 24));
        showModes();
    }

    void showModes() {
        var solo = StudioTheme.button("Играть одному", true);
        solo.addActionListener(event -> start.accept(null));
        var duo = StudioTheme.button("Играть вдвоём", true);
        duo.addActionListener(event -> showSetup());
        var modes = StudioTheme.panel(new GridLayout(1, 2, 16, 0), StudioTheme.BACKGROUND);
        modes.add(card("Одиночная игра", "Тренируй удары и забивай все 15 шаров.",
                new TableGallery.TablePreview(TableSkin.CLASSIC), solo));
        modes.add(card("На двоих", "Один компьютер, общий стол и две группы шаров.",
                new TableGallery.TablePreview(table), duo));
        showPage(new BilliardsMark("Выбери режим игры", false), modes, null);
    }

    private void showSetup() {
        var first = StudioTheme.button(firstCue.toString(), false);
        first.getAccessibleContext().setAccessibleName("Выбор кия игрока 1");
        first.addActionListener(event -> showGallery(new CueGallery(firstCue, skin -> {
            firstCue = skin;
            showSetup();
        }, this::showSetup)));
        var second = StudioTheme.button(secondCue.toString(), false);
        second.getAccessibleContext().setAccessibleName("Выбор кия игрока 2");
        second.addActionListener(event -> showGallery(new CueGallery(secondCue, skin -> {
            secondCue = skin;
            showSetup();
        }, this::showSetup)));
        var commonTable = StudioTheme.button(table.toString(), false);
        commonTable.getAccessibleContext().setAccessibleName("Выбор общего стола");
        commonTable.addActionListener(event -> showGallery(new TableGallery(table, skin -> {
            table = skin;
            showSetup();
        }, this::showSetup)));

        var options = StudioTheme.panel(new GridLayout(1, 3, 14, 0), StudioTheme.BACKGROUND);
        options.add(card("Игрок 1", "Сплошные · № 1–7", new CueGallery.CuePreview(firstCue), first));
        options.add(card("Игрок 2", "Полосатые · № 9–15", new CueGallery.CuePreview(secondCue), second));
        options.add(card("Общий стол", "Оформление партии", new TableGallery.TablePreview(table), commonTable));

        var footer = StudioTheme.panel(new BorderLayout(14, 0), StudioTheme.BACKGROUND);
        var back = StudioTheme.button("Назад", false);
        back.addActionListener(event -> showModes());
        var play = StudioTheme.button("Начать партию", true);
        play.addActionListener(event -> start.accept(new LocalMatch.Setup(firstCue, secondCue, table)));
        footer.add(back, BorderLayout.WEST);
        footer.add(StudioTheme.label("Скины фиксируются до конца партии.", 13, Font.PLAIN, StudioTheme.MUTED));
        footer.add(play, BorderLayout.EAST);
        var heading = StudioTheme.panel(new BorderLayout(0, 5), StudioTheme.BACKGROUND);
        var title = StudioTheme.label("Игра вдвоём", 42, Font.PLAIN, StudioTheme.TEXT);
        title.setFont(new Font("Georgia", Font.PLAIN, 42));
        heading.add(title, BorderLayout.NORTH);
        heading.add(StudioTheme.label("Выбери кии игроков и общий стол", 15, Font.PLAIN, StudioTheme.MUTED),
                BorderLayout.SOUTH);
        showPage(heading, options, footer);
    }

    private void showGallery(SkinGallery<?> gallery) {
        gallery.backToSetup();
        replace(gallery);
        gallery.focusBack();
    }

    private void showPage(JPanel header, JPanel cards, JPanel footer) {
        var page = StudioTheme.panel(new BorderLayout(0, 19), StudioTheme.BACKGROUND);
        page.add(header, BorderLayout.NORTH);
        page.add(cards, BorderLayout.CENTER);
        if (footer != null) page.add(footer, BorderLayout.SOUTH);
        replace(page);
    }

    private void replace(JPanel page) {
        removeAll();
        add(page);
        revalidate();
        repaint();
    }

    private static JPanel card(String title, String subtitle, JPanel preview, JButton action) {
        var card = StudioTheme.panel(new BorderLayout(0, 14), StudioTheme.SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(StudioTheme.BORDER),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        var heading = StudioTheme.panel(new BorderLayout(0, 5), StudioTheme.SURFACE);
        heading.add(StudioTheme.label(title, 23, Font.BOLD, StudioTheme.TEXT), BorderLayout.NORTH);
        heading.add(StudioTheme.label(subtitle, 13, Font.PLAIN, StudioTheme.MUTED), BorderLayout.SOUTH);
        card.add(heading, BorderLayout.NORTH);
        card.add(preview, BorderLayout.CENTER);
        card.add(action, BorderLayout.SOUTH);
        return card;
    }
}
