package com.hmms.config;

import com.hmms.model.Admin;
import com.hmms.repository.AdminRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * AdminSetup - Runs at startup.
 * - If no admin exists: creates default admin (username=admin, password from app.admin.password)
 * - If admin exists but has a bad/invalid BCrypt hash: re-encodes password properly
 *
 * This fixes the issue where the SQL file inserted an invalid BCrypt hash
 * causing passwordEncoder.matches() to always fail.
 */
@Component
public class AdminSetup implements CommandLineRunner {

    @Autowired private AdminRepository adminRepo;
    @Autowired private PasswordEncoder passwordEncoder;

    private static final String DEFAULT_USERNAME = "admin";
    // admin123 for local dev; the prod profile requires ADMIN_PASSWORD
    @Value("${app.admin.password}")
    private String defaultPassword;

    @Override
    public void run(String... args) {
        List<Admin> admins = adminRepo.findAll();

        if (admins.isEmpty()) {
            // No admin — create fresh with properly encoded password
            Admin admin = new Admin();
            admin.setAdminName("Admin");
            admin.setUserName(DEFAULT_USERNAME);
            admin.setMobileNumber(9797789798L);
            admin.setEmail("admin@gmail.com");
            admin.setPassword(passwordEncoder.encode(defaultPassword));
            adminRepo.save(admin);
            System.out.println("✅ Default admin created: username=admin");

        } else {
            // Admin exists — check if password hash is valid BCrypt
            // A valid BCrypt hash starts with $2a$, $2b$ or $2y$ and is 60 chars long
            for (Admin admin : admins) {
                String pwd = admin.getPassword();
                boolean isValidBcrypt = pwd != null
                    && (pwd.startsWith("$2a$") || pwd.startsWith("$2b$") || pwd.startsWith("$2y$"))
                    && pwd.length() == 60;

                if (!isValidBcrypt) {
                    // Bad hash found — re-encode with default password
                    admin.setPassword(passwordEncoder.encode(defaultPassword));
                    adminRepo.save(admin);
                    System.out.println("⚠️  Admin '" + admin.getUserName()
                        + "' had invalid password hash. Reset to: username="
                        + admin.getUserName() + ", password=app.admin.password");
                } else {
                    System.out.println("✅ Admin '" + admin.getUserName() + "' password hash is valid.");
                }
            }
        }
    }
}
