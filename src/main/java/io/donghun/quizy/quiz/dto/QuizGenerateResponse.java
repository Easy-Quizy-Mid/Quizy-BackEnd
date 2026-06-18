package io.donghun.quizy.quiz.dto;

import io.donghun.quizy.quiz.constants.Difficulty;
import io.donghun.quizy.user.constants.Major;

import java.util.List;

public record QuizGenerateResponse(
        Major className,
        Difficulty difficulty,
        String topic,
        String npcName,
        List<QuizQueryDto> questions
) {
    public record QuizQueryDto(
            Long quizLogId,
            String npcDialogue,
            String question,
            String option1,
            String option2,
            String option3,
            String option4,
            int correctAnswer
    ) {}
}
