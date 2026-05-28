package forkboxd.controllers;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import forkboxd.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;


@Controller
@RequestMapping("/register")
public class RegistrationController {

    private final UserService userService;

    @Autowired
    public RegistrationController(UserService userService) {
        this.userService = userService;
    }


    @GetMapping
    public ModelAndView webpage(@RequestParam(name = "error", required = false) String error) {
        ModelAndView mv = new ModelAndView("register_page");
        mv.addObject("errorMessage", error);
        return mv;
    }


    @PostMapping
    public String register(@RequestParam("username") String username, @RequestParam("email") String email, @RequestParam("password") String password, @RequestParam("passwordRepeat") String passwordRepeat) {

        if (password.trim().length() < 3) {
            String msg = URLEncoder.encode("Password must be at least 3 characters.", StandardCharsets.UTF_8);
            return "redirect:/register?error=" + msg;
        }
        if (!password.equals(passwordRepeat)) {
            String msg = URLEncoder.encode("Passwords do not match.", StandardCharsets.UTF_8);
            return "redirect:/register?error=" + msg;
        }
        try {
            boolean ok = userService.registerUser(username, email, password);
            if (ok) {
                return "redirect:/login";
            }
            String msg = URLEncoder.encode("Registration failed. Please try again.", StandardCharsets.UTF_8);
            return "redirect:/register?error=" + msg;
        } catch (Exception e) {
            String msg = URLEncoder.encode("An error occurred: " + e.getMessage(), StandardCharsets.UTF_8);
            return "redirect:/register?error=" + msg;
        }
    }
}
