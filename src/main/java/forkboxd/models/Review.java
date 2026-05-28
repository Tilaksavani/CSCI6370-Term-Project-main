package forkboxd.models;

/**
 * Represents one row from reviews joined with users and restaurants.
 */
public class Review {

    private final int reviewId;
    private final String username;
    private final int rating;
    private final String reviewText;
    private final String reviewDate;
    private final String restaurantName;
    private final int restaurantId;

    public Review(int reviewId, String username, int rating, String reviewText, String reviewDate, String restaurantName, int restaurantId) {
        this.reviewId = reviewId;
        this.username = username;
        this.rating = rating;
        this.reviewText = reviewText;
        this.reviewDate = reviewDate;
        this.restaurantName = restaurantName;
        this.restaurantId = restaurantId;
    }
    
    public int getReviewId() {
        return reviewId;
    }
    public String getUsername() {
        return username;
    }
    public int getRating() {
        return rating;
    }
    public String getReviewText() {
        return reviewText;
    }
    public String getReviewDate() {
        return reviewDate;
    }
    public String getRestaurantName() {
        return restaurantName;
    }
    public int getRestaurantId() {
        return restaurantId;
    }
}
