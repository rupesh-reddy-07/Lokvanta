package com.lokvanta.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MyComplaintsController {

    @GetMapping("/lokvanta/my-complaints")
    public String showMyComplaints() {
        return "my-complaints";
    }
}