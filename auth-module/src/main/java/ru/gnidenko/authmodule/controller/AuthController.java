package ru.gnidenko.authmodule.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.gnidenko.authmodule.dto.RegisterDto;
import ru.gnidenko.authmodule.dto.ResponseDto;
import ru.gnidenko.authmodule.dto.VerifyDto;
import ru.gnidenko.authmodule.service.AuthService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<Void> register(@RequestBody RegisterDto registerDto) {
        authService.register(registerDto);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/verify")
    public ResponseDto verify(@RequestBody VerifyDto verifyDto) {
        return authService.verify(verifyDto);
    }
}
