package com.locandry.service;

import com.locandry.dto.ContratDTO;
import com.locandry.exception.ResourceNotFoundException;
import com.locandry.mapper.ContratMapper;
import com.locandry.model.Contrat;
import com.locandry.model.Contrat.StatutContrat;
import com.locandry.model.Locataire;
import com.locandry.model.Logement;
import com.locandry.model.Logement.StatutLogement;
import com.locandry.repository.ContratRepository;
import com.locandry.repository.LocataireRepository;
import com.locandry.repository.LogementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ContratService {

    private final ContratRepository contratRepository;
    private final LocataireRepository locataireRepository;
    private final LogementRepository logementRepository;
    private final ContratMapper contratMapper;
    private final EcheanceService echeanceService;
    private final AuditService auditService;

    /**
     * Récupère tous les contrats
     */
    public List<ContratDTO> findAll() {
        return contratRepository.findAll().stream()
            .map(contratMapper::toDTO)
            .collect(Collectors.toList());
    }

    /**
     * Récupère un contrat par son ID
     */
    public ContratDTO findById(Long id) {
        Contrat contrat = contratRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Contrat non trouvé avec l'id : " + id));
        return contratMapper.toDTO(contrat);
    }

    /**
     * Récupère les contrats d'un locataire
     */
    public List<ContratDTO> findByLocataire(Long locataireId) {
        Locataire locataire = locataireRepository.findById(locataireId)
            .orElseThrow(() -> new ResourceNotFoundException("Locataire non trouvé avec l'id : " + locataireId));
        
        return contratRepository.findByLocataire(locataire).stream()
            .map(contratMapper::toDTO)
            .collect(Collectors.toList());
    }

    /**
     * Récupère les contrats d'un logement
     */
    public List<ContratDTO> findByLogement(Long logementId) {
        Logement logement = logementRepository.findById(logementId)
            .orElseThrow(() -> new ResourceNotFoundException("Logement non trouvé avec l'id : " + logementId));
        
        return contratRepository.findByLogement(logement).stream()
            .map(contratMapper::toDTO)
            .collect(Collectors.toList());
    }

    /**
     * Récupère tous les contrats actifs
     */
    public List<ContratDTO> findActifs() {
        return contratRepository.findByStatut(StatutContrat.Actif).stream()
            .map(contratMapper::toDTO)
            .collect(Collectors.toList());
    }

    /**
     * Crée un nouveau contrat
     * RG2 : Une chambre ne peut avoir qu'un seul contrat actif
     * RG8 : Prorata de loyer pour le premier mois si début après le 1er
     */
    @Transactional
    public ContratDTO create(ContratDTO dto) {
        // Vérifier l'existence du locataire
        Locataire locataire = locataireRepository.findById(dto.getLocataireId())
            .orElseThrow(() -> new ResourceNotFoundException("Locataire non trouvé avec l'id : " + dto.getLocataireId()));

        // Vérifier l'existence du logement
        Logement logement = logementRepository.findById(dto.getLogementId())
            .orElseThrow(() -> new ResourceNotFoundException("Logement non trouvé avec l'id : " + dto.getLogementId()));

        // RG2 : Vérifier que le logement n'a pas déjà un contrat actif
        if (contratRepository.existsByLogementAndStatut(logement, StatutContrat.Actif)) {
            throw new RuntimeException("Ce logement a déjà un contrat actif. RG2 : Une chambre ne peut avoir qu'un seul contrat actif.");
        }

        // Vérifier que le logement est libre
        if (logement.getStatut() != StatutLogement.Libre) {
            throw new RuntimeException("Le logement n'est pas disponible (statut : " + logement.getStatut() + ")");
        }

        // Créer le contrat
        Contrat contrat = contratMapper.toEntity(dto, locataire, logement);
        
        // RG8 : Calculer le loyer prorata pour le premier mois
        BigDecimal loyerPremierMois = calculerLoyerProrata(contrat.getDateDebut(), contrat.getMontantLoyer());
        contrat.setMontantLoyerPremierMois(loyerPremierMois);
        
        Contrat saved = contratRepository.save(contrat);

        auditService.logActionFromContext("CREATION_CONTRAT", 
            "Création du contrat pour logement: " + logement.getNumero() + 
            " - Locataire: " + locataire.getNom() +
            " - Loyer normal: " + contrat.getMontantLoyer() +
            (loyerPremierMois != null ? " - Loyer premier mois: " + loyerPremierMois : ""));

        // Le trigger update_logement_statut va automatiquement mettre le logement à "Occupé"

        // Générer les échéances mensuelles
        echeanceService.genererEcheances(saved, saved.getDateDebut(), saved.getDateFin());
        
        return contratMapper.toDTO(saved);
    }

    /**
     * Calcule le loyer prorata pour le premier mois si le contrat commence après le 1er
     */
    private BigDecimal calculerLoyerProrata(LocalDate dateDebut, BigDecimal loyerMensuel) {
        // Si le contrat commence le 1er, pas de prorata
        if (dateDebut.getDayOfMonth() == 1) {
            return null; // null indique qu'on utilise le loyer normal
        }
        
        int mois = dateDebut.getMonthValue();
        int annee = dateDebut.getYear();
        
        // Nombre de jours dans le mois
        YearMonth yearMonth = YearMonth.of(annee, mois);
        int joursDansMois = yearMonth.lengthOfMonth();
        
        // Nombre de jours restants (du jour de début à la fin du mois)
        int joursRestants = joursDansMois - dateDebut.getDayOfMonth() + 1;
        
        // Calcul du loyer prorata avec MathContext
        MathContext mc = new MathContext(2, java.math.RoundingMode.HALF_UP);
        BigDecimal loyerParJour = loyerMensuel
            .divide(new BigDecimal(joursDansMois), mc);
        BigDecimal loyerProrata = loyerParJour.multiply(new BigDecimal(joursRestants))
            .setScale(2, java.math.RoundingMode.HALF_UP);
        
        return loyerProrata;
    }


    /**
     * Met à jour un contrat existant
     */
    @Transactional
    public ContratDTO update(Long id, ContratDTO dto) {
        Contrat existing = contratRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Contrat non trouvé avec l'id : " + id));

        // Si le logement change, vérifier la disponibilité
        if (dto.getLogementId() != null && !dto.getLogementId().equals(existing.getLogement().getId())) {
            Logement nouveauLogement = logementRepository.findById(dto.getLogementId())
                .orElseThrow(() -> new ResourceNotFoundException("Logement non trouvé avec l'id : " + dto.getLogementId()));
            
            if (contratRepository.existsByLogementAndStatut(nouveauLogement, StatutContrat.Actif)) {
                throw new RuntimeException("Ce logement a déjà un contrat actif");
            }
        }

        // Si le locataire change
        if (dto.getLocataireId() != null && !dto.getLocataireId().equals(existing.getLocataire().getId())) {
            Locataire nouveauLocataire = locataireRepository.findById(dto.getLocataireId())
                .orElseThrow(() -> new ResourceNotFoundException("Locataire non trouvé avec l'id : " + dto.getLocataireId()));
            existing.setLocataire(nouveauLocataire);
        }

        contratMapper.updateEntity(dto, existing);
        Contrat updated = contratRepository.save(existing);
        return contratMapper.toDTO(updated);
    }

    /**
     * Termine un contrat (libère le logement)
     */
    @Transactional
    public ContratDTO terminer(Long id) {
        Contrat contrat = contratRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Contrat non trouvé avec l'id : " + id));

        contrat.setStatut(StatutContrat.Terminé);
        contrat.setDateFin(LocalDate.now());
        
        Contrat updated = contratRepository.save(contrat);

        auditService.logActionFromContext("TERMINAISON_CONTRAT", 
        "Terminaison du contrat ID: " + id);
        
        // Le trigger update_logement_statut va automatiquement mettre le logement à "Libre"
        
        return contratMapper.toDTO(updated);
    }

    /**
     * Résilie un contrat (libère le logement)
     */
    @Transactional
    public ContratDTO resilier(Long id) {
        Contrat contrat = contratRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Contrat non trouvé avec l'id : " + id));

        contrat.setStatut(StatutContrat.Résilié);
        contrat.setDateFin(LocalDate.now());
        
        Contrat updated = contratRepository.save(contrat);

        auditService.logActionFromContext("RESILIATION_CONTRAT", 
        "Résiliation du contrat ID: " + id);
        
        return contratMapper.toDTO(updated);
    }

    /**
     * Supprime un contrat
     */
    @Transactional
    public void delete(Long id) {
        if (!contratRepository.existsById(id)) {
            throw new ResourceNotFoundException("Contrat non trouvé avec l'id : " + id);
        }
        contratRepository.deleteById(id);
    }

    /**
     * Compte le nombre de contrats actifs
     * Utilisé pour le calcul des charges
     */
    public long countActifs() {
        return contratRepository.countByStatut(StatutContrat.Actif);
    }

    /**
     * Calcule le nombre total d'occupants des contrats actifs
     * Utilisé pour la répartition de l'eau
     */
    public int getTotalOccupantsActifs() {
        return contratRepository.sumNombreOccupantsByStatut(StatutContrat.Actif);
    }
}