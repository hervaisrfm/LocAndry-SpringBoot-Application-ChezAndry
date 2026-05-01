package com.locandry.service;

import com.locandry.dto.DashboardDTO;
import com.locandry.model.Contrat.StatutContrat;
import com.locandry.model.Logement.StatutLogement;
import com.locandry.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private final LocataireRepository locataireRepository;
    private final LogementRepository logementRepository;
    private final ContratRepository contratRepository;
    private final PaiementRepository paiementRepository;
    private final ChargeLocataireRepository chargeLocataireRepository;

    /**
     * Récupère tous les indicateurs pour le tableau de bord
     */
    public DashboardDTO getDashboardData() {
        LocalDate now = LocalDate.now();
        int moisCourant = now.getMonthValue();
        int anneeCourante = now.getYear();
        int moisPrecedent = moisCourant == 1 ? 12 : moisCourant - 1;
        int anneePrecedente = moisCourant == 1 ? anneeCourante - 1 : anneeCourante;

        // Indicateurs clés
        Long totalLocataires = locataireRepository.count();
        Long totalLogements = logementRepository.count();
        Long logementsOccupes = logementRepository.countByStatut(StatutLogement.Occupé);
        
        // Taux d'occupation
        BigDecimal tauxOccupation = BigDecimal.ZERO;
        if (totalLogements > 0) {
            tauxOccupation = BigDecimal.valueOf(logementsOccupes)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(totalLogements), 2, RoundingMode.HALF_UP);
        }
        
        // Total loyers encaissés du mois
        Double loyersEncaisses = paiementRepository.sumMontantPayeByMoisAnnee(moisCourant, anneeCourante);
        BigDecimal totalLoyersEncaisses = loyersEncaisses != null ? BigDecimal.valueOf(loyersEncaisses) : BigDecimal.ZERO;
        
        // Loyers du mois précédent (pour évolution)
        Double loyersMoisPrecedent = paiementRepository.sumMontantPayeByMoisAnnee(moisPrecedent, anneePrecedente);
        BigDecimal evolutionLoyersMoisPrecedent = loyersMoisPrecedent != null ? BigDecimal.valueOf(loyersMoisPrecedent) : BigDecimal.ZERO;
        
        // Total impayés du mois
        Long totalImpayes = (long) paiementRepository.findImpayesByMoisAnnee(moisCourant, anneeCourante).size();
        
        // Alertes impayés
        Long alertesImpayes = totalImpayes;
        
        // Contrats expirant dans les 30 jours
        LocalDate debut = LocalDate.now();
        LocalDate fin = debut.plusDays(30);
        Long alertesContratsExpirant = (long) contratRepository.findContratsExpirantProchainement(debut, fin).size();
        
        // Charges totales du mois
        Double chargesTotales = chargeLocataireRepository.sumMontantTotalByMoisAnnee(moisCourant, anneeCourante);
        BigDecimal chargesMensuelles = chargesTotales != null ? BigDecimal.valueOf(chargesTotales) : BigDecimal.ZERO;
        
        // NOUVEAU : Détails des charges (eau et électricité)
        Double chargesEau = chargeLocataireRepository.sumMontantEauByMoisAnnee(moisCourant, anneeCourante);
        BigDecimal chargesEauMensuelles = chargesEau != null ? BigDecimal.valueOf(chargesEau) : BigDecimal.ZERO;
        
        Double chargesElec = chargeLocataireRepository.sumMontantElecByMoisAnnee(moisCourant, anneeCourante);
        BigDecimal chargesElecMensuelles = chargesElec != null ? BigDecimal.valueOf(chargesElec) : BigDecimal.ZERO;
        
        // Taux de recouvrement (loyers encaissés / loyers dus)
        BigDecimal totalLoyersDus = calculerTotalLoyersDus();
        BigDecimal tauxRecouvrement = BigDecimal.ZERO;
        if (totalLoyersDus.compareTo(BigDecimal.ZERO) > 0) {
            tauxRecouvrement = totalLoyersEncaisses
                .multiply(BigDecimal.valueOf(100))
                .divide(totalLoyersDus, 2, RoundingMode.HALF_UP);
        }

        return DashboardDTO.builder()
            .annee(anneeCourante)
            .mois(moisCourant)
            .totalLocataires(totalLocataires)
            .totalLogements(totalLogements)
            .logementsOccupes(logementsOccupes)
            .totalLoyersEncaisses(totalLoyersEncaisses)
            .totalImpayes(totalImpayes)
            .tauxOccupation(tauxOccupation)
            .chargesTotales(chargesMensuelles)
            .chargesEau(chargesEauMensuelles)      // NOUVEAU
            .chargesElec(chargesElecMensuelles)    // NOUVEAU
            .alertesImpayes(alertesImpayes)
            .alertesContratsExpirant(alertesContratsExpirant)
            .evolutionLoyersMoisPrecedent(evolutionLoyersMoisPrecedent)
            .tauxRecouvrement(tauxRecouvrement)
            .build();
    }

    /**
     * Calcule le total des loyers dus pour le mois courant
     * (Somme des loyers des contrats actifs)
     */
    private BigDecimal calculerTotalLoyersDus() {
        List<com.locandry.model.Contrat> contratsActifs = contratRepository.findByStatut(StatutContrat.Actif);
        
        return contratsActifs.stream()
            .map(contrat -> contrat.getMontantLoyer())
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Récupère le taux d'occupation uniquement
     */
    public BigDecimal getTauxOccupation() {
        long totalLogements = logementRepository.count();
        long logementsOccupes = logementRepository.countByStatut(StatutLogement.Occupé);
        
        if (totalLogements == 0) {
            return BigDecimal.ZERO;
        }
        
        return BigDecimal.valueOf(logementsOccupes)
            .multiply(BigDecimal.valueOf(100))
            .divide(BigDecimal.valueOf(totalLogements), 2, RoundingMode.HALF_UP);
    }

    /**
     * Récupère le nombre d'impayés du mois
     */
    public Long getNombreImpayes() {
        LocalDate now = LocalDate.now();
        return (long) paiementRepository.findImpayesByMoisAnnee(now.getMonthValue(), now.getYear()).size();
    }

    /**
     * Récupère le total des loyers du mois
     */
    public BigDecimal getTotalLoyersMois() {
        LocalDate now = LocalDate.now();
        Double total = paiementRepository.sumMontantPayeByMoisAnnee(now.getMonthValue(), now.getYear());
        return total != null ? BigDecimal.valueOf(total) : BigDecimal.ZERO;
    }

    /**
     * Récupère le total des charges du mois
     */
    public BigDecimal getTotalChargesMois() {
        LocalDate now = LocalDate.now();
        Double total = chargeLocataireRepository.sumMontantTotalByMoisAnnee(now.getMonthValue(), now.getYear());
        return total != null ? BigDecimal.valueOf(total) : BigDecimal.ZERO;
    }
}