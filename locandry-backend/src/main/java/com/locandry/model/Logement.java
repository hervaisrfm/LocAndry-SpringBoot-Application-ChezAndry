package com.locandry.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "logement")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Logement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero", nullable = false, unique = true, length = 20)
    private String numero;

    @Column(name = "type", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private TypeLogement type;

    @Column(name = "loyer_base", nullable = false, precision = 10, scale = 2)
    private BigDecimal loyerBase;

    @Column(name = "statut", length = 20)
    @Enumerated(EnumType.STRING)
    private StatutLogement statut = StatutLogement.Libre;

    @Column(name = "capacite_max", nullable = false)
    private Integer capaciteMax = 1;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Enum pour le type de logement
    public enum TypeLogement {
        Simple, Intermediaire, VIP
    }

    // Enum pour le statut du logement
    public enum StatutLogement {
        Libre, Occupé, En_travaux
    }
}