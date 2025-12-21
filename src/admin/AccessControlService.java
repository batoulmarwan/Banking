package admin;

public class AccessControlService {

    public boolean canPerform(UserContext ctx, String action) {
        if (ctx == null) return false;

        switch (ctx.getRole()) {

            case ADMIN:
                return   action.equals("paySalaries");

            case MANAGER:
                return action.equals("createAccount")
                        || action.equals("approveTransaction")
                        || action.equals("viewReports")
                        || action.equals("viewAccounts")
                        || action.equals("createTicket");

            case TELLER:
                return action.equals("approveTransaction")
                        || action.equals("viewAccounts")
                        || action.equals("createTicket");

            case EMPLOYEE:
                return action.equals("createAccount")
                        || action.equals("approveTransaction")
                        || action.equals("viewReports")
                        || action.equals("viewAccounts")
                        || action.equals("createTicket");

            default:
                return false;
        }
    }
}
