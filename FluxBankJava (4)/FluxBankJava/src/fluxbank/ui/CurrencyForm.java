package fluxbank.ui;

import fluxbank.model.*;
import fluxbank.service.BankService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import fluxbank.service.RateClient;
import java.awt.*;
import java.util.stream.Collectors;

/** Form 2: currency and exchange rate records. */
class CurrencyForm extends Form {
    private final BankService bank;
    private final User manager;

    private final JTextField code = new JTextField(8);
    private final JTextField name = new JTextField(18);
    private final JTextField rate = new JTextField(12);
    private final DatePicker rateDate = new DatePicker();

    private final DefaultTableModel model = Ui.model("Code", "Name", "Units per 1 USD", "Rate date", "Countries using it");
    private final JTable table = Ui.table(model);
    private Currency selected;

    CurrencyForm(BankService bank, User manager) {
        this.bank = bank;
        this.manager = manager;

        JPanel top = new JPanel(new BorderLayout());
        top.add(Ui.fields("Currency details",
                "Code (3 letters)", code, "Name", name,
                "Units per 1 USD", rate, "Rate date", rateDate), BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(Ui.button("Add", this::addRecord));
        buttons.add(Ui.button("Update", this::updateRecord));
        buttons.add(Ui.button("Delete", this::deleteRecord));
        buttons.add(Ui.button("Clear", this::clear));
        buttons.add(Ui.button("Update All Rates (Online)", this::importRates));
        buttons.add(new JLabel("Rates By Exchange Rate API (exchangerate-api.com)"));
        top.add(buttons, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) showSelected();
        });
    }

    @Override
    void refresh() {
        model.setRowCount(0);
        for (Currency c : bank.getCurrencies()) {
            model.addRow(new Object[]{c.getCode(), c.getName(), c.getUnitsPerUsd().toPlainString(), c.getRateDate(), countries(c.getCode())});
        }
        clear();
    }

    private static String countries(String code) {
        return Country.all().stream().filter(c -> code.equals(c.getCurrencyCode()))
                .map(Country::getName).collect(Collectors.joining(", "));
    }

    private void importRates() {
        if (!Ui.confirm(this, "Download today's rates? This replaces rates you typed yourself.")) return;
        int added = bank.importRates(manager, RateClient.download());
        refresh();
        JOptionPane.showMessageDialog(this, "Rates updated. New currencies added: " + added);
    }

    private void showSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        selected = bank.findCurrency((String) model.getValueAt(table.convertRowIndexToModel(row), 0));
        code.setText(selected.getCode());
        code.setEditable(false);
        name.setText(selected.getName());
        rate.setText(selected.getUnitsPerUsd().toPlainString());
        rateDate.setDate(selected.getRateDate());
    }

    private void addRecord() {
        require(selected == null, "Press Clear before adding a new currency.");
        bank.addCurrency(manager, code.getText(), name.getText(), rate.getText(), rateDate.getDate());
        refresh();
    }

    private void updateRecord() {
        require(selected != null, "Select a currency in the table first.");
        bank.updateCurrency(manager, selected, name.getText(), rate.getText(), rateDate.getDate());
        refresh();
    }

    private void deleteRecord() {
        require(selected != null, "Select a currency in the table first.");
        if (!Ui.confirm(this, "Delete " + selected.getCode() + "?")) return;
        bank.deleteCurrency(manager, selected);
        refresh();
    }

    private void clear() {
        selected = null;
        table.clearSelection();
        code.setText("");
        code.setEditable(true);
        name.setText("");
        rate.setText("");
        rateDate.setDate(Date.today());
    }

    private static void require(boolean ok, String message) {
        if (!ok) throw new IllegalArgumentException(message);
    }
}
