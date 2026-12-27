package com.onlineshopping.backend.service;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.onlineshopping.backend.entity.Admin;
import com.onlineshopping.backend.repository.AdminRepository;

@Service
public class AdminService {

    private final AdminRepository adminRepository;
    private final BCryptPasswordEncoder adminEncoder = new BCryptPasswordEncoder(12);

    public AdminService(AdminRepository adminRepository) {
        this.adminRepository = adminRepository;
    }

    // Admin login
    public String validateAdmin(String email, String phoneNumber,
                                String password) {

        if (email == null || !email.matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            return "Please enter a valid email address.";
        }

        if (phoneNumber == null || !phoneNumber.matches("[0-9]{10}")) {
            return "Please enter a valid 10-digit phone number.";
        }

        if (password == null || password.trim().isEmpty()) {
            return "Please enter your password.";
        }

        Admin admin = adminRepository.findByEmail(email);

        if (admin == null) {
            return "Admin account not found.";
        }

        if (!phoneNumber.equals(admin.getPhoneNumber())) {
            return "Incorrect phone number.";
        }

        if (password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72
                || !adminEncoder.matches(password, admin.getPassword())) {
            return "Incorrect password.";
        }

        return "Valid";
    }

    // Admin registration
    public String registerAdmin(Admin admin, String confirmPassword) {

        if (admin == null) {
            return "Invalid admin details.";
        }

        if (admin.getName() == null || admin.getName().trim().isEmpty()) {
            return "Please enter admin name.";
        }

        String email = admin.getEmail();

        if (email == null || !email.matches(
                "^[a-z0-9+_.-]+@[a-z0-9.-]+\\.[a-z]{2,}$")) {
            return "Please enter a valid email address using lowercase letters only.";
        }

        String phoneNumber = admin.getPhoneNumber();

        if (phoneNumber == null || !phoneNumber.matches("[0-9]{10}") ||
                phoneNumber.matches("(\\d)\\1{9}")) {
            return "Please enter a valid 10-digit phone number.";
        }

        String password = admin.getPassword();

        if (password == null || password.trim().isEmpty()) {
            return "Please enter a password.";
        }

        if (!password.matches(".*[A-Z].*")) {
            return "Password must contain at least one uppercase letter.";
        }

        if (!password.matches(".*[0-9].*")) {
            return "Password must contain at least one number.";
        }

        if (!password.matches(".*[!@#$%^&*(),.?\":{}|<>_\\-+=].*")) {
            return "Password must contain at least one special character.";
        }

        if (password.length() < 8) {
            return "Password must contain at least 8 characters.";
        }

        if (!password.equals(confirmPassword)) {
            return "Password and Confirm Password do not match.";
        }

        if (adminRepository.findByEmail(email) != null) {
            return "This email is already registered.";
        }

        if (password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            return "Password must be at most 72 bytes.";
        }

        admin.setPassword(adminEncoder.encode(password));
        admin.setId(null);
        adminRepository.save(admin);

        return "Success";
    }
}