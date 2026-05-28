package forkboxd.controllers;

import forkboxd.models.MenuItem;
import forkboxd.models.Restaurant;
import forkboxd.models.Review;
import forkboxd.services.RestaurantService;
import forkboxd.services.ReviewService;
import java.sql.SQLException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

@Controller
@RequestMapping("/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;
    private final ReviewService reviewService;

    @Autowired
    public RestaurantController(RestaurantService restaurantService, ReviewService reviewService) {
        this.restaurantService = restaurantService;
        this.reviewService = reviewService;
    }

    @GetMapping
    public ModelAndView browser(@RequestParam(name = "priceRange", required = false) String priceRange, @RequestParam(name = "keyword", required = false) String keyword, @RequestParam(name = "error", required = false) String error) {
        ModelAndView mv = new ModelAndView("restaurants_page");

        try {
            List<Restaurant> restaurants = restaurantService.getRestaurants(priceRange, keyword);
            mv.addObject("restaurants", restaurants);

            if (restaurants.isEmpty()) {
                mv.addObject("isNoContent", true);
            }
        } catch (SQLException e) {
            mv.addObject("errorMessage", "Failed to load restaurants.");
        }

        mv.addObject("priceRange", priceRange == null ? "" : priceRange);
        mv.addObject("keyword", keyword == null ? "" : keyword);
        if (error != null) {
            mv.addObject("errorMessage", error);
        }
        return mv;
    }


    @GetMapping("/{restaurantId}")
    public ModelAndView detail(@PathVariable("restaurantId") String restaurantId, @RequestParam(name = "error", required = false) String error) {
        ModelAndView mv = new ModelAndView("restaurant_detail_page");


        try {
            Restaurant restaurant = restaurantService.getRestaurantById(restaurantId);
            if (restaurant == null) {
                mv.addObject("errorMessage", "Restaurant not found.");
                return mv;
            }

            List<MenuItem> menuItems = restaurantService.getMenuItemsByRestaurant(restaurantId);
            List<MenuItem> topDishes = restaurantService.getTopDishesByRestaurant(restaurantId);
            List<Review> reviews = reviewService.getReviewsByRestaurant(Integer.parseInt(restaurantId));

            mv.addObject("restaurant", restaurant);
            mv.addObject("restaurantId", restaurantId);
            mv.addObject("menuItems", menuItems);
            mv.addObject("topDishes", topDishes);
            mv.addObject("reviews", reviews);

            if (reviews.isEmpty()) {
                mv.addObject("isNoReviews", true);
            }
        } catch (SQLException e) {
            mv.addObject("errorMessage", "Failed to load restaurant details.");
        }

        if (error != null) {
            mv.addObject("errorMessage", error);
        }
        return mv;
    }
}
