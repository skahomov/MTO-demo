package com.example.MTO.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Slf4j
@Controller
public class HomeController {

    @GetMapping("/")
    public String homePage() {
        log.debug("Отображение главной страницы");
        return "redirect:/mto/inventory";
    }

    @GetMapping("/mto")
    public String mtoHomePage() {
        log.debug("Отображение главной страницы");
        return "redirect:/mto/inventory";
    }
}
