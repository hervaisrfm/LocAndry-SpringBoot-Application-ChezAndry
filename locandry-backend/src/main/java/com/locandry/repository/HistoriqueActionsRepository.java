package com.locandry.repository;

import com.locandry.model.HistoriqueActions;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface HistoriqueActionsRepository extends JpaRepository<HistoriqueActions, Long> {

    /**
     * Recherche les actions d'un utilisateur spécifique
     * @param utilisateurType Type d'utilisateur (ex: "proprietaire", "locataire")
     * @param utilisateurId ID de l'utilisateur
     */
    List<HistoriqueActions> findByUtilisateurTypeAndUtilisateurId(String utilisateurType, Long utilisateurId);

    /**
     * Recherche les actions par type d'utilisateur
     */
    List<HistoriqueActions> findByUtilisateurType(String utilisateurType);

    /**
     * Recherche les actions par type d'action
     * @param action Ex: "CREATION_CONTRAT", "MODIFICATION_PAIEMENT", "SUPPRESSION_LOCATAIRE"
     */
    List<HistoriqueActions> findByAction(String action);

    /**
     * Recherche les actions effectuées après une date donnée
     */
    List<HistoriqueActions> findByDateActionAfter(LocalDateTime date);

    /**
     * Recherche les actions effectuées entre deux dates
     */
    List<HistoriqueActions> findByDateActionBetween(LocalDateTime start, LocalDateTime end);

    /**
     * Recherche les actions par type d'utilisateur et période
     */
    @Query("SELECT h FROM HistoriqueActions h WHERE h.utilisateurType = :type AND h.dateAction BETWEEN :start AND :end")
    List<HistoriqueActions> findByUtilisateurTypeAndDateActionBetween(
            @Param("type") String utilisateurType,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);

    /**
     * Recherche les 10 dernières actions (pour le dashboard)
     */
    List<HistoriqueActions> findTop10ByOrderByDateActionDesc();
}