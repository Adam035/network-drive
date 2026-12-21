package io.github.adam035.networkdrive.infrastructure.jwt.adapter;

import io.github.adam035.networkdrive.application.port.JwtPort;
import io.github.adam035.networkdrive.application.service.AuthSessionService;
import io.github.adam035.networkdrive.domain.repository.UserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@AllArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtPort jwtPort;

    private final AuthSessionService authSessionService;

    private final UserRepository userRepository;

    @Override
    protected void doFilterInternal(
            @NotNull HttpServletRequest request,
            @NotNull HttpServletResponse response,
            @NotNull FilterChain filterChain
    ) throws ServletException, IOException {
        String jwtToken = getToken(request);

        if (jwtToken != null) {
            try {
                if (jwtPort.validateTokenType(jwtToken, "access")) {
                    String userId = jwtPort.extractClaim(jwtToken, Claims::getSubject);
                    String sessionId = jwtPort.extractClaim(jwtToken, claims -> claims.get("sid", String.class));

                    if (authSessionService.isActive(sessionId, userId)) {
                        userRepository.findById(userId).ifPresent(user -> {
                            Authentication authentication = new JwtAuthentication(user, jwtToken, true);
                            SecurityContextHolder.getContext().setAuthentication(authentication);
                        });
                    }
                }
            } catch (JwtException | IllegalArgumentException ignored) {
                SecurityContextHolder.clearContext();
            }
        }

        filterChain.doFilter(request, response);
    }

    private String getToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");

        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }

        return null;
    }

}
