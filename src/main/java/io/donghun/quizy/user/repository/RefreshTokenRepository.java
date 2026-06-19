package io.donghun.quizy.user.repository;

import io.donghun.quizy.user.domain.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByRefreshToken(String RefreshToken);
    Optional<RefreshToken> findByRefreshTokenAndDeletedAtIsNull(String refreshToken);
    List<RefreshToken> findAllByUserIdAndDeletedAtIsNull(Long userId);
}
