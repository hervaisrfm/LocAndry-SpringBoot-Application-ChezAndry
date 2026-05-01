package com.locandry.repository;

import com.locandry.model.Locataire;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LocataireRepository extends JpaRepository<Locataire, Long> {

    /**
     * Recherche un locataire par son email
     */
    Optional<Locataire> findByEmail(String email);

    /**
     * Recherche des locataires par nom (recherche partielle)
     */
    List<Locataire> findByNomContainingIgnoreCase(String nom);

    /**
     * Recherche des locataires par prénom (recherche partielle)
     */
    List<Locataire> findByPrenomContainingIgnoreCase(String prenom);

    /**
     * Recherche des locataires par nom ou prénom (recherche partielle)
     * Utilisé pour les filtres dans la liste des locataires
     */
    @Query("SELECT l FROM Locataire l WHERE LOWER(l.nom) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(l.prenom) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<Locataire> searchByNomOrPrenom(@Param("search") String search);

    /**
     * Vérifie si un email existe déjà
     */
    boolean existsByEmail(String email);
}