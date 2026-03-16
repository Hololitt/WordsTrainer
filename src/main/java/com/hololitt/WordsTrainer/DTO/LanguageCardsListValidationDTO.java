package com.hololitt.WordsTrainer.DTO;

import lombok.Data;

@Data
public class LanguageCardsListValidationDTO {
    private ErrorDTO errorDTO;
    private final Boolean isValid;

    public LanguageCardsListValidationDTO(Boolean isValid, ErrorDTO errorDTO){
        this.errorDTO = errorDTO;
        this.isValid = isValid;
    }

    public LanguageCardsListValidationDTO(Boolean isValid){
        this.isValid = isValid;

    }
}
