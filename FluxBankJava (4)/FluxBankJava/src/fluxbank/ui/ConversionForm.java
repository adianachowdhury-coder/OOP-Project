package fluxbank.ui;

import fluxbank.model.*;
import fluxbank.service.BankService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/** Form 3: conversion records. A customer sees only his or her own account. */
class ConversionForm extends Form {
    private final BankService bank;
    private final User current;

    private final JComboBox<User> customer = new JComboBox<>();
    private final JComboBox<Currency> target = new JComboBox<>();
    private final JTextField amount = new JTextField(12);
    private final DatePicker date = new DatePicker();
    private final JPanel account = new JPanel(new GridLayout(2, 3, 8, 8));

    private final DefaultTableModel model = Ui.model("ID", "Customer", "Account #", "From", "To",
            "Amount", "Converted", "Rate used", "Date");

    ConversionForm(BankService bank, User current) {
        this.bank = bank;
        this.current = current;

        account.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        customer.setEnabled(!current.isCustomer());
        date.setEnabled(!current.isCustomer()); // customers always convert with today's date

        JPanel top = new JPanel(new BorderLayout());
        top.add(account, BorderLayout.NORTH);
        top.add(Ui.fields("New conversion",
                "Customer", customer, "Target currency", target,
                "Amount (base currency)", amount, "Date", date), BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(Ui.button("Convert & Save", this::convert));
        top.add(buttons, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(Ui.table(model)), BorderLayout.CENTER);
        customer.addActionListener(e -> showAccount());
    }

    @Override
    void refresh() {
        User keep = (User) customer.getSelectedItem();
        customer.removeAllItems();
        for (User u : bank.getUsers()) {
            if (u.isCustomer() && (!current.isCustomer() || u.getUserId() == current.getUserId())) {
                customer.addItem(u);
            }
        }
        if (keep != null) customer.setSelectedItem(keep);
        target.removeAllItems();
        for (Currency c : bank.getCurrencies()) target.addItem(c);
        date.setDate(Date.today());
        amount.setText("");
        showAccount();
        fillTable();
    }

    /** Account overview cards, like the web dashboard. */
    private void showAccount() {
        account.removeAll();
        User u = (User) customer.getSelectedItem();
        if (u != null) {
            card("FULL NAME", u.getFullName(), Theme.FG);
            card("NATIONAL ID", u.getNationalId(), Theme.FG);
            card("ACCOUNT NUMBER", u.getAccountNumber(), Theme.FG);
            card("PRIMARY BALANCE", Ui.money(u.getBalance()) + " " + u.getBaseCurrency(), Theme.SUCCESS);
            card("BASE CURRENCY", u.getBaseCurrency(), Theme.FG);
            card("BRANCH", u.getBranch().getBranchName() + " (" + u.getBranch().getCountry() + ")", Theme.FG);
        }
        account.revalidate();
        account.repaint();
    }

    private void card(String label, String value, Color colour) {
        JPanel card = new JPanel(new GridLayout(2, 1));
        card.setBackground(Theme.ALT);
        card.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        JLabel title = new JLabel(label);
        title.setForeground(Theme.MUTED);
        title.setFont(title.getFont().deriveFont(11f));
        JLabel text = new JLabel(value);
        text.setForeground(colour);
        text.setFont(text.getFont().deriveFont(Font.BOLD, 15f));
        card.add(title);
        card.add(text);
        account.add(card);
    }

    private void fillTable() {
        model.setRowCount(0);
        for (int i = bank.getConversions().size() - 1; i >= 0; i--) { // newest first
            Conversion c = bank.getConversions().get(i);
            if (current.isCustomer() && c.getUserId() != current.getUserId()) continue;
            User u = bank.findUser(c.getUserId());
            if (u == null) continue;
            model.addRow(new Object[]{c.getConversionId(), u.getFullName(), u.getAccountNumber(),
                    c.getSourceCode(), c.getTargetCode(), Ui.money(c.getSourceAmount()),
                    Ui.money(c.getConvertedAmount()), c.getRateUsed().toPlainString(), c.getDate()});
        }
    }

    private void convert() {
        Currency to = (Currency) target.getSelectedItem();
        Conversion c = bank.convert((User) customer.getSelectedItem(), to == null ? "" : to.getCode(),
                amount.getText(), date.getDate());
        refresh();
        JOptionPane.showMessageDialog(this, "Converted " + Ui.money(c.getSourceAmount()) + " " + c.getSourceCode()
                + " to " + Ui.money(c.getConvertedAmount()) + " " + c.getTargetCode() + ".");
    }
}
