package domain;

import java.math.BigDecimal;

public interface InterestBearing {
    void accrueInterest();
    void payAccruedInterest();
    BigDecimal getAccruedInterest();
}