package com.locandry.repository;

import com.locandry.model.Proprietaire;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProprietaireRepository extends JpaRepository<Proprietaire, Long> {

    /**
     * Recherche un propriétaire par son email
     * Utilisé pour l'authentification
     */
    Optional<Proprietaire> findByEmail(String email);

    /**
     * Vérifie si un email existe déjà
     * Utilisé pour l'inscription
     */
    boolean existsByEmail(String email);
}