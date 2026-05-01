package com.locandry.repository;

import com.locandry.model.Logement;
import com.locandry.model.Logement.StatutLogement;
import com.locandry.model.Logement.TypeLogement;
import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.data.jpa.repository.Query;
//import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LogementRepository extends JpaRepository<Logement, Long> {

    /**
     * Recherche un logement par son numéro
     */
    Optional<Logement> findByNumero(String numero);

    /**
     * Recherche des logements par statut (Libre, Occupé, En_travaux)
     */
    List<Logement> findByStatut(StatutLogement statut);

    /**
     * Recherche des logements par type (Simple, Intermediaire, VIP)
     */
    List<Logement> findByType(TypeLogement type);

    /**
     * Recherche des logements par statut et type
     */
    List<Logement> findByStatutAndType(StatutLogement statut, TypeLogement type);

    /**
     * Compte le nombre de logements par statut
     * Utilisé pour le tableau de bord
     */
    long countByStatut(StatutLogement statut);

    /**
     * Vérifie si un numéro de logement existe déjà
     */
    boolean existsByNumero(String numero);
}