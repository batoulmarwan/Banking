
package gui;

import javax.swing.*;
import java.awt.*;

import admin.UserContext;
import banking_system.BankFacade;
import accounts.Account;
import java.util.LinkedHashMap;
import java.util.Map;

 class TransferPanel extends JPanel {

    private JComboBox<String> cmbFrom, cmbTo;
    private JTextField txtAmount;

    private Map<String, String> ownerToId = new LinkedHashMap<>();
    private UserContext ctx;

     public TransferPanel(UserContext ctx) {
         this.ctx = ctx;
         setLayout(new GridLayout(4, 2, 10, 10));
         setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

         for (Account acc : BankFacade.getInstance().getAccountsMap().values()) {
             ownerToId.put(acc.getOwnerName(), acc.getId());
         }


         cmbFrom = new JComboBox<>(ownerToId.keySet().toArray(new String[0]));
        cmbTo   = new JComboBox<>(ownerToId.keySet().toArray(new String[0]));
        txtAmount = new JTextField();

        JButton btnTransfer = new JButton("Transfer");

        add(new JLabel("From (Owner Name):"));
        add(cmbFrom);

        add(new JLabel("To (Owner Name):"));
        add(cmbTo);

        add(new JLabel("Amount:"));
        add(txtAmount);

        add(new JLabel(""));
        add(btnTransfer);

        btnTransfer.addActionListener(e -> transfer());
    }

    private void transfer() {
        String fromOwner = (String) cmbFrom.getSelectedItem();
        String toOwner   = (String) cmbTo.getSelectedItem();
        String amtStr = txtAmount.getText().trim();

        if (fromOwner.equals(toOwner)) {
            showError("Cannot transfer to the same account.");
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
                showError("Amount must be > 0.");
                return;
            }
        } catch (Exception ex) {
            showError("Invalid amount format.");
            return;
        }

        String fromId = ownerToId.get(fromOwner);
        String toId   = ownerToId.get(toOwner);

        try {
           // BankFacade.getInstance().transfer(fromId, toId, amount);
            BankFacade.getInstance().transfer(ctx, fromId, toId, amount);
            BankFacade.getInstance().saveAccountsToTxt();
            BankFacade.getInstance().saveTransactionsToTxt();

            Account fromAcc = BankFacade.getInstance().getAccount(fromId);
            Account toAcc   = BankFacade.getInstance().getAccount(toId);

            utils.AuditLog.log(
                    "TRANSFER",
                    "From " + fromAcc.getOwnerName() + " to " + toAcc.getOwnerName() + " amount=" + amount
            );

            showSuccess("Transfer Completed!");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showSuccess(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}
