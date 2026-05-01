package com.locandry.repository;

import com.locandry.model.ChargeLocataire;
import com.locandry.model.Contrat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChargeLocataireRepository extends JpaRepository<ChargeLocataire, Long> {

    /**
     * Recherche les charges d'un contrat
     */
    List<ChargeLocataire> findByContrat(Contrat contrat);

    /**
     * Recherche les charges d'un contrat pour une année donnée
     */
    List<ChargeLocataire> findByContratAndAnnee(Contrat contrat, Integer annee);

    /**
     * Recherche une charge spécifique (mois + année) pour un contrat
     * Utilisé pour éviter les doublons (UNIQUE(contrat_id, mois, annee))
     */
    Optional<ChargeLocataire> findByContratAndMoisAndAnnee(Contrat contrat, Integer mois, Integer annee);

    /**
     * Recherche toutes les charges pour un mois et une année donnés
     * Utilisé pour afficher la répartition des charges
     */
    List<ChargeLocataire> findByMoisAndAnnee(Integer mois, Integer annee);

    /**
     * Calcule le total des charges (eau + électricité) pour un mois et une année donnés
     * Utilisé pour le tableau de bord
     */
    @Query("SELECT COALESCE(SUM(c.montantTotal), 0) FROM ChargeLocataire c WHERE c.mois = :mois AND c.annee = :annee")
    Double sumMontantTotalByMoisAnnee(@Param("mois") Integer mois, @Param("annee") Integer annee);

    /**
     * Calcule le total des charges d'eau pour un mois et une année donnés
     */
    @Query("SELECT COALESCE(SUM(c.montantEau), 0) FROM ChargeLocataire c WHERE c.mois = :mois AND c.annee = :annee")
    Double sumMontantEauByMoisAnnee(@Param("mois") Integer mois, @Param("annee") Integer annee);

    /**
     * Calcule le total des charges d'électricité pour un mois et une année donnés
     */
    @Query("SELECT COALESCE(SUM(c.montantElec), 0) FROM ChargeLocataire c WHERE c.mois = :mois AND c.annee = :annee")
    Double sumMontantElecByMoisAnnee(@Param("mois") Integer mois, @Param("annee") Integer annee);

    /**
     * Vérifie si une charge existe déjà pour un contrat, un mois et une année
     */
    boolean existsByContratAndMoisAndAnnee(Contrat contrat, Integer mois, Integer annee);
}