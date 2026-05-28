package forkboxd.models;

/**
 * Represents one row from meal_logs joined with menu_items and restaurants.
 * Used on the My Food Diary page.
 */
public class MealLog {

    private final String logId;
    private final String logDate;
    private final String itemName;
    private final String menuSection;
    private final String restaurantName;
    private final String restaurantId;
    private final String price;

    public MealLog(String logId, String logDate, String itemName, String menuSection, String restaurantName, String restaurantId, String price) {
        this.logId = logId;
        this.logDate = logDate;
        this.itemName = itemName;
        this.menuSection = menuSection;
        this.restaurantName = restaurantName;
        this.restaurantId = restaurantId;
        this.price = price;
    }

    public String getLogId() { 
        return logId;
    }
    public String getLogDate() {
        return logDate;
    }
    public String getItemName() {
        return itemName;
    }
    public String getMenuSection() {
        return menuSection;
    }
    public String getRestaurantName() {
        return restaurantName;
    }
    public String getRestaurantId() {
        return restaurantId;
    }
    public String getPrice() {
        return price;
    }
}
