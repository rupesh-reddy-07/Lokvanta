
package com.lokvanta.controller.web;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import com.lokvanta.model.UserType;

@Controller
public class OfficialDashboardController {

    @GetMapping("/lokvanta/official-dashboard")
    public String showDashboard(HttpSession session) {

        // Get the logged-in user's details.
        Long userId = (Long) session.getAttribute("userId");
        Object userType = session.getAttribute("userType");

        // Redirect users who are not logged in.
        if (userId == null) {
            return "redirect:/lokvanta/login";
        }

        // Only Officials can access this dashboard.
        if (userType != UserType.OFFICIAL) {
            return "redirect:/lokvanta/home";
        }

        return "official-dashboard";
    }
}
