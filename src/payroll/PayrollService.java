package payroll;

import accounts.Account;
import accounts.decorator.PremiumAccountFeature;

import java.util.Map;

public class PayrollService {

    // دفع الراتب فقط
    public void paySalary(Map<Account, Double> salaries) {
        for (Map.Entry<Account, Double> entry : salaries.entrySet()) {
            Account acc = entry.getKey();
            double salary = entry.getValue();

            if (!acc.getState().getClass().getSimpleName().equals("FrozenState")) {
                acc.deposit(salary);

                if (acc instanceof PremiumAccountFeature premiumAcc) {
                    premiumAcc.applyCashback(5.0);
                }
            }
        }
    }

    // دفع المكافأة فقط
    public void payBonus(Account acc, double bonus) {
        if (!acc.getState().getClass().getSimpleName().equals("FrozenState") && bonus > 0) {
            acc.deposit(bonus);

            if (acc instanceof PremiumAccountFeature premiumAcc) {
                premiumAcc.applyCashback(5.0);
            }
        }
    }
}
