package com.locandry.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "recu_pdf")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecuPdf {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "paiement_id", nullable = false)
    private Paiement paiement;

    @Column(name = "chemin_fichier", nullable = false, length = 255)
    private String cheminFichier;

    @CreationTimestamp
    @Column(name = "date_generation")
    private LocalDateTime dateGeneration;

    @Column(name = "email_envoye")
    private Boolean emailEnvoye = false;

    @Column(name = "date_envoi")
    private LocalDateTime dateEnvoi;
}