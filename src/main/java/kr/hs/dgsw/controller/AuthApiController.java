package kr.hs.dgsw.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.hs.dgsw.domain.User;
import kr.hs.dgsw.dto.AuthRequest;
import kr.hs.dgsw.dto.AuthResponse;
import kr.hs.dgsw.dto.SignUpRequest;
import kr.hs.dgsw.dto.UserResponse;
import kr.hs.dgsw.service.AuthService;
import kr.hs.dgsw.service.UserService;
import kr.hs.dgsw.util.CookieUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthApiController {
    private final AuthService authService;
    private final UserService userService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @RequestBody AuthRequest request
            ){
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/signup")
    public ResponseEntity<UserResponse> signUp(
            @RequestBody SignUpRequest request
    ) {
        User user = userService.signUp(request);
        UserResponse userResponse = new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getRole()
        );
        return ResponseEntity.ok(userResponse);
    }


    private static final String REFRESH_TOKEN_COOKIE_NAME = "refresh_token";
    @PostMapping("/logout")
    public ResponseEntity<AuthResponse> logout(
            HttpServletRequest req
            , HttpServletResponse res
    ){
        CookieUtil.deleteCookie(res, req, "");
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok().build();

    }


}
