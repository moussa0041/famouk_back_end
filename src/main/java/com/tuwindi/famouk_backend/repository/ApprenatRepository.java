package com.tuwindi.famouk_backend.repository;

import com.tuwindi.famouk_backend.entity.Apprenat;
import com.tuwindi.famouk_backend.entity.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ApprenatRepository extends JpaRepository<Apprenat, String> {

    /**
     * Recherche un utilisateur par email
     */
    Optional<Apprenat> findByEmail(String email);

    /**
     * Vérifie si un email existe déjà
     */
    boolean existsByEmail(String email);

    /**
     * Recherche tous les utilisateurs actifs
     */
    List<Apprenat> findByActiveTrue();

    /**
     * Recherche les utilisateurs par rôle
     */
    List<Apprenat> findByRole(Role role);

    /**
     * Recherche les utilisateurs actifs par rôle
     */
    List<Apprenat> findByRoleAndActiveTrue(Role role);

    /**
     * Recherche les utilisateurs inscrits après une certaine date
     */
    List<Apprenat> findByDateInscriptionAfter(LocalDateTime date);

    /**
     * Recherche les utilisateurs par nom ou prénom (insensible à la casse)
     */
    @Query("SELECT u FROM Apprenat u WHERE " +
           "LOWER(u.nom) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(u.prenom) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<Apprenat> searchByNomOrPrenom(@Param("search") String search);

    /**
     * Compte le nombre d'utilisateurs actifs
     */
    long countByActiveTrue();

    /**
     * Compte le nombre d'utilisateurs par rôle
     */
    long countByRole(Role role);

    /**
     * Recherche les apprenants avec le plus de formations complétées
     */
    @Query("SELECT u FROM Apprenat u " +
           "LEFT JOIN u.progressionsFormations pf " +
           "WHERE u.role = :role AND pf.statut = 'TERMINE' " +
           "GROUP BY u.id " +
           "ORDER BY COUNT(pf) DESC")
    List<Apprenat> findTopLearners(@Param("role") Role role);
}
