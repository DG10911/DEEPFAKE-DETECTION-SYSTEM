import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class loginpage extends JFrame implements ActionListener {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton, backButton;
    private JLabel titleLabel, userLabel, passLabel;

    public loginpage() {
        setTitle("Login - AI Deepfake Detection System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH); // Full screen

        BackgroundPanel background = new BackgroundPanel();
        background.setLayout(new BorderLayout());
        setContentPane(background);

        titleLabel = new JLabel("User Login", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Verdana", Font.BOLD, 50));
        titleLabel.setForeground(Color.cyan);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(80, 0, 40, 0));
        background.add(titleLabel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        userLabel = new JLabel("Username:");
        userLabel.setFont(new Font("Verdana", Font.PLAIN, 30));
        userLabel.setForeground(Color.WHITE);
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(userLabel, gbc);

        usernameField = new JTextField(20);
        usernameField.setFont(new Font("Verdana", Font.PLAIN, 28));
        gbc.gridx = 1;
        formPanel.add(usernameField, gbc);

        passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Verdana", Font.PLAIN, 30));
        passLabel.setForeground(Color.WHITE);
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(passLabel, gbc);

        passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Verdana", Font.PLAIN, 28));
        gbc.gridx = 1;
        formPanel.add(passwordField, gbc);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        loginButton = new JButton("Login");
        loginButton.setFont(new Font("Verdana", Font.PLAIN, 30));
        loginButton.setBackground(Color.cyan);
        loginButton.setForeground(Color.black);
        loginButton.addActionListener(this);

        backButton = new JButton("Back");
        backButton.setFont(new Font("Verdana", Font.PLAIN, 30));
        backButton.setBackground(Color.gray);
        backButton.setForeground(Color.black);
        backButton.addActionListener(this);

        buttonPanel.add(loginButton);
        buttonPanel.add(backButton);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        formPanel.add(buttonPanel, gbc);
        background.add(formPanel, BorderLayout.CENTER);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == loginButton) {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());

            if (username.equals("admin") && password.equals("1234")) {
                JOptionPane.showMessageDialog(this, "Login Successful!");
                dispose();
                new DeepfakeClient(); // Open main app
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else if (e.getSource() == backButton) {
            dispose();
            new WelcomePage(); // Go back to welcome screen
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(loginpage::new);
    }
}
