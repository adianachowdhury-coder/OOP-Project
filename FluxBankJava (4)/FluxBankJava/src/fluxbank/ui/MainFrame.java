package fluxbank.ui;

import fluxbank.model.User;
import fluxbank.service.BankService;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

/** Main window. The menu bar switches between the forms. */
public class MainFrame extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Map<String, Form> forms = new LinkedHashMap<>();
    private final JLabel heading = new JLabel();
    private final Map<String, JButton> tabs = new LinkedHashMap<>();

    private MainFrame(BankService bank, User user) {
        super("FluxBank - " + user.getFullName() + " (" + user.getRole() + ")");
        if (!user.isCustomer()) {
            forms.put("User Records", new UserForm(bank, user));
            forms.put("Currency Records", new CurrencyForm(bank, user));
        }
        forms.put("Conversion Records", new ConversionForm(bank, user));
        if (!user.isCustomer()) forms.put("Audit Log", new AuditForm(bank));
        forms.forEach((name, form) -> content.add(form, name));

        JMenuBar bar = new JMenuBar();
        JMenu menu = new JMenu("Forms");
        menu.setMnemonic('F');
        forms.keySet().forEach(name -> {
            JMenuItem item = new JMenuItem(name);
            item.addActionListener(e -> open(name));
            menu.add(item);
        });
        JMenu accountMenu = new JMenu("Account");
        accountMenu.setMnemonic('A');
        JMenuItem logout = new JMenuItem("Logout");
        logout.addActionListener(e -> {
            dispose();
            SwingUtilities.invokeLater(() -> start(bank));
        });
        JMenuItem exit = new JMenuItem("Exit");
        exit.addActionListener(e -> dispose());
        accountMenu.add(logout);
        accountMenu.add(exit);
        bar.add(menu);
        bar.add(accountMenu);
        setJMenuBar(bar);

        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 18f));
        heading.setBorder(BorderFactory.createEmptyBorder(10, 14, 0, 14));
        JLabel brand = new JLabel("<html><b style='font-size:15px'>FluxBank</b>&nbsp; "
                + "<font color='#7c6cf6'>secure banking</font></html>");
        JPanel chip = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        JLabel who = new JLabel(user.getFullName() + "  \u00b7  " + user.getRole());
        who.setForeground(Theme.MUTED);
        JButton signOut = Theme.style(new JButton("Logout"), Theme.BORDER);
        signOut.addActionListener(e -> logout.doClick());
        chip.add(who);
        chip.add(signOut);
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 8));
        topBar.add(brand, BorderLayout.WEST);
        topBar.add(chip, BorderLayout.EAST);

        JPanel tabRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        tabRow.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        forms.keySet().forEach(name -> {
            JButton tab = Theme.style(new JButton(name), Theme.BORDER);
            tab.addActionListener(e -> open(name));
            tabs.put(name, tab);
            tabRow.add(tab);
        });
        JPanel north = new JPanel(new GridLayout(0, 1, 0, 4));
        north.add(topBar);
        north.add(tabRow);
        north.add(heading);
        add(north, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1100, 740);
        setMinimumSize(new Dimension(900, 660));
        setLocationRelativeTo(null);
        open(forms.keySet().iterator().next());
    }

    private void open(String name) {
        Ui.run(this, () -> forms.get(name).refresh());
        heading.setText(name);
        tabs.forEach((key, tab) -> tab.setBackground(key.equals(name) ? Theme.ACCENT : Theme.BORDER));
        cards.show(content, name);
    }

    public static void start(BankService bank) {
        User user = new LoginDialog(bank).ask();
        if (user != null) new MainFrame(bank, user).setVisible(true);
    }
}
