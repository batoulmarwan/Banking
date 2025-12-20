package gui;

import javax.swing.*;
import java.awt.*;
import auth.AuthService;
import admin.UserContext;

public class AuthFrame extends JFrame {

    private AuthService authService = new AuthService();

    public AuthFrame() {
        setTitle("Login - Banking System");
        setSize(350, 250);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setContentPane(new LoginPanel(this, authService));
        setVisible(true);
    }

    public void onLoginSuccess(UserContext ctx) {
        dispose(); // إغلاق نافذة اللوجين
        new MainFrame(ctx); // فتح الواجهة حسب الدور
    }

    public void showRegister() {
        setContentPane(new RegisterPanel(this, authService));
        revalidate();
    }

    public void showLogin() {
        setContentPane(new LoginPanel(this, authService));
        revalidate();
    }
}
