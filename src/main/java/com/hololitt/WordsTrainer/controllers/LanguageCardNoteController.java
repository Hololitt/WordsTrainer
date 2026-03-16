package com.hololitt.WordsTrainer.controllers;

import com.hololitt.WordsTrainer.DTO.LanguageCardNoteDTO;
import com.hololitt.WordsTrainer.enums.OperationStatus;
import com.hololitt.WordsTrainer.models.CurrentUserProvider;
import com.hololitt.WordsTrainer.models.LanguageCardCreationForm;
import com.hololitt.WordsTrainer.models.LanguageCardNote;
import com.hololitt.WordsTrainer.services.LanguageCardNoteService;
import com.hololitt.WordsTrainer.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.file.AccessDeniedException;
import java.util.HashSet;
import java.util.Set;

@RestController
@RequestMapping("/WordsTrainer")
@RequiredArgsConstructor
@SuppressWarnings("unused")
public class LanguageCardNoteController {
    private final LanguageCardNoteService languageCardNoteService;
    private final UserService userService;
    private final CurrentUserProvider currentUserProvider;

@GetMapping("/cardsNotes{userId}")
    public ResponseEntity<Set<LanguageCardNote>> getAllLanguageCardNotesByUser(@PathVariable long userId){
    LanguageCardNoteDTO languageCardNoteDTO = languageCardNoteService.findAllByUserId(userId);
    OperationStatus operationStatus = languageCardNoteDTO.getOperationStatus();

    return switch(operationStatus){
        case OK -> ResponseEntity.ok(languageCardNoteDTO.getLanguageCardNoteSet());

        case NOT_FOUND -> ResponseEntity.notFound().build();

        default -> ResponseEntity.internalServerError().build();
    };
}

@PostMapping("/createCardsNotes")
    public ResponseEntity<HttpStatus> saveCardsNotes(@RequestParam Set<LanguageCardCreationForm> languageCardForms){
    Set<LanguageCardNote> languageCardNotes = new HashSet<>();
    languageCardForms.forEach(lc -> {
        LanguageCardNote languageCardNote = new LanguageCardNote();

        languageCardNote.setWord(lc.getWord());
        languageCardNote.setTranslation(lc.getTranslation());
        try {
            languageCardNote.setUserId(Math.toIntExact(currentUserProvider.getUserId()));
        } catch (AccessDeniedException e) {
            throw new RuntimeException(e);
        }

        languageCardNotes.add(languageCardNote);
    });

    LanguageCardNoteDTO languageCardNoteDTO = languageCardNoteService.save(languageCardNotes);
    OperationStatus operationStatus = languageCardNoteDTO.getOperationStatus();

    return switch(operationStatus){
        case OK -> ResponseEntity.ok().build();
        case INVALID_INPUT -> ResponseEntity.badRequest().build();
        default -> ResponseEntity.internalServerError().build();
    };
}
}
