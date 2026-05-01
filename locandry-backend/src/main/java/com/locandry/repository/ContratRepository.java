package com.locandry.repository;

import com.locandry.model.Contrat;
import com.locandry.model.Contrat.StatutContrat;
import com.locandry.model.Locataire;
import com.locandry.model.Logement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ContratRepository extends JpaRepository<Contrat, Long> {

    /**
     * Recherche les contrats d'un locataire
     */
    List<Contrat> findByLocataire(Locataire locataire);

    /**
     * Recherche les contrats d'un logement
     */
    List<Contrat> findByLogement(Logement logement);

    /**
     * Recherche les contrats par statut (Actif, Terminé, Résilié)
     */
    List<Contrat> findByStatut(StatutContrat statut);

    /**
     * Recherche le contrat actif d'un logement
     * RG2 : Une chambre ne peut avoir qu'un seul contrat actif
     */
    Optional<Contrat> findByLogementAndStatut(Logement logement, StatutContrat statut);

    /**
     * Vérifie si un logement a un contrat actif
     * Utilisé pour la contrainte RG2
     */
    boolean existsByLogementAndStatut(Logement logement, StatutContrat statut);

    /**
     * Recherche les contrats qui expirent prochainement (date_fin dans les X jours)
     * Utilisé pour les alertes
     */
    @Query("SELECT c FROM Contrat c WHERE c.statut = 'Actif' AND c.dateFin BETWEEN :start AND :end")
    List<Contrat> findContratsExpirantProchainement(@Param("start") LocalDate start, @Param("end") LocalDate end);

    /**
     * Compte le nombre de contrats actifs
     * Utilisé pour le calcul des charges (nombre total de chambres occupées)
     */
    long countByStatut(StatutContrat statut);

    /**
     * Calcule le nombre total d'occupants des contrats actifs
     * Utilisé pour le calcul des charges (répartition de l'eau)
     */
    @Query("SELECT COALESCE(SUM(c.nombreOccupants), 0) FROM Contrat c WHERE c.statut = :statut")
    int sumNombreOccupantsByStatut(@Param("statut") StatutContrat statut);

    @Query("SELECT COUNT(c) FROM Contrat c WHERE c.statut = 'Actif' AND c.dateDebut <= :date AND (c.dateFin IS NULL OR c.dateFin >= :date)")
    long countByStatutActifAtDate(@Param("date") LocalDate date);
}