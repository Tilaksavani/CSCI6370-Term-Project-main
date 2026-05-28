package forkboxd.controllers;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

import forkboxd.services.MealLogService;
import forkboxd.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;


@Controller
@RequestMapping("/logmeal")
public class MealLogController {

    private final MealLogService mealLogService;
    private final UserService userService;

    @Autowired
    public MealLogController(MealLogService mealLogService, UserService userService) {
        this.mealLogService = mealLogService;
        this.userService = userService;
    }

    @PostMapping
    public String logMeal(@RequestParam("itemId") String itemId, @RequestParam("restaurantId") String restaurantId) {
        try {
            String userId = userService.getLoggedInUser().getUserId();
            mealLogService.logMeal(userId, itemId);
            return "redirect:/restaurants/" + restaurantId;
        } catch (SQLException e) {
            String msg = URLEncoder.encode("Failed to log meal: " + e.getMessage(), StandardCharsets.UTF_8);
            return "redirect:/restaurants/" + restaurantId + "?error=" + msg;
        }
    }
}
