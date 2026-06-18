package io.donghun.quizy.user.dto;

import io.donghun.quizy.user.constants.Major;

public record RankingResponse(
        int rank,
        String name,
        Major major,
        Long totalScore
) {
}
