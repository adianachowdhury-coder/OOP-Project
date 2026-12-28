package fluxbank.ui;

import javax.swing.*;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;
import java.awt.*;
import java.util.Arrays;

/** The dark colour theme of the original FluxBank web pages. */
public final class Theme {
    static final Color BG = new Color(0x0f1117);
    static final Color PANEL = new Color(0x171a24);
    static final Color ALT = new Color(0x1d212e);
    static final Color BORDER = new Color(0x2a2f3e);
    static final Color FG = new Color(0xe6e8f0);
    static final Color MUTED = new Color(0x9096ac);
    static final Color ACCENT = new Color(0x7c6cf6);
    static final Color SUCCESS = new Color(0x34d399);
    static final Color WARNING = new Color(0xfbbf24);
    static final Color DANGER = new Color(0xf87171);

    private Theme() { }

    public static void install() {
        MetalLookAndFeel.setCurrentTheme(new DefaultMetalTheme() {
            private ColorUIResource c(Color color) { return new ColorUIResource(color); }
            private FontUIResource f() { return new FontUIResource("Segoe UI", Font.PLAIN, 13); }
            @Override protected ColorUIResource getPrimary1() { return c(ACCENT); }
            @Override protected ColorUIResource getPrimary2() { return c(ACCENT); }
            @Override protected ColorUIResource getPrimary3() { return c(new Color(0x5b4fd1)); }
            @Override protected ColorUIResource getSecondary1() { return c(BORDER); }
            @Override protected ColorUIResource getSecondary2() { return c(BORDER); }
            @Override protected ColorUIResource getSecondary3() { return c(BG); }
            @Override protected ColorUIResource getBlack() { return c(FG); }
            @Override protected ColorUIResource getWhite() { return c(ALT); }
            @Override public FontUIResource getControlTextFont() { return f(); }
            @Override public FontUIResource getSystemTextFont() { return f(); }
            @Override public FontUIResource getUserTextFont() { return f(); }
            @Override public FontUIResource getMenuTextFont() { return f(); }
        });
        try {
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (UnsupportedLookAndFeelException e) {
            return; // keep the default look
        }
        String[] backgrounds = {"Panel", "OptionPane", "RadioButton", "Label", "MenuBar", "Menu",
                "MenuItem", "PopupMenu", "Viewport", "ScrollPane"};
        for (String name : backgrounds) {
            UIManager.put(name + ".background", new ColorUIResource(PANEL));
            UIManager.put(name + ".foreground", new ColorUIResource(FG));
        }
        for (String name : new String[]{"TextField", "PasswordField", "FormattedTextField"}) {
            UIManager.put(name + ".background", new ColorUIResource(ALT));
            UIManager.put(name + ".inactiveBackground", new ColorUIResource(PANEL));
            UIManager.put(name + ".caretForeground", new ColorUIResource(FG));
            UIManager.put(name + ".border", BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER), BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        }
        UIManager.put("OptionPane.messageForeground", new ColorUIResource(FG));
        UIManager.put("ComboBox.background", new ColorUIResource(ALT));
        UIManager.put("ComboBox.foreground", new ColorUIResource(FG));
        UIManager.put("Table.background", new ColorUIResource(PANEL));
        UIManager.put("Table.foreground", new ColorUIResource(FG));
        UIManager.put("Table.gridColor", new ColorUIResource(BORDER));
        UIManager.put("TableHeader.background", new ColorUIResource(ALT));
        UIManager.put("TableHeader.foreground", new ColorUIResource(ACCENT));
        UIManager.put("TitledBorder.titleColor", new ColorUIResource(MUTED));
        // plain flat buttons instead of the Metal gradient
        UIManager.put("RadioButton.icon", new Icon() {
            @Override public int getIconWidth() { return 16; }
            @Override public int getIconHeight() { return 16; }
            @Override public void paintIcon(Component component, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(component.isEnabled() ? MUTED : BORDER);
                g2.drawOval(x + 1, y + 1, 13, 13);
                if (((AbstractButton) component).isSelected()) {
                    g2.setColor(ACCENT);
                    g2.fillOval(x + 4, y + 4, 8, 8);
                }
                g2.dispose();
            }
        });
        ColorUIResource flat = new ColorUIResource(ALT);
        for (String name : new String[]{"Button", "ToggleButton", "RadioButton", "CheckBox",
                "ScrollBar", "MenuBar"}) {
            // Metal reads five items: two ratios, then three colours
            UIManager.put(name + ".gradient", Arrays.asList(1f, 0f, flat, flat, flat));
        }
    }

    /** A flat coloured button. */
    static JButton style(JButton button, Color background) {
        button.setUI(new BasicButtonUI());
        button.setBackground(background);
        boolean light = background == SUCCESS || background == WARNING;
        button.setForeground(light ? BG : Color.WHITE);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(7, 16, 7, 16));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    static Color colourFor(String text) {
        if (text.startsWith("Add") || text.startsWith("Convert")) return SUCCESS;
        if (text.equals("Update")) return WARNING;
        if (text.equals("Delete")) return DANGER;
        if (text.equals("Clear")) return BORDER;
        return ACCENT;
    }
}
