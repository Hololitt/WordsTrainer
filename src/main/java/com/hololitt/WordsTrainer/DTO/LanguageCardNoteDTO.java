package com.hololitt.WordsTrainer.DTO;

import com.hololitt.WordsTrainer.enums.OperationStatus;
import com.hololitt.WordsTrainer.models.LanguageCardNote;
import lombok.Builder;
import lombok.Data;

import java.util.Set;

@Data
@Builder
public class LanguageCardNoteDTO {
    private OperationStatus operationStatus;
    private Set<LanguageCardNote> languageCardNoteSet;
}
