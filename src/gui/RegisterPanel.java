// package gui;

// import javax.swing.*;
// import java.awt.*;
// import auth.AuthService;
// import admin.Role;

// public class RegisterPanel extends JPanel {

//     public RegisterPanel(AuthFrame frame, AuthService auth) {

//         setLayout(new GridLayout(5, 2, 5, 5));

//         JTextField txtUser = new JTextField();
//         JTextField txtEmail = new JTextField();
//         JPasswordField txtPass = new JPasswordField();
//         JComboBox<Role> roleBox = new JComboBox<>(Role.values());

//         add(new JLabel("Username:"));
//         add(txtUser);
//         add(new JLabel("Email:"));
//         add(txtEmail);
//         add(new JLabel("Password:"));
//         add(txtPass);
//         add(new JLabel("Role:"));
//         add(roleBox);

//         JButton btnRegister = new JButton("Create Account");
//         JButton btnBack = new JButton("Back");

//         // زر التسجيل
//         btnRegister.addActionListener(e -> {
//             try {
//                 auth.register(
//                         txtUser.getText(),
//                         txtEmail.getText(),
//                         new String(txtPass.getPassword()),
//                         (Role) roleBox.getSelectedItem()
//                 );
//                 JOptionPane.showMessageDialog(this, "User created successfully");
//                 frame.showLogin();
//             } catch (IllegalArgumentException ex) {
//                 JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
//             }
//         });

//         btnBack.addActionListener(e -> frame.showLogin());

//         add(btnRegister);
//         add(btnBack);
//     }
// }
// package gui;

// import javax.swing.*;
// import java.awt.*;
// import auth.AuthService;
// import admin.Role;

// public class RegisterPanel extends JPanel {

//     public RegisterPanel(AuthFrame frame, AuthService auth) {

//         setLayout(new GridLayout(5, 2, 6, 6));

//         JTextField txtUser = new JTextField();
//         JTextField txtEmail = new JTextField();
//         JPasswordField txtPass = new JPasswordField();
//         JComboBox<Role> roleBox = new JComboBox<>(Role.values());

//         add(new JLabel("Username:"));
//         add(txtUser);
//         add(new JLabel("Email:"));
//         add(txtEmail);
//         add(new JLabel("Password:"));
//         add(txtPass);
//         add(new JLabel("Role:"));
//         add(roleBox);

//         JButton btnRegister = new JButton("Create Account");
//         JButton btnBack = new JButton("Back");

//         btnRegister.addActionListener(e -> {
//             try {
//                 auth.register(
//                         txtUser.getText(),
//                         txtEmail.getText(),
//                         new String(txtPass.getPassword()),
//                         (Role) roleBox.getSelectedItem()
//                 );
//                 JOptionPane.showMessageDialog(this, "User created!");
//                 frame.showLogin();

//             } catch (Exception ex) {
//                 JOptionPane.showMessageDialog(this,
//                         ex.getMessage(),
//                         "Error",
//                         JOptionPane.ERROR_MESSAGE);
//             }
//         });

//         btnBack.addActionListener(e -> frame.showLogin());

//         add(btnRegister);
//         add(btnBack);
//     }
// }
package gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import auth.AuthService;
import admin.Role;

public class RegisterPanel extends JPanel {
    private Image backgroundImage;

