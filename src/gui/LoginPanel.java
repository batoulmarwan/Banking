// package gui;

// import javax.swing.*;
// import java.awt.*;
// import auth.AuthService;
// import admin.UserContext;

// public class LoginPanel extends JPanel {

//     public LoginPanel(AuthFrame frame, AuthService auth) {

//         setLayout(new GridLayout(3, 2, 5, 5));

//         JTextField txtEmail = new JTextField();
//         JPasswordField txtPass = new JPasswordField();

//         add(new JLabel("Email:"));
//         add(txtEmail);
//         add(new JLabel("Password:"));
//         add(txtPass);

//         JButton btnLogin = new JButton("Login");
//         JButton btnRegister = new JButton("Register");

//         // زر تسجيل الدخول
//         btnLogin.addActionListener(e -> {
//             try {
//                 UserContext ctx = auth.login(
//                         txtEmail.getText(),
//                         new String(txtPass.getPassword())
//                 );
//                 frame.onLoginSuccess(ctx);
//             } catch (IllegalArgumentException ex) {
//                 JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
//             }
//         });

//         // زر الانتقال للتسجيل
//         btnRegister.addActionListener(e -> frame.showRegister());

//         add(btnLogin);
//         add(btnRegister);
//     }
// }
// package gui;

// import javax.swing.*;
// import java.awt.*;
// import auth.AuthService;
// import admin.UserContext;

// public class LoginPanel extends JPanel {

//     public LoginPanel(AuthFrame frame, AuthService auth) {

//         setLayout(new GridLayout(3, 2, 6, 6));

//         JTextField txtEmail = new JTextField();
//         JPasswordField txtPass = new JPasswordField();

//         add(new JLabel("Email:"));
//         add(txtEmail);
//         add(new JLabel("Password:"));
//         add(txtPass);

//         JButton btnLogin = new JButton("Login");
//         JButton btnReg = new JButton("Register");

//         btnLogin.addActionListener(e -> {
//             try {
//                 UserContext ctx = auth.login(
//                         txtEmail.getText(),
//                         new String(txtPass.getPassword())
//                 );
//                 frame.onLoginSuccess(ctx);
//             } catch (Exception ex) {
//                 JOptionPane.showMessageDialog(this,
//                         ex.getMessage(),
//                         "Login Failed",
//                         JOptionPane.ERROR_MESSAGE);
//             }
//         });

//         btnReg.addActionListener(e -> frame.showRegister());

//         add(btnLogin);
//         add(btnReg);
//     }
// }
package gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import auth.AuthService;

public class LoginPanel extends JPanel {
    private Image backgroundImage;

    public LoginPanel(AuthFrame frame, AuthService auth) {
        // تفعيل التخزين المؤقت المزدوج لمنع التعليق والوميض أثناء الكتابة
        setDoubleBuffered(true);

        // تحميل الخلفية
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
                // لون الكارد أزرق داكن مع شفافية احترافية
                g2.setColor(new Color(20, 40, 70, 230)); 
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 30, 30));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(40, 40, 40, 40));
        
        // تثبيت حجم الكارد ليكون متناسقاً
        card.setPreferredSize(new Dimension(360, 480));
        card.setMinimumSize(new Dimension(360, 480));
        card.setMaximumSize(new Dimension(360, 480));

        // --- العنوان ---
        JLabel lblTitle = new JLabel("COMPLAINT SYSTEM");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        // --- إنشاء الحقول ---
        JLabel lblEmail = new JLabel("Email Address");
        styleLabel(lblEmail);
        JTextField txtEmail = new JTextField();
        styleTransparentField(txtEmail);

        JLabel lblPass = new JLabel("Password");
        styleLabel(lblPass);
        JPasswordField txtPass = new JPasswordField();
        styleTransparentField(txtPass);

        // --- الأزرار ---
        JButton btnLogin = new JButton("LOGIN");
        stylePrimaryButton(btnLogin);
        
        JButton btnRegister = new JButton("Don't have an account? Register");
        btnRegister.setForeground(new Color(200, 200, 200));
        btnRegister.setFont(new Font("SansSerif", Font.PLAIN, 12));
        btnRegister.setContentAreaFilled(false);
        btnRegister.setBorderPainted(false);
        btnRegister.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRegister.setAlignmentX(Component.CENTER_ALIGNMENT);

        // --- ترتيب العناصر داخل الكارد ---
        card.add(lblTitle);
        card.add(Box.createVerticalStrut(40));
        
        // استخدام Wrapper يضمن تمدد الحقل بكامل العرض ومحاذاة النص لليسار
        card.add(createFullWidthWrapper(lblEmail, txtEmail));
        card.add(Box.createVerticalStrut(20));
        card.add(createFullWidthWrapper(lblPass, txtPass));
        
        card.add(Box.createVerticalStrut(30));
        card.add(btnLogin);
        card.add(Box.createVerticalStrut(15));
        card.add(btnRegister);

        // إضافة الكارد للوحة الرئيسية
        add(card);

        // --- أحداث الأزرار ---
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

    // ميثود تضمن أن الحقل يملأ كامل عرض الكارد
    private JPanel createFullWidthWrapper(JLabel label, JComponent field) {
        JPanel wrapper = new JPanel();
        wrapper.setOpaque(false);
        wrapper.setLayout(new BorderLayout(0, 5)); // BorderLayout يجعل الحقل يتمدد عرضياً
        
        label.setHorizontalAlignment(SwingConstants.LEFT);
        wrapper.add(label, BorderLayout.NORTH);
        wrapper.add(field, BorderLayout.CENTER);
        
        // منع الـ Wrapper من التمدد الطولي الزائد
        wrapper.setMaximumSize(new Dimension(300, 65));
        return wrapper;
    }

    // تنسيق الحقول لتصبح رمادية شفافة وسلسة في الكتابة
    private void styleTransparentField(JTextField field) {
        field.setOpaque(false); // مهم جداً لمنع مشاكل الرسم (Artifacts)
        field.setBackground(new Color(255, 255, 255, 35)); // شفافية هادئة
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE); // لون مؤشر الكتابة
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        
        // رسم خلفية الحقل يدوياً لضمان النظافة البصرية
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(255, 255, 255, 60), 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        
        // لضمان مسح الخلفية عند الكتابة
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