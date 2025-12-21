
package gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import admin.UserContext;
import auth.SessionManager;
import admin.AccessControlService;
import customer.TicketManager;

public class MainFrame extends JFrame {

    private final UserContext ctx;
    private final AccessControlService acs = new AccessControlService();
    private JPanel contentArea; // المنطقة التي تتبدل فيها الواجهات

    public MainFrame(UserContext ctx) {
        this.ctx = ctx;

        // إعدادات النافذة الرئيسية
        setTitle("Banking System - " + ctx.getRole());
        setSize(1200, 800); 
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLayout(new BorderLayout());

        // 1. الشريط الجانبي (Sidebar)
        JPanel sidebar = new JPanel();
        sidebar.setBackground(new Color(25, 35, 50)); 
        sidebar.setPreferredSize(new Dimension(260, getHeight()));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(20, 15, 20, 15));

        JLabel logo = new JLabel("BANK SYSTEM");
        logo.setFont(new Font("SansSerif", Font.BOLD, 22));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(40));

        // 2. منطقة المحتوى (القسم اليميني)
        contentArea = new JPanel(new BorderLayout()); 
        contentArea.setBackground(new Color(245, 247, 250));
        
        // رسالة ترحيب أولية
        JLabel lblWelcome = new JLabel("Welcome to Banking Dashboard", SwingConstants.CENTER);
        lblWelcome.setFont(new Font("SansSerif", Font.ITALIC, 20));
        lblWelcome.setForeground(Color.LIGHT_GRAY);
        contentArea.add(lblWelcome, BorderLayout.CENTER);

        // 3. الشريط العلوي (Top Bar)
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setPreferredSize(new Dimension(getWidth(), 65));
        topBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 230, 230)));

        JLabel userInfo = new JLabel("   Logged in as: " + ctx.getEmail() + " (" + ctx.getRole() + ")");
        userInfo.setFont(new Font("SansSerif", Font.BOLD, 14));
        
        JButton btnLogout = new JButton("Logout");
        styleLogoutButton(btnLogout);

        topBar.add(userInfo, BorderLayout.WEST);
        topBar.add(btnLogout, BorderLayout.EAST);

        // --- أزرار الـ Sidebar بنفس الأسماء الأصلية ---
        TicketManager ticketManager = new TicketManager();

        // ملاحظة: هنا نستدعي نفس الكلاسات ولكن نمررها للميثود التي تضعها في القسم اليميني
        addSidebarButton(sidebar, "Create Account", "createAccount", e -> openInRightPanel(new CreateAccountPanel())); 
        addSidebarButton(sidebar, "Deposit Money", "approveTransaction", e -> openInRightPanel(new DepositFrame()));
        addSidebarButton(sidebar, "Withdraw Money", "approveTransaction", e -> openInRightPanel(new WithdrawFrame()));
        addSidebarButton(sidebar, "Show All Accounts", "viewAccounts", e -> openInRightPanel(new ShowAccountsFrame()));
        addSidebarButton(sidebar, "Support Tickets", "createTicket", e -> openInRightPanel(new SupportTicketsFrame(ticketManager)));
        addSidebarButton(sidebar, "System Logs Dashboard", "viewReports", e -> openInRightPanel(new LogsDashboardFrame()));
        addSidebarButton(sidebar, "Transfer Money", "approveTransaction", e -> openInRightPanel(new TransferPanel()));

        // حدث تسجيل الخروج
        btnLogout.addActionListener(e -> {
            SessionManager.getInstance().clear();
            dispose();
            new AuthFrame();
        });

        add(sidebar, BorderLayout.WEST);
        add(topBar, BorderLayout.NORTH);
        add(contentArea, BorderLayout.CENTER);

        setVisible(true);
    }

    /**
     * ميثود لتبديل المحتوى في القسم اليميني
     */
    private void openInRightPanel(JPanel panel) {
        contentArea.removeAll();
        contentArea.add(panel, BorderLayout.CENTER);
        contentArea.revalidate();
        contentArea.repaint();
    }

    private void addSidebarButton(JPanel panel, String text, String permission, java.awt.event.ActionListener action) {
        if (acs.canPerform(ctx, permission)) {
            JButton btn = new JButton(text);
            btn.setMaximumSize(new Dimension(240, 45));
            btn.setFont(new Font("SansSerif", Font.PLAIN, 14));
            btn.setForeground(new Color(190, 200, 210));
            btn.setBackground(new Color(25, 35, 50));
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setContentAreaFilled(false);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.setHorizontalAlignment(SwingConstants.LEFT);
            
            btn.addActionListener(action);
            
            btn.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    btn.setForeground(Color.WHITE);
                    btn.setOpaque(true);
                    btn.setBackground(new Color(40, 55, 75));
                }
                public void mouseExited(java.awt.event.MouseEvent evt) {
                    btn.setForeground(new Color(190, 200, 210));
                    btn.setOpaque(false);
                }
            });

            panel.add(btn);
            panel.add(Box.createVerticalStrut(8));
        }
    }

    private void styleLogoutButton(JButton btn) {
        btn.setBackground(new Color(231, 76, 60));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(10, 20, 10, 20));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
}