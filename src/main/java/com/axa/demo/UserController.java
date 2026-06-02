package com.axa.demo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

@RestController
public class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);
    private static final String DB_URL = "jdbc:h2:mem:testdb";

    @GetMapping("/user")
    public Map<String, Object> getUser(@RequestParam String id) {
        Map<String, Object> result = new HashMap<>();
        String dbUser = System.getenv("DB_USER");
        String dbPassword = System.getenv("DB_PASSWORD");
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
        } catch (SQLException e) {
            String safeId = id.replaceAll("[\r\n]", "_");
            log.error("Query failed for id={}", safeId, e);
            result.put("error", "Query failed");
        }
        return result;
    }
}