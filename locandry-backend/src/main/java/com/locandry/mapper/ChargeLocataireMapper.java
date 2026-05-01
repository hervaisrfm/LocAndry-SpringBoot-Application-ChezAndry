package com.locandry.mapper;

import com.locandry.dto.ChargeLocataireDTO;
import com.locandry.model.ChargeLocataire;
import com.locandry.model.Contrat;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

@Component
public class ChargeLocataireMapper {

    /**
     * Convertit une entité ChargeLocataire en DTO
     */
public ChargeLocataireDTO toDTO(ChargeLocataire charge) {
    if (charge == null) {
        return null;
    }

    ChargeLocataireDTO dto = new ChargeLocataireDTO();
    dto.setId(charge.getId());
    
    if (charge.getContrat() != null) {
        dto.setContratId(charge.getContrat().getId());
        
        if (charge.getContrat().getLocataire() != null) {
            dto.setLocataireNom(charge.getContrat().getLocataire().getNom());
            dto.setLocatairePrenom(charge.getContrat().getLocataire().getPrenom());
        }
        
        if (charge.getContrat().getLogement() != null) {
            dto.setLogementNumero(charge.getContrat().getLogement().getNumero());
        }
    }
    
    dto.setMois(charge.getMois());
    dto.setAnnee(charge.getAnnee());
    dto.setMontantEau(charge.getMontantEau());
    dto.setMontantElec(charge.getMontantElec());
    
    // ✅ SOLUTION : Calculer le montant total systématiquement
    BigDecimal total = charge.getMontantEau().add(charge.getMontantElec());
    dto.setMontantTotal(total);
    
    dto.setDateGeneration(charge.getDateGeneration());

    return dto;
}

    /**
     * Convertit un DTO en entité ChargeLocataire
     * Note: La relation Contrat doit être définie par le service
     */
    public ChargeLocataire toEntity(ChargeLocataireDTO dto, Contrat contrat) {
        if (dto == null) {
            return null;
        }

        ChargeLocataire charge = new ChargeLocataire();
        charge.setContrat(contrat);
        charge.setMois(dto.getMois());
        charge.setAnnee(dto.getAnnee());
        charge.setMontantEau(dto.getMontantEau());
        charge.setMontantElec(dto.getMontantElec());

        return charge;
    }

    /**
     * Met à jour une entité existante à partir d'un DTO
     */
    public void updateEntity(ChargeLocataireDTO dto, ChargeLocataire charge) {
        if (dto == null || charge == null) {
            return;
        }

        if (dto.getMois() != null) {
            charge.setMois(dto.getMois());
        }
        if (dto.getAnnee() != null) {
            charge.setAnnee(dto.getAnnee());
        }
        if (dto.getMontantEau() != null) {
            charge.setMontantEau(dto.getMontantEau());
        }
        if (dto.getMontantElec() != null) {
            charge.setMontantElec(dto.getMontantElec());
        }
    }
}