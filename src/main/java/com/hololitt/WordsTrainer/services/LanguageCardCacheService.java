package com.hololitt.WordsTrainer.services;

import com.hololitt.WordsTrainer.enums.OperationStatus;
import com.hololitt.WordsTrainer.models.CurrentUserProvider;
import com.hololitt.WordsTrainer.models.LanguageCard;
import com.hololitt.WordsTrainer.models.LanguageCardCreationForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.file.AccessDeniedException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LanguageCardCacheService {
    private final LanguageCardService languageCardService;
    private final CurrentUserProvider currentUserProvider;
    private final Map<Long, List<LanguageCard>> createdLanguageCardsByUsers = new ConcurrentHashMap<>();
    private final Map<Long, List<LanguageCard>> cachedLanguageCardsByUser = new ConcurrentHashMap<>();

    @Autowired
    public LanguageCardCacheService(LanguageCardService languageCardService, CurrentUserProvider currentUserProvider){
        this.languageCardService = languageCardService;
        this.currentUserProvider = currentUserProvider;
    }
    public OperationStatus deleteCreatedLanguageCard(LanguageCardCreationForm form, long userId){
        List<LanguageCard> languageCards = createdLanguageCardsByUsers.get(userId);

        for(LanguageCard lc : languageCards){
            String word = lc.getWord();
            String translation = lc.getTranslation();

            if(word.equals(form.getWord()) && translation.equals(form.getTranslation())){
                languageCards.remove(lc);
                createdLanguageCardsByUsers.put(userId, languageCards);
                return OperationStatus.SUCCESS;
            }
        }
        return OperationStatus.NOT_FOUND;
    }
    public void deleteCreatedLanguageCards(long userId){
        if(createdLanguageCardsByUsers.get(userId) != null){
            createdLanguageCardsByUsers.clear();
        }
    }
    public void addCreatedLanguageCard(LanguageCardCreationForm languageCardCreationForm, long userId) {
        String word = languageCardCreationForm.getWord();
        String translation = languageCardCreationForm.getTranslation();

        LanguageCard newCard = new LanguageCard(word, translation, userId);

        List<LanguageCard> userCards = createdLanguageCardsByUsers.computeIfAbsent(userId, k -> new ArrayList<>());

        userCards.add(newCard);
    }

    public List<LanguageCard> getCreatedLanguageCards(long userId){
        return createdLanguageCardsByUsers.get(userId);
    }

    public List<LanguageCard> getLanguageCardsByUser() throws AccessDeniedException {
        long userId = currentUserProvider.getUserId();
        if (cachedLanguageCardsByUser.containsKey(userId)) {
            return cachedLanguageCardsByUser.get(userId);
        } else {
            List<LanguageCard> languageCards = languageCardService.getLanguageCardsByUserId(userId);
            cachedLanguageCardsByUser.put(userId, languageCards);
            return languageCards;
        }
    }


    public void updateCreatedLanguageCard(LanguageCardCreationForm oldCard, LanguageCardCreationForm newCard, long userId){
        List<LanguageCard> languageCards = createdLanguageCardsByUsers.get(userId);

        String oldWord = oldCard.getWord();
        String oldTranslation = oldCard.getTranslation();

        for (LanguageCard card : languageCards) {
            if (card.getWord().equals(oldWord) && card.getTranslation().equals(oldTranslation)) {
                card.setWord(newCard.getWord());
                card.setTranslation(newCard.getTranslation());
                break;
            }
        }
    }

    public void deleteCachedLanguageCards(long userId){
        cachedLanguageCardsByUser.remove(userId);
    }
}
