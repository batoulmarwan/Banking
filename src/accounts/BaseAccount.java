package accounts;

import accounts.state.AccountState;

public abstract class BaseAccount implements Account {
    protected String id;
    public double balance;
    protected String ownerName;
    protected AccountState state;

    public BaseAccount(String id, String ownerName) {
        this.id = id;
        this.ownerName = ownerName;
        this.balance = 0.0;
        this.state = null;
    }

    public void setState(AccountState state) {
        this.state = state;
    }

    public AccountState getState() {
        return state;
    }

    @Override
    public String getId() { return id; }

    @Override
    public double getBalance() { return balance; }
    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
    public void close() { setState(new accounts.state.ClosedState()); }
    public void freeze() { setState(new accounts.state.FrozenState()); }
    public void suspend() { setState(new accounts.state.SuspendedState()); }
    @Override
    public void deposit(double amount) {
        if (state != null) state.deposit(this, amount);
        else balance += amount;
    }

    @Override
    public void withdraw(double amount) {
        if (state != null) state.withdraw(this, amount);
        else balance -= amount;
    }
}
