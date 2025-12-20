package gui;

import javax.swing.*;
import java.awt.*;
import auth.AuthService;
import admin.Role;

public class RegisterPanel extends JPanel {

    public RegisterPanel(AuthFrame frame, AuthService auth) {

        setLayout(new GridLayout(5, 2, 5, 5));

        JTextField txtUser = new JTextField();
        JPasswordField txtPass = new JPasswordField();

        JComboBox<Role> roleBox = new JComboBox<>(Role.values());

        add(new JLabel("Username:"));
        add(txtUser);
        add(new JLabel("Password:"));
        add(txtPass);
        add(new JLabel("Role:"));
        add(roleBox);

        JButton btnRegister = new JButton("Create Account");
        JButton btnBack = new JButton("Back");

        btnRegister.addActionListener(e -> {
            auth.register(
                    txtUser.getText(),
                    new String(txtPass.getPassword()),
                    (Role) roleBox.getSelectedItem()
            );
            JOptionPane.showMessageDialog(this, "User created");
            frame.showLogin();
        });

        btnBack.addActionListener(e -> frame.showLogin());

        add(btnRegister);
        add(btnBack);
    }
}
