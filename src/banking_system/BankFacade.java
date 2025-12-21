package banking_system;

import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

import accounts.Account;
import accounts.AccountGroup;
import accounts.CheckingAccount;
import accounts.InvestmentAccount;
import accounts.LoanAccount;
import accounts.SavingsAccount;
import accounts.decorator.OverdraftProtection;
import accounts.decorator.PremiumAccountFeature;
import adapters.PaymentGateway;
import adapters.LegacyPaymentAdapter;
import adapters.LegacyPaymentAPI;
import notifications.NotificationObserver;
import notifications.NotificationSubject;
import transactions.*;
import utils.AuditLog;
import interest.SimpleInterestStrategy;
import interest.LoanInterestStrategy;

public class BankFacade {

    private final TransactionService txService;
    private final NotificationSubject notifier;
    private final ApprovalHandler approvalChain;
    public final Map<String, Account> accounts = new HashMap<>();
    private static BankFacade instance;

    public static BankFacade getInstance() {
        if (instance == null) {
            instance = new BankFacade();
        }
        return instance;
    }

    public Map<String, Account> getAccountsMap() {
        return accounts;
    }

    public BankFacade() {
        notifier = new NotificationSubject();
        LegacyPaymentAPI legacyAPI = new LegacyPaymentAPI();
        PaymentGateway gateway = new LegacyPaymentAdapter(legacyAPI);
        AutoApprovalHandler auto = new AutoApprovalHandler(1000.0);
        TellerApprovalHandler teller = new TellerApprovalHandler(10000.0);
        ManagerApprovalHandler manager = new ManagerApprovalHandler();
        auto.setNext(teller);
        teller.setNext(manager);
        approvalChain = auto;
        txService = new TransactionService(approvalChain, notifier, gateway);
    }

    public void registerNotifier(NotificationObserver obs) {
        notifier.addObserver(obs);
    }

    // -------------------------------
    // إضافة الحساب مع إمكانية تغليفه بـ Decorator
    // -------------------------------
    public void addAccount(Account account, boolean isOverdraft, boolean isPremium) {
        if (isOverdraft) {
            account = new OverdraftProtection(account);
        }
        if (isPremium) {
            account = new PremiumAccountFeature(account);
        }
        accounts.put(account.getId(), account);
    }

    // -------------------------------
    // العمليات المالية
    // -------------------------------
    public void transfer(String fromId, String toId, double amount) {
        Account from = accounts.get(fromId);
        Account to = accounts.get(toId);

        if (from == null || to == null)
            throw new RuntimeException("Invalid account: fromId or toId does not exist.");

        Transaction tx = new Transaction(fromId, toId, amount);
        addTransaction(tx);
        AuditLog.log("Facade initiating transfer " + tx.getId());
        txService.process(tx);
        if (tx.getStatus().equals("APPROVED")) {
            from.withdraw(amount);
            to.deposit(amount);
            AuditLog.log("Transfer completed for tx " + tx.id);
        } else {
            AuditLog.log("Transfer not approved for tx " + tx.id);
        }
    }

