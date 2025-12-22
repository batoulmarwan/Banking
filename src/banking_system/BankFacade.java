package banking_system;
import java.io.*;
import java.util.*;
import java.util.stream.Collectors;
import accounts.*;
import accounts.decorator.OverdraftProtection;
import accounts.decorator.PremiumAccountFeature;
import adapters.PaymentGateway;
import adapters.LegacyPaymentAdapter;
import adapters.LegacyPaymentAPI;
import admin.UserContext;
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

    public void addAccount(Account account, boolean isOverdraft, boolean isPremium) {
        if (isOverdraft) {
            account = new OverdraftProtection(account);
        }
        if (isPremium) {
            account = new PremiumAccountFeature(account);
        }
        accounts.put(account.getId(), account);
    }

    public void transfer(UserContext ctx, String fromId, String toId, double amount) {
        Account from = accounts.get(fromId);
        Account to = accounts.get(toId);

        if (from == null || to == null)
            throw new RuntimeException("Invalid account: fromId or toId does not exist.");
        String message = checkTransferPermission(ctx, amount);
        if (!message.equals("OK")) {
            throw new RuntimeException(message);
        }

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
            throw new RuntimeException("Transfer was rejected by approval chain.");
        }
    }

    private String checkTransferPermission(UserContext ctx, double amount) {
        switch (ctx.getRole()) {
            case EMPLOYEE:
                if (amount > 2000)
                    return "Error: Employees can only transfer amounts up to 2000 LBP.";
                break;
            case TELLER:
                if (amount > 5000)
                    return "Error: Tellers can only transfer amounts up to 5000 LBP.";
                break;
            case MANAGER:
                break;
            case ADMIN:
                return "OK";
            default:
                return "Error: Unknown role.";
        }
        return "OK";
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

    public Account getAccount(String accountId) {
        return accounts.get(accountId);
    }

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
        try {
            File file = new File("accounts.txt");
            if (!file.exists()) return;

            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                accounts.clear();
                String line;
                while ((line = br.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;
                    String[] parts = line.split(";");
                    if (parts.length < 6) continue;

                    String id = parts[0];
                    String owner = parts[1];
                    double balance = 0.0;
                    try { balance = Double.parseDouble(parts[2]); } catch (Exception ignored) {}
                    String type = parts[3];
                    double rate = 0.0;
                    try { rate = Double.parseDouble(parts[4]); } catch (Exception ignored) {}

                    String stateName = parts[5]; // NEW

                    Account acc = null;
                    switch (type) {
                        case "SavingsAccount":
                            acc = new SavingsAccount(id, owner, new SimpleInterestStrategy(rate));
                            break;
                        case "CheckingAccount":
                            acc = new CheckingAccount(id, owner);
                            break;
                        case "LoanAccount":
                            acc = new LoanAccount(id, owner, new LoanInterestStrategy(rate));
                            break;
                        case "InvestmentAccount":
                            acc = new InvestmentAccount(id, owner, new SimpleInterestStrategy(rate));
                            break;
                        default:
                            continue;
                    }

                    if (balance != 0.0) acc.deposit(balance);

                    switch (stateName) {
                        case "FrozenState": acc.setState(new accounts.state.FrozenState()); break;
                        case "SuspendedState": acc.setState(new accounts.state.SuspendedState()); break;
                        case "ClosedState": acc.setState(new accounts.state.ClosedState()); break;
                        default: acc.setState(new accounts.state.ActiveState());
                    }

                    accounts.put(id, acc);
                }
            }

            System.out.println("Accounts loaded from accounts.txt");
        } catch (Exception e) {
            e.printStackTrace();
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
    public List<Account> getIndividualAccounts() {
        return accounts.values().stream()
                .filter(acc -> !(acc instanceof AccountGroup))
                .collect(Collectors.toList());
    }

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

    public void removeAccount(String accountId) {
        Account acc = accounts.get(accountId);
        if (acc == null) {
            throw new RuntimeException("Account not found: " + accountId);
        }
        for (Account a : accounts.values()) {
            if (a instanceof AccountGroup group) {
                group.remove(acc);
            }
        }

        accounts.remove(accountId);

        AuditLog.log("ACCOUNT", "Removed account " + accountId);
        saveAccountsToTxt();
    }



}


