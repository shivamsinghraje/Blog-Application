package com.blogapp.security;

import com.blogapp.entity.Role;
import com.blogapp.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class AdminInitializer implements ApplicationRunner {

    private final UserService userService;
    private final String name;
    private final String email;
    private final String password;

    public AdminInitializer(UserService userService,
                            @Value("${ADMIN_NAME:}") String name,
                            @Value("${ADMIN_EMAIL:}") String email,
                            @Value("${ADMIN_PASSWORD:}") String password) {
        this.userService = userService;
        this.name = name;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {

        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            log.warn("ADMIN_NAME, ADMIN_EMAIL or ADMIN_PASSWORD is not set: no admin account created");
            return;
        }

        if (userService.emailExists(email)) {
            return;
        }

        userService.createUser(name, email, password, Role.ADMIN);
        log.info("Initial admin account created for {}", email);
    }
}