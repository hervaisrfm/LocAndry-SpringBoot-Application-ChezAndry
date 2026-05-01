package com.locandry.repository;

import com.locandry.model.Contrat;
import com.locandry.model.Paiement;
import com.locandry.model.Paiement.StatutPaiement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

//import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaiementRepository extends JpaRepository<Paiement, Long> {

    /**
     * Recherche les paiements d'un contrat
     */
    List<Paiement> findByContrat(Contrat contrat);

    /**
     * Recherche les paiements d'un contrat pour une année donnée
     */
    List<Paiement> findByContratAndAnnee(Contrat contrat, Integer annee);

    /**
     * Recherche un paiement spécifique (mois + année) pour un contrat
     * Utilisé pour éviter les doublons (unique_paiement_mois_contrat)
     */
    Optional<Paiement> findByContratAndMoisAndAnnee(Contrat contrat, Integer mois, Integer annee);

    /**
     * Recherche les paiements par statut (Payé, En_retard, Impayé)
     */
    List<Paiement> findByStatut(StatutPaiement statut);

    /**
     * Recherche les paiements impayés pour le mois et l'année courants
     * Utilisé pour le tableau de bord et les alertes
     */
    @Query("SELECT p FROM Paiement p WHERE p.mois = :mois AND p.annee = :annee AND p.statut = 'Impayé'")
    List<Paiement> findImpayesByMoisAnnee(@Param("mois") Integer mois, @Param("annee") Integer annee);

    /**
     * Recherche les paiements en retard pour le mois et l'année courants
     * RG4 : Paiement considéré "en retard" après le 10 du mois
     */
    @Query("SELECT p FROM Paiement p WHERE p.mois = :mois AND p.annee = :annee AND p.statut = 'En_retard'")
    List<Paiement> findRetardsByMoisAnnee(@Param("mois") Integer mois, @Param("annee") Integer annee);

    /**
     * Calcule le total des loyers encaissés pour un mois et une année donnés
     * Utilisé pour le tableau de bord
     */
    @Query("SELECT COALESCE(SUM(p.montant), 0) FROM Paiement p WHERE p.mois = :mois AND p.annee = :annee AND p.statut = 'Payé'")
    Double sumMontantPayeByMoisAnnee(@Param("mois") Integer mois, @Param("annee") Integer annee);

    /**
     * Vérifie si un paiement existe déjà pour un contrat, un mois et une année
     */
    boolean existsByContratAndMoisAndAnnee(Contrat contrat, Integer mois, Integer annee);
}