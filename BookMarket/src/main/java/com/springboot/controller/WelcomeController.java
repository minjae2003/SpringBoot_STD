package com.springboot.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WelcomeController {

	@GetMapping({"/", "/home"})
	public String welcome(Model model) {
		model.addAttribute("greeting", "Welcome to BookMarket!");
		model.addAttribute("strapline", "도서 쇼핑몰에 오신 것을 환영합니다.");
		return "welcome";   // templates/welcome.html
	}
}