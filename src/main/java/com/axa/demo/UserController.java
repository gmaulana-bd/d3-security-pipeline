package com.axa.demo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;

/**
 * UserController (FIXED VERSION).
 *
 * SQL injection fixed via PreparedStatement.
 * Hardcoded credentials removed via DataSource injection.
 * Resource leaks fixed via try-with-resources.
 */
@RestController
public class UserController {

    private final DataSource dataSource;

    public UserController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping("/user")
    public Map<String, Object> getUser(@RequestParam String id) {
        Map<String, Object> result = new HashMap<>();
        String query = "SELECT username, email FROM users WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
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