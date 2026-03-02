package com.tuwindi.famouk_backend.dto.request;

public record SignUp(
     String nom,
     String prenom,
     String email,
     String telephone,
     String motDePasse
) {
}
