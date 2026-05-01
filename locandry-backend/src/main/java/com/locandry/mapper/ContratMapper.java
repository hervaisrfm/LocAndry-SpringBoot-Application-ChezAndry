package com.locandry.mapper;

import com.locandry.dto.ContratDTO;
import com.locandry.model.Contrat;
import com.locandry.model.Contrat.StatutContrat;
import com.locandry.model.Locataire;
import com.locandry.model.Logement;
import org.springframework.stereotype.Component;

@Component
public class ContratMapper {

    /**
     * Convertit une entité Contrat en DTO
     */
    public ContratDTO toDTO(Contrat contrat) {
        if (contrat == null) {
            return null;
        }

        ContratDTO dto = new ContratDTO();
        dto.setId(contrat.getId());
        
        // Informations du locataire
        if (contrat.getLocataire() != null) {
            dto.setLocataireId(contrat.getLocataire().getId());
            dto.setLocataireNom(contrat.getLocataire().getNom());
            dto.setLocatairePrenom(contrat.getLocataire().getPrenom());
        }
        
        // Informations du logement
        if (contrat.getLogement() != null) {
            dto.setLogementId(contrat.getLogement().getId());
            dto.setLogementNumero(contrat.getLogement().getNumero());
            dto.setLogementType(contrat.getLogement().getType() != null ? 
                contrat.getLogement().getType().name() : null);
        }
        
        dto.setDateDebut(contrat.getDateDebut());
        dto.setDateFin(contrat.getDateFin());
        dto.setMontantLoyer(contrat.getMontantLoyer());
        dto.setNombreOccupants(contrat.getNombreOccupants());
        dto.setEtatLieuxEntree(contrat.getEtatLieuxEntree());
        dto.setEtatLieuxSortie(contrat.getEtatLieuxSortie());
        dto.setStatut(contrat.getStatut() != null ? contrat.getStatut().name() : null);
        dto.setCreatedAt(contrat.getCreatedAt());

        return dto;
    }

    /**
     * Convertit un DTO en entité Contrat
     * Note: Les relations Locataire et Logement doivent être définies par le service
     */
    public Contrat toEntity(ContratDTO dto, Locataire locataire, Logement logement) {
        if (dto == null) {
            return null;
        }

        Contrat contrat = new Contrat();
        contrat.setLocataire(locataire);
        contrat.setLogement(logement);
        contrat.setDateDebut(dto.getDateDebut());
        contrat.setDateFin(dto.getDateFin());
        contrat.setMontantLoyer(dto.getMontantLoyer());
        contrat.setNombreOccupants(dto.getNombreOccupants() != null ? dto.getNombreOccupants() : 1);
        contrat.setEtatLieuxEntree(dto.getEtatLieuxEntree());
        contrat.setEtatLieuxSortie(dto.getEtatLieuxSortie());
        
        if (dto.getStatut() != null) {
            contrat.setStatut(StatutContrat.valueOf(dto.getStatut()));
        } else {
            contrat.setStatut(StatutContrat.Actif);
        }

        return contrat;
    }

    /**
     * Met à jour une entité existante à partir d'un DTO
     */
    public void updateEntity(ContratDTO dto, Contrat contrat) {
        if (dto == null || contrat == null) {
            return;
        }

        if (dto.getDateDebut() != null) {
            contrat.setDateDebut(dto.getDateDebut());
        }
        if (dto.getDateFin() != null) {
            contrat.setDateFin(dto.getDateFin());
        }
        if (dto.getMontantLoyer() != null) {
            contrat.setMontantLoyer(dto.getMontantLoyer());
        }
        if (dto.getNombreOccupants() != null) {
            contrat.setNombreOccupants(dto.getNombreOccupants());
        }
        if (dto.getEtatLieuxEntree() != null) {
            contrat.setEtatLieuxEntree(dto.getEtatLieuxEntree());
        }
        if (dto.getEtatLieuxSortie() != null) {
            contrat.setEtatLieuxSortie(dto.getEtatLieuxSortie());
        }
        if (dto.getStatut() != null) {
            contrat.setStatut(StatutContrat.valueOf(dto.getStatut()));
        }
    }
}