package io.donghun.quizy.common.dto;

public record KeyPair(
        String accessToken,
        String refreshToken
) {
}
