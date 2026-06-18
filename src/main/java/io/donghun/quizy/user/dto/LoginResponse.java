package io.donghun.quizy.user.dto;

public record LoginResponse(
        String accessToken,
        String refreshToken,
        long accessExpiresInSeconds) {
}
