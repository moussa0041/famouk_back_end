package com.tuwindi.famouk_backend.service;

import com.tuwindi.famouk_backend.dto.mapper.UserMapper;
import com.tuwindi.famouk_backend.dto.request.ResetPasswordRequest;
import com.tuwindi.famouk_backend.dto.request.SignUp;
import com.tuwindi.famouk_backend.dto.response.UserResponseDTO;
import com.tuwindi.famouk_backend.entity.Admin;
import com.tuwindi.famouk_backend.entity.Utilisateur;
import com.tuwindi.famouk_backend.entity.enums.Role;
import com.tuwindi.famouk_backend.repository.AdminRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@RequiredArgsConstructor
@Service
public class AdminService {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    public UserResponseDTO inscrireAdmin(SignUp signUp){
        Admin user = userMapper.toEntityAdmin(signUp);
        user.setActive(true);
        user.setRole(Role.ADMIN);
        return userMapper.toResponseAdmn(adminRepository.save(user));
    }

    public UserResponseDTO trouverUnAdmin(String id){
        Admin utilisateur = adminRepository.findById(id).orElseThrow(()-> new EntityNotFoundException("Utilisateur introuvable"));
        return userMapper.toResponseAdmn(utilisateur);
    }

    public UserResponseDTO updateUser(String id, SignUp signUp){
        Admin utilisateur = adminRepository.findById(id).orElseThrow(()-> new EntityNotFoundException("Utilisateur introuvable"));
        utilisateur.setNom(signUp.nom());
        utilisateur.setPrenom(signUp.prenom());
        utilisateur.setTelephone(signUp.telephone());
        utilisateur.setEmail(signUp.email());
        return userMapper.toResponseAdmn(adminRepository.save(utilisateur));
    }

    public boolean resetPassWord (String id, ResetPasswordRequest resetPassword) {
        Utilisateur utilisateur = adminRepository.findById(id).orElseThrow(()-> new EntityNotFoundException("Utilisateur introuvable"));

        if(!Objects.equals(utilisateur.getMotDePasse(), resetPassword.currentPassword())){
            throw new RuntimeException("Votre mot de passe est incorrect");
        }

        utilisateur.setMotDePasse(passwordEncoder.encode(resetPassword.newPassword()));

        return  true;
    }

    public List<UserResponseDTO> getAllUsers () {
        List<Admin> utilisateur = adminRepository.findAll();
        return utilisateur.stream().map(userMapper::toResponseAdmn).toList();
    }

    public boolean supprimer(String id){
        Admin utilisateur = adminRepository.findById(id).orElseThrow(()-> new EntityNotFoundException("Utilisateur introuvable"));
        adminRepository.delete(utilisateur);
        return true;
    }
}
