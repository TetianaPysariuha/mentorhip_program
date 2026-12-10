import domain.Client;
import domain.CreditBankAccount;
import domain.CurrentBankAccount;
import domain.SavingBankAccount;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public class Main {
    public static void main(String[] args) {
        System.out.println("It is working");
        Client client = new Client(
                UUID.randomUUID(),
                "Olena Kovalenko",
                "2984512389",
                "380674444444",
                "olena.kovalenko@example.com"
        );

        OffsetDateTime now = OffsetDateTime.now();

        // 2. Поточний рахунок (Current)
        CurrentBankAccount currentAccount = new CurrentBankAccount(
                "CA44BANK00001234567891",
                "10010000000001",
                "CAD",
                client
        );

        currentAccount.deposit(new BigDecimal("1500.00"));

        // 3. Ощадний рахунок (Saving)
        SavingBankAccount savingAccount = new SavingBankAccount(
                "CA44BANK00001234567892",
                "26201001000002",
                "CAD",
                client,
                new BigDecimal("3.65")
        );
        savingAccount.deposit(new BigDecimal("10000.00"));

        // 4. Кредитний рахунок (Credit)
        CreditBankAccount creditAccount = new CreditBankAccount(
                "CA44BANK00001234567893",
                "22031001000003",
                "CAD",
                client,
                new BigDecimal("18.00"),
                new BigDecimal("5000.00")
        );
        creditAccount.withdraw(new BigDecimal("2000.00")); // баланс стане -2000.00

        // 5. Строковий депозит (Deposit) — перевір підпис свого конструктора (сума, ставка, дата погашення)
    /*DepositBankAccount depositAccount = new DepositBankAccount(
            "CA44BANK00001234567894",
            "26301001000004",
            "CAD",
            client,
            new BigDecimal("10000.00"),
            new BigDecimal("6.00"),
            new BigDecimal("1.00"),
            now.plusMonths(6)
    );*/

        // Швидка перевірка створених об'єктів у консолі
        System.out.println("Client: " + client.getClientFullName());
        System.out.println("Current balance: " + currentAccount.getAccountBalance().toPlainString() + ", status: " + currentAccount.getStatus());
        System.out.println("Saving balance: " + savingAccount.getAccountBalance().toPlainString() + ", rate: " + savingAccount.getInterestRate().toPlainString());
        System.out.println("Credit balance: " + creditAccount.getAccountBalance().toPlainString() + ", limit: " + creditAccount.getCreditLimit().toPlainString());
        //System.out.println("Deposit balance: " + depositAccount.getAccountBalance().toPlainString() + ", status: " + depositAccount.getStatus());
    }

}