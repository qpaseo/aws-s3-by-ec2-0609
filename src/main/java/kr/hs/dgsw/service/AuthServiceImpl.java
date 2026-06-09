package kr.hs.dgsw.service;

import kr.hs.dgsw.config.jwt.JwtProperties;
import kr.hs.dgsw.config.jwt.TokenProvider;
import kr.hs.dgsw.domain.User;
import kr.hs.dgsw.dto.AuthRequest;
import kr.hs.dgsw.dto.AuthResponse;
import kr.hs.dgsw.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final TokenProvider tokenProvider;
    private final RefreshTokenService refreshTokenService;
    private final JwtProperties jwtProperties;

    @Override
    public AuthResponse login(AuthRequest request) {
        UsernamePasswordAuthenticationToken token
                = new UsernamePasswordAuthenticationToken(
                request.getEmail(), request.getPassword()
        );
        Authentication authenticate = authenticationManager.authenticate(
                token
        );
        User user
                = ((CustomUserDetails) authenticate.getPrincipal()).getUser();
        Duration accessExpiration
            = Duration.ofMinutes(
                jwtProperties.getAccessExpirationMinutes()
        );
        Duration refreshExpiration
            = Duration.ofDays(
                jwtProperties.getRefreshExpirationDays()
        );
        String accessToken
                = tokenProvider.generateToken(user, accessExpiration);
        String refreshToken
                = tokenProvider.generateToken(user, refreshExpiration);

        refreshTokenService.saveOrUpdate(
                    user.getId(),
                    refreshToken
                );

        return new AuthResponse(accessToken, refreshToken);
    }
}
