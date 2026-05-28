package forkboxd.models;

/**
 * Represents one row from the restaurants table.
 */
public class Restaurant {

    private final String restaurantId;
    private final String name;
    private final String categories;
    private final String priceRange;
    private final String score;
    private final String ratings;
    private final String fullAddress;
    private final String logCount;
    private final String avgRating;

    public Restaurant(String restaurantId, String name, String categories, String priceRange, String score, String ratings,String fullAddress, String logCount, String avgRating) {
        this.restaurantId = restaurantId;
        this.name = name;
        this.categories = categories;
        this.priceRange = priceRange;
        this.score = score;
        this.ratings = ratings;
        this.fullAddress = fullAddress;
        this.logCount = logCount;
        this.avgRating = avgRating;
    }

    public String getRestaurantId() { 
        return restaurantId; 
    }
    public String getName() {
        return name;
    }
    public String getCategories() {
        return categories;
    }
    public String getPriceRange() {
        return priceRange;
    }
    public String getScore() {
        return score;
    }
    public String getRatings() {
        return ratings;
    }
    public String getFullAddress() {
        return fullAddress;
    }
    public String getLogCount() {
        return logCount;
    }
    public String getAvgRating() {
        return avgRating;
    }
}
