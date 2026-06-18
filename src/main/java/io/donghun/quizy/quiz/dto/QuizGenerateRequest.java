package io.donghun.quizy.quiz.dto;

import io.donghun.quizy.quiz.constants.Difficulty;
import io.donghun.quizy.user.constants.Major;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record QuizGenerateRequest(
        @NotNull Major className,
        @NotNull Difficulty difficulty,
        Boolean isPreviousCorrect
) {
}
