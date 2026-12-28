package fluxbank.ui;

import fluxbank.model.Role;
import fluxbank.model.User;
import fluxbank.service.BankService;

import javax.swing.*;
import java.awt.*;

class LoginDialog extends JDialog {
    private User user;

    LoginDialog(BankService bank) {
        super((Frame) null, "FluxBank - Sign in", true);
        JRadioButton customer = new JRadioButton("Customer", true);
        JRadioButton manager = new JRadioButton("Manager");
        ButtonGroup group = new ButtonGroup();
        group.add(customer);
        group.add(manager);
        JPanel roles = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        roles.add(customer);
        roles.add(manager);
        JTextField email = new JTextField(20);
        JPasswordField password = new JPasswordField(20);

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 4));
        form.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        JLabel title = new JLabel("FluxBank", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        form.add(title);
        form.add(roles);
        form.add(new JLabel("Email"));
        form.add(email);
        form.add(new JLabel("Password"));
        form.add(password);
        JButton signIn = Ui.button("Sign In", () -> {
            user = bank.login(email.getText(), new String(password.getPassword()),
                    customer.isSelected() ? Role.CUSTOMER : Role.MANAGER);
            dispose();
        });
        form.add(signIn);
        JLabel hint = new JLabel("<html><center>Demo: manager@bank.com or jordan.lee@email.com<br>"
                + "Password: Password123!</center></html>", SwingConstants.CENTER);
        hint.setFont(hint.getFont().deriveFont(11f));
        add(form, BorderLayout.CENTER);
        add(hint, BorderLayout.SOUTH);
        hint.setBorder(BorderFactory.createEmptyBorder(0, 8, 12, 8));

        getRootPane().setDefaultButton(signIn);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    /** Waits for the dialog; returns null if it was closed without signing in. */
    User ask() {
        setVisible(true);
        return user;
    }
}
