package com.locandry.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "facture_jirama")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FactureJirama {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "mois", nullable = false)
    private Integer mois;

    @Column(name = "annee", nullable = false)
    private Integer annee;

    @Column(name = "montant_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal montantTotal;

    @Column(name = "montant_eau", insertable = false, updatable = false, precision = 10, scale = 2)
    private BigDecimal montantEau;

    @Column(name = "montant_elec", insertable = false, updatable = false, precision = 10, scale = 2)
    private BigDecimal montantElec;

    @Column(name = "date_facture", nullable = false)
    private LocalDate dateFacture;

    @Column(name = "numero_facture", length = 50, unique = true)
    private String numeroFacture;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;
}