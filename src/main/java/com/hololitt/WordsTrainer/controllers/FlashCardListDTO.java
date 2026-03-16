package com.hololitt.WordsTrainer.controllers;

import com.hololitt.WordsTrainer.models.LanguageCardCreationForm;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class FlashCardListDTO {
    private final Boolean isValid;
    private List<LanguageCardCreationForm> languageCardDTOList;

    public FlashCardListDTO(Boolean isValid){
        this.isValid = isValid;
    }
}
