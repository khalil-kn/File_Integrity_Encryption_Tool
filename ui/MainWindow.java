package ui;

import javax.swing.*;
import java.awt.*;

/**
 * Main application window. Acts as the root container for all UI panels.
 * Uses a JTabbedPane to separate the Hash and Encryption functionalities.
 */
public class MainWindow extends JFrame {

    private final JTabbedPane tabbedPane;
    private final HashPanel hashPanel;
    private final EncryptPanel encryptPanel;

    /**
     * Constructs and initializes the main application window.
     */
    public MainWindow() {
        super("File Integrity & Encryption Tool");

        this.hashPanel = new HashPanel();
        this.encryptPanel = new EncryptPanel();
        this.tabbedPane = new JTabbedPane();

        initUI();
    }

    /**
     * Configures window properties and assembles all UI components.
     */
    private void initUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setMinimumSize(new Dimension(700, 500));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        tabbedPane.addTab("Hash Verification", hashPanel);
        tabbedPane.addTab("Encryption / Decryption", encryptPanel);

        add(tabbedPane, BorderLayout.CENTER);
    }

    /**
     * Makes the window visible. Called from Main.java.
     */
    public void launch() {
        setVisible(true);
    }
}