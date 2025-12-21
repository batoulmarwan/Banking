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
package gui;

import javax.swing.*;
import java.awt.*;
import auth.AuthService;
import admin.Role;

public class RegisterPanel extends JPanel {

    public RegisterPanel(AuthFrame frame, AuthService auth) {

        setLayout(new GridLayout(5, 2, 6, 6));

        JTextField txtUser = new JTextField();
        JTextField txtEmail = new JTextField();
        JPasswordField txtPass = new JPasswordField();
        JComboBox<Role> roleBox = new JComboBox<>(Role.values());

        add(new JLabel("Username:"));
        add(txtUser);
        add(new JLabel("Email:"));
        add(txtEmail);
        add(new JLabel("Password:"));
        add(txtPass);
        add(new JLabel("Role:"));
        add(roleBox);

        JButton btnRegister = new JButton("Create Account");
        JButton btnBack = new JButton("Back");

        btnRegister.addActionListener(e -> {
            try {
                auth.register(
                        txtUser.getText(),
                        txtEmail.getText(),
                        new String(txtPass.getPassword()),
                        (Role) roleBox.getSelectedItem()
                );
                JOptionPane.showMessageDialog(this, "User created!");
                frame.showLogin();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        btnBack.addActionListener(e -> frame.showLogin());

        add(btnRegister);
        add(btnBack);
    }
}
