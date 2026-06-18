package io.donghun.quizy.user.dto;

import io.donghun.quizy.quiz.constants.Difficulty;
import io.donghun.quizy.user.constants.Major;

public record WrongAnswerResponse(
        Long quizLogId,
        Major className,
        Difficulty difficulty,
        String topic,
        String question,
        String option1,
        String option2,
        String option3,
        String option4,
        int correctAnswer,
        int choose,
        String explanation
) {
}
