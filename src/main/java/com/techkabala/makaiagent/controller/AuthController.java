package com.techkabala.makaiagent.controller;

import com.techkabala.makaiagent.Service.AuthService;
import com.techkabala.makaiagent.auth.LoginRequest;
import com.techkabala.makaiagent.auth.LoginResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @RequestBody LoginRequest request
    ) throws Exception {

        LoginResponse response =
                authService.login(
                        request.username(),
                        request.password()
                );

        return ResponseEntity.ok(response);
    }
}
