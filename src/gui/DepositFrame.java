package gui;
import javax.swing.*;
import java.awt.*;
import banking_system.BankFacade;
import accounts.Account;
import accounts.AccountGroup;
import java.util.LinkedHashMap;
import java.util.Map;

public class DepositFrame extends JPanel {

    private JTextField txtAmount;
    private JComboBox<String> cmbAccounts;
    // نغير الماب لتخزين النص الظاهر في القائمة مقابل الـ ID
    private Map<String, String> displayNameToId = new LinkedHashMap<>();

    public DepositFrame() {
        setLayout(new GridBagLayout());
        setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblHeader = new JLabel("Deposit Money");
        lblHeader.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblHeader.setForeground(new Color(44, 62, 80));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        add(lblHeader, gbc);

        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.WEST;

        cmbAccounts = new JComboBox<>();
        refreshAccountList(); // تعبئة القائمة لأول مرة

        txtAmount = new JTextField(15);
        JButton btnDeposit = new JButton("Confirm Deposit");
        stylePrimaryButton(btnDeposit);

        addLabelAndComponent("Select Account:", cmbAccounts, 1, gbc);
        addLabelAndComponent("Amount to Deposit:", txtAmount, 2, gbc);

        gbc.gridx = 1; gbc.gridy = 3;
        add(btnDeposit, gbc);

        btnDeposit.addActionListener(e -> depositMoney());

        // زر اختياري لتحديث القائمة يدوياً إذا لزم الأمر
        JButton btnRefresh = new JButton("Refresh List");
        gbc.gridx = 0; gbc.gridy = 3;
        add(btnRefresh, gbc);
        btnRefresh.addActionListener(e -> refreshAccountList());
    }

    // ميثود لتحديث القائمة وجلب المجموعات والحسابات
    private void refreshAccountList() {
        cmbAccounts.removeAllItems();
        displayNameToId.clear();

        for (Account acc : BankFacade.getInstance().getAccountsMap().values()) {
            String prefix = (acc instanceof AccountGroup) ? "[GROUP] " : "[INDV] ";
            String displayName = prefix + acc.getId() + " - " + acc.getOwnerName();

            displayNameToId.put(displayName, acc.getId());
            cmbAccounts.addItem(displayName);
        }
    }

    private void addLabelAndComponent(String labelText, JComponent component, int row, GridBagConstraints gbc) {
        gbc.gridx = 0; gbc.gridy = row;
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.BOLD, 14));
        add(label, gbc);
        gbc.gridx = 1;
        add(component, gbc);
    }

    private void depositMoney() {
        String selectedDisplay = (String) cmbAccounts.getSelectedItem();
        String amtStr = txtAmount.getText().trim();

        if (selectedDisplay == null) {
            showError("No account selected.");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amtStr);
            if (amount <= 0) throw new Exception();
        } catch (Exception ex) {
            showError("Please enter a valid positive amount.");
            return;
        }

        // جلب الـ ID الحقيقي من الماب باستخدام النص المختار
        String accountId = displayNameToId.get(selectedDisplay);
        Account acc = BankFacade.getInstance().getAccount(accountId);

        try {
            acc.deposit(amount);
            utils.AuditLog.log("DEPOSIT", "Account " + acc.getId() + " deposited " + amount);
            BankFacade.getInstance().saveAccountsToTxt();

            showSuccess("Deposit Successful!\nAccount: " + acc.getId() + "\nNew Balance: " + acc.getBalance());
            txtAmount.setText("");

        } catch (Exception ex) {
            showError("Error: " + ex.getMessage());
        }
    }

    private void stylePrimaryButton(JButton btn) {
        btn.setBackground(new Color(46, 204, 113));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
    }

    private void showError(String msg) { JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE); }
    private void showSuccess(String msg) { JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE); }
}