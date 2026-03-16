package com.hololitt.WordsTrainer.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TrainingStateResponseDTO{
    public TrainingStateResponseDTO(Double progress){
        this.progress = progress;
    }


    private TrainingContextDTO context;
   private final Double progress;
}

