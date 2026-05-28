package forkboxd.controllers;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import forkboxd.models.MealLog;
import forkboxd.services.MealLogService;
import forkboxd.services.UserService;
import java.sql.SQLException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;


@Controller
@RequestMapping("/diary")
public class DiaryController {

    private final MealLogService mealLogService;
    private final UserService    userService;

    @Autowired
    public DiaryController(MealLogService mealLogService, UserService userService) {
        this.mealLogService = mealLogService;
        this.userService    = userService;
    }

    @GetMapping
    public ModelAndView webpage(@RequestParam(name = "error", required = false) String error) {
        ModelAndView mv = new ModelAndView("diary_page");

        try {
            String userId = userService.getLoggedInUser().getUserId();
            List<MealLog> logs = mealLogService.getMealLogsByUser(userId);
            mv.addObject("mealLogs", logs);

            if (logs.isEmpty()) {
                mv.addObject("isNoContent", true);
            }
        } catch (SQLException e) {
            mv.addObject("errorMessage", "Failed to load your food diary.");
        }

        if (error != null) {
            mv.addObject("errorMessage", error);
        }
        return mv;
    }

    @PostMapping("/delete")
    public String deleteMealLog(@RequestParam("logId") String logId) {
        try {
            String userId = userService.getLoggedInUser().getUserId();
            mealLogService.deleteMealLog(logId, userId);
            return "redirect:/diary";
        } catch (SQLException e) {
            String msg = URLEncoder.encode("Failed to delete the entry.", StandardCharsets.UTF_8);
            return "redirect:/diary?error=" + msg;
        }
    }
}
