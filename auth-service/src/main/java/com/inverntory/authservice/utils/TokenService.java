package com.inverntory.authservice.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inverntory.authservice.dto.IpAddressAndUserAgent;
import com.inverntory.authservice.dto.IssuedToken;
import com.inverntory.authservice.entities.RefreshToken;
import com.inverntory.authservice.repositories.RefreshTokenRepository;
import com.inverntory.authservice.repositories.UserRepository;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import com.inverntory.authservice.entities.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class TokenService {

    private static final Logger logger = LoggerFactory.getLogger(TokenService.class);
    private final SecretKey key;
    private final String issuer;
    private final long accessTokenExpirationMilliseconds;
    private final JwtParser parser;
    private static final SecureRandom secureRandom = new SecureRandom();
    private ObjectMapper objectMapper = new ObjectMapper();

    private final RefreshTokenRepository refreshTokenRepository;

    private final UserRepository userRepository;


    public TokenService(@Value("${app.jwt.secret}") String base64Secret,
                        @Value("${app.jwt.issuer}") String issuer,
                        @Value("${app.jwt.access-expiration-ms}") long accessTokenExpirationMilliseconds,
                        RefreshTokenRepository refreshTokenRepository,
                        UserRepository userRepository) {          // was missing -> NPE

        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(base64Secret));
        this.issuer = issuer;
        this.accessTokenExpirationMilliseconds = accessTokenExpirationMilliseconds;
        this.refreshTokenRepository = refreshTokenRepository;
        this.userRepository = userRepository;
        this.parser = Jwts.parser()
                .verifyWith(key)
                .requireIssuer(issuer)
                .build();
    }

    public IssuedToken issueTokens(UserDetails userDetails, IpAddressAndUserAgent clientInfo) {

        String username = userDetails.getUsername();
        User user = userRepository.findByUsernameWithRolesAndPermissions(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found!"));

        return createTokens(user, clientInfo);
    }

    private IssuedToken createTokens(User user, IpAddressAndUserAgent clientInfo) {
        Instant now = Instant.now();
        Instant accessTokenExpiry = now.plusMillis(accessTokenExpirationMilliseconds);
        Instant refreshTokenExpiry = now.plus(30, ChronoUnit.DAYS);

        String accessToken = buildAccessToken(user, now, accessTokenExpiry);

        String rawRefreshToken = buildRefreshToken(user, clientInfo, refreshTokenExpiry);

        return new IssuedToken(accessToken, accessTokenExpiry, rawRefreshToken, refreshTokenExpiry);
    }

    private String buildAccessToken(User user, Instant issuedAt, Instant expiresAt) {

        Map<String, Object> claims = new HashMap<>();
        claims.put("username", user.getUsername());
        claims.put("userId", user.getId());

        return Jwts.builder()
                .issuer(issuer)
                .subject(user.getUsername())
                .issuedAt(Date.from(issuedAt))
                .expiration(Date.from(expiresAt))
                .claims(claims)
                .signWith(key)
                .compact();
    }

    private String buildRefreshToken(User user, IpAddressAndUserAgent clientInfo, Instant refreshTokenExpiry) {

        String refreshToken = generateRefreshToken();

        RefreshToken entity = new RefreshToken();
        entity.setUser(user);
        entity.setToken(refreshToken);         // only the hash is stored
        entity.setExpiresAt(refreshTokenExpiry);
        entity.setRevoked(false);
        entity.setUserAgent(clientInfo.getUserAgent());
        entity.setIpAddress(clientInfo.getIpAddress());
        refreshTokenRepository.save(entity);

        return refreshToken;
    }

    public IssuedToken refresh(String refreshToken, IpAddressAndUserAgent clientInfo) {

        Optional<RefreshToken> storedToken = refreshTokenRepository.findByToken(refreshToken);

        return createTokens(storedToken.get().getUser(), clientInfo);
    }

    public void revokeAllRefreshTokens(UUID userId) {
        refreshTokenRepository.revokeAllByUserId(userId);
    }

    public Claims validateAccessToken(String accessToken) throws Exception{
        try {
            return Jwts.parser()
                    .verifyWith(key)                  // key must be a javax.crypto.SecretKey
                    .requireIssuer("auth-service")    // optional: must match the issuer you set when creating the token
                    .build()
                    .parseSignedClaims(accessToken)   // verifies signature and expiry
                    .getPayload();
        } catch (ExpiredJwtException e) {
            logger.warn("Token expired: {}", e.getMessage());
            throw e;
        } catch (JwtException | IllegalArgumentException e) {
            logger.error("Invalid token: {}", e.getMessage());
            throw e;
        }
    }

    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            return "Failed to serialize " + obj.getClass().getSimpleName() + ": " + e.getMessage();
        }
    }

    public Date getExpiryDate(String accessToken) throws Exception{
        return validateAccessToken(accessToken).getExpiration();
    }

    public String getUsername(String accessToken) throws Exception{
        return validateAccessToken(accessToken).getSubject();
    }

    public boolean isTokenExpired(String accessToken) throws Exception{
        return getExpiryDate(accessToken).before(new Date());
    }

    public boolean isValidToken(String authorization, UserDetails userDetails){
        try {
            String username = getUsername(authorization);
            return username.equals(userDetails.getUsername()) && !isTokenExpired(authorization);
        }catch (Exception exception){
            logger.error("Token validation failed: {}", exception.getMessage());
            return false;
        }
    }

    public static String generateRefreshToken() {
        return UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 24);
    }

}
