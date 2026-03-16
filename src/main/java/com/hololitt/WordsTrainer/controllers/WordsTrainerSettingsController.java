package com.hololitt.WordsTrainer.controllers;

import com.hololitt.WordsTrainer.models.CurrentUserProvider;
import com.hololitt.WordsTrainer.models.UserSettings;
import com.hololitt.WordsTrainer.models.WordsTrainerSettings;
import com.hololitt.WordsTrainer.services.UserSettingsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.file.AccessDeniedException;

@RestController
@RequestMapping("api/WordsTrainer/settings")
@SuppressWarnings("unused")
@RequiredArgsConstructor
public class WordsTrainerSettingsController {
    private final UserSettingsService userSettingsService;
    private final CurrentUserProvider currentUserProvider;

    @PostMapping("/setSettings")
    public ResponseEntity<Void> setSettings(@RequestBody @Valid WordsTrainerSettings wordsTrainerSettings) throws AccessDeniedException {
        long userId = currentUserProvider.getUserId();

        userSettingsService.updateUserSettings(
                UserSettings.builder()
                        .userId(userId)
                        .countLanguageCardsToRepeat(wordsTrainerSettings.getCountLanguageCardsToRepeat())
                        .correctAnswersCountToFinish(wordsTrainerSettings.getCorrectAnswersCountToFinish())
                        .flashCardsTrainingVariety(wordsTrainerSettings.getFlashCardsTrainingVariety())
                        .languageCardsWritingEnabled(wordsTrainerSettings.getLanguageCardsWritingEnabled())
                        .translationRequestVariety(wordsTrainerSettings.getTranslationRequestVariety())
                        .correctAnswersDecrementIfMistakeEnabled(wordsTrainerSettings.getCorrectAnswersDecrementIfMistakeEnabled())
                        .build(),
                userId
        );
        return ResponseEntity.ok().build();
    }

    @GetMapping("/getSettings")
    public ResponseEntity<WordsTrainerSettings> getSettings() throws AccessDeniedException {
        long userId = currentUserProvider.getUserId();

      WordsTrainerSettings wordsTrainerSettings = userSettingsService.getWordsTrainerSettings(userId);

       return ResponseEntity.ok(wordsTrainerSettings);
    }
}
