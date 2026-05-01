package com.locandry.service;

import com.locandry.repository.PaiementRepository;
import com.locandry.repository.LogementRepository;
import com.locandry.repository.ContratRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class StatistiqueService {

    private final PaiementRepository paiementRepository;
    private final LogementRepository logementRepository;
    private final ContratRepository contratRepository;

    /**
     * Évolution des loyers sur les 6 derniers mois
     */
    public List<Map<String, Object>> getEvolutionLoyers() {
        List<Map<String, Object>> result = new ArrayList<>();
        LocalDate now = LocalDate.now();
        
        for (int i = 5; i >= 0; i--) {
            LocalDate date = now.minusMonths(i);
            int mois = date.getMonthValue();
            int annee = date.getYear();
            
            Double total = paiementRepository.sumMontantPayeByMoisAnnee(mois, annee);
            BigDecimal montant = total != null ? BigDecimal.valueOf(total) : BigDecimal.ZERO;
            
            Map<String, Object> point = new HashMap<>();
            point.put("mois", getMoisNom(mois));
            point.put("annee", annee);
            point.put("montant", montant);
            result.add(point);
        }
        
        return result;
    }

    /**
     * Évolution du taux d'occupation sur les 6 derniers mois
     */
    public List<Map<String, Object>> getEvolutionOccupation() {
        List<Map<String, Object>> result = new ArrayList<>();
        long totalLogements = logementRepository.count();
        
        if (totalLogements == 0) {
            return result;
        }
        
        LocalDate now = LocalDate.now();
        
        for (int i = 5; i >= 0; i--) {
            LocalDate date = now.minusMonths(i);
            
            // Compter les contrats actifs à cette date
            long logementsOccupes = contratRepository.countByStatutActifAtDate(date);
            double taux = (double) logementsOccupes / totalLogements * 100;
            
            Map<String, Object> point = new HashMap<>();
            point.put("mois", getMoisNom(date.getMonthValue()));
            point.put("annee", date.getYear());
            point.put("taux", Math.round(taux * 100) / 100.0);
            result.add(point);
        }
        
        return result;
    }

    /**
     * Répartition des paiements (Payé, En retard, Impayé)
     */
    public Map<String, Object> getRepartitionPaiements() {
        LocalDate now = LocalDate.now();
        int mois = now.getMonthValue();
        int annee = now.getYear();
        
        List<com.locandry.model.Paiement> paiements = paiementRepository.findAll();
        
        long payes = paiements.stream()
            .filter(p -> p.getStatut().name().equals("Payé"))
            .count();
        long enRetard = paiements.stream()
            .filter(p -> p.getStatut().name().equals("En_retard"))
            .count();
        long impayes = paiements.stream()
            .filter(p -> p.getStatut().name().equals("Impayé"))
            .count();
        
        Map<String, Object> result = new HashMap<>();
        result.put("payes", payes);
        result.put("en_retard", enRetard);
        result.put("impayes", impayes);
        
        return result;
    }

    /**
     * Impayés par mois
     */
    public List<Map<String, Object>> getImpayesParMois() {
        List<Map<String, Object>> result = new ArrayList<>();
        LocalDate now = LocalDate.now();
        
        for (int i = 5; i >= 0; i--) {
            LocalDate date = now.minusMonths(i);
            int mois = date.getMonthValue();
            int annee = date.getYear();
            
            long impayes = paiementRepository.findImpayesByMoisAnnee(mois, annee).size();
            
            Map<String, Object> point = new HashMap<>();
            point.put("mois", getMoisNom(mois));
            point.put("annee", annee);
            point.put("impayes", impayes);
            result.add(point);
        }
        
        return result;
    }

    private String getMoisNom(int mois) {
        String[] noms = {"Jan", "Fév", "Mar", "Avr", "Mai", "Juin", 
                         "Juil", "Aoû", "Sep", "Oct", "Nov", "Déc"};
        return noms[mois - 1];
    }
}