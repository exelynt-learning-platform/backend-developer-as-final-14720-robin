package com.exelynt.booking.config;

import com.exelynt.booking.entity.User;
import com.exelynt.booking.enums.Role;
import com.exelynt.booking.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.boot.CommandLineRunner;

import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer
        implements CommandLineRunner {


    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;


    @Value("${seed.admin.username:admin}")
    private String adminUsername;


    @Value("${seed.admin.password}")
    private String adminPassword;


    @Value("${seed.user.username:user}")
    private String userUsername;


    @Value("${seed.user.password}")
    private String userPassword;


    @Override
    public void run(String... args) {

        createUserIfNotExists(
                adminUsername,
                adminPassword,
                Role.ADMIN
        );


        createUserIfNotExists(
                userUsername,
                userPassword,
                Role.USER
        );
    }


    private void createUserIfNotExists(
            String username,
            String password,
            Role role
    ) {

        if (userRepository.existsByUsername(username)) {
            return;
        }


        User user =
                User.builder()
                        .username(username)
                        .password(
                                passwordEncoder.encode(password)
                        )
                        .role(role)
                        .build();


        userRepository.save(user);
    }
}