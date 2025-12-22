package interest;

public class CompoundInterestStrategy implements InterestStrategy {
    private final double rate;
    private final int periodsPerYear;

    public CompoundInterestStrategy(double rate, int periodsPerYear) {
        this.rate = rate;
        this.periodsPerYear = periodsPerYear;
    }

    @Override
    public double calculate(double balance) {
        return balance * (Math.pow(1 + rate / periodsPerYear, periodsPerYear) - 1);
    }
    @Override
    public double getRate() {
        return rate  ;
    }
}
