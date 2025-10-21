import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.http.*;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.URI;
import java.nio.file.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.UUID;

public class DeepfakeClient extends JFrame {
    private JLabel imageLabel;
    private JTextArea resultArea;
    private JButton chooseBtn, analyzeBtn, clearBtn, saveReportBtn, logoutBtn;
    private File selectedFile;
    private final String serverUrl = "http://127.0.0.1:5000/analyze"; // Flask endpoint

    public DeepfakeClient() {
        super("AI Deepfake Detection System");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        BackgroundPanel background = new BackgroundPanel();
        background.setLayout(new GridBagLayout());
        setContentPane(background);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("AI DEEPFAKE DETECTION SYSTEM", SwingConstants.CENTER);
        title.setFont(new Font("Verdana", Font.BOLD, 36));
        title.setForeground(Color.cyan);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        background.add(title, gbc);

        imageLabel = new JLabel("No image selected", SwingConstants.CENTER);
        imageLabel.setPreferredSize(new Dimension(800, 400));
        imageLabel.setForeground(Color.black);
        gbc.gridy = 1;
        background.add(imageLabel, gbc);

        resultArea = new JTextArea(6, 50);
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Consolas", Font.PLAIN, 16));
        JScrollPane scroll = new JScrollPane(resultArea);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        gbc.gridy = 2;
        background.add(scroll, gbc);

        JPanel buttons = new JPanel();
        buttons.setOpaque(false);
        chooseBtn = new JButton("Choose Image");
        analyzeBtn = new JButton("Analyze");
        clearBtn = new JButton("Clear");
        saveReportBtn = new JButton("Save Report");
        logoutBtn = new JButton("Logout");

        for (JButton btn : new JButton[]{chooseBtn, analyzeBtn, clearBtn, saveReportBtn, logoutBtn}) {
            btn.setFont(new Font("Verdana", Font.BOLD, 16));
            btn.setBackground(Color.cyan);
            buttons.add(btn);
        }

        gbc.gridy = 3;
        background.add(buttons, gbc);

        chooseBtn.addActionListener(e -> chooseImage());
        analyzeBtn.addActionListener(e -> analyze());
        clearBtn.addActionListener(e -> clear());
        saveReportBtn.addActionListener(e -> saveReport());
        logoutBtn.addActionListener(e -> logout());

        setVisible(true);
    }

    private void chooseImage() {
        JFileChooser fc = new JFileChooser();
        int ret = fc.showOpenDialog(this);
        if (ret == JFileChooser.APPROVE_OPTION) {
            selectedFile = fc.getSelectedFile();
            ImageIcon icon = new ImageIcon(selectedFile.getAbsolutePath());
            Image img = icon.getImage().getScaledInstance(600, 300, Image.SCALE_SMOOTH);
            imageLabel.setIcon(new ImageIcon(img));
            imageLabel.setText("");
            resultArea.setText("");
        }
    }

    private void analyze() {
        if (selectedFile == null) {
            JOptionPane.showMessageDialog(this, "Please choose an image first.");
            return;
        }

        try {
            HttpClient client = HttpClient.newHttpClient();
            String boundary = "Boundary-" + UUID.randomUUID();
            var byteArray = Files.readAllBytes(selectedFile.toPath());
            var baos = new ByteArrayOutputStream();
            var writer = new PrintWriter(new OutputStreamWriter(baos, "UTF-8"), true);

            writer.append("--").append(boundary).append("\r\n");
            writer.append("Content-Disposition: form-data; name=\"image\"; filename=\"" + selectedFile.getName() + "\"\r\n");
            writer.append("Content-Type: application/octet-stream\r\n\r\n");
            writer.flush();
            baos.write(byteArray);
            baos.write("\r\n".getBytes("UTF-8"));
            writer.append("--").append(boundary).append("--\r\n");
            writer.close();

            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(serverUrl))
                    .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                    .POST(BodyPublishers.ofByteArray(baos.toByteArray()))
                    .build();

            resultArea.setText("Analyzing... Please wait.\n");
            HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
            String resultText = (resp.statusCode() == 200)
                    ? resp.body()
                    : "Error: " + resp.statusCode() + "\n" + resp.body();

            resultArea.setText(resultText);
            saveToDatabase(resultText);

        } catch (Exception ex) {
            ex.printStackTrace();
            resultArea.setText("Exception: " + ex.getMessage());
        }
    }

    private void saveToDatabase(String result) {
        try (Connection con = DBConnection.getConnection()) {
            String sql = "INSERT INTO detection_results (file_name, file_path, result) VALUES (?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, selectedFile.getName());
            ps.setString(2, selectedFile.getAbsolutePath());
            ps.setString(3, result);
            ps.executeUpdate();
        } catch (Exception e) {
            System.out.println("DB save error: " + e.getMessage());
        }
    }

    private void saveReport() {
        if (resultArea.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "No results to save.");
            return;
        }
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("detection_report.txt"));
        int ret = fc.showSaveDialog(this);
        if (ret == JFileChooser.APPROVE_OPTION) {
            try {
                Files.writeString(fc.getSelectedFile().toPath(), resultArea.getText());
                JOptionPane.showMessageDialog(this, "Report saved successfully.");
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Failed to save: " + e.getMessage());
            }
        }
    }

    private void clear() {
        selectedFile = null;
        imageLabel.setIcon(null);
        imageLabel.setText("No image selected");
        resultArea.setText("");
    }

    private void logout() {
        dispose();
        new loginpage(); // Return to login screen
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(DeepfakeClient::new);
    }
}
