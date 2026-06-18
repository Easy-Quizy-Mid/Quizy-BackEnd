package io.donghun.quizy.quiz.dto;

import jakarta.validation.constraints.NotNull;

public record QuizSubmitRequest(
        @NotNull Long quizLogId,
        @NotNull Integer choose
) {
}
