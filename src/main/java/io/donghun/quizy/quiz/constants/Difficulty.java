package io.donghun.quizy.quiz.constants;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Difficulty{
    VEASY(1),
    EASY(2),
    NORMAL(3),
    HARD(4),
    HELL(5);

    private final int score;
}
