package kr.hs.dgsw.service;

import kr.hs.dgsw.domain.User;
import kr.hs.dgsw.dto.SignUpRequest;

import java.util.List;

public interface UserService {
    User signUp(SignUpRequest request);

    User findById(Long id);

    User findByEmail(String email);

    List<User> findAll();
}
