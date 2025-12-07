package banking_system;

import gui.MainFrame;

public class Main {
    public static void main(String[] args) {
      //  new MainFrame();
         BankFacade facade = BankFacade.getInstance();

        // Load data from TXT at startup
        facade.loadAccountsFromTxt();
        utils.AuditLog.loadFromFile(); // Load saved logs

        // Start UI
        new MainFrame();
        // Save on exit (shutdown hook)
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            facade.saveAccountsToTxt();
        }));
    }
}
