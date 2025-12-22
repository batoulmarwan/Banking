package interest;

public class LoanInterestStrategy implements InterestStrategy {
    private final double annualRate;

    public LoanInterestStrategy(double annualRate) {
        this.annualRate = annualRate;
    }

    @Override
    public double calculate(double balance) {
        return balance * annualRate;
    }

    @Override
    public double getRate() {
        return annualRate;
    }
}
