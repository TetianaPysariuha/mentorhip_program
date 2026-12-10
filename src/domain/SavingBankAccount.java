package domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.UUID;

import static utils.BigDecimalUtils.validateInterestRate;

public class SavingBankAccount extends BankAccount implements InterestBearing{
    private BigDecimal interestRate;
    private BigDecimal accruedInterest;
    private static final int CALCULATION_SCALE = 8;
    private static final int MONEY_SCALE = 2;
    private static final BigDecimal DAYS_IN_YEAR = BigDecimal.valueOf(360);
    public SavingBankAccount(UUID bankAccountId, String iban, String internalAccountNumber, String currencyCode,
                              BigDecimal accountBalance, OffsetDateTime lastBalanceChange, OffsetDateTime dateCreated,
                              AccountStatus status, Client accountOwner, OffsetDateTime dateClosed, BigDecimal interestRate,
                              BigDecimal accruedInterest) {
        super(bankAccountId, iban, internalAccountNumber, currencyCode, accountBalance, lastBalanceChange, dateCreated,
                status, accountOwner, dateClosed);
        this.interestRate = validateInterestRate(interestRate);
        this.accruedInterest = accruedInterest;

    }
    public SavingBankAccount(String iban, String internalAccountNumber, String currencyCode, Client accountOwner) {
        this(iban, internalAccountNumber, currencyCode, accountOwner, BigDecimal.ZERO);
    }
    public SavingBankAccount (String iban, String internalAccountNumber, String currencyCode, Client accountOwner, BigDecimal interestRate) {
        super(iban, internalAccountNumber, currencyCode, accountOwner);
        this.interestRate = validateInterestRate(interestRate);
        this.accruedInterest = BigDecimal.ZERO;
    }
    public BigDecimal getInterestRate() {
        return this.interestRate;
    }

    @Override
    public void accrueInterest() {
        accrueInterest(1);
    }

    public void setInterestRate(BigDecimal interestRate) {
        this.interestRate = validateInterestRate(interestRate);
    }

    public void accrueInterest(int days) {
        if (days <= 0) {
            throw new IllegalArgumentException("Кількість днів для нарахування відсотків має бути більшою за 0");
        }

        BigDecimal balance = this.getAccountBalance();
        if (balance.compareTo(BigDecimal.ZERO) <= 0 || this.interestRate.compareTo(BigDecimal.ZERO) == 0) {
            return;
        }

        BigDecimal periodInterest = balance
                .multiply(this.interestRate)
                .multiply(BigDecimal.valueOf(days))
                .divide(DAYS_IN_YEAR, CALCULATION_SCALE, RoundingMode.HALF_UP);

        this.accruedInterest = this.accruedInterest
                .add(periodInterest)
                .setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }
    @Override
    public void payAccruedInterest() {
        if (this.accruedInterest.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal payout = this.accruedInterest;
            this.deposit(payout);
            this.accruedInterest = BigDecimal.ZERO.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
        }
    }

    @Override
    public BigDecimal getAccruedInterest() {
        return this.accruedInterest;
    }
}
