package com.hololitt.WordsTrainer.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class CorrectAnswerToFinishDTO {

    private int correctAnswersCount;
    private int correctAnswersCountToFinish;

    public void incrementCorrectAnswersCountToFinish(){
        correctAnswersCountToFinish++;
    }

    public void incrementCorrectAnswersCount(){
        correctAnswersCount++;
    }
}
