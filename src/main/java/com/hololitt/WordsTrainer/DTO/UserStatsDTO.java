package com.hololitt.WordsTrainer.DTO;

import com.hololitt.WordsTrainer.enums.OperationStatusRepository;
import com.hololitt.WordsTrainer.models.UserStats;
import lombok.Data;


public record UserStatsDTO(UserStats userStats, OperationStatusRepository operationStatus) {
}
