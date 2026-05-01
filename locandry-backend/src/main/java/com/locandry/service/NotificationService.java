package com.locandry.service;

import com.locandry.model.Contrat;
import com.locandry.model.Notification;
import com.locandry.model.Notification.TypeNotification;
import com.locandry.model.Paiement;
import com.locandry.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;

    /**
     * Crée une notification pour un paiement impayé
     */
    @Transactional
    public void notifierImpaye(Paiement paiement) {
        Contrat contrat = paiement.getContrat();
        String message = String.format("Loyer impayé pour le mois %d/%d - Logement %s - Locataire %s %s",
            paiement.getMois(),
            paiement.getAnnee(),
            contrat.getLogement().getNumero(),
            contrat.getLocataire().getPrenom(),
            contrat.getLocataire().getNom()
        );
        
        Notification notification = new Notification();
        notification.setContrat(contrat);
        notification.setType(TypeNotification.Paiement_rappel);
        notification.setMessage(message);
        notification.setEstLu(false);
        
        notificationRepository.save(notification);
    }

    /**
     * Crée une notification pour un paiement confirmé
     */
    @Transactional
    public void notifierPaiementConfirme(Paiement paiement) {
        Contrat contrat = paiement.getContrat();
        String message = String.format("Paiement de loyer confirmé pour le mois %d/%d - Montant: %,.0f Ariary",
            paiement.getMois(),
            paiement.getAnnee(),
            paiement.getMontant()
        );
        
        Notification notification = new Notification();
        notification.setContrat(contrat);
        notification.setType(TypeNotification.Paiement_confirmation);
        notification.setMessage(message);
        notification.setEstLu(false);
        
        notificationRepository.save(notification);
    }

    /**
     * Crée une notification pour une facture générée
     */
    @Transactional
    public void notifierFactureGeneree(int mois, int annee) {
        String message = String.format("Facture JIRAMA générée pour le mois %d/%d", mois, annee);
        
        Notification notification = new Notification();
        notification.setContrat(null);
        notification.setType(TypeNotification.Facture_generee);
        notification.setMessage(message);
        notification.setEstLu(false);
        
        notificationRepository.save(notification);
    }

    /**
     * Récupère toutes les notifications non lues
     */
    public List<Notification> getNotificationsNonLues() {
        return notificationRepository.findByEstLuFalse();
    }

    /**
     * Marque une notification comme lue
     */
    @Transactional
    public void marquerCommeLue(Long id) {
        Notification notification = notificationRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Notification non trouvée"));
        notification.setEstLu(true);
        notificationRepository.save(notification);
    }

    /**
     * Marque toutes les notifications comme lues
     */
    @Transactional
    public void marquerToutesCommeLues() {
        notificationRepository.markAllAsRead();
    }
}