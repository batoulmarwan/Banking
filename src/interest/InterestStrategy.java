package interest;

public interface InterestStrategy {
    double calculate(double balance);
    double getRate();
}
