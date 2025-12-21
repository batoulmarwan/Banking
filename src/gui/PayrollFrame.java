package gui;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

import accounts.Account;
import banking_system.BankFacade;
import payroll.PayrollService;

public class PayrollFrame extends JFrame {

    private JTextField txtAccountId;
    private JTextField txtBonus;
    private JPanel panelFields;

    public PayrollFrame() {
        setTitle("Payroll System");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(4, 1, 10, 10));

        PayrollService payroll = new PayrollService();


        JButton btnPayAll = new JButton("Pay All Salaries");
        JButton btnPaySelected = new JButton("Pay Selected Account");

        JPanel panelButtons = new JPanel(new GridLayout(1, 2, 10, 10));
        panelButtons.add(btnPayAll);
        panelButtons.add(btnPaySelected);
        add(panelButtons);

        panelFields = new JPanel(new GridLayout(2, 2, 5, 5));
        panelFields.add(new JLabel("Account ID:"));
        txtAccountId = new JTextField();
        panelFields.add(txtAccountId);

        panelFields.add(new JLabel("Bonus (optional):"));
        txtBonus = new JTextField();
        panelFields.add(txtBonus);

        panelFields.setVisible(false);
        add(panelFields);

        JPanel panelExecute = new JPanel(new GridLayout(1, 2, 10, 10));
        JButton btnSalaryOnly = new JButton("Pay Salary Only");
        JButton btnBonusOnly = new JButton("Pay Bonus Only");
        panelExecute.add(btnSalaryOnly);
        panelExecute.add(btnBonusOnly);
        add(panelExecute);

        btnPayAll.addActionListener(e -> {
            panelFields.setVisible(false);
            Map<Account, Double> allSalaries = new HashMap<>();
            BankFacade.getInstance().getAccountsMap().values().forEach(acc -> {
                if (!acc.getState().getClass().getSimpleName().equals("FrozenState")) {
                    allSalaries.put(acc, 1000.0);
                }
            });
            payroll.paySalary(allSalaries);
            JOptionPane.showMessageDialog(this, "Salaries paid to all eligible accounts!");
        });

        btnPaySelected.addActionListener(e -> panelFields.setVisible(true));

        btnSalaryOnly.addActionListener(e -> {
            String accountId = txtAccountId.getText().trim();
            if (accountId.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter an Account ID!");
                return;
            }
            Account acc = BankFacade.getInstance().getAccount(accountId);
            if (acc == null) {
                JOptionPane.showMessageDialog(this, "Account not found!");
                return;
            }
            Map<Account, Double> salaries = new HashMap<>();
            salaries.put(acc, 1000.0);
            payroll.paySalary(salaries);
            JOptionPane.showMessageDialog(this, "Salary paid to " + acc.getOwnerName());
        });

        btnBonusOnly.addActionListener(e -> {
            String accountId = txtAccountId.getText().trim();
            if (accountId.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter an Account ID!");
                return;
            }
            Account acc = BankFacade.getInstance().getAccount(accountId);
            if (acc == null) {
                JOptionPane.showMessageDialog(this, "Account not found!");
                return;
            }

            double bonus = 0;
            try {
                bonus = Double.parseDouble(txtBonus.getText());
            } catch (Exception ignored) {}

            payroll.payBonus(acc, bonus);
            JOptionPane.showMessageDialog(this, "Bonus paid to " + acc.getOwnerName());
        });

        setVisible(true);
    }
}
