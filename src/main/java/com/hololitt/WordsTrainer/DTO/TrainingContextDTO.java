package com.hololitt.WordsTrainer.DTO;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TrainingContextDTO {
    private String randomValue;  //может быть слово или перевод
    private int correctAnswersCount;
    private int languageCardsToLearnAmount;
    private int learnedLanguageCardsAmount;
    private int correctAnswersCountToFinish;

}
