package com.axa.demo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;
import java.sql.PreparedStatement;

/**
 * UserController (DELIBERATELY VULNERABLE).
 *
 * Contains a deliberate SQL injection vulnerability for the D3b demo.
 * SpotBugs with FindSecBugs will detect this as SQL_INJECTION_JDBC.
 *
 * See the 'fixed' branch for the parameterized-query version.
 */
@RestController
public class UserController {

    private static final String DB_URL = "jdbc:h2:mem:testdb";

    @GetMapping("/user")
    public Map<String, Object> getUser(@RequestParam String id) {
        Map<String, Object> result = new HashMap<>();
        try {
            Connection conn = DriverManager.getConnection(DB_URL, "sa", "");
            // FIXED: use PreparedStatement with parameter placeholder
            PreparedStatement stmt = conn.prepareStatement(
                "SELECT username, email FROM users WHERE id = ?"
            );
            stmt.setString(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                result.put("username", rs.getString("username"));
                result.put("email", rs.getString("email"));
            }
            rs.close();
            stmt.close();
            conn.close();
        } catch (Exception e) {
            result.put("error", e.getMessage());
        }
        return result;
    }
}
