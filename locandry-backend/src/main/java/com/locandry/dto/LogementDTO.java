package com.locandry.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LogementDTO {

    private Long id;

    @NotBlank(message = "Le numéro du logement est obligatoire")
    private String numero;

    @NotBlank(message = "Le type du logement est obligatoire")
    private String type;  // Simple, Intermediaire, VIP

    @NotNull(message = "Le loyer de base est obligatoire")
    @Min(value = 0, message = "Le loyer de base doit être positif")
    private BigDecimal loyerBase;

    private String statut;  // Libre, Occupé, En_travaux

    @NotNull(message = "La capacité maximale est obligatoire")
    @Min(value = 1, message = "La capacité maximale doit être au moins 1")
    private Integer capaciteMax;

    private String description;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}