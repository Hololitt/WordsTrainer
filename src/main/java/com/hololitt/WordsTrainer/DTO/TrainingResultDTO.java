package com.hololitt.WordsTrainer.DTO;

import com.hololitt.WordsTrainer.models.LanguageCard;

import java.util.List;
import java.util.Map;

public record TrainingResultDTO(
        List<LanguageCard> languageCardList,
        Map<LanguageCard, Integer> mistakesDuringTraining
) {
}
