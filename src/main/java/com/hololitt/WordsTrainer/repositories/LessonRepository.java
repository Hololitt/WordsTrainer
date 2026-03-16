package com.hololitt.WordsTrainer.repositories;

import com.hololitt.WordsTrainer.models.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, Integer> {
    Lesson findByTitle(String title);
}
