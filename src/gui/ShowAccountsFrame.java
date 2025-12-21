
package gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Locale;

import banking_system.BankFacade;
import accounts.*;
import accounts.state.*;

public class ShowAccountsFrame extends JPanel {

    private JTable table;
    private DefaultTableModel model;

    public ShowAccountsFrame() {
        // إعدادات اللوحة الرئيسية
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setOpaque(false);

        // العنوان العلوي للوحة
        JLabel lblTitle = new JLabel("Accounts Management Dashboard");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblTitle.setForeground(new Color(44, 62, 80));
        add(lblTitle, BorderLayout.NORTH);

        initTable();
        initButtons();
    }

    private void initTable() {
        String[] columns = {
                "ID", "Owner", "Balance", "Type",
                "State", "Interest / Return", "Recommendation"
        };

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // جعل الجدول للقراءة فقط
            }
        };

        refreshTable();

        table = new JTable(model);
        table.setRowHeight(35); // زيادة الارتفاع لسهولة القراءة
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 14));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // تلوين عمود التوصيات بناءً على الرصيد
        table.getColumn("Recommendation").setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                try {
                    double balance = Double.parseDouble(table.getValueAt(row, 2).toString());
                    if (balance < 100) c.setForeground(new Color(192, 57, 43)); // أحمر غامق
                    else if (balance > 1000) c.setForeground(new Color(41, 128, 185)); // أزرق
                    else c.setForeground(new Color(39, 174, 96)); // أخضر
                } catch (Exception e) {
                    c.setForeground(Color.BLACK);
                }
                
                if (isSelected) c.setBackground(new Color(230, 240, 250));
                else c.setBackground(Color.WHITE);
                
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        add(scrollPane, BorderLayout.CENTER);
    }

    private void initButtons() {
        // إنشاء الأزرار
        JButton btnRemove = new JButton("Remove");
        JButton btnActive = new JButton("Set Active");
        JButton btnFreeze = new JButton("Freeze");
        JButton btnSuspend = new JButton("Suspend");
        JButton btnClose = new JButton("Close");
        JButton btnRefresh = new JButton("Refresh");

        // تنسيق الأزرار بالألوان الأصلية
        styleButton(btnRemove, new Color(178, 34, 34));
        styleButton(btnActive, new Color(46, 139, 87));
        styleButton(btnFreeze, new Color(70, 130, 180));
        styleButton(btnSuspend, new Color(255, 165, 0));
        styleButton(btnClose, new Color(105, 105, 105));
        styleButton(btnRefresh, new Color(60, 60, 60));

        // الأحداث
        btnRemove.addActionListener(e -> removeAccount());
        btnActive.addActionListener(e -> changeState(new ActiveState()));
        btnFreeze.addActionListener(e -> changeState(new FrozenState()));
        btnSuspend.addActionListener(e -> changeState(new SuspendedState()));
        btnClose.addActionListener(e -> changeState(new ClosedState()));
        btnRefresh.addActionListener(e -> refreshTable());

        // لوحة الأزرار في الأسفل
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        bottom.setOpaque(false);
        bottom.add(btnRefresh);
        bottom.add(new JSeparator(JSeparator.VERTICAL));
        bottom.add(btnActive);
        bottom.add(btnFreeze);
        bottom.add(btnSuspend);
        bottom.add(btnClose);
        bottom.add(btnRemove);

        add(bottom, BorderLayout.SOUTH);
    }

    private void changeState(AccountState newState) {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select an account from the table first.");
            return;
        }

        String id = table.getValueAt(row, 0).toString();
        Account acc = BankFacade.getInstance().getAccount(id);

        // if (acc instanceof BaseAccount baseAcc) {
        //     baseAcc.setState(newState);
        //     BankFacade.getInstance().saveAccountsToTxt();
        //     refreshTable();
        //     JOptionPane.showMessageDialog(this, "Account state updated to: " + newState.getClass().getSimpleName());
        // }
        if (acc != null) {
    acc.setState(newState);  // هذا سيغير الحالة لأي نوع: BaseAccount أو AccountGroup
    BankFacade.getInstance().saveAccountsToTxt();
    refreshTable();
    JOptionPane.showMessageDialog(this, "Account state updated to: " + newState.getClass().getSimpleName());
}

    }

    private void removeAccount() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an account first");
            return;
        }

        String id = table.getValueAt(row, 0).toString();
        int confirm = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to permanently remove account " + id + "?", 
                "Confirm Removal", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            BankFacade.getInstance().removeAccount(id);
            refreshTable();
        }
    }

    private void refreshTable() {
        model.setRowCount(0);
        for (Account acc : BankFacade.getInstance().getAccountsMap().values()) {
            double interestOrReturn = BankFacade.getInstance().getInterestOrReturn(acc.getId());
            Object[] row = {
                    acc.getId(),
                    acc.getOwnerName(),
                    acc.getBalance(),
                    acc.getClass().getSimpleName(),
                    acc.getState().getClass().getSimpleName(),
                    String.format(Locale.US, "%.2f", interestOrReturn),
                    getRecommendation(acc.getBalance(), interestOrReturn)
            };
            model.addRow(row);
        }
    }

    private String getRecommendation(double balance, double interest) {
        if (balance < 100) return "Low balance: Deposit required.";
        else if (balance > 1000 && interest > 0) return "Good standing: High investment potential.";
        else return "Balance is healthy.";
    }

    private void styleButton(JButton b, Color c) {
        b.setBackground(c);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
    }
}