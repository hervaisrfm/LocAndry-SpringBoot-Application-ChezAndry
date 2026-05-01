package com.locandry.mapper;

import com.locandry.dto.LocataireDTO;
import com.locandry.model.Locataire;
import org.springframework.stereotype.Component;

@Component
public class LocataireMapper {

    /**
     * Convertit une entité Locataire en DTO
     */
    public LocataireDTO toDTO(Locataire locataire) {
        if (locataire == null) {
            return null;
        }

        return new LocataireDTO(
            locataire.getId(),
            locataire.getNom(),
            locataire.getPrenom(),
            locataire.getTelephone(),
            locataire.getEmail(),
            locataire.getAdresse(),
            locataire.getDateCreation()
        );
    }

    /**
     * Convertit un DTO en entité Locataire
     */
    public Locataire toEntity(LocataireDTO dto) {
        if (dto == null) {
            return null;
        }

        Locataire locataire = new Locataire();
        locataire.setNom(dto.getNom());
        locataire.setPrenom(dto.getPrenom());
        locataire.setTelephone(dto.getTelephone());
        locataire.setEmail(dto.getEmail());
        locataire.setAdresse(dto.getAdresse());

        return locataire;
    }

    /**
     * Met à jour une entité existante à partir d'un DTO
     */
    public void updateEntity(LocataireDTO dto, Locataire locataire) {
        if (dto == null || locataire == null) {
            return;
        }

        if (dto.getNom() != null) {
            locataire.setNom(dto.getNom());
        }
        if (dto.getPrenom() != null) {
            locataire.setPrenom(dto.getPrenom());
        }
        if (dto.getTelephone() != null) {
            locataire.setTelephone(dto.getTelephone());
        }
        if (dto.getEmail() != null) {
            locataire.setEmail(dto.getEmail());
        }
        if (dto.getAdresse() != null) {
            locataire.setAdresse(dto.getAdresse());
        }
    }
}