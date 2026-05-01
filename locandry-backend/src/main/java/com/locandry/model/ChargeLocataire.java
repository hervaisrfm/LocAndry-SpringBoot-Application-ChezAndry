package com.locandry.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "charge_locataire")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChargeLocataire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "contrat_id", nullable = false)
    private Contrat contrat;

    @Column(name = "mois", nullable = false)
    private Integer mois;

    @Column(name = "annee", nullable = false)
    private Integer annee;

    @Column(name = "montant_eau", nullable = false, precision = 10, scale = 2)
    private BigDecimal montantEau;

    @Column(name = "montant_elec", nullable = false, precision = 10, scale = 2)
    private BigDecimal montantElec;

    // Champ calculé automatiquement par la base de données : montant_eau + montant_elec
    @Column(name = "montant_total", insertable = false, updatable = false, precision = 10, scale = 2)
    private BigDecimal montantTotal;

    @CreationTimestamp
    @Column(name = "date_generation")
    private LocalDateTime dateGeneration;
}