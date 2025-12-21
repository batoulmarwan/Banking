package banking_system;
public class Main {
        public static void main(String[] args) {
            BankFacade facade = BankFacade.getInstance();
            facade.loadAccountsFromTxt();
            utils.AuditLog.loadFromFile();

            new gui.AuthFrame();

            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                facade.saveAccountsToTxt();
            }));
        }
}


