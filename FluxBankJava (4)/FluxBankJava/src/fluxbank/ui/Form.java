package fluxbank.ui;

import javax.swing.*;
import java.awt.*;

/** Base class of the screens shown in the main window. */
abstract class Form extends JPanel {
    Form() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
    }

    /** Reloads the data each time the form is opened. */
    abstract void refresh();
}
