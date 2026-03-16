package com.hololitt.WordsTrainer.models;

import com.hololitt.WordsTrainer.enums.FlashCardsTrainingVariety;
import com.hololitt.WordsTrainer.enums.TrainingType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class WordsTrainerSettings {
    private int correctAnswersCountToFinish;
    private TrainingType translationRequestVariety;
    private int countLanguageCardsToRepeat;
    private FlashCardsTrainingVariety flashCardsTrainingVariety;
    private Boolean languageCardsWritingEnabled;
    private Boolean correctAnswersDecrementIfMistakeEnabled;
}
