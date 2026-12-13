package com.lokvanta.controller.web;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Year;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.lokvanta.repository.IssueReportRepository;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/lokvanta")
public class HomeController {

    private final IssueReportRepository issueReportRepository;

    public HomeController(IssueReportRepository issueReportRepository) {
        this.issueReportRepository = issueReportRepository;
    }

    @GetMapping("/home")
    public String home(HttpSession session, Model model) {
        boolean isLoggedIn = session.getAttribute("userId") != null;
        String userType = String.valueOf(session.getAttribute("userType"));

        model.addAttribute("isLoggedIn", isLoggedIn);
        model.addAttribute("isCitizen", isLoggedIn && "CITIZEN".equals(userType));
        model.addAttribute("isOfficial", isLoggedIn && "OFFICIAL".equals(userType));
        model.addAttribute("isContractor", isLoggedIn && "CONTRACTOR".equals(userType));

        model.addAttribute("issuesReported", issueReportRepository.count());
        model.addAttribute("issuesResolved", issueReportRepository.countByStatus("RESOLVED"));
        model.addAttribute("activeCitizens", issueReportRepository.countCitizensWhoReported());

        BigDecimal averageHours = issueReportRepository.findAverageApprovalHours();
        String approvalTime = averageHours == null
                ? "No data"
                : averageHours.setScale(1, RoundingMode.HALF_UP).toPlainString() + " h";

        model.addAttribute("averageApprovalTime", approvalTime);
        model.addAttribute("copyrightYear", Year.now().getValue());

        return "Home";
    }

    @GetMapping("/register")
    public String register(HttpSession session) {
        if (session.getAttribute("userId") != null) {
            return "redirect:/lokvanta/home";
        }

        return "register";
    }

    @GetMapping("/login")
    public String login(HttpSession session) {
        if (session.getAttribute("userId") != null) {
            return "redirect:/lokvanta/home";
        }

        return "login";
    }
}