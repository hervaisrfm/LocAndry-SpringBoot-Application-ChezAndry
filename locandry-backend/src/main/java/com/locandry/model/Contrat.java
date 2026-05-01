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
@Table(name = "contrat")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Contrat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "locataire_id", nullable = false)
    private Locataire locataire;

    @ManyToOne
    @JoinColumn(name = "logement_id", nullable = false)
    private Logement logement;

    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    @Column(name = "date_fin")
    private LocalDate dateFin;

    @Column(name = "montant_loyer", nullable = false, precision = 10, scale = 2)
    private BigDecimal montantLoyer;

    @Column(name = "nombre_occupants", nullable = false)
    private Integer nombreOccupants = 1;

    @Column(name = "etat_lieux_entree", columnDefinition = "TEXT")
    private String etatLieuxEntree;

    @Column(name = "etat_lieux_sortie", columnDefinition = "TEXT")
    private String etatLieuxSortie;

    @Column(name = "statut", length = 20)
    @Enumerated(EnumType.STRING)
    private StatutContrat statut = StatutContrat.Actif;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "montant_loyer_premier_mois", precision = 10, scale = 2)
    private BigDecimal montantLoyerPremierMois;

    // Enum pour le statut du contrat
    public enum StatutContrat {
        Actif, Terminé, Résilié
    }
}