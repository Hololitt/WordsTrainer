package com.hololitt.WordsTrainer.models;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserStats {
    private String username;
private Integer totalMistakesCount;
private Integer countLanguageCards;
private Integer languageCardsRepetitionCount;


}
