package domain;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public class CurrentBankAccount extends BankAccount{
    public CurrentBankAccount(UUID bankAccountId, String iban, String internalAccountNumber, String currencyCode,
                              BigDecimal accountBalance, OffsetDateTime lastBalanceChange, OffsetDateTime dateCreated,
                              AccountStatus status, Client accountOwner, OffsetDateTime dateClosed) {
        super(bankAccountId, iban, internalAccountNumber, currencyCode, accountBalance, lastBalanceChange, dateCreated,
                status, accountOwner, dateClosed);
    }
    public CurrentBankAccount (String iban, String internalAccountNumber, String currencyCode, Client accountOwner) {
        super(iban, internalAccountNumber, currencyCode, accountOwner);
    }
}
