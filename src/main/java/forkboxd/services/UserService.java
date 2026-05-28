package forkboxd.services;

import forkboxd.models.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;


@Service
@SessionScope
public class UserService {

    private final DataSource dataSource;

    private final BCryptPasswordEncoder passwordEncoder;

    private User loggedInUser = null;

    @Autowired
    public UserService(DataSource dataSource) {
        this.dataSource      = dataSource;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    public boolean authenticate(String username, String password) throws SQLException {
        final String sql = "SELECT user_id, username, email, password_hash " + "FROM users WHERE username = ?";

        try (
            Connection conn = dataSource.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String storedHash = rs.getString("password_hash");
                    boolean match = passwordEncoder.matches(password, storedHash);
                    if (match) {
                        loggedInUser = new User(
                            rs.getString("user_id"),
                            rs.getString("username"),
                            rs.getString("email")
                        );
                    }
                    return match;
                }
            }
        }
        return false;
    }


    public boolean registerUser(String username, String email, String password) throws SQLException {
        final String sql = "INSERT INTO users (username, email, password_hash) " + "VALUES (?, ?, ?)";

        try (
            Connection conn = dataSource.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, email);
            pstmt.setString(3, passwordEncoder.encode(password));

            return pstmt.executeUpdate() > 0;
        }
    }

    public void unAuthenticate() {
        loggedInUser = null;
    }

    public boolean isAuthenticated() {
        return loggedInUser != null;
    }

    public User getLoggedInUser() {
        return loggedInUser;
    }
}
