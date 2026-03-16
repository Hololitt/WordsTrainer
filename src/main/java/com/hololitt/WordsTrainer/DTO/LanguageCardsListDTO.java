package com.hololitt.WordsTrainer.DTO;

import lombok.Data;

import java.util.List;

@Data
public class LanguageCardsListDTO {
    private List<LanguageCardDTO> languageCardList;

    public LanguageCardsListDTO(List<LanguageCardDTO> languageCardList){
        this.languageCardList = languageCardList;
    }
}
