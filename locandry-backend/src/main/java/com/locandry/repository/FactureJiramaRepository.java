package com.locandry.repository;

import com.locandry.model.FactureJirama;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FactureJiramaRepository extends JpaRepository<FactureJirama, Long> {

    /**
     * Recherche la facture JIRAMA pour un mois et une année spécifiques
     * Utilisé par la fonction calculer_charges_mensuelles
     */
    Optional<FactureJirama> findByMoisAndAnnee(Integer mois, Integer annee);

    /**
     * Recherche les factures JIRAMA pour une année donnée
     */
    List<FactureJirama> findByAnnee(Integer annee);

    /**
     * Vérifie si une facture existe déjà pour un mois et une année
     */
    boolean existsByMoisAndAnnee(Integer mois, Integer annee);

    /**
     * Vérifie si un numéro de facture existe déjà
     */
    boolean existsByNumeroFacture(String numeroFacture);

    /**
     * Recherche la facture la plus récente
     */
    @Query("SELECT f FROM FactureJirama f ORDER BY f.annee DESC, f.mois DESC")
    Optional<FactureJirama> findLatestFacture();

    /**
     * Calcule le montant total des charges (eau + électricité) pour une période
     * Utilisé pour le tableau de bord
     */
    @Query("SELECT COALESCE(SUM(f.montantTotal), 0) FROM FactureJirama f WHERE f.mois = :mois AND f.annee = :annee")
    Double sumMontantTotalByMoisAnnee(@Param("mois") Integer mois, @Param("annee") Integer annee);
}