package com.locandry.service;

import com.locandry.dto.LogementDTO;
import com.locandry.exception.ResourceNotFoundException;
import com.locandry.mapper.LogementMapper;
import com.locandry.model.Logement;
import com.locandry.model.Logement.StatutLogement;
import com.locandry.model.Logement.TypeLogement;
import com.locandry.repository.LogementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LogementService {

    private final LogementRepository logementRepository;
    private final LogementMapper logementMapper;
    private final AuditService auditService;

    /**
     * Récupère tous les logements
     */
    public List<LogementDTO> findAll() {
        return logementRepository.findAll().stream()
            .map(logementMapper::toDTO)
            .collect(Collectors.toList());
    }

    /**
     * Récupère un logement par son ID
     */
    public LogementDTO findById(Long id) {
        Logement logement = logementRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Logement non trouvé avec l'id : " + id));
        return logementMapper.toDTO(logement);
    }

    /**
     * Récupère un logement par son numéro
     */
    public LogementDTO findByNumero(String numero) {
        Logement logement = logementRepository.findByNumero(numero)
            .orElseThrow(() -> new ResourceNotFoundException("Logement non trouvé avec le numéro : " + numero));
        return logementMapper.toDTO(logement);
    }

    /**
     * Récupère les logements par statut (Libre, Occupé, En_travaux)
     */
    public List<LogementDTO> findByStatut(String statut) {
        StatutLogement statutEnum = StatutLogement.valueOf(statut);
        return logementRepository.findByStatut(statutEnum).stream()
            .map(logementMapper::toDTO)
            .collect(Collectors.toList());
    }

    /**
     * Récupère les logements par type (Simple, Intermediaire, VIP)
     */
    public List<LogementDTO> findByType(String type) {
        TypeLogement typeEnum = TypeLogement.valueOf(type);
        return logementRepository.findByType(typeEnum).stream()
            .map(logementMapper::toDTO)
            .collect(Collectors.toList());
    }

    /**
     * Récupère les logements libres (pour la création de contrat)
     */
    public List<LogementDTO> findAvailable() {
        return logementRepository.findByStatut(StatutLogement.Libre).stream()
            .map(logementMapper::toDTO)
            .collect(Collectors.toList());
    }

    /**
     * Crée un nouveau logement
     */
    @Transactional
    public LogementDTO create(LogementDTO dto) {
        // Vérifier si le numéro existe déjà
        if (logementRepository.existsByNumero(dto.getNumero())) {
            throw new RuntimeException("Un logement avec ce numéro existe déjà");
        }

        Logement logement = logementMapper.toEntity(dto);
        Logement saved = logementRepository.save(logement);

        auditService.logActionFromContext("CREATION_LOGEMENT", 
        "Création du logement: " + saved.getNumero());

        return logementMapper.toDTO(saved);
    }

    /**
     * Met à jour un logement existant
     */
    @Transactional
    public LogementDTO update(Long id, LogementDTO dto) {
        Logement existing = logementRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Logement non trouvé avec l'id : " + id));

        // Vérifier si le numéro est modifié et déjà utilisé par un autre logement
        if (dto.getNumero() != null && !dto.getNumero().equals(existing.getNumero())) {
            if (logementRepository.existsByNumero(dto.getNumero())) {
                throw new RuntimeException("Un logement avec ce numéro existe déjà");
            }
        }

        logementMapper.updateEntity(dto, existing);
        Logement updated = logementRepository.save(existing);

        auditService.logActionFromContext("MODIFICATION_LOGEMENT", 
        "Modification du logement ID: " + id);

        return logementMapper.toDTO(updated);
    }

    /**
     * Supprime un logement
     */
    @Transactional
    public void delete(Long id) {
        if (!logementRepository.existsById(id)) {
            throw new ResourceNotFoundException("Logement non trouvé avec l'id : " + id);
        }
        logementRepository.deleteById(id);

        auditService.logActionFromContext("SUPPRESSION_LOGEMENT", 
        "Suppression du logement ID: " + id);

    }

    /**
     * Compte le nombre total de logements
     */
    public long count() {
        return logementRepository.count();
    }

    /**
     * Compte le nombre de logements par statut
     */
    public long countByStatut(String statut) {
        StatutLogement statutEnum = StatutLogement.valueOf(statut);
        return logementRepository.countByStatut(statutEnum);
    }
}