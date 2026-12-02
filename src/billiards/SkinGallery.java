package billiards;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import java.util.function.Consumer;

class SkinGallery<T> extends JPanel {
    record Option<T>(T skin, String detail, Color accent, JPanel preview) {}

    private final JButton back = StudioTheme.button("К столу", false);

    SkinGallery(String title, String kind, List<Option<T>> options, T selected, Consumer<T> choose, Runnable returnToTable) {
        super(new BorderLayout(0, 18));
        setBackground(StudioTheme.BACKGROUND);
        var header = StudioTheme.panel(new BorderLayout(14, 0), StudioTheme.BACKGROUND);
        header.add(StudioTheme.label(title, 28, Font.BOLD, StudioTheme.TEXT), BorderLayout.WEST);
        back.addActionListener(event -> returnToTable.run());
        header.add(back, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);
        var cards = StudioTheme.panel(new GridLayout(1, options.size(), 12, 0), StudioTheme.BACKGROUND);
        for (var option : options) cards.add(card(kind, option, option.skin().equals(selected), choose));
        add(cards, BorderLayout.CENTER);
    }

    void focusBack() { back.requestFocusInWindow(); }

    void backToSetup() { back.setText("К настройке игры"); }

    private JPanel card(String kind, Option<T> option, boolean selected, Consumer<T> choose) {
        var card = StudioTheme.panel(new BorderLayout(0, 12), StudioTheme.SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(selected ? option.accent() : StudioTheme.BORDER),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        var details = StudioTheme.panel(new BorderLayout(0, 4), StudioTheme.SURFACE);
        details.add(StudioTheme.label(option.skin().toString(), 20, Font.BOLD, StudioTheme.TEXT), BorderLayout.NORTH);
        details.add(StudioTheme.label("<html>" + option.detail() + "</html>", 12, Font.PLAIN, StudioTheme.MUTED),
                BorderLayout.CENTER);
        card.add(details, BorderLayout.NORTH);
        card.add(option.preview(), BorderLayout.CENTER);
        var button = StudioTheme.button(selected ? "Выбран" : "Выбрать", !selected);
        button.setEnabled(!selected);
        button.getAccessibleContext().setAccessibleName("Выбрать " + kind + " «" + option.skin() + "»");
        button.addActionListener(event -> choose.accept(option.skin()));
        card.add(button, BorderLayout.SOUTH);
        return card;
    }
}
