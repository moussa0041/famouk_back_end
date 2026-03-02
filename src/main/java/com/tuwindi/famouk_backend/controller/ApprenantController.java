package com.tuwindi.famouk_backend.controller;


import com.tuwindi.famouk_backend.dto.response.UserResponseDTO;
import com.tuwindi.famouk_backend.service.ApprenatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/apprenant")
@RequiredArgsConstructor
public class ApprenantController {
    private final ApprenatService apprenatService;

    @GetMapping("{id}")
    public ResponseEntity<UserResponseDTO> getApprenant(@PathVariable String id) {
        return ResponseEntity.ok(apprenatService.trouverUnAprenat(id));
    }

}
