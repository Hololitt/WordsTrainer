package com.hololitt.WordsTrainer.controllers;

import com.hololitt.WordsTrainer.DTO.*;
import com.hololitt.WordsTrainer.enums.FlashCardsTrainingVariety;
import com.hololitt.WordsTrainer.models.*;
import com.hololitt.WordsTrainer.services.*;
import com.hololitt.WordsTrainer.validators.LanguageCardValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.file.AccessDeniedException;
import java.util.*;
@RestController
@RequestMapping("/api/words-trainer")
@RequiredArgsConstructor
@SuppressWarnings("unused")
public class WordsTrainerController {

    private final CurrentUserProvider currentUserProvider;
    private final LanguageCardService languageCardService;
    private final TrainingContextHolder trainingContextHolder;
    private final LanguageCardCacheService languageCardCacheService;
    private final WordsTrainerService wordsTrainerService;
    private final LanguageCardValidator languageCardValidator;
    private final FlashCardService flashCardService;
    private final LastLearnedLanguageCardsService lastLearnedLanguageCardsService;
    private final UserSettingsService userSettingsService;

    @PostMapping("/cancel")
    public ResponseEntity<Void> cancelTraining() throws AccessDeniedException {
        long userId = currentUserProvider.getUserId();
        trainingContextHolder.cleanUpContext();
        languageCardCacheService.deleteCreatedLanguageCards(userId);
        return ResponseEntity.ok().build();
    }


    @GetMapping("/settings/writing-mode")
    public ResponseEntity<Boolean> getWritingMode() throws AccessDeniedException {
        long userId = currentUserProvider.getUserId();
        return ResponseEntity.ok(
                userSettingsService.getUserSettings(userId).getLanguageCardsWritingEnabled()
        );
    }


    @GetMapping("/cards/created")
    public ResponseEntity<List<LanguageCard>> getCreatedLanguageCards() throws AccessDeniedException {
        long userId = currentUserProvider.getUserId();
        return ResponseEntity.ok(
                languageCardCacheService.getCreatedLanguageCards(userId)
        );
    }


    @PostMapping("/training-state")
    public ResponseEntity<TrainingStateResponseDTO> getTrainingState() throws AccessDeniedException {
        double progress = wordsTrainerService.calculateProgressPercent();

        if(progress == 100){
            return ResponseEntity.ok(new TrainingStateResponseDTO(progress));
        }

        wordsTrainerService.setTrainingType();
        LanguageCard card = trainingContextHolder.getRandomLanguageCard();
        TrainingContextDTO context = createTrainingDTO(card);

        return ResponseEntity.ok(
                new TrainingStateResponseDTO(context, progress)
        );
    }

    private TrainingContextDTO createTrainingDTO(LanguageCard card) throws AccessDeniedException {
        long userId = currentUserProvider.getUserId();
        return TrainingContextDTO.builder()
                .randomValue(trainingContextHolder.getRandomValue())
                .correctAnswersCount(wordsTrainerService.calculateCorrectAnswersCount(card))
                .languageCardsToLearnAmount(trainingContextHolder.getLanguageCardsToLearn().size())
                .learnedLanguageCardsAmount(trainingContextHolder.getLearnedLanguageCards().size())
                .correctAnswersCountToFinish(userSettingsService.getUserSettings(userId)
                        .getCorrectAnswersCountToFinish())
                .build();
    }


        @PostMapping("/check-answer")
        public ResponseEntity<CheckedAnswerDTO> checkAnswer(@RequestBody TranslationModel translationModel) throws AccessDeniedException {
            CheckAnswerDTO result = wordsTrainerService.checkAnswer(translationModel);
            if (result.isCorrect()) {
                return ResponseEntity.ok(new CheckedAnswerDTO(result.isAnswerExists(),
                        true, result.isRepeatFlashCardsTraining()));
            } else {
                return ResponseEntity.ok(
                        new CheckedAnswerDTO(result.isAnswerExists(), false, result.getCorrectAnswer(),
                                translationModel.getAnswer(), result.isRepeatFlashCardsTraining())
                );
            }
        }

    @PostMapping("/flash-card-list")
    public ResponseEntity<FlashCardListDTO> generateFlashCardList(@RequestBody LanguageCardCreationForm form){
        List<LanguageCard> languageCards = trainingContextHolder.getLanguageCardsToLearn();

List<LanguageCardCreationForm> languageCardFormList = languageCardService.convertInCreationForm(languageCards);

List<LanguageCardCreationForm> sortedList = languageCardService.generateFlashCardList(languageCardFormList, form);

if(sortedList.isEmpty()){
    return ResponseEntity.ok(new FlashCardListDTO(false));
}

return ResponseEntity.ok(new FlashCardListDTO(true, sortedList));
    }

