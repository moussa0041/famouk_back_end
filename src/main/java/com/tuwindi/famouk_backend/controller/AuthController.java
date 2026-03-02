package com.tuwindi.famouk_backend.controller;

import com.tuwindi.famouk_backend.auth.AutheService;
import com.tuwindi.famouk_backend.dto.request.AuthRequest;
import com.tuwindi.famouk_backend.dto.request.SignUp;
import com.tuwindi.famouk_backend.dto.response.UserResponseDTO;
import com.tuwindi.famouk_backend.service.ApprenatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RequiredArgsConstructor
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AutheService authentificationService;
    private final ApprenatService apprenatService;

    @PostMapping("/login")
    public ResponseEntity<AutheService.TokenPairResponse> login(
            @Valid @RequestBody AuthRequest authenticationRequest
    ) {
        return ResponseEntity.ok(
                authentificationService.authenticate(authenticationRequest)
        );
    }

    @PostMapping("/logout")
    public ResponseEntity<String> deconnexion(
            @RequestBody Map<String, String> request
    ) {
        String refreshToken = request.get("refreshToken");
        String result = authentificationService.logout(refreshToken);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/refresh")
    public ResponseEntity<AutheService.TokenPairResponse> refreshToken(
            @RequestBody Map<String, String> body
    ) {
        String refreshToken = body.get("refreshToken");
        return ResponseEntity.ok(authentificationService.refresh(refreshToken));
    }

    @PostMapping("/apprenat/register")
    public ResponseEntity<UserResponseDTO> inscriptionApprenat(@RequestBody SignUp signUp){
        return ResponseEntity.status(HttpStatus.CREATED).body(apprenatService.inscrireApprenat(signUp));
    }
}
