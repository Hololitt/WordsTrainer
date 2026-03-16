package com.hololitt.WordsTrainer.ForwardControllers;


import org.springframework.boot.webmvc.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class Error404ForwardController implements ErrorController {
    @GetMapping("/error")
    public String getNotFoundPage(){

        return "Error404";
    }
}
