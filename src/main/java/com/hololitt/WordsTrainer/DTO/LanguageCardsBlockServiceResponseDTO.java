package com.hololitt.WordsTrainer.DTO;

import com.hololitt.WordsTrainer.enums.OperationStatus;
import com.hololitt.WordsTrainer.models.LanguageCardsBlock;
import lombok.*;

@Builder
@Setter
@Getter
@AllArgsConstructor
public class LanguageCardsBlockServiceResponseDTO {
    public LanguageCardsBlockServiceResponseDTO(boolean success, OperationStatus operationStatus){
        this.success = success;
        this.operationStatus = operationStatus;
    }
    private boolean success;
    private OperationStatus operationStatus;
    private LanguageCardsBlock languageCardsBlock;
}
