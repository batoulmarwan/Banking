
// package banking_system;

// import accounts.Account;
// import adapters.PaymentGateway;
// import adapters.LegacyPaymentAdapter;
// import adapters.LegacyPaymentAPI;
// import notifications.NotificationSubject;
// import notifications.NotificationObserver;
// import transactions.AutoApprovalHandler;
// import transactions.ManagerApprovalHandler;
// import transactions.TellerApprovalHandler;
// import transactions.TransactionService;
// import transactions.ApprovalHandler;
// import utils.AuditLog;

// import java.util.HashMap;
// import java.util.Map;

// public class BankFacade {
//     private final TransactionService txService;
//     private final NotificationSubject notifier;
//     private final ApprovalHandler approvalChain;
//     public final Map<String, Account> accounts = new HashMap<>();
//  private static BankFacade instance;

//     public static BankFacade getInstance() {
//         if (instance == null) {
//             instance = new BankFacade();
//         }
//         return instance;
//     }
//     public BankFacade() {
//         // 1️⃣ إعداد النظام للإشعارات
//         notifier = new NotificationSubject();

//         // 2️⃣ إعداد Payment Gateway (Legacy Adapter)
//         LegacyPaymentAPI legacyAPI = new LegacyPaymentAPI();
//         PaymentGateway gateway = new LegacyPaymentAdapter(legacyAPI);

//         // 3️⃣ بناء Approval Chain: Auto -> Teller -> Manager
//         AutoApprovalHandler auto = new AutoApprovalHandler(1000.0);
//         TellerApprovalHandler teller = new TellerApprovalHandler(10000.0);
//         ManagerApprovalHandler manager = new ManagerApprovalHandler();
//         auto.setNext(teller);
//         teller.setNext(manager);
//         approvalChain = auto;

//         // 4️⃣ إنشاء خدمة المعاملات
//         txService = new TransactionService(approvalChain, notifier, gateway);
//     }

//     // ✅ إضافة Observer للإشعارات
//     public void registerNotifier(NotificationObserver obs) {
//         notifier.addObserver(obs);
//     }

//     // ✅ إضافة حساب إلى النظام
//     public void addAccount(Account account) {
//         accounts.put(account.getId(), account);
//     }

//     // ✅ تنفيذ تحويل بين حسابين
//     public void transfer(String fromId, String toId, double amount) {
//         Account from = accounts.get(fromId);
//         Account to = accounts.get(toId);

//         if (from == null || to == null)
//             throw new RuntimeException("Invalid account: fromId or toId does not exist.");

//         // تحديث الأرصدة
//         from.withdraw(amount);
//         to.deposit(amount);

//         // إنشاء Transaction ومعالجته
//         transactions.Transaction tx = new transactions.Transaction(fromId, toId, amount);
//         AuditLog.log("Facade initiating transfer " + tx.getId());
//         txService.process(tx);
//     }

//     // ✅ الحصول على حساب (مفيد للـ Main أو للاطلاع على الرصيد)
//     public Account getAccount(String accountId) {
//         return accounts.get(accountId);
//     }
// }
package banking_system;
////////////////////////////////

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;


