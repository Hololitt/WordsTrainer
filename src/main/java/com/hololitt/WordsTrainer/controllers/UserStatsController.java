package com.hololitt.WordsTrainer.controllers;

import com.hololitt.WordsTrainer.DTO.UserStatsDTO;
import com.hololitt.WordsTrainer.DTO.UsersStatsDTO;
import com.hololitt.WordsTrainer.models.UserStats;
import com.hololitt.WordsTrainer.services.UserStatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.file.AccessDeniedException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserStatsController {
    private final UserStatsService userStatsService;
    @GetMapping("/all-stats")
    public ResponseEntity<UsersStatsDTO> getUsersStats(){
        UsersStatsDTO userStatsDTO = userStatsService.getUsersStats();

        return ResponseEntity.ok(userStatsDTO);
    }
    @GetMapping("/stats")
    public ResponseEntity<UserStats> getUserStats() throws AccessDeniedException {
        UserStatsDTO userStatsDTO = userStatsService.getUserStats();

        return ResponseEntity.ok(userStatsDTO.userStats());
    }
/*
    @GetMapping("/userStats")
    public ResponseEntity<UserStats> calculateStats(){
        User currentUser = userService.getCurrentUser();

        UserStats userStats = calculateUserStats((int) currentUser.getId());

        return ResponseEntity.ok(userStats);
    }

    private UserStats calculateUserStats(int userId){
        Integer totalMistakesCount = userStatsService.calculateTotalMistakesCount(userId);
        Integer languageCardsCount = userStatsService.calculateLanguageCardsCount(userId);

        return UserStats.builder()
                .totalMistakesCount(totalMistakesCount)
                .countLanguageCards(languageCardsCount)
                .build();
    }

 */
}
