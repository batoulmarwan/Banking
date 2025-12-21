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
package gui;

import javax.swing.*;
import java.awt.*;
import auth.AuthService;
import admin.UserContext;

public class LoginPanel extends JPanel {

    public LoginPanel(AuthFrame frame, AuthService auth) {

        setLayout(new GridLayout(3, 2, 6, 6));

        JTextField txtEmail = new JTextField();
        JPasswordField txtPass = new JPasswordField();

        add(new JLabel("Email:"));
        add(txtEmail);
        add(new JLabel("Password:"));
        add(txtPass);

        JButton btnLogin = new JButton("Login");
        JButton btnReg = new JButton("Register");

        btnLogin.addActionListener(e -> {
            try {
                UserContext ctx = auth.login(
                        txtEmail.getText(),
                        new String(txtPass.getPassword())
                );
                frame.onLoginSuccess(ctx);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        ex.getMessage(),
                        "Login Failed",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        btnReg.addActionListener(e -> frame.showRegister());

        add(btnLogin);
        add(btnReg);
    }
}
