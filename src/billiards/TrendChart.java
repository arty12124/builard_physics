package billiards;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.util.List;
import java.util.Locale;
import java.util.function.DoubleConsumer;

final class TrendChart extends JPanel {
    private static final Locale RUSSIAN = Locale.forLanguageTag("ru-RU");
    private static final Color PLOT = new Color(0x111d18);
    private static final Color GRID = new Color(0x293a31);
    private final Trends.Metric metric;
    private final Color accent;
    private List<Trends.Sample> samples = List.of();
    private double start;
    private double end = .1;
    private double cursor = Double.NaN;
    private double maximum = 1;

    TrendChart(Trends.Metric metric, DoubleConsumer timeChanged) {
        this.metric = metric;
        accent = accent(metric);
        setOpaque(false);
        setPreferredSize(new Dimension(535, 216));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 216));
        setAlignmentX(LEFT_ALIGNMENT);
        getAccessibleContext().setAccessibleName(metric.title + ", " + metric.unit);
        var pointer = new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent event) {
                var area = plot();
                timeChanged.accept(area.contains(event.getPoint())
                        ? start + (end - start) * (event.getX() - area.x) / area.width : Double.NaN);
            }

            @Override public void mouseExited(MouseEvent event) { timeChanged.accept(Double.NaN); }
        };
        addMouseMotionListener(pointer);
        addMouseListener(pointer);
    }

    static Color accent(Trends.Metric metric) {
        return switch (metric) {
            case SPEED -> StudioTheme.MINT;
            case ENERGY -> StudioTheme.GOLD;
            case X -> new Color(0x95c4ea);
            case Y -> new Color(0xcbabe8);
            case SCORED -> new Color(0xeea799);
        };
    }

    void setSamples(List<Trends.Sample> samples) {
        this.samples = samples;
        double peak = samples.stream().mapToDouble(Trends.Sample::value).max().orElse(0);
        maximum = switch (metric) {
            case X -> BilliardsModel.WIDTH;
            case Y -> BilliardsModel.HEIGHT;
            case SCORED -> Math.max(4, Math.ceil(peak / 4) * 4);
            default -> Math.max(.2, Math.ceil(peak * 5) / 5);
        };
        if (!Double.isFinite(maximum)) maximum = Math.max(1, peak);
    }

    void setRange(double start, double end) {
        this.start = start;
        this.end = end;
        setCursorTime(Double.NaN);
    }

    void setCursorTime(double time) {
        cursor = time;
        repaint();
    }

    private Rectangle plot() {
        return new Rectangle(56, 52, Math.max(1, getWidth() - 80), Math.max(1, getHeight() - 89));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        var g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(StudioTheme.SURFACE);
        g.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
        g.setColor(StudioTheme.BORDER);
        g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
        g.setColor(accent);
        g.fillOval(16, 21, 8, 8);
        g.setFont(StudioTheme.BODY.deriveFont(Font.BOLD, 16f));
        g.setColor(StudioTheme.TEXT);
        g.drawString(metric.title + " · " + metric.unit, 33, 30);
        if (samples.isEmpty()) {
            g.setColor(StudioTheme.MUTED);
            g.setFont(StudioTheme.BODY);
            g.drawString("В этой записи нет такого параметра.", 17, 70);
        } else {
            var area = plot();
            drawGrid(g, area);
            drawSeries(g, area);
            if (Double.isFinite(cursor) && cursor >= start && cursor <= end) drawCursor(g, area);
        }
        g.dispose();
    }

    private void drawGrid(Graphics2D g, Rectangle area) {
        int bottom = area.y + area.height;
        g.setColor(PLOT);
        g.fillRect(area.x, area.y, area.width, area.height);
        g.setFont(StudioTheme.MONO.deriveFont(11f));
        for (int i = 0; i <= 4; i++) {
            int x = area.x + area.width * i / 4;
            int y = area.y + area.height * i / 4;
            g.setColor(GRID);
            g.drawLine(area.x, y, area.x + area.width, y);
            g.drawLine(x, area.y, x, bottom);
            g.setColor(StudioTheme.MUTED);
            double mark = maximum * ((4 - i) / 4.0);
            String value = format(mark, metric == Trends.Metric.SCORED ? 0 : 2);
            g.drawString(value, area.x - g.getFontMetrics().stringWidth(value) - 9, y + 4);
            String seconds = format(start + (end - start) * (i / 4.0), end - start < 2 ? 2 : 1) + " с";
            g.drawString(seconds, x - g.getFontMetrics().stringWidth(seconds) / 2, bottom + 20);
        }
    }

    private void drawSeries(Graphics2D g, Rectangle area) {
        int first = Math.max(0, lowerBound(start) - 1);
        int last = Math.min(samples.size() - 1, lowerBound(end));
        var line = new Path2D.Double();
        for (int i = first; i <= last; i++) {
            var sample = samples.get(i);
            double x = x(area, sample.time());
            double y = y(area, sample.value());
            if (i == first) {
                line.moveTo(x, y);
            } else {
                if (metric == Trends.Metric.SCORED) line.lineTo(x, y(area, samples.get(i - 1).value()));
                line.lineTo(x, y);
            }
        }
        var plot = (Graphics2D) g.create();
        plot.clipRect(area.x, area.y - 2, area.width + 1, area.height + 4);
        if (first == last) {
            var sample = samples.get(first);
            plot.setColor(accent);
            plot.fillOval(x(area, sample.time()) - 3, y(area, sample.value()) - 3, 6, 6);
        } else {
            int bottom = area.y + area.height;
            var fill = (Path2D) line.clone();
            fill.lineTo(x(area, samples.get(last).time()), bottom);
            fill.lineTo(x(area, samples.get(first).time()), bottom);
            fill.closePath();
            plot.setPaint(new GradientPaint(0, area.y, tint(67), 0, bottom, tint(10)));
            plot.fill(fill);
            plot.setColor(accent);
            plot.setStroke(new BasicStroke(2.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            plot.draw(line);
        }
        plot.dispose();
    }

    private void drawCursor(Graphics2D g, Rectangle area) {
        int after = lowerBound(cursor);
        int index = Math.min(after, samples.size() - 1);
        if (after > 0 && cursor - samples.get(after - 1).time() < samples.get(index).time() - cursor) index--;
        var point = samples.get(index);
        int x = x(area, cursor);
        g.setColor(tint(155));
        g.drawLine(x, area.y, x, area.y + area.height);
        if (point.time() >= start && point.time() <= end) {
            g.setColor(accent);
            g.fillOval(x(area, point.time()) - 4, y(area, point.value()) - 4, 8, 8);
        }
        String readout = format(point.time(), 2) + " с  ·  "
                + format(point.value(), metric == Trends.Metric.SCORED ? 0 : 2) + " " + metric.unit;
        g.setFont(StudioTheme.MONO.deriveFont(Font.BOLD, 12f));
        int width = g.getFontMetrics().stringWidth(readout);
        int left = getWidth() - width - 26;
        g.setColor(PLOT);
        g.fillRoundRect(left, 13, width + 14, 24, 10, 10);
        g.setColor(accent);
        g.drawString(readout, left + 7, 29);
    }

    private int x(Rectangle area, double time) {
        double fraction = Math.clamp((time - start) / (end - start), -8, 9);
        return area.x + (int) Math.round(area.width * fraction);
    }

    private int y(Rectangle area, double value) {
        return area.y + area.height - (int) Math.round(area.height * Math.clamp(value / maximum, 0, 1));
    }

    private int lowerBound(double time) {
        int low = 0;
        int high = samples.size();
        while (low < high) {
            int mid = (low + high) / 2;
            if (samples.get(mid).time() < time) low = mid + 1;
            else high = mid;
        }
        return low;
    }

    private Color tint(int alpha) { return new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), alpha); }

    static String format(double number, int precision) {
        if (Math.abs(number) >= 100_000) return String.format(RUSSIAN, "%.2g", number);
        return String.format(RUSSIAN, "%." + precision + "f", number);
    }
}
