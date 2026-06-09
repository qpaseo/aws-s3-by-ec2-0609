package kr.hs.dgsw.controller;

import kr.hs.dgsw.BaseController;
import kr.hs.dgsw.config.jwt.JwtFactory;
import kr.hs.dgsw.config.jwt.JwtProperties;
import kr.hs.dgsw.domain.RefreshToken;
import kr.hs.dgsw.domain.User;
import kr.hs.dgsw.domain.UserRole;
import kr.hs.dgsw.dto.CreateAccessTokenRequest;
import kr.hs.dgsw.repository.RefreshTokenRepository;
import kr.hs.dgsw.repository.UserRepository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.Map;

class TokenApiControllerTest extends BaseController {
    @Autowired
    JwtProperties jwtProperties;
    @Autowired
    UserRepository userRepository;
    @Autowired
    RefreshTokenRepository refreshTokenRepository;

    @DisplayName("createNewAccessToken: 새로운 액세스 토큰을 발급한다.")
    @Test
    public void createNewAccessToken() throws Exception {
        // given
        final String url = "/api/token";
        User testUser = userRepository.save(
                User.builder()
                        .email("user@gmail.com")
                        .password("test")
                        .role(UserRole.USER)
                        .build()
        );

        String refreshToekn = JwtFactory.builder()
                .claims(Map.of("id", testUser.getId()))
                .build()
                .createToken(jwtProperties);

        refreshTokenRepository.save(
                new RefreshToken(testUser.getId(), refreshToekn)
        );

        CreateAccessTokenRequest request = new CreateAccessTokenRequest();
        request.setRefreshToken(refreshToekn);
        final String requestBody = objectMapper.writeValueAsString(request);

        //when
        ResultActions resultActions = mockMvc.perform(
                MockMvcRequestBuilders
                        .post(url)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(requestBody)
        );

        //then
        resultActions
                .andExpect(
                        MockMvcResultMatchers
                                .status()
                                .isOk()
                )
                .andExpect(
                        MockMvcResultMatchers
                                .jsonPath("$.accessToken")
                                .isNotEmpty()
                );

    }

}