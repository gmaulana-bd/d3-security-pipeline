package com.axa.demo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

@RestController
public class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);
    private static final String DB_URL = "jdbc:h2:mem:testdb";

    @GetMapping("/user")
    public Map<String, Object> getUser(@RequestParam String id) {
        Map<String, Object> result = new HashMap<>();
        try {
            // VULNERABLE: hardcoded credentials
            Connection conn = DriverManager.getConnection(DB_URL, "sa", "");
            Statement stmt = conn.createStatement();

            // VULNERABLE: SQL concatenation, user input goes straight into the query
            String query = "SELECT username, email FROM users WHERE id = " + id;
            ResultSet rs = stmt.executeQuery(query);

            if (rs.next()) {
                result.put("username", rs.getString("username"));
                result.put("email", rs.getString("email"));
            }
            rs.close();
            stmt.close();
            conn.close();
        } catch (Exception e) {
            log.error("User query failed", e);
            result.put("error", e.getMessage());
        }
        return result;
    }
}