package gui;

import accounts.*;
import accounts.state.ActiveState;
import banking_system.BankFacade;
import interest.LoanInterestStrategy;
import interest.SimpleInterestStrategy;
import utils.AuditLog;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class CreateAccountPanel extends JPanel {

    private JComboBox<String> cmbMode;
    private JComboBox<String> cmbType;

    private JTextField txtGroupId;
    private JTextField txtId;
    private JTextField txtOwner;
    private JTextField txtRate;

    private JButton btnAddToGroup;
    private JButton btnSelectExisting; // التعديل 1: زر اختيار الحسابات الموجودة
    private JButton btnConfirmGroup;
    private JButton btnCreate;

    private DefaultListModel<String> groupListModel;
    private JList<String> lstGroupAccounts;

    private List<Account> tempGroupAccounts = new ArrayList<>();

    public CreateAccountPanel() {
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(20, 20, 20, 20));
        JPanel container = new JPanel(new GridBagLayout());
        add(container, BorderLayout.CENTER);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel header = new JLabel("Create Bank Account");
        header.setFont(new Font("SansSerif", Font.BOLD, 20));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        container.add(header, gbc);

        gbc.gridwidth = 1;

        cmbMode = new JComboBox<>(new String[]{"Individual", "Group"});
        cmbType = new JComboBox<>(new String[]{
                "Savings", "Checking", "Loan", "Investment"
        });

        txtGroupId = new JTextField("GRP-01");
        txtId = new JTextField();
        txtOwner = new JTextField();
        txtRate = new JTextField();

        btnAddToGroup = new JButton("Add New to Group");
        btnSelectExisting = new JButton("Select Existing Accounts"); // التعديل 2: تعريف الزر
        btnConfirmGroup = new JButton("Confirm Group");
        btnCreate = new JButton("Create Account");

        groupListModel = new DefaultListModel<>();
        lstGroupAccounts = new JList<>(groupListModel);

        addRow(container, gbc, 1, "Mode:", cmbMode);
        addRow(container, gbc, 2, "Group ID:", txtGroupId);
        addRow(container, gbc, 3, "Account Type:", cmbType);
        addRow(container, gbc, 4, "Account ID:", txtId);
        addRow(container, gbc, 5, "Owner Name:", txtOwner);
        addRow(container, gbc, 6, "Interest Rate (%):", txtRate);

        // التعديل 3: إضافة الأزرار الجديدة للواجهة في مود المجموعة
        gbc.gridx = 1;
        gbc.gridy = 7;
        container.add(btnAddToGroup, gbc);

        gbc.gridy = 8;
        container.add(btnSelectExisting, gbc);

        gbc.gridy = 9;
        container.add(btnConfirmGroup, gbc);

        gbc.gridy = 10;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.ipady = 80;
        container.add(new JScrollPane(lstGroupAccounts), gbc);

        gbc.gridy = 11;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.ipady = 0;
        container.add(btnCreate, gbc);

        stylePrimaryButton(btnCreate);
        styleSecondaryButton(btnAddToGroup);
        styleSecondaryButton(btnSelectExisting); // ستايل الزر الجديد
        styleSecondaryButton(btnConfirmGroup);

        toggleMode();
        toggleRate();

        // الأحداث (Events)
        cmbMode.addActionListener(e -> toggleMode());
        cmbType.addActionListener(e -> toggleRate());
        btnAddToGroup.addActionListener(e -> addToGroup());
        btnSelectExisting.addActionListener(e -> showExistingAccountsDialog()); // التعديل 4: حدث الاختيار
        btnConfirmGroup.addActionListener(e -> confirmGroup());
        btnCreate.addActionListener(e -> createIndividual());
    }

    private void addRow(JPanel p, GridBagConstraints gbc, int row, String label, JComponent comp) {
        gbc.gridx = 0;
        gbc.gridy = row;
        p.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        p.add(comp, gbc);
    }

    private void toggleMode() {
        boolean isGroup = cmbMode.getSelectedItem().equals("Group");

        txtGroupId.setEnabled(isGroup);
        btnAddToGroup.setVisible(isGroup);
        btnSelectExisting.setVisible(isGroup); // التعديل 5
        btnConfirmGroup.setVisible(isGroup);
        lstGroupAccounts.setVisible(isGroup);

        btnCreate.setVisible(!isGroup);
    }

    private void toggleRate() {
        String type = (String) cmbType.getSelectedItem();
        boolean show = type.equals("Savings") || type.equals("Investment") || type.equals("Loan");
        txtRate.setEnabled(show);
        if (!show) txtRate.setText("0");
    }

    // التعديل 6: الميثود التي تفتح نافذة لاختيار الحسابات المخزنة مسبقاً
    private void showExistingAccountsDialog() {
        List<Account> allAccounts = BankFacade.getInstance().getIndividualAccounts();

        if (allAccounts.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No existing individual accounts found!");
            return;
        }

        DefaultListModel<String> dialogModel = new DefaultListModel<>();
        for (Account acc : allAccounts) {
            dialogModel.addElement(acc.getId() + " (" + acc.getOwnerName() + ")");
        }

        JList<String> list = new JList<>(dialogModel);
        list.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);

        int result = JOptionPane.showConfirmDialog(this, new JScrollPane(list), 
                     "Select Accounts to add to Group", JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            int[] selectedIndices = list.getSelectedIndices();
            for (int index : selectedIndices) {
                Account selectedAcc = allAccounts.get(index);
                if (!tempGroupAccounts.contains(selectedAcc)) {
                    tempGroupAccounts.add(selectedAcc);
                    groupListModel.addElement(selectedAcc.getId() + " - " + selectedAcc.getOwnerName() + " (Existing)");
                }
            }
        }
    }

    private Account buildAccount() {
        String type = (String) cmbType.getSelectedItem();
        String id = txtId.getText().trim();
        String owner = txtOwner.getText().trim();
        String rateTxt = txtRate.getText().trim();

        if (id.isEmpty() || owner.isEmpty())
            throw new RuntimeException("Missing required fields");

        double rate = 0;
        if (txtRate.isEnabled()) {
            try { rate = Double.parseDouble(rateTxt); }
            catch (Exception e) { throw new RuntimeException("Invalid rate"); }
        }

        return switch (type) {
            case "Savings" -> new SavingsAccount(id, owner, new SimpleInterestStrategy(rate));
            case "Checking" -> new CheckingAccount(id, owner);
            case "Loan" -> new LoanAccount(id, owner, new LoanInterestStrategy(rate));
            case "Investment" -> new InvestmentAccount(id, owner, new SimpleInterestStrategy(rate));
            default -> null;
        };
    }

    private void addToGroup() {
        try {
            Account acc = buildAccount();
            acc.setState(new ActiveState());
            tempGroupAccounts.add(acc);
            groupListModel.addElement(acc.getId() + " - " + acc.getOwnerName() + " (New)");
            clearInputs();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void confirmGroup() {
    if (tempGroupAccounts.size() < 2) {
        JOptionPane.showMessageDialog(this, "A group must have at least 2 accounts!", "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }

    String groupId = txtGroupId.getText().trim();
    if (groupId.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Invalid group id!", "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }

    AccountGroup group = new AccountGroup(groupId);

    // --- التعديل هنا ---
    for (Account acc : tempGroupAccounts) {
        // التحقق: إذا كان الحساب جديداً ولم يُضف للفاساد مسبقاً، نقوم بإضافته الآن
        // هذا يضمن ظهوره في الجدول (Dashboard) واستلامه للأموال
        if (BankFacade.getInstance().getAccount(acc.getId()) == null) {
            BankFacade.getInstance().addAccount(acc, false, false);
        }
        
        // إضافة الحساب للمجموعة (سواء كان قديماً أو جديداً)
        group.add(acc);
    }
    // ------------------

    // إضافة المجموعة نفسها كحساب رئيسي في الفاساد
    BankFacade.getInstance().addAccount(group, false, false);
    
    // حفظ التغييرات في الملف
    BankFacade.getInstance().saveAccountsToTxt();
    
    AuditLog.log("GROUP_CREATED", "Group " + groupId + " registered with " + tempGroupAccounts.size() + " members.");

    // تنظيف البيانات
    tempGroupAccounts.clear();
    groupListModel.clear();
    clearInputs();
    
    JOptionPane.showMessageDialog(this, "Group and its members created successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
}

    private void createIndividual() {
        try {
            Account acc = buildAccount();
            acc.setState(new ActiveState());
            BankFacade.getInstance().addAccount(acc, false, false);
            BankFacade.getInstance().saveAccountsToTxt();
            AuditLog.log("ACCOUNT", "Created account " + acc.getId());
            clearInputs();
            JOptionPane.showMessageDialog(this, "Account Created!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearInputs() {
        txtId.setText("");
        txtOwner.setText("");
        txtRate.setText("");
    }

    private void stylePrimaryButton(JButton b) {
        b.setBackground(new Color(0, 123, 255));
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
    }

    private void styleSecondaryButton(JButton b) {
        b.setBackground(new Color(46, 204, 113));
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
    }
}