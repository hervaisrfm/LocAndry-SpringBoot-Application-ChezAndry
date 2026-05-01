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
@Table(name = "paiement")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Paiement {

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

    @Column(name = "montant", nullable = false, precision = 10, scale = 2)
    private BigDecimal montant;

    @Column(name = "date_paiement", nullable = false)
    private LocalDate datePaiement;

    @Column(name = "mode_paiement", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private ModePaiement modePaiement;

    @Column(name = "statut", length = 20)
    @Enumerated(EnumType.STRING)
    private StatutPaiement statut = StatutPaiement.Payé;

    @Column(name = "reference", length = 100)
    private String reference;

    @CreationTimestamp
    @Column(name = "date_creation")
    private LocalDateTime dateCreation;

    // Enum pour le mode de paiement
    public enum ModePaiement {
        Mobile_money, Espèce
    }

    // Enum pour le statut du paiement
    public enum StatutPaiement {
        Payé, En_retard, Impayé
    }
}