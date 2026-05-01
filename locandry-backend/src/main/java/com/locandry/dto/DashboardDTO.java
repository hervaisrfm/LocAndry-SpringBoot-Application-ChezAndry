package com.locandry.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardDTO {

    // Indicateurs clés
    private Integer annee;
    private Integer mois;

    private Long totalLocataires;
    private Long totalLogements;
    private Long logementsOccupes;
    private BigDecimal totalLoyersEncaisses;
    private Long totalImpayes;

    // Taux d'occupation (calculé en pourcentage)
    private BigDecimal tauxOccupation;

    // Charges totales du mois
    private BigDecimal chargesTotales;

    //Détails des charges
    private BigDecimal chargesEau;
    private BigDecimal chargesElec;
    
    // Alertes
    private Long alertesImpayes;
    private Long alertesContratsExpirant;

    // Pour les graphiques
    private BigDecimal evolutionLoyersMoisPrecedent;
    private BigDecimal tauxRecouvrement;
}