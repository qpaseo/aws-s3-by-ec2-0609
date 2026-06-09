package kr.hs.dgsw.controller;

import io.jsonwebtoken.security.Password;
import kr.hs.dgsw.BaseController;
import kr.hs.dgsw.domain.User;
import kr.hs.dgsw.domain.UserRole;
import kr.hs.dgsw.dto.AuthRequest;
import kr.hs.dgsw.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import static org.junit.jupiter.api.Assertions.*;

class AuthApiControllerTest extends BaseController {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @DisplayName("login: 로그인 시 액세스 토큰과 리프레시 토큰을 반환한다.")
    @Test
    void login() throws Exception {
        // given
        String url = "/api/auth/login";
        String email = "test@example.com";
        String password = "1234";
        userRepository.save(
                User.builder()
                        .email(email)
                        .password(
                                passwordEncoder.encode(password)
                        )
                        .role(UserRole.USER)
                        .build()
        );
        // Request Body
        AuthRequest authRequest
                = new AuthRequest(email, password);
        String requestBody
                = objectMapper.writeValueAsString(authRequest);
        // when
        ResultActions resultActions = mockMvc.perform(
                MockMvcRequestBuilders
                        .post(url)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
        );
        // then
        resultActions
                .andExpect(
                        MockMvcResultMatchers.status().isOk()
                )
                .andExpect(
                        MockMvcResultMatchers.jsonPath(
                                "$.accessToken"
                        ).isNotEmpty()
                )
                .andExpect(
                        MockMvcResultMatchers.jsonPath(
                                "$.refreshToken"
                        ).isNotEmpty()
                );


    }
}