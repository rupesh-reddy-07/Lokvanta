
package com.lokvanta.controller.web;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.lokvanta.model.UserType;

@Controller
public class ComplaintDetailsController {

    @GetMapping("/lokvanta/complaint-details/{reportId}")
    public String showComplaintDetails(
            @PathVariable Long reportId,
            HttpSession session,
            Model model) {

        Long userId = (Long) session.getAttribute("userId");
        Object userType = session.getAttribute("userType");

        // Check whether the user is logged in.
        if (userId == null) {
            return "redirect:/lokvanta/login";
        }

        // Only Officials can view complaint details.
        if (userType != UserType.OFFICIAL) {
            return "redirect:/lokvanta/home";
        }

        model.addAttribute("reportId", reportId);

        return "complaint-details";
    }
}
