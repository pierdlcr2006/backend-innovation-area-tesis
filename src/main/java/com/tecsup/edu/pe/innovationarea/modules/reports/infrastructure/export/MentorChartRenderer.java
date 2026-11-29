package com.tecsup.edu.pe.innovationarea.modules.reports.infrastructure.export;

import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.MentorReportCharts;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

final class MentorChartRenderer {
    static final int PAGE_SIZE = 10;
    private static final int WIDTH = 1020;
    private static final Color INK = new Color(30, 39, 63);
    private static final Color GREEN = new Color(48, 98, 74);
    private static final Color GRAY = new Color(145, 153, 163);
    private static final Color RUST = new Color(157, 71, 51);
    private static final Color RULE = new Color(218, 223, 229);

    enum Kind { WEEKS, HOURS, PROGRESS, DELIVERIES }

    record Item(String label, String detail, String project, long[] values) {}
    record Chart(Kind kind, String title, String sheet, List<String> headings, List<Item> items) {}

    List<Chart> charts(MentorReportCharts data) {
        return List.of(
                new Chart(Kind.WEEKS, "Sesiones por semana", "Sesiones por semana",
                        List.of("Semana desde (UTC)", "Realizadas", "Programadas"), data.weeks().stream()
                        .map(row -> new Item(row.monday().toString(), "", "", new long[]{row.done(), row.scheduled()})).toList()),
                new Chart(Kind.HOURS, "Horas de asesoría realizada", "Horas de asesoría",
                        List.of("Proyecto", "Minutos", "Horas"), data.hours().stream()
                        .map(row -> new Item(row.project(), "", "", new long[]{row.minutes()})).toList()),
                new Chart(Kind.PROGRESS, "Avance de hitos por proyecto", "Avance de hitos",
                        List.of("Proyecto", "Completados", "Pendientes sin vencer", "Vencidos"), data.progress().stream()
                        .map(row -> new Item(row.project(), "", "", new long[]{row.done(), row.pending(), row.overdue()})).toList()),
                new Chart(Kind.DELIVERIES, "Próximas entregas", "Próximas entregas",
                        List.of("Fecha límite", "Hito", "Proyecto"), data.deliveries().stream()
                        .map(row -> new Item(row.due().toString(), row.milestone(), row.project(), new long[0])).toList()));
    }

