package com.axa.demo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;

@RestController
public class UserController {

    private static final String DB_URL = "jdbc:h2:mem:testdb";

    @GetMapping("/user")
    public Map<String, Object> getUser(@RequestParam String id) {
        Map<String, Object> result = new HashMap<>();
        // FIXED: credentials read from environment (SSDLC-DEV-03), not hardcoded
        String dbUser = System.getenv("DB_USER");
        String dbPassword = System.getenv("DB_PASSWORD");
        // FIXED: PreparedStatement with placeholder, try-with-resources for cleanup
        String query = "SELECT username, email FROM users WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, dbUser, dbPassword);
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    result.put("username", rs.getString("username"));
                    result.put("email", rs.getString("email"));
                }
            }
        } catch (Exception e) {
            result.put("error", "Query failed");
        }
        return result;
    }
}