    @PostMapping("/finish")
    public ResponseEntity<TrainingResultDTO> finishTraining() throws AccessDeniedException {
        long userId = currentUserProvider.getUserId();

        List<LanguageCard> learnedCards = trainingContextHolder.getLearnedLanguageCards();
        Map<LanguageCard, Integer> mistakes = trainingContextHolder.getAllMistakesDuringTraining();

        lastLearnedLanguageCardsService.deleteStatusLastLearnedCard((int) userId);
        lastLearnedLanguageCardsService.deleteCache((int) userId);

        Set<LanguageCard> cardSet = new HashSet<>(learnedCards);
        languageCardService.deleteLanguageCardsCache(userId);
        languageCardService.resetLastRepeated(userId);
        languageCardService.saveLanguageCardList(cardSet, userId);
        languageCardCacheService.deleteCreatedLanguageCards(userId);
        languageCardCacheService.deleteCachedLanguageCards(userId);

        return ResponseEntity.ok(new TrainingResultDTO(learnedCards, mistakes));
    }


    @GetMapping("/cards")
    public ResponseEntity<LanguageCardsListDTO> getCards(@RequestParam(defaultValue = "all") String type) throws AccessDeniedException {
        long userId = currentUserProvider.getUserId();

        List<LanguageCard> cards = switch (type.toLowerCase()) {
            case "most-difficult" -> wordsTrainerService.getMostDifficultLanguageCardsToLearn();
            case "recommended" -> wordsTrainerService.getRecommendedLanguageCardsToLearn();
            case "random" -> wordsTrainerService.getRandomLanguageCardsToLearn();
            default -> languageCardService.getLanguageCardsByUserId(userId);
        };
List<LanguageCardDTO> languageCardDTOList = languageCardService.convertInDTO(cards);

        return ResponseEntity.ok(new LanguageCardsListDTO(languageCardDTOList));
    }


    @PostMapping("/cards/validate")
    public ResponseEntity<LanguageCardsListValidationDTO> validateCards(@RequestBody List<LanguageCard> languageCards)
            throws AccessDeniedException {

        boolean isValid = languageCardValidator.isLanguageCardListValid(languageCards);
        if (isValid) {
        setTrainingContext(languageCards);
            return ResponseEntity.ok(new LanguageCardsListValidationDTO(true));
        } else {
            return ResponseEntity.ok(new LanguageCardsListValidationDTO(false,
                    new ErrorDTO("Your list of language cards is empty")));
        }
    }

    private void setTrainingContext(List<LanguageCard> languageCards) throws AccessDeniedException {
        int correctAnswersCountToFinish = userSettingsService.getUserSettings(
                currentUserProvider.getUserId()).getCorrectAnswersCountToFinish();

        trainingContextHolder.cleanUpContext();

        trimCards(languageCards);
        trainingContextHolder.setLanguageCardsToLearn(languageCards);
        trainingContextHolder.initializeMaps(correctAnswersCountToFinish);
    }

    private void trimCards(List<LanguageCard> languageCards) {
        languageCards.forEach(lc -> {
            lc.setWord(lc.getWord().trim());
            lc.setTranslation(lc.getTranslation().trim());
        });
    }


    @GetMapping("/flashcards/type")
    public ResponseEntity<FlashCardsTrainingVariety> getFlashCardsTrainingType() throws AccessDeniedException {
        long userId = currentUserProvider.getUserId();
        return ResponseEntity.ok(
                userSettingsService.getUserSettings(userId).getFlashCardsTrainingVariety()
        );
    }

    @GetMapping("/flashcards")
    public ResponseEntity<List<FlashCardTrainingContext>> getFlashCardTrainingList() {
        List<LanguageCard> cards = trainingContextHolder.getLanguageCardsToLearn();
        return ResponseEntity.ok(flashCardService.createFlashCardTrainingList(cards));
    }


    @GetMapping("/flashcards/matching")
    public ResponseEntity<List<FlashCard>> getFlashCardMatchingList() {
        List<LanguageCard> cards = trainingContextHolder.getLanguageCardsToLearn();
        return ResponseEntity.ok(flashCardService.createMatchingTrainingList(cards));
    }

}
