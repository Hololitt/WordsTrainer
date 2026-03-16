package com.hololitt.WordsTrainer.services;

import com.hololitt.WordsTrainer.DTO.LessonDTO;
import com.hololitt.WordsTrainer.enums.OperationStatusRepository;
import com.hololitt.WordsTrainer.models.Lesson;
import com.hololitt.WordsTrainer.repositories.LessonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LessonService {
    private final LessonRepository lessonRepository;
public void deleteLesson(Lesson lesson){
   lessonRepository.delete(lesson);
}
    public OperationStatusRepository saveLesson(Lesson lesson){
        try{
            lessonRepository.save(lesson);
            return OperationStatusRepository.OK;
        }catch(DataAccessException e){
            return OperationStatusRepository.UNSUCCESSFULSAVING;
        }
    }

    public LessonDTO findLesson(String title){
        Lesson lesson = lessonRepository.findByTitle(title);

        if(lesson == null){
           return LessonDTO.builder()
                    .operationStatus(OperationStatusRepository.NOT_FOUND)
                    .build();
        }else{
            return LessonDTO.builder()
                    .lesson(lesson)
                    .operationStatus(OperationStatusRepository.OK)
                    .build();
        }
    }
}
