package fluxbank;

import fluxbank.service.BankService;
import fluxbank.ui.MainFrame;
import fluxbank.ui.Theme;

import fluxbank.service.RateClient;

import javax.swing.*;
import java.nio.file.Paths;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            try {
                BankService bank = new BankService(Paths.get("data"));
                if (bank.getCurrencies().size() < 100) {
                    try {
                        bank.importRates(null, RateClient.download()); // first run: get all currencies
                    } catch (IllegalArgumentException | IllegalStateException e) {
                        JOptionPane.showMessageDialog(null, "Could not get all currencies yet. "
                                + "Connect to the internet and restart the app.");
                    }
                }
                MainFrame.start(bank);
            } catch (IllegalStateException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "FluxBank", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
