package io.donghun.quizy.quiz.dto;

public record QuizSubmitResponse(
        boolean isCorrect,
        int correctAnswer,
        int choose,
        int earnedScore,
        String explanation
) {
}
