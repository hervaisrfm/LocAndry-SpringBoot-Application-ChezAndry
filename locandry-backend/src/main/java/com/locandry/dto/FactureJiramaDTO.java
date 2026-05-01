package com.locandry.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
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
public class FactureJiramaDTO {

    private Long id;

    @NotNull(message = "Le mois est obligatoire")
    @Min(value = 1, message = "Le mois doit être entre 1 et 12")
    private Integer mois;

    @NotNull(message = "L'année est obligatoire")
    @Min(value = 2000, message = "L'année doit être valide")
    private Integer annee;

    @NotNull(message = "Le montant total est obligatoire")
    @Min(value = 0, message = "Le montant total doit être positif")
    private BigDecimal montantTotal;

    private BigDecimal montantEau;  // Calculé automatiquement (montantTotal / 3)

    private BigDecimal montantElec;  // Calculé automatiquement (montantTotal * 2 / 3)

    @NotNull(message = "La date de facture est obligatoire")
    private LocalDate dateFacture;

    @NotBlank(message = "Le numéro de facture est obligatoire")
    private String numeroFacture;

    private LocalDateTime createdAt;
}