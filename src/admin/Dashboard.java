////
////package admin;
////import transactions.TransactionService;
////import customer.TicketManager;
////import accounts.Account;
////
////import java.util.List;
////
////public class Dashboard {
////
////    private TransactionService txService;
////    private TicketManager ticketManager;
////    private List<Account> accounts;
////
////    public Dashboard(TransactionService txService,
////                     TicketManager ticketManager,
////                     List<Account> accounts) {
////        this.txService = txService;
////        this.ticketManager = ticketManager;
////        this.accounts = accounts;
////    }
////
////    public void show(UserContext ctx) {
////        System.out.println("Welcome " + ctx.getUserId() + " (" + ctx.getRole() + ")");
////
////        switch (ctx.getRole()) {
////            case ADMIN -> showAdminDashboard();
////            case MANAGER -> showManagerDashboard();
////            case TELLER -> showTellerDashboard();
////            case EMPLOYEE -> showEmployeeDashboard();
////        }
////    }
////
////
////
////    private void showAdminDashboard() {
////        System.out.println("=== ADMIN DASHBOARD ===");
////        showSummary();
////        System.out.println("1. Full Reports");
////        System.out.println("2. Manage Users");
////    }
////
////    private void showManagerDashboard() {
////        System.out.println("=== MANAGER DASHBOARD ===");
////        showSummary();
////    }
////
////    private void showTellerDashboard() {
////        System.out.println("=== TELLER DASHBOARD ===");
////    }
////
////    private void showEmployeeDashboard() {
////        System.out.println("=== Employee DASHBOARD ===");
////    }
////
////
////    public void showSummary() {
////        System.out.println("Accounts:");
////        accounts.forEach(acc ->
////                System.out.println(acc.getId() +
////                        " | Owner: " + acc.getOwnerName() +
////                        " | Balance: " + acc.getBalance())
////        );
////
////        System.out.println("\nOpen Tickets:");
////        ticketManager.listTickets();
////    }
////}
//
// package admin;
//
// import transactions.TransactionService;
// import customer.TicketManager;
// import accounts.Account;
//
// import java.util.List;
//
// public class Dashboard {
//
//     private TransactionService txService;
//     private TicketManager ticketManager;
//     private List<Account> accounts;
//
//     public Dashboard(TransactionService txService,
//                      TicketManager ticketManager,
//                      List<Account> accounts) {
//         this.txService = txService;
//         this.ticketManager = ticketManager;
//         this.accounts = accounts;
//     }
//
//     public void show(UserContext ctx) {
//         System.out.println("Welcome " + ctx.getUserId() + " (" + ctx.getRole() + ")");
//
//         switch (ctx.getRole()) {
//             case ADMIN -> showAdminDashboard();
//             case MANAGER -> showManagerDashboard();
//             case TELLER -> showTellerDashboard();
//             case EMPLOYEE -> showEmployeeDashboard();
//         }
//     }
//
//
//
//     private void showAdminDashboard() {
//         System.out.println("=== ADMIN DASHBOARD ===");
//         showSummary();
//         System.out.println("1. Full Reports");
//         System.out.println("2. Manage Users");
//     }
//
//     private void showManagerDashboard() {
//         System.out.println("=== MANAGER DASHBOARD ===");
//         showSummary();
//     }
//
//     private void showTellerDashboard() {
//         System.out.println("=== TELLER DASHBOARD ===");
//     }
//
//     private void showEmployeeDashboard() {
//         System.out.println("=== Employee DASHBOARD ===");
//     }
//
//
//     public void showSummary() {
//         System.out.println("Accounts:");
//         accounts.forEach(acc ->
//                 System.out.println(acc.getId() +
//                         " | Owner: " + acc.getOwnerName() +
//                         " | Balance: " + acc.getBalance())
//         );
//
//         System.out.println("\nOpen Tickets:");
//         ticketManager.listTickets();
//     }
// }
//
