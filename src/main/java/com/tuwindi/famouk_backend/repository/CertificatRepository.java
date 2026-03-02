package com.tuwindi.famouk_backend.repository;

import com.tuwindi.famouk_backend.entity.Certificat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface CertificatRepository extends JpaRepository<Certificat, Long> {

    Optional<Certificat> findByNumCertificat(String numCertificat);

    /**
     * Vérifie si un numéro de certificat existe
     */
    boolean existsByNumCertificat(String numCertificat);

    /**
     * Recherche tous les certificats d'un utilisateur
     */
    List<Certificat> findByApprenantId(String userId);

    /**
     * Recherche tous les certificats d'une formation
     */
    List<Certificat> findByFormationId(Long formationId);

    /**
     * Recherche un certificat spécifique (utilisateur + formation)
     */
    Optional<Certificat> findByApprenantIdAndFormationId(String userId, Long formationId);

    /**
     * Vérifie si un utilisateur a déjà un certificat pour une formation
     */
    boolean existsByApprenantIdAndFormationId(String userId, Long formationId);

    /**
     * Recherche les certificats par progression formation
     */
    Optional<Certificat> findByProgressionFormationId(Long progressionFormationId);

    /**
     * Recherche les certificats vérifiés
     */
    List<Certificat> findByVerifieTrue();

    /**
     * Recherche les certificats d'un utilisateur, triés par date
     */
    List<Certificat> findByApprenantIdOrderByDateEmissionDesc(String userId);

    /**
     * Recherche les certificats émis après une certaine date
     */
    List<Certificat> findByDateEmissionAfter(LocalDateTime date);

    /**
     * Compte le nombre de certificats d'un utilisateur
     */
    long countByApprenantId(String userId);

    /**
     * Compte le nombre de certificats émis pour une formation
     */
    long countByFormationId(String formationId);

    /**
     * Statistiques des certificats par période
     */
    @Query("SELECT COUNT(c), DATE(c.dateEmission) FROM Certificat c " +
           "WHERE c.dateEmission BETWEEN :startDate AND :endDate " +
           "GROUP BY DATE(c.dateEmission) " +
           "ORDER BY DATE(c.dateEmission)")
    List<Object[]> countCertificatsByPeriod(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    /**
     * Top formations par nombre de certificats émis
     */
    @Query("SELECT c.formation, COUNT(c) FROM Certificat c " +
           "GROUP BY c.formation " +
           "ORDER BY COUNT(c) DESC")
    List<Object[]> findTopFormationsByCertificats();
}
