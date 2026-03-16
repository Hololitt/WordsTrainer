package com.hololitt.WordsTrainer.DTO;

import java.time.LocalDateTime;

public record LanguageCardDTO(
        int id,
        String word,
        String translation,
        int mistakesCount,
        int repeatCount,
        LocalDateTime creationDate,
        LocalDateTime lastRepetition,
        Boolean isLastLearned
) {
}
