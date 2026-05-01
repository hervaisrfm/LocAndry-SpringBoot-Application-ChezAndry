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
public class ContratDTO {

    private Long id;

    @NotNull(message = "L'ID du locataire est obligatoire")
    private Long locataireId;

    private String locataireNom;  // Pour l'affichage
    private String locatairePrenom;  // Pour l'affichage

    @NotNull(message = "L'ID du logement est obligatoire")
    private Long logementId;

    private String logementNumero;  // Pour l'affichage
    private String logementType;  // Pour l'affichage

    @NotNull(message = "La date de début est obligatoire")
    private LocalDate dateDebut;

    private LocalDate dateFin;

    @NotNull(message = "Le montant du loyer est obligatoire")
    @Min(value = 0, message = "Le montant du loyer doit être positif")
    private BigDecimal montantLoyer;

    @NotNull(message = "Le nombre d'occupants est obligatoire")
    @Min(value = 1, message = "Le nombre d'occupants doit être au moins 1")
    private Integer nombreOccupants;

    private String etatLieuxEntree;
    private String etatLieuxSortie;

    private String statut;  // Actif, Terminé, Résilié

    private LocalDateTime createdAt;
}