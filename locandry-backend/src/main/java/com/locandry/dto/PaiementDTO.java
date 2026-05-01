package com.locandry.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaiementDTO {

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

    @NotNull(message = "Le montant est obligatoire")
    @Min(value = 0, message = "Le montant doit être positif")
    private BigDecimal montant;

    @NotNull(message = "La date de paiement est obligatoire")
    private LocalDate datePaiement;

    @NotNull(message = "Le mode de paiement est obligatoire")
    private String modePaiement;  // Mobile_money, Espèce

    private String statut;  // Payé, En_retard, Impayé

    private String reference;

    private LocalDateTime dateCreation;
}