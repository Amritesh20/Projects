
package service;

import dao.CustomerDAO;
import exception.InvalidInputException;
import model.Customer;
import util.InputValidator;
import util.PasswordUtil;

import java.sql.SQLException;

public class AuthenticationService {

    private final CustomerDAO customerDAO =
            new CustomerDAO();

    public int register(String name,String email,String phone,String password)throws SQLException, InvalidInputException {

        name = InputValidator.validateName(name);
        email = InputValidator.validateEmail(email);
        phone = InputValidator.validatePhone(phone);
        InputValidator.validatePassword(password);

        if (customerDAO.emailExists(email)) {
            throw new InvalidInputException(
                    "Email already registered");
        }

        if (customerDAO.phoneExists(phone)) {
            throw new InvalidInputException(
                    "Phone already registered");
        }

        String passwordHash =
                PasswordUtil.hashPassword(password);

        try {
            return customerDAO.registerCustomer(
                    name, email, phone, passwordHash);
        } catch (SQLException e) {

            // MySQL duplicate-key error.
            // Also handles concurrent registrations.
            if (e.getErrorCode() == 1062) {
                throw new InvalidInputException(
                        "Email or phone already registered");
            }

            throw e;
        }
    }

    public Customer login(String email, String password)
            throws SQLException, InvalidInputException {

        email = InputValidator.validateEmail(email);

        if (password == null || password.isEmpty()) {
            throw new InvalidInputException(
                    "Password is required");
        }

        Customer customer = customerDAO.findByEmail(email);

        if (customer == null ||
                !PasswordUtil.verifyPassword(
                        password, customer.getPasswordHash())) {

            throw new InvalidInputException(
                    "Invalid email or password");
        }

        return customer;
    }
}
