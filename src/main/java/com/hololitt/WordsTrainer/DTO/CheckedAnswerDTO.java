package com.hololitt.WordsTrainer.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CheckedAnswerDTO{
    private boolean answerExists;
       private final Boolean isCorrect;
       private String correctAnswer;
       private String userAnswer;
       private Boolean repeatFlashCardsTraining;

       public CheckedAnswerDTO(boolean answerExists, Boolean isCorrect, Boolean repeatFlashCardsTraining){
           this.isCorrect = isCorrect;
           this.repeatFlashCardsTraining = repeatFlashCardsTraining;
           this.answerExists = answerExists;
       }

}
