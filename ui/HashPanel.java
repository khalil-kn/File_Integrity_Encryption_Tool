package ui;

import service.IntegrityService;
import model.FileRecord;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.util.Map;

/**
 * UI panel for file hash computation and integrity verification.
 * Allows users to select a file, compute its hashes, and verify against a saved baseline.
 */
public class HashPanel extends JPanel {

    private final IntegrityService integrityService;

    private JTextField filePathField;
    private JComboBox<String> algorithmSelector;
    private JTextArea resultArea;
    private FileRecord savedRecord;

    public HashPanel() {
        this.integrityService = new IntegrityService();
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

        // Row 0 — file path label
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        panel.add(new JLabel("File:"), gbc);

        // Row 0 — file path input
        gbc.gridx = 1; gbc.weightx = 1.0;
        filePathField = new JTextField();
        filePathField.setEditable(false);
        panel.add(filePathField, gbc);

        // Row 0 — browse button
        gbc.gridx = 2; gbc.weightx = 0;
        JButton browseButton = new JButton("Browse");
        browseButton.addActionListener(e -> browseFile());
        panel.add(browseButton, gbc);

        // Row 1 — algorithm label
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        panel.add(new JLabel("Algorithm:"), gbc);

        // Row 1 — algorithm dropdown
        gbc.gridx = 1; gbc.weightx = 1.0;
        algorithmSelector = new JComboBox<>(new String[]{
                "All", "SHA-256", "SHA-512", "MD5"
        });
        panel.add(algorithmSelector, gbc);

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

        JButton computeButton = new JButton("Compute Hash");
        JButton saveButton    = new JButton("Save as Baseline");
        JButton verifyButton  = new JButton("Verify File");

        computeButton.addActionListener(e -> computeHash());
        saveButton.addActionListener(e -> saveBaseline());
        verifyButton.addActionListener(e -> verifyFile());

        panel.add(computeButton);
        panel.add(saveButton);
        panel.add(verifyButton);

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

    private void computeHash() {
        String filePath = filePathField.getText().trim();
        if (filePath.isEmpty()) {
            showError("Please select a file first.");
            return;
        }

        String selected = (String) algorithmSelector.getSelectedItem();

        try {
            if ("All".equals(selected)) {
                Map<String, String> hashes = integrityService.generateAllHashes(filePath);
                StringBuilder sb = new StringBuilder();
                for (Map.Entry<String, String> entry : hashes.entrySet()) {
                    sb.append(entry.getKey()).append(":\n").append(entry.getValue()).append("\n\n");
                }
                resultArea.setText(sb.toString());
            } else {
                String hash = integrityService.generateRecord(filePath, selected).getHash();
                resultArea.setText(selected + ":\n" + hash);
            }
        } catch (Exception ex) {
            showError("Error: " + ex.getMessage());
        }
    }

    private void saveBaseline() {
        String filePath = filePathField.getText().trim();
        if (filePath.isEmpty()) {
            showError("Please select a file first.");
            return;
        }

        String selected = (String) algorithmSelector.getSelectedItem();
        if ("All".equals(selected)) selected = "SHA-256";

        try {
            savedRecord = integrityService.generateRecord(filePath, selected);
            resultArea.setText("Baseline saved.\n\n" + savedRecord.toString());
        } catch (Exception ex) {
            showError("Error: " + ex.getMessage());
        }
    }

    private void verifyFile() {
        String filePath = filePathField.getText().trim();
        if (filePath.isEmpty()) {
            showError("Please select a file first.");
            return;
        }
        if (savedRecord == null) {
            showError("No baseline saved. Compute and save a baseline first.");
            return;
        }

        try {
            boolean intact = integrityService.verifyFile(filePath, savedRecord);
            if (intact) {
                resultArea.setText("✔ File is INTACT — hashes match.\n\n" + savedRecord.toString());
            } else {
                resultArea.setText("✘ File has been MODIFIED — hashes do not match.");
            }
        } catch (Exception ex) {
            showError("Error: " + ex.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}