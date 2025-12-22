package accounts.state;

import accounts.BaseAccount;

public class SuspendedState implements AccountState {

    @Override
    public void deposit(BaseAccount acc, double amount) {
        acc.addBalance(amount);
        acc.setState(new ActiveState());
    }
    @Override
    public void withdraw(BaseAccount acc, double amount) {
        throw new IllegalStateException(
                "Account suspended: withdrawals are blocked"
        );
    }
}
