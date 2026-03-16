package com.hololitt.WordsTrainer.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "language_cards")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LanguageCard {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "word")
    @NotNull
    @NotEmpty(message = "Write the word")
    private String word;

    @Column(name = "translation")
    @NotNull
    @NotEmpty(message = "Write the translation")
    private String translation;

    @Column(name = "user_id")
    private Integer userId;

    @Column(name = "mistake_count")
    @NotNull
    private int mistakesCount;

    @Column(name = "repeat_count")
    private int repeatCount;

    @Column(name = "creation_date", updatable = false, nullable = false)
    private LocalDateTime creationDate;

    @Column(name = "last_repetition")
    private LocalDateTime lastRepetition;

    @Column(name = "is_last_learned")
    private Boolean isLastLearned;

    @ManyToMany(mappedBy = "languageCards")
    private Set<LanguageCardsBlock> languageCardsBlocks = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    private User user;

    @ManyToMany(mappedBy = "languageCards")
private Set<Lesson> lessons = new HashSet<>();


    @PrePersist
    protected void onCreation() {
        creationDate = LocalDateTime.now(ZoneId.of("Europe/Berlin"));
    }

    public LanguageCard(String word, String translation, long userId, int id){
        this.word = word;
        this.translation = translation;
        this.userId = (int) userId;
        this.id = id;
    }
    public LanguageCard(String word, String translation){
        this.word = word;
        this.translation = translation;
    }
    public LanguageCard(String word, String translation, int mistakesCount, int repeatCount){
        this.word = word;
        this.translation = translation;
        this.mistakesCount = mistakesCount;
        this.repeatCount = repeatCount;
    }

    public LanguageCard(String word, String translation, long userId) {
        this.word = word;
        this.translation = translation;
        this.userId = (int) userId;
    }
    public void incrementRepeatCount(){
        repeatCount++;
    }
    public void incrementMistakesCount(){
        mistakesCount++;
    }


    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        LanguageCard that = (LanguageCard) o;
        return Objects.equals(word, that.word) && Objects.equals(translation, that.translation);
    }

    @Override
    public int hashCode() {
        return Objects.hash(word, translation);
    }
}
