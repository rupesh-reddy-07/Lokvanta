package com.lokvanta.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/lokvanta")
public class HomeController {
	
	@GetMapping("/home")
	public String home() {
		return "Home";
	}
	
	@GetMapping("/register")
	public String register() {
		return "register";
	}
	
	 @GetMapping("/login")
	    public String login() {
	        return "login";
	    }
}

