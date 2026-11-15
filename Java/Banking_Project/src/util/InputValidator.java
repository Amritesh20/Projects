
package util;

import exception.InvalidAmountException;
import exception.InvalidInputException;

import java.math.BigDecimal;

public final class InputValidator {

    private InputValidator() {
        // Utility class: prevent object creation
    }

    public static String validateName(String name)
            throws InvalidInputException {

        if (name == null || name.trim().isEmpty()) {
            throw new InvalidInputException(
                    "Name cannot be empty");
        }

        name = name.trim();

        if (!name.matches("\\p{L}(?:[\\p{L} .'-]{0,98}\\p{L})")) {
            throw new InvalidInputException(
                    "Name must contain 2-100 valid characters");
        }

        return name;
    }

    public static String validateEmail(String email)
            throws InvalidInputException {

        if (email == null) {
            throw new InvalidInputException(
                    "Email cannot be null");
        }

        email = email.trim().toLowerCase(
                java.util.Locale.ROOT);

        if (email.length() > 100 ||
                !email.matches(
                        "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
                )) {
            throw new InvalidInputException(
                    "Invalid email address");
        }

        return email;
    }

    public static String validatePhone(String phone)
            throws InvalidInputException {

        if (phone == null ||
                !phone.matches("[6-9][0-9]{9}")) {
            throw new InvalidInputException(
                    "Phone must be a valid 10-digit Indian mobile number");
        }

        return phone;
    }

    public static void validatePassword(String password)
            throws InvalidInputException {

        if (password == null ||
                password.length() < 8 ||
                password.length() > 128) {
            throw new InvalidInputException(
                    "Password must contain 8-128 characters");
        }

        if (!password.matches("(?s).*[A-Z].*") ||
                !password.matches("(?s).*[a-z].*") ||
                !password.matches("(?s).*[0-9].*") ||
                !password.matches("(?s).*[^A-Za-z0-9].*")) {
            throw new InvalidInputException(
                    "Password needs uppercase, lowercase, number and special character");
        }
    }

    public static BigDecimal validateAmount(BigDecimal amount)
            throws InvalidAmountException {

        if (amount == null ||
                amount.signum() <= 0) {
            throw new InvalidAmountException(
                    "Amount must be greater than zero");
        }

        if (amount.scale() > 2) {
            throw new InvalidAmountException(
                    "Amount cannot have more than 2 decimal places");
        }

        if (amount.compareTo(
                new BigDecimal("9999999999999.99")) > 0) {
            throw new InvalidAmountException(
                    "Amount exceeds allowed limit");
        }

        return amount;
    }

    public static long validateAccountNumber(long accountNumber)
            throws InvalidInputException {

        if (accountNumber <= 0) {
            throw new InvalidInputException(
                    "Invalid account number");
        }

        return accountNumber;
    }

    public static String validateAccountType(String type)
            throws InvalidInputException {

        if (type == null) {
            throw new InvalidInputException(
                    "Account type is required");
        }

        type = type.trim().toUpperCase(
                java.util.Locale.ROOT);

        if (!type.equals("SAVINGS") &&
                !type.equals("CURRENT")) {
            throw new InvalidInputException(
                    "Account type must be SAVINGS or CURRENT");
        }

        return type;
    }

    public static String validateLoanType(String type)
            throws InvalidInputException {

        if (type == null) {
            throw new InvalidInputException(
                    "Loan type is required");
        }

        type = type.trim().toUpperCase(
                java.util.Locale.ROOT);

        if (!type.equals("PERSONAL") &&
                !type.equals("HOME") &&
                !type.equals("EDUCATION") &&
                !type.equals("VEHICLE")) {
            throw new InvalidInputException(
                    "Invalid loan type");
        }

        return type;
    }

    public static int validateTenure(int months)
            throws InvalidInputException {

        if (months < 1 || months > 360) {
            throw new InvalidInputException(
                    "Loan tenure must be 1-360 months");
        }

        return months;
    }

    public static BigDecimal validateInterestRate(
            BigDecimal rate) throws InvalidInputException {

        if (rate == null ||
                rate.signum() < 0 ||
                rate.compareTo(new BigDecimal("100")) > 0) {
            throw new InvalidInputException(
                    "Interest rate must be between 0 and 100%");
        }

        return rate;
    }
}
