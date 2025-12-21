package transactions;

import utils.AuditLog;

public abstract class TransactionTemplate {

    public final void execute(Transaction tx) {
        validate(tx);
        authorize(tx);
        perform(tx);
        log(tx);
    }


    protected void validate(Transaction tx) {
        if (tx.amount <= 0) {
            throw new IllegalArgumentException("Invalid amount for tx " + tx.id);
        }
    }

    protected abstract void authorize(Transaction tx);

    protected abstract void perform(Transaction tx);

    protected void log(Transaction tx) {
        AuditLog.log("Transaction executed: " + tx.id + " amount=" + tx.amount);
    }
}