    public void approveTransaction(Transaction tx) {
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

    // -------------------------------
    // حفظ وتحميل العمليات
    // -------------------------------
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

    public Account getAccount(String accountId) {
        return accounts.get(accountId);
    }
public List<Account> getAllAccounts() {
    return new ArrayList<>(accounts.values());
}

/**
 * جلب الحسابات الفردية فقط (بدون المجموعات) 
 * مفيد جداً عند إنشاء مجموعة جديدة لمنع إضافة مجموعة داخل مجموعة بشكل غير مقصود
 */
public List<Account> getIndividualAccounts() {
    return accounts.values().stream()
            .filter(acc -> !(acc instanceof AccountGroup))
            .collect(Collectors.toList());
}
    

// public void saveAccountsToTxt() {
//     try (FileWriter fw = new FileWriter("accounts.txt")) {
//         for (Account acc : accounts.values()) {
//             String type = acc.getClass().getSimpleName();
//             String state = acc.getState().getClass().getSimpleName();
            
//             // إذا كان الحساب مجموعة، نجمع معرفات الأعضاء في نص واحد
//             String extraData = "0.0"; // الافتراضي للـ Rate
//             if (acc instanceof AccountGroup group) {
//                 StringBuilder ids = new StringBuilder();
//                 List<Account> children = group.getChildren();
//                 for (int i = 0; i < children.size(); i++) {
//                     ids.append(children.get(i).getId());
//                     if (i < children.size() - 1) ids.append(",");
//                 }
//                 extraData = ids.toString(); // نخزن الـ IDs هنا بدلاً من الـ Rate
//             } else if (acc instanceof SavingsAccount || acc instanceof LoanAccount || acc instanceof InvestmentAccount) {
//                 // هنا يمكنك وضع منطق لجلب الـ Rate الفعلي إذا كان متاحاً
//                 extraData = "0.0"; 
//             }

//             String line = acc.getId() + ";" +
//                           acc.getOwnerName() + ";" +
//                           acc.getBalance() + ";" +
//                           type + ";" +
//                           extraData + ";" +
//                           state + "\n";
//             fw.write(line);
//         }
//         fw.flush();
//     } catch (Exception e) {
//         e.printStackTrace();
//     }
// }

public void saveAccountsToTxt() {
    try (FileWriter fw = new FileWriter("accounts.txt")) {
        for (Account acc : accounts.values()) {
            String type = acc.getClass().getSimpleName();
            String state = acc.getState().getClass().getSimpleName();

            String extraData = "0.0"; // الافتراضي
            if (acc instanceof AccountGroup group) {
                StringBuilder ids = new StringBuilder();
                List<Account> children = group.getChildren();
                for (int i = 0; i < children.size(); i++) {
                    ids.append(children.get(i).getId());
                    if (i < children.size() - 1) ids.append(",");
                }
                extraData = ids.toString(); // تخزين الـ IDs للأعضاء
            } else if (acc instanceof SavingsAccount sa) {
                extraData = String.valueOf(sa.getInterestRate());
            } 

            String line = acc.getId() + ";" +
                          acc.getOwnerName() + ";" +
                          acc.getBalance() + ";" +
                          type + ";" +
                          extraData + ";" +
                          state + "\n";
            fw.write(line);
        }
        fw.flush();
    } catch (Exception e) {
        e.printStackTrace();
    }
}

    public void loadAccountsFromTxt() {
    File file = new File("accounts.txt");
    if (!file.exists()) return;

    List<String[]> groupDataList = new ArrayList<>(); // لتخزين بيانات المجموعات مؤقتاً

    try (BufferedReader br = new BufferedReader(new FileReader(file))) {
        accounts.clear();
        String line;
        while ((line = br.readLine()) != null) {
            String[] parts = line.split(";");
            if (parts.length < 6) continue;

            String id = parts[0];
            String owner = parts[1];
            double balance = Double.parseDouble(parts[2]);
            String type = parts[3];
            String extra = parts[4]; // قد تكون Rate أو قائمة IDs
            String stateName = parts[5];

            if (type.equals("AccountGroup")) {
                // نؤجل إنشاء المجموعة للمرحلة الثانية
                groupDataList.add(parts);
                continue;
            }

            // إنشاء الحسابات الفردية (كما في كودك السابق)
            Account acc = createIndividualAccount(type, id, owner, extra);
            if (acc != null) {
                if (balance != 0) acc.deposit(balance);
                applyState(acc, stateName);
                accounts.put(id, acc);
            }
        }

        // المرحلة الثانية: إنشاء المجموعات وربط الأعضاء
        for (String[] gParts : groupDataList) {
            AccountGroup group = new AccountGroup(gParts[0]);
            String[] memberIds = gParts[4].split(",");
            for (String mId : memberIds) {
                Account member = accounts.get(mId);
                if (member != null) group.add(member);
            }
            applyState(group, gParts[5]);
            accounts.put(group.getId(), group);
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
}

// ميثود مساعدة للتحميل
private Account createIndividualAccount(String type, String id, String owner, String rateStr) {
    double rate = 0;
    try { rate = Double.parseDouble(rateStr); } catch (Exception e) {}
    
    return switch (type) {
        case "SavingsAccount" -> new SavingsAccount(id, owner, new SimpleInterestStrategy(rate));
        case "CheckingAccount" -> new CheckingAccount(id, owner);
        case "LoanAccount" -> new LoanAccount(id, owner, new LoanInterestStrategy(rate));
        case "InvestmentAccount" -> new InvestmentAccount(id, owner, new SimpleInterestStrategy(rate));
        default -> null;
    };
}


private void applyState(Account acc, String stateName) {
    switch (stateName) {
        case "FrozenState" -> acc.setState(new accounts.state.FrozenState());
        case "SuspendedState" -> acc.setState(new accounts.state.SuspendedState());
        case "ClosedState" -> acc.setState(new accounts.state.ClosedState());
        default -> acc.setState(new accounts.state.ActiveState());
    }
}
    // -------------------------------
    // معالجة العمليات المعلقة
    // -------------------------------
    public void processPendingTransaction(Transaction tx) {
        if (tx.getStatus().equals("APPROVED")) {
            Account from = accounts.get(tx.fromAccountId);
            Account to = accounts.get(tx.toAccountId);
            from.withdraw(tx.amount);
            to.deposit(tx.amount);
            AuditLog.log("Processed pending tx " + tx.id);
        } else {
            AuditLog.log("Rejected pending tx " + tx.id);
        }

        saveAccountsToTxt();
        saveTransactionsToTxt();
    }
    public void removeAccount(String accountId) {
        Account acc = accounts.get(accountId);
        if (acc != null) {
            // إذا الحساب جزء من مجموعة، ممكن تتصرفي حسب المنطق (هنا بس نحذفه من الماب)
            accounts.remove(accountId);
            AuditLog.log("ACCOUNT", "Removed account " + accountId);
            saveAccountsToTxt();
        } else {
            throw new RuntimeException("Account not found: " + accountId);
        }
    }

    public double getInterestOrReturn(String accountId) {
        Account acc = accounts.get(accountId);
        if (acc == null) return 0;

        if (acc instanceof SavingsAccount sa) {
            return sa.calculateInterest();
        } else if (acc instanceof LoanAccount la) {
            return la.calculateInterest();
        } else if (acc instanceof InvestmentAccount ia) {
            return ia.calculateReturn();
        }

        return 0;
    }

}


