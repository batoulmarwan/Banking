//package gui;
//import javax.swing.*;
//import auth.AuthService;
//import auth.SessionManager;
//import admin.UserContext;
//
//public class AuthFrame extends JFrame {
//
//    private AuthService authService = AuthService.getInstance();
//
//    public AuthFrame() {
//        setTitle("Login - Banking System");
//        setSize(400, 260);
//        setLocationRelativeTo(null);
//        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
//
//        // ===== AUTO LOGIN IF SESSION EXISTS =====
//        String lastUser = SessionManager.getInstance().getLastSession();
//        if (lastUser != null) {
//            UserContext ctx = authService.forceLogin(lastUser);
//            new MainFrame(ctx);
//            dispose();
//            return;
//        }
//
//        setContentPane(new LoginPanel(this, authService));
//        setVisible(true);
//    }
//
//    public void onLoginSuccess(UserContext ctx) {
//        SessionManager.getInstance().saveSession(ctx.getEmail());
//        dispose();
//        new MainFrame(ctx);
//    }
//
//
//    public void showRegister() {
//        setContentPane(new RegisterPanel(this, authService));
//        revalidate();
//    }
//
//    public void showLogin() {
//        setContentPane(new LoginPanel(this, authService));
//        revalidate();
//    }
//}

package gui;

import javax.swing.*;
import auth.AuthService;
import auth.SessionManager;
import admin.UserContext;

public class AuthFrame extends JFrame {

    private AuthService authService = AuthService.getInstance();

    public AuthFrame() {
        setTitle("Login - Banking System");
        setSize(400, 260);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // ===== AUTO LOGIN IF SESSION EXISTS =====
        String lastUser = SessionManager.getInstance().getLastSession();
        if (lastUser != null) {
            UserContext ctx = authService.forceLogin(lastUser);
            new MainFrame(ctx);
            dispose();
            return;
        }

        setContentPane(new LoginPanel(this, authService));
        setVisible(true);
    }

    public void onLoginSuccess(UserContext ctx) {
        SessionManager.getInstance().saveSession(ctx.getEmail());
        dispose();
        new MainFrame(ctx);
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
