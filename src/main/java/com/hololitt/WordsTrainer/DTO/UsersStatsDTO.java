package com.hololitt.WordsTrainer.DTO;

import com.hololitt.WordsTrainer.models.UserStats;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Set;

@Data
public class UsersStatsDTO {
    public UsersStatsDTO(Set<UserStats> usersStats){
        this.usersStats = usersStats;
        this.localDateTime = LocalDateTime.now();
    }
  private final Set<UserStats> usersStats;

private LocalDateTime localDateTime;
}
