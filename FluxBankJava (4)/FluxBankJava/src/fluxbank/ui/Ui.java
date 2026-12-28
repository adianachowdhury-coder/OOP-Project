package fluxbank.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;

/** Small helpers shared by the forms. */
final class Ui {
    private Ui() { }

    static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    static JTable table(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        return table;
    }

    /** Lays out label and field pairs, two pairs on each row. */
    static JPanel fields(String title, Object... labelsAndFields) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 8, 4, 8);
        c.fill = GridBagConstraints.HORIZONTAL;
        for (int i = 0; i < labelsAndFields.length; i += 2) {
            int pair = i / 2;
            c.gridy = pair / 2;
            c.gridx = (pair % 2) * 2;
            c.weightx = 0;
            panel.add(new JLabel((String) labelsAndFields[i]), c);
            c.gridx++;
            c.weightx = 1;
            panel.add((Component) labelsAndFields[i + 1], c);
        }
        return panel;
    }

    static JButton button(String text, Runnable action) {
        JButton b = Theme.style(new JButton(text), Theme.colourFor(text));
        b.addActionListener(e -> run(b, action));
        return b;
    }

    /** Runs an action and shows any problem in a dialog instead of failing silently. */
    static void run(Component parent, Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(parent), e.getMessage(),
                    "Please check", JOptionPane.WARNING_MESSAGE);
        }
    }

    static boolean confirm(Component parent, String question) {
        return JOptionPane.showConfirmDialog(parent, question, "Confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    static String money(BigDecimal value) { return String.format("%,.2f", value); }
}
