package forkboxd.controllers;

import forkboxd.models.Review;
import forkboxd.models.User;
import forkboxd.services.MealLogService;
import forkboxd.services.ReviewService;
import forkboxd.services.UserService;
import java.sql.SQLException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;


@Controller
@RequestMapping("/profile")
public class ProfileController {

    private final UserService userService;
    private final MealLogService mealLogService;
    private final ReviewService reviewService;

    @Autowired
    public ProfileController(UserService userService, MealLogService mealLogService, ReviewService reviewService) {
        this.userService = userService;
        this.mealLogService = mealLogService;
        this.reviewService = reviewService;
    }

    @GetMapping
    public ModelAndView webpage(@RequestParam(name = "error", required = false) String error) {
        ModelAndView mv = new ModelAndView("profile_page");

        try {
            User user = userService.getLoggedInUser();
            mv.addObject("username", user.getUsername());
            mv.addObject("email",    user.getEmail());

            int[] stats = mealLogService.getUserStats(user.getUserId());
            mv.addObject("totalMeals",       stats[0]);
            mv.addObject("uniqueRestaurants", stats[1]);

            List<Review> reviews = reviewService.getReviewsByUser(Integer.parseInt(user.getUserId()));
            mv.addObject("reviews", reviews);

            if (reviews.isEmpty()) {
                mv.addObject("isNoReviews", true);
            }
        } catch (SQLException e) {
            mv.addObject("errorMessage", "Failed to load profile.");
        }

        if (error != null) {
            mv.addObject("errorMessage", error);
        }
        return mv;
    }
}
