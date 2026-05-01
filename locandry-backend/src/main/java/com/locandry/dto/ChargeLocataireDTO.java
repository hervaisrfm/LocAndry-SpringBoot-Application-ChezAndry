package com.locandry.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChargeLocataireDTO {

    private Long id;

    @NotNull(message = "L'ID du contrat est obligatoire")
    private Long contratId;

    private String locataireNom;  // Pour l'affichage
    private String locatairePrenom;  // Pour l'affichage
    private String logementNumero;  // Pour l'affichage

    @NotNull(message = "Le mois est obligatoire")
    @Min(value = 1, message = "Le mois doit être entre 1 et 12")
    private Integer mois;

    @NotNull(message = "L'année est obligatoire")
    @Min(value = 2000, message = "L'année doit être valide")
    private Integer annee;

    @NotNull(message = "Le montant d'eau est obligatoire")
    @Min(value = 0, message = "Le montant d'eau doit être positif")
    private BigDecimal montantEau;

    @NotNull(message = "Le montant d'électricité est obligatoire")
    @Min(value = 0, message = "Le montant d'électricité doit être positif")
    private BigDecimal montantElec;

    private BigDecimal montantTotal;  // Calculé automatiquement (montantEau + montantElec)

    private LocalDateTime dateGeneration;
}