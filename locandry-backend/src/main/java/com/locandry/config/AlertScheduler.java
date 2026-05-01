package com.locandry.config;

import com.locandry.model.Paiement;
import com.locandry.repository.PaiementRepository;
import com.locandry.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@EnableScheduling
@RequiredArgsConstructor
public class AlertScheduler {

    private final PaiementRepository paiementRepository;
    private final EmailService emailService;

    /**
     * Vérifie chaque jour à 8h00 les paiements en retard
     */
    @Scheduled(cron = "0 0 8 * * ?")
    public void verifierPaiementsEnRetard() {
        LocalDate now = LocalDate.now();
        int mois = now.getMonthValue();
        int annee = now.getYear();
        
        // Récupérer les paiements en retard du mois
        List<Paiement> retards = paiementRepository.findRetardsByMoisAnnee(mois, annee);
        
        for (Paiement paiement : retards) {
            emailService.envoyerAlerteRetard(paiement);
            System.out.println("Alerte retard envoyée pour le paiement ID: " + paiement.getId() + 
                               " - Locataire: " + paiement.getContrat().getLocataire().getEmail());
        }
    }
}