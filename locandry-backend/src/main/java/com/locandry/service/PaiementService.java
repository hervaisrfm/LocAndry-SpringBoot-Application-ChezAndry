package com.locandry.service;

import com.locandry.dto.PaiementDTO;
import com.locandry.exception.ResourceNotFoundException;
import com.locandry.mapper.PaiementMapper;
import com.locandry.model.Contrat;
import com.locandry.model.Paiement;
import com.locandry.model.Paiement.ModePaiement;
import com.locandry.model.Paiement.StatutPaiement;
import com.locandry.repository.ContratRepository;
import com.locandry.repository.PaiementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PaiementService {

    private final PaiementRepository paiementRepository;
    private final ContratRepository contratRepository;
    private final PaiementMapper paiementMapper;
    private final EmailService emailService;
    private final PdfGeneratorService pdfGeneratorService;
    private final NotificationService notificationService;
    private final AuditService auditService;

    /**
     * Récupère tous les paiements
     */
    public List<PaiementDTO> findAll() {
        return paiementRepository.findAll().stream()
            .map(paiementMapper::toDTO)
            .collect(Collectors.toList());
    }

    /**
     * Récupère un paiement par son ID
     */
    public PaiementDTO findById(Long id) {
        Paiement paiement = paiementRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Paiement non trouvé avec l'id : " + id));
        return paiementMapper.toDTO(paiement);
    }

    /**
     * Récupère tous les paiements d'un contrat
     */
    public List<PaiementDTO> findByContrat(Long contratId) {
        Contrat contrat = contratRepository.findById(contratId)
            .orElseThrow(() -> new ResourceNotFoundException("Contrat non trouvé avec l'id : " + contratId));
        
        return paiementRepository.findByContrat(contrat).stream()
            .map(paiementMapper::toDTO)
            .collect(Collectors.toList());
    }

    /**
     * Récupère tous les paiements impayés du mois courant
     * Utilisé pour le tableau de bord
     */
    public List<PaiementDTO> findImpayesDuMois() {
        LocalDate now = LocalDate.now();
        int mois = now.getMonthValue();
        int annee = now.getYear();
        
        return paiementRepository.findImpayesByMoisAnnee(mois, annee).stream()
            .map(paiementMapper::toDTO)
            .collect(Collectors.toList());
    }

    /**
     * Récupère tous les paiements en retard du mois courant
     * RG4 : Paiement considéré "en retard" après le 10 du mois
     */
    public List<PaiementDTO> findRetardsDuMois() {
        LocalDate now = LocalDate.now();
        int mois = now.getMonthValue();
        int annee = now.getYear();
        
        return paiementRepository.findRetardsByMoisAnnee(mois, annee).stream()
            .map(paiementMapper::toDTO)
            .collect(Collectors.toList());
    }

    /**
     * Crée un nouveau paiement
     * Vérifie qu'un paiement pour ce mois/année n'existe pas déjà
     */
    @Transactional
    public PaiementDTO create(PaiementDTO dto) {
        // Vérifier l'existence du contrat
        Contrat contrat = contratRepository.findById(dto.getContratId())
            .orElseThrow(() -> new ResourceNotFoundException("Contrat non trouvé avec l'id : " + dto.getContratId()));

        // Vérifier que le contrat est actif
        if (!contrat.getStatut().name().equals("Actif")) {
            throw new RuntimeException("Impossible d'enregistrer un paiement pour un contrat non actif");
        }

        // Vérifier qu'un paiement pour ce mois/année n'existe pas déjà
        if (paiementRepository.existsByContratAndMoisAndAnnee(contrat, dto.getMois(), dto.getAnnee())) {
            throw new RuntimeException("Un paiement existe déjà pour ce contrat pour le mois " + dto.getMois() + "/" + dto.getAnnee());
        }

        // Calculer le statut du paiement
        StatutPaiement statut = calculerStatutPaiement(dto.getDatePaiement(), dto.getMois(), dto.getAnnee());
        dto.setStatut(statut.name());

        Paiement paiement = paiementMapper.toEntity(dto, contrat);
        Paiement saved = paiementRepository.save(paiement);

        auditService.logActionFromContext("CREATION_PAIEMENT", 
        "Paiement enregistré - Contrat ID: " + contrat.getId() + 
        " - Montant: " + saved.getMontant());

        // Notifier le paiement confirmé
        notificationService.notifierPaiementConfirme(saved);

        // Générer le PDF et envoyer l'email
        byte[] pdfBytes = pdfGeneratorService.genererRecuPaiement(saved);
        emailService.envoyerConfirmationPaiement(saved, pdfBytes);
        
        return paiementMapper.toDTO(saved);
    }

    /**
     * Calcule le statut du paiement selon RG3 et RG4
     * RG3 : Le loyer est dû le 1er de chaque mois
     * RG4 : Paiement considéré "en retard" après le 10 du mois
     */
    private StatutPaiement calculerStatutPaiement(LocalDate datePaiement, int mois, int annee) {
        LocalDate dateEcheance = LocalDate.of(annee, mois, 1);
        LocalDate dateLimite = LocalDate.of(annee, mois, 10);
        
        if (datePaiement.isBefore(dateEcheance)) {
            return StatutPaiement.Payé;
        } else if (datePaiement.isAfter(dateLimite)) {
            return StatutPaiement.En_retard;
        } else {
            return StatutPaiement.Payé;
        }
    }

    /**
     * Met à jour un paiement existant
     */
    @Transactional
    public PaiementDTO update(Long id, PaiementDTO dto) {
        Paiement existing = paiementRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Paiement non trouvé avec l'id : " + id));

        // Mettre à jour les champs
        if (dto.getDatePaiement() != null) {
            existing.setDatePaiement(dto.getDatePaiement());
        }
        if (dto.getModePaiement() != null) {
            existing.setModePaiement(ModePaiement.valueOf(dto.getModePaiement()));
        }
        if (dto.getReference() != null) {
            existing.setReference(dto.getReference());
        }
        
        // Recalculer le statut
        StatutPaiement statut = calculerStatutPaiement(existing.getDatePaiement(), existing.getMois(), existing.getAnnee());
        existing.setStatut(statut);
        
        Paiement updated = paiementRepository.save(existing);
        
        // Si le paiement devient Payé, envoyer l'email
        if (statut == StatutPaiement.Payé || statut == StatutPaiement.En_retard) {
            byte[] pdfBytes = pdfGeneratorService.genererRecuPaiement(updated);
            emailService.envoyerConfirmationPaiement(updated, pdfBytes);
            notificationService.notifierPaiementConfirme(updated);
        }
        
        return paiementMapper.toDTO(updated);
    }

    /**
     * Supprime un paiement
     */
    @Transactional
    public void delete(Long id) {
        if (!paiementRepository.existsById(id)) {
            throw new ResourceNotFoundException("Paiement non trouvé avec l'id : " + id);
        }
        paiementRepository.deleteById(id);
    }

    /**
     * Calcule le total des loyers encaissés pour un mois et une année
     * Utilisé pour le tableau de bord
     */
    public Double getTotalLoyersEncaisses(int mois, int annee) {
        Double total = paiementRepository.sumMontantPayeByMoisAnnee(mois, annee);
        return total != null ? total : 0.0;
    }
} 