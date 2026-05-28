package forkboxd.models;

/**
 * Represents one row from the menu_items table.
 */
public class MenuItem {

    private final String itemId;
    private final String restaurantId;
    private final String menuSection;
    private final String itemName;
    private final String description;
    private final String price;

    public MenuItem(String itemId, String restaurantId, String menuSection, String itemName, String description, String price) {
        this.itemId = itemId;
        this.restaurantId = restaurantId;
        this.menuSection = menuSection;
        this.itemName = itemName;
        this.description = description;
        this.price = price;
    }

    public String getItemId() {
        return itemId;
    }
    public String getRestaurantId() {
        return restaurantId;
    }
    public String getMenuSection() {
        return menuSection;
    }
    public String getItemName() {
        return itemName;
    }
    public String getDescription() {
        return description;
    }
    public String getPrice() {
        return price;
    }
}
