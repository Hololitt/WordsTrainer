package com.hololitt.WordsTrainer.services;

import com.hololitt.WordsTrainer.DTO.CheckAnswerDTO;
import com.hololitt.WordsTrainer.DTO.CorrectAnswerToFinishDTO;
import com.hololitt.WordsTrainer.enums.TrainingType;
import com.hololitt.WordsTrainer.models.*;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.nio.file.AccessDeniedException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class WordsTrainerService {
    private final LanguageCardCacheService languageCardCacheService;
    private final TrainingContextHolder trainingContextHolder;
    private final CurrentUserProvider currentUserProvider;
    private final UserSettingsService userSettingsService;


    private UserSettings getUserSettings() throws AccessDeniedException {
        return userSettingsService.getUserSettings(currentUserProvider.getUserId());
    }

    public void setTrainingType() throws AccessDeniedException {
        TrainingType trainingType = getUserSettings().getTranslationRequestVariety();
        switch (trainingType) {
            case MIX -> trainingContextHolder.generateRandomValueAndLanguageCard();
            case WORD_TO_TRANSLATION -> trainingContextHolder.generateRandomLanguageCardAndTranslation();
            case TRANSLATION_TO_WORD -> trainingContextHolder.generateRandomLanguageCardAndWord();
            default -> throw new IllegalArgumentException("Unknown training type: " + trainingType);
        }
    }
    public CheckAnswerDTO checkAnswer(TranslationModel translationModel) throws AccessDeniedException {
        boolean answerExists = translationModel.isAnswerExists();

        LanguageCard randomLanguageCard = trainingContextHolder.getRandomLanguageCard();
        String randomValue = trainingContextHolder.getRandomValue();
        String correctAnswer = trainingContextHolder.defineCorrectAnswer(randomValue, randomLanguageCard);


        if(!answerExists){
return handleAnswersNotExists(randomLanguageCard, correctAnswer);
        }

        String answer = translationModel.getAnswer();


        if (!isAnswerCorrect(answer, correctAnswer)) {
            return handleIncorrectAnswer(randomLanguageCard, correctAnswer);
        }

        return handleCorrectAnswer(randomLanguageCard, correctAnswer);
    }

    private boolean isAnswerCorrect(String answer, String correctAnswer) {
    return answer.trim().equalsIgnoreCase(correctAnswer.trim());
    }

    private CheckAnswerDTO handleIncorrectAnswer(LanguageCard randomLanguageCard, String correctAnswer) throws AccessDeniedException {
        randomLanguageCard.incrementMistakesCount();

        if(getUserSettings().getCorrectAnswersDecrementIfMistakeEnabled()){
            trainingContextHolder.incrementCorrectAnswersCountToFinish(randomLanguageCard);
        }

        trainingContextHolder.incrementMistakesCountDuringTraining(randomLanguageCard);
        trainingContextHolder.incrementMistakesCount();

        if((trainingContextHolder.getMistakesCount() % 3) == 0){
            return new CheckAnswerDTO(true, false, true, correctAnswer);
        }

        return new CheckAnswerDTO(true, false, false, correctAnswer);
    }

    private CheckAnswerDTO handleCorrectAnswer(LanguageCard randomLanguageCard, String correctAnswer) throws AccessDeniedException {
        trainingContextHolder.incrementCorrectAnswersCount(randomLanguageCard);
        int correctAnswersCount = trainingContextHolder.getCorrectAnswers(randomLanguageCard);
        int correctAnswersCountToFinish = trainingContextHolder.getCorrectAnswersToFinish(randomLanguageCard);

        if (correctAnswersCount == correctAnswersCountToFinish) {
            randomLanguageCard.incrementRepeatCount();
            randomLanguageCard.setLastRepetition(LocalDateTime.now(ZoneId.of("Europe/Berlin")));
            randomLanguageCard.setIsLastLearned(true);
            randomLanguageCard.setUserId(Math.toIntExact(currentUserProvider.getUserId()));
            trainingContextHolder.addLearnedLanguageCard(randomLanguageCard);
            trainingContextHolder.removeFromLanguageCardsToLearn(randomLanguageCard);
        }

        return new CheckAnswerDTO(true, true, false, correctAnswer);
    }

    public CheckAnswerDTO handleAnswersNotExists(LanguageCard randomLanguageCard, String correctAnswer){
        trainingContextHolder.incrementNoAnswerCount();
        trainingContextHolder.incrementCorrectAnswersCountToFinish(randomLanguageCard);

        return new CheckAnswerDTO(false, false, false, correctAnswer);
    }

    public List<LanguageCard> getMostDifficultLanguageCardsToLearn() throws AccessDeniedException {
        List<LanguageCard> languageCards = languageCardCacheService.getLanguageCardsByUser();
        int countLanguageCardsToRepeat = getUserSettings().getCountLanguageCardsToRepeat();
        languageCards.sort(Comparator.comparingInt(LanguageCard::getMistakesCount).reversed());
        return languageCards.stream().limit(countLanguageCardsToRepeat).collect(Collectors.toList());
    }

    public List<LanguageCard> getRecommendedLanguageCardsToLearn() throws AccessDeniedException {
        List<LanguageCard> languageCards = languageCardCacheService.getLanguageCardsByUser();
        int countLanguageCardsToRepeat = getUserSettings().getCountLanguageCardsToRepeat();
        return languageCards.stream()
                .sorted(Comparator.comparingInt(LanguageCard::getRepeatCount)).limit(countLanguageCardsToRepeat)
                .collect(Collectors.toList());
    }

public List<LanguageCard> getRandomLanguageCardsToLearn() throws AccessDeniedException {
        List<LanguageCard> languageCards = languageCardCacheService.getLanguageCardsByUser();
        Collections.shuffle(languageCards, new Random());
    int countLanguageCardsToRepeat = getUserSettings().getCountLanguageCardsToRepeat();
    return languageCards.stream().limit(countLanguageCardsToRepeat).collect(Collectors.toList());
}

    public int calculateCorrectAnswersCount(LanguageCard randomLanguageCard) {
        return trainingContextHolder.getCorrectAnswers().isEmpty() ? 0 :
                trainingContextHolder.getCorrectAnswers(randomLanguageCard);
    }

    public int calculateProgressPercent() {
        int correctAnswersAmountToFinish = 0;
        int currentCorrectAnswersAmount = 0;

        for(Map.Entry<LanguageCard, CorrectAnswerToFinishDTO> map : trainingContextHolder.getCorrectAnswers().entrySet()){
          CorrectAnswerToFinishDTO dto = map.getValue();

            currentCorrectAnswersAmount += dto.getCorrectAnswersCount();
            correctAnswersAmountToFinish += dto.getCorrectAnswersCountToFinish();
        }
float percent = (float) currentCorrectAnswersAmount / correctAnswersAmountToFinish;

        return Math.round(percent * 100);
    }
}
