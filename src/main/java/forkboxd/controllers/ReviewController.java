package forkboxd.controllers;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

import forkboxd.services.ReviewService;
import forkboxd.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/reviews")
public class ReviewController {

    private final ReviewService reviewService;
    private final UserService userService;

    @Autowired
    public ReviewController(ReviewService reviewService, UserService userService) {
        this.reviewService = reviewService;
        this.userService = userService;
    }

    @PostMapping("/add")
    public String addReview(@RequestParam("restaurantId") String restaurantId, @RequestParam("rating") int rating, @RequestParam("reviewText") String reviewText) {
        try {
            int userId = Integer.parseInt(userService.getLoggedInUser().getUserId());
            reviewService.addReview(userId, Integer.parseInt(restaurantId), rating, reviewText);
            return "redirect:/restaurants/" + restaurantId;
        } catch (SQLException e) {
            String msg = URLEncoder.encode("Failed to submit review.", StandardCharsets.UTF_8);
            return "redirect:/restaurants/" + restaurantId + "?error=" + msg;
        }
    }

    @PostMapping("/update")
    public String updateReview(@RequestParam("reviewId") String reviewId, @RequestParam("rating") int rating, @RequestParam("reviewText") String reviewText) {
        try {
            int userId = Integer.parseInt(userService.getLoggedInUser().getUserId());
            reviewService.updateReview(Integer.parseInt(reviewId), userId, rating, reviewText);
            return "redirect:/profile";
        } catch (SQLException e) {
            String msg = URLEncoder.encode("Failed to update review.", StandardCharsets.UTF_8);
            return "redirect:/profile?error=" + msg;
        }
    }

    @PostMapping("/delete")
    public String deleteReview(@RequestParam("reviewId") String reviewId) {
        try {
            int userId = Integer.parseInt(userService.getLoggedInUser().getUserId());
            reviewService.deleteReview(Integer.parseInt(reviewId), userId);
            return "redirect:/profile";
        } catch (SQLException e) {
            String msg = URLEncoder.encode("Failed to delete review.", StandardCharsets.UTF_8);
            return "redirect:/profile?error=" + msg;
        }
    }
}
