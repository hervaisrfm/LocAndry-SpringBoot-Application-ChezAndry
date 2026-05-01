package com.locandry.mapper;

import com.locandry.dto.FactureJiramaDTO;
import com.locandry.model.FactureJirama;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class FactureJiramaMapper {

    /**
     * Convertit une entité FactureJirama en DTO
     */
    public FactureJiramaDTO toDTO(FactureJirama facture) {
        if (facture == null) {
            return null;
        }

        // Récupérer les montants, les calculer si null
        BigDecimal montantEau = facture.getMontantEau();
        BigDecimal montantElec = facture.getMontantElec();
        BigDecimal montantTotal = facture.getMontantTotal();
        
        if (montantEau == null && montantTotal != null) {
            montantEau = montantTotal.divide(new BigDecimal(3), 2, RoundingMode.HALF_UP);
        }
        
        if (montantElec == null && montantTotal != null) {
            montantElec = montantTotal.multiply(new BigDecimal(2))
                .divide(new BigDecimal(3), 2, RoundingMode.HALF_UP);
        }

        return new FactureJiramaDTO(
            facture.getId(),
            facture.getMois(),
            facture.getAnnee(),
            montantTotal,
            montantEau,
            montantElec,
            facture.getDateFacture(),
            facture.getNumeroFacture(),
            facture.getCreatedAt()
        );
    }

    /**
     * Convertit un DTO en entité FactureJirama
     * Note: Les champs montantEau et montantElec sont calculés automatiquement par la base de données
     */
    public FactureJirama toEntity(FactureJiramaDTO dto) {
        if (dto == null) {
            return null;
        }

        FactureJirama facture = new FactureJirama();
        facture.setMois(dto.getMois());
        facture.setAnnee(dto.getAnnee());
        facture.setMontantTotal(dto.getMontantTotal());
        facture.setDateFacture(dto.getDateFacture());
        facture.setNumeroFacture(dto.getNumeroFacture());

        return facture;
    }

    /**
     * Met à jour une entité existante à partir d'un DTO
     */
    public void updateEntity(FactureJiramaDTO dto, FactureJirama facture) {
        if (dto == null || facture == null) {
            return;
        }

        if (dto.getMois() != null) {
            facture.setMois(dto.getMois());
        }
        if (dto.getAnnee() != null) {
            facture.setAnnee(dto.getAnnee());
        }
        if (dto.getMontantTotal() != null) {
            facture.setMontantTotal(dto.getMontantTotal());
        }
        if (dto.getDateFacture() != null) {
            facture.setDateFacture(dto.getDateFacture());
        }
        if (dto.getNumeroFacture() != null) {
            facture.setNumeroFacture(dto.getNumeroFacture());
        }
    }
}