package forkboxd.services;

import forkboxd.models.MenuItem;
import forkboxd.models.Restaurant;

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
public class RestaurantService {

    private final DataSource dataSource;

    @Autowired
    public RestaurantService(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public List<Restaurant> getRestaurants(String priceRange, String keyword)
            throws SQLException {

        StringBuilder sql = new StringBuilder(
                "SELECT r.*, AVG(rv.rating) AS avg_user_rating " +
                "FROM restaurants r " +
                "LEFT JOIN reviews rv ON r.restaurant_id = rv.restaurant_id " +
                "WHERE 1=1 ");

        List<Object> params = new ArrayList<>();

        if (priceRange != null && !priceRange.isBlank()) {
            sql.append("AND r.price_range = ? ");
            params.add(priceRange.trim());
        }
        if (keyword != null && !keyword.isBlank()) {
            sql.append("AND LOWER(r.categories) LIKE ? ");
            params.add("%" + keyword.trim().toLowerCase() + "%");
        }

        sql.append("GROUP BY r.restaurant_id ORDER BY r.name ASC");

        List<Restaurant> restaurants = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    restaurants.add(mapRestaurant(rs));
                }
            }
        }

        return restaurants;
    }

    public Restaurant getRestaurantById(String restaurantId) throws SQLException {
        final String sql =
                "SELECT r.*, AVG(rv.rating) AS avg_user_rating " +
                "FROM restaurants r " +
                "LEFT JOIN reviews rv ON r.restaurant_id = rv.restaurant_id " +
                "WHERE r.restaurant_id = ? " +
                "GROUP BY r.restaurant_id";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, restaurantId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRestaurant(rs);
                }
            }
        }

        return null;
    }

    public List<MenuItem> getMenuItemsByRestaurant(String restaurantId)
            throws SQLException {
        final String sql =
                "SELECT * FROM menu_items " +
                "WHERE restaurant_id = ? " +
                "ORDER BY menu_section ASC, item_name ASC";

        List<MenuItem> items = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, restaurantId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    items.add(mapMenuItem(rs));
                }
            }
        }

        return items;
    }

    public List<MenuItem> getTopDishesByRestaurant(String restaurantId)
            throws SQLException {
        final String sql =
                "SELECT mi.*, COUNT(ml.log_id) AS log_count " +
                "FROM menu_items mi " +
                "JOIN meal_logs ml ON mi.item_id = ml.item_id " +
                "WHERE mi.restaurant_id = ? " +
                "GROUP BY mi.item_id " +
                "ORDER BY log_count DESC " +
                "LIMIT 3";

        List<MenuItem> items = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, restaurantId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    items.add(mapMenuItem(rs));
                }
            }
        }

        return items;
    }

    public List<Restaurant> getTrendingRestaurants() throws SQLException {
        final String sql =
                "SELECT r.*, AVG(rv.rating) AS avg_user_rating, COUNT(ml.log_id) AS log_count " +
                "FROM restaurants r " +
                "JOIN menu_items mi ON r.restaurant_id = mi.restaurant_id " +
                "JOIN meal_logs ml ON mi.item_id = ml.item_id " +
                "LEFT JOIN reviews rv ON r.restaurant_id = rv.restaurant_id " +
                "WHERE ml.log_date >= DATE_SUB(CURDATE(), INTERVAL 7 DAY) " +
                "GROUP BY r.restaurant_id " +
                "ORDER BY log_count DESC " +
                "LIMIT 10";

        List<Restaurant> restaurants = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    restaurants.add(mapRestaurant(rs));
                }
            }
        }

        return restaurants;
    }

    private Restaurant mapRestaurant(ResultSet rs) throws SQLException {
        String avgRaw = rs.getString("avg_user_rating");
        String avgRating = (avgRaw != null)
                ? String.format("%.1f", Double.parseDouble(avgRaw))
                : "No ratings yet";

        String logCount = "0";
        try {
            String logCountRaw = rs.getString("log_count");
            logCount = (logCountRaw != null) ? logCountRaw : "0";
        } catch (SQLException ignored) {}

        return new Restaurant(
                safe(rs.getString("restaurant_id")),
                safe(rs.getString("name")),
                safe(rs.getString("categories")),
                safe(rs.getString("price_range")),
                safe(rs.getString("score")),
                safe(rs.getString("ratings")),
                safe(rs.getString("full_address")),
                logCount,
                avgRating
        );
    }

    private MenuItem mapMenuItem(ResultSet rs) throws SQLException {
        return new MenuItem(
                safe(rs.getString("item_id")),
                safe(rs.getString("restaurant_id")),
                safe(rs.getString("menu_section")),
                safe(rs.getString("item_name")),
                safe(rs.getString("description")),
                safe(rs.getString("price"))
        );
    }

    private String safe(String value) {
        return value != null ? value : "";
    }
}