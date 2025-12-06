import java.math.BigInteger;

public class FactorialUtils {

    public static BigInteger factorial(long n) {
        if (n < 0) {
            throw new IllegalArgumentException("Факторіал не може бути від'ємним");
        }
        BigInteger result = BigInteger.ONE;
        for (long i = 2; i <= n; i++) {
            result = result.multiply(BigInteger.valueOf(i));
        }
        return result;
    }

    public static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
