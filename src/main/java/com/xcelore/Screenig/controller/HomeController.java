package com.xcelore.Screenig.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "redirect:/home.html";
    }

    @GetMapping("/home")
    public String homePage() {
        return "redirect:/home.html";
    }
}