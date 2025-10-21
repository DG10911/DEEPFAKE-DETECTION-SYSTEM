import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class WelcomePage extends JFrame implements ActionListener {
    private JButton loginBtn, exitBtn;

    public WelcomePage() {
        setTitle("AI Deepfake Detection System");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        BackgroundPanel background = new BackgroundPanel();
        background.setLayout(new GridBagLayout());
        setContentPane(background);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(30, 30, 30, 30);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("WELCOME TO AI DEEPFAKE DETECTION SYSTEM", SwingConstants.CENTER);
        title.setFont(new Font("Verdana", Font.BOLD, 40));
        title.setForeground(Color.cyan);
        gbc.gridx = 0; gbc.gridy = 0;
        background.add(title, gbc);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        loginBtn = new JButton("Login");
        exitBtn = new JButton("Exit");

        for (JButton btn : new JButton[]{loginBtn, exitBtn}) {
            btn.setFont(new Font("Verdana", Font.PLAIN, 30));
            btn.setBackground(Color.cyan);
            btn.addActionListener(this);
        }

        buttonPanel.add(loginBtn);
        buttonPanel.add(exitBtn);
        gbc.gridy = 1;
        background.add(buttonPanel, gbc);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == loginBtn) {
            dispose(); // Close welcome page
            new loginpage(); // Open login window
        } else if (e.getSource() == exitBtn) {
            System.exit(0);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(WelcomePage::new);
    }
}
