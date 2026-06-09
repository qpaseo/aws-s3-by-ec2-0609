package kr.hs.dgsw.config.jwt;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.io.Encoders;
import io.jsonwebtoken.security.Keys;
import kr.hs.dgsw.domain.User;
import kr.hs.dgsw.domain.UserRole;
import kr.hs.dgsw.repository.UserRepository;
import kr.hs.dgsw.security.CustomUserDetails;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.Authentication;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.util.Date;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class TokenProviderTest {
    @Autowired
    private TokenProvider tokenProvider;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private JwtProperties jwtProperties;

    @DisplayName("generateBase64SecretKey(): HS256 비밀키를 생성할 수 있다.")
    @Test
    void generateBase64SecretKey() {
        SecretKey key = Jwts.SIG.HS256.key().build();
        byte[] encoded = key.getEncoded();
        System.out.println(Encoders.BASE64.encode(encoded));
    }

    @DisplayName("generateToken(): 유저 정보와 만료 기간을 전달해 토큰을 만들 수 있다.")
    @Test
    void generateToken() {
        // given
        User user = User.builder()
                .email("user@example.com")
                .password("1234")
                .role(UserRole.USER)
                .build();
        userRepository.save(user);
        // when
        String token = tokenProvider
                .generateToken(
                        user,
                        Duration.ofDays(
                                jwtProperties.getRefreshExpirationDays()
                        )
                );
        // then
        Long userId = Jwts.parser()
                .verifyWith(
                        Keys.hmacShaKeyFor(
                                Decoders.BASE64.decode(jwtProperties.getSecretKey())
                        )
                )
                .build()
                .parseSignedClaims(token)
                .getPayload().get("id", Long.class);

        assertThat(userId).isEqualTo(user.getId());
    }


    @DisplayName("validToken(): 만료된 토큰인 경우에 유효성 검증에 실패한다.")
    @Test
    void validToken_invalidToken() {
        //given
        String token
                = JwtFactory.builder()
                .expiration(
                        new Date(
                                new Date().getTime() - Duration.ofDays(7).toMillis()
                        )
                )
                .build()
                .createToken(jwtProperties);
        //when
        boolean result = tokenProvider.validToken(token);
        //then
        assertThat(result).isFalse();
    }

    @DisplayName("validToken(): 유효한 토큰인 경우에 유효성 검증에 성공한다.")
    @Test
    void validToken_validToken() {
        String token
                = JwtFactory.withDefaultValues().createToken(jwtProperties);

        boolean result = tokenProvider.validToken(token);

        assertThat(result).isTrue();
    }

    @DisplayName("getAuthentication(): 토큰 기반으로 인증정보를 가져올 수 있다.")
    @Test
    void getAuthentication() {
        // given
        String userEmail = "user@email.com";
        User testUser = userRepository.save(
                User.builder()
                        .email(userEmail)
                        .password("test")
                        .role(UserRole.USER)
                        .build()
        );
        String token = JwtFactory.builder()
                .subject(userEmail)
                .claims(Map.of("id", testUser.getId()))
                .build()
                .createToken(jwtProperties);
        //when
        Authentication authentication
                = tokenProvider.getAuthentication(token);
        //then
        CustomUserDetails customUserDetails
                = (CustomUserDetails) authentication.getPrincipal();
        assertThat(customUserDetails.getUser().getId())
                .isEqualTo(testUser.getId());
        assertThat(customUserDetails.getUser().getEmail())
                .isEqualTo(testUser.getEmail());
    }

}