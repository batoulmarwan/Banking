package gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import banking_system.BankFacade;
import accounts.Account;
import java.util.LinkedHashMap;
import java.util.Map;

public class WithdrawFrame extends JPanel {

    private JTextField txtAmount;
    private JComboBox<String> cmbOwners;
    private Map<String, String> ownerToId = new LinkedHashMap<>();

    public WithdrawFrame() {
        // إعدادات اللوحة
        setLayout(new GridBagLayout());
        setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // --- العنوان العلوي ---
        JLabel lblHeader = new JLabel("Withdraw Money");
        lblHeader.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblHeader.setForeground(new Color(44, 62, 80));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        add(lblHeader, gbc);

        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.WEST;

        for (Account acc : BankFacade.getInstance().getAccountsMap().values()) {
            ownerToId.put(acc.getOwnerName(), acc.getId());
        }

        cmbOwners = new JComboBox<>(ownerToId.keySet().toArray(new String[0]));
        txtAmount = new JTextField(15);

        JButton btnWithdraw = new JButton("Confirm Withdrawal");
        styleWithdrawButton(btnWithdraw);


        addLabelAndComponent("Select Owner Name:", cmbOwners, 1, gbc);
        addLabelAndComponent("Amount to Withdraw:", txtAmount, 2, gbc);


        gbc.gridx = 1;
        gbc.gridy = 3;

        add(btnWithdraw, gbc);


        btnWithdraw.addActionListener(e -> withdrawMoney());
    }

    private void addLabelAndComponent(String labelText, JComponent component, int row, GridBagConstraints gbc) {
        gbc.gridx = 0;
        gbc.gridy = row;
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.BOLD, 14));
        add(label, gbc);

        gbc.gridx = 1;
        add(component, gbc);
    }

    private void withdrawMoney() {
        String owner = (String) cmbOwners.getSelectedItem();
        String amtStr = txtAmount.getText().trim();

        if (owner == null) {
            showError("Please select an account owner.");
            return;
        }

        if (amtStr.isEmpty()) {
            showError("Please enter an amount.");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amtStr);
            if (amount <= 0) {
                showError("Amount must be greater than 0.");
                return;
            }
        } catch (Exception ex) {
            showError("Invalid amount format.");
            return;
        }

        String accountId = ownerToId.get(owner);

        try {
            Account acc = BankFacade.getInstance().getAccount(accountId);
            acc.withdraw(amount);

            BankFacade.getInstance().saveAccountsToTxt();
            utils.AuditLog.log("WITHDRAW", "Account " + acc.getOwnerName() + " withdrew " + amount);

            showSuccess("Withdraw Successful!\nNew Balance: " + acc.getBalance());
            txtAmount.setText("");

        } catch (Exception ex) {

            showError(ex.getMessage());
        }
    }

    private void styleWithdrawButton(JButton btn) {
        btn.setBackground(new Color(231, 76, 60));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showSuccess(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}