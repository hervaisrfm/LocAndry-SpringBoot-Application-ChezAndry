package com.locandry.mapper;

import com.locandry.dto.ProprietaireDTO;
import com.locandry.dto.ProprietaireInscriptionDTO;
import com.locandry.model.Proprietaire;
import org.springframework.stereotype.Component;

@Component
public class ProprietaireMapper {

    /**
     * Convertit une entité Proprietaire en DTO
     */
    public ProprietaireDTO toDTO(Proprietaire proprietaire) {
        if (proprietaire == null) {
            return null;
        }

        return new ProprietaireDTO(
            proprietaire.getId(),
            proprietaire.getEmail(),
            proprietaire.getNom(),
            proprietaire.getPrenom(),
            proprietaire.getTelephone(),
            proprietaire.getDateInscription()
        );
    }

    /**
     * Convertit un DTO d'inscription en entité Proprietaire
     * (Le mot de passe sera encodé par le service)
     */
    public Proprietaire toEntity(ProprietaireInscriptionDTO inscriptionDTO) {
        if (inscriptionDTO == null) {
            return null;
        }

        Proprietaire proprietaire = new Proprietaire();
        proprietaire.setEmail(inscriptionDTO.getEmail());
        proprietaire.setMotDePasse(inscriptionDTO.getMotDePasse()); // À encoder dans le service
        proprietaire.setNom(inscriptionDTO.getNom());
        proprietaire.setPrenom(inscriptionDTO.getPrenom());
        proprietaire.setTelephone(inscriptionDTO.getTelephone());

        return proprietaire;
    }

    /**
     * Met à jour une entité existante à partir d'un DTO
     */
    public void updateEntity(ProprietaireDTO dto, Proprietaire proprietaire) {
        if (dto == null || proprietaire == null) {
            return;
        }

        proprietaire.setEmail(dto.getEmail());
        proprietaire.setNom(dto.getNom());
        proprietaire.setPrenom(dto.getPrenom());
        proprietaire.setTelephone(dto.getTelephone());
    }
}