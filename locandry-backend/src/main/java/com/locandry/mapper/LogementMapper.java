package com.locandry.mapper;

import com.locandry.dto.LogementDTO;
import com.locandry.model.Logement;
import com.locandry.model.Logement.StatutLogement;
import com.locandry.model.Logement.TypeLogement;
import org.springframework.stereotype.Component;

@Component
public class LogementMapper {

    /**
     * Convertit une entité Logement en DTO
     */
    public LogementDTO toDTO(Logement logement) {
        if (logement == null) {
            return null;
        }

        return new LogementDTO(
            logement.getId(),
            logement.getNumero(),
            logement.getType() != null ? logement.getType().name() : null,
            logement.getLoyerBase(),
            logement.getStatut() != null ? logement.getStatut().name() : null,
            logement.getCapaciteMax(),
            logement.getDescription(),
            logement.getCreatedAt(),
            logement.getUpdatedAt()
        );
    }

    /**
     * Convertit un DTO en entité Logement
     */
    public Logement toEntity(LogementDTO dto) {
        if (dto == null) {
            return null;
        }

        Logement logement = new Logement();
        logement.setNumero(dto.getNumero());
        
        if (dto.getType() != null) {
            logement.setType(TypeLogement.valueOf(dto.getType()));
        }
        
        logement.setLoyerBase(dto.getLoyerBase());
        
        if (dto.getStatut() != null) {
            logement.setStatut(StatutLogement.valueOf(dto.getStatut()));
        } else {
            logement.setStatut(StatutLogement.Libre);
        }
        
        logement.setCapaciteMax(dto.getCapaciteMax());
        logement.setDescription(dto.getDescription());

        return logement;
    }

    /**
     * Met à jour une entité existante à partir d'un DTO
     */
    public void updateEntity(LogementDTO dto, Logement logement) {
        if (dto == null || logement == null) {
            return;
        }

        if (dto.getNumero() != null) {
            logement.setNumero(dto.getNumero());
        }
        if (dto.getType() != null) {
            logement.setType(TypeLogement.valueOf(dto.getType()));
        }
        if (dto.getLoyerBase() != null) {
            logement.setLoyerBase(dto.getLoyerBase());
        }
        if (dto.getStatut() != null) {
            logement.setStatut(StatutLogement.valueOf(dto.getStatut()));
        }
        if (dto.getCapaciteMax() != null) {
            logement.setCapaciteMax(dto.getCapaciteMax());
        }
        if (dto.getDescription() != null) {
            logement.setDescription(dto.getDescription());
        }
    }
}