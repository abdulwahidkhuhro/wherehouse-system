package com.inventory.order.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inventory.order.repositories.UserRepository;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.security.SecureRandom;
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


    private final UserRepository userRepository;


    public TokenService(@Value("${app.jwt.secret}") String base64Secret,
                        @Value("${app.jwt.issuer}") String issuer,
                        @Value("${app.jwt.access-expiration-ms}") long accessTokenExpirationMilliseconds,
                        UserRepository userRepository) {          // was missing -> NPE

        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(base64Secret));
        this.issuer = issuer;
        this.accessTokenExpirationMilliseconds = accessTokenExpirationMilliseconds;
        this.userRepository = userRepository;
        this.parser = Jwts.parser()
                .verifyWith(key)
                .requireIssuer(issuer)
                .build();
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

}
