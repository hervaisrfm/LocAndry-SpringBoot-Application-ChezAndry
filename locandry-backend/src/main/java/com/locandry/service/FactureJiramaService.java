package com.locandry.service;

import com.locandry.dto.FactureJiramaDTO;
import com.locandry.exception.ResourceNotFoundException;
import com.locandry.mapper.FactureJiramaMapper;
import com.locandry.model.FactureJirama;
import com.locandry.repository.FactureJiramaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
//import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FactureJiramaService {

    private final FactureJiramaRepository factureJiramaRepository;
    private final FactureJiramaMapper factureJiramaMapper;
    private final AuditService auditService;

    /**
     * Récupère toutes les factures JIRAMA
     */
    public List<FactureJiramaDTO> findAll() {
        return factureJiramaRepository.findAll().stream()
            .map(factureJiramaMapper::toDTO)
            .collect(Collectors.toList());
    }

    /**
     * Récupère une facture par son ID
     */
    public FactureJiramaDTO findById(Long id) {
        FactureJirama facture = factureJiramaRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Facture non trouvée avec l'id : " + id));
        return factureJiramaMapper.toDTO(facture);
    }

    /**
     * Récupère une facture par mois et année
     */
    public FactureJiramaDTO findByMoisAnnee(int mois, int annee) {
        FactureJirama facture = factureJiramaRepository.findByMoisAndAnnee(mois, annee)
            .orElseThrow(() -> new ResourceNotFoundException("Facture non trouvée pour " + mois + "/" + annee));
        return factureJiramaMapper.toDTO(facture);
    }

    /**
     * Récupère toutes les factures d'une année
     */
    public List<FactureJiramaDTO> findByAnnee(int annee) {
        return factureJiramaRepository.findByAnnee(annee).stream()
            .map(factureJiramaMapper::toDTO)
            .collect(Collectors.toList());
    }

    /**
     * Crée une nouvelle facture JIRAMA
     * Les montants eau et électricité sont calculés automatiquement par la base de données
     * Règle de calcul : Eau = montant_total / 3, Électricité = montant_total * 2 / 3
     */
    @Transactional
    public FactureJiramaDTO create(FactureJiramaDTO dto) {
        // Vérifier si une facture existe déjà pour ce mois/année
        if (factureJiramaRepository.existsByMoisAndAnnee(dto.getMois(), dto.getAnnee())) {
            throw new RuntimeException("Une facture existe déjà pour le mois " + dto.getMois() + "/" + dto.getAnnee());
        }

        // Vérifier si le numéro de facture existe déjà
        if (factureJiramaRepository.existsByNumeroFacture(dto.getNumeroFacture())) {
            throw new RuntimeException("Une facture avec ce numéro existe déjà");
        }

        FactureJirama facture = factureJiramaMapper.toEntity(dto);
        FactureJirama saved = factureJiramaRepository.save(facture);

        // Audit
        auditService.logActionFromContext("CREATION_FACTURE_JIRAMA", 
        "Création de la facture JIRAMA - Mois: " + saved.getMois() + "/" + saved.getAnnee() +
        " - Numéro: " + saved.getNumeroFacture() +
        " - Montant total: " + saved.getMontantTotal());
        
        return factureJiramaMapper.toDTO(saved);
    }

    /**
     * Met à jour une facture existante
     */
    @Transactional
    public FactureJiramaDTO update(Long id, FactureJiramaDTO dto) {
        FactureJirama existing = factureJiramaRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Facture non trouvée avec l'id : " + id));

        // Vérifier si le mois/année est modifié et déjà utilisé
        if (dto.getMois() != null && dto.getAnnee() != null) {
            if ((!existing.getMois().equals(dto.getMois()) || !existing.getAnnee().equals(dto.getAnnee())) 
                && factureJiramaRepository.existsByMoisAndAnnee(dto.getMois(), dto.getAnnee())) {
                throw new RuntimeException("Une facture existe déjà pour le mois " + dto.getMois() + "/" + dto.getAnnee());
            }
        }

        // Vérifier si le numéro de facture est modifié et déjà utilisé
        if (dto.getNumeroFacture() != null && !dto.getNumeroFacture().equals(existing.getNumeroFacture())) {
            if (factureJiramaRepository.existsByNumeroFacture(dto.getNumeroFacture())) {
                throw new RuntimeException("Une facture avec ce numéro existe déjà");
            }
        }

        factureJiramaMapper.updateEntity(dto, existing);
        FactureJirama updated = factureJiramaRepository.save(existing);
        return factureJiramaMapper.toDTO(updated);
    }

    /**
     * Supprime une facture
     */
    @Transactional
    public void delete(Long id) {
        if (!factureJiramaRepository.existsById(id)) {
            throw new ResourceNotFoundException("Facture non trouvée avec l'id : " + id);
        }
        factureJiramaRepository.deleteById(id);
    }

    /**
     * Vérifie si une facture existe pour un mois et une année
     */
    public boolean existsByMoisAnnee(int mois, int annee) {
        return factureJiramaRepository.existsByMoisAndAnnee(mois, annee);
    }

    /**
     * Calcule le montant total des charges pour un mois et une année
     * Utilisé pour le tableau de bord
     */
    public BigDecimal getTotalCharges(int mois, int annee) {
        Double total = factureJiramaRepository.sumMontantTotalByMoisAnnee(mois, annee);
        return total != null ? BigDecimal.valueOf(total) : BigDecimal.ZERO;
    }
}