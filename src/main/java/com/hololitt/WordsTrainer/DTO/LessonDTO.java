package com.hololitt.WordsTrainer.DTO;

import com.hololitt.WordsTrainer.enums.OperationStatusRepository;
import com.hololitt.WordsTrainer.models.Lesson;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class LessonDTO {
    private OperationStatusRepository operationStatus;
    private Lesson lesson;
}
