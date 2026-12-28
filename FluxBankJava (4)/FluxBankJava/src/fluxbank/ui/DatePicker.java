package fluxbank.ui;

import fluxbank.model.Date;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.Month;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;

/** A small calendar pop-up date picker, written in plain Swing. */
public class DatePicker extends JPanel {
    private final JTextField field = new JTextField(10);
    private final JButton button = new JButton("Pick...");
    private final JPopupMenu popup = new JPopupMenu();
    private Date date = Date.today();
    private YearMonth shown;

    public DatePicker() {
        super(new BorderLayout(4, 0));
        field.setEditable(false);
        add(field, BorderLayout.CENTER);
        add(button, BorderLayout.EAST);
        button.addActionListener(e -> {
            shown = YearMonth.of(date.getYear(), date.getMonth());
            drawCalendar();
            popup.show(this, 0, getHeight());
        });
        setDate(date);
    }

    public Date getDate() { return date; }

    public void setDate(Date value) {
        date = value;
        field.setText(value.toString());
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        button.setEnabled(enabled);
    }

    private void drawCalendar() {
        popup.removeAll();
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        JPanel header = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        JComboBox<String> month = new JComboBox<>();
        for (Month m : Month.values()) month.addItem(m.getDisplayName(TextStyle.SHORT, Locale.ENGLISH));
        month.setSelectedIndex(shown.getMonthValue() - 1);
        JSpinner year = new JSpinner(new SpinnerNumberModel(shown.getYear(), 1900, 2100, 1));
        year.setEditor(new JSpinner.NumberEditor(year, "#"));
        header.add(month);
        header.add(year);
        panel.add(header, BorderLayout.NORTH);

        JPanel days = new JPanel(new GridLayout(0, 7, 2, 2));
        panel.add(days, BorderLayout.CENTER);
        fillDays(days);

        // The month list is drawn inside the window, so choosing from it keeps the calendar open.
        month.addActionListener(e -> {
            shown = shown.withMonth(month.getSelectedIndex() + 1);
            fillDays(days);
        });
        year.addChangeListener(e -> {
            shown = shown.withYear((Integer) year.getValue());
            fillDays(days);
        });
        popup.add(panel);
        popup.pack();
    }

    private void fillDays(JPanel days) {
        days.removeAll();
        for (String d : new String[]{"Mo", "Tu", "We", "Th", "Fr", "Sa", "Su"}) {
            days.add(new JLabel(d, SwingConstants.CENTER));
        }
        LocalDate first = shown.atDay(1);
        for (int i = 1; i < first.getDayOfWeek().getValue(); i++) days.add(new JLabel());
        for (int d = 1; d <= shown.lengthOfMonth(); d++) {
            Date value = new Date(d, shown.getMonthValue(), shown.getYear());
            JButton b = new JButton(String.valueOf(d));
            b.setMargin(new Insets(2, 2, 2, 2));
            if (value.equals(date)) b.setFont(b.getFont().deriveFont(Font.BOLD));
            b.addActionListener(e -> {
                setDate(value);
                popup.setVisible(false);
            });
            days.add(b);
        }
        days.revalidate();
        days.repaint();
    }
}
