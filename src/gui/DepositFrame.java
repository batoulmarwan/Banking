// // package gui;

// // import javax.swing.*;
// // import java.awt.*;
// // import banking_system.BankFacade;
// // import accounts.Account;

// // public class DepositFrame extends JFrame {

// //     private JTextField txtAmount;
// //     private JComboBox<String> cmbAccounts;

// //     public DepositFrame() {
// //         setTitle("Deposit");
// //         setSize(350, 200);
// //         setLayout(new GridLayout(3, 2, 10, 10));
// //         setLocationRelativeTo(null);

// //         cmbAccounts = new JComboBox<>(BankFacade.getInstance()
// //                 .getAccountsMap().keySet().toArray(new String[0]));

// //         txtAmount = new JTextField();

// //         JButton btnDeposit = new JButton("Deposit");

// //         add(new JLabel("Select Account:"));
// //         add(cmbAccounts);

// //         add(new JLabel("Amount:"));
// //         add(txtAmount);

// //         add(new JLabel(""));
// //         add(btnDeposit);

// //         btnDeposit.addActionListener(e -> depositMoney());

// //         setVisible(true);
// //     }

// //     private void depositMoney() {
// //         String id = (String) cmbAccounts.getSelectedItem();
// //         String amtStr = txtAmount.getText().trim();

// //         if (id == null) {
// //             JOptionPane.showMessageDialog(this, "No account selected.", "Error", JOptionPane.ERROR_MESSAGE);
// //             return;
// //         }
// //         if (amtStr.isEmpty()) {
// //             JOptionPane.showMessageDialog(this, "Please enter an amount.", "Error", JOptionPane.ERROR_MESSAGE);
// //             return;
// //         }

// //         double amount;
// //         try {
// //             amount = Double.parseDouble(amtStr);
// //         } catch (NumberFormatException ex) {
// //             JOptionPane.showMessageDialog(this, "Invalid amount.", "Error", JOptionPane.ERROR_MESSAGE);
// //             return;
// //         }

// //         Account acc = BankFacade.getInstance().getAccount(id);
// //         acc.deposit(amount);

// //         JOptionPane.showMessageDialog(this, "Deposit Successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
// //         this.dispose();
// //     }
// // }
// package gui;

// import javax.swing.*;
// import java.awt.*;
// import banking_system.BankFacade;
// import accounts.Account;
// import java.util.LinkedHashMap;
// import java.util.Map;

// public class DepositFrame extends JFrame {

//     private JTextField txtAmount;
//     private JComboBox<String> cmbAccounts;

//     // نعمل خريطة تربط Owner Name → Account ID
//     private Map<String, String> ownerToId = new LinkedHashMap<>();

//     public DepositFrame() {
//         setTitle("Deposit");
//         setSize(350, 200);
//         setLayout(new GridLayout(3, 2, 10, 10));
//         setLocationRelativeTo(null);

//         // تعبئة القائمة بالأسماء فقط
//         for (Account acc : BankFacade.getInstance().getAccountsMap().values()) {
//             ownerToId.put(acc.getOwnerName(), acc.getId());
//         }

//         cmbAccounts = new JComboBox<>(ownerToId.keySet().toArray(new String[0]));

//         txtAmount = new JTextField();

//         JButton btnDeposit = new JButton("Deposit");

//         add(new JLabel("Select Owner Name:"));
//         add(cmbAccounts);

//         add(new JLabel("Amount:"));
//         add(txtAmount);

//         add(new JLabel(""));
//         add(btnDeposit);

//         btnDeposit.addActionListener(e -> depositMoney());

//         setVisible(true);
//     }

// //    private void depositMoney() {
// //
// //        String owner = (String) cmbAccounts.getSelectedItem();
// //        String amtStr = txtAmount.getText().trim();
// //
// //        if (owner == null) {
// //            JOptionPane.showMessageDialog(this, "No owner selected.", "Error", JOptionPane.ERROR_MESSAGE);
// //            return;
// //        }
// //        if (amtStr.isEmpty()) {
// //            JOptionPane.showMessageDialog(this, "Please enter an amount.", "Error", JOptionPane.ERROR_MESSAGE);
// //            return;
// //        }
// //
// //        double amount;
// //        try {
// //            amount = Double.parseDouble(amtStr);
// //        } catch (NumberFormatException ex) {
// //            JOptionPane.showMessageDialog(this, "Invalid amount.", "Error", JOptionPane.ERROR_MESSAGE);
// //            return;
// //        }
// //
// //        // نستخرج الـ ID من خلال الاسم
// //        String accountId = ownerToId.get(owner);
// //
// //        Account acc = BankFacade.getInstance().getAccount(accountId);
// //        acc.deposit(amount);
// //        utils.AuditLog.log("DEPOSIT", "Account " + acc.getOwnerName() + " deposited " + amount);
// //
// //        //////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
// //       BankFacade.getInstance().saveAccountsToTxt();
// //
// //        JOptionPane.showMessageDialog(this, "Deposit Successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
// //        this.dispose();
// //    }
// private void depositMoney() {

//     String owner = (String) cmbAccounts.getSelectedItem();
//     String amtStr = txtAmount.getText().trim();

//     if (owner == null) {
//         JOptionPane.showMessageDialog(this, "No owner selected.", "Error", JOptionPane.ERROR_MESSAGE);
//         return;
//     }
//     if (amtStr.isEmpty()) {
//         JOptionPane.showMessageDialog(this, "Please enter an amount.", "Error", JOptionPane.ERROR_MESSAGE);
//         return;
//     }

//     double amount;
//     try {
//         amount = Double.parseDouble(amtStr);
//     } catch (NumberFormatException ex) {
//         JOptionPane.showMessageDialog(this, "Invalid amount.", "Error", JOptionPane.ERROR_MESSAGE);
//         return;
//     }

