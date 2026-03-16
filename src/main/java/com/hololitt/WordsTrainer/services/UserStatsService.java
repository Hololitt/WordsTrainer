package com.hololitt.WordsTrainer.services;

import com.hololitt.WordsTrainer.DTO.UserStatsDTO;
import com.hololitt.WordsTrainer.DTO.UsersStatsDTO;
import com.hololitt.WordsTrainer.enums.OperationStatusRepository;
import com.hololitt.WordsTrainer.models.CurrentUserProvider;
import com.hololitt.WordsTrainer.models.LanguageCard;
import com.hololitt.WordsTrainer.models.User;
import com.hololitt.WordsTrainer.models.UserStats;
import com.hololitt.WordsTrainer.repositories.LanguageCardRepository;
import com.hololitt.WordsTrainer.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.nio.file.AccessDeniedException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


@Service
@RequiredArgsConstructor
public class UserStatsService {
    private final CurrentUserProvider currentUserProvider;
    private final UserRepository userRepository;
    private final LanguageCardRepository languageCardRepository;

    public Integer calculateLanguageCardsCount(int userId) {
        return languageCardRepository.calculateLanguageCards(userId);
    }

    public Integer calculateTotalMistakesCount(int userId) {
        return languageCardRepository.calculateTotalMistakesCount(userId);
    }

    public UsersStatsDTO getUsersStats() {
        List<User> userList = userRepository.findAll();
        Set<UserStats> userStats = new HashSet<>();

        for (User user : userList) {
            Set<LanguageCard> languageCards = user.getLanguageCards();
            int learnedLanguageCardsAmount = languageCards.size();
            int totalMistakesCount = 0;
            int languageCardsRepetitionCount = 0;
            String username = user.getName();

            for (LanguageCard lc : languageCards) {
                totalMistakesCount += lc.getMistakesCount();
                languageCardsRepetitionCount += lc.getRepeatCount();
            }
            UserStats us = UserStats.builder()
                    .username(username)
                    .totalMistakesCount(totalMistakesCount)
                    .languageCardsRepetitionCount(languageCardsRepetitionCount)
                    .countLanguageCards(learnedLanguageCardsAmount)
                    .build();
            userStats.add(us);
        }

        return new UsersStatsDTO(userStats);
    }

    public UserStatsDTO getUserStats() throws AccessDeniedException {
        List<LanguageCard> languageCards = languageCardRepository.findByUserId(currentUserProvider.getUserId());

        int learnedLanguageCardsAmount = languageCards.size();
        int totalMistakesCount = 0;
        int languageCardsRepetitionCount = 0;

        for (LanguageCard lc : languageCards) {
            totalMistakesCount += lc.getMistakesCount();
            languageCardsRepetitionCount += lc.getRepeatCount();
        }

        UserStats userStats = UserStats.builder()
                .totalMistakesCount(totalMistakesCount)
                .languageCardsRepetitionCount(languageCardsRepetitionCount)
                .countLanguageCards(learnedLanguageCardsAmount)
                .build();

        return new UserStatsDTO(userStats, OperationStatusRepository.OK);
    }
}