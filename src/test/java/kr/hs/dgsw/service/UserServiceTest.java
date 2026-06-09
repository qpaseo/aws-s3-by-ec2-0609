package kr.hs.dgsw.service;

import kr.hs.dgsw.domain.User;
import kr.hs.dgsw.domain.UserRole;
import kr.hs.dgsw.dto.SignUpRequest;
import kr.hs.dgsw.repository.UserRepository;
import kr.hs.dgsw.security.CustomUserDetails;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.List;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class UserServiceTest {
    @Autowired
    private UserService userService;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserRepository userRepository;

    @Test
    void findById_Fail() {
        // given
        long targetUserId = 1L;
        User savedUser =
                userRepository.save(
                        User.builder()
                                .email("user2@example.com")
                                .password("1234")
                                .role(UserRole.USER)
                                .build()
                );
        CustomUserDetails userDetails = new CustomUserDetails(savedUser);
        Authentication authentication
                = new UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                userDetails.getAuthorities()
        );
        SecurityContextHolder
                .getContext()
                .setAuthentication(authentication);

        // when && then
        assertThatThrownBy(
                () -> userService.findById(targetUserId)
        )
        .isInstanceOf(AccessDeniedException.class);

    }

    @Test
    void findById_Success() {
        long userId = 1L;
        User user
                = userRepository
                .findById(userId)
                .orElseThrow(() -> new IllegalArgumentException(""));
        CustomUserDetails customUserDetails
                = new CustomUserDetails(user);
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                customUserDetails,
                null,
                customUserDetails.getAuthorities()
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
//      when
        User result = userService.findById(userId);
//      then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(userId);
    }

    @Test
    @WithMockUser(roles = "USER")
    void findAll_Fail_User() {
        // when & Then
        assertThatThrownBy(
                () -> userService.findAll()
        ).isInstanceOf(AccessDeniedException.class);
    }

    @DisplayName("관리자 권한으로 조회")
    @Test
    @WithMockUser(roles = "ADMIN")
    void findAll_Success_Admin() {
        List<User> users
                = userService.findAll();
        assertThat(users).isNotNull();
    }

    @DisplayName("회원 가입 테스트")
    @Test
    void signUp() {
        //given
        final String email
                = "test@example.com";
        final String rawPassword
                = "password1";

        SignUpRequest signUpRequest
                = new SignUpRequest();
        signUpRequest.setEmail(email);
        signUpRequest.setPassword(rawPassword);
        //when
        User savedUser = userService.signUp(signUpRequest);
        System.out.println(savedUser.getPassword());
        //then
        assertThat(savedUser).isNotNull();
        assertThat(savedUser.getPassword()).isNotNull();
        assertThat(savedUser.getPassword()).isNotEqualTo(rawPassword);
        assertThat(
                passwordEncoder
                        .matches(rawPassword, savedUser.getPassword())
        ).isTrue();

    }
}