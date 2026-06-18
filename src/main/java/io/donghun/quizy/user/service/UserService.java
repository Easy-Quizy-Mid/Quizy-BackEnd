package io.donghun.quizy.user.service;

import io.donghun.quizy.common.constants.ErrorCode;
import io.donghun.quizy.common.dto.KeyPair;
import io.donghun.quizy.common.exception.BusinessException;
import io.donghun.quizy.user.JwtProvider;
import io.donghun.quizy.user.constants.Major;
import io.donghun.quizy.user.constants.Role;
import io.donghun.quizy.user.domain.RefreshToken;
import io.donghun.quizy.user.domain.User;
import io.donghun.quizy.user.dto.*;
import io.donghun.quizy.user.repository.RefreshTokenRepository;
import io.donghun.quizy.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtProvider jwtProvider;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void signUp(SignupRequest request) {
        userRepository.findByEmail(request.email())
                .ifPresent(user -> {
                    throw new BusinessException(ErrorCode.USER_EMAIL_DUPLICATED);
                });

        userRepository.findByName(request.name())
                .ifPresent(user -> {
                    throw new BusinessException(ErrorCode.USER_NAME_DUPLICATED);
                });

        User user = User.builder()
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .name(request.name())
                .major(Major.valueOf(request.major()))
                .role(Role.USER)
                .build();

        userRepository.save(user);
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new BusinessException(ErrorCode.LOGIN_FAILED));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BusinessException(ErrorCode.LOGIN_FAILED);
        }

        AccessTokenBody accessTokenBody = new AccessTokenBody(
                user.getId(),
                user.getEmail(),
                user.getRole(),
                user.getMajor()
        );

        KeyPair keyPair = jwtProvider.createTokenPair(accessTokenBody);

        LocalDateTime expiredAt = LocalDateTime.now().plusNanos(jwtProvider.getRefreshExpiresInMillis() * 1_000_000);

        RefreshToken refreshTokenEntity = RefreshToken.builder()
                .refreshToken(keyPair.refreshToken())
                .expiredAt(expiredAt)
                .user(user)
                .build();

        refreshTokenRepository.save(refreshTokenEntity);

        return new LoginResponse(
                keyPair.accessToken(),
                keyPair.refreshToken(),
                jwtProvider.getAccessExpiresInMillis() / 1000
        );
    }

    public UserResponse getMyInfo(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        return UserResponse.from(user);
    }

}
