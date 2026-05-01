package com.locandry.repository;

import com.locandry.model.Contrat;
import com.locandry.model.Notification;
import com.locandry.model.Notification.TypeNotification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    /**
     * Recherche les notifications non lues
     * Utilisé pour afficher le badge de notification dans le header
     */
    List<Notification> findByEstLuFalse();

    /**
     * Recherche les notifications d'un contrat spécifique
     */
    List<Notification> findByContrat(Contrat contrat);

    /**
     * Recherche les notifications par type
     */
    List<Notification> findByType(TypeNotification type);

    /**
     * Recherche les notifications non lues d'un contrat
     */
    List<Notification> findByContratAndEstLuFalse(Contrat contrat);

    /**
     * Recherche les notifications par type et statut de lecture
     */
    List<Notification> findByTypeAndEstLuFalse(TypeNotification type);

    /**
     * Compte le nombre de notifications non lues
     * Utilisé pour le badge du panneau de notification
     */
    long countByEstLuFalse();

    /**
     * Marque toutes les notifications comme lues
     */
    @Modifying
    @Transactional
    @Query("UPDATE Notification n SET n.estLu = true WHERE n.estLu = false")
    void markAllAsRead();

    /**
     * Marque les notifications d'un contrat comme lues
     */
    @Modifying
    @Transactional
    @Query("UPDATE Notification n SET n.estLu = true WHERE n.contrat = :contrat AND n.estLu = false")
    void markAsReadByContrat(@Param("contrat") Contrat contrat);

    /**
     * Supprime les notifications plus anciennes qu'une date donnée
     * Utilisé pour la maintenance
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM Notification n WHERE n.dateCreation < :date")
    void deleteOldNotifications(@Param("date") java.time.LocalDateTime date);
}