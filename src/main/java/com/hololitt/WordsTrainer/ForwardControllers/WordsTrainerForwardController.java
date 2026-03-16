package com.hololitt.WordsTrainer.ForwardControllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WordsTrainerForwardController {

    @GetMapping("/create-cards")
    public String showCreateCardsPage(){
        return "create-cards";
    }
    @GetMapping("/training")
    public String showTrainingPage(){
        return "training";
    }

    @GetMapping("/result")
    public String showTrainingResult(){
        return "result";
    }
}
