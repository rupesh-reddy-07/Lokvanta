
package com.lokvanta.controller.web;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import com.lokvanta.dto.UserProfileResponseDTO;
import com.lokvanta.model.UserType;
import com.lokvanta.service.UserService;

@Controller
public class ReportIssueController {

    private final UserService userService;

    // Constructor injection
    public ReportIssueController(UserService userService) {
        this.userService = userService;
    }

    // Allow only logged-in Citizens to open the Report Issue page
    @GetMapping("/lokvanta/report-issue")
    public String reportIssue(HttpSession session) {

        // Get the logged-in user's ID from the session
        Long userId = (Long) session.getAttribute("userId");

        // If not logged in, redirect to Login
        if (userId == null) {
            return "redirect:/lokvanta/login";
        }

        // Retrieve the logged-in user's account details
        UserProfileResponseDTO profile =
                userService.getUserProfile(userId);

        // Allow access only to Citizens
        if (profile == null || profile.getUserType() != UserType.CITIZEN) {
            return "redirect:/lokvanta/home";
        }

        // Open the Report Issue page
        return "report-issue";
    }
}
