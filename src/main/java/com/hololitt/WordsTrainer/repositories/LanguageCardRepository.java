package com.hololitt.WordsTrainer.repositories;

import com.hololitt.WordsTrainer.models.LanguageCard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface LanguageCardRepository extends JpaRepository<LanguageCard, Long> {
    List<LanguageCard> findAll();
    boolean existsByWordAndTranslation(String word, String translation);
    @Query("SELECT DISTINCT lc FROM LanguageCard lc WHERE lc.userId = :userId")
    List<LanguageCard> findByUserId(@Param("userId") Long userId);

    @Query("SELECT lc FROM LanguageCard lc WHERE lc.isLastLearned = true AND lc.userId = :userId")
    List<LanguageCard> findLastLearnedCards(@Param("userId") long userId);

    @Query("SELECT SUM(lc.mistakesCount) FROM LanguageCard lc WHERE lc.userId = :userId")
    Integer calculateTotalMistakesCount(@Param("userId") long userId);

    @Query("SELECT COUNT(lc) FROM LanguageCard lc WHERE lc.userId = :userId")
        Integer calculateLanguageCards(@Param("userId") long userId);

    LanguageCard findByWordAndUserId(String word, long userId);
    LanguageCard findByTranslationAndUserId(String translation, long userId);
    long countByUserId(long userId);
    void deleteByIdAndUserId(long id, long userId);
    LanguageCard findByIdAndUserId(long id, long userId);

    boolean existsByUserIdAndWordAndTranslation(long userId, String word, String translation);

    @Modifying
    @Query("""
       UPDATE LanguageCard lc
       SET lc.isLastLearned = false
       WHERE lc.userId = :userId
       """)
    void resetLastRepeated(@Param("userId") long userId);
}
