package com.hololitt.WordsTrainer.ForwardControllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class GlobalForwardController {
    @GetMapping("/")
    public String showDashboard(){
        return "dashboard";
    }
    @GetMapping("/settings")
    public String showSettings(){
        return "settings";
    }
}
