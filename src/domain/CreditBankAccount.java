package domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.UUID;

import static utils.BigDecimalUtils.requireNonNegative;
import static utils.BigDecimalUtils.validateInterestRate;

public class CreditBankAccount extends BankAccount implements InterestBearing{
    private BigDecimal interestRate;
    private BigDecimal accruedInterest;
    private BigDecimal creditLimit;
    private static final int CALCULATION_SCALE = 8;
    private static final int MONEY_SCALE = 2;
    private static final BigDecimal DAYS_IN_YEAR = BigDecimal.valueOf(365);
    public CreditBankAccount(UUID bankAccountId, String iban, String internalAccountNumber, String currencyCode,
                                BigDecimal accountBalance, OffsetDateTime lastBalanceChange, OffsetDateTime dateCreated,
                                AccountStatus status, Client accountOwner, OffsetDateTime dateClosed, BigDecimal interestRate,
                                BigDecimal accruedInterest, BigDecimal creditLimit) {
        super(bankAccountId, iban, internalAccountNumber, currencyCode, accountBalance, lastBalanceChange, dateCreated, status, accountOwner, dateClosed);
        this.interestRate = validateInterestRate(interestRate);
        this.accruedInterest = requireNonNegative(accruedInterest, "Accrued Interest cannot be negative.");
        this.creditLimit = requireNonNegative(creditLimit, "Credit limit cannot be negative.");
    }

    public CreditBankAccount(String iban, String internalAccountNumber, String currencyCode, Client accountOwner) {
        this(iban, internalAccountNumber, currencyCode, accountOwner, BigDecimal.ZERO, BigDecimal.ZERO);
    }

    public CreditBankAccount(String iban, String internalAccountNumber, String currencyCode, Client accountOwner,
                                BigDecimal interestRate, BigDecimal creditLimit) {
        super(iban, internalAccountNumber, currencyCode, accountOwner);
        this.interestRate = validateInterestRate(interestRate);
        this.accruedInterest = BigDecimal.ZERO;
        this.creditLimit = requireNonNegative(creditLimit, "Credit limit cannot be negative.");
    }

    public BigDecimal getInterestRate() {
        return interestRate;
    }

    public BigDecimal getCreditLimit() {
        return creditLimit;
    }

    public void setInterestRate(BigDecimal interestRate) {
        this.interestRate = validateInterestRate(interestRate);
    }

    public void setCreditLimit(BigDecimal creditLimit) {
        BigDecimal newCreditLimit = requireNonNegative(creditLimit, "Credit limit cannot be negative.");
        if (this.getAccountBalance().compareTo(newCreditLimit.negate())>=0) {
            this.creditLimit = newCreditLimit;
        } else {
            throw new IllegalArgumentException("The new credit limit cannot be less than current utilized credit");
        }
    }

    @Override
    public void accrueInterest() {
        accrueInterest(1);
    }
    public void accrueInterest(int days) {
        if (days <= 0) {
            throw new IllegalArgumentException("Кількість днів для нарахування відсотків має бути більшою за 0");
        }
        BigDecimal balance = this.getAccountBalance();
        if (balance.compareTo(BigDecimal.ZERO) >= 0 || this.interestRate.compareTo(BigDecimal.ZERO) == 0) {
            return;
        }

        BigDecimal periodInterest = balance.abs()
                .multiply(this.interestRate)
                .multiply(BigDecimal.valueOf(days))
                .divide(DAYS_IN_YEAR.multiply(BigDecimal.valueOf(100)), CALCULATION_SCALE, RoundingMode.HALF_UP);

        this.accruedInterest = this.accruedInterest
                .add(periodInterest)
                .setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }

    @Override
    public void payAccruedInterest() {
        if (this.accruedInterest.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal payout = this.accruedInterest;
            this.withdraw(payout);
            this.accruedInterest = BigDecimal.ZERO.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
        }
    }

    @Override
    public BigDecimal getAccruedInterest() {
        return this.accruedInterest;
    }
    @Override
    public void withdraw(BigDecimal amount) {
        validateAmount(amount);
        if (this.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Статус рахунку " + this.getIban() + " не дозволяє зняти кошти.");
        }

        BigDecimal availableFunds = this.getAccountBalance().add(this.creditLimit);
        if (amount.compareTo(availableFunds) > 0) {
            throw new IllegalStateException("Перевищено кредитний ліміт для рахунку: " + this.getIban());
        }

        // Оскільки у BankAccount поля private, тут знадобиться protected-метод або зміна балансу через базовий клас
        decreaseBalance(amount);
    }

    @Override
    public void deposit(BigDecimal amount) {
        validateAmount(amount);
        if (this.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Статус рахунку " + this.getIban() + " не дозволяє поповнити рахунок.");
        }

        BigDecimal newBalance = this.getAccountBalance().add(amount);
        if (newBalance.compareTo(BigDecimal.ZERO) > 0) {
            throw new IllegalArgumentException("Сума погашення перевищує заборгованість за рахунком: " + this.getIban());
        }

        increaseBalance(amount);
    }
}
