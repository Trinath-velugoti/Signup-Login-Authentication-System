package com.example.project.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.view.RedirectView;

@Controller
public class ContentController {

    @GetMapping("/login")
    public RedirectView login() {
        return new RedirectView("/login.html");
    }

    @GetMapping("/signup")
    public RedirectView signup() {
        return new RedirectView("/signup.html");
    }
    
    @GetMapping("/index")
    public String index() {  
        return "redirect:/index.html";
    }
    
}
