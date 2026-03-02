package com.tuwindi.famouk_backend.service;

import com.tuwindi.famouk_backend.dto.mapper.UserMapper;
import com.tuwindi.famouk_backend.dto.request.ResetPasswordRequest;
import com.tuwindi.famouk_backend.dto.request.SignUp;
import com.tuwindi.famouk_backend.dto.response.UserResponseDTO;
import com.tuwindi.famouk_backend.entity.Apprenat;
import com.tuwindi.famouk_backend.entity.Utilisateur;
import com.tuwindi.famouk_backend.entity.enums.Role;
import com.tuwindi.famouk_backend.repository.ApprenatRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
public class ApprenatService {
    private final ApprenatRepository apprenatRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Transactional
    public UserResponseDTO inscrireApprenat(SignUp signUp){
        if (apprenatRepository.existsByEmail(signUp.email())) {
            throw new RuntimeException("Cet email est déjà utilisé");
        }
       Apprenat user = userMapper.toEntityApprenat(signUp);
        user.setMotDePasse(passwordEncoder.encode(signUp.motDePasse()));
        user.setActive(true);
        user.setRole(Role.APPRENANT);
        Apprenat savedUser = apprenatRepository.save(user);
        log.debug("Mot de passe haché : : {}", user.getMotDePasse());
        return userMapper.toResponseApprenat(savedUser);
    }

    public UserResponseDTO trouverUnAprenat(String id){
        Apprenat utilisateur = apprenatRepository.findById(id).orElseThrow(()-> new EntityNotFoundException("Apprenat introuvable"));
        return userMapper.toResponseApprenat(utilisateur);
    }

    public UserResponseDTO updateUser(String id, SignUp signUp){
        Apprenat utilisateur = apprenatRepository.findById(id).orElseThrow(()-> new EntityNotFoundException("Apprenat introuvable"));
        utilisateur.setNom(signUp.nom());
        utilisateur.setPrenom(signUp.prenom());
        utilisateur.setEmail(signUp.email());
        return userMapper.toResponseApprenat(apprenatRepository.save(utilisateur));
    }

    public boolean resetPassWord (String id, ResetPasswordRequest resetPassword) {
        Apprenat utilisateur = apprenatRepository.findById(id).orElseThrow(()-> new EntityNotFoundException("Apprenat introuvable"));

        if(!Objects.equals(utilisateur.getMotDePasse(), resetPassword.currentPassword())){
            throw new RuntimeException("Votre mot de passe est incorrect");
        }

        utilisateur.setMotDePasse(passwordEncoder.encode(resetPassword.newPassword()));

        return  true;
    }

    public List<UserResponseDTO> getAllUsers () {
        List<Apprenat> utilisateur = apprenatRepository.findAll();
        return utilisateur.stream().map(userMapper::toResponseApprenat).toList();
    }

    public boolean supprimer(String id){
        Apprenat utilisateur = apprenatRepository.findById(id).orElseThrow(()-> new EntityNotFoundException("Utilisateur introuvable"));
        apprenatRepository.delete(utilisateur);
        return true;
    }
}
