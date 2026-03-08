import ui.MainWindow;

import javax.swing.*;

/**
 * Application entry point.
 * Launches the main window on the Swing Event Dispatch Thread.
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainWindow window = new MainWindow();
            window.launch();
        });
    }
}