    BufferedImage render(Chart chart, int from) {
        var rows = chart.items().subList(from, Math.min(from + PAGE_SIZE, chart.items().size()));
        int height = chart.kind() == Kind.WEEKS ? 360 : Math.max(180, 96 + rows.size() * 49);
        var image = new BufferedImage(WIDTH, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, WIDTH, height);
            text(g, chart.title(), 32, 40, 29, true);
            g.setColor(RULE);
            g.drawLine(32, 55, WIDTH - 32, 55);
            if (rows.isEmpty()) {
                text(g, "Sin datos para esta gráfica", 32, 117, 22, false);
            } else {
                switch (chart.kind()) {
                    case WEEKS -> weeks(g, chart.items(), rows);
                    case HOURS -> hours(g, chart.items(), rows);
                    case PROGRESS -> progress(g, rows);
                    case DELIVERIES -> deliveries(g, rows);
                }
            }
            return image;
        } finally {
            g.dispose();
        }
    }

    private void weeks(Graphics2D g, List<Item> all, List<Item> rows) {
        long maximum = all.stream().mapToLong(row -> row.values()[0] + row.values()[1]).max().orElse(1);
        int slot = 940 / rows.size();
        int baseline = 262;
        g.setColor(RULE);
        g.drawLine(40, baseline, 980, baseline);
        for (int index = 0; index < rows.size(); index++) {
            Item row = rows.get(index);
            int center = 40 + slot * index + slot / 2;
            int done = length(row.values()[0], maximum, 152);
            int scheduled = length(row.values()[0] + row.values()[1], maximum, 152) - done;
            int width = Math.min(75, slot - 12);
            g.setColor(GREEN);
            g.fillRect(center - width / 2, baseline - done, width, done);
            g.setColor(GRAY);
            g.fillRect(center - width / 2, baseline - done - scheduled, width, scheduled);
            text(g, Long.toString(row.values()[0] + row.values()[1]), center - 10, baseline - done - scheduled - 7, 17, true);
            text(g, row.label(), center - 36, baseline + 22, 13, false);
        }
        legend(g, 40, 323, GREEN, "Realizadas");
        legend(g, 185, 323, GRAY, "Programadas");
    }

    private void hours(Graphics2D g, List<Item> all, List<Item> rows) {
        long maximum = all.stream().mapToLong(row -> row.values()[0]).max().orElse(1);
        NumberFormat decimals = NumberFormat.getNumberInstance(Locale.forLanguageTag("es-PE"));
        decimals.setMaximumFractionDigits(2);
        for (int index = 0; index < rows.size(); index++) {
            Item row = rows.get(index);
            int y = 89 + index * 49;
            text(g, row.label(), 32, y, 17, false, 355);
            int point = 401 + length(row.values()[0], maximum, 474);
            g.setColor(RULE);
            g.drawLine(401, y - 5, 875, y - 5);
            g.setColor(GREEN);
            g.drawLine(401, y - 5, point, y - 5);
            g.fillOval(point - 5, y - 10, 10, 10);
            text(g, decimals.format(row.values()[0] / 60.0) + " h", 900, y, 17, true);
        }
    }

    private void progress(Graphics2D g, List<Item> rows) {
        legend(g, 32, 79, GREEN, "Completados");
        legend(g, 185, 79, GRAY, "Pendientes sin vencer");
        legend(g, 405, 79, RUST, "Vencidos");
        Color[] palette = {GREEN, GRAY, RUST};
        for (int index = 0; index < rows.size(); index++) {
            Item row = rows.get(index);
            int y = 110 + index * 49;
            text(g, row.label(), 32, y, 17, false, 355);
            long total = row.values()[0] + row.values()[1] + row.values()[2];
            if (total == 0) {
                text(g, "Sin hitos", 401, y, 17, false);
                continue;
            }
            long cumulative = 0;
            int position = 401;
            for (int group = 0; group < palette.length; group++) {
                cumulative += row.values()[group];
                int end = 401 + length(cumulative, total, 474);
                g.setColor(palette[group]);
                g.fillRect(position, y - 13, end - position, 14);
                position = end;
            }
            text(g, row.values()[0] + " de " + total, 900, y, 17, true);
        }
    }

    private void deliveries(Graphics2D g, List<Item> rows) {
        g.setColor(RULE);
        g.drawLine(190, 82, 190, 82 + (rows.size() - 1) * 49);
        for (int index = 0; index < rows.size(); index++) {
            Item row = rows.get(index);
            int y = 88 + index * 49;
            text(g, row.label(), 32, y, 18, true);
            g.setColor(GREEN);
            g.fillOval(184, y - 12, 12, 12);
            text(g, row.detail(), 214, y - 3, 18, true, 760);
            text(g, row.project(), 214, y + 17, 15, false, 760);
        }
    }

    private int length(long value, long maximum, int width) {
        return maximum == 0 ? 0 : (int) Math.round((double) value / maximum * width);
    }

    private void legend(Graphics2D g, int x, int y, Color color, String label) {
        g.setColor(color);
        g.fillRect(x, y - 12, 13, 13);
        text(g, label, x + 20, y, 15, false);
    }

    private void text(Graphics2D g, String value, int x, int y, int size, boolean bold) {
        text(g, value, x, y, size, bold, WIDTH - x - 20);
    }

    private void text(Graphics2D g, String value, int x, int y, int size, boolean bold, int availableWidth) {
        g.setColor(INK);
        g.setFont(new Font(Font.SANS_SERIF, bold ? Font.BOLD : Font.PLAIN, size));
        var metrics = g.getFontMetrics();
        if (metrics.stringWidth(value) > availableWidth) {
            int end = value.length();
            do {
                end = value.offsetByCodePoints(end, -1);
            } while (end > 0 && metrics.stringWidth(value.substring(0, end) + "…") > availableWidth);
            value = value.substring(0, end) + "…";
        }
        g.drawString(value, x, y);
    }
}
