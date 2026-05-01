package com.locandry.repository;

import com.locandry.model.Paiement;
import com.locandry.model.RecuPdf;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RecuPdfRepository extends JpaRepository<RecuPdf, Long> {

    /**
     * Recherche le reçu PDF associé à un paiement
     */
    Optional<RecuPdf> findByPaiement(Paiement paiement);

    /**
     * Vérifie si un reçu PDF existe déjà pour un paiement
     */
    boolean existsByPaiement(Paiement paiement);
}