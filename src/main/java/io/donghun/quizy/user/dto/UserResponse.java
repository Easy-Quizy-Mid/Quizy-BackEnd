package io.donghun.quizy.user.dto;

import io.donghun.quizy.user.constants.Major;
import io.donghun.quizy.user.domain.User;

public record UserResponse(
        Long userId,
        String email,
        String name,
        Major major,
        Long totalScore
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getName(),
                user.getMajor(),
                user.getTotalScore()
        );
    }
}
