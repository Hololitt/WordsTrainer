package com.hololitt.WordsTrainer.controllers;

import com.hololitt.WordsTrainer.DTO.ErrorDTO;
import com.hololitt.WordsTrainer.DTO.LanguageCardDTO;
import com.hololitt.WordsTrainer.enums.OperationStatus;
import com.hololitt.WordsTrainer.models.*;
import com.hololitt.WordsTrainer.services.LanguageCardCacheService;
import com.hololitt.WordsTrainer.services.LanguageCardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.file.AccessDeniedException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/words-trainer/language-cards")
@RequiredArgsConstructor
@SuppressWarnings("unused")
public class LanguageCardController {

    private final CurrentUserProvider currentUserProvider;
    private final LanguageCardService languageCardService;
    private final LanguageCardCacheService languageCardCacheService;

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteLanguageCard(@PathVariable int id) throws AccessDeniedException {
        long userId = currentUserProvider.getUserId();

        languageCardService.deleteLanguageCardById(id, userId);
        languageCardService.deleteLanguageCardsCache(userId);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/by-user")
    public ResponseEntity<List<LanguageCardDTO>> getUserLanguageCards() throws AccessDeniedException {
        long id = currentUserProvider.getUserId();
        List<LanguageCard> languageCards = languageCardService.getLanguageCardsByUserId(id);

        List<LanguageCardDTO> languageCardDTOList = languageCardService.convertInDTO(languageCards);
        return ResponseEntity.ok(languageCardDTOList);
    }

    @DeleteMapping("/delete-created-card")
    public ResponseEntity<HttpStatus> deleteCreatedLanguageCard(@RequestBody LanguageCardCreationForm form) throws AccessDeniedException{
        long userId = currentUserProvider.getUserId();

        OperationStatus status = languageCardCacheService.deleteCreatedLanguageCard(form, userId);

        if(status.equals(OperationStatus.SUCCESS)){
            return ResponseEntity.ok().build();
        }

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<LanguageCard> getLanguageCard(@PathVariable int id) throws AccessDeniedException {
        LanguageCard card =
                languageCardService.findLanguageCardByIdAndUserId(id, currentUserProvider.getUserId());

        return card == null
                ? ResponseEntity.notFound().build()
                : ResponseEntity.ok(card);
    }

    @PostMapping("/create")
    public ResponseEntity<?> createLanguageCard(
            @RequestBody LanguageCardCreationForm form) throws AccessDeniedException {

        long userId = currentUserProvider.getUserId();

        String word = form.getWord().trim();
        String translation = form.getTranslation().trim();

        if (languageCardService.isLanguageCardExists(word, translation)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ErrorDTO("LANGUAGE_CARD_ALREADY_EXISTS"));
        }

        languageCardCacheService.addCreatedLanguageCard(form, userId);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/updateCreated")
    public ResponseEntity<HttpStatus> updateCreatedLanguageCard(@RequestBody LanguageCardFormUpdateRequest request) throws AccessDeniedException {
        LanguageCardCreationForm updatedForm = request.getUpdatedForm();
        LanguageCardCreationForm oldForm = request.getOldForm();

        if (languageCardService.isLanguageCardExists(updatedForm.getWord(), updatedForm.getTranslation())) {
            return ResponseEntity.badRequest().build();
        }

        languageCardCacheService.updateCreatedLanguageCard(oldForm, updatedForm, currentUserProvider.getUserId());
        return ResponseEntity.ok(HttpStatus.OK);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<Void> updateLanguageCard(
            @PathVariable long id,
            @RequestBody LanguageCardEditForm form) throws AccessDeniedException {

        long userId = currentUserProvider.getUserId();

OperationStatus operationStatus = languageCardService.updateLanguageCard(form, userId, id);

if(operationStatus.equals(OperationStatus.SUCCESS)){
    languageCardService.deleteLanguageCardsCache(userId);
    return ResponseEntity.ok().build();
}else{
    return ResponseEntity.notFound().build();
}

    }

    @GetMapping("/stats/learned")
    public ResponseEntity<Map<LocalDate, Long>> getLearnedWordsStats() throws AccessDeniedException {
        long userId = currentUserProvider.getUserId();

        return ResponseEntity.ok(languageCardService.getLearnedWordsStats(userId));
    }

    @GetMapping("/created")
    public ResponseEntity<List<LanguageCard>> getCreatedLanguageCards() throws AccessDeniedException {
        return ResponseEntity.ok(
                languageCardCacheService.getCreatedLanguageCards(currentUserProvider.getUserId())
        );
    }
    @GetMapping("/card-exists")
    public ResponseEntity<Boolean> cardExists(@RequestBody LanguageCardCreationForm languageCardCreationForm) throws AccessDeniedException {
      boolean exists = languageCardService.doesCardExists(languageCardCreationForm, currentUserProvider.getUserId());

      return ResponseEntity.ok(exists);
    }
}
