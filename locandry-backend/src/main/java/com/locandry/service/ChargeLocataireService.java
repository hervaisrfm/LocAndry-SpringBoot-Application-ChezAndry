package com.locandry.service;

import com.locandry.dto.ChargeLocataireDTO;
import com.locandry.exception.ResourceNotFoundException;
import com.locandry.mapper.ChargeLocataireMapper;
import com.locandry.model.ChargeLocataire;
import com.locandry.model.Contrat;
import com.locandry.model.Contrat.StatutContrat;
import com.locandry.model.FactureJirama;
import com.locandry.repository.ChargeLocataireRepository;
import com.locandry.repository.ContratRepository;
import com.locandry.repository.FactureJiramaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ChargeLocataireService {

    private final ChargeLocataireRepository chargeLocataireRepository;
    private final ContratRepository contratRepository;
    private final FactureJiramaRepository factureJiramaRepository;
    private final ChargeLocataireMapper chargeLocataireMapper;
    private final AuditService auditService;

    /**
     * Récupère toutes les charges
     */
    public List<ChargeLocataireDTO> findAll() {
        return chargeLocataireRepository.findAll().stream()
            .map(chargeLocataireMapper::toDTO)
            .collect(Collectors.toList());
    }

    /**
     * Récupère une charge par son ID
     */
    public ChargeLocataireDTO findById(Long id) {
        ChargeLocataire charge = chargeLocataireRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Charge non trouvée avec l'id : " + id));
        return chargeLocataireMapper.toDTO(charge);
    }

    /**
     * Récupère les charges d'un contrat
     */
    public List<ChargeLocataireDTO> findByContrat(Long contratId) {
        Contrat contrat = contratRepository.findById(contratId)
            .orElseThrow(() -> new ResourceNotFoundException("Contrat non trouvé avec l'id : " + contratId));
        
        return chargeLocataireRepository.findByContrat(contrat).stream()
            .map(chargeLocataireMapper::toDTO)
            .collect(Collectors.toList());
    }

    /**
     * Récupère toutes les charges pour un mois et une année donnés
     */
    public List<ChargeLocataireDTO> findByMoisAnnee(int mois, int annee) {
        return chargeLocataireRepository.findByMoisAndAnnee(mois, annee).stream()
            .map(chargeLocataireMapper::toDTO)
            .collect(Collectors.toList());
    }

    /**
     * Calcule et génère automatiquement les charges pour tous les locataires actifs
     * Règle RG5, RG6, RG7 :
     * - Eau répartie par personne (RG6)
     * - Électricité répartie par chambre (RG7)
     * - Facture totale = Eau (1/3) + Électricité (2/3) (RG5)
     */
    @Transactional
    public void genererChargesMensuelles(int mois, int annee) {
        // Récupérer la facture JIRAMA du mois
        FactureJirama facture = factureJiramaRepository.findByMoisAndAnnee(mois, annee)
            .orElseThrow(() -> new ResourceNotFoundException("Facture JIRAMA non trouvée pour " + mois + "/" + annee));

        // Calculer le nombre total de personnes (RG6)
        int totalPersonnes = contratRepository.sumNombreOccupantsByStatut(StatutContrat.Actif);
        
        // Calculer le nombre total de chambres occupées (RG7)
        long totalChambres = contratRepository.countByStatut(StatutContrat.Actif);

        if (totalPersonnes == 0 || totalChambres == 0) {
            throw new RuntimeException("Aucun contrat actif trouvé pour le calcul des charges");
        }

        // Montant de l'eau total (1/3 de la facture) - RG5
        BigDecimal montantEauTotal = facture.getMontantTotal().divide(new BigDecimal(3), 2, RoundingMode.HALF_UP);
        // Montant de l'électricité total (2/3 de la facture) - RG5
        BigDecimal montantElecTotal = facture.getMontantTotal().multiply(new BigDecimal(2))
            .divide(new BigDecimal(3), 2, RoundingMode.HALF_UP);

        // Montant unitaire par personne (eau)
        BigDecimal montantEauParPersonne = montantEauTotal.divide(new BigDecimal(totalPersonnes), 2, RoundingMode.HALF_UP);
        
        // Montant unitaire par chambre (électricité)
        BigDecimal montantElecParChambre = montantElecTotal.divide(new BigDecimal(totalChambres), 2, RoundingMode.HALF_UP);

        // Récupérer tous les contrats actifs
        List<Contrat> contratsActifs = contratRepository.findByStatut(StatutContrat.Actif);

        // Générer les charges pour chaque contrat actif
        for (Contrat contrat : contratsActifs) {
            BigDecimal montantEau = montantEauParPersonne.multiply(new BigDecimal(contrat.getNombreOccupants()));
            BigDecimal montantElec = montantElecParChambre;
            
            // Créer ou mettre à jour la charge
            ChargeLocataire charge = chargeLocataireRepository
                .findByContratAndMoisAndAnnee(contrat, mois, annee)
                .orElse(new ChargeLocataire());
            
            charge.setContrat(contrat);
            charge.setMois(mois);
            charge.setAnnee(annee);
            charge.setMontantEau(montantEau);
            charge.setMontantElec(montantElec);
            
            chargeLocataireRepository.save(charge);


        // Audit
        auditService.logActionFromContext("GENERATION_CHARGES", 
        "Génération des charges pour le mois " + mois + "/" + annee +
        " - Total personnes: " + totalPersonnes +
        " - Total chambres: " + totalChambres +
        " - Montant eau/personne: " + montantEauParPersonne +
        " - Montant élec/chambre: " + montantElecParChambre);
        }
    }

    /**
     * Calcule le total des charges pour un mois et une année
     * Utilisé pour le tableau de bord
     */
    public BigDecimal getTotalCharges(int mois, int annee) {
        Double total = chargeLocataireRepository.sumMontantTotalByMoisAnnee(mois, annee);
        return total != null ? BigDecimal.valueOf(total) : BigDecimal.ZERO;
    }

    /**
     * Vérifie si les charges ont déjà été générées pour un mois et une année
     */
    public boolean chargesExistent(int mois, int annee) {
        return !chargeLocataireRepository.findByMoisAndAnnee(mois, annee).isEmpty();
    }

    /**
     * Supprime les charges d'un mois (pour régénération)
     */
    @Transactional
    public void supprimerChargesDuMois(int mois, int annee) {
        List<ChargeLocataire> charges = chargeLocataireRepository.findByMoisAndAnnee(mois, annee);
        chargeLocataireRepository.deleteAll(charges);
    }
}