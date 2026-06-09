package kr.hs.dgsw;

import kr.hs.dgsw.domain.User;
import kr.hs.dgsw.domain.UserRole;
import kr.hs.dgsw.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class DgswApplication {

    public static void main(String[] args) {
        SpringApplication.run(DgswApplication.class, args);
    }

    @Bean
    public CommandLineRunner initDefaultUsers(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            userRepository.save(
                    User.builder()
                            .email("user@test.com")
                            .password(
                                    passwordEncoder.encode("1234")
                            )
                            .role(UserRole.USER)
                            .build()
            );
            userRepository.save(
                    User.builder()
                            .email("admin@test.com")
                            .password(
                                    passwordEncoder.encode("1234")
                            )
                            .role(UserRole.ADMIN)
                            .build()
            );
        };
    }


}
