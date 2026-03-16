package com.hololitt.WordsTrainer.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LanguageCardEditForm {

    private int id;
    private String word;
    private String translation;

}
