package ui;

import service.EncryptionService;
import model.EncryptionResult;

import javax.swing.*;
import java.awt.*;

/**
 * UI panel for file encryption and decryption operations.
 * Allows users to select a file, enter a password, and encrypt or decrypt it.
 */
public class EncryptPanel extends JPanel {

    private final EncryptionService encryptionService;

    private JTextField filePathField;
    private JPasswordField passwordField;
    private JTextArea resultArea;

    public EncryptPanel() {
        this.encryptionService = new EncryptionService();
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(buildTopPanel(), BorderLayout.NORTH);
        add(buildResultArea(), BorderLayout.CENTER);
        add(buildButtonPanel(), BorderLayout.SOUTH);
    }

    private JPanel buildTopPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0 — file path
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        panel.add(new JLabel("File:"), gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        filePathField = new JTextField();
        filePathField.setEditable(false);
        panel.add(filePathField, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        JButton browseButton = new JButton("Browse");
        browseButton.addActionListener(e -> browseFile());
        panel.add(browseButton, gbc);

        // Row 1 — password
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        panel.add(new JLabel("Password:"), gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        passwordField = new JPasswordField();
        panel.add(passwordField, gbc);

        // Row 2 — password warning
        gbc.gridx = 1; gbc.gridy = 2;
        JLabel warningLabel = new JLabel("⚠ If you lose your password, the file cannot be recovered.");
        warningLabel.setForeground(new Color(200, 100, 0));
        warningLabel.setFont(new Font("SansSerif", Font.ITALIC, 11));
        panel.add(warningLabel, gbc);

        return panel;
    }

    private JScrollPane buildResultArea() {
        resultArea = new JTextArea();
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        resultArea.setBackground(new Color(30, 30, 30));
        resultArea.setForeground(new Color(200, 255, 200));
        return new JScrollPane(resultArea);
    }

    private JPanel buildButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton encryptButton = new JButton("Encrypt File");
        JButton decryptButton = new JButton("Decrypt File");
        JButton clearButton   = new JButton("Clear");

        encryptButton.addActionListener(e -> handleEncrypt());
        decryptButton.addActionListener(e -> handleDecrypt());
        clearButton.addActionListener(e -> clearFields());

        panel.add(encryptButton);
        panel.add(decryptButton);
        panel.add(clearButton);

        return panel;
    }

    private void browseFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select a File");
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            filePathField.setText(chooser.getSelectedFile().getAbsolutePath());
            resultArea.setText("");
        }
    }

    private void handleEncrypt() {
        String filePath = filePathField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (filePath.isEmpty()) {
            showError("Please select a file first.");
            return;
        }
        if (password.isEmpty()) {
            showError("Please enter a password.");
            return;
        }

        EncryptionResult result = encryptionService.encryptFile(filePath, password);
        displayResult(result);
    }

    private void handleDecrypt() {
        String filePath = filePathField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (filePath.isEmpty()) {
            showError("Please select a file first.");
            return;
        }
        if (password.isEmpty()) {
            showError("Please enter a password.");
            return;
        }

        EncryptionResult result = encryptionService.decryptFile(filePath, password);
        displayResult(result);
    }

    private void displayResult(EncryptionResult result) {
        if (result.isSuccess()) {
            resultArea.setText("✔ " + result.getMessage() + "\n\nOutput: " + result.getOutputPath());
        } else {
            resultArea.setText("✘ " + result.getMessage());
        }
    }

    private void clearFields() {
        filePathField.setText("");
        passwordField.setText("");
        resultArea.setText("");
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}