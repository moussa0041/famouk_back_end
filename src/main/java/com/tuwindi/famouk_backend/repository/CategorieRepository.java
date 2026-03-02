package com.tuwindi.famouk_backend.repository;


import com.tuwindi.famouk_backend.entity.Categorie;
import com.tuwindi.famouk_backend.entity.enums.TypeCategorie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategorieRepository extends JpaRepository<Categorie, String>{
    List<Categorie> findByTypeCategorie(TypeCategorie typeCategorie);

    Categorie findByNom(String nom);
   
}
