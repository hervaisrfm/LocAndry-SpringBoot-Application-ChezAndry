package com.locandry.service;

import com.locandry.model.Contrat;
import com.locandry.model.Paiement;
import com.locandry.model.Paiement.StatutPaiement;
import com.locandry.repository.PaiementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EcheanceService {

    private final PaiementRepository paiementRepository;

    /**
     * Génère les échéances mensuelles pour un contrat
     * @param contrat Le contrat
     * @param dateDebut Date de début du contrat
     * @param dateFin Date de fin du contrat (peut être null)
     */
    @Transactional
    public List<Paiement> genererEcheances(Contrat contrat, LocalDate dateDebut, LocalDate dateFin) {
        List<Paiement> echeances = new ArrayList<>();
        
        YearMonth start = YearMonth.from(dateDebut);
        YearMonth end = dateFin != null ? YearMonth.from(dateFin) : YearMonth.now().plusYears(1);
        
        YearMonth current = start;
        boolean premierMois = true;
        
        while (!current.isAfter(end)) {
            // Vérifier si un paiement n'existe pas déjà
            if (!paiementRepository.existsByContratAndMoisAndAnnee(contrat, current.getMonthValue(), current.getYear())) {
                Paiement echeance = new Paiement();
                echeance.setContrat(contrat);
                echeance.setMois(current.getMonthValue());
                echeance.setAnnee(current.getYear());
                
                // Appliquer le prorata pour le premier mois si nécessaire
                if (premierMois && contrat.getMontantLoyerPremierMois() != null) {
                    echeance.setMontant(contrat.getMontantLoyerPremierMois());
                } else {
                    echeance.setMontant(contrat.getMontantLoyer());
                }
                
                echeance.setDatePaiement(null); // Non payé
                echeance.setModePaiement(null);
                echeance.setStatut(StatutPaiement.Impayé);
                echeance.setReference(null);
                
                echeances.add(paiementRepository.save(echeance));
            }
            
            premierMois = false;
            current = current.plusMonths(1);
        }
        
        return echeances;
    }
}