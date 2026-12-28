package fluxbank.ui;

import fluxbank.service.BankService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Read-only list of manager actions. */
class AuditForm extends Form {
    private final BankService bank;
    private final DefaultTableModel model = Ui.model("Time", "Manager", "Action", "Details");

    AuditForm(BankService bank) {
        this.bank = bank;
        add(new JScrollPane(Ui.table(model)));
    }

    @Override
    void refresh() {
        model.setRowCount(0);
        for (String[] row : bank.auditEntries()) model.addRow(row);
    }
}
