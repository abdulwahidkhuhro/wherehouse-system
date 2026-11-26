package com.inverntory.authservice.dto;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

/**
 * Result of issuing tokens (login or refresh).
 * The refresh token here is the RAW value. It is shown to the client once
 * and only its hash is stored in the database.
 */
public final class IssuedToken {

    public static final String TOKEN_TYPE = "Bearer";

    private final String accessToken;
    private final Instant accessTokenExpiresAt;
    private final String refreshToken;
    private final Instant refreshTokenExpiresAt;

    public IssuedToken(String accessToken,
                       Instant accessTokenExpiresAt,
                       String refreshToken,
                       Instant refreshTokenExpiresAt) {
        this.accessToken = Objects.requireNonNull(accessToken, "accessToken");
        this.accessTokenExpiresAt = Objects.requireNonNull(accessTokenExpiresAt, "accessTokenExpiresAt");
        this.refreshToken = Objects.requireNonNull(refreshToken, "refreshToken");
        this.refreshTokenExpiresAt = Objects.requireNonNull(refreshTokenExpiresAt, "refreshTokenExpiresAt");
    }

    public String getAccessToken() {
        return accessToken;
    }

    public Instant getAccessTokenExpiresAt() {
        return accessTokenExpiresAt;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public Instant getRefreshTokenExpiresAt() {
        return refreshTokenExpiresAt;
    }

    /** Seconds until the access token expires, for the "expires_in" field of the response. */
    public long getAccessTokenExpiresInSeconds() {
        return Math.max(0, Duration.between(Instant.now(), accessTokenExpiresAt).getSeconds());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof IssuedToken that)) return false;
        return accessToken.equals(that.accessToken)
                && accessTokenExpiresAt.equals(that.accessTokenExpiresAt)
                && refreshToken.equals(that.refreshToken)
                && refreshTokenExpiresAt.equals(that.refreshTokenExpiresAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(accessToken, accessTokenExpiresAt, refreshToken, refreshTokenExpiresAt);
    }

    /** Keeps the secrets out of logs if this object is ever printed. */
    @Override
    public String toString() {
        return "IssuedToken[accessTokenExpiresAt=" + accessTokenExpiresAt
                + ", refreshTokenExpiresAt=" + refreshTokenExpiresAt + ", tokens=<hidden>]";
    }
}