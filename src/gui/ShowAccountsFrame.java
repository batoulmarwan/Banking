// package gui;

// import javax.swing.*;
// import javax.swing.table.DefaultTableModel;
// import java.awt.*;
// import banking_system.BankFacade;
// import accounts.Account;

// public class ShowAccountsFrame extends JFrame {

//     public ShowAccountsFrame() {
//         setTitle("All Accounts");
//         setSize(700, 400);
//         setLocationRelativeTo(null);

//         setStyle();

//         String[] columns = {"ID", "Owner", "Balance", "Type", "State"};

//         DefaultTableModel model = new DefaultTableModel(columns, 0);

//         for (Account acc : BankFacade.getInstance().getAccountsMap().values()) {

//             Object[] row = {
//                     acc.getId(),
//                     acc.getOwnerName(),
//                     String.format("%.2f", acc.getBalance()),
//                     acc.getClass().getSimpleName(),
//                     acc.getState().getClass().getSimpleName()
//             };

//             model.addRow(row);
//         }

//         JTable table = new JTable(model);
//         table.setRowHeight(25);
//         table.setFont(new Font("Segoe UI", Font.PLAIN, 13));

//         JScrollPane scroll = new JScrollPane(table);

//         add(scroll, BorderLayout.CENTER);

//         setVisible(true);
//     }

//     private void setStyle() {
//         Font font = new Font("Segoe UI", Font.PLAIN, 14);
//         UIManager.put("Label.font", font);
//         UIManager.put("Button.font", font);
//         UIManager.put("Table.font", font);
//     }
// }
package gui;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import banking_system.BankFacade;
import accounts.Account;
import accounts.BaseAccount;
import accounts.AccountGroup;
import customer.RecommendationEngine;

public class ShowAccountsFrame extends JFrame {

    public ShowAccountsFrame() {
        setTitle("All Accounts with Recommendations");
        setSize(800, 400);
        setLocationRelativeTo(null);

        setStyle();

        RecommendationEngine engine = new RecommendationEngine();

        String[] columns = {"ID", "Owner", "Balance", "Type", "State", "Recommendation"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);

        for (Account acc : BankFacade.getInstance().getAccountsMap().values()) {

            String recommendation = "";
            if (acc instanceof BaseAccount baseAcc) {
                recommendation = engineText(baseAcc);
            } else if (acc instanceof AccountGroup group) {
                // نجمع توصيات الحسابات الفرعية
                StringBuilder sb = new StringBuilder();
                for (Account child : group.getChildren()) {
                    if (child instanceof BaseAccount baseChild) {
                        sb.append(engineText(baseChild)).append(" | ");
                    }
                }
                recommendation = sb.toString();
            }

            Object[] row = {
                    acc.getId(),
                    acc.getOwnerName(),
                    acc.getBalance(),
                    acc.getClass().getSimpleName(),
                    acc.getState().getClass().getSimpleName(),
                    recommendation
            };

            model.addRow(row);
        }

        JTable table = new JTable(model);
        table.setRowHeight(25);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        // Renderer لتلوين عمود Recommendation حسب الرصيد
        table.getColumn("Recommendation").setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                double balance = Double.parseDouble(table.getValueAt(row, 2).toString());
                if (balance < 100) c.setForeground(Color.RED);
                else if (balance > 1000) c.setForeground(Color.BLUE);
                else c.setForeground(Color.BLACK);
                return c;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        add(scroll, BorderLayout.CENTER);

        setVisible(true);
    }

    // -------------------------
    // نص التوصية لحساب واحد
    // -------------------------
    private String engineText(BaseAccount acc) {
        double balance = acc.getBalance();
        String owner = acc.getOwnerName();
        if (balance > 1000) {
            return "Consider a high-interest savings account.";
        } else if (balance < 100) {
            return "Deposit regularly to maintain minimum balance.";
        } else {
            return "Your balance is healthy. Keep tracking expenses.";
        }
    }

    private void setStyle() {
        Font font = new Font("Segoe UI", Font.PLAIN, 14);
        UIManager.put("Label.font", font);
        UIManager.put("Button.font", font);
        UIManager.put("Table.font", font);
    }
}
