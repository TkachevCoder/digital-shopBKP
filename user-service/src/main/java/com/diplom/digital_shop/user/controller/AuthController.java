package com.diplom.digital_shop.user.controller;

import com.diplom.digital_shop.user.dto.AuthResponse;
import com.diplom.digital_shop.user.dto.LoginRequest;
import com.diplom.digital_shop.user.dto.RegisterRequest;
import com.diplom.digital_shop.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        log.info("POST /api/auth/register");
        return userService.register(request);
    }

    @PostMapping("/login")
    @ResponseStatus(HttpStatus.OK)
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        log.info("POST /api/auth/login");
        return userService.login(request);
    }
}