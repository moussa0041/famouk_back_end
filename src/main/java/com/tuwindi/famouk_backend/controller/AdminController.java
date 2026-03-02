package com.tuwindi.famouk_backend.controller;

import com.tuwindi.famouk_backend.dto.request.ResetPasswordRequest;
import com.tuwindi.famouk_backend.dto.request.SignUp;
import com.tuwindi.famouk_backend.dto.response.UserResponseDTO;
import com.tuwindi.famouk_backend.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/user")
public class AdminController {

    private final AdminService utilisateurService;

    @PostMapping("/signUp")
    public ResponseEntity<UserResponseDTO> SignUpAdmin (@RequestBody SignUp signUp) {
        return ResponseEntity.status(HttpStatus.CREATED).body(utilisateurService.inscrireAdmin(signUp)) ;
    }

    @GetMapping
    public ResponseEntity<List<UserResponseDTO>> getAllUsers () {
        return ResponseEntity.ok(utilisateurService.getAllUsers());
    }

    @GetMapping("{id}")
    public ResponseEntity<UserResponseDTO> getUser(@PathVariable String id){
        return ResponseEntity.status(HttpStatus.OK).body(utilisateurService.trouverUnAdmin(id));
    }

    @PutMapping("{id}")
    public ResponseEntity<UserResponseDTO> update(@PathVariable String id, @RequestBody SignUp signUp){
        return ResponseEntity.status(HttpStatus.OK).body(utilisateurService.updateUser(id, signUp));
    }

    @PostMapping("{id}")
    public ResponseEntity<Boolean> resetPassword (@PathVariable String id,@RequestBody ResetPasswordRequest resetPassword){
        return ResponseEntity.ok(utilisateurService.resetPassWord(id, resetPassword));
    }

    @DeleteMapping("{id}")
    public ResponseEntity<Boolean> deleteUser (@PathVariable String id){
        return ResponseEntity.ok(utilisateurService.supprimer(id));
    }
}
