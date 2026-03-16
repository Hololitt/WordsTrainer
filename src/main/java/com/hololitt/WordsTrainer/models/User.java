package com.hololitt.WordsTrainer.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class User {
    public User(String name, String password, String email){
        this.name = name;
        this.email = email;
        this.password = password;
    }
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;
    @Column(name = "username")
    @NotNull
    private String name;

    @Column(name = "password")
    @NotNull
    private String password;

    @Email
    @Column(name = "email")
    @NotNull
    private String email;

    @Column(name = "registration_date", updatable = false)
    private LocalDateTime registrationDate;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<LanguageCard> languageCards = new HashSet<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    @Builder.Default
    private Set<LanguageCardsBlock> languageCardsBlocks = new HashSet<>();

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "user_settings", referencedColumnName = "id")
private UserSettings userSettings;


    @PrePersist
    protected void onCreate(){
        registrationDate = LocalDateTime.now();
    }
}
