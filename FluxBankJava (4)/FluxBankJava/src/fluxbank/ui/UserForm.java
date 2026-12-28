package fluxbank.ui;

import fluxbank.model.*;
import fluxbank.service.BankService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/** Form 1: customer and manager records. */
class UserForm extends Form {
    private final BankService bank;
    private final User manager;

    private final JTextField name = new JTextField(18);
    private final JTextField email = new JTextField(18);
    private final JPasswordField password = new JPasswordField(18);
    private final JTextField nationalId = new JTextField(18);
    private final JRadioButton customerButton = new JRadioButton("Customer", true);
    private final JRadioButton managerButton = new JRadioButton("Manager");
    private final DatePicker joinDate = new DatePicker();
    private final JComboBox<Branch> branch = new JComboBox<>(Branch.values());
    private final JComboBox<String> currency = new JComboBox<>();
    private final JTextField balance = new JTextField("0", 18);
    private final JComboBox<Country> country = new JComboBox<>();

    private final DefaultTableModel model = Ui.model("ID", "Name", "Email", "National ID", "Role",
            "Joined", "Account #", "Balance", "Currency", "Branch", "Country");
    private final JTable table = Ui.table(model);
    private User selected;

    UserForm(BankService bank, User manager) {
        this.bank = bank;
        this.manager = manager;

        for (Country c : Country.all()) country.addItem(c);
        country.addActionListener(e -> {
            Country c = (Country) country.getSelectedItem();
            if (c != null && c.getCurrencyCode() != null && bank.findCurrency(c.getCurrencyCode()) != null) {
                currency.setSelectedItem(c.getCurrencyCode());
            }
        });

        ButtonGroup roles = new ButtonGroup();
        roles.add(customerButton);
        roles.add(managerButton);
        JPanel rolePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        rolePanel.add(customerButton);
        rolePanel.add(managerButton);
        customerButton.addActionListener(e -> accountFields(true));
        managerButton.addActionListener(e -> accountFields(false));

        JPanel top = new JPanel(new BorderLayout());
        top.add(Ui.fields("User details",
                "Full name", name, "Email", email,
                "Password", password, "National ID", nationalId,
                "Role", rolePanel, "Join date", joinDate,
                "Branch", branch, "Base currency", currency,
                "Balance", balance, "Country", country), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(Ui.button("Add", this::addRecord));
        buttons.add(Ui.button("Update", this::updateRecord));
        buttons.add(Ui.button("Delete", this::deleteRecord));
        buttons.add(Ui.button("Clear", this::clear));
        buttons.add(new JLabel("Select a row to edit it. A blank password keeps the old one."));
        top.add(buttons, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) showSelected();
        });
    }

    @Override
    void refresh() {
        currency.removeAllItems();
        for (Currency c : bank.getCurrencies()) currency.addItem(c.getCode());
        model.setRowCount(0);
        for (User u : bank.getUsers()) {
            boolean c = u.isCustomer();
            model.addRow(new Object[]{u.getUserId(), u.getFullName(), u.getEmail(), u.getNationalId(),
                    u.getRole(), u.getJoinDate(), c ? u.getAccountNumber() : "-",
                    c ? Ui.money(u.getBalance()) : "-", c ? u.getBaseCurrency() : "-",
                    c ? u.getBranch() : "-", Country.byCode(u.getCountryCode())});
        }
        clear();
    }

    private void showSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        selected = bank.findUser((Integer) model.getValueAt(table.convertRowIndexToModel(row), 0));
        name.setText(selected.getFullName());
        email.setText(selected.getEmail());
        password.setText("");
        nationalId.setText(selected.getNationalId());
        (selected.isCustomer() ? customerButton : managerButton).setSelected(true);
        customerButton.setEnabled(false); // the role of an existing user is fixed
        managerButton.setEnabled(false);
        joinDate.setDate(selected.getJoinDate());
        accountFields(selected.isCustomer());
        country.setSelectedItem(Country.byCode(selected.getCountryCode())); // before currency, which it may change
        if (selected.isCustomer()) {
            branch.setSelectedItem(selected.getBranch());
            currency.setSelectedItem(selected.getBaseCurrency());
            balance.setText(selected.getBalance().toPlainString());
        }
    }

    private void accountFields(boolean on) {
        branch.setEnabled(on);
        currency.setEnabled(on);
        balance.setEnabled(on);
    }

    private void addRecord() {
        require(selected == null, "Press Clear before adding a new user.");
        String countryCode = selectedCountry();
        User added = bank.addUser(manager, name.getText(), email.getText(), new String(password.getPassword()),
                nationalId.getText(), customerButton.isSelected() ? Role.CUSTOMER : Role.MANAGER,
                joinDate.getDate(), (Branch) branch.getSelectedItem(),
                (String) currency.getSelectedItem(), balance.getText());
        bank.setCountry(added, countryCode);
        refresh();
    }

    private void updateRecord() {
        require(selected != null, "Select a user in the table first.");
        String countryCode = selectedCountry();
        bank.updateUser(manager, selected, name.getText(), email.getText(), new String(password.getPassword()),
                nationalId.getText(), joinDate.getDate(), (Branch) branch.getSelectedItem(),
                (String) currency.getSelectedItem(), balance.getText());
        bank.setCountry(selected, countryCode);
        refresh();
    }

    private String selectedCountry() {
        Country c = (Country) country.getSelectedItem();
        return c == null ? null : c.getCode();
    }

    private void deleteRecord() {
        require(selected != null, "Select a user in the table first.");
        if (!Ui.confirm(this, "Delete " + selected.getFullName() + " and all related conversions?")) return;
        bank.deleteUser(manager, selected);
        refresh();
    }

    private void clear() {
        selected = null;
        table.clearSelection();
        name.setText("");
        email.setText("");
        password.setText("");
        nationalId.setText("");
        balance.setText("0");
        customerButton.setEnabled(true);
        managerButton.setEnabled(true);
        customerButton.setSelected(true);
        joinDate.setDate(Date.today());
        if (currency.getItemCount() > 0) currency.setSelectedItem("USD");
        branch.setSelectedIndex(0);
        country.setSelectedIndex(-1);
        accountFields(true);
    }

    private static void require(boolean ok, String message) {
        if (!ok) throw new IllegalArgumentException(message);
    }
}
