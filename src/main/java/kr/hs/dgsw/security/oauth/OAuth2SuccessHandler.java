package kr.hs.dgsw.security.oauth;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.hs.dgsw.config.jwt.JwtProperties;
import kr.hs.dgsw.config.jwt.TokenProvider;
import kr.hs.dgsw.domain.User;
import kr.hs.dgsw.service.RefreshTokenService;
import kr.hs.dgsw.service.UserService;
import kr.hs.dgsw.util.CookieUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.web.AuthorizationRequestRepository;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.time.Duration;

@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private static final String REFRESH_TOKEN_COOKIE_NAME = "refresh_token";
    private static final String REDIRECT_PATH = "http://localhost:3000/callback";

    private final TokenProvider tokenProvider;
    private final RefreshTokenService refreshTokenService;
    private final JwtProperties jwtProperties;
    private final OAuth2AuthorizedClientService oAuth2AuthorizedClientService;
    private final UserService userService;
    private final AuthenticationSuccessHandler authenticationSuccessHandler;
    private final AuthorizationRequestRepository authorizationRequestRepository;

    @Override
    public void onAuthenticationSuccess
            (HttpServletRequest request,
             HttpServletResponse response,
             Authentication authentication)
                throws IOException, ServletException {
        super.onAuthenticationSuccess(request, response, authentication);

        OAuth2User oAuth2User
                = (OAuth2User)authentication.getPrincipal();

        String _email = oAuth2User.getAttributes().get("email").toString();

        User user = userService.findByEmail(_email);

        String refreshToken = tokenProvider.generateToken(
                  user
                , Duration.ofDays(
                        jwtProperties.getRefreshExpirationDays()
                )
        );

        refreshTokenService.saveOrUpdate(user.getId(), refreshToken);

        addRefreshTokenCookie(request, response, refreshToken);

        String accessToken = tokenProvider.generateToken(user, Duration.ofDays(
                jwtProperties.getAccessExpirationMinutes())
        );

        clearAuthenticationAttributes(request);

        String targetUrl = getTargetUrl(accessToken);

        getRedirectStrategy()
                .sendRedirect(
                        request
                        , response
                        , targetUrl
                );

    }

    private void addRefreshTokenCookie(
            HttpServletRequest request
            ,  HttpServletResponse response
            ,  String refreshToken
    )
    {
        int cookieMaxAge = (int)Duration.ofDays(
                jwtProperties.getRefreshExpirationDays()
        ).toSeconds();


        CookieUtil.deleteCookie(
                response
                , request
                , REFRESH_TOKEN_COOKIE_NAME
        );

        CookieUtil.addCookie(response, REFRESH_TOKEN_COOKIE_NAME, refreshToken, cookieMaxAge);

    }

    private void clearAuthenticationAttributes(HttpServletRequest request, HttpServletResponse response) {
        super.clearAuthenticationAttributes(request);

        authorizationRequestRepository.removeAuthorizationRequest(request, response);

    };

    private String getTargetUrl(String token){
        return UriComponentsBuilder
                .fromUriString(REDIRECT_PATH)
                .queryParam("token", token)
                .build()
                .toUriString();
    };

}
