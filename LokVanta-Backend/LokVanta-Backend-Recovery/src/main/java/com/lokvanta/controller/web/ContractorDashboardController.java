
package com.lokvanta.controller.web;

import com.lokvanta.model.UserType;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ContractorDashboardController {

    @GetMapping("/lokvanta/contractor-dashboard")
    public String showDashboard(HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");
        Object userType = session.getAttribute("userType");

        if (userId == null) {
            return "redirect:/lokvanta/login";
        }

        if (userType != UserType.CONTRACTOR) {
            return "redirect:/lokvanta/home";
        }

        return "contractor-dashboard";
    }
}
