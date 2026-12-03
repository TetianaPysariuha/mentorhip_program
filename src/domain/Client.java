package domain;

import utils.StringUtils;

import java.util.Objects;
import java.util.UUID;

public class Client {

    private final UUID clientId;
    private String clientFullName;
    private String taxCode;
    private String phoneNumber;
    private String email;

    public Client(UUID clientId, String clientFullName, String taxCode, String phoneNumber, String email) {
        this.clientId = Objects.requireNonNull(clientId, "clientId не може бути null");
        this.clientFullName = validateFullName(clientFullName);
        this.taxCode = validateTaxOrPassportId(taxCode);
        this.phoneNumber = validatePhoneNumber(phoneNumber);
        this.email = email;
    }

    public Client(String clientFullName, String taxCode, String phoneNumber, String email) {
        this(UUID.randomUUID(), clientFullName, taxCode, phoneNumber, email);
    }

    public UUID getClientId() { return clientId; }
    public String getClientFullName() { return clientFullName; }
    public String getTaxCode() { return taxCode; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getEmail() { return email; }

    public void setClientFullName(String clientFullName) {
        this.clientFullName = validateFullName(clientFullName);
    }

    public void setTaxCode(String taxCode) {
        this.taxCode = validateTaxOrPassportId(taxCode);
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = validatePhoneNumber(phoneNumber);
    }

    public void setEmail(String email) {
        this.email = email;
    }

    private static String validateFullName(String fullName) {
        String normalized = Objects.requireNonNull(
                fullName,
                "clientFullName не може бути null"
        ).trim();
        if (normalized.isBlank()) {
            throw new IllegalArgumentException("clientFullName не може бути порожнім");
        }
        return normalized;
    }

    private static String validatePhoneNumber(String phoneNumber) {
        Objects.requireNonNull(phoneNumber, "phoneNumber не може бути null");
        if (!StringUtils.isOnlyDigits(phoneNumber)) {
            throw new IllegalArgumentException("Номер телефону має містити лише цифри");
        }
        return phoneNumber;
    }

    private static String validateTaxOrPassportId(String value) {
        String normalized = Objects.requireNonNull(
                value,
                "Ідентифікаційний номер не може бути null"
        ).trim();

        if (normalized.isBlank()) {
            throw new IllegalArgumentException(
                    "Ідентифікаційний або паспортний номер не може бути порожнім"
            );
        }

        if (normalized.length() < 6 || normalized.length() > 20) {
            throw new IllegalArgumentException(
                    "Некоректна довжина ідентифікаційного або паспортного номера"
            );
        }
        return normalized;
    }
}