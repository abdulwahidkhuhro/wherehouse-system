package com.inverntory.authservice.security;

import com.inverntory.authservice.utils.TokenService;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final TokenService tokenService;

    public JwtAuthenticationFilter(TokenService tokenService){
        this.tokenService = tokenService;
    }

    @Autowired
    private UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        logger.info("started processing authentication");

        String requestId = request.getHeader("requestId");
        if (requestId == null || requestId.isBlank()) {
            requestId = UUID.randomUUID().toString().substring(16);
        }

        MDC.put("requestId", requestId);
        response.setHeader("X-Request-ID", requestId);

        String authorization = request.getHeader("Authorization");
        if(authorization == null || authorization.isBlank()){
            filterChain.doFilter(request, response);
            return;
        }
        authorization = authorization.substring(7).trim();
        try {

            String username = tokenService.getUsername(authorization);
            logger.info("JWT token found for user: {}", username);

            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);

                if (tokenService.isValidToken(authorization, userDetails)) {
                    UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );

                    token.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(token);

                    logger.info("User authenticated successfully: {}", username);
                    logger.info("Authorities: {}", userDetails.getAuthorities());
                } else {
                    logger.warn("JWT token validation failed for user: {}", username);
                }
            }


            filterChain.doFilter(request, response);
            logger.info("started processing authentication");
        } catch (JwtException | IllegalArgumentException e) {
            SecurityContextHolder.clearContext();
            // log at debug/warn, but never log the token i
            throw new AccessDeniedException("Jwt ");
        }catch (Exception e){
            throw new AccessDeniedException("Access Denied");
        }finally{
            MDC.remove("requestId");
        }
// always continue the chain; the AuthenticationEntryPoint returns the 401
    }

}
