# Banking System — Technical Specification

## 1. Entities & Hierarchy

### 1.1 Domain & Technical Standards
* **Monetary Precision:** All monetary values and interest rates use `BigDecimal` with explicit `scale` and `RoundingMode` (such as `RoundingMode.HALF_UP`) to avoid precision loss and `ArithmeticException` during division.
* **Fail-Fast Validation:** Constructors and mutators validate inputs immediately (`Objects.requireNonNull` for required fields, non-blank checks where applicable, and domain rules), throwing `IllegalArgumentException` or `IllegalStateException` on invalid input or invalid state transitions.
* **String Utilities:** Shared low-level string checks (such as digits-only validation) live in a dedicated utility helper (`StringUtils`) rather than being duplicated across domain classes.

### 1.2 `BankAccount` (Base Entity)
Core attributes shared across accounts:

| Field                   | Type | Required | Mutability | Rules / Defaults                                                                     |
|:------------------------| :--- |:--------:| :---: |:-------------------------------------------------------------------------------------|
| Account ID              | `UUID` |   Yes    | Immutable | Unique system identifier                                                             |
| IBAN                    | `String` |   Yes    | Immutable | Alphanumeric account number; validated format/non-blank                              |
| Internal Account Number | `String` |   Yes    | Immutable | Digits-only internal accounting number                                               |
| Currency Code           | `String` |   Yes    | Immutable | Currency code (e.g., `UAH`, `EUR`, `USD`)                                            |
| Account Owner ID        | `UUID` |   Yes    | Immutable | Identifier of the owning `Client`                                                    |
| Current Balance         | `BigDecimal` |   Yes    | Mutable (via operations) | Negative balance prohibited by default; changes allowed only when status is `ACTIVE` |
| Last Balance Change     | `OffsetDateTime` |   Yes    | Mutable | Initialized to creation timestamp; updated on balance changes                        |
| Date Opened             | `OffsetDateTime` |   Yes    | Immutable | Set automatically upon account creation                                              |
| Account Status          | `AccountStatus` |   Yes    | Mutable | `ACTIVE`, `BLOCKED`, `CLOSED`; defaults to `ACTIVE` on creation                      |
| Date Closed             | `OffsetDateTime` |    No     | Mutable | Set automatically upon account creation as NULL                                      |

#### Account Types

* **Current Account (`CurrentBankAccount`)**
  * Uses base `BankAccount` fields and standard deposit, withdrawal, and closure rules.

* **Savings Account (`SavingsAccount`)** *(implements `InterestBearing`)*
  * **Interest Rate (`BigDecimal`):** Interest rate on balance (range `0.00`–`100.00` or equivalent decimal format per domain convention); required, mutable; defaults to `0` (`BigDecimal.ZERO`) when omitted or `null` per constructor rules.
  * **Accrued Interest (`BigDecimal`):** Accumulated unpaid interest; required, mutable; starts at `0`.

* **Credit Account (`CreditBankAccount`)**
  * **Credit Limit (`BigDecimal`):** Maximum borrowing limit; required, mutable, but cannot be lower than currently used credit debt at the time of change.
  * **Interest Rate (`BigDecimal`):** Interest rate for using credit (range `0.00`–`100.00`); required, mutable.
  * **Balance (`BigDecimal`):** Negative balance is permitted within the configured credit limit.
  * **Accrued Interest (`BigDecimal`):** Accumulated unpaid credit interest; required, mutable.

* **Deposit Account (`DepositBankAccount`)**
  * **Maturity / Term End Date:** Required; must not be earlier than the account opening date.
  * **Deposit Principal (`BigDecimal`):** Initial deposit amount; required, immutable after creation.
  * **Deposit Interest Rate (`BigDecimal`):** Interest rate for standard term completion (range `0.00`–`100.00`); required.
  * **Early Termination Interest Rate:** Rate applied upon early termination (not exceeding `100`); required.
  * **Accrued Interest (`BigDecimal`):** Accumulated unpaid interest; required, mutable.

### 1.3 `Client` (Account Owner)
* **Client ID (`UUID`):** Unique system identifier; immutable.
* **Full Name (`String`):** Required, non-blank, mutable.
* **Tax / Passport ID (`String`):** Required, non-blank, validated format/length, mutable.
* **Phone Number (`String`):** Required, mutable; validated strictly as digits only (e.g., `380674444444`) without mutating/normalizing raw input.
* **Email (`String`):** Optional, mutable.

---

## 2. Events & Operations

### 2.1 Deposit (`deposit`)
* **Current & Savings Accounts:** No deposit cap beyond standard input validation (positive amount, `ACTIVE` status).
* **Credit Account:** Allowed up to full repayment of used credit debt; positive (non-credit) surplus balance is not allowed.
* **Deposit Account:** Funded with the specified deposit principal upon creation; additional top-ups are not allowed.

### 2.2 Withdrawal (`withdraw`)
* **Current & Savings Accounts:** Allowed within the available positive balance.
* **Credit Account:** Allowed within the credit limit (total negative balance must not exceed the credit limit).
* **Deposit Account:** Allowed upon reaching the maturity date, or upon account closure even before maturity, within the available positive balance.

### 2.3 Interest Accrual (`accrueInterest` / `accrueInterest(int days)`)
Supports single-day accrual (`accrueInterest()`) and multi-day/period accrual (`accrueInterest(int days)` with `days > 0`) for catch-up or period calculations:
* **Savings Account:** Accrued daily on the current positive balance using daily rate `interestRate / 365` (with explicit `scale` and `RoundingMode`). Added to `accruedInterest`.
* **Credit Account:** Accrued daily on the current negative balance using daily rate `interestRate / 365` (with explicit `scale` and `RoundingMode`). Added to `accruedInterest`.
* **Deposit Account:** Accrued once at maturity using the deposit interest rate, or on early termination using the early termination rate, via `rate / 360 * actualDaysInTerm`. Added to `accruedInterest`.

### 2.4 Applying Accrued Interest (`payAccruedInterest`)
* **Savings & Credit Accounts:** Applied monthly on the account opening anniversary day or upon account closure. `accruedInterest` is added to the account balance (increasing negative balance/debt for credit accounts) and `accruedInterest` is reset to `0`.
* **Deposit Account:** `accruedInterest` is added to the account balance upon payout/closure and reset to `0`.

### 2.5 Account Closure (`close`)
An account can transition to `CLOSED` only with a zero balance (`0.00`) after settling pending items:
* **Current Account:** Pay out remaining balance to reach zero before closing.
* **Savings Account:** Apply accrued interest and pay out balance to reach zero before closing.
* **Credit Account:** Apply accrued interest and repay full debt to reach zero balance before closing.
* **Deposit Account:** Apply accrued interest (using maturity or early-termination rate as applicable) and pay out balance to reach zero before closing.