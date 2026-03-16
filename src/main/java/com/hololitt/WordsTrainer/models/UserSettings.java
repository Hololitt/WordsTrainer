package com.hololitt.WordsTrainer.models;

import com.hololitt.WordsTrainer.enums.FlashCardsTrainingVariety;
import com.hololitt.WordsTrainer.enums.TrainingType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "user_settings")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserSettings {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "userId")
    private long userId;
    @OneToOne(mappedBy = "userSettings")
    private User user;

    @Column(name = "correct_answers_count_to_finish")
    private int correctAnswersCountToFinish;
    @Column(name = "translation_request_variety")
    private TrainingType translationRequestVariety;
    @Column(name = "count_language_cards_to_repeat")
    private int countLanguageCardsToRepeat;
    @Column(name = "flash_cards_training_variety")
    private FlashCardsTrainingVariety flashCardsTrainingVariety;
    @Column(name = "language_cards_writing_enabled")
    private Boolean languageCardsWritingEnabled;
    @Column(name = "correct_answers_decrement")
    private Boolean correctAnswersDecrementIfMistakeEnabled;
}