////////////////////////////
import accounts.Account;
import adapters.PaymentGateway;
import adapters.LegacyPaymentAdapter;
import adapters.LegacyPaymentAPI;
import notifications.NotificationSubject;
import notifications.NotificationObserver;
import transactions.AutoApprovalHandler;
import transactions.ManagerApprovalHandler;
import transactions.TellerApprovalHandler;
import transactions.Transaction;
import transactions.TransactionService;
import transactions.ApprovalHandler;
import utils.AuditLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BankFacade {

    private final TransactionService txService;
    private final NotificationSubject notifier;
    private final ApprovalHandler approvalChain;
    public final Map<String, Account> accounts = new HashMap<>();

    // 🔥 Singleton Instance
    private static BankFacade instance;

    public static BankFacade getInstance() {
        if (instance == null) {
            instance = new BankFacade();
        }
        return instance;
    }

    // 🔥 Getter مهم للواجهات GUI
    public Map<String, Account> getAccountsMap() {
        return accounts;
    }

    public BankFacade() {
        // 1️⃣ إعداد النظام للإشعارات
        notifier = new NotificationSubject();

        // 2️⃣ إعداد Payment Gateway (Legacy Adapter)
        LegacyPaymentAPI legacyAPI = new LegacyPaymentAPI();
        PaymentGateway gateway = new LegacyPaymentAdapter(legacyAPI);

        // 3️⃣ بناء Approval Chain: Auto -> Teller -> Manager
        AutoApprovalHandler auto = new AutoApprovalHandler(1000.0);
        TellerApprovalHandler teller = new TellerApprovalHandler(10000.0);
        ManagerApprovalHandler manager = new ManagerApprovalHandler();
        auto.setNext(teller);
        teller.setNext(manager);
        approvalChain = auto;

        // 4️⃣ إنشاء خدمة المعاملات
        txService = new TransactionService(approvalChain, notifier, gateway);
    }

    // إضافة Observer للإشعارات
    public void registerNotifier(NotificationObserver obs) {
        notifier.addObserver(obs);
    }

    // إضافة حساب للنظام
    public void addAccount(Account account) {
        accounts.put(account.getId(), account);
    }

    // تنفيذ عملية تحويل بين حسابين
    public void transfer(String fromId, String toId, double amount) {
        Account from = accounts.get(fromId);
        Account to = accounts.get(toId);

        if (from == null || to == null)
            throw new RuntimeException("Invalid account: fromId or toId does not exist.");

        from.withdraw(amount);
        to.deposit(amount);

        transactions.Transaction tx = new transactions.Transaction(fromId, toId, amount);
     //==================================================    // ⭐⭐ حفظ المعاملة
      addTransaction(tx);
        AuditLog.log("Facade initiating transfer " + tx.getId());
        txService.process(tx);
    }
//============================================================================================================================



public void approveTransaction(transactions.Transaction tx) {
    try {
        approvalChain.approve(tx);
        AuditLog.log("APPROVAL", "Transaction approved by facade: " + tx.id);
    } catch (Exception e) {
        AuditLog.log("ERROR", "Approval failed for tx " + tx.id + ": " + e.getMessage());
        throw e;
    }
}

private final List<Transaction> transactions = new ArrayList<>();

public void addTransaction(Transaction tx) {
    transactions.add(tx);
}

public List<Transaction> getTransactions() {
    return transactions;
}

public Transaction findTransaction(String id) {
    for (Transaction t : transactions) {
        if (t.id.equals(id)) return t;
    }
    return null;
}

public void saveTransactionsToTxt() {
    try (FileWriter fw = new FileWriter("transactions.txt")) {
        for (Transaction t : transactions) {
            fw.write(
                    t.id + ";" +
                    t.fromAccountId + ";" +
                    t.toAccountId + ";" +
                    t.amount + ";" +
                    t.getStage() + ";" +
                    t.getStatus() + ";" +
                    t.createdAt + "\n"
            );
        }
        fw.flush();
    } catch (Exception e) {
        e.printStackTrace();
    }
}
public void loadTransactionsFromTxt() {
    File f = new File("transactions.txt");
    if (!f.exists()) return;

    try (BufferedReader br = new BufferedReader(new FileReader(f))) {
        String line;
        while ((line = br.readLine()) != null) {
            String[] p = line.split(";");
            if (p.length < 7) continue;

            Transaction t = new Transaction(p[1], p[2], Double.parseDouble(p[3]));
            t.id = p[0];
            t.setStage(p[4]);
            t.setStatus(p[5]);
            transactions.add(t);
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
}


//====================================================================================================================================



// الحصول على حساب واحد
    public Account getAccount(String accountId) {
        return accounts.get(accountId);
    }
    /////////////////////////////////
// Save all accounts to a simple TXT file (one account per line)
public void saveAccountsToTxt() {
    try (FileWriter fw = new FileWriter("accounts.txt")) {
        for (Account acc : accounts.values()) {
            String type = acc.getClass().getSimpleName();
            double rate = 0.0;
            // try to get rate if account has it
            try {
                // SavingsAccount, InvestmentAccount, LoanAccount may expose methods to get rate
                if (acc instanceof accounts.SavingsAccount) {
                    // assuming method getInterestStrategy exists and returning SimpleInterestStrategy with getRate()
                    // if your classes differ, adapt accordingly (or store 0)
                    // Here we attempt reflection-free safe cast if you provided getter
                    // If you don't have getter, leave rate=0
                }
            } catch (Exception ignored) {}

            // Compose line: id;owner;balance;type;rate
            String line = acc.getId() + ";" +
                          acc.getOwnerName() + ";" +
                          acc.getBalance() + ";" +
                          type + ";" +
                          rate + "\n";
            fw.write(line);
        }
        fw.flush();
        System.out.println("Accounts saved to accounts.txt");
    } catch (Exception e) {
        e.printStackTrace();
    }
}

// Load accounts from the TXT file
public void loadAccountsFromTxt() {
    try {
        File file = new File("accounts.txt");
        if (!file.exists()) return; // nothing to load first run

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            accounts.clear();
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(";");
                if (parts.length < 4) continue; // malformed
                String id = parts[0];
                String owner = parts[1];
                double balance = 0.0;
                try { balance = Double.parseDouble(parts[2]); } catch (Exception ignored) {}
                String type = parts[3];
                double rate = 0.0;
                if (parts.length >= 5) {
                    try { rate = Double.parseDouble(parts[4]); } catch (Exception ignored) {}
                }

                Account acc = null;
                switch (type) {
                    case "SavingsAccount":
                        acc = new accounts.SavingsAccount(id, owner, new interest.SimpleInterestStrategy(rate));
                        break;
                    case "CheckingAccount":
                        acc = new accounts.CheckingAccount(id, owner);
                        break;
                    case "LoanAccount":
                        acc = new accounts.LoanAccount(id, owner, new interest.LoanInterestStrategy(rate));
                        break;
                    case "InvestmentAccount":
                        acc = new accounts.InvestmentAccount(id, owner, new interest.SimpleInterestStrategy(rate));
                        break;
                    default:
                        // unknown type: skip
                        continue;
                }

                // set state active by default (or you can encode state in file if needed)
                acc.setState(new accounts.state.ActiveState());

                // restore balance by depositing the amount (uses existing deposit logic)
                if (balance != 0.0) acc.deposit(balance);

                accounts.put(id, acc);
            }
        }

        System.out.println("Accounts loaded from accounts.txt");
    } catch (Exception e) {
        e.printStackTrace();
    }
}

    //////////////////////////////////
}
