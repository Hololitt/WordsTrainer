package com.hololitt.WordsTrainer.models;

import com.hololitt.WordsTrainer.DTO.CorrectAnswerToFinishDTO;
import lombok.Data;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Component;
import org.springframework.context.annotation.Scope;
import java.util.*;

@Component
@Scope(value="session", proxyMode = ScopedProxyMode.TARGET_CLASS)
@Data
public class TrainingContextHolder {
    private List<LanguageCard> languageCardsToLearn = new ArrayList<>();
    private final List<LanguageCard> learnedLanguageCards = new ArrayList<>();
    private final Map<LanguageCard, CorrectAnswerToFinishDTO> correctAnswers = new HashMap<>();
    private final Map<LanguageCard, Integer> mistakesCountDuringTraining = new HashMap<>();

private String randomValue;
private LanguageCard randomLanguageCard;
private int mistakesCount;
private int noAnswerCount;
private final Random random = new Random();
private int languageCardsCountAtStart;

public void initializeMaps(int correctAnswersCountToFinish){
    initializeCorrectAnswersList(correctAnswersCountToFinish);
    initializeMistakesCountDuringTrainingList();
    languageCardsCountAtStart = languageCardsToLearn.size();
}
    private void initializeMistakesCountDuringTrainingList(){
        if(mistakesCountDuringTraining.isEmpty()){
            for (LanguageCard languageCard : languageCardsToLearn) {
                mistakesCountDuringTraining.put(languageCard, 0);
            }
        }
    }

    private void initializeCorrectAnswersList(int correctAnswersCountToFinish){
        if(correctAnswers.isEmpty()){
         for(LanguageCard languageCard : languageCardsToLearn){
             correctAnswers.put(languageCard, new CorrectAnswerToFinishDTO(
                     0,
                     correctAnswersCountToFinish));
         }
        }
    }

public void incrementMistakesCount(){
    mistakesCount++;
}
public void incrementNoAnswerCount(){noAnswerCount++;}

    public void incrementMistakesCountDuringTraining(LanguageCard languageCard){
     mistakesCountDuringTraining.merge(languageCard, 1, Integer::sum);
    }

public void generateRandomValueAndLanguageCard(){
    boolean chooseWord = random.nextBoolean();
    randomLanguageCard = selectRandomLanguageCard();
    randomValue = chooseWord ? randomLanguageCard.getWord() : randomLanguageCard.getTranslation();
}
public void generateRandomLanguageCardAndTranslation(){
    randomLanguageCard = selectRandomLanguageCard();
    randomValue = randomLanguageCard.getTranslation();
}
public void generateRandomLanguageCardAndWord(){
    randomLanguageCard = selectRandomLanguageCard();
    randomValue = randomLanguageCard.getWord();
}
public LanguageCard selectRandomLanguageCard(){
    if(languageCardsToLearn.size() == 1){
        return languageCardsToLearn.getFirst();
    }else{
        return languageCardsToLearn.get(random.nextInt(0, languageCardsToLearn.size()));
    }
}
    public String generateRandomWrongFlashAnswer(String answerType) {
        return switch (answerType) {
            case "word" -> selectRandomLanguageCard().getTranslation();
            case "translation" -> selectRandomLanguageCard().getWord();
            default -> throw new IllegalArgumentException("Invalid wrongAnswerType: " + answerType);
        };
    }
    public String defineCorrectAnswer(String value, LanguageCard languageCard){
        String correctAnswer;
        String valueType = value.equals(languageCard.getWord()) ? "word" : "translation";

        if (valueType.equals("word")) {
            correctAnswer = languageCard.getTranslation();
        } else {
            correctAnswer = languageCard.getWord();
        }
        return correctAnswer;
    }


    public int getCorrectAnswers(LanguageCard languageCard){
        return correctAnswers.get(languageCard).getCorrectAnswersCount();
    }

    public int getCorrectAnswersToFinish(LanguageCard languageCard){
    return correctAnswers.get(languageCard).getCorrectAnswersCountToFinish();
    }

public void incrementCorrectAnswersCount(LanguageCard languageCard){
    correctAnswers.get(languageCard).incrementCorrectAnswersCount();
}

public void incrementCorrectAnswersCountToFinish(LanguageCard languageCard){
    correctAnswers.get(languageCard).incrementCorrectAnswersCountToFinish();
}

    public void cleanUpContext(){
    clearList(learnedLanguageCards);
    correctAnswers.clear();
    clearMap(mistakesCountDuringTraining);
    randomLanguageCard = null;
    randomValue = null;
    }
    private void clearList(List<?> list) {
        if (list != null && !list.isEmpty()) {
            list.clear();
        }
    }
    private void clearMap(Map<?, ?> map){
    if(map !=null && !map.  isEmpty()){
        map.clear();
    }
    }
public void removeFromLanguageCardsToLearn(LanguageCard languageCard){
        languageCardsToLearn.remove(languageCard);
}

    public void addLearnedLanguageCard(LanguageCard languageCard){
        learnedLanguageCards.add(languageCard);
    }
    public Map<LanguageCard, Integer> getAllMistakesDuringTraining(){
        return mistakesCountDuringTraining;
    }
}
