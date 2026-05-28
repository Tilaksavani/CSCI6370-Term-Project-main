package forkboxd.controllers;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import forkboxd.models.Restaurant;
import forkboxd.services.RestaurantService;
import java.sql.SQLException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

/**
 * Handles / — the home/discover page.
 */
@Controller
@RequestMapping
public class HomeController {

    private final RestaurantService restaurantService;

    @Autowired
    public HomeController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    @GetMapping
    public ModelAndView webpage(@RequestParam(name = "error", required = false) String error) {
        ModelAndView mv = new ModelAndView("home_page");

        try {
            List<Restaurant> trending = restaurantService.getTrendingRestaurants();
            
            if (trending.isEmpty()) {
                trending = restaurantService.getRestaurants(null, null);
                mv.addObject("isFallback", true);
            }
            mv.addObject("trendingRestaurants", trending);

        } catch (SQLException e) {
            mv.addObject("errorMessage", "Failed to load trending restaurants.");
        }

        if (error != null) {
            mv.addObject("errorMessage", error);
        }
        return mv;
    }
}
