package forkboxd.services;

import forkboxd.models.Review;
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
public class ReviewService {

    private final DataSource dataSource;

    @Autowired
    public ReviewService(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public List<Review> getReviewsByRestaurant(int restaurantId) throws SQLException {
        final String sql = "SELECT rv.review_id, u.username, rv.rating, rv.review_text, " +
                           "rv.review_date, r.name AS restaurant_name, rv.restaurant_id " +
                           "FROM reviews rv " +
                           "JOIN users u ON rv.user_id = u.user_id " +
                           "JOIN restaurants r ON rv.restaurant_id = r.restaurant_id " +
                           "WHERE rv.restaurant_id = ? " +
                           "ORDER BY rv.review_date DESC";
        
        List<Review> reviews = new ArrayList<>();
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, restaurantId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    reviews.add(new Review(
                        rs.getInt("review_id"),
                        safe(rs.getString("username")),
                        rs.getInt("rating"),
                        safe(rs.getString("review_text")),
                        safe(rs.getString("review_date")),
                        safe(rs.getString("restaurant_name")),
                        rs.getInt("restaurant_id")
                    ));
                }
            }
        }
        
        return reviews;
    }

    public List<Review> getReviewsByUser(int userId) throws SQLException {
        final String sql = "SELECT rv.review_id, u.username, rv.rating, rv.review_text, " +
                           "rv.review_date, r.name AS restaurant_name, rv.restaurant_id " +
                           "FROM reviews rv " +
                           "JOIN users u ON rv.user_id = u.user_id " +
                           "JOIN restaurants r ON rv.restaurant_id = r.restaurant_id " +
                           "WHERE rv.user_id = ? " +
                           "ORDER BY rv.review_date DESC";
        
        List<Review> reviews = new ArrayList<>();
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    reviews.add(new Review(
                        rs.getInt("review_id"),
                        safe(rs.getString("username")),
                        rs.getInt("rating"),
                        safe(rs.getString("review_text")),
                        safe(rs.getString("review_date")),
                        safe(rs.getString("restaurant_name")),
                        rs.getInt("restaurant_id")
                    ));
                }
            }
        }
        
        return reviews;
    }

    public boolean addReview(int userId, int restaurantId, int rating, String reviewText) throws SQLException {

        final String checkSql = "SELECT review_id FROM reviews " +
                "WHERE user_id = ? AND restaurant_id = ?";
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement checkpstmt = conn.prepareStatement(checkSql)) {

                checkpstmt.setInt(1, userId);
                checkpstmt.setInt(2, restaurantId);

                try (ResultSet rs = checkpstmt.executeQuery()) {
                    if (rs.next()) {
                        int existingReviewId = rs.getInt("review_id");
                        return updateReview(existingReviewId, userId, rating, reviewText);
                    }
                }
        }


        final String sql = "INSERT INTO reviews (user_id, restaurant_id, rating, review_text, review_date) " +
                           "VALUES (?, ?, ?, ?, CURRENT_DATE)";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setInt(2, restaurantId);
            pstmt.setInt(3, rating);
            pstmt.setString(4, reviewText);
        
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean updateReview(int reviewId, int userId, int rating, String reviewText) throws SQLException {
        final String sql = "UPDATE reviews SET rating = ?, review_text = ?, review_date = CURRENT_DATE " +
                           "WHERE review_id = ? AND user_id = ?";
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, rating);
            pstmt.setString(2, reviewText);
            pstmt.setInt(3, reviewId);
            pstmt.setInt(4, userId);
            
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean deleteReview(int reviewId, int userId) throws SQLException {
        final String sql = "DELETE FROM reviews WHERE review_id = ? AND user_id = ?";
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, reviewId);
            pstmt.setInt(2, userId);
            
            return pstmt.executeUpdate() > 0;
        }
    }

    private String safe(String value) {
        return value != null ? value : "";
    }
}
