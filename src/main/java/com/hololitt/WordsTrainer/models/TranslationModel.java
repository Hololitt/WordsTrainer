package com.hololitt.WordsTrainer.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TranslationModel {
    boolean answerExists;
    private String answer;

    public TranslationModel(boolean answerExists){
        this.answerExists = answerExists;
    }

}