package com.civicagent.civic_agent_backend.controller;

import com.civicagent.civic_agent_backend.dto.AuthResponse;
import com.civicagent.civic_agent_backend.dto.LoginRequest;
import com.civicagent.civic_agent_backend.dto.RegisterRequest;
import com.civicagent.civic_agent_backend.model.User;
import com.civicagent.civic_agent_backend.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public String register(@RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest request) {
        String token = authService.login(request);
        return new AuthResponse(token);
    }
}