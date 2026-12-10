package utils;

import java.math.BigDecimal;
import java.util.Objects;

public final class BigDecimalUtils {

    private static final BigDecimal MIN_RATE = BigDecimal.ZERO;
    private static final BigDecimal MAX_RATE = BigDecimal.valueOf(100);

    private BigDecimalUtils() {
        throw new UnsupportedOperationException("Utility class should not be created");
    }

    public static BigDecimal requirePositive(BigDecimal value, String message) {
        Objects.requireNonNull(value, message);
        if (value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }

    public static BigDecimal requireNonNegative(BigDecimal value, String message) {
        Objects.requireNonNull(value, message);
        if (value.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }

    public static BigDecimal validateInterestRate(BigDecimal interestRate) {
        Objects.requireNonNull(interestRate, "Interest rate cannot be null");
        if (interestRate.compareTo(MIN_RATE) < 0 || interestRate.compareTo(MAX_RATE) > 0) {
            throw new IllegalArgumentException("Interest rate must be between "
                                                + MIN_RATE.toPlainString()
                                                + " and "
                                                + MAX_RATE.toPlainString());
        }
        return interestRate;
    }
}
