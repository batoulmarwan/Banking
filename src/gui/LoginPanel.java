package gui;

import javax.swing.*;
import java.awt.*;
import auth.AuthService;
import admin.UserContext;

public class LoginPanel extends JPanel {

    public LoginPanel(AuthFrame frame, AuthService auth) {

        setLayout(new GridLayout(4, 2, 5, 5));

        JTextField txtUser = new JTextField();
        JPasswordField txtPass = new JPasswordField();

        add(new JLabel("Username:"));
        add(txtUser);
        add(new JLabel("Password:"));
        add(txtPass);

        JButton btnLogin = new JButton("Login");
        JButton btnRegister = new JButton("Register");

        btnLogin.addActionListener(e -> {
            UserContext ctx = auth.login(
                    txtUser.getText(),
                    new String(txtPass.getPassword())
            );

            if (ctx != null) {
                frame.onLoginSuccess(ctx);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials");
            }
        });

        btnRegister.addActionListener(e -> frame.showRegister());

        add(btnLogin);
        add(btnRegister);
    }
}
