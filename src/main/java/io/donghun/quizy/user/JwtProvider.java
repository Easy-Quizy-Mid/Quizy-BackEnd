package io.donghun.quizy.user;

import io.donghun.quizy.common.constants.ErrorCode;
import io.donghun.quizy.common.constants.TokenType;
import io.donghun.quizy.common.dto.JwtProperties;
import io.donghun.quizy.common.dto.KeyPair;
import io.donghun.quizy.common.exception.BusinessException;
import io.donghun.quizy.user.constants.Major;
import io.donghun.quizy.user.constants.Role;
import io.donghun.quizy.user.dto.AccessTokenBody;
import io.donghun.quizy.user.dto.RefreshTokenBody;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Clock;
import java.time.Instant;
import java.util.Date;

@Component
public class JwtProvider {
    private static final String EMAIL_CLAIM = "email";
    private static final String ROLE_CLAIM = "role";
    private static final String MAJOR_CLAIM = "major";
    private static final String TYPE_CLAIM = "type";

    private final JwtProperties jwtProperties;
    private final SecretKey secretKey;
    private final Clock clock;

    @Autowired
    public JwtProvider(JwtProperties jwtProperties) {
        this(jwtProperties, Clock.systemUTC());
    }

    JwtProvider(JwtProperties jwtProperties, Clock clock) {
        this.jwtProperties = jwtProperties;
        this.clock = clock;
        this.secretKey = Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(jwtProperties.getSecrets().getAppKey())
        );
    }

    public KeyPair createTokenPair(AccessTokenBody accessTokenBody) {
        return new KeyPair(
                createAccessToken(accessTokenBody),
                createRefreshToken(new RefreshTokenBody(accessTokenBody.id(), accessTokenBody.email()))
        );
    }

    public String createAccessToken(AccessTokenBody body) {
        Instant now = clock.instant();
        Instant expiresAt = now.plusMillis(jwtProperties.getValidations().getAccess());

        return Jwts.builder()
                .issuer(jwtProperties.getPayload().getIssuer())
                .subject(body.id().toString())
                .audience()
                .add(jwtProperties.getPayload().getAudience())
                .and()
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .claim(EMAIL_CLAIM, body.email())
                .claim(ROLE_CLAIM, body.role().name())
                .claim(MAJOR_CLAIM, body.major().name())
                .claim(TYPE_CLAIM, TokenType.ACCESS.name())
                .signWith(secretKey)
                .compact();
    }

    public String createRefreshToken(RefreshTokenBody body) {
        Instant now = clock.instant();
        Instant expiresAt = now.plusMillis(jwtProperties.getValidations().getRefresh());

        return Jwts.builder()
                .issuer(jwtProperties.getPayload().getIssuer())
                .subject(body.id().toString())
                .audience()
                .add(jwtProperties.getPayload().getAudience())
                .and()
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .claim(EMAIL_CLAIM, body.email())
                .claim(TYPE_CLAIM, TokenType.REFRESH.name())
                .signWith(secretKey)
                .compact();
    }

    public AccessTokenBody parseAccessToken(String token) {
        Claims claims = parseClaimsWithValidation(token);

        validateTokenType(claims, TokenType.ACCESS);

        return new AccessTokenBody(
                Long.parseLong(claims.getSubject()),
                claims.get(EMAIL_CLAIM, String.class),
                Role.valueOf(claims.get(ROLE_CLAIM, String.class)),
                Major.valueOf(claims.get(MAJOR_CLAIM, String.class))
        );
    }

    public RefreshTokenBody parseRefreshToken(String token) {
        Claims claims = parseClaimsWithValidation(token);

        validateTokenType(claims, TokenType.REFRESH);

        return new RefreshTokenBody(
                Long.parseLong(claims.getSubject()),
                claims.get(EMAIL_CLAIM, String.class)
        );
    }

    private Claims parseClaimsWithValidation(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(secretKey)
                    .requireIssuer(jwtProperties.getPayload().getIssuer())
                    .requireAudience(jwtProperties.getPayload().getAudience())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException e) {
            throw new BusinessException(ErrorCode.EXPIRED_TOKEN);
        } catch (MalformedJwtException e) {
            throw new BusinessException(ErrorCode.ABNORMAL_TOKEN);
        } catch (JwtException e) {
            throw new BusinessException(ErrorCode.ERROR_FROM_TOKEN);
        }
    }

    private void validateTokenType(Claims claims, TokenType expectedType) {
        String actualType = claims.get(TYPE_CLAIM, String.class);
        if (actualType == null || !expectedType.name().equals(actualType)) {
            throw new BusinessException(ErrorCode.ERROR_FROM_TOKEN);
        }
    }

    public long getAccessExpiresInMillis() {
        return jwtProperties.getValidations().getAccess();
    }

    public long getRefreshExpiresInMillis() {
        return jwtProperties.getValidations().getRefresh();
    }
}