//     // نستخرج الـ ID من خلال الاسم
//     String accountId = ownerToId.get(owner);

//     Account acc = BankFacade.getInstance().getAccount(accountId);
//     //  acc.deposit(amount);
//     //  utils.AuditLog.log("DEPOSIT", "Account " + acc.getOwnerName() + " deposited " + amount);
// ////////////////////////////////////////
//     try {
//         acc.deposit(amount);
//         utils.AuditLog.log("DEPOSIT", "Account " + acc.getOwnerName() + " deposited " + amount);

//         BankFacade.getInstance().saveAccountsToTxt();
//         JOptionPane.showMessageDialog(this, "Deposit Successful!", "Success", JOptionPane.INFORMATION_MESSAGE);

//         this.dispose();

//     } catch (IllegalStateException ex) {
//         JOptionPane.showMessageDialog(this,
//                 ex.getMessage(),
//                 "Operation Not Allowed",
//                 JOptionPane.ERROR_MESSAGE);
//         this.dispose();
//     }



//     //////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
//     //    BankFacade.getInstance().saveAccountsToTxt();

//     //     JOptionPane.showMessageDialog(this, "Deposit Successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
//     //     this.dispose();
// }
// }
// package gui;

// import javax.swing.*;
// import javax.swing.border.EmptyBorder;
// import java.awt.*;
// import banking_system.BankFacade;
// import accounts.Account;
// import java.util.LinkedHashMap;
// import java.util.Map;

// // تم التغيير من JFrame إلى JPanel ليتم عرضه داخل القسم اليميني في MainFrame
// public class DepositFrame extends JPanel {

//     private JTextField txtAmount;
//     private JComboBox<String> cmbAccounts;
//     private Map<String, String> ownerToId = new LinkedHashMap<>();

//     public DepositFrame() {
//         // إعدادات اللوحة
//         setLayout(new GridBagLayout());
//         setOpaque(false); // للحفاظ على تناسق الخلفية مع MainFrame
//         GridBagConstraints gbc = new GridBagConstraints();
//         gbc.insets = new Insets(15, 15, 15, 15);
//         gbc.fill = GridBagConstraints.HORIZONTAL;

//         // --- العنوان العلوي ---
//         JLabel lblHeader = new JLabel("Deposit Money");
//         lblHeader.setFont(new Font("SansSerif", Font.BOLD, 22));
//         lblHeader.setForeground(new Color(44, 62, 80));
//         gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
//         gbc.anchor = GridBagConstraints.CENTER;
//         add(lblHeader, gbc);

//         // إعادة الضبط للمدخلات
//         gbc.gridwidth = 1;
//         gbc.anchor = GridBagConstraints.WEST;

//         // تعبئة البيانات من الـ Facade
//         for (Account acc : BankFacade.getInstance().getAccountsMap().values()) {
//             ownerToId.put(acc.getOwnerName(), acc.getId());
//         }

//         cmbAccounts = new JComboBox<>(ownerToId.keySet().toArray(new String[0]));
//         txtAmount = new JTextField(15);
//         JButton btnDeposit = new JButton("Confirm Deposit");
//         stylePrimaryButton(btnDeposit);

//         // إضافة العناصر للواجهة
//         addLabelAndComponent("Select Owner Name:", cmbAccounts, 1, gbc);
//         addLabelAndComponent("Amount to Deposit:", txtAmount, 2, gbc);

//         // إضافة زر الإيداع
//         gbc.gridx = 1; gbc.gridy = 3;
//        // gbc.marginTop = 20;
//         add(btnDeposit, gbc);

//         // الأحداث
//         btnDeposit.addActionListener(e -> depositMoney());
//     }

//     private void addLabelAndComponent(String labelText, JComponent component, int row, GridBagConstraints gbc) {
//         gbc.gridx = 0; gbc.gridy = row;
//         JLabel label = new JLabel(labelText);
//         label.setFont(new Font("SansSerif", Font.BOLD, 14));
//         add(label, gbc);

//         gbc.gridx = 1;
//         add(component, gbc);
//     }

//     private void depositMoney() {
//         String owner = (String) cmbAccounts.getSelectedItem();
//         String amtStr = txtAmount.getText().trim();

//         if (owner == null) {
//             showError("No owner selected.");
//             return;
//         }
//         if (amtStr.isEmpty()) {
//             showError("Please enter an amount.");
//             return;
//         }

//         double amount;
//         try {
//             amount = Double.parseDouble(amtStr);
//         } catch (NumberFormatException ex) {
//             showError("Invalid amount format.");
//             return;
//         }

//         String accountId = ownerToId.get(owner);
//         Account acc = BankFacade.getInstance().getAccount(accountId);

//         try {
//             acc.deposit(amount);
//             utils.AuditLog.log("DEPOSIT", "Account " + acc.getOwnerName() + " deposited " + amount);
//             BankFacade.getInstance().saveAccountsToTxt();
            
//             showSuccess("Deposit Successful!\nNew Balance: " + acc.getBalance());
//             txtAmount.setText(""); // تنظيف الحقل بعد النجاح
            
//         } catch (IllegalStateException ex) {
//             showError("Operation Not Allowed: " + ex.getMessage());
//         }
//     }

//     private void stylePrimaryButton(JButton btn) {
//         btn.setBackground(new Color(46, 204, 113)); // لون أخضر للإيداع
//         btn.setForeground(Color.WHITE);
//         btn.setFont(new Font("SansSerif", Font.BOLD, 14));
//         btn.setFocusPainted(false);
//         btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
//         btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
//     }

//     private void showError(String msg) {
//         JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
//     }

//     private void showSuccess(String msg) {
//         JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
//     }
// }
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