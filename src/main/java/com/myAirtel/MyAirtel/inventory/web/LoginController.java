package com.myAirtel.MyAirtel.inventory.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    @Value("${app.security.username}")
    private String username;

    @Value("${app.security.password}")
    private String password;

    @GetMapping("/login")
    public String loginPage(Model model) {
        model.addAttribute("demoUsername", username);
        model.addAttribute("demoPassword", password);
        return "login";
    }
}
