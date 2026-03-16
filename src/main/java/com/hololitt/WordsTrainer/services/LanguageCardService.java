package com.hololitt.WordsTrainer.services;

import com.hololitt.WordsTrainer.DTO.LanguageCardDTO;
import com.hololitt.WordsTrainer.enums.OperationStatus;
import com.hololitt.WordsTrainer.models.*;
import com.hololitt.WordsTrainer.repositories.LanguageCardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.AccessDeniedException;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LanguageCardService {
    private final LanguageCardRepository languageCardRepository;
  private final CurrentUserProvider currentUserProvider;


 public List<LanguageCardDTO> getLanguageCardsDTO() throws AccessDeniedException {
     List<LanguageCard> languageCards = getLanguageCardsByUserId(currentUserProvider.getUserId());
     List<LanguageCardDTO> languageCardDTOList = new ArrayList<>();

     for(LanguageCard l : languageCards){
         LanguageCardDTO languageCardDTO = new LanguageCardDTO(
                 l.getId(),
                 l.getWord(),
                 l.getTranslation(),
                 l.getMistakesCount(),
                 l.getRepeatCount(),
                 l.getCreationDate(),
                 l.getLastRepetition(),
                 l.getIsLastLearned()
         );

         languageCardDTOList.add(languageCardDTO);
     }

     return languageCardDTOList;
 }

    @Cacheable(value = "language_cards", key = "#userId")
    public List<LanguageCard> getLanguageCardsByUserId(long userId){
        return languageCardRepository.findByUserId(userId);
    }


    @CacheEvict(value = "language_cards", key = "#userId")
    @Transactional
    public void saveLanguageCardList(Set<LanguageCard> languageCardList, long userId){
        languageCardRepository.saveAll(languageCardList);
    }

    @CacheEvict(value = "language_cards", key = "#userId")
    public void deleteLanguageCardsCache(long userId){}

    @Transactional
  public void deleteLanguageCardById(int id, long userId){
        languageCardRepository.deleteByIdAndUserId(id, userId);
  }

    @Transactional
    @CacheEvict(value = "language_cards", key = "#userId")
    public void resetLastRepeated(long userId){
        languageCardRepository.resetLastRepeated(userId);
    }

public OperationStatus updateLanguageCard(LanguageCardEditForm form, long userId, long cardId){
    LanguageCard card = findLanguageCardByIdAndUserId(cardId, userId);

    if(card == null){
        return OperationStatus.INVALID_INPUT;
    }

    card.setWord(form.getWord().trim());
    card.setTranslation(form.getTranslation().trim());

   updateLanguageCard(card, userId);

   return OperationStatus.SUCCESS;
}
@CachePut(value = "language_cards", key = "#userId")
public LanguageCard updateLanguageCard(LanguageCard newLanguageCard, long userId){
       return languageCardRepository.save(newLanguageCard);
}

public LanguageCard findLanguageCardByIdAndUserId(long cardId, long userId){
        return languageCardRepository.findByIdAndUserId(cardId, userId);
}

public boolean isLanguageCardExists(String word, String translation){
        return languageCardRepository.existsByWordAndTranslation(word, translation);
}


    public Map<LocalDate, Long> getLearnedWordsStats(long userId) {
        return languageCardRepository.findByUserId(userId).stream()
                .collect(Collectors.groupingBy(
                        card -> card.getCreationDate().toLocalDate(),
                        Collectors.counting()
                ));
    }

    public List<LanguageCard> findAll(){
     return languageCardRepository.findAll();
    }

    public boolean doesCardExists(LanguageCardCreationForm languageCardCreationForm, long userId){
     String word = languageCardCreationForm.getWord();
     String translation = languageCardCreationForm.getTranslation();

     return languageCardRepository.existsByUserIdAndWordAndTranslation(userId, word, translation);
    }


    public List<LanguageCardCreationForm> convertInCreationForm(List<LanguageCard> languageCards){
     return languageCards.stream()
             .map(this::toCreationForm)
             .toList();
    }


    public LanguageCardCreationForm toCreationForm(LanguageCard card){
     return new LanguageCardCreationForm(card.getWord(), card.getTranslation());
    }


    public List<LanguageCardDTO> convertInDTO(List<LanguageCard> languageCards){

        return languageCards.stream()
                .map(this::toDTO)
                .toList();


    }

    private LanguageCardDTO toDTO(LanguageCard card) {
        return new LanguageCardDTO(
card.getId(),
                card.getWord(),
                card.getTranslation(),
                card.getMistakesCount(),
                card.getRepeatCount(),
                card.getCreationDate(),
                card.getLastRepetition(),
                card.getIsLastLearned()
        );
    }

    public List<LanguageCardCreationForm> generateFlashCardList(List<LanguageCardCreationForm> languageCardDTOList,
                                                                      LanguageCardCreationForm form){
     String word = form.getWord();
     String translation = form.getTranslation();

    List<LanguageCardCreationForm> sortedList = new ArrayList<>(languageCardDTOList.stream()
            .filter(card -> !card.getWord().equals(word)
                    && !card.getTranslation().equals(translation))

            .collect(Collectors.collectingAndThen(Collectors.toList(), list -> {
                Collections.shuffle(list, new Random());
                return list.stream();
            }))

            .limit(4)
            .toList());

    sortedList.add(form);

    return sortedList;
    }
}
