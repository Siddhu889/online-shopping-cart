package com.onlineshopping.backend.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import com.onlineshopping.backend.entity.Customer;
import com.onlineshopping.backend.repository.CustomerRepository;

import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.dao.DataIntegrityViolationException;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    
    private final Pbkdf2PasswordEncoder passwordEncoder =
            Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8();

    private static final String PASSWORD_PREFIX = "{pbkdf2}";

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public Customer getCustomerByEmail(String email) {
        return customerRepository.findByEmail(email);
    }

    // Customer login
    public String validateCustomer(String email,
            String phoneNumber,
            String password) {

// 1. Validate email.

if (email == null || !email.matches(
"^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

return "Please enter a valid email address.";
}

// 2. Validate phone number.

if (phoneNumber == null ||
!phoneNumber.matches("[0-9]{10}")) {

return "Please enter a valid 10-digit phone number.";
}

// 3. Validate password.

if (password == null || password.trim().isEmpty()) {

return "Please enter your password.";
}

// 4. Find customer using email.

Customer customer = getCustomerByEmail(email);

if (customer == null) {

return "Invalid login details.";
}

// 5. Check phone number.

if (!phoneNumber.equals(customer.getPhoneNumber())) {

return "Invalid login details.";
}

// 6. Check password.

String storedPassword = customer.getPassword();

if (storedPassword == null) {

return "Invalid login details.";
}

boolean passwordMatched;

// Check newly registered customer passwords.
if (storedPassword.startsWith(PASSWORD_PREFIX)) {

String encodedPassword =
storedPassword.substring(PASSWORD_PREFIX.length());

passwordMatched = passwordEncoder.matches(
password, encodedPassword);

} else {

// Support existing customers from the old project.
passwordMatched = password.equals(storedPassword);
}

if (!passwordMatched) {

return "Invalid login details.";
}

// 7. Check whether the customer is active.

if (!"Active".equalsIgnoreCase(customer.getStatus())) {

return "Your account is blocked. Please contact admin.";
}

return "Valid";
}

    // Customer registration
    public String registerCustomer(Customer customer,
            String confirmPassword) {

// 1. Check customer object.

if (customer == null) {

return "Invalid customer details.";
}

// 2. Validate customer name.

String name = customer.getCustomername();

if (name == null || name.trim().isEmpty()) {

return "Please enter customer name.";
}

if (name.trim().length() > 100) {

return "Customer name cannot exceed 100 characters.";
}

// 3. Validate email.

String email = customer.getEmail();

if (email == null || email.length() > 150 ||
!email.matches(
"^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

return "Please enter a valid email address.";
}

// 4. Validate phone number.

String phoneNumber = customer.getPhoneNumber();

if (phoneNumber == null ||
!phoneNumber.matches("[0-9]{10}")) {

return "Please enter a valid 10-digit phone number.";
}

// 5. Validate password.

String password = customer.getPassword();

if (password == null || password.trim().isEmpty()) {

return "Please enter a password.";
}

if (password.length() < 8) {

return "Password must contain at least 8 characters.";
}

if (!password.matches(".*[A-Z].*")) {

return "Password must contain at least one uppercase letter.";
}

if (!password.matches(".*[0-9].*")) {

return "Password must contain at least one number.";
}

if (!password.matches(
".*[!@#$%^&*(),.?\":{}|<>_\\-+=].*")) {

return "Password must contain at least one special character.";
}

// 6. Check confirm password.

if (confirmPassword == null ||
confirmPassword.trim().isEmpty()) {

return "Please confirm your password.";
}

if (!password.equals(confirmPassword)) {

return "Password and Confirm Password do not match.";
}

// 7. Check duplicate email.

if (getCustomerByEmail(email) != null) {

return "This email is already registered.";
}

// 8. Prepare customer information.

customer.setCustomerID(null);

customer.setCustomername(name.trim());

customer.setRegistrationDate(LocalDateTime.now());

customer.setStatus("Active");

// 9. Encode the password.

customer.setPassword(
PASSWORD_PREFIX + passwordEncoder.encode(password));

// 10. Save customer.

try {

customerRepository.save(customer);

return "Success";

} catch (DataIntegrityViolationException e) {

if (getCustomerByEmail(email) != null) {

return "This email is already registered.";
}

throw e;
}
}

    // Admin can view all customers.
    public List<Customer> getAllUsers() {
        return customerRepository.findAllByOrderByCustomerIDAsc();
    }

    // Admin can search customers by name or email.
    public List<Customer> searchUsers(String searchText) {

        if (searchText == null || searchText.trim().isEmpty()) {
            return getAllUsers();
        }

        String term = searchText.trim();

        return customerRepository
                .findByCustomernameContainingOrEmailContainingOrderByCustomerIDAsc(
                        term, term);
    }

    // Switch the customer's status between Active and Blocked.
    public String changeStatus(int id) {

        if (id <= 0) {
            return "Invalid user ID";
        }

        try {
            int rowsUpdated = customerRepository.toggleUserStatus(id);

            if (rowsUpdated == 0) {
                return "User not found";
            }

            return "User status updated successfully";

        } catch (DataAccessException e) {
            return "Failed to update user status";
        }
    }

    public String deleteUser(int id) {

        if (id <= 0) {
            return "Invalid user ID";
        }

        try {
            int rowsDeleted = customerRepository.deleteUserById(id);

            if (rowsDeleted == 0) {
                return "User not found";
            }

            return "User deleted successfully";

        } catch (DataAccessException e) {
            return "Failed to delete user";
        }
    }
}