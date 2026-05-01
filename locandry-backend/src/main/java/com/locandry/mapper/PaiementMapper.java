package com.locandry.mapper;

import com.locandry.dto.PaiementDTO;
import com.locandry.model.Contrat;
import com.locandry.model.Paiement;
import com.locandry.model.Paiement.ModePaiement;
import com.locandry.model.Paiement.StatutPaiement;
import org.springframework.stereotype.Component;

@Component
public class PaiementMapper {

    /**
     * Convertit une entité Paiement en DTO
     */
    public PaiementDTO toDTO(Paiement paiement) {
        if (paiement == null) {
            return null;
        }

        PaiementDTO dto = new PaiementDTO();
        dto.setId(paiement.getId());
        
        // Informations du contrat et du locataire
        if (paiement.getContrat() != null) {
            dto.setContratId(paiement.getContrat().getId());
            
            if (paiement.getContrat().getLocataire() != null) {
                dto.setLocataireNom(paiement.getContrat().getLocataire().getNom());
                dto.setLocatairePrenom(paiement.getContrat().getLocataire().getPrenom());
            }
            
            if (paiement.getContrat().getLogement() != null) {
                dto.setLogementNumero(paiement.getContrat().getLogement().getNumero());
            }
        }
        
        dto.setMois(paiement.getMois());
        dto.setAnnee(paiement.getAnnee());
        dto.setMontant(paiement.getMontant());
        dto.setDatePaiement(paiement.getDatePaiement());
        dto.setModePaiement(paiement.getModePaiement() != null ? 
            paiement.getModePaiement().name() : null);
        dto.setStatut(paiement.getStatut() != null ? 
            paiement.getStatut().name() : null);
        dto.setReference(paiement.getReference());
        dto.setDateCreation(paiement.getDateCreation());

        return dto;
    }

    /**
     * Convertit un DTO en entité Paiement
     * Note: La relation Contrat doit être définie par le service
     */
    public Paiement toEntity(PaiementDTO dto, Contrat contrat) {
        if (dto == null) {
            return null;
        }

        Paiement paiement = new Paiement();
        paiement.setContrat(contrat);
        paiement.setMois(dto.getMois());
        paiement.setAnnee(dto.getAnnee());
        paiement.setMontant(dto.getMontant());
        paiement.setDatePaiement(dto.getDatePaiement());
        
        if (dto.getModePaiement() != null) {
            paiement.setModePaiement(ModePaiement.valueOf(dto.getModePaiement()));
        }
        
        if (dto.getStatut() != null) {
            paiement.setStatut(StatutPaiement.valueOf(dto.getStatut()));
        } else {
            paiement.setStatut(StatutPaiement.Payé);
        }
        
        paiement.setReference(dto.getReference());

        return paiement;
    }

    /**
     * Met à jour une entité existante à partir d'un DTO
     */
    public void updateEntity(PaiementDTO dto, Paiement paiement) {
        if (dto == null || paiement == null) {
            return;
        }

        if (dto.getMois() != null) {
            paiement.setMois(dto.getMois());
        }
        if (dto.getAnnee() != null) {
            paiement.setAnnee(dto.getAnnee());
        }
        if (dto.getMontant() != null) {
            paiement.setMontant(dto.getMontant());
        }
        if (dto.getDatePaiement() != null) {
            paiement.setDatePaiement(dto.getDatePaiement());
        }
        if (dto.getModePaiement() != null) {
            paiement.setModePaiement(ModePaiement.valueOf(dto.getModePaiement()));
        }
        if (dto.getStatut() != null) {
            paiement.setStatut(StatutPaiement.valueOf(dto.getStatut()));
        }
        if (dto.getReference() != null) {
            paiement.setReference(dto.getReference());
        }
    }
}