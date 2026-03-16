package com.hololitt.WordsTrainer.services;

import com.hololitt.WordsTrainer.DTO.LanguageCardNoteDTO;
import com.hololitt.WordsTrainer.enums.OperationStatus;
import com.hololitt.WordsTrainer.models.LanguageCardNote;
import com.hololitt.WordsTrainer.repositories.LanguageCardNoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class LanguageCardNoteService {

    private final LanguageCardNoteRepository languageCardNoteRepository;

    public LanguageCardNoteDTO save(Set<LanguageCardNote> languageCardNoteSet){
        if(languageCardNoteSet == null || languageCardNoteSet.isEmpty()){
            return LanguageCardNoteDTO.builder()
                    .operationStatus(OperationStatus.INVALID_INPUT)
                    .build();
        }
        languageCardNoteRepository.saveAll(languageCardNoteSet);
        return LanguageCardNoteDTO.builder()
                .operationStatus(OperationStatus.OK)
                .build();
    }


    public LanguageCardNoteDTO findAllByUserId(long userId){
        Set<LanguageCardNote> languageCardNoteSet = languageCardNoteRepository.findAllByUserId(userId);

        if(languageCardNoteSet == null || languageCardNoteSet.isEmpty()){
            return LanguageCardNoteDTO.builder()
                    .operationStatus(OperationStatus.NOT_FOUND)
                    .build();
        }

        return LanguageCardNoteDTO.builder()
                .operationStatus(OperationStatus.OK)
                .languageCardNoteSet(languageCardNoteSet)
                .build();
    }
}
