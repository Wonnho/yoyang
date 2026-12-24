package com.yoyang.apiController;

import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {
//
//    @GetMapping("/login")
//    public String login() {
//        return "login";
//    }

    @GetMapping("/login")
    public String login(@RequestParam(required = false) String error,
                        CsrfToken csrfToken, // null if CSRF is disabled
                        Model model) {
        model.addAttribute("loginError", error != null);
        model.addAttribute("csrfParameterName", csrfToken != null ? csrfToken.getParameterName() : "_csrf");
        model.addAttribute("csrfToken", csrfToken != null ? csrfToken.getToken() : "");
        return "login";
    }
}