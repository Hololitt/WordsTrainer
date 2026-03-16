package com.hololitt.WordsTrainer.DTO;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CheckAnswerDTO {
    private boolean answerExists;
    private boolean isCorrect;
    private boolean repeatFlashCardsTraining;
    private String correctAnswer;
}