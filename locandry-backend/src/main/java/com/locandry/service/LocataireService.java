package com.locandry.service;

import com.locandry.dto.LocataireDTO;
import com.locandry.exception.ResourceNotFoundException;
import com.locandry.mapper.LocataireMapper;
import com.locandry.model.Locataire;
import com.locandry.repository.LocataireRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LocataireService {

    private final LocataireRepository locataireRepository;
    private final LocataireMapper locataireMapper;
    private final AuditService auditService;

    /**
     * Récupère tous les locataires
     */
    public List<LocataireDTO> findAll() {
        return locataireRepository.findAll().stream()
            .map(locataireMapper::toDTO)
            .collect(Collectors.toList());
    }

    /**
     * Récupère un locataire par son ID
     */
    public LocataireDTO findById(Long id) {
        Locataire locataire = locataireRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Locataire non trouvé avec l'id : " + id));
        return locataireMapper.toDTO(locataire);
    }

    /**
     * Récupère un locataire par son email
     */
    public LocataireDTO findByEmail(String email) {
        Locataire locataire = locataireRepository.findByEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException("Locataire non trouvé avec l'email : " + email));
        return locataireMapper.toDTO(locataire);
    }

    /**
     * Recherche des locataires par nom ou prénom
     */
    public List<LocataireDTO> search(String keyword) {
        return locataireRepository.searchByNomOrPrenom(keyword).stream()
            .map(locataireMapper::toDTO)
            .collect(Collectors.toList());
    }

    /**
     * Crée un nouveau locataire
     */
    @Transactional
    public LocataireDTO create(LocataireDTO dto) {
        // Vérifier si l'email existe déjà
        if (dto.getEmail() != null && locataireRepository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("Un locataire avec cet email existe déjà");
        }

        Locataire locataire = locataireMapper.toEntity(dto);
        Locataire saved = locataireRepository.save(locataire);

        // Audit
        auditService.logActionFromContext("CREATION_LOCATAIRE", 
            "Création du locataire: " + saved.getNom() + " " + saved.getPrenom());

        return locataireMapper.toDTO(saved);
    }

    /**
     * Met à jour un locataire existant
     */
    @Transactional
    public LocataireDTO update(Long id, LocataireDTO dto) {
        Locataire existing = locataireRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Locataire non trouvé avec l'id : " + id));

        // Vérifier si l'email est modifié et déjà utilisé par un AUTRE locataire
        if (dto.getEmail() != null && !dto.getEmail().equals(existing.getEmail())) {
            if (locataireRepository.existsByEmail(dto.getEmail())) {
                throw new RuntimeException("Un locataire avec cet email existe déjà");
            }
        }

        String oldNom = existing.getNom();
        String oldPrenom = existing.getPrenom();
        
        locataireMapper.updateEntity(dto, existing);
        Locataire updated = locataireRepository.save(existing);
        
        // Audit
        auditService.logActionFromContext("MODIFICATION_LOCATAIRE", 
            "Modification du locataire ID: " + id + 
            " - Avant: " + oldNom + " " + oldPrenom + 
            " - Après: " + updated.getNom() + " " + updated.getPrenom());
        
        return locataireMapper.toDTO(updated);
    }

    /**
     * Supprime un locataire
     */
    @Transactional
    public void delete(Long id) {
        if (!locataireRepository.existsById(id)) {
            throw new ResourceNotFoundException("Locataire non trouvé avec l'id : " + id);
        }
        locataireRepository.deleteById(id);

        // Audit
        auditService.logActionFromContext("SUPPRESSION_LOCATAIRE", 
        "Suppression du locataire ID: " + id);
    }

    /**
     * Compte le nombre total de locataires
     * Utilisé pour le tableau de bord
     */
    public long count() {
        return locataireRepository.count();
    }
}