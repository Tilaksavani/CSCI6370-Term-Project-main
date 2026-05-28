package forkboxd.services;

import forkboxd.models.MealLog;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MealLogService {

    private final DataSource dataSource;

    @Autowired
    public MealLogService(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public List<MealLog> getMealLogsByUser(String userId) throws SQLException {
        final String sql = "SELECT ml.log_id, ml.log_date, mi.item_name, mi.menu_section, " +
                "mi.price, r.name AS restaurant_name, r.restaurant_id " +
                "FROM meal_logs ml " +
                "JOIN menu_items mi ON ml.item_id = mi.item_id " +
                "JOIN restaurants r ON mi.restaurant_id = r.restaurant_id " +
                "WHERE ml.user_id = ? " +
                "ORDER BY ml.log_date DESC, ml.log_id DESC";

        List<MealLog> logs = new ArrayList<>();

        try (
                Connection conn = dataSource.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, userId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    MealLog log = new MealLog(
                            safe(rs.getString("log_id")),
                            safe(rs.getString("log_date")),
                            safe(rs.getString("item_name")),
                            safe(rs.getString("menu_section")),
                            safe(rs.getString("restaurant_name")),
                            safe(rs.getString("restaurant_id")),
                            safe(rs.getString("price")));

                    logs.add(log);
                }
            }
        }

        return logs;
    }

    public boolean logMeal(String userId, String itemId) throws SQLException {
        final String sql = "INSERT INTO meal_logs (user_id, item_id, log_date) " +
                "VALUES (?, ?, CURRENT_DATE)";

        try (
                Connection conn = dataSource.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, userId);
            pstmt.setString(2, itemId);

            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean deleteMealLog(String logId, String userId) throws SQLException {
        final String sql = "DELETE FROM meal_logs " +
                "WHERE log_id = ? AND user_id = ?";

        try (
                Connection conn = dataSource.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, logId);
            pstmt.setString(2, userId);

            return pstmt.executeUpdate() > 0;
        }
    }

    public int[] getUserStats(String userId) throws SQLException {
        final String sql = "SELECT COUNT(*) AS total_meals, " +
                "COUNT(DISTINCT mi.restaurant_id) AS unique_restaurants " +
                "FROM meal_logs ml " +
                "JOIN menu_items mi ON ml.item_id = mi.item_id " +
                "WHERE ml.user_id = ?";

        try (
                Connection conn = dataSource.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, userId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new int[] {
                            rs.getInt("total_meals"),
                            rs.getInt("unique_restaurants")
                    };
                }
            }
        }

        return new int[] { 0, 0 };
    }

    private String safe(String value) {
        return value != null ? value : "";
    }
}
