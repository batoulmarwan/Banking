package gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import auth.AuthService;

public class LoginPanel extends JPanel {
    private Image backgroundImage;

    public LoginPanel(AuthFrame frame, AuthService auth) {
        setDoubleBuffered(true);
        try {
            java.net.URL bgRes = getClass().getResource("/assets/background.jpg");
            if (bgRes != null) backgroundImage = new ImageIcon(bgRes).getImage();
        } catch (Exception e) {
            System.err.println("Background image not found!");
        }

        setLayout(new GridBagLayout());
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(20, 40, 70, 230));
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 30, 30));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(40, 40, 40, 40));
        card.setPreferredSize(new Dimension(360, 480));
        card.setMinimumSize(new Dimension(360, 480));
        card.setMaximumSize(new Dimension(360, 480));
        JLabel lblTitle = new JLabel("COMPLAINT SYSTEM");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);


        JLabel lblEmail = new JLabel("Email Address");
        styleLabel(lblEmail);
        JTextField txtEmail = new JTextField();
        styleTransparentField(txtEmail);

        JLabel lblPass = new JLabel("Password");
        styleLabel(lblPass);
        JPasswordField txtPass = new JPasswordField();
        styleTransparentField(txtPass);


        JButton btnLogin = new JButton("LOGIN");
        stylePrimaryButton(btnLogin);

        JButton btnRegister = new JButton("Don't have an account? Register");
        btnRegister.setForeground(new Color(200, 200, 200));
        btnRegister.setFont(new Font("SansSerif", Font.PLAIN, 12));
        btnRegister.setContentAreaFilled(false);
        btnRegister.setBorderPainted(false);
        btnRegister.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRegister.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(lblTitle);
        card.add(Box.createVerticalStrut(40));
        card.add(createFullWidthWrapper(lblEmail, txtEmail));
        card.add(Box.createVerticalStrut(20));
        card.add(createFullWidthWrapper(lblPass, txtPass));

        card.add(Box.createVerticalStrut(30));
        card.add(btnLogin);
        card.add(Box.createVerticalStrut(15));
        card.add(btnRegister);
        add(card);


        btnLogin.addActionListener(e -> {
            try {
                var ctx = auth.login(txtEmail.getText(), new String(txtPass.getPassword()));
                frame.onLoginSuccess(ctx);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnRegister.addActionListener(e -> frame.showRegister());
    }

    private JPanel createFullWidthWrapper(JLabel label, JComponent field) {
        JPanel wrapper = new JPanel();
        wrapper.setOpaque(false);
        wrapper.setLayout(new BorderLayout(0, 5));

        label.setHorizontalAlignment(SwingConstants.LEFT);
        wrapper.add(label, BorderLayout.NORTH);
        wrapper.add(field, BorderLayout.CENTER);
        wrapper.setMaximumSize(new Dimension(300, 65));
        return wrapper;
    }

    private void styleTransparentField(JTextField field) {
        field.setOpaque(false);
        field.setBackground(new Color(255, 255, 255, 35));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 255, 255, 60), 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        field.setUI(new javax.swing.plaf.basic.BasicTextFieldUI() {
            @Override
            protected void paintBackground(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(field.getBackground());
                g2.fillRect(0, 0, field.getWidth(), field.getHeight());
                g2.dispose();
            }
        });
    }

    private void styleLabel(JLabel label) {
        label.setForeground(new Color(220, 220, 220));
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
    }

    private void stylePrimaryButton(JButton btn) {
        btn.setBackground(new Color(52, 152, 219));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setMaximumSize(new Dimension(300, 45));
        btn.setFocusPainted(false);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImage != null) {
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }
    }
}