    public RegisterPanel(AuthFrame frame, AuthService auth) {
        // تفعيل التخزين المؤقت المزدوج
        setDoubleBuffered(true);

        // تحميل الخلفية (نفس المسار المستخدم في اللوج ان)
        try {
            java.net.URL bgRes = getClass().getResource("/assets/background.jpg");
            if (bgRes != null) backgroundImage = new ImageIcon(bgRes).getImage();
        } catch (Exception e) {
            System.err.println("Background image not found!");
        }

        setLayout(new GridBagLayout());

        // --- الكارد (البطاقة المركزية) ---
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // لون الكارد أزرق داكن مع شفافية
                g2.setColor(new Color(20, 40, 70, 230)); 
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 30, 30));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(30, 40, 30, 40));
        
        // تكبير حجم الكارد قليلاً ليتسع للحقول الإضافية
        card.setPreferredSize(new Dimension(400, 600));
        card.setMinimumSize(new Dimension(400, 600));
        card.setMaximumSize(new Dimension(400, 600));

        // --- العنوان ---
        JLabel lblTitle = new JLabel("CREATE ACCOUNT");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        // --- إنشاء وتنسيق الحقول ---
        JLabel lblUser = new JLabel("Username");
        styleLabel(lblUser);
        JTextField txtUser = new JTextField();
        styleTransparentField(txtUser);

        JLabel lblEmail = new JLabel("Email Address");
        styleLabel(lblEmail);
        JTextField txtEmail = new JTextField();
        styleTransparentField(txtEmail);

        JLabel lblPass = new JLabel("Password");
        styleLabel(lblPass);
        JPasswordField txtPass = new JPasswordField();
        styleTransparentField(txtPass);

        JLabel lblRole = new JLabel("Select Role");
        styleLabel(lblRole);
        JComboBox<Role> roleBox = new JComboBox<>(Role.values());
        styleComboBox(roleBox);

        // --- الأزرار ---
        JButton btnRegister = new JButton("REGISTER");
        stylePrimaryButton(btnRegister);
        
        JButton btnBack = new JButton("Already have an account? Login");
        btnBack.setForeground(new Color(200, 200, 200));
        btnBack.setFont(new Font("SansSerif", Font.PLAIN, 12));
        btnBack.setContentAreaFilled(false);
        btnBack.setBorderPainted(false);
        btnBack.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBack.setAlignmentX(Component.CENTER_ALIGNMENT);

        // --- ترتيب العناصر داخل الكارد ---
        card.add(lblTitle);
        card.add(Box.createVerticalStrut(25));
        
        card.add(createFullWidthWrapper(lblUser, txtUser));
        card.add(Box.createVerticalStrut(15));
        card.add(createFullWidthWrapper(lblEmail, txtEmail));
        card.add(Box.createVerticalStrut(15));
        card.add(createFullWidthWrapper(lblPass, txtPass));
        card.add(Box.createVerticalStrut(15));
        card.add(createFullWidthWrapper(lblRole, roleBox));
        
        card.add(Box.createVerticalStrut(30));
        card.add(btnRegister);
        card.add(Box.createVerticalStrut(10));
        card.add(btnBack);

        add(card);

        // --- أحداث الأزرار ---
        btnRegister.addActionListener(e -> {
            try {
                auth.register(
                        txtUser.getText(),
                        txtEmail.getText(),
                        new String(txtPass.getPassword()),
                        (Role) roleBox.getSelectedItem()
                );
                JOptionPane.showMessageDialog(this, "Account Created Successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                frame.showLogin();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Registration Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnBack.addActionListener(e -> frame.showLogin());
    }

    private JPanel createFullWidthWrapper(JLabel label, JComponent field) {
        JPanel wrapper = new JPanel();
        wrapper.setOpaque(false);
        wrapper.setLayout(new BorderLayout(0, 5));
        label.setHorizontalAlignment(SwingConstants.LEFT);
        wrapper.add(label, BorderLayout.NORTH);
        wrapper.add(field, BorderLayout.CENTER);
        wrapper.setMaximumSize(new Dimension(320, 60));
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

    private void styleComboBox(JComboBox<?> combo) {
        combo.setBackground(new Color(40, 60, 90));
        combo.setForeground(Color.WHITE);
        combo.setFont(new Font("SansSerif", Font.PLAIN, 14));
        // تحسين بسيط لشكل الكومبو بوكس
        ((JLabel)combo.getRenderer()).setHorizontalAlignment(SwingConstants.LEFT);
    }

    private void styleLabel(JLabel label) {
        label.setForeground(new Color(220, 220, 220));
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
    }

    private void stylePrimaryButton(JButton btn) {
        btn.setBackground(new Color(52, 152, 219));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setMaximumSize(new Dimension(320, 45));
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