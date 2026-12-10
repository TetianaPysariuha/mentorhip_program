package domain;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

public abstract class BankAccount {

    private final UUID bankAccountId;
    private final String iban;
    private final String internalAccountNumber;
    private final String currencyCode;
    private BigDecimal accountBalance;
    private OffsetDateTime lastBalanceChange;
    private final OffsetDateTime dateCreated;
    private OffsetDateTime dateClosed;
    private AccountStatus status;
    private final Client accountOwner;

    protected BankAccount(UUID bankAccountId, String iban, String internalAccountNumber, String currencyCode,
                          BigDecimal accountBalance, OffsetDateTime lastBalanceChange, OffsetDateTime dateCreated,
                          AccountStatus status, Client accountOwner, OffsetDateTime dateClosed) {
        this.bankAccountId = Objects.requireNonNull(bankAccountId, "bankAccountId не може бути null");
        this.iban = Objects.requireNonNull(iban, "iban не може бути null");
        this.internalAccountNumber = Objects.requireNonNull(internalAccountNumber, "internalAccountNumber не може бути null");
        this.currencyCode = Objects.requireNonNull(currencyCode, "currencyCode не може бути null");
        this.accountBalance = Objects.requireNonNull(accountBalance, "accountBalance не може бути null");
        this.lastBalanceChange = Objects.requireNonNull(lastBalanceChange, "lastBalanceChange не може бути null");
        this.dateCreated = Objects.requireNonNull(dateCreated, "dateCreated не може бути null");
        this.status = Objects.requireNonNull(status, "status не може бути null");
        this.accountOwner = Objects.requireNonNull(accountOwner, "accountOwner не може бути null");
        this.dateClosed = dateClosed;
    }

    protected BankAccount(String iban, String internalAccountNumber, String currencyCode, Client accountOwner) {
        OffsetDateTime now = OffsetDateTime.now();
        this.bankAccountId = UUID.randomUUID();
        this.iban = Objects.requireNonNull(iban, "iban не може бути null");
        this.internalAccountNumber = Objects.requireNonNull(internalAccountNumber, "internalAccountNumber не може бути null");
        this.currencyCode = Objects.requireNonNull(currencyCode, "currencyCode не може бути null");
        this.accountBalance = BigDecimal.ZERO;
        this.lastBalanceChange = now;
        this.dateCreated = now;
        this.status = AccountStatus.ACTIVE;
        this.accountOwner = Objects.requireNonNull(accountOwner, "accountOwner не може бути null");
        this.dateClosed = null;
    }

    public UUID getBankAccountId() { return bankAccountId; }
    public String getIban() { return iban; }
    public String getInternalAccountNumber() { return internalAccountNumber; }
    public String getCurrencyCode() { return currencyCode; }
    public BigDecimal getAccountBalance() { return accountBalance; }
    public OffsetDateTime getLastBalanceChange() { return lastBalanceChange; }
    public OffsetDateTime getDateCreated() { return dateCreated; }
    public AccountStatus getStatus() { return status; }
    public Client getAccountOwner() { return accountOwner; }
    public OffsetDateTime getDateClosed() { return dateClosed; }

    public void setStatus(AccountStatus status) {
        this.status = Objects.requireNonNull(status, "status не може бути null");
    }

    public void deposit(BigDecimal amount) {
        validateAmount(amount);
        if (this.status != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Статус рахунку " + this.iban + " не дозволяє поповнити рахунок.");
        }
        this.accountBalance = this.accountBalance.add(amount);
        this.lastBalanceChange = OffsetDateTime.now();
    }

    public void withdraw(BigDecimal amount) {
        validateAmount(amount);
        if (this.status != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Статус рахунку " + this.iban + " не дозволяє зняти кошти.");
        }
        if (this.accountBalance.compareTo(amount) < 0) {
            throw new IllegalStateException("Недостатньо коштів на рахунку: " + this.iban);
        }
        this.accountBalance = this.accountBalance.subtract(amount);
        this.lastBalanceChange = OffsetDateTime.now();
    }

    public void close() {
        if (this.status == AccountStatus.CLOSED) {
            throw new IllegalStateException("Рахунок " + this.iban + " вже має статус CLOSED.");
        }
        if (this.accountBalance.compareTo(BigDecimal.ZERO) != 0) {
            throw new IllegalStateException("Баланс рахунку " + this.iban + " має бути нульовим для закриття.");
        }
        this.status = AccountStatus.CLOSED;
        this.dateClosed = OffsetDateTime.now();
    }

    protected void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Сума операції має бути більшою за нуль.");
        }
    }
    protected void increaseBalance(BigDecimal amount) {
        validateAmount(amount);
        this.accountBalance = this.accountBalance.add(amount);
        this.lastBalanceChange = OffsetDateTime.now();
    }
    protected void decreaseBalance(BigDecimal amount) {
        validateAmount(amount);
        this.accountBalance = this.accountBalance.subtract(amount);
        this.lastBalanceChange = OffsetDateTime.now();
    }
}