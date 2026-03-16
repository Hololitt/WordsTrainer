package com.hololitt.WordsTrainer.DTO;

import lombok.Data;

@Data
public class ErrorDTO {
    private final String error;
    public ErrorDTO(String error){
this.error = error;
    }

}
