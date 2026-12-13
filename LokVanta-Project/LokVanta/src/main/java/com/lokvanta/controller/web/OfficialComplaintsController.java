
package com.lokvanta.controller.web;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import com.lokvanta.model.UserType;

@Controller
public class OfficialComplaintsController {

    @GetMapping("/lokvanta/official-complaints")
    public String showAssignedComplaints(HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");
        Object userType = session.getAttribute("userType");

        // Check whether the user is logged in.
        if (userId == null) {
            return "redirect:/lokvanta/login";
        }

        // Only Officials can access Assigned Complaints.
        if (userType != UserType.OFFICIAL) {
            return "redirect:/lokvanta/home";
        }

        return "official-complaints";
    }